package com.tanvirts.turja.openagent.search.ranking.scoring

import java.util.Locale
import java.util.regex.Pattern

/**
 * Scores how strongly the query terms appear in the result title.
 *
 * Returns a float in `[0.0, 1.0]` where 1.0 means every query term appears
 * as a whole word in the title. Direct port of `title_score` in
 * `odysseus/services/search/ranking.py:99-104`.
 */
object TitleScore {

    private val WORD_BOUNDARY = Pattern.compile("\\b\\w+\\b")

    fun score(query: String, title: String): Float {
        val terms = tokenize(query)
        if (terms.isEmpty()) return 0f
        val titleLc = title.lowercase(Locale.US)
        var matches = 0
        for (term in terms) {
            if (hasWord(titleLc, term)) matches++
        }
        return matches.toFloat() / terms.size
    }

    fun tokenize(query: String): List<String> {
        val matcher = WORD_BOUNDARY.matcher(query)
        val out = ArrayList<String>()
        while (matcher.find()) {
            val tok = matcher.group().lowercase(Locale.US)
            if (tok.isNotEmpty()) out.add(tok)
        }
        return out
    }

    /**
     * True if [term] appears in [text] as a whole word. Word-boundary match
     * prevents "us" from matching inside "business"/"music", "port" inside
     * "transport", etc.
     */
    fun hasWord(text: String, term: String): Boolean {
        if (term.isEmpty() || text.isEmpty()) return false
        val pattern = Pattern.compile("\\b" + Pattern.quote(term) + "\\b")
        return pattern.matcher(text).find()
    }
}
