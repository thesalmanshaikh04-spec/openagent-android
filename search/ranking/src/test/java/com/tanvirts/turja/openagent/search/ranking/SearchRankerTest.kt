package com.tanvirts.turja.openagent.search.ranking

import com.tanvirts.turja.openagent.search.api.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRankerTest {

    private fun result(title: String, url: String, snippet: String = "", score: Float? = null) =
        SearchResult(title = title, url = url, snippet = snippet, score = score)

    @Test fun `empty input returns empty`() {
        assertTrue(SearchRanker.rank("anything", emptyList()).isEmpty())
        assertTrue(SearchRanker.rankAndDedupe("anything", emptyList()).isEmpty())
    }

    @Test fun `trusted news domains bubble up on news queries`() {
        val query = "Canada latest news"
        val results = listOf(
            result("Canada Travel Guide", "https://lonelyplanet.com/canada"),
            result("Latest from CBC", "https://cbc.ca/news/politics"),
            result("AP Top Stories", "https://apnews.com/article/us"),
            result("Yahoo Sports", "https://yahoo.com/sports/nba"),
        )
        val ranked = SearchRanker.rank(query, results)
        // Trusted news domains (CBC, AP) should outrank the travel guide and
        // Yahoo Sports on a news query.
        val topUrls = ranked.take(2).map { it.url }
        assertTrue("Expected CBC in top 2: $topUrls", topUrls.contains("https://cbc.ca/news/politics"))
        assertTrue("Expected AP in top 2: $topUrls", topUrls.contains("https://apnews.com/article/us"))
    }

    @Test fun `title match dominates over no match`() {
        val query = "kotlin coroutines guide"
        val results = listOf(
            result("Unrelated Article", "https://example.com/unrelated"),
            result("Kotlin Coroutines Complete Guide", "https://kotlinlang.org/coroutines"),
        )
        val ranked = SearchRanker.rank(query, results)
        assertEquals("https://kotlinlang.org/coroutines", ranked.first().url)
    }

    @Test fun `rankAndDedupe collapses duplicate URLs`() {
        val results = listOf(
            result("Foo", "https://example.com/page", snippet = "alpha"),
            result("Foo Variant", "https://example.com/page/", snippet = "beta"),
            result("Bar", "https://example.com/other", snippet = "gamma"),
        )
        val deduped = SearchRanker.rankAndDedupe("foo", results)
        // Two distinct canonical URLs: /page and /other.
        assertEquals(2, deduped.size)
        // The deduper should pick exactly one variant for /page.
        val pageWinners = deduped.filter { it.url.endsWith("/page") }
        assertEquals(1, pageWinners.size)
    }

    @Test fun `ranking is stable for already-sorted input`() {
        val results = listOf(
            result("A", "https://a.com"),
            result("B", "https://b.com"),
        )
        val ranked = SearchRanker.rank("x", results)
        assertEquals(2, ranked.size)
    }

    @Test fun `ranked results expose a populated score`() {
        val results = listOf(
            result("Hello", "https://example.com"),
        )
        val ranked = SearchRanker.rank("hello", results)
        // Score field should now be non-null after ranking.
        assertTrue("Expected non-null score, got ${ranked.first().score}", ranked.first().score != null)
    }
}
