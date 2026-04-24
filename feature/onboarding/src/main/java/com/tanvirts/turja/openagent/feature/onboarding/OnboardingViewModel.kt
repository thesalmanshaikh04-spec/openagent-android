package com.tanvirts.turja.openagent.feature.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ProviderType
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import com.tanvirts.turja.openagent.core.database.dao.WorkspaceDao
import com.tanvirts.turja.openagent.core.database.entity.ProviderProfileEntity
import com.tanvirts.turja.openagent.core.database.entity.WorkspaceEntity
import com.tanvirts.turja.openagent.core.common.result.isError
import com.tanvirts.turja.openagent.core.security.repository.SecretRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val providerProfileDao: ProviderProfileDao,
    private val workspaceDao: WorkspaceDao,
    private val secretRepository: SecretRepository,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.ProviderSelected -> handleProviderSelected(event.type)
            is OnboardingEvent.ProviderNameChanged -> _uiState.update { it.copy(providerName = event.name) }
            is OnboardingEvent.BaseUrlChanged -> _uiState.update { it.copy(baseUrl = event.url) }
            is OnboardingEvent.ApiKeyChanged -> _uiState.update { it.copy(apiKey = event.key) }
            is OnboardingEvent.ToggleApiKeyVisibility -> _uiState.update { it.copy(apiKeyVisible = !it.apiKeyVisible) }
            is OnboardingEvent.ModelIdChanged -> _uiState.update { it.copy(modelId = event.modelId) }
            is OnboardingEvent.TemperatureChanged -> _uiState.update { it.copy(temperature = event.temperature) }
            is OnboardingEvent.TopPChanged -> _uiState.update { it.copy(topP = event.topP) }
            is OnboardingEvent.MaxTokensChanged -> _uiState.update { it.copy(maxTokens = event.maxTokens) }
            is OnboardingEvent.SupportsStreamingChanged -> _uiState.update { it.copy(supportsStreaming = event.enabled) }
            is OnboardingEvent.NextStep -> handleNextStep()
            is OnboardingEvent.PreviousStep -> handlePreviousStep()
            is OnboardingEvent.CompleteOnboarding -> handleCompleteOnboarding()
            is OnboardingEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun handleProviderSelected(type: ProviderType) {
        val defaults = ProviderDefaults.forType(type)
        _uiState.update {
            it.copy(
                selectedProviderType = type,
                providerName = defaults.defaultName,
                baseUrl = defaults.baseUrl,
                modelId = defaults.defaultModel,
                supportsStreaming = defaults.supportsStreaming,
                supportsTools = defaults.supportsTools,
                supportsVision = defaults.supportsVision,
                supportsJson = defaults.supportsJson,
            )
        }
    }

    private fun handleNextStep() {
        val current = _uiState.value
        val nextIndex = current.currentStep.index + 1
        if (nextIndex < OnboardingStep.entries.size) {
            _uiState.update { it.copy(currentStep = OnboardingStep.fromIndex(nextIndex)) }
        }
    }

    private fun handlePreviousStep() {
        val current = _uiState.value
        val prevIndex = current.currentStep.index - 1
        if (prevIndex >= 0) {
            _uiState.update { it.copy(currentStep = OnboardingStep.fromIndex(prevIndex), error = null) }
        }
    }

    private fun handleCompleteOnboarding() {
        val state = _uiState.value
        Log.d("OnboardingVM", "handleCompleteOnboarding: provider=${state.selectedProviderType}, apiKey=${state.apiKey.isNotBlank()}, modelId=${state.modelId}")
        val providerType = state.selectedProviderType ?: run {
            Log.e("OnboardingVM", "No provider selected!")
            _uiState.update { it.copy(error = "No provider selected") }
            return
        }

        _uiState.update { it.copy(isProcessing = true, error = null) }

        viewModelScope.launch(dispatcherProvider.io) {
            try {
                val profileId = UUID.randomUUID().toString()
                val now = Instant.now().toEpochMilli()
                Log.d("OnboardingVM", "Creating profile: id=$profileId, type=${providerType.name}")

                val entity = ProviderProfileEntity(
                    id = profileId,
                    name = state.providerName.ifBlank { providerType.name },
                    providerType = providerType.name,
                    baseUrl = state.baseUrl,
                    modelId = state.modelId.ifBlank { null },
                    temperature = state.temperature,
                    topP = state.topP,
                    maxTokens = state.maxTokens,
                    supportsVision = state.supportsVision,
                    supportsTools = state.supportsTools,
                    supportsStreaming = state.supportsStreaming,
                    supportsJson = state.supportsJson,
                    createdAt = now,
                    updatedAt = now,
                )
                providerProfileDao.insert(entity)
                Log.d("OnboardingVM", "Profile inserted successfully")

                val defaultWorkspaceId = "default_workspace"
                if (workspaceDao.getById(defaultWorkspaceId) == null) {
                    workspaceDao.insert(
                        WorkspaceEntity(
                            id = defaultWorkspaceId,
                            name = "Default Workspace",
                            description = "Your default workspace",
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                    Log.d("OnboardingVM", "Default workspace created")
                }

                if (state.apiKey.isNotBlank()) {
                    Log.d("OnboardingVM", "Storing API key for profile $profileId")
                    val result = secretRepository.store(
                        profileId = profileId,
                        alias = "api_key",
                        plaintext = state.apiKey,
                    )
                    if (result.isError()) {
                        val errMsg = (result as com.tanvirts.turja.openagent.core.common.result.AppResult.Error).error.getDisplayMessage()
                        Log.e("OnboardingVM", "Secret store failed: $errMsg")
                        _uiState.update {
                            it.copy(
                                isProcessing = false,
                                error = errMsg,
                            )
                        }
                        return@launch
                    }
                    Log.d("OnboardingVM", "API key stored successfully")
                }

                userPreferencesRepository.setActiveProviderProfileId(profileId)
                userPreferencesRepository.setLastUsedProviderType(providerType.name)
                userPreferencesRepository.updateOnboardingCompleted(true)
                Log.d("OnboardingVM", "Preferences updated, onboarding complete")

                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        currentStep = OnboardingStep.COMPLETE,
                        isComplete = true,
                    )
                }
            } catch (e: Exception) {
                Log.e("OnboardingVM", "handleCompleteOnboarding FAILED", e)
                _uiState.update { it.copy(isProcessing = false, error = e.message ?: "Failed to complete setup") }
            }
        }
    }
}

