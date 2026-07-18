package com.tanvirts.turja.openagent.search.ranking.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class TitleScoreTest {

    @Test fun `returns 1 when all query terms match`() {
        val score = TitleScore.score("kotlin coroutines", "Kotlin Coroutines Guide")
        assertEquals(1f, score, 0.001f)
    }

    @Test fun `returns 0 when no terms match`() {
        val score = TitleScore.score("kotlin coroutines", "Java Streams Tutorial")
        assertEquals(0f, score, 0.001f)
    }

    @Test fun `word boundary prevents substring false positive`() {
        // "us" must not match inside "business"
        val score = TitleScore.score("us travel rules", "Business Travel Rules")
        // 3 query terms (us, travel, rules); "us" must NOT match inside
        // "business", so only 2/3 match.
        assertEquals(2f / 3f, score, 0.001f)
    }

    @Test fun `empty query returns 0`() {
        assertEquals(0f, TitleScore.score("", "anything"), 0.001f)
    }
}

class SnippetScoreTest {

    @Test fun `longer snippet with more terms scores higher`() {
        val short = SnippetScore.score("kotlin", "Kotlin.")
        val long = SnippetScore.score("kotlin", "Kotlin is a concise JVM language with strong tooling.")
        assertTrue("Expected long snippet to score higher: $short vs $long", long > short)
    }

    @Test fun `empty snippet returns 0`() {
        assertEquals(0f, SnippetScore.score("kotlin", ""), 0.001f)
    }
}

class DomainAuthorityScoreTest {

    @Test fun `trusted news outlets score 1`() {
        assertEquals(1f, DomainAuthorityScore.score("https://apnews.com/article"), 0.001f)
        assertEquals(1f, DomainAuthorityScore.score("https://www.bbc.com/news"), 0.001f)
    }

    @Test fun `gov and edu score 1`() {
        assertEquals(1f, DomainAuthorityScore.score("https://cdc.gov/covid"), 0.001f)
        assertEquals(1f, DomainAuthorityScore.score("https://mit.edu/ai"), 0.001f)
    }

    @Test fun `org scores 0_7`() {
        assertEquals(0.7f, DomainAuthorityScore.score("https://example.org/page"), 0.001f)
    }

    @Test fun `com scores 0_4`() {
        assertEquals(0.4f, DomainAuthorityScore.score("https://blog.example.com/post"), 0.001f)
    }
}

class RecencyScoreTest {

    @Test fun `null or blank returns 0`() {
        assertEquals(0f, RecencyScore.score(null), 0.001f)
        assertEquals(0f, RecencyScore.score(""), 0.001f)
        assertEquals(0f, RecencyScore.score("   "), 0.001f)
    }

    @Test fun `unparseable returns 0`() {
        assertEquals(0f, RecencyScore.score("not a date"), 0.001f)
    }

    @Test fun `less than 7 days old returns 1`() {
        val now = Instant.parse("2026-07-18T12:00:00Z")
        val fiveDaysAgo = "2026-07-13T12:00:00Z"
        assertEquals(1f, RecencyScore.score(fiveDaysAgo, now), 0.001f)
    }

    @Test fun `more than 30 days old returns 0`() {
        val now = Instant.parse("2026-07-18T12:00:00Z")
        val sixtyDaysAgo = "2026-05-19T12:00:00Z"
        assertEquals(0f, RecencyScore.score(sixtyDaysAgo, now), 0.001f)
    }

    @Test fun `between 7 and 30 days interpolates linearly`() {
        val now = Instant.parse("2026-07-18T12:00:00Z")
        // 15 days old → (30-15)/23 ≈ 0.652
        val fifteenDaysAgo = now.minus(15, ChronoUnit.DAYS).toString()
        val score = RecencyScore.score(fifteenDaysAgo, now)
        assertTrue("Expected score in (0, 1), got $score", score in 0.01f..0.99f)
    }

    @Test fun `date-only format parses`() {
        val now = Instant.parse("2026-07-18T12:00:00Z")
        val score = RecencyScore.score("2026-07-15", now)
        assertEquals(1f, score, 0.001f)
    }
}
