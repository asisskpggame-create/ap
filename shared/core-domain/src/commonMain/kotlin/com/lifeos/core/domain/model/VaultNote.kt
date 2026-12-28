package com.lifeos.core.domain.model

import kotlin.jvm.JvmInline

@JvmInline value class VaultNoteId(val value: String) { init { requireNotBlank(value, "VaultNoteId") } }

/**
 * A private note (P5-2c). This is the IN-MEMORY form: [title] and [body] are plaintext and must never be written
 * to the database, a backup or a log. Persistence stores only encrypted strings (`VaultNoteEntity`).
 * Times are epoch millis supplied by the caller (the domain has no clock).
 */
data class VaultNote(
    val id: VaultNoteId,
    val title: String,
    val body: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
) {
    init {
        requireNotBlank(title, "Vault note title")
        require(updatedAtEpochMillis >= createdAtEpochMillis) { "Vault note updatedAt must not be before createdAt" }
    }
}
