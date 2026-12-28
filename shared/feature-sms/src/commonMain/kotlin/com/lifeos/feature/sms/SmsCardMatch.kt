package com.lifeos.feature.sms

/**
 * Picks the registered card a message belongs to, among the cards of its sender. Bank messages often
 * carry no card number (or an account number), so a sender with a single card is enough (D-48).
 * With several cards the number must equal exactly one card's last four digits; otherwise null.
 */
fun <T> matchCard(cards: List<T>, found: String?, lastFourOf: (T) -> String): T? =
    cards.singleOrNull() ?: cards.singleOrNull { lastFourOf(it) == found }
