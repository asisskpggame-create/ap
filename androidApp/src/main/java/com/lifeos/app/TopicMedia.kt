package com.lifeos.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaDataSource
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile

internal fun Context.photoMessage(uri: Uri): String {
    require(uri.scheme == "content")
    fun open() = requireNotNull(contentResolver.openInputStream(uri))
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, options) }
    require(options.outWidth > 0 && options.outHeight > 0)
    while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize.coerceAtLeast(1) > 1600) {
        options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
    }
    options.inJustDecodeBounds = false
    val orientation = runCatching { open().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) } }.getOrDefault(1)
    val source = requireNotNull(open().use { BitmapFactory.decodeStream(it, null, options) })
    val matrix = Matrix().apply {
        when (orientation) {
            2 -> setScale(-1f, 1f)
            3 -> setRotate(180f)
            4 -> setScale(1f, -1f)
            5 -> { setRotate(90f); postScale(-1f, 1f) }
            6 -> setRotate(90f)
            7 -> { setRotate(270f); postScale(-1f, 1f) }
            8 -> setRotate(270f)
        }
    }
    val image = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    try {
        val buffer = ByteArrayOutputStream()
        for (quality in listOf(84, 67, 48, 32)) {
            buffer.reset()
            check(image.compress(Bitmap.CompressFormat.JPEG, quality, buffer))
            if (buffer.size() <= 900_000) return Base64.encodeToString(buffer.toByteArray(), Base64.NO_WRAP)
        }
        error("Image too large")
    } finally {
        if (source !== image) source.recycle()
        image.recycle()
    }
}

internal fun decodePhoto(encoded: String, full: Boolean): Bitmap {
    val bytes = Base64.decode(encoded, Base64.NO_WRAP)
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    require(options.outWidth in 1..1601 && options.outHeight in 1..1601)
    options.inJustDecodeBounds = false
    options.inSampleSize = if (!full && maxOf(options.outWidth, options.outHeight) > 800) 2 else 1
    return requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options))
}

internal class VoiceCapture(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var recording: RandomAccessFile? = null

    @Suppress("DEPRECATION")
    fun start() {
        check(recorder == null)
        val file = File.createTempFile("topic-", ".m4a", context.cacheDir)
        try {
            val handle = RandomAccessFile(file, "rw")
            recording = handle
            // Only the open descriptors keep this private recording alive.
            check(file.delete())
            val mic = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            recorder = mic
            mic.setAudioSource(MediaRecorder.AudioSource.MIC)
            mic.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mic.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mic.setAudioSamplingRate(44100)
            mic.setAudioEncodingBitRate(48000)
            mic.setMaxDuration(121000)
            mic.setMaxFileSize(900000)
            mic.setOutputFile(handle.fd)
            mic.prepare()
            mic.start()
        } catch (e: Exception) {
            cancel()
            throw e
        }
    }

    fun finish(): String {
        val file = requireNotNull(recording)
        try {
            requireNotNull(recorder).stop()
            require(file.length() in 1..900000L)
            file.seek(0)
            val bytes = ByteArray(file.length().toInt())
            file.readFully(bytes)
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        } finally { cancel() }
    }

    fun cancel() {
        runCatching { recorder?.release() }
        recorder = null
        runCatching { recording?.close() }
        recording = null
    }
}

private class VoiceBytes(private val data: ByteArray) : MediaDataSource() {
    override fun getSize() = data.size.toLong()
    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (position < 0 || position >= data.size) return -1
        val length = minOf(size, data.size - position.toInt())
        data.copyInto(buffer, offset, position.toInt(), position.toInt() + length)
        return length
    }
    override fun close() { data.fill(0) }
}

internal fun MediaPlayer.loadVoice(encoded: String, done: (Boolean) -> Unit) {
    setDataSource(VoiceBytes(Base64.decode(encoded, Base64.NO_WRAP)))
    setOnPreparedListener { it.start() }
    setOnCompletionListener { done(true) }
    setOnErrorListener { _, _, _ -> done(false); true }
    prepareAsync()
}
