package com.lifeos.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class VaultNoteTest {
    private fun note(title: String = "t", body: String = "", created: Long = 10, updated: Long = 10) =
        VaultNote(VaultNoteId("n1"), title, body, created, updated)

    @Test
    fun emptyBodyIsAllowed() = assertEquals("", note(body = "").body)

    @Test
    fun blankTitleIsRejected() {
        assertFailsWith<IllegalArgumentException> { note(title = "  ") }
    }

    @Test
    fun updatedBeforeCreatedIsRejected() {
        assertFailsWith<IllegalArgumentException> { note(created = 10, updated = 9) }
    }

    @Test
    fun blankIdIsRejected() {
        assertFailsWith<IllegalArgumentException> { VaultNoteId(" ") }
    }
}