private data class ProviderDefaults(
    val defaultName: String,
    val baseUrl: String,
    val defaultModel: String,
    val supportsStreaming: Boolean,
    val supportsTools: Boolean,
    val supportsVision: Boolean,
    val supportsJson: Boolean,
) {
    companion object {
        fun forType(type: ProviderType): ProviderDefaults = when (type) {
            ProviderType.OPENAI -> ProviderDefaults(
                defaultName = "OpenAI",
                baseUrl = "https://api.openai.com/v1",
                defaultModel = "gpt-4o",
                supportsStreaming = true,
                supportsTools = true,
                supportsVision = true,
                supportsJson = true,
            )
            ProviderType.ANTHROPIC -> ProviderDefaults(
                defaultName = "Anthropic",
                baseUrl = "https://api.anthropic.com",
                defaultModel = "claude-sonnet-4-20250514",
                supportsStreaming = true,
                supportsTools = true,
                supportsVision = true,
                supportsJson = false,
            )
            ProviderType.GEMINI -> ProviderDefaults(
                defaultName = "Google Gemini",
                baseUrl = "https://generativelanguage.googleapis.com",
                defaultModel = "gemini-2.0-flash",
                supportsStreaming = true,
                supportsTools = true,
                supportsVision = true,
                supportsJson = true,
            )
            ProviderType.OLLAMA -> ProviderDefaults(
                defaultName = "Ollama",
                baseUrl = "http://localhost:11434",
                defaultModel = "llama3.2",
                supportsStreaming = true,
                supportsTools = false,
                supportsVision = false,
                supportsJson = false,
            )
            ProviderType.CUSTOM_REST -> ProviderDefaults(
                defaultName = "Custom Provider",
                baseUrl = "",
                defaultModel = "",
                supportsStreaming = true,
                supportsTools = false,
                supportsVision = false,
                supportsJson = false,
            )
        }
    }
}
