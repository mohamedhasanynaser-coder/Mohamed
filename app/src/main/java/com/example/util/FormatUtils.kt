package com.example.util

import java.util.Locale
import kotlin.math.abs

object FormatUtils {

    fun decimal(value: Double, places: Int = 2): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        return String.format(Locale.US, "%.${places}f", safe)
    }

    fun percent(value: Double, places: Int = 2): String = "${decimal(value, places)}%"

    fun energy(value: Double): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        return String.format(Locale.US, "%,.0f", safe)
    }

    fun weight(value: Double): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        return if (abs(safe - safe.toLong()) < 0.005) {
            String.format(Locale.US, "%,.0f", safe)
        } else {
            String.format(Locale.US, "%,.2f", safe).trimEnd('0').trimEnd('.')
        }
    }

    fun money(value: Double): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        return String.format(Locale.US, "%,.2f", safe)
    }

    fun parseNumber(input: String): Double {
        val normalized = input
            .trim()
            .replace('٠', '0')
            .replace('١', '1')
            .replace('٢', '2')
            .replace('٣', '3')
            .replace('٤', '4')
            .replace('٥', '5')
            .replace('٦', '6')
            .replace('٧', '7')
            .replace('٨', '8')
            .replace('٩', '9')
            .replace('٫', '.')
            .replace('،', '.')
            .replace(',', '.')
        return normalized.toDoubleOrNull() ?: 0.0
    }
}
