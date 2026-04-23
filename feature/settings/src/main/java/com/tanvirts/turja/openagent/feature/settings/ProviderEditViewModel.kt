package com.tanvirts.turja.openagent.feature.settings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import com.tanvirts.turja.openagent.core.database.entity.ProviderProfileEntity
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
class ProviderEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val providerProfileDao: ProviderProfileDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val providerId: String? = savedStateHandle["providerId"]

    private val _uiState = MutableStateFlow(ProviderEditUiState())
    val uiState: StateFlow<ProviderEditUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SettingsNavigationEvent>()
    val navigationEvents: SharedFlow<SettingsNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        if (providerId != null) {
            loadProvider()
        } else {
            _uiState.update { it.copy(isLoaded = true) }
        }
    }

    private fun loadProvider() {
        viewModelScope.launch(dispatchers.io) {
            try {
                val provider = providerProfileDao.getById(providerId!!)
                if (provider != null) {
                    _uiState.update {
                        it.copy(
                            providerId = provider.id,
                            name = provider.name,
                            providerType = provider.providerType,
                            baseUrl = provider.baseUrl,
                            modelId = provider.modelId ?: "",
                            temperature = provider.temperature?.toString() ?: "",
                            topP = provider.topP?.toString() ?: "",
                            maxTokens = provider.maxTokens?.toString() ?: "",
                            supportsVision = provider.supportsVision,
                            supportsTools = provider.supportsTools,
                            supportsStreaming = provider.supportsStreaming,
                            supportsJson = provider.supportsJson,
                            isLoaded = true,
                        )
                    }
                } else {
                    _uiState.update { it.copy(error = "Provider not found", isLoaded = true) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoaded = true) }
            }
        }
    }

    fun onEvent(event: ProviderEditEvent) {
        when (event) {
            is ProviderEditEvent.SetName -> _uiState.update { it.copy(name = event.name) }
            is ProviderEditEvent.SetProviderType -> _uiState.update { it.copy(providerType = event.type) }
            is ProviderEditEvent.SetBaseUrl -> _uiState.update { it.copy(baseUrl = event.url) }
            is ProviderEditEvent.SetModelId -> _uiState.update { it.copy(modelId = event.modelId) }
            is ProviderEditEvent.SetTemperature -> _uiState.update { it.copy(temperature = event.temp) }
            is ProviderEditEvent.SetTopP -> _uiState.update { it.copy(topP = event.topP) }
            is ProviderEditEvent.SetMaxTokens -> _uiState.update { it.copy(maxTokens = event.maxTokens) }
            is ProviderEditEvent.SetSupportsVision -> _uiState.update { it.copy(supportsVision = event.enabled) }
            is ProviderEditEvent.SetSupportsTools -> _uiState.update { it.copy(supportsTools = event.enabled) }
            is ProviderEditEvent.SetSupportsStreaming -> _uiState.update { it.copy(supportsStreaming = event.enabled) }
            is ProviderEditEvent.SetSupportsJson -> _uiState.update { it.copy(supportsJson = event.enabled) }
            ProviderEditEvent.Save -> saveProvider()
            ProviderEditEvent.DismissError -> _uiState.update { it.copy(error = null) }
            ProviderEditEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateBack) }
            }
        }
    }

    private fun saveProvider() {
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
                val entity = ProviderProfileEntity(
                    id = state.providerId ?: UUID.randomUUID().toString(),
                    name = state.name.trim(),
                    providerType = state.providerType,
                    baseUrl = state.baseUrl.trim().trimEnd('/'),
                    modelId = state.modelId.ifBlank { null },
                    temperature = state.temperature.toFloatOrNull(),
                    topP = state.topP.toFloatOrNull(),
                    maxTokens = state.maxTokens.toIntOrNull(),
                    supportsVision = state.supportsVision,
                    supportsTools = state.supportsTools,
                    supportsStreaming = state.supportsStreaming,
                    supportsJson = state.supportsJson,
                    createdAt = if (state.providerId != null) {
                        providerProfileDao.getById(state.providerId)?.createdAt ?: now
                    } else now,
                    updatedAt = now,
                )
                providerProfileDao.insert(entity)
                _navigationEvents.emit(SettingsNavigationEvent.NavigateBack)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }
}
