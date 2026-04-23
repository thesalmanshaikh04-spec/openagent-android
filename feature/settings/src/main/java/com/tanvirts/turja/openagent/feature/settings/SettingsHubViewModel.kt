package com.tanvirts.turja.openagent.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.datastore.ThemeMode
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.core.database.dao.McpServerDao
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsHubViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val providerProfileDao: ProviderProfileDao,
    private val mcpServerDao: McpServerDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsHubUiState())
    val uiState: StateFlow<SettingsHubUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SettingsNavigationEvent>()
    val navigationEvents: SharedFlow<SettingsNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        loadPreferences()
    }

    private fun loadPreferences() {
        viewModelScope.launch(dispatchers.io) {
            try {
                combine(
                    userPreferencesRepository.userPreferences,
                    providerProfileDao.observeAll(),
                    mcpServerDao.observeAll(),
                ) { prefs, providers, servers ->
                    _uiState.update {
                        it.copy(
                            themeMode = prefs.themeMode,
                            dynamicColorEnabled = prefs.dynamicColorEnabled,
                            streamResponses = prefs.streamResponses,
                            sendWithEnter = prefs.sendWithEnter,
                            showTokenCount = prefs.showTokenCount,
                            verboseToolCalls = prefs.verboseToolCalls,
                            autoSaveVoiceSessions = prefs.autoSaveVoiceSessions,
                            maxResearchDepth = prefs.maxResearchDepth,
                            language = prefs.language,
                            providerCount = providers.size,
                            mcpServerCount = servers.size,
                            isLoading = false,
                        )
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onEvent(event: SettingsHubEvent) {
        when (event) {
            is SettingsHubEvent.SetThemeMode -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.updateThemeMode(event.mode)
                }
            }
            is SettingsHubEvent.SetDynamicColor -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setDynamicColorEnabled(event.enabled)
                }
            }
            is SettingsHubEvent.SetStreamResponses -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setStreamResponses(event.enabled)
                }
            }
            is SettingsHubEvent.SetSendWithEnter -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setSendWithEnter(event.enabled)
                }
            }
            is SettingsHubEvent.SetShowTokenCount -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setShowTokenCount(event.enabled)
                }
            }
            is SettingsHubEvent.SetVerboseToolCalls -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setVerboseToolCalls(event.enabled)
                }
            }
            is SettingsHubEvent.SetAutoSaveVoiceSessions -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setAutoSaveVoiceSessions(event.enabled)
                }
            }
            is SettingsHubEvent.SetMaxResearchDepth -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setMaxResearchDepth(event.depth)
                }
            }
            is SettingsHubEvent.SetLanguage -> {
                viewModelScope.launch(dispatchers.io) {
                    userPreferencesRepository.setLanguage(event.language)
                }
            }
            SettingsHubEvent.NavigateToProviders -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateToProviders) }
            }
            SettingsHubEvent.NavigateToMcpServers -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateToMcpServers) }
            }
            SettingsHubEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateBack) }
            }
        }
    }
}
