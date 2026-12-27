package com.example.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InrFormatter {
    /**
     * Formats an integer rupee amount using Indian numbering commas:
     * 125000 -> "1,25,000", 1234567 -> "12,34,567"
     */
    fun format(amount: Int): String {
        val isNegative = amount < 0
        val digits = kotlin.math.abs(amount.toLong()).toString()
        val formatted = if (digits.length <= 3) {
            digits
        } else {
            val lastThree = digits.takeLast(3)
            val rest = digits.dropLast(3)
            val sb = StringBuilder()
            var count = 0
            for (i in rest.length - 1 downTo 0) {
                sb.append(rest[i])
                count++
                if (count == 2 && i != 0) {
                    sb.append(',')
                    count = 0
                }
            }
            sb.reverse().append(',').append(lastThree).toString()
        }
        return if (isNegative) "-$formatted" else formatted
    }

    fun formatWithSymbol(amount: Int): String = "₹${format(amount)}"

    fun formatRs(amount: Int): String = "Rs. ${format(amount)}"

    private val ONES = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val TENS = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private fun twoDigits(n: Int): String {
        return when {
            n == 0 -> ""
            n < 20 -> ONES[n]
            n % 10 == 0 -> TENS[n / 10]
            else -> "${TENS[n / 10]} ${ONES[n % 10]}"
        }
    }

    private fun threeDigits(n: Int): String {
        val hundred = n / 100
        val rem = n % 100
        return buildString {
            if (hundred > 0) {
                append(ONES[hundred]).append(" Hundred")
                if (rem > 0) append(' ')
            }
            if (rem > 0) {
                append(twoDigits(rem))
            }
        }
    }

    /**
     * Converts integer rupees to Indian words (Crore, Lakh, Thousand, Hundred).
     */
    fun toWords(amount: Int): String {
        if (amount == 0) return "Rupees Zero Only"
        val value = kotlin.math.abs(amount.toLong())
        val crore = (value / 10_000_000L).toInt()
        val lakh = ((value % 10_000_000L) / 100_000L).toInt()
        val thousand = ((value % 100_000L) / 1_000L).toInt()
        val remainder = (value % 1_000L).toInt()

        val parts = mutableListOf<String>()
        if (crore > 0) parts.add("${twoDigits(crore)} Crore")
        if (lakh > 0) parts.add("${twoDigits(lakh)} Lakh")
        if (thousand > 0) parts.add("${twoDigits(thousand)} Thousand")
        if (remainder > 0) parts.add(threeDigits(remainder))

        val prefix = if (amount < 0) "Minus " else ""
        return "${prefix}Rupees ${parts.joinToString(" ")} Only"
    }

    fun formatDate(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(millis))
    }

    fun formatDateShort(millis: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(Date(millis))
    }

    fun sanitizeIndianMobile(input: String): String {
        val digits = input.filter { it.isDigit() }
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
            digits.length == 11 && digits.startsWith("0") -> digits.drop(1)
            else -> digits
        }
    }
}
