package com.lifeos.feature.vault

import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import kotlin.test.Test
import kotlin.test.assertEquals

class VaultNoteFormTest {
    private val newId = VaultNoteId("new")
    private val old = VaultNote(VaultNoteId("old"), "قدیمی", "متن قدیمی", createdAtEpochMillis = 100, updatedAtEpochMillis = 200)

    private fun valid(result: VaultNoteFormResult): VaultNote = (result as VaultNoteFormResult.Valid).note

    @Test
    fun blankTitleIsRequired() {
        for (title in listOf("", "   ", "\n\t")) {
            assertEquals(
                VaultNoteFormResult.Invalid(setOf(VaultNoteFormError.TITLE_REQUIRED)),
                validateVaultNoteForm(VaultNoteFormInput(title, "x"), newId, null, 5),
            )
        }
    }

    @Test
    fun newNoteUsesTheNewIdAndOneTimestamp() {
        val note = valid(validateVaultNoteForm(VaultNoteFormInput("  عنوان  ", "متن"), newId, null, 500))
        assertEquals(VaultNote(newId, "عنوان", "متن", 500, 500), note)
    }

    @Test
    fun bodyIsKeptExactlyAndMayBeEmpty() {
        assertEquals("  a\n b ", valid(validateVaultNoteForm(VaultNoteFormInput("t", "  a\n b "), newId, null, 1)).body)
        assertEquals("", valid(validateVaultNoteForm(VaultNoteFormInput("t", ""), newId, null, 1)).body)
    }

    @Test
    fun editKeepsIdAndCreatedAtAndMovesUpdatedAtForward() {
        val note = valid(validateVaultNoteForm(VaultNoteFormInput("جدید", "متن جدید"), newId, old, 900))
        assertEquals(VaultNote(old.id, "جدید", "متن جدید", 100, 900), note)
    }

    @Test
    fun editWithAClockBehindTheLastUpdateNeverGoesBackwards() {
        val note = valid(validateVaultNoteForm(VaultNoteFormInput("t", "b"), newId, old, 150))
        assertEquals(200, note.updatedAtEpochMillis)
        assertEquals(100, note.createdAtEpochMillis)
    }

    @Test
    fun invalidEditChangesNothing() {
        assertEquals(
            VaultNoteFormResult.Invalid(setOf(VaultNoteFormError.TITLE_REQUIRED)),
            validateVaultNoteForm(VaultNoteFormInput(" ", "b"), newId, old, 900),
        )
    }
}
