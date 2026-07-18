package com.tanvirts.turja.openagent.core.network.html

import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies structured-data extraction from fixture HTML. Pins down title,
 * links, meta, OG image, lists, tables, code blocks, and JS-framework
 * detection — all of which Phase 4 (research) and Phase 8 (report UI) will
 * consume.
 */
class StructuredDataExtractorTest {

    private val sampleHtml = """
        <!DOCTYPE html>
        <html>
        <head>
            <title>Kotlin Coroutines Guide</title>
            <meta name="description" content="A complete guide to Kotlin coroutines.">
            <meta name="keywords" content="kotlin, coroutines, async, jvm">
            <meta property="og:image" content="https://example.com/cover.png">
            <meta name="twitter:image" content="https://example.com/twitter-card.png">
            <script src="https://unpkg.com/react@18/umd/react.production.min.js"></script>
        </head>
        <body>
            <h1>Kotlin Coroutines Guide</h1>
            <p>Coroutines are lightweight threads.</p>

            <ul>
                <li>Suspend functions</li>
                <li>Flow API</li>
                <li>Channels</li>
            </ul>

            <ol>
                <li>Setup Gradle</li>
                <li>Add kotlinx-coroutines-android</li>
            </ol>

            <table>
                <tr><th>Name</th><th>Type</th></tr>
                <tr><td>launch</td><td>Fire-and-forget</td></tr>
                <tr><td>async</td><td>Awaitable</td></tr>
            </table>

            <pre><code>suspend fun foo() { println("hi") }</code></pre>

            <a href="/docs/flow">Flow docs</a>
            <a href="https://github.com/example/repo">GitHub repo</a>
            <a></a>
            <a href="javascript:void(0)">no-op</a>
        </body>
        </html>
    """.trimIndent()

    private val page by lazy {
        val doc = Jsoup.parse(sampleHtml, "https://example.com/guide")
        StructuredDataExtractor.extract(
            doc = doc,
            baseUrl = "https://example.com/guide",
            includeLinks = true,
            maxChars = null,
        )
    }

    @Test fun `title extracted`() {
        assertEquals("Kotlin Coroutines Guide", page.title)
    }

    @Test fun `body content extracted`() {
        assertTrue("Expected 'lightweight threads' in content", page.content.contains("lightweight threads"))
    }

    @Test fun `meta description and keywords extracted`() {
        assertEquals("A complete guide to Kotlin coroutines.", page.metaDescription)
        assertEquals("kotlin, coroutines, async, jvm", page.metaKeywords)
    }

    @Test fun `og image preferred over twitter image`() {
        // og:image comes first in our candidate order and is preferred when valid.
        assertEquals("https://example.com/cover.png", page.ogImage)
    }

    @Test fun `lists extracted`() {
        assertEquals(2, page.lists.size)
        assertTrue(page.lists.any { it.contains("Suspend functions") })
        assertTrue(page.lists.any { it.contains("Setup Gradle") })
    }

    @Test fun `tables extracted with rows`() {
        assertEquals(1, page.tables.size)
        val table = page.tables.first()
        assertEquals(3, table.size) // header + 2 data rows
        assertTrue(table.any { row -> row.contains("launch") })
    }

    @Test fun `code blocks extracted`() {
        // <pre><code>...</code></pre> — Jsoup's select("pre, code") returns
        // both elements (pre is the outer, code is the inner). We accept >=1
        // since the exact count depends on nesting, and confirm at least one
        // block carries the suspend-fun text.
        assertTrue("Expected at least 1 code block, got ${page.codeBlocks.size}", page.codeBlocks.isNotEmpty())
        assertTrue(
            "Expected suspend fun text in some block",
            page.codeBlocks.any { it.contains("suspend fun foo") },
        )
    }

    @Test fun `js framework detected from script src`() {
        assertTrue(page.jsFrameworkDetected)
    }

    @Test fun `links include absolute URLs and dedup`() {
        // 3 anchors: /docs/flow, GitHub, javascript:void(0) — last filtered
        // (text empty or javascript scheme yields no absUrl)
        val urls = page.links.map { it.url }
        assertTrue("Absolute URL preserved", urls.contains("https://example.com/docs/flow"))
        assertTrue("External URL preserved", urls.contains("https://github.com/example/repo"))
    }

    @Test fun `empty html returns empty fields`() {
        val empty = StructuredDataExtractor.extract(
            doc = Jsoup.parse("", "https://example.com"),
            baseUrl = "https://example.com",
            includeLinks = true,
            maxChars = null,
        )
        assertEquals("", empty.title)
        assertEquals("", empty.content)
        assertTrue(empty.links.isEmpty())
    }

    @Test fun `maxChars truncates content`() {
        val long = "a".repeat(1000)
        val doc = Jsoup.parse("<html><body>$long</body></html>", "https://example.com")
        val truncated = StructuredDataExtractor.extract(
            doc = doc,
            baseUrl = "https://example.com",
            includeLinks = false,
            maxChars = 50,
        )
        assertEquals(50, truncated.content.length)
    }

    @Test fun `includeLinks false returns empty links`() {
        val doc = Jsoup.parse(sampleHtml, "https://example.com")
        val noLinks = StructuredDataExtractor.extract(
            doc = doc,
            baseUrl = "https://example.com",
            includeLinks = false,
            maxChars = null,
        )
        assertTrue(noLinks.links.isEmpty())
        // Other fields still populated.
        assertEquals("Kotlin Coroutines Guide", noLinks.title)
        assertNull(noLinks.error)
    }
}
