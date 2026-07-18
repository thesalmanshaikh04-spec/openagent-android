package com.tanvirts.turja.openagent.search.ranking.scoring

import java.net.URI
import java.util.Locale

/**
 * Boosts trusted-news domains and penalises low-value aggregators when the
 * query reads like a news lookup. Also penalises off-topic sports results
 * on non-sports queries. Direct port of `news_quality_adjustment` in
 * `odysseus/services/search/ranking.py:126-145`.
 *
 * Returns 0.0 for non-news queries (no adjustment).
 */
object NewsQualityAdjustment {

    /** `_NEWS_HINTS` in ranking.py:48. */
    private val NEWS_HINTS = setOf(
        "news", "nyheter", "headlines", "breaking", "latest", "today", "idag",
    )

    /** `_SPORTS_HINTS` in ranking.py:49-52. */
    private val SPORTS_HINTS = setOf(
        "sport", "sports", "soccer", "football", "hockey", "nba", "nfl", "mlb",
        "fifa", "world cup", "championship", "quarterfinal", "eliminates",
    )

    /** `_LOW_VALUE_NEWS_DOMAINS` in ranking.py:58-61. */
    private val LOW_VALUE_DOMAINS = setOf(
        "facebook.com", "www.facebook.com",
        "sports.yahoo.com", "yahoo.com", "www.yahoo.com",
        "msn.com", "www.msn.com",
    )

    /** Re-uses DomainAuthorityScore's trusted-news set. */

    fun adjustment(query: String, title: String, snippet: String, url: String): Float {
        val terms = TitleScore.tokenize(query)
        val isNewsQuery = terms.any { it in NEWS_HINTS }
        if (!isNewsQuery) return 0f

        val isSportsQuery = SPORTS_HINTS.any { hint -> query.lowercase(Locale.US).contains(hint) }
        val text = "$title $snippet".lowercase(Locale.US)
        val netloc = hostOf(url)

        var adjustment = 0f
        if (DomainAuthorityScore.score(url) >= 1f && isTrustedNewsDomain(netloc)) {
            adjustment += 1.2f
        }
        if (anyPresent(text, "latest news", "breaking news", "daily coverage", "news from")) {
            adjustment += 0.4f
        }
        if (netloc in LOW_VALUE_DOMAINS) {
            adjustment -= 0.8f
        }
        if (!isSportsQuery && (SPORTS_HINTS.any { hint -> text.contains(hint) } ||
                SPORTS_HINTS.any { hint -> netloc.contains(hint) })
        ) {
            adjustment -= 1.5f
        }
        val subjectTerms = terms.filter { it !in NEWS_HINTS }
        if (subjectTerms.isNotEmpty() && subjectTerms.none { term ->
                TitleScore.hasWord(text, term) || netloc.contains(term)
            }
        ) {
            adjustment -= 1.0f
        }
        return adjustment
    }

    private fun isTrustedNewsDomain(host: String): Boolean =
        host in setOf(
            "apnews.com", "www.apnews.com",
            "reuters.com", "www.reuters.com",
            "bbc.com", "www.bbc.com",
            "cbc.ca", "www.cbc.ca",
            "ctvnews.ca", "www.ctvnews.ca",
            "globalnews.ca", "www.globalnews.ca",
            "theguardian.com", "www.theguardian.com",
        )

    private fun anyPresent(text: String, vararg needles: String): Boolean =
        needles.any { text.contains(it) }

    private fun hostOf(url: String): String = try {
        URI(url).host?.lowercase(Locale.US).orEmpty()
    } catch (_: Exception) {
        ""
    }
}
