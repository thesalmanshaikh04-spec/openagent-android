package com.tanvirts.turja.openagent.core.testing.provider

import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeSearchProvider @Inject constructor() : SearchProvider {

    var shouldFail: Boolean = false
    var failureMessage: String = "Fake search error"

    override suspend fun search(request: SearchRequest): SearchResponse {
        guard()
        val results = FAKE_RESULTS.mapIndexed { index, template ->
            template.copy(
                title = template.title.replace("{query}", request.query),
                url = template.url.replace("{query}", request.query),
                snippet = template.snippet.replace("{query}", request.query),
                score = 1.0f - (index * 0.15f),
                rawContent = if (request.includeRawContent) "Full content about ${request.query}." else null
            )
        }.take(request.maxResults)
        return SearchResponse(
            results = results,
            query = request.query,
            answer = if (request.includeAnswer) "Based on search results, here is a summary about ${request.query}." else null
        )
    }

    override suspend fun fetch(request: FetchRequest): FetchResponse {
        guard()
        return FetchResponse(
            url = request.url,
            title = "Fetched Page: ${request.url}",
            content = """
                |This is fake fetched content from ${request.url}.
                |
                |## Overview
                |The page contains information about various topics.
                |
                |## Details
                |Lorem ipsum dolor sit amet, consectetur adipiscing elit.
                |Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.
            """.trimMargin(),
            links = listOf(
                FetchLink("Related Article", "https://example.com/related"),
                FetchLink("Documentation", "https://docs.example.com"),
                FetchLink("Source Code", "https://github.com/example/repo")
            )
        )
    }

    private fun guard() {
        if (shouldFail) {
            throw IllegalStateException(failureMessage)
        }
    }

    companion object {
        private val FAKE_RESULTS = listOf(
            SearchResult(
                title = "Understanding {query} - Comprehensive Guide",
                url = "https://example.com/guide/{query}",
                snippet = "A detailed guide about {query}. Learn everything you need to know with practical examples.",
                publishedDate = "2026-04-15"
            ),
            SearchResult(
                title = "{query} - Wikipedia",
                url = "https://en.wikipedia.org/wiki/{query}",
                snippet = "{query} is a widely studied topic. This article covers history, applications, and modern developments.",
                publishedDate = "2026-04-10"
            ),
            SearchResult(
                title = "Latest Research on {query}",
                url = "https://research.example.com/papers/{query}",
                snippet = "Recent breakthroughs in {query} have shown promising results in multiple areas.",
                publishedDate = "2026-04-18"
            ),
            SearchResult(
                title = "{query} Tutorial for Beginners",
                url = "https://tutorial.example.com/{query}",
                snippet = "Step-by-step tutorial covering {query} fundamentals with hands-on exercises."
            ),
            SearchResult(
                title = "Stack Overflow: {query}",
                url = "https://stackoverflow.com/questions/{query}",
                snippet = "Top answers and discussions about {query} from the developer community."
            )
        )
    }
}
