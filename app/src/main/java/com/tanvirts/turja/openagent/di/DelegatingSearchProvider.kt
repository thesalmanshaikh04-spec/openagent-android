package com.tanvirts.turja.openagent.di

import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.SafeSearch
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.brave.BraveSearchProvider
import com.tanvirts.turja.openagent.search.custom.CustomSearchProvider
import com.tanvirts.turja.openagent.search.duckduckgo.DuckDuckGoSearchProvider
import com.tanvirts.turja.openagent.search.ranking.SearchRanker
import com.tanvirts.turja.openagent.search.searxng.SearXngSearchProvider
import com.tanvirts.turja.openagent.search.serpapi.SerpApiSearchProvider
import com.tanvirts.turja.openagent.search.tavily.TavilySearchProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DelegatingSearchProvider @Inject constructor(
    private val tavily: TavilySearchProvider,
    private val brave: BraveSearchProvider,
    private val serpApi: SerpApiSearchProvider,
    private val searXng: SearXngSearchProvider,
    private val custom: CustomSearchProvider,
    private val duckDuckGo: DuckDuckGoSearchProvider,
    preferencesRepository: UserPreferencesRepository,
) : SearchProvider {

    private val activeProviderId: StateFlow<String?> = preferencesRepository.userPreferences
        .map { it.defaultSearchProviderId }
        .stateIn(
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            SharingStarted.Eagerly,
            null,
        )

    /**
     * User-level SafeSearch preference, surfaced into every [SearchRequest]
     * that doesn't already specify one.
     */
    private val activeSafeSearch: StateFlow<SafeSearch> = preferencesRepository.userPreferences
        .map { prefs ->
            try {
                SafeSearch.valueOf(prefs.defaultSafeSearch)
            } catch (_: IllegalArgumentException) {
                SafeSearch.STRICT
            }
        }
        .stateIn(
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            SharingStarted.Eagerly,
            SafeSearch.STRICT,
        )

    /**
     * Resolves the active provider from user preferences.
     *
     * Default fallback is DuckDuckGo (free, no API key) so that first-launch
     * users get working search out of the box without configuring anything.
     */
    private fun delegate(): SearchProvider {
        return when (activeProviderId.value) {
            "tavily" -> tavily
            "brave" -> brave
            "serpapi" -> serpApi
            "searxng" -> searXng
            "custom" -> custom
            "duckduckgo" -> duckDuckGo
            else -> duckDuckGo
        }
    }

    override suspend fun search(request: SearchRequest): SearchResponse {
        val withSafeSearch = if (request.safeSearch == SafeSearch.STRICT && activeSafeSearch.value != SafeSearch.STRICT) {
            // Caller didn't override SafeSearch from the default; honour the
            // user-level preference. If the caller explicitly asked for STRICT
            // we still respect that — they're indistinguishable here, so this
            // only fires when the user pref is non-default.
            request.copy(safeSearch = activeSafeSearch.value)
        } else {
            request
        }
        val raw = delegate().search(withSafeSearch)
        val ranked = SearchRanker.rankAndDedupe(withSafeSearch.query, raw.results)
        return raw.copy(results = ranked)
    }

    override suspend fun fetch(request: FetchRequest): FetchResponse =
        delegate().fetch(request)
}
