package com.tanvirts.turja.openagent.search.ranking.scoring

import java.net.URI
import java.util.Locale

/**
 * Scores the trustworthiness of a result's domain. Direct port of
 * `domain_score` in `odysseus/services/search/ranking.py:114-124`.
 *
 * - Trusted-news outlets (AP, Reuters, BBC, etc.): 1.0
 * - `.gov` / `.edu`: 1.0
 * - `.org`: 0.7
 * - Everything else: 0.4
 */
object DomainAuthorityScore {

    /** Direct port of `_TRUSTED_NEWS_DOMAINS` in ranking.py:62-69. */
    private val TRUSTED_NEWS = setOf(
        "apnews.com", "www.apnews.com",
        "reuters.com", "www.reuters.com",
        "bbc.com", "www.bbc.com",
        "cbc.ca", "www.cbc.ca",
        "ctvnews.ca", "www.ctvnews.ca",
        "globalnews.ca", "www.globalnews.ca",
        "theguardian.com", "www.theguardian.com",
        "euronews.com", "www.eurononews.com",
        "dw.com", "www.dw.com",
        "government.se", "www.government.se",
    )

    fun score(url: String): Float {
        val host = hostOf(url)
        if (host.isEmpty()) return 0f
        if (host in TRUSTED_NEWS) return 1f
        if (host.endsWith(".gov") || host.endsWith(".edu")) return 1f
        if (host.endsWith(".org")) return 0.7f
        return 0.4f
    }

    private fun hostOf(url: String): String = try {
        URI(url).host?.lowercase(Locale.US).orEmpty()
    } catch (_: Exception) {
        ""
    }
}
