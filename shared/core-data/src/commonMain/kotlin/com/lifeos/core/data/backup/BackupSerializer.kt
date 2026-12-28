package com.lifeos.core.data.backup

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject

/**
 * [BackupSnapshot] <-> UTF-8 JSON bytes (not yet encrypted; encryption is P1-6e/f).
 * Failures carry FIXED messages only: parser messages can quote file content (amounts, card digits), which must
 * never reach logs or UI (ROADMAP §6). An unknown version is rejected before anything else is read.
 */
object BackupSerializer {
    private val json = Json { encodeDefaults = true }

    fun encode(snapshot: BackupSnapshot): ByteArray =
        json.encodeToString(BackupDto.serializer(), snapshot.toDto()).encodeToByteArray()

    fun decode(bytes: ByteArray): AppResult<BackupSnapshot> {
        val root = try {
            json.parseToJsonElement(bytes.decodeToString(throwOnInvalidSequence = true)).jsonObject
        } catch (e: Exception) {
            return invalid()
        }
        val version = (root["version"] as? JsonPrimitive)?.intOrNull ?: return invalid()
        if (version != BackupSnapshot.CURRENT_VERSION) {
            return AppResult.Failure(AppError.Validation("Unsupported backup version"))
        }
        return try {
            AppResult.Success(json.decodeFromJsonElement(BackupDto.serializer(), root).toSnapshot())
        } catch (e: Exception) {
            invalid()
        }
    }

    private fun invalid(): AppResult<Nothing> = AppResult.Failure(AppError.Validation("Backup data is invalid"))
}
