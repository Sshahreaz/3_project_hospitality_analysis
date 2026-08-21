package com.ghorephera.app.util

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class CountdownParts(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isPast: Boolean
)

fun tickerFlow(): Flow<Instant> = flow {
    while (true) {
        emit(Instant.now())
        delay(1_000)
    }
}

fun remainingUntil(targetEpochMilli: Long, now: Instant = Instant.now()): CountdownParts {
    val duration = Duration.between(now, Instant.ofEpochMilli(targetEpochMilli))
    if (duration.isNegative || duration.isZero) return CountdownParts(0, 0, 0, 0, true)
    val days = duration.toDays()
    val hours = duration.minusDays(days).toHours()
    val minutes = duration.minusDays(days).minusHours(hours).toMinutes()
    val seconds = duration.minusDays(days).minusHours(hours).minusMinutes(minutes).seconds
    return CountdownParts(days, hours, minutes, seconds, false)
}

fun iftarsRemaining(
    now: Instant,
    departEpochMilli: Long,
    maghribHHmm: String,
    zone: ZoneId = ZoneId.systemDefault()
): Int {
    val maghrib = runCatching { LocalTime.parse(maghribHHmm) }.getOrElse { LocalTime.of(18, 20) }
    var cursor = now.atZone(zone).toLocalDate()
    val last = Instant.ofEpochMilli(departEpochMilli).atZone(zone).toLocalDate()
    var count = 0
    while (!cursor.isAfter(last)) {
        val instant = LocalDateTime.of(cursor, maghrib).atZone(zone).toInstant()
        if (instant.isAfter(now) && !instant.isAfter(Instant.ofEpochMilli(departEpochMilli))) count++
        cursor = cursor.plusDays(1)
    }
    return count
}

fun formatCompactDuration(parts: CountdownParts): String {
    fun pad(n: Long) = n.toString().padStart(2, '0')
    return "${pad(parts.hours)}h ${pad(parts.minutes)}m ${pad(parts.seconds)}s"
}
