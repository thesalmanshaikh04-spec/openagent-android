package com.tanvirts.turja.openagent.search.ranking.scoring

import java.util.Locale

/**
 * Blends snippet length and query-term density into a single `[0.0, 1.0]`
 * score. Direct port of `snippet_score` in
 * `odysseus/services/search/ranking.py:106-112`.
 *
 * - `lengthFactor`: min(len, 200) / 200 — too-short snippets (often
 *   boilerplate or empty) get downweighted.
 * - `termFactor`: fraction of query terms appearing as whole words in the
 *   snippet.
 * - Result: average of the two.
 */
object SnippetScore {

    private const val MAX_LEN = 200

    fun score(query: String, snippet: String): Float {
        if (snippet.isEmpty()) return 0f
        val terms = TitleScore.tokenize(query)
        val lengthFactor = minOf(snippet.length, MAX_LEN).toFloat() / MAX_LEN
        val termFactor = if (terms.isEmpty()) {
            0f
        } else {
            val snippetLc = snippet.lowercase(Locale.US)
            var hits = 0
            for (term in terms) {
                if (TitleScore.hasWord(snippetLc, term)) hits++
            }
            hits.toFloat() / terms.size
        }
        return (lengthFactor + termFactor) / 2f
    }
}
