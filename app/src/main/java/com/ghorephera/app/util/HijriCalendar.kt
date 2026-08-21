package com.ghorephera.app.util

import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

object HijriCalendar {
    private val months = listOf(
        "Muharram", "Safar", "Rabiʻ I", "Rabiʻ II", "Jumada I", "Jumada II",
        "Rajab", "Shaʻban", "Ramadan", "Shawwal", "Dhuʻl-Qiʻdah", "Dhuʻl-Hijjah"
    )

    fun fromEpochMilli(epochMilli: Long, zone: java.time.ZoneId = java.time.ZoneId.systemDefault()): HijrahDate {
        val local = java.time.Instant.ofEpochMilli(epochMilli).atZone(zone).toLocalDate()
        return HijrahChronology.INSTANCE.date(local)
    }

    fun formatLong(hijri: HijrahDate): String {
        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val month = months[hijri.get(ChronoField.MONTH_OF_YEAR) - 1]
        val year = hijri.get(ChronoField.YEAR)
        return "$day $month $year"
    }

    fun ramadanDayOfMonth(hijri: HijrahDate): Int? {
        return if (hijri.get(ChronoField.MONTH_OF_YEAR) == 9) hijri.get(ChronoField.DAY_OF_MONTH) else null
    }

    fun lengthOfRamadan(year: Int): Int =
        HijrahChronology.INSTANCE.date(year, 9, 1).lengthOfMonth()

    fun gregorianLabel(epochMilli: Long, zone: java.time.ZoneId = java.time.ZoneId.systemDefault()): String {
        val dt = java.time.Instant.ofEpochMilli(epochMilli).atZone(zone)
        val day = dt.format(DateTimeFormatter.ofPattern("EEE d MMMM uuuu", Locale.ENGLISH))
        val time = dt.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH))
        return "$day · $time departure"
    }
}
