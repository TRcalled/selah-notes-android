package com.trcalled.linknotes.core.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object FriendlyDateFormatter {
    private val shortMonthDay = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    private val monthDayYear = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())

    fun formatRelativeDate(epochMs: Long, today: LocalDate = LocalDate.now()): String {
        if (epochMs <= 0L) return ""
        val date = Instant.ofEpochMilli(epochMs)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> if (date.year == today.year) {
                date.format(shortMonthDay)
            } else {
                date.format(monthDayYear)
            }
        }
    }

    fun formatFullDate(epochMs: Long): String {
        if (epochMs <= 0L) return ""
        val date = Instant.ofEpochMilli(epochMs)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return date.format(monthDayYear)
    }
}
