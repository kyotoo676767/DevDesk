package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun isoFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun fullDateFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    private fun shortDateFormatter(): SimpleDateFormat =
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    private fun dateTimeFormatter(): SimpleDateFormat =
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())

    fun todayIso(): String = isoFormatter().format(Date())

    fun offsetDaysIso(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return isoFormatter().format(cal.time)
    }

    fun formattedTodayHeader(): String = fullDateFormatter().format(Date())

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun formatTimestampShort(millis: Long): String =
        shortDateFormatter().format(Date(millis))

    fun formatTimestampDateTime(millis: Long): String =
        dateTimeFormatter().format(Date(millis))

    fun formatIsoDisplay(iso: String): String {
        if (iso.isBlank()) return "No due date"
        val today = todayIso()
        val tomorrow = offsetDaysIso(1)
        val yesterday = offsetDaysIso(-1)
        return when (iso) {
            today -> "Today"
            tomorrow -> "Tomorrow"
            yesterday -> "Yesterday"
            else -> runCatching {
                val parsed = isoFormatter().parse(iso)
                if (parsed != null) shortDateFormatter().format(parsed) else iso
            }.getOrDefault(iso)
        }
    }

    fun isTodayOrOverdue(iso: String): Boolean {
        if (iso.isBlank()) return false
        return iso <= todayIso()
    }

    fun isUpcoming(iso: String): Boolean {
        if (iso.isBlank()) return true
        return iso > todayIso()
    }
}
