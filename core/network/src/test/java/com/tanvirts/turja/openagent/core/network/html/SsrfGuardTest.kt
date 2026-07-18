package com.tanvirts.turja.openagent.core.network.html

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * SSRF guard tests — pins down the security-critical invariants:
 *
 *   1. RFC-1918 private addresses are blocked (10/8, 172.16/12, 192.168/16)
 *   2. Loopback (127/8), link-local (169.254/16), unspecified (0.0.0.0) blocked
 *   3. AWS/GCP metadata endpoints blocked (169.254.169.254, metadata.google.internal)
 *   4. Localhost and internal TLDs blocked (.local, .internal, .lan, .intranet)
 *   5. Public DNS-resolvable hosts allowed
 *
 * Note: these tests do NOT hit the network. They cover the static-analysis
 * path (URL parse + literal-IP check + hostname-shape check). DNS-resolution
 * tests are flaky in CI because they depend on the host's resolver.
 */
class SsrfGuardTest {

    private val guard = SsrfGuard()

    // ── Blocked: literal private IPs ──────────────────────────────────────

    @Test fun `10 0 0 0_8 blocked`() {
        assertFalse(guard.isPublic("http://10.0.0.1"))
        assertFalse(guard.isPublic("http://10.255.255.255"))
        assertFalse(guard.isPublic("http://10.1.2.3:8080"))
    }

    @Test fun `172 16 0 0_12 blocked`() {
        assertFalse(guard.isPublic("http://172.16.0.1"))
        assertFalse(guard.isPublic("http://172.31.255.255"))
    }

    @Test fun `172 32 NOT blocked (outside private range)`() {
        // 172.32.x.x is public — sanity check that our range check is correct.
        assertTrue(guard.isPublic("http://172.32.0.1"))
    }

    @Test fun `192 168 0 0_16 blocked`() {
        assertFalse(guard.isPublic("http://192.168.0.1"))
        assertFalse(guard.isPublic("http://192.168.1.100/admin"))
    }

    @Test fun `127 0 0 0_8 loopback blocked`() {
        assertFalse(guard.isPublic("http://127.0.0.1"))
        assertFalse(guard.isPublic("http://127.0.0.1:8080"))
        assertFalse(guard.isPublic("http://127.1.2.3"))
    }

    @Test fun `169 254 0 0_16 link-local blocked`() {
        assertFalse(guard.isPublic("http://169.254.0.1"))
        assertFalse(guard.isPublic("http://169.254.169.254"))  // cloud metadata
        assertFalse(guard.isPublic("http://169.254.169.254/latest/meta-data/"))
    }

    @Test fun `0 0 0 0 unspecified blocked`() {
        assertFalse(guard.isPublic("http://0.0.0.0"))
    }

    // ── Blocked: internal hostnames ──────────────────────────────────────

    @Test fun `localhost blocked`() {
        assertFalse(guard.isPublic("http://localhost"))
        assertFalse(guard.isPublic("http://localhost:3000"))
    }

    @Test fun `metadata hostnames blocked`() {
        assertFalse(guard.isPublic("http://metadata"))
        assertFalse(guard.isPublic("http://metadata.google.internal"))
    }

    @Test fun `internal-sounding TLDs blocked`() {
        assertFalse(guard.isPublic("http://service.local"))
        assertFalse(guard.isPublic("http://db.internal"))
        assertFalse(guard.isPublic("http://printer.lan"))
        assertFalse(guard.isPublic("http://wiki.intranet"))
        assertFalse(guard.isPublic("http://app.localhost"))
    }

    // ── Blocked: non-http(s) schemes ─────────────────────────────────────

    @Test fun `file scheme blocked`() {
        assertFalse(guard.isPublic("file:///etc/passwd"))
    }

    @Test fun `ftp scheme blocked`() {
        assertFalse(guard.isPublic("ftp://example.com"))
    }

    @Test fun `jar scheme blocked`() {
        assertFalse(guard.isPublic("jar:file:/x!/y"))
    }

    // ── Blocked: malformed input ─────────────────────────────────────────

    @Test fun `empty input blocked`() {
        assertFalse(guard.isPublic(""))
        assertFalse(guard.isPublic("   "))
    }

    @Test fun `missing scheme blocked`() {
        assertFalse(guard.isPublic("example.com"))
        assertFalse(guard.isPublic("://nohost"))
    }

    @Test fun `missing host blocked`() {
        assertFalse(guard.isPublic("http://"))
        assertFalse(guard.isPublic("https:///path"))
    }

    // ── Allowed: public literals ─────────────────────────────────────────

    @Test fun `public IPv4 literal allowed`() {
        assertTrue(guard.isPublic("http://8.8.8.8"))
        assertTrue(guard.isPublic("http://1.1.1.1/dns"))
        assertTrue(guard.isPublic("http://172.32.0.1"))  // outside 172.16/12
        assertTrue(guard.isPublic("http://11.0.0.1"))    // outside 10/8
    }

    @Test fun `https URLs allowed`() {
        assertTrue(guard.isPublic("https://example.com"))
        assertTrue(guard.isPublic("https://example.com/path?q=1"))
    }

    @Test fun `URL with port on public IP allowed`() {
        assertTrue(guard.isPublic("http://1.1.1.1:8080"))
    }
}
