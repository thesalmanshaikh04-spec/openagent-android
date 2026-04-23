package com.tanvirts.turja.openagent.feature.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ResearchStatus
import com.tanvirts.turja.openagent.core.database.dao.ResearchSessionDao
import com.tanvirts.turja.openagent.core.database.dao.ResearchSourceDao
import com.tanvirts.turja.openagent.core.database.dao.WorkspaceDao
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResearchListViewModel @Inject constructor(
    private val researchSessionDao: ResearchSessionDao,
    private val researchSourceDao: ResearchSourceDao,
    private val workspaceDao: WorkspaceDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResearchSessionListUiState())
    val uiState: StateFlow<ResearchSessionListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ResearchNavigationEvent>()
    val navigationEvents: SharedFlow<ResearchNavigationEvent> = _navigationEvents.asSharedFlow()

    private var listJob: Job? = null

    init {
        loadSessions()
    }

    fun onEvent(event: ResearchListEvent) {
        when (event) {
            is ResearchListEvent.Search -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                loadSessions()
            }
            is ResearchListEvent.SessionClicked -> viewModelScope.launch {
                _navigationEvents.emit(ResearchNavigationEvent.OpenSession(event.id))
            }
            is ResearchListEvent.DeleteSession -> deleteSession(event.id)
            ResearchListEvent.NewResearch -> viewModelScope.launch {
                _navigationEvents.emit(ResearchNavigationEvent.OpenNewResearch)
            }
            ResearchListEvent.Refresh -> loadSessions()
            ResearchListEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadSessions() {
        listJob?.cancel()
        listJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                userPreferencesRepository.userPreferences.flatMapLatest { prefs ->
                    val workspaceId = prefs.activeWorkspaceId

                    combine(
                        if (workspaceId != null) {
                            researchSessionDao.observeByWorkspace(workspaceId)
                        } else {
                            researchSessionDao.observeByWorkspace("")
                        },
                        workspaceDao.observeActive(),
                    ) { sessions, workspaces ->
                        val filtered = applyFilters(sessions)
                        val items = filtered.map { session ->
                            val ws = workspaces.find { it.id == session.workspaceId }
                            val sourceCount = runCatching {
                                researchSourceDao.getBySession(session.id).size
                            }.getOrNull() ?: 0

                            ResearchSessionListItem(
                                id = session.id,
                                query = session.query,
                                status = try {
                                    ResearchStatus.valueOf(session.status)
                                } catch (_: IllegalArgumentException) {
                                    ResearchStatus.QUEUED
                                },
                                sourceCount = sourceCount,
                                updatedAt = session.updatedAt,
                                workspaceName = ws?.name,
                            )
                        }

                        _uiState.update { it.copy(
                            sessions = items,
                            isLoading = false,
                            error = null,
                        ) }
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load research sessions",
                ) }
            }
        }
    }

    private fun applyFilters(
        sessions: List<com.tanvirts.turja.openagent.core.database.entity.ResearchSessionEntity>,
    ): List<com.tanvirts.turja.openagent.core.database.entity.ResearchSessionEntity> {
        val query = _uiState.value.searchQuery
        if (query.isBlank()) return sessions
        val lower = query.lowercase()
        return sessions.filter { it.query.lowercase().contains(lower) }
    }

    private fun deleteSession(sessionId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                researchSourceDao.deleteBySession(sessionId)
                researchSessionDao.deleteById(sessionId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete session") }
            }
        }
    }
}
