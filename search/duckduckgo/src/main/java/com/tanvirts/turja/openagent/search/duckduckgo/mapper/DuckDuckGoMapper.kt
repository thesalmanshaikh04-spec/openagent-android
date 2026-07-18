package com.tanvirts.turja.openagent.search.duckduckgo.mapper

import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import com.tanvirts.turja.openagent.search.duckduckgo.DuckDuckGoRedirectResolver
import org.jsoup.Jsoup

/**
 * Parses DuckDuckGo's HTML results page into [SearchResponse].
 *
 * Selectors mirror `odysseus/services/search/providers.py:398-411`:
 *   - `.result` = one result block
 *   - `.result__a` = anchor (title text + redirect-wrapped href)
 *   - `.result__snippet` = snippet text
 */
internal object DuckDuckGoMapper {

    fun toSearchResponse(html: String, query: String, maxResults: Int): SearchResponse {
        if (html.isBlank()) return SearchResponse(results = emptyList(), query = query)

        val doc = Jsoup.parse(html)
        val results = mutableListOf<SearchResult>()
        for (block in doc.select(".result")) {
            if (results.size >= maxResults) break
            val anchor = block.selectFirst(".result__a") ?: continue
            val rawHref = anchor.attr("href")
            val url = DuckDuckGoRedirectResolver.resolveRedirect(rawHref)
            if (url.isEmpty()) continue
            val title = anchor.text().trim()
            if (title.isEmpty() && url.isEmpty()) continue
            val snippet = block.selectFirst(".result__snippet")?.text()?.trim().orEmpty()
            results.add(
                SearchResult(
                    title = title,
                    url = url,
                    snippet = snippet
                )
            )
        }
        return SearchResponse(results = results, query = query)
    }
}
