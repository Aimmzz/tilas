package com.aimcode.tilas.core.common

import kotlin.math.roundToLong

/**
 * Ukuran file untuk ditampilkan: "420 KB", "1,2 MB" (desimal mengikuti [decimalSeparator]). Satuan desimal
 * (1 KB = 1000 byte), sama dengan pengelola file Android.
 */
public object FileSizeFormatter {
    private const val KILO = 1000L

    public fun format(bytes: Long, decimalSeparator: Char): String {
        val value = bytes.coerceAtLeast(0)
        return when {
            value < KILO -> "$value B"
            value < KILO * KILO -> "${(value.toDouble() / KILO).roundToLong().coerceAtLeast(1)} KB"
            value < KILO * KILO * KILO -> "${oneDecimal(value.toDouble() / (KILO * KILO), decimalSeparator)} MB"
            else -> "${oneDecimal(value.toDouble() / (KILO * KILO * KILO), decimalSeparator)} GB"
        }
    }

    /** Satu angka desimal, tanpa ",0" di belakang. */
    private fun oneDecimal(value: Double, separator: Char): String {
        val tenths = (value * 10).roundToLong()
        val whole = tenths / 10
        val fraction = tenths % 10
        return if (fraction == 0L) whole.toString() else "$whole$separator$fraction"
    }
}
