package com.lifeos.app.security

import android.content.Context
import android.util.AtomicFile
import com.lifeos.core.data.DeviceKeys
import com.lifeos.core.data.DeviceKeys.Purpose.BIOMETRIC
import com.lifeos.core.data.DeviceKeys.Purpose.LOGIN
import com.lifeos.core.data.LoginRecord
import com.lifeos.core.data.PasswordKeys
import java.io.File
import javax.crypto.Cipher

/** All calls are serialized by SecurityModel. No secrets are placed in saved state. */
internal class Credentials(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "login.v1"))

    fun configured(): Boolean {
        val present = file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()
        check(present || !DeviceKeys.exists(LOGIN))
        return present
    }

    fun biometricEnabled() = read().biometric.isNotEmpty() && DeviceKeys.exists(BIOMETRIC)

    fun enroll(password: CharArray) {
        check(!configured())
        replace(password)
    }

    fun change(current: CharArray, next: CharArray) {
        verify(current)
        replace(next)
    }

    private fun replace(password: CharArray) {
        write(LoginRecord.enroll(password))
        if (DeviceKeys.exists(BIOMETRIC)) DeviceKeys.removeBiometric()
    }

    fun verify(password: CharArray) = read().verify(password, System.currentTimeMillis(), ::write)

    fun disable(current: CharArray) {
        verify(current)
        write(read().withBiometric(byteArrayOf()))
        DeviceKeys.removeBiometric()
    }

    fun prepareBiometric(current: CharArray?): Cipher {
        if (current == null) return DeviceKeys.decryptor(BIOMETRIC, read().biometric)
        verify(current)
        if (DeviceKeys.exists(BIOMETRIC)) DeviceKeys.removeBiometric()
        return DeviceKeys.encryptor(BIOMETRIC)
    }

    fun completeBiometric(cipher: Cipher, enrolling: Boolean) {
        val record = read()
        if (enrolling) {
            val challenge = PasswordKeys.randomBytes(32)
            write(record.withBiometric(DeviceKeys.seal(cipher, challenge)))
            challenge.fill(0)
        } else {
            // doFinal authenticates the stored GCM tag with the per-use biometric key.
            val challenge = DeviceKeys.open(cipher, record.biometric)
            check(challenge.size == 32)
            challenge.fill(0)
            write(record.withBiometric(record.biometric))
        }
    }

    private fun read(): LoginRecord {
        val sealed = file.readFully()
        val raw = DeviceKeys.open(DeviceKeys.decryptor(LOGIN, sealed), sealed)
        return try { LoginRecord.decode(raw) } finally { raw.fill(0) }
    }

    private fun write(record: LoginRecord) {
        val raw = record.encode()
        val sealed = try { DeviceKeys.seal(DeviceKeys.encryptor(LOGIN), raw) } finally { raw.fill(0) }
        val stream = file.startWrite()
        try {
            stream.write(sealed)
            file.finishWrite(stream)
        } catch (e: Exception) {
            file.failWrite(stream)
            throw e
        }
        check(file.readFully().contentEquals(sealed))
    }
}
