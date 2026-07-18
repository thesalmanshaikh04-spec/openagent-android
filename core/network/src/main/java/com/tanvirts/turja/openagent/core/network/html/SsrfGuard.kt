package com.tanvirts.turja.openagent.core.network.html

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URI
import java.net.UnknownHostException

/**
 * SSRF guard — blocks fetches to private / loopback / link-local / internal
 * addresses. Direct port of `_public_http_url` and `_is_private_address` in
 * `odysseus/services/search/content.py:28-89`.
 *
 * Without this, an attacker-controlled URL (e.g. returned in a search result
 * or pasted by the user) could trick the app into hitting the cloud
 * metadata endpoint `http://169.254.169.254/...` or an internal service
 * like `http://localhost:8080/admin`.
 *
 * The guard resolves the hostname via DNS and checks every resolved
 * address, because some DNS responses are deliberately crafted to point a
 * public-looking name at a private IP.
 */
class SsrfGuard {

    /**
     * True iff [url] is `http(s)://`, points at a non-internal host
     * (`localhost`, `.local`, `.internal`, `.lan`, `.intranet`,
     * `metadata.google.internal` are all blocked), and every DNS-resolved
     * address is public. False on any parse failure, host that won't resolve,
     * or private / loopback / link-local / reserved / multicast address.
     */
    fun isPublic(url: String): Boolean {
        val parsed = try {
            URI(url.trim())
        } catch (_: Exception) {
            return false
        }
        val scheme = parsed.scheme?.lowercase().orEmpty()
        if (scheme != "http" && scheme != "https") return false

        val host = parsed.host?.trim()?.lowercase().orEmpty()
        if (host.isEmpty()) return false

        if (host == "localhost" || host == "metadata" || host == "metadata.google.internal") {
            return false
        }
        if (host.endsWith(".local") || host.endsWith(".localhost") ||
            host.endsWith(".internal") || host.endsWith(".lan") ||
            host.endsWith(".intranet")
        ) {
            return false
        }

        // Try parsing as a literal IP first (no DNS lookup needed).
        val literal = parseLiteralIp(host)
        if (literal != null) {
            return isPublicAddress(literal)
        }

        // Otherwise resolve via DNS and require ALL resolved addresses to be
        // public. A host that won't resolve at all is treated as not public.
        val resolved = resolveAll(host) ?: return false
        return resolved.isNotEmpty() && resolved.all { isPublicAddress(it) }
    }

    private fun parseLiteralIp(host: String): InetAddress? = try {
        // getAllByName on a numeric IP returns a 1-element array without
        // doing DNS. Use that and confirm it round-trips to the same string.
        val addrs = InetAddress.getAllByName(host)
        if (addrs.size == 1 && addrs[0].hostAddress == host) addrs[0] else null
    } catch (_: Exception) {
        null
    }

    private fun resolveAll(host: String): List<InetAddress>? = try {
        InetAddress.getAllByName(host).toList()
    } catch (_: UnknownHostException) {
        null
    } catch (_: Exception) {
        null
    }

    /**
     * True iff the address is routable on the public internet. Rejects
     * loopback, private (RFC-1918), link-local, multicast, and a small set
     * of "reserved" ranges Java doesn't expose directly.
     */
    private fun isPublicAddress(addr: InetAddress): Boolean {
        if (addr.isLoopbackAddress || addr.isLinkLocalAddress ||
            addr.isMulticastAddress
        ) {
            return false
        }
        // Java's isSiteLocalAddress covers RFC-1918 (10/8, 172.16/12, 192.168/16).
        // Also reject 0.0.0.0/8 (unspecified-or-current-network), and the
        // explicit ranges that the Python port blocks.
        val ip = addr.hostAddress?.lowercase().orEmpty()
        if (addr is Inet4Address) {
            if (addr.isSiteLocalAddress) return false
            val octets = ip.split('.').mapNotNull { it.toIntOrNull() }
            if (octets.size == 4) {
                val (o0, o1, _, _) = octets
                return when {
                    o0 == 0 -> false           // 0.0.0.0/8 — current network
                    o0 == 127 -> false          // loopback (also caught above)
                    o0 == 169 && o1 == 254 -> false // link-local (caught above, belt-and-braces)
                    o0 == 100 && o1 in 64..127 -> false // RFC 6598 carrier-grade NAT
                    o0 in 224..255 -> false     // multicast / class D / reserved class E
                    else -> true
                }
            }
            return true
        }
        if (addr is Inet6Address) {
            // Site-local (fec0::/10 — deprecated) and ULA (fc00::/7).
            if (addr.isSiteLocalAddress) return false
            if (ip.startsWith("fc") || ip.startsWith("fd")) return false // ULA
            if (ip.startsWith("fe8") || ip.startsWith("fe9") ||
                ip.startsWith("fea") || ip.startsWith("feb")
            ) return false // link-local
        }
        return true
    }
}
