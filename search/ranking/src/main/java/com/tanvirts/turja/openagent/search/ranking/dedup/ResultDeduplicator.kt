package com.tanvirts.turja.openagent.search.ranking.dedup

import com.tanvirts.turja.openagent.search.api.model.SearchResult

/**
 * Collapses search results pointing at the same canonical URL, keeping the
 * highest-scored variant. Pure: no IO, no mutation of input.
 */
object ResultDeduplicator {

    fun dedupe(results: List<SearchResult>): List<SearchResult> {
        if (results.isEmpty()) return results
        val bestByKey = LinkedHashMap<String, SearchResult>()
        for (result in results) {
            val key = UrlNormalizer.normalize(result.url)
            if (key.isEmpty()) {
                // Unnormalisable URL: keep as-is, never collide with others.
                bestByKey["__raw:${result.url}"] = result
                continue
            }
            val existing = bestByKey[key]
            if (existing == null || scoreOf(result) > scoreOf(existing)) {
                bestByKey[key] = result
            }
        }
        return bestByKey.values.toList()
    }

    private fun scoreOf(result: SearchResult): Double =
        (result.score ?: 0f).toDouble()
}
