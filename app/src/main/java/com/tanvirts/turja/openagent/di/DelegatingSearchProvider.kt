package com.tanvirts.turja.openagent.di

import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.brave.BraveSearchProvider
import com.tanvirts.turja.openagent.search.custom.CustomSearchProvider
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
    preferencesRepository: UserPreferencesRepository,
) : SearchProvider {

    private val activeProviderId: StateFlow<String?> = preferencesRepository.userPreferences
        .map { it.defaultSearchProviderId }
        .stateIn(
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            SharingStarted.Eagerly,
            null,
        )

    private fun delegate(): SearchProvider {
        return when (activeProviderId.value) {
            "tavily" -> tavily
            "brave" -> brave
            "serpapi" -> serpApi
            "searxng" -> searXng
            "custom" -> custom
            else -> tavily
        }
    }

    override suspend fun search(request: SearchRequest): SearchResponse =
        delegate().search(request)

    override suspend fun fetch(request: FetchRequest): FetchResponse =
        delegate().fetch(request)
}
