package com.lifeos.core.data

import androidx.room3.withReadTransaction
import androidx.room3.withWriteTransaction
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream

/**
 * Container format 2: "LOSB", version, salt, then chunks of `final flag | length | AES-256-GCM ciphertext`.
 * Every file has a fresh salt and therefore a fresh key. The nonce carries the chunk number and the final flag,
 * so reordering, removing or truncating chunks fails authentication.
 * Plaintext: one block with all rows except attachments, the attachment count, then one block per attachment.
 * Attachments are never all held in memory, so their total size has no limit.
 */
internal object StreamArchive {
    const val VERSION = 2
    const val MAX_RECORD_BYTES = 32 * 1024 * 1024
    const val MAX_MEDIA_BYTES = 2 * 1024 * 1024
    const val CHUNK = 64 * 1024
    private val magic = "LOSB".encodeToByteArray()
    private val context = "LifeOS/LOSB/2/PBKDF2-SHA256/600000/AES256-GCM-CHUNKED".encodeToByteArray()

    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        require(password.size >= 12)
        val raw = PasswordKeys.derive(password, salt)
        return try { SecretKeySpec(raw, "AES") } finally { raw.fill(0) }
    }

    private fun cipher(mode: Int, key: SecretKeySpec, index: Long, last: Boolean): Cipher {
        val nonce = ByteBuffer.allocate(12).putInt(0).putLong(index * 2 + if (last) 1 else 0).array()
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, key, GCMParameterSpec(128, nonce))
            updateAAD(context)
        }
    }

    /** Call [finish] after the last byte. A file without the final chunk is rejected on restore. */
    class Output(private val target: OutputStream, password: CharArray) : OutputStream() {
        private val key: SecretKeySpec
        private val buffer = ByteArray(CHUNK)
        private var size = 0
        private var index = 0L

        init {
            val salt = PasswordKeys.randomBytes(16)
            key = deriveKey(password, salt)
            target.write(magic)
            target.write(VERSION)
            target.write(salt)
        }

        override fun write(b: Int) = write(byteArrayOf(b.toByte()), 0, 1)

        override fun write(b: ByteArray, off: Int, len: Int) {
            var from = off
            var left = len
            while (left > 0) {
                if (size == CHUNK) emit(false)
                val count = minOf(left, CHUNK - size)
                b.copyInto(buffer, size, from, from + count)
                size += count
                from += count
                left -= count
            }
        }

        private fun emit(last: Boolean) {
            val sealed = cipher(Cipher.ENCRYPT_MODE, key, index++, last).doFinal(buffer, 0, size)
            DataOutputStream(target).apply {
                writeByte(if (last) 1 else 0)
                writeInt(sealed.size)
                write(sealed)
            }
            buffer.fill(0)
            size = 0
        }

        fun finish() {
            emit(true)
            target.flush()
        }
    }

    /** Only authenticated bytes are ever returned. */
    class Input(source: InputStream, password: CharArray) : InputStream() {
        private val data = DataInputStream(source)
        private val key: SecretKeySpec
        private var plain = ByteArray(0)
        private var position = 0
        private var index = 0L
        private var done = false

        init {
            val head = ByteArray(5).also(data::readFully)
            require(head.copyOf(4).contentEquals(magic) && head[4].toInt() == VERSION)
            key = deriveKey(password, ByteArray(16).also(data::readFully))
        }

        private fun available(more: Boolean): Boolean {
            while (position == plain.size) {
                if (done || !more) return false
                val flag = data.readUnsignedByte()
                require(flag == 0 || flag == 1)
                val length = data.readInt()
                require(length in 16..CHUNK + 16)
                val sealed = ByteArray(length).also(data::readFully)
                plain.fill(0)
                plain = cipher(Cipher.DECRYPT_MODE, key, index++, flag == 1).doFinal(sealed)
                position = 0
                if (flag == 1) {
                    done = true
                    require(data.read() == -1)
                }
            }
            return true
        }

        override fun read(): Int = if (available(true)) plain[position++].toInt() and 0xFF else -1

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            if (!available(true)) return -1
            val count = minOf(len, plain.size - position)
            plain.copyInto(b, off, position, position + count)
            position += count
            return count
        }

        override fun close() { plain.fill(0) }
    }
}

@OptIn(ExperimentalSerializationApi::class)
private inline fun <reified T> DataOutputStream.writeBlock(value: T, limit: Int) {
    val bytes = LimitedBuffer(limit).use {
        Json.encodeToStream(value, it)
        it.toByteArray()
    }
    try {
        writeInt(bytes.size)
        write(bytes)
    } finally { bytes.fill(0) }
}

@OptIn(ExperimentalSerializationApi::class)
private inline fun <reified T> DataInputStream.readBlock(limit: Int): T {
    val length = readInt()
    if (length !in 1..limit) throw ArchiveTooLarge()
    val bytes = ByteArray(length).also(::readFully)
    return try { Json.decodeFromStream<T>(bytes.inputStream()) } finally { bytes.fill(0) }
}

private fun StorageSnapshot.attachmentIds() = messages.filter { it.kind != "text" }.map { it.id }.toSet()

/** Nothing is written to [target] unless the rows pass validation. */
internal suspend fun AppDatabase.writeArchive(target: OutputStream, password: CharArray, excludeVault: Boolean) {
    withReadTransaction {
        val all = snapshot(withMedia = false)
        val rows = if (excludeVault) all.copy(vaultNotes = emptyList()) else all
        val ids = extrasDao().mediaIds()
        rows.validatePortable(ids.toSet())
        val encrypted = StreamArchive.Output(target, password)
        val data = DataOutputStream(encrypted)
        data.writeBlock(rows, StreamArchive.MAX_RECORD_BYTES)
        data.writeInt(ids.size)
        for (id in ids) {
            data.writeBlock(TopicMedia(id, requireNotNull(extrasDao().attachment(id))), StreamArchive.MAX_MEDIA_BYTES)
        }
        encrypted.finish()
    }
}

/** Reads both container formats. Any failure rolls the whole restore back. */
internal suspend fun AppDatabase.readArchive(source: InputStream, password: CharArray) {
    val input = BufferedInputStream(source)
    input.mark(8)
    val head = ByteArray(5)
    DataInputStream(input).readFully(head)
    input.reset()
    if (head[4].toInt() == 1) {
        importRows(SecureArchive.decrypt(input, password))
        return
    }
    StreamArchive.Input(input, password).use { decrypted ->
        val data = DataInputStream(decrypted)
        val rows = data.readBlock<StorageSnapshot>(StreamArchive.MAX_RECORD_BYTES)
        val expected = rows.attachmentIds()
        require(rows.media.isEmpty())
        rows.validatePortable(expected)
        withWriteTransaction {
            if (!snapshot(withMedia = false).empty || extrasDao().mediaSize() != 0L) throw DestinationNotEmpty()
            insertRows(rows)
            val count = data.readInt()
            require(count == expected.size)
            val seen = mutableSetOf<String>()
            repeat(count) {
                val media = data.readBlock<TopicMedia>(StreamArchive.MAX_MEDIA_BYTES)
                require(media.id in expected && seen.add(media.id))
                extrasDao().insertMedia(listOf(media))
            }
            require(data.read() == -1)
            check(snapshot(withMedia = false) == rows.copy(schema = 7))
        }
    }
}
