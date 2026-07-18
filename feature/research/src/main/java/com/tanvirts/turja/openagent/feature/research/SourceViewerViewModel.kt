package com.tanvirts.turja.openagent.feature.research

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ResearchSourceDao
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourceViewerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val researchSourceDao: ResearchSourceDao,
    private val searchProvider: SearchProvider,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val sourceId: String = savedStateHandle["sourceId"] ?: ""

    private val _uiState = MutableStateFlow(SourceViewerUiState(sourceId = sourceId))
    val uiState: StateFlow<SourceViewerUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadSource()
    }

    fun onEvent(event: SourceViewerEvent) {
        when (event) {
            SourceViewerEvent.RetryLoad -> {
                _uiState.update { it.copy(error = null, isLoading = true) }
                loadSource()
            }
            SourceViewerEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadSource() {
        if (sourceId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "No source ID provided") }
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                val source = researchSourceDao.getById(sourceId)
                if (source == null) {
                    _uiState.update { it.copy(isLoading = false, error = "Source not found") }
                    return@launch
                }

                _uiState.update { it.copy(
                    title = source.title,
                    url = source.url,
                    domain = source.domain,
                ) }

                val content = fetchContent(source.url, source.extractedText, source.extractedTextPath)
                _uiState.update { it.copy(
                    content = content,
                    isLoading = false,
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load source",
                ) }
            }
        }
    }

    /**
     * Bug fix: prefer the now-persisted real fetched content
     * ([extractedText]) over re-fetching. Falls back to re-fetch only when
     * the column is null (e.g. legacy v1 row that was migrated but never
     * re-fetched, or the previous fetch failed).
     *
     * The old `extractedTextPath != null` branch returned a placeholder
     * string — `extractedTextPath` only ever held a fake `research://...`
     * URI, never real content. v1 rows still have it; we treat them as
     * "no content, please re-fetch".
     */
    private suspend fun fetchContent(
        url: String,
        extractedText: String?,
        @Suppress("UNUSED_PARAMETER") legacyExtractedTextPath: String?,
    ): String {
        if (!extractedText.isNullOrBlank()) {
            return extractedText
        }
        return try {
            val response = searchProvider.fetch(
                FetchRequest(url = url, maxCharacters = 10000)
            )
            if (response.error != null) {
                "Failed to fetch content: ${response.error}\n\nVisit the original source at: $url"
            } else {
                response.content.ifBlank { "No content available for this source.\n\nVisit: $url" }
            }
        } catch (e: Exception) {
            "Could not fetch content: ${e.message}\n\nVisit the original source at: $url"
        }
    }

    override fun onCleared() {
        super.onCleared()
        loadJob?.cancel()
    }
}

sealed interface SourceViewerEvent {
    data object RetryLoad : SourceViewerEvent
    data object DismissError : SourceViewerEvent
}
