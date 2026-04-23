package com.tanvirts.turja.openagent.feature.onboarding

import com.tanvirts.turja.openagent.core.common.model.ProviderType

enum class OnboardingStep(val index: Int) {
    WELCOME(0),
    PROVIDER_SELECTION(1),
    API_KEY_SETUP(2),
    MODEL_CONFIG(3),
    COMPLETE(4);

    companion object {
        fun fromIndex(index: Int): OnboardingStep = entries.getOrElse(index) { WELCOME }
    }
}

data class OnboardingUiState(
    val currentStep: OnboardingStep = OnboardingStep.WELCOME,
    val selectedProviderType: ProviderType? = null,
    val providerName: String = "",
    val baseUrl: String = "",
    val apiKey: String = "",
    val apiKeyVisible: Boolean = false,
    val modelId: String = "",
    val temperature: Float = 0.7f,
    val topP: Float = 1.0f,
    val maxTokens: Int = 4096,
    val supportsStreaming: Boolean = true,
    val supportsTools: Boolean = false,
    val supportsVision: Boolean = false,
    val supportsJson: Boolean = false,
    val isProcessing: Boolean = false,
    val error: String? = null,
    val isComplete: Boolean = false,
)

sealed interface OnboardingEvent {
    data class ProviderSelected(val type: ProviderType) : OnboardingEvent()
    data class ProviderNameChanged(val name: String) : OnboardingEvent()
    data class BaseUrlChanged(val url: String) : OnboardingEvent()
    data class ApiKeyChanged(val key: String) : OnboardingEvent()
    data object ToggleApiKeyVisibility : OnboardingEvent()
    data class ModelIdChanged(val modelId: String) : OnboardingEvent()
    data class TemperatureChanged(val temperature: Float) : OnboardingEvent()
    data class TopPChanged(val topP: Float) : OnboardingEvent()
    data class MaxTokensChanged(val maxTokens: Int) : OnboardingEvent()
    data class SupportsStreamingChanged(val enabled: Boolean) : OnboardingEvent()
    data object NextStep : OnboardingEvent()
    data object PreviousStep : OnboardingEvent()
    data object CompleteOnboarding : OnboardingEvent()
    data object DismissError : OnboardingEvent()
}
