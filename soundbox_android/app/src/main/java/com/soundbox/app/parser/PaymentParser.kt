package com.soundbox.app.parser

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

data class ParsedPayment(
    val amount: String,
    val sender: String?,
    val messageText: String,
)

object PaymentParser {
    private val amountPatterns = listOf(
        Regex("""(?i)(?:rs\.?|inr|₹)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)"""),
        Regex("""(?i)([0-9][0-9,]*(?:\.[0-9]{1,2})?)\s*(?:rs\.?|inr|₹)"""),
    )

    private val positiveKeywords = listOf(
        "credited",
        "credit",
        "received",
        "received from",
        "deposited",
        "payment received",
    )

    private val negativeKeywords = listOf(
        "debited",
        "sent",
        "withdrawn",
        "spent",
        "failed",
        "reversed",
        "declined",
    )

    fun parse(sender: String?, messageText: String): ParsedPayment? {
        val cleanedMessage = messageText.trim()
        if (cleanedMessage.isBlank()) {
            return null
        }

        val lowered = cleanedMessage.lowercase(Locale.US)
        if (negativeKeywords.any { lowered.contains(it) } && positiveKeywords.none { lowered.contains(it) }) {
            return null
        }

        if (positiveKeywords.none { lowered.contains(it) }) {
            return null
        }

        val amount = amountPatterns
            .asSequence()
            .mapNotNull { pattern -> pattern.find(cleanedMessage)?.groupValues?.getOrNull(1) }
            .map(::normalizeAmount)
            .firstOrNull()
            ?: return null

        val resolvedSender = sender?.trim().takeUnless { it.isNullOrBlank() } ?: "SMS"
        return ParsedPayment(amount = amount, sender = resolvedSender, messageText = cleanedMessage)
    }

    private fun normalizeAmount(rawAmount: String): String {
        return BigDecimal(rawAmount.replace(",", ""))
            .setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }
}
