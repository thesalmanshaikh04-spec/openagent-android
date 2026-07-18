package com.tanvirts.turja.openagent.search.duckduckgo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Direct port of `odysseus/tests/test_ddg_redirect_resolution.py` and
 * `tests/test_service_search_provider_guards.py:test_service_ddg_redirect_ignores_lookalike_hosts`.
 *
 * These tests pin down the security-critical invariant: a lookalike host
 * must NOT trigger a redirect unwrap, otherwise a malicious result link
 * like `https://duckduckgo.com.evil.com/l/?uddg=https://attacker.example`
 * would be silently rewritten to its embedded target.
 */
class DuckDuckGoRedirectResolverTest {

    // ── isDuckDuckGoHost ────────────────────────────────────────────────────

    @Test fun `exact host matches`() {
        assertTrue(DuckDuckGoRedirectResolver.isDuckDuckGoHost("duckduckgo.com"))
    }

    @Test fun `subdomain matches`() {
        assertTrue(DuckDuckGoRedirectResolver.isDuckDuckGoHost("html.duckduckgo.com"))
        assertTrue(DuckDuckGoRedirectResolver.isDuckDuckGoHost("lite.duckduckgo.com"))
    }

    @Test fun `host match is case-insensitive`() {
        assertTrue(DuckDuckGoRedirectResolver.isDuckDuckGoHost("DuckDuckGo.com"))
        assertTrue(DuckDuckGoRedirectResolver.isDuckDuckGoHost("HTML.DuckDuckGo.com"))
    }

    @Test fun `lookalike hosts are rejected`() {
        // Critical: these must NOT match, otherwise a malicious host can
        // smuggle a fake redirect unwrap past us.
        assertFalse(DuckDuckGoRedirectResolver.isDuckDuckGoHost("duckduckgo.com.evil.com"))
        assertFalse(DuckDuckGoRedirectResolver.isDuckDuckGoHost("notduckduckgo.com"))
        assertFalse(DuckDuckGoRedirectResolver.isDuckDuckGoHost("evil-duckduckgo.com"))
    }

    @Test fun `empty and null hosts are rejected`() {
        assertFalse(DuckDuckGoRedirectResolver.isDuckDuckGoHost(""))
        assertFalse(DuckDuckGoRedirectResolver.isDuckDuckGoHost(null))
        assertFalse(DuckDuckGoRedirectResolver.isDuckDuckGoHost("   "))
    }

    // ── resolveRedirect ─────────────────────────────────────────────────────

    @Test fun `unwraps genuine duckduckgo redirect`() {
        val input = "https://duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com"
        assertEquals(
            "https://example.com",
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }

    @Test fun `unwraps redirect from html subdomain`() {
        val input = "https://html.duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Fpath"
        assertEquals(
            "https://example.com/path",
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }

    @Test fun `protocol-relative redirect resolves against https`() {
        val input = "//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com"
        assertEquals(
            "https://example.com",
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }

    @Test fun `root-relative redirect resolves against html subdomain`() {
        // DDG's HTML endpoint emits root-relative hrefs like "/l/?uddg=..."
        val input = "/l/?uddg=https%3A%2F%2Fexample.com"
        assertEquals(
            "https://example.com",
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }

    @Test fun `lookalike host is not unwrapped`() {
        // Critical security invariant: the host check must be exact, so a
        // malicious host that contains "duckduckgo.com" as a substring must
        // pass through unchanged.
        val input = "https://duckduckgo.com.evil.com/l/?uddg=https%3A%2F%2Fattacker.example"
        assertEquals(
            input,
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }

    @Test fun `notduckduckgo host is not unwrapped`() {
        val input = "https://notduckduckgo.com/l/?uddg=https%3A%2F%2Fevil.example"
        assertEquals(
            input,
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }

    @Test fun `non-redirect URL passes through`() {
        val input = "https://example.com/some/page"
        assertEquals(input, DuckDuckGoRedirectResolver.resolveRedirect(input))
    }

    @Test fun `duckduckgo URL without uddg param passes through`() {
        val input = "https://duckduckgo.com/l/?rut=whatever"
        assertEquals(input, DuckDuckGoRedirectResolver.resolveRedirect(input))
    }

    @Test fun `empty uddg value passes through`() {
        val input = "https://duckduckgo.com/l/?uddg="
        assertEquals(input, DuckDuckGoRedirectResolver.resolveRedirect(input))
    }

    @Test fun `empty input returns empty`() {
        assertEquals("", DuckDuckGoRedirectResolver.resolveRedirect(""))
    }

    @Test fun `special characters in uddg are decoded`() {
        val input = "https://duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Fsearch%3Fq%3Dhello%2Bworld%26page%3D1"
        assertEquals(
            "https://example.com/search?q=hello+world&page=1",
            DuckDuckGoRedirectResolver.resolveRedirect(input),
        )
    }
}
