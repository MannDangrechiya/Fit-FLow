package com.example.ui.components

import java.util.Locale
import kotlin.math.roundToInt

object FormatUtils {
    private const val KG_TO_LB = 2.20462f

    fun formatWeight(weightKg: Float, useKg: Boolean): String {
        return if (useKg) {
            String.format(Locale.US, "%.1f kg", weightKg)
        } else {
            String.format(Locale.US, "%.1f lb", weightKg * KG_TO_LB)
        }
    }

    fun formatWeightValue(weightKg: Float, useKg: Boolean): Float {
        return if (useKg) weightKg else weightKg * KG_TO_LB
    }

    fun inputToKg(value: Float, useKg: Boolean): Float {
        return if (useKg) value else value / KG_TO_LB
    }

    fun formatHeight(heightCm: Float, useKg: Boolean): String {
        return if (useKg) {
            "${heightCm.roundToInt()} cm"
        } else {
            val totalInches = (heightCm / 2.54f).roundToInt()
            val feet = totalInches / 12
            val inches = totalInches % 12
            "$feet'$inches\""
        }
    }

    fun cmToFeetAndInches(heightCm: Float): Pair<Int, Int> {
        val totalInches = (heightCm / 2.54f).roundToInt()
        return (totalInches / 12) to (totalInches % 12)
    }

    fun feetInchesToCm(feet: Int, inches: Int): Float {
        return (feet * 12 + inches) * 2.54f
    }

    fun formatDuration(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format(Locale.US, "%d:%02d", m, s)
    }
}
