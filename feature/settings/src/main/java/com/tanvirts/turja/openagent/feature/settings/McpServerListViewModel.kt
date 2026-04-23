package com.tanvirts.turja.openagent.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.McpServerDao
import com.tanvirts.turja.openagent.core.database.dao.McpToolDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class McpServerListViewModel @Inject constructor(
    private val mcpServerDao: McpServerDao,
    private val mcpToolDao: McpToolDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(McpServerListUiState())
    val uiState: StateFlow<McpServerListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SettingsNavigationEvent>()
    val navigationEvents: SharedFlow<SettingsNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        loadServers()
    }

    private fun loadServers() {
        viewModelScope.launch(dispatchers.io) {
            try {
                mcpServerDao.observeAll().collect { servers ->
                    val items = servers.map { server ->
                        val toolCount = runCatching { mcpToolDao.getByServer(server.id).size }.getOrNull() ?: 0
                        McpServerItem(
                            id = server.id,
                            name = server.name,
                            baseUrl = server.baseUrl,
                            authType = server.authType,
                            enabled = server.enabled,
                            toolCount = toolCount,
                        )
                    }
                    _uiState.update { it.copy(servers = items, isLoading = false, error = null) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onEvent(event: McpServerListEvent) {
        when (event) {
            is McpServerListEvent.ServerClicked -> {
                viewModelScope.launch {
                    _navigationEvents.emit(SettingsNavigationEvent.NavigateToMcpServerEdit(event.serverId))
                }
            }
            is McpServerListEvent.DeleteServer -> {
                viewModelScope.launch(dispatchers.io) {
                    mcpServerDao.deleteById(event.serverId)
                }
            }
            is McpServerListEvent.ToggleServer -> {
                viewModelScope.launch(dispatchers.io) {
                    val server = mcpServerDao.getById(event.serverId)
                    if (server != null) {
                        mcpServerDao.update(server.copy(enabled = event.enabled, updatedAt = System.currentTimeMillis()))
                    }
                }
            }
            McpServerListEvent.AddServer -> {
                viewModelScope.launch {
                    _navigationEvents.emit(SettingsNavigationEvent.NavigateToMcpServerEdit(null))
                }
            }
            McpServerListEvent.Refresh -> {
                _uiState.update { it.copy(error = null) }
            }
            McpServerListEvent.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }
            McpServerListEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateBack) }
            }
        }
    }
}
