package com.example.ui.util

import java.text.NumberFormat
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")

fun formatCompactNumber(num: Int): String {
    return when {
        num >= 1_000_000 -> {
            val v = num / 1_000_000.0
            val formatted = String.format(Locale.US, "%.1f", v).removeSuffix(".0")
            "${formatted}M"
        }
        num >= 1_000 -> {
            val v = num / 1_000.0
            val formatted = String.format(Locale.US, "%.1f", v).removeSuffix(".0")
            "${formatted}K"
        }
        else -> num.toString()
    }
}

fun formatIdr(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(idLocale)
    return "Rp${nf.format(amount)}"
}

fun formatPoints(points: Long): String {
    val nf = NumberFormat.getNumberInstance(idLocale)
    return nf.format(points)
}

fun formatIntId(num: Int): String {
    val nf = NumberFormat.getNumberInstance(idLocale)
    return nf.format(num)
}
