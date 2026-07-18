package com.tanvirts.turja.openagent.search.ranking.dedup

import org.junit.Assert.assertEquals
import org.junit.Test

class UrlNormalizerTest {

    @Test fun `strips trailing slash`() {
        assertEquals(
            "https://example.com/page",
            UrlNormalizer.normalize("https://example.com/page/"),
        )
    }

    @Test fun `strips www prefix`() {
        assertEquals(
            "https://example.com/page",
            UrlNormalizer.normalize("https://www.example.com/page"),
        )
    }

    @Test fun `strips fragment`() {
        assertEquals(
            "https://example.com/page",
            UrlNormalizer.normalize("https://example.com/page#section"),
        )
    }

    @Test fun `sorts query params so different orders collide`() {
        val a = UrlNormalizer.normalize("https://example.com/search?a=1&b=2")
        val b = UrlNormalizer.normalize("https://example.com/search?b=2&a=1")
        assertEquals(a, b)
    }

    @Test fun `trailing slash and www together`() {
        assertEquals(
            "http://example.com/foo",
            UrlNormalizer.normalize("http://www.example.com/foo/"),
        )
    }

    @Test fun `https and http are NOT collapsed`() {
        // Scheme is preserved on purpose — different schemes can be different
        // content. Only the host/path/query are canonicalised.
        val https = UrlNormalizer.normalize("https://example.com")
        val http = UrlNormalizer.normalize("http://example.com")
        // They differ only by scheme.
        assertEquals("https", https.substringBefore("://"))
        assertEquals("http", http.substringBefore("://"))
    }

    @Test fun `empty input returns empty`() {
        assertEquals("", UrlNormalizer.normalize(""))
        assertEquals("", UrlNormalizer.normalize("   "))
    }

    @Test fun `host is lowercased`() {
        assertEquals(
            "https://example.com/",
            UrlNormalizer.normalize("HTTPS://EXAMPLE.COM/"),
        )
    }
}
