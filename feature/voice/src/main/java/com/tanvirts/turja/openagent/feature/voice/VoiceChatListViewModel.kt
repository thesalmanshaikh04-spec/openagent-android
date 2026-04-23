package com.tanvirts.turja.openagent.feature.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.database.dao.ConversationDao
import com.tanvirts.turja.openagent.core.database.dao.MessageDao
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

data class VoiceSessionListUiState(
    val sessions: List<VoiceSessionListItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class VoiceSessionListItem(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val workspaceName: String?,
    val pinned: Boolean,
    val lastMessagePreview: String?,
    val messageCount: Int,
    val durationMs: Long = 0L,
)

sealed interface VoiceListEvent {
    data class Search(val query: String) : VoiceListEvent()
    data class SessionClicked(val id: String) : VoiceListEvent()
    data class TogglePin(val id: String) : VoiceListEvent()
    data class DeleteSession(val id: String) : VoiceListEvent()
    data object NewVoiceSession : VoiceListEvent()
    data object Refresh : VoiceListEvent()
    data object DismissError : VoiceListEvent()
}

@HiltViewModel
class VoiceChatListViewModel @Inject constructor(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val workspaceDao: WorkspaceDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceSessionListUiState())
    val uiState: StateFlow<VoiceSessionListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<VoiceNavigationEvent>()
    val navigationEvents: SharedFlow<VoiceNavigationEvent> = _navigationEvents.asSharedFlow()

    private var listJob: Job? = null

    init {
        loadSessions()
    }

    fun onEvent(event: VoiceListEvent) {
        when (event) {
            is VoiceListEvent.Search -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                loadSessions()
            }
            is VoiceListEvent.SessionClicked -> viewModelScope.launch {
                _navigationEvents.emit(VoiceNavigationEvent.OpenVoiceSession(event.id))
            }
            is VoiceListEvent.TogglePin -> togglePin(event.id)
            is VoiceListEvent.DeleteSession -> deleteSession(event.id)
            VoiceListEvent.NewVoiceSession -> viewModelScope.launch {
                _navigationEvents.emit(VoiceNavigationEvent.OpenNewVoiceSession)
            }
            VoiceListEvent.Refresh -> loadSessions()
            VoiceListEvent.DismissError -> _uiState.update { it.copy(error = null) }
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
                            conversationDao.observeByWorkspaceAndMode(
                                workspaceId,
                                ConversationMode.VOICE.name,
                            )
                        } else {
                            conversationDao.observeAll()
                        },
                        workspaceDao.observeActive(),
                    ) { conversations, workspaces ->
                        val filtered = applyFilters(conversations)
                        val items = filtered.map { conv ->
                            val ws = workspaces.find { it.id == conv.workspaceId }
                            val lastMsg = runCatching {
                                messageDao.getLastInConversation(conv.id)
                            }.getOrNull()
                            val msgCount = runCatching {
                                messageDao.countByConversation(conv.id)
                            }.getOrNull() ?: 0

                            VoiceSessionListItem(
                                id = conv.id,
                                title = conv.title,
                                updatedAt = conv.updatedAt,
                                workspaceName = ws?.name,
                                pinned = conv.pinned,
                                lastMessagePreview = lastMsg?.content?.take(80),
                                messageCount = msgCount,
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
                    error = e.message ?: "Failed to load voice sessions",
                ) }
            }
        }
    }

    private fun applyFilters(
        conversations: List<com.tanvirts.turja.openagent.core.database.entity.ConversationEntity>,
    ): List<com.tanvirts.turja.openagent.core.database.entity.ConversationEntity> {
        val query = _uiState.value.searchQuery
        if (query.isBlank()) return conversations
        val lower = query.lowercase()
        return conversations.filter { it.title.lowercase().contains(lower) }
    }

    private fun togglePin(conversationId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                val conv = conversationDao.getById(conversationId) ?: return@launch
                conversationDao.setPinned(conversationId, !conv.pinned, System.currentTimeMillis())
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to toggle pin") }
            }
        }
    }

    private fun deleteSession(conversationId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                conversationDao.deleteById(conversationId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete session") }
            }
        }
    }
}
