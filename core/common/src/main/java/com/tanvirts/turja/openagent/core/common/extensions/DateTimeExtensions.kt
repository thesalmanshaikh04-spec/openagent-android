package com.tanvirts.turja.openagent.core.common.extensions

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

fun Instant.formatRelative(): String {
    val now = Instant.now()
    val minutes = ChronoUnit.MINUTES.between(this, now)
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 1440 -> "${minutes / 60}h ago"
        minutes < 10080 -> "${minutes / 1440}d ago"
        else -> formatDateString()
    }
}

fun Instant.formatDateString(): String =
    DateTimeFormatter.ofPattern("MMM d, yyyy")
        .format(LocalDateTime.ofInstant(this, ZoneId.systemDefault()))

fun Instant.formatTimeString(): String =
    DateTimeFormatter.ofPattern("h:mm a")
        .format(LocalDateTime.ofInstant(this, ZoneId.systemDefault()))

fun Instant.formatDateTimeString(): String =
    DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a")
        .format(LocalDateTime.ofInstant(this, ZoneId.systemDefault()))

fun Instant.isToday(): Boolean {
    val today = LocalDateTime.ofInstant(Instant.now(), ZoneId.systemDefault()).toLocalDate()
    val date = LocalDateTime.ofInstant(this, ZoneId.systemDefault()).toLocalDate()
    return today == date
}

fun Instant.isYesterday(): Boolean {
    val yesterday = LocalDateTime.ofInstant(
        Instant.now().minus(1, ChronoUnit.DAYS), ZoneId.systemDefault()
    ).toLocalDate()
    val date = LocalDateTime.ofInstant(this, ZoneId.systemDefault()).toLocalDate()
    return yesterday == date
}

fun Duration.formatDuration(): String {
    val hours = toHours()
    val minutes = toMinutesPart()
    val seconds = toSecondsPart()
    return when {
        hours > 0 -> "${hours}h ${minutes}m ${seconds}s"
        minutes > 0 -> "${minutes}m ${seconds}s"
        else -> "${seconds}s"
    }
}
