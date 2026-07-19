package com.tanvirts.turja.openagent.feature.research

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ResearchStatus
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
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
    private val providerProfileDao: ProviderProfileDao,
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
                                hasExtractedText = !entity.extractedText.isNullOrBlank() ||
                                    !entity.extractedTextPath.isNullOrBlank(),
                            )
                        }

                        val selectedCount = sourceItems.count { it.selected }
                        val restoredSummary = session.summary.orEmpty()

                        _uiState.update { it.copy(
                            sessionId = sessionId,
                            query = session.query,
                            status = try {
                                ResearchStatus.valueOf(session.status)
                            } catch (_: IllegalArgumentException) {
                                ResearchStatus.QUEUED
                            },
                            sources = sourceItems,
                            // Restore the persisted summary so it survives process death
                            // and re-entrance into the screen. Bug fix: previously the
                            // summary was held only in-memory.
                            summary = restoredSummary,
                            streamingContent = "",
                            isStreamingSummary = false,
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
                // Wire the previously-dead GENERATING_QUERIES state — Phase 4b
                // will make this a real LLM call. For now it's a transient UI
                // signal that the pipeline is planning.
                updateStatus(targetSessionId, ResearchStatus.GENERATING_QUERIES)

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
                        round = 1,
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
                            // Bug fix: persist the REAL fetched content (and any
                            // OG image URL the fetcher surfaced) instead of the
                            // old fake "research://session/source" URI.
                            researchSourceDao.setExtractedContent(
                                id = source.id,
                                extractedText = fetchResponse.content,
                                ogImageUrl = null, // surfaced via FetchResponse in Phase 4b
                                fetchedAt = System.currentTimeMillis(),
                            )
                        }
                    } catch (_: Exception) {
                        // individual fetch failures are non-critical
                    }
                }

                // Wire the previously-dead EXTRACTING state — a brief signal
                // between fetch and synthesize. Phase 4b will do real
                // goal-based extraction here.
                updateStatus(targetSessionId, ResearchStatus.EXTRACTING)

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

        // Resolve the model from the user's active provider profile. Previously
        // this was hardcoded to "gpt-4" which broke synthesis for non-OpenAI
        // providers (e.g. Ollama configured with "llama3.2", Anthropic with
        // "claude-3-sonnet", etc.). Falls back to "gpt-3.5-turbo" only when
        // no profile is configured (mirrors Chat/Voice behaviour).
        val prefs = userPreferencesRepository.userPreferences.firstOrNull()
        val activeProfile = prefs?.activeProviderProfileId?.let { id ->
            runCatching { providerProfileDao.getById(id) }.getOrNull()
        }
        val model = activeProfile?.modelId?.takeIf { it.isNotBlank() } ?: "gpt-3.5-turbo"

        val sources = researchSourceDao.getSelectedBySession(targetSessionId)
        // Bug fix: include the fetched page content (extracted_text) in the
        // synthesis prompt, not just title+snippet. Previously the FETCHING
        // phase's output was discarded.
        val fetchedContent = sources.mapNotNull { source ->
            val text = source.extractedText?.take(MAX_CONTENT_PER_SOURCE_FOR_SYNTHESIS).orEmpty()
            val header = "${source.title} (${source.domain})\nURL: ${source.url}"
            if (text.isNotBlank()) {
                "$header\nContent: $text"
            } else if (source.snippet.isNotBlank()) {
                "$header\nSnippet: ${source.snippet}"
            } else {
                null
            }
        }.joinToString("\n\n---\n\n")

        if (fetchedContent.isBlank()) {
            val emptySummary = "No content available for synthesis."
            _uiState.update { it.copy(
                summary = emptySummary,
                isStreamingSummary = false,
            ) }
            // Persist the empty-result summary too so the UI shows it on re-entry.
            researchSessionDao.updateSummary(
                id = targetSessionId,
                status = ResearchStatus.COMPLETE.name,
                summary = emptySummary,
                finalReportMarkdown = null,
                category = null,
                totalRounds = 1,
                totalFindings = 0,
                updatedAt = System.currentTimeMillis(),
            )
            return
        }

        val systemPrompt = """You are a research assistant. Synthesize the following sources into a comprehensive, well-structured answer for the user's query. Include key findings, cite sources by name, and highlight any contradictions or gaps. Use markdown formatting."""
        val userPrompt = "Query: $query\n\nSources:\n$fetchedContent"

        val request = ChatRequest(
            model = model,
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
            val finalSummary = contentBuilder.toString()
            _uiState.update { it.copy(
                summary = finalSummary,
                isStreamingSummary = false,
                streamingContent = "",
            ) }
            // Bug fix: persist the synthesized summary so it survives process
            // death. Previously lost on every app kill / rotation if the
            // user navigated away.
            researchSessionDao.updateSummary(
                id = targetSessionId,
                status = ResearchStatus.COMPLETE.name,
                summary = finalSummary,
                finalReportMarkdown = null,
                category = null,
                totalRounds = 1,
                totalFindings = sources.size,
                updatedAt = System.currentTimeMillis(),
            )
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
                researchSessionDao.updateSummary(
                    id = state.sessionId,
                    status = ResearchStatus.QUEUED.name,
                    summary = null,
                    finalReportMarkdown = null,
                    category = null,
                    totalRounds = 0,
                    totalFindings = 0,
                    updatedAt = System.currentTimeMillis(),
                )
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

    private companion object {
        // Cap per-source content fed to the synthesis prompt so the total
        // prompt size stays under typical model context limits. With 5
        // selected sources × 3000 chars + ~500 chars of headers/prompt
        // scaffolding ≈ 16k chars (~4k tokens), well within gpt-3.5/gpt-4.
        const val MAX_CONTENT_PER_SOURCE_FOR_SYNTHESIS = 3000
    }
}
