package com.tanvirts.turja.openagent.search.ranking.scoring

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Scores how recent a result is: `1.0` for ≤7 days old, `0.0` for ≥30 days,
 * linear in between. Direct port of `recency_score` in
 * `odysseus/services/search/ranking.py:20-45`.
 *
 * Accepts ISO-8601 strings (date-only, datetime, or datetime-with-offset);
 * returns `0.0` for blank/unparseable input.
 */
object RecencyScore {

    private val FORMATTERS = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,                   // yyyy-MM-dd
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,              // yyyy-MM-dd'T'HH:mm:ss
        DateTimeFormatter.ISO_OFFSET_DATE_TIME,             // with offset
        DateTimeFormatter.ISO_INSTANT,                      // with zone, UTC
    )

    fun score(ageStr: String?, now: Instant = Instant.now()): Float {
        if (ageStr.isNullOrBlank()) return 0f
        val published = parse(ageStr) ?: return 0f
        val daysOld = Duration.between(published, now).toDays()
        return when {
            daysOld <= 7L -> 1f
            daysOld >= 30L -> 0f
            else -> (30f - daysOld.toFloat()) / 23f
        }
    }

    private fun parse(value: String): Instant? {
        val trimmed = value.trim()
        // Try the most common shapes in order.
        for (formatter in FORMATTERS) {
            try {
                return when (formatter) {
                    DateTimeFormatter.ISO_LOCAL_DATE ->
                        LocalDate.parse(trimmed, formatter)
                            .atStartOfDay(ZoneOffset.UTC).toInstant()
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME ->
                        LocalDateTime.parse(trimmed, formatter)
                            .toInstant(ZoneOffset.UTC)
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME ->
                        ZonedDateTime.parse(trimmed, formatter).toInstant()
                    else -> Instant.from(formatter.parse(trimmed))
                }
            } catch (_: DateTimeParseException) {
                // try next formatter
            }
        }
        return null
    }
}
