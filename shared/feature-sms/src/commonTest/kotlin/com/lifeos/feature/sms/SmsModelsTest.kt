package com.lifeos.feature.sms

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SmsModelsTest {
    @Test
    fun defaultSendersAreTrimmedAndWithoutSpaces() {
        for (bank in BankType.entries) {
            for (sender in bank.defaultSenders) {
                assertTrue(sender.isNotEmpty() && sender == sender.trim() && sender.none { it.isWhitespace() }, "$bank: '$sender'")
            }
        }
    }

    @Test
    fun unknownAndCustomBanksHaveNoDefaultSenders() {
        assertTrue(BankType.UNKNOWN.defaultSenders.isEmpty())
        assertTrue(BankType.CUSTOM.defaultSenders.isEmpty())
    }

    @Test
    fun legacyMelliSendersAreKeptInOrder() {
        assertEquals(listOf("98300017", "986000", "6000"), BankType.MELLI.defaultSenders)
    }

    @Test
    fun directionSetIsTheLegacyOneAndUnknownIsLast() { // adding or removing a direction must be a conscious change
        assertEquals(
            listOf("WITHDRAWAL", "PURCHASE", "DEPOSIT", "TRANSFER_POL", "TRANSFER_PAYA", "TRANSFER_CARD", "UNKNOWN"),
            SmsTransactionDirection.entries.map { it.name },
        )
    }

    @Test
    fun currencyUnitsAreRialTomanUnknown() {
        assertEquals(listOf("RIAL", "TOMAN", "UNKNOWN"), DetectedCurrencyUnit.entries.map { it.name })
    }
}
