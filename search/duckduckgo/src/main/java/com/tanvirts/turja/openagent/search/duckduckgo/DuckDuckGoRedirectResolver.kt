package com.tanvirts.turja.openagent.search.duckduckgo

import java.net.URI
import java.net.URLDecoder

/**
 * Resolves DuckDuckGo `/l/?uddg=<destination>` redirect wrappers to their real URL.
 *
 * DuckDuckGo's HTML endpoint wraps every result href in a redirect like
 * `//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com`. The real destination
 * lives in the `uddg` query param.
 *
 * Direct port of `odysseus/services/search/providers.py:358-381`. The host
 * check is exact (no substring) so lookalike hosts such as
 * `duckduckgo.com.evil.com` or `notduckduckgo.com` cannot smuggle a redirect
 * unwrap past us.
 */
internal object DuckDuckGoRedirectResolver {

    /**
     * True only for `duckduckgo.com` and its subdomains (e.g.
     * `html.duckduckgo.com`, `lite.duckduckgo.com`). Lookalikes like
     * `duckduckgo.com.evil.com` return false.
     */
    fun isDuckDuckGoHost(host: String?): Boolean {
        val h = host?.lowercase()?.trim().orEmpty()
        if (h.isEmpty()) return false
        return h == "duckduckgo.com" || h.endsWith(".duckduckgo.com")
    }

    /**
     * If [raw] is a DuckDuckGo `/l/?uddg=...` redirect, return the decoded
     * destination. Otherwise return [raw] unchanged. Tolerates protocol-relative
     * (`//host/...`) and root-relative (`/l/?...`) inputs by canonicalising
     * against `https://html.duckduckgo.com`.
     */
    fun resolveRedirect(raw: String): String {
        if (raw.isEmpty()) return raw
        var resolved = raw
        when {
            resolved.startsWith("//") -> resolved = "https:$resolved"
            resolved.startsWith("/") -> resolved = "https://html.duckduckgo.com$resolved"
        }
        return try {
            val parsed = URI(resolved)
            if (isDuckDuckGoHost(parsed.host) &&
                parsed.path.trimEnd('/').equals("/l", ignoreCase = true)
            ) {
                val query = parsed.rawQuery.orEmpty()
                val uddg = parseQuery(query)["uddg"]?.firstOrNull()
                if (!uddg.isNullOrEmpty()) uddg else resolved
            } else {
                resolved
            }
        } catch (_: Exception) {
            resolved
        }
    }

    private fun parseQuery(query: String): Map<String, List<String>> {
        if (query.isEmpty()) return emptyMap()
        return query.split('&').mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx < 0) {
                pair to ""
            } else {
                pair.substring(0, idx) to URLDecoder.decode(
                    pair.substring(idx + 1),
                    Charsets.UTF_8
                )
            }
        }.groupBy({ it.first }, { it.second })
    }
}
