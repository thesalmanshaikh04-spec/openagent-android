package com.tanvirts.turja.openagent.feature.research

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ResearchStatus
import com.tanvirts.turja.openagent.core.database.dao.ResearchSessionDao
import com.tanvirts.turja.openagent.core.database.dao.ResearchSourceDao
import com.tanvirts.turja.openagent.core.database.entity.ResearchSessionEntity
import com.tanvirts.turja.openagent.core.database.entity.ResearchSourceEntity
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.provider.api.LlmProviderFactory
import com.tanvirts.turja.openagent.provider.api.model.ChatMessage
import com.tanvirts.turja.openagent.provider.api.model.ChatMessageRole
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchDepth
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ResearchSessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val researchSessionDao: ResearchSessionDao,
    private val researchSourceDao: ResearchSourceDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val llmProviderFactory: LlmProviderFactory,
    private val searchProvider: SearchProvider,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val sessionId: String = savedStateHandle["sessionId"] ?: ""

    private val _uiState = MutableStateFlow(ResearchSessionUiState(sessionId = sessionId))
    val uiState: StateFlow<ResearchSessionUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ResearchNavigationEvent>()
    val navigationEvents: SharedFlow<ResearchNavigationEvent> = _navigationEvents.asSharedFlow()

    private var observeJob: Job? = null
    private var researchJob: Job? = null

    init {
        if (sessionId.isNotBlank()) {
            loadSession()
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onEvent(event: ResearchSessionEvent) {
        when (event) {
            is ResearchSessionEvent.SubmitQuery -> submitQuery(event.query)
            is ResearchSessionEvent.ToggleSource -> toggleSource(event.sourceId)
            ResearchSessionEvent.ReResearch -> reResearch()
            ResearchSessionEvent.ReSynthesize -> reSynthesize()
            is ResearchSessionEvent.ViewSource -> viewModelScope.launch {
                _navigationEvents.emit(ResearchNavigationEvent.OpenSource(event.sourceId))
            }
            ResearchSessionEvent.RetryLoad -> {
                _uiState.update { it.copy(error = null, isLoading = true) }
                loadSession()
            }
            ResearchSessionEvent.DismissError -> _uiState.update { it.copy(error = null) }
            ResearchSessionEvent.GoBack -> viewModelScope.launch {
                _navigationEvents.emit(ResearchNavigationEvent.NavigateBack)
            }
            ResearchSessionEvent.CancelResearch -> cancelResearch()
        }
    }

    private fun loadSession() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                userPreferencesRepository.userPreferences.flatMapLatest { prefs ->
                    combine(
                        researchSessionDao.observeById(sessionId),
                        researchSourceDao.observeBySession(sessionId),
                    ) { session, sources ->
                        if (session == null) {
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Research session not found",
                            ) }
                            return@combine
                        }

                        val sourceItems = sources.map { entity ->
                            ResearchSourceItem(
                                id = entity.id,
                                url = entity.url,
                                title = entity.title,
                                domain = entity.domain,
                                snippet = entity.snippet,
                                score = entity.score,
                                selected = entity.selected,
                                hasExtractedText = entity.extractedTextPath != null,
                            )
                        }

                        val selectedCount = sourceItems.count { it.selected }

                        _uiState.update { it.copy(
                            sessionId = sessionId,
                            query = session.query,
                            status = try {
                                ResearchStatus.valueOf(session.status)
                            } catch (_: IllegalArgumentException) {
                                ResearchStatus.QUEUED
                            },
                            sources = sourceItems,
                            selectedSourceCount = selectedCount,
                            totalSourceCount = sourceItems.size,
                            maxResearchDepth = prefs.maxResearchDepth,
                            isLoading = false,
                            error = null,
                        ) }
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load research session",
                ) }
            }
        }
    }

    private fun submitQuery(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch(dispatcherProvider.io) {
            try {
                val prefs = userPreferencesRepository.userPreferences.firstOrNull()
                val workspaceId = prefs?.activeWorkspaceId ?: ""

                val now = System.currentTimeMillis()
                val newSessionId = UUID.randomUUID().toString()

                researchSessionDao.insert(
                    ResearchSessionEntity(
                        id = newSessionId,
                        workspaceId = workspaceId,
                        query = query,
                        status = ResearchStatus.QUEUED.name,
                        createdAt = now,
                        updatedAt = now,
                    )
                )

                _uiState.update { it.copy(
                    sessionId = newSessionId,
                    query = query,
                    status = ResearchStatus.QUEUED,
                    sources = emptyList(),
                    summary = "",
                    selectedSourceCount = 0,
                    totalSourceCount = 0,
                    searchQueryText = "",
                ) }

                loadSession()
                executeResearch(newSessionId, query)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to start research") }
            }
        }
    }

    private fun executeResearch(targetSessionId: String, query: String) {
        researchJob?.cancel()
        researchJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                updateStatus(targetSessionId, ResearchStatus.SEARCHING)

                val searchRequest = SearchRequest(
                    query = query,
                    maxResults = 10,
                    searchDepth = SearchDepth.ADVANCED,
                    includeRawContent = false,
                    includeAnswer = false,
                )

                val searchResponse = searchProvider.search(searchRequest)

                val sourceEntities = searchResponse.results.mapIndexed { index, result ->
                    ResearchSourceEntity(
                        id = UUID.randomUUID().toString(),
                        researchSessionId = targetSessionId,
                        url = result.url,
                        title = result.title,
                        domain = extractDomain(result.url),
                        snippet = result.snippet,
                        score = result.score,
                        selected = index < 5,
                        fetchedAt = null,
                    )
                }

                researchSourceDao.insertAll(sourceEntities)

                updateStatus(targetSessionId, ResearchStatus.FETCHING)

                val sourcesToFetch = sourceEntities.filter { it.selected }
                for (source in sourcesToFetch) {
                    try {
                        val fetchResponse = searchProvider.fetch(
                            FetchRequest(url = source.url, maxCharacters = 5000)
                        )
                        if (fetchResponse.error == null && fetchResponse.content.isNotBlank()) {
                            val contentPath = "research://${targetSessionId}/${source.id}"
                            researchSourceDao.setExtractedText(
                                source.id,
                                contentPath,
                                System.currentTimeMillis(),
                            )
                        }
                    } catch (_: Exception) {
                        // individual fetch failures are non-critical
                    }
                }

                updateStatus(targetSessionId, ResearchStatus.SYNTHESIZING)
                synthesizeSummary(targetSessionId, query)

                updateStatus(targetSessionId, ResearchStatus.COMPLETE)
            } catch (e: Exception) {
                updateStatus(targetSessionId, ResearchStatus.ERROR)
                _uiState.update { it.copy(error = e.message ?: "Research failed") }
            }
        }
    }

    private suspend fun synthesizeSummary(targetSessionId: String, query: String) {
        val provider = llmProviderFactory.getActiveProvider()
        if (provider == null) {
            _uiState.update { it.copy(error = "No active provider configured") }
            return
        }

        val sources = researchSourceDao.getSelectedBySession(targetSessionId)
        val fetchedContent = sources.mapNotNull { source ->
            if (source.extractedTextPath != null) {
                "${source.title} (${source.domain}):\n${source.snippet}"
            } else {
                "${source.title} (${source.domain}): ${source.snippet}"
            }
        }.joinToString("\n\n")

        if (fetchedContent.isBlank()) {
            _uiState.update { it.copy(
                summary = "No content available for synthesis.",
                isStreamingSummary = false,
            ) }
            return
        }

        val systemPrompt = """You are a research assistant. Synthesize the following sources into a comprehensive, well-structured answer for the user's query. Include key findings, cite sources by name, and highlight any contradictions or gaps. Use markdown formatting."""
        val userPrompt = "Query: $query\n\nSources:\n$fetchedContent"

        val request = ChatRequest(
            model = "gpt-4",
            messages = listOf(
                ChatMessage(role = ChatMessageRole.SYSTEM, content = systemPrompt),
                ChatMessage(role = ChatMessageRole.USER, content = userPrompt),
            ),
            stream = true,
        )

        _uiState.update { it.copy(isStreamingSummary = true, streamingContent = "") }

        val contentBuilder = StringBuilder()

        try {
            provider.chat(request).collect { chunk ->
                if (chunk.content.isNotEmpty()) {
                    contentBuilder.append(chunk.content)
                    _uiState.update {
                        it.copy(streamingContent = contentBuilder.toString())
                    }
                }
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message ?: "Synthesis failed") }
        } finally {
            _uiState.update { it.copy(
                summary = contentBuilder.toString(),
                isStreamingSummary = false,
                streamingContent = "",
            ) }
        }
    }

    private fun toggleSource(sourceId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                val source = researchSourceDao.getById(sourceId) ?: return@launch
                researchSourceDao.setSelected(sourceId, !source.selected)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to toggle source") }
            }
        }
    }

    private fun reResearch() {
        val state = _uiState.value
        if (state.sessionId.isBlank() || state.query.isBlank()) return

        viewModelScope.launch(dispatcherProvider.io) {
            try {
                researchSourceDao.deleteBySession(state.sessionId)
                _uiState.update { it.copy(
                    summary = "",
                    streamingContent = "",
                    isStreamingSummary = false,
                ) }
                executeResearch(state.sessionId, state.query)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to re-research") }
            }
        }
    }

    private fun reSynthesize() {
        val state = _uiState.value
        if (state.sessionId.isBlank()) return

        viewModelScope.launch(dispatcherProvider.io) {
            try {
                _uiState.update { it.copy(
                    summary = "",
                    streamingContent = "",
                    isStreamingSummary = false,
                ) }
                updateStatus(state.sessionId, ResearchStatus.SYNTHESIZING)
                synthesizeSummary(state.sessionId, state.query)
                updateStatus(state.sessionId, ResearchStatus.COMPLETE)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to re-synthesize") }
            }
        }
    }

    private fun cancelResearch() {
        researchJob?.cancel()
        researchJob = null
        val state = _uiState.value
        if (state.sessionId.isNotBlank()) {
            viewModelScope.launch(dispatcherProvider.io) {
                updateStatus(state.sessionId, ResearchStatus.ERROR)
            }
        }
        _uiState.update { it.copy(
            status = ResearchStatus.ERROR,
            isStreamingSummary = false,
        ) }
    }

    private suspend fun updateStatus(id: String, status: ResearchStatus) {
        researchSessionDao.updateStatus(id, status.name, System.currentTimeMillis())
        _uiState.update { it.copy(status = status) }
    }

    private fun extractDomain(url: String): String {
        return try {
            val uri = java.net.URI(url)
            uri.host ?: url
        } catch (_: Exception) {
            url
        }
    }

    override fun onCleared() {
        super.onCleared()
        researchJob?.cancel()
    }
}
