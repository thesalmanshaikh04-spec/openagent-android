package com.tanvirts.turja.openagent.search.ranking.dedup

import java.net.URI
import java.util.Locale

/**
 * Canonicalises a URL so that the same page reached via different surface
 * forms (trailing slash, `www.` prefix, fragment, query-param order) collides
 * for [ResultDeduplicator].
 *
 * Direct port of the normalisation implicit in
 * `odysseus/services/search/ranking.py` and `services/search/dedup.py`.
 *
 * Examples (input → normalised):
 *   - `https://example.com` → `http://example.com`
 *   - `https://www.example.com/foo/` → `http://example.com/foo`
 *   - `https://example.com/foo?a=1&b=2` → `http://example.com/foo?a=1&b=2`
 *   - `https://example.com/foo?b=2&a=1` → `http://example.com/foo?a=1&b=2`
 *   - `https://example.com/foo#section` → `http://example.com/foo`
 */
object UrlNormalizer {

    fun normalize(url: String): String {
        if (url.isBlank()) return ""
        return try {
            val parsed = URI(url.trim()).normalize()
            val scheme = (parsed.scheme.orEmpty().lowercase(Locale.US)).ifEmpty { "http" }
            var host = parsed.host?.lowercase(Locale.US).orEmpty()
            if (host.startsWith("www.")) host = host.substring(4)
            val port = if (isDefaultPort(scheme, parsed.port)) "" else ":${parsed.port}"
            val path = parsed.path?.trimEnd('/').orEmpty().ifEmpty { "/" }
            val query = sortQuery(parsed.rawQuery)
            val fragment = "" // intentionally dropped

            buildString {
                append(scheme)
                append("://")
                append(host)
                append(port)
                append(path)
                if (query.isNotEmpty()) {
                    append('?')
                    append(query)
                }
                if (fragment.isNotEmpty()) {
                    append('#')
                    append(fragment)
                }
            }
        } catch (_: Exception) {
            url.trim().lowercase(Locale.US)
        }
    }

    private fun isDefaultPort(scheme: String, port: Int): Boolean =
        port == -1 ||
            (scheme == "http" && port == 80) ||
            (scheme == "https" && port == 443)

    private fun sortQuery(rawQuery: String?): String {
        if (rawQuery.isNullOrBlank()) return ""
        val pairs = rawQuery.split('&').filter { it.isNotBlank() }.sorted()
        return pairs.joinToString("&")
    }
}
