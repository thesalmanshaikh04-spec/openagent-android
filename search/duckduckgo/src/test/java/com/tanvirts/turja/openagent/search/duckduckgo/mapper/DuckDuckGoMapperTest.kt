package com.tanvirts.turja.openagent.search.duckduckgo.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the Jsoup-based mapper extracts results from a fixture HTML
 * matching DuckDuckGo's real HTML endpoint structure. Selectors mirror
 * `odysseus/services/search/providers.py:398-411`.
 */
class DuckDuckGoMapperTest {

    private val sampleHtml = """
        <!DOCTYPE html>
        <html>
        <body>
          <div class="results">
            <div class="result">
              <h2 class="result__title">
                <a class="result__a" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Fkotlin">
                  Kotlin Programming Language
                </a>
              </h2>
              <a class="result__snippet">Get started with Kotlin, concise and expressive.</a>
            </div>
            <div class="result">
              <h2 class="result__title">
                <a class="result__a" href="https://example.com/java">
                  Java Programming
                </a>
              </h2>
              <a class="result__snippet">Java is a class-based OO language.</a>
            </div>
            <div class="result">
              <!-- No anchor, should be skipped -->
              <h2 class="result__title">No link here</h2>
            </div>
            <div class="result">
              <h2 class="result__title">
                <a class="result__a" href="/l/?uddg=https%3A%2F%2Fpython.org">
                  Python.org
                </a>
              </h2>
              <a class="result__snippet">Welcome to Python.org.</a>
            </div>
          </div>
        </body>
        </html>
    """.trimIndent()

    @Test fun `extracts all valid results and skips anchor-less blocks`() {
        val response = DuckDuckGoMapper.toSearchResponse(
            html = sampleHtml,
            query = "programming languages",
            maxResults = 10,
        )
        assertEquals(3, response.results.size)
        assertEquals("programming languages", response.query)
    }

    @Test fun `redirect URLs are unwrapped`() {
        val response = DuckDuckGoMapper.toSearchResponse(
            html = sampleHtml,
            query = "test",
            maxResults = 10,
        )
        val urls = response.results.map { it.url }
        assertTrue("Protocol-relative redirect should be unwrapped", urls.contains("https://example.com/kotlin"))
        assertTrue("Root-relative redirect should be unwrapped", urls.contains("https://python.org"))
        assertTrue("Non-redirect URLs pass through", urls.contains("https://example.com/java"))
    }

    @Test fun `titles and snippets are extracted`() {
        val response = DuckDuckGoMapper.toSearchResponse(
            html = sampleHtml,
            query = "test",
            maxResults = 10,
        )
        val kotlin = response.results.first { it.url == "https://example.com/kotlin" }
        assertEquals("Kotlin Programming Language", kotlin.title)
        assertEquals("Get started with Kotlin, concise and expressive.", kotlin.snippet)
    }

    @Test fun `respects maxResults cap`() {
        val response = DuckDuckGoMapper.toSearchResponse(
            html = sampleHtml,
            query = "test",
            maxResults = 2,
        )
        assertEquals(2, response.results.size)
    }

    @Test fun `empty html returns empty results`() {
        val response = DuckDuckGoMapper.toSearchResponse(
            html = "",
            query = "anything",
            maxResults = 10,
        )
        assertTrue(response.results.isEmpty())
        assertEquals("anything", response.query)
    }

    @Test fun `blank html returns empty results`() {
        val response = DuckDuckGoMapper.toSearchResponse(
            html = "   ",
            query = "anything",
            maxResults = 10,
        )
        assertTrue(response.results.isEmpty())
    }
}
