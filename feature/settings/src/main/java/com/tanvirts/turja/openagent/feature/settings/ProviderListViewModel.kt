package com.tanvirts.turja.openagent.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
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
class ProviderListViewModel @Inject constructor(
    private val providerProfileDao: ProviderProfileDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProviderListUiState())
    val uiState: StateFlow<ProviderListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SettingsNavigationEvent>()
    val navigationEvents: SharedFlow<SettingsNavigationEvent> = _navigationEvents.asSharedFlow()

    private var searchQuery = ""

    init {
        loadProviders()
    }

    private fun loadProviders() {
        viewModelScope.launch(dispatchers.io) {
            try {
                providerProfileDao.observeAll().collect { providers ->
                    val filtered = providers.filter { provider ->
                        searchQuery.isBlank() ||
                            provider.name.contains(searchQuery, ignoreCase = true) ||
                            provider.providerType.contains(searchQuery, ignoreCase = true)
                    }
                    val items = filtered.map { provider ->
                        ProviderItem(
                            id = provider.id,
                            name = provider.name,
                            providerType = provider.providerType,
                            baseUrl = provider.baseUrl,
                            modelId = provider.modelId,
                            supportsStreaming = provider.supportsStreaming,
                            supportsTools = provider.supportsTools,
                            supportsVision = provider.supportsVision,
                        )
                    }
                    _uiState.update { it.copy(providers = items, isLoading = false, error = null) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onEvent(event: ProviderListEvent) {
        when (event) {
            is ProviderListEvent.Search -> {
                searchQuery = event.query
                _uiState.update { it.copy(searchQuery = event.query) }
            }
            is ProviderListEvent.ProviderClicked -> {
                viewModelScope.launch {
                    _navigationEvents.emit(SettingsNavigationEvent.NavigateToProviderEdit(event.providerId))
                }
            }
            is ProviderListEvent.DeleteProvider -> {
                viewModelScope.launch(dispatchers.io) {
                    providerProfileDao.deleteById(event.providerId)
                }
            }
            ProviderListEvent.AddProvider -> {
                viewModelScope.launch {
                    _navigationEvents.emit(SettingsNavigationEvent.NavigateToProviderEdit(null))
                }
            }
            ProviderListEvent.Refresh -> {
                _uiState.update { it.copy(error = null) }
            }
            ProviderListEvent.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }
            ProviderListEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(SettingsNavigationEvent.NavigateBack) }
            }
        }
    }
}
