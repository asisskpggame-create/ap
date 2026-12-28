package com.lifeos.feature.vault

import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId

data class VaultNoteFormInput(val title: String, val body: String)

enum class VaultNoteFormError { TITLE_REQUIRED }

sealed interface VaultNoteFormResult {
    data class Valid(val note: VaultNote) : VaultNoteFormResult
    data class Invalid(val errors: Set<VaultNoteFormError>) : VaultNoteFormResult
}

/**
 * P5-2l. Pure; the clock is an argument. The title is trimmed and must not be blank; the BODY is stored exactly as
 * typed (empty is fine, and no length limit has been decided; PROGRESS D-33).
 *
 * - New note ([existing] = null): uses [newId]; created = updated = now. The caller makes [newId] when the form
 *   OPENS, not on every submit, so a double tap cannot create two notes (same rule as the finance forms).
 * - Edit: keeps the id and createdAt; updatedAt = max(now, old updatedAt), so a clock that moved backwards can never
 *   make a note older than it already was (or older than its creation).
 */
fun validateVaultNoteForm(
    input: VaultNoteFormInput,
    newId: VaultNoteId,
    existing: VaultNote?,
    nowEpochMillis: Long,
): VaultNoteFormResult {
    val title = input.title.trim()
    if (title.isEmpty()) return VaultNoteFormResult.Invalid(setOf(VaultNoteFormError.TITLE_REQUIRED))
    val note = if (existing == null) {
        VaultNote(newId, title, input.body, nowEpochMillis, nowEpochMillis)
    } else {
        existing.copy(title = title, body = input.body, updatedAtEpochMillis = maxOf(nowEpochMillis, existing.updatedAtEpochMillis))
    }
    return VaultNoteFormResult.Valid(note)
}
