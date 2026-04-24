package com.tanvirts.turja.openagent.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.common.model.ProviderType
import com.tanvirts.turja.openagent.core.database.dao.ConversationDao
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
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
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val conversationDao: ConversationDao,
    private val workspaceDao: WorkspaceDao,
    private val providerProfileDao: ProviderProfileDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<HomeNavigationEvent>()
    val navigationEvents: SharedFlow<HomeNavigationEvent> = _navigationEvents.asSharedFlow()

    private var dashboardJob: Job? = null

    init {
        Log.d("HomeViewModel", "init: ViewModel created, starting loadDashboard")
        loadDashboard()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Refresh -> loadDashboard()
            is HomeEvent.ChatClicked -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenChat(event.chatId))
            }
            is HomeEvent.WorkspaceClicked -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenWorkspace(event.workspaceId))
            }
            HomeEvent.NewChat -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenNewChat)
            }
            HomeEvent.NewVoiceChat -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenNewVoiceChat)
            }
            HomeEvent.NewResearch -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenNewResearch)
            }
            HomeEvent.BrowseFiles -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenWorkspaceFiles)
            }
            HomeEvent.OpenSettings -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenSettings)
            }
            HomeEvent.OpenScheduler -> viewModelScope.launch {
                _navigationEvents.emit(HomeNavigationEvent.OpenScheduler)
            }
            HomeEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadDashboard() {
        dashboardJob?.cancel()
        dashboardJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                Log.d("HomeViewModel", "loadDashboard: starting flow collection")
                val prefs = userPreferencesRepository.userPreferences

                prefs.flatMapLatest { userPrefs ->
                    val greeting = buildGreeting()
                    Log.d("HomeViewModel", "flatMapLatest: prefs emitted, greeting=$greeting")

                    combine(
                        conversationDao.observeAll(),
                        workspaceDao.observeActive(),
                        providerProfileDao.observeAll(),
                    ) { conversations, workspaces, providers ->
                        Log.d("HomeViewModel", "combine emitted: ${conversations.size} convs, ${workspaces.size} ws, ${providers.size} provs")
                        val activeProfile = userPrefs.activeProviderProfileId?.let { id ->
                            providers.find { it.id == id }
                        }

                        val recentChats = conversations
                            .sortedByDescending { it.updatedAt }
                            .take(5)
                            .map { conv ->
                                val ws = workspaces.find { it.id == conv.workspaceId }
                                RecentChatItem(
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
                                )
                            }

                        val activeWorkspaces = workspaces.map { ws ->
                            ActiveWorkspaceItem(
                                id = ws.id,
                                name = ws.name,
                                color = ws.color,
                                chatCount = conversations.count { it.workspaceId == ws.id },
                                fileCount = 0,
                            )
                        }

                        _uiState.value = HomeUiState(
                            greeting = greeting,
                            activeProviderName = activeProfile?.name,
                            activeProviderType = try {
                                activeProfile?.providerType?.let {
                                    ProviderType.valueOf(it)
                                }
                            } catch (_: IllegalArgumentException) {
                                null
                            },
                            activeModelId = activeProfile?.modelId,
                            totalConversations = conversations.size,
                            totalWorkspaces = workspaces.size,
                            totalFiles = 0,
                            recentChats = recentChats,
                            activeWorkspaces = activeWorkspaces,
                            isLoading = false,
                            error = null,
                        )
                    }
                }.collect { }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "loadDashboard failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load dashboard",
                    )
                }
            }
        }
    }

    private fun buildGreeting(): String {
        val hour = LocalTime.now().hour
        return when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
}

sealed interface HomeNavigationEvent {
    data class OpenChat(val chatId: String) : HomeNavigationEvent
    data class OpenWorkspace(val workspaceId: String) : HomeNavigationEvent
    data object OpenNewChat : HomeNavigationEvent
    data object OpenNewVoiceChat : HomeNavigationEvent
    data object OpenNewResearch : HomeNavigationEvent
    data object OpenWorkspaceFiles : HomeNavigationEvent
    data object OpenSettings : HomeNavigationEvent
    data object OpenScheduler : HomeNavigationEvent
}
