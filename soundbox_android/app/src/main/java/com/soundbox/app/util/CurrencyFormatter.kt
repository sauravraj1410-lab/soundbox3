package com.soundbox.app.util

import java.math.BigDecimal
import java.math.RoundingMode

object CurrencyFormatter {
    fun format(amount: String): String = "₹${normalize(amount)}"

    fun plainAmount(amount: String): String = normalize(amount)

    private fun normalize(amount: String): String {
        return BigDecimal(amount)
            .setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }
}
