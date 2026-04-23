package com.tanvirts.turja.openagent.feature.settings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.McpServerDao
import com.tanvirts.turja.openagent.core.database.entity.McpServerEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class McpServerEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mcpServerDao: McpServerDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val serverId: String? = savedStateHandle["serverId"]

    private val _uiState = MutableStateFlow(McpServerEditUiState())
    val uiState: StateFlow<McpServerEditUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SettingsNavigationEvent>()
    val navigationEvents: SharedFlow<SettingsNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        if (serverId != null) {
            loadServer()
        } else {
            _uiState.update { it.copy(isLoaded = true) }
        }
    }

    private fun loadServer() {
        viewModelScope.launch(dispatchers.io) {
            try {
                val server = mcpServerDao.getById(serverId!!)
                if (server != null) {
                    _uiState.update {
                        it.copy(
                            serverId = server.id,
                            name = server.name,
                            baseUrl = server.baseUrl,
                            authType = server.authType,
                            enabled = server.enabled,
                            isLoaded = true,
                        )
                    }
                } else {
                    _uiState.update { it.copy(error = "Server not found", isLoaded = true) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoaded = true) }
            }
        }
    }

    fun onEvent(event: McpServerEditEvent) {
        when (event) {
            is McpServerEditEvent.SetName -> _uiState.update { it.copy(name = event.name) }
            is McpServerEditEvent.SetBaseUrl -> _uiState.update { it.copy(baseUrl = event.url) }
            is McpServerEditEvent.SetAuthType -> _uiState.update { it.copy(authType = event.authType) }
            is McpServerEditEvent.SetEnabled -> _uiState.update { it.copy(enabled = event.enabled) }
            McpServerEditEvent.Save -> saveServer()
            McpServerEditEvent.DismissError -> _uiState.update { it.copy(error = null) }
            McpServerEditEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateBack) }
            }
        }
    }

    private fun saveServer() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(error = "Name is required") }
            return
        }
        if (state.baseUrl.isBlank()) {
            _uiState.update { it.copy(error = "Base URL is required") }
            return
        }

        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch(dispatchers.io) {
            try {
                val now = System.currentTimeMillis()
                val existing = state.serverId?.let { mcpServerDao.getById(it) }
                val entity = McpServerEntity(
                    id = state.serverId ?: UUID.randomUUID().toString(),
                    name = state.name.trim(),
                    baseUrl = state.baseUrl.trim().trimEnd('/'),
                    authType = state.authType,
                    authRefId = existing?.authRefId,
                    enabled = state.enabled,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                )
                mcpServerDao.insert(entity)
                _navigationEvents.emit(SettingsNavigationEvent.NavigateBack)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }
}
