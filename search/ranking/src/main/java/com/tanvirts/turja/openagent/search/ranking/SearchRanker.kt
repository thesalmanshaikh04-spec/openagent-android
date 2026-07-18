package com.tanvirts.turja.openagent.search.ranking

import com.tanvirts.turja.openagent.search.api.model.SearchResult
import com.tanvirts.turja.openagent.search.ranking.dedup.ResultDeduplicator
import com.tanvirts.turja.openagent.search.ranking.scoring.DomainAuthorityScore
import com.tanvirts.turja.openagent.search.ranking.scoring.NewsQualityAdjustment
import com.tanvirts.turja.openagent.search.ranking.scoring.RecencyScore
import com.tanvirts.turja.openagent.search.ranking.scoring.SnippetScore
import com.tanvirts.turja.openagent.search.ranking.scoring.TitleScore

/**
 * Ranks and de-duplicates search results by title relevance, snippet quality,
 * domain authority, recency, and (for news queries) news-quality signals.
 *
 * Direct port of `rank_search_results` in
 * `odysseus/services/search/ranking.py:92-164`.
 *
 * Weighted score formula:
 * ```
 * score = 2.0 * titleScore
 *       + 1.0 * snippetScore
 *       + 1.5 * domainScore
 *       + 1.0 * recencyScore
 *       + newsQualityAdjustment
 * ```
 */
object SearchRanker {

    private const val W_TITLE = 2.0
    private const val W_SNIPPET = 1.0
    private const val W_DOMAIN = 1.5
    private const val W_RECENCY = 1.0

    /**
     * Re-ranks [results] by the weighted score formula above, returning a new
     * list sorted highest-first. The input list is not mutated.
     */
    fun rank(query: String, results: List<SearchResult>): List<SearchResult> {
        if (results.isEmpty()) return results
        return results
            .map { it to computeScore(query, it) }
            .sortedByDescending { it.second }
            .map { it.first.copy(score = it.second.toFloat()) }
    }

    /**
     * Convenience: rank then collapse duplicate URLs.
     */
    fun rankAndDedupe(query: String, results: List<SearchResult>): List<SearchResult> =
        ResultDeduplicator.dedupe(rank(query, results))

    private fun computeScore(query: String, result: SearchResult): Double {
        val title = TitleScore.score(query, result.title)
        val snippet = SnippetScore.score(query, result.snippet)
        val domain = DomainAuthorityScore.score(result.url)
        val recency = RecencyScore.score(result.publishedDate)
        val newsAdj = NewsQualityAdjustment.adjustment(
            query, result.title, result.snippet, result.url,
        )
        return W_TITLE * title +
            W_SNIPPET * snippet +
            W_DOMAIN * domain +
            W_RECENCY * recency +
            newsAdj
    }
}
