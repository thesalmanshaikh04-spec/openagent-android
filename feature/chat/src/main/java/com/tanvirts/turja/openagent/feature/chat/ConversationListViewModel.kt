package com.tanvirts.turja.openagent.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.database.dao.ConversationDao
import com.tanvirts.turja.openagent.core.database.dao.MessageDao
import com.tanvirts.turja.openagent.core.database.dao.WorkspaceDao
import com.tanvirts.turja.openagent.core.database.entity.ConversationEntity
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
class ConversationListViewModel @Inject constructor(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val workspaceDao: WorkspaceDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationListUiState())
    val uiState: StateFlow<ConversationListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ChatNavigationEvent>()
    val navigationEvents: SharedFlow<ChatNavigationEvent> = _navigationEvents.asSharedFlow()

    private var listJob: Job? = null

    init {
        loadConversations()
    }

    fun onEvent(event: ConversationListEvent) {
        when (event) {
            is ConversationListEvent.Search -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                loadConversations()
            }
            is ConversationListEvent.FilterByMode -> {
                _uiState.update { it.copy(filterMode = event.mode) }
                loadConversations()
            }
            is ConversationListEvent.ConversationClicked -> viewModelScope.launch {
                _navigationEvents.emit(ChatNavigationEvent.OpenChatDetail(event.id))
            }
            is ConversationListEvent.TogglePin -> togglePin(event.id)
            is ConversationListEvent.DeleteConversation -> deleteConversation(event.id)
            ConversationListEvent.NewChat -> viewModelScope.launch {
                _navigationEvents.emit(ChatNavigationEvent.OpenNewChat)
            }
            ConversationListEvent.Refresh -> loadConversations()
            ConversationListEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadConversations() {
        listJob?.cancel()
        listJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                userPreferencesRepository.userPreferences.flatMapLatest { prefs ->
                    val workspaceId = prefs.activeWorkspaceId

                    combine(
                        if (workspaceId != null) {
                            conversationDao.observeByWorkspace(workspaceId)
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

                            ConversationListItem(
                                id = conv.id,
                                title = conv.title,
                                mode = try {
                                    ConversationMode.valueOf(conv.mode)
                                } catch (_: IllegalArgumentException) {
                                    ConversationMode.CHAT
                                },
                                updatedAt = conv.updatedAt,
                                workspaceName = ws?.name,
                                pinned = conv.pinned,
                                lastMessagePreview = lastMsg?.content?.take(80),
                                messageCount = msgCount,
                            )
                        }

                        _uiState.update { it.copy(
                            conversations = items,
                            isLoading = false,
                            error = null,
                        ) }
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load conversations",
                ) }
            }
        }
    }

    private fun applyFilters(
        conversations: List<ConversationEntity>,
    ): List<ConversationEntity> {
        val state = _uiState.value
        var result = conversations

        if (state.filterMode != null) {
            result = result.filter { it.mode == state.filterMode.name }
        }

        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.lowercase()
            result = result.filter { it.title.lowercase().contains(query) }
        }

        return result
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

    private fun deleteConversation(conversationId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                conversationDao.deleteById(conversationId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete conversation") }
            }
        }
    }
}
