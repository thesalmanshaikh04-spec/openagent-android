package com.tanvirts.turja.openagent.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.common.model.ProviderType
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    val totalPages = OnboardingStep.entries.size - 1
    val progressPage = when (state.currentStep) {
        OnboardingStep.WELCOME -> 0
        OnboardingStep.PROVIDER_SELECTION -> 1
        OnboardingStep.API_KEY_SETUP -> 2
        OnboardingStep.MODEL_CONFIG -> 3
        OnboardingStep.COMPLETE -> totalPages
    }
    val progress = progressPage.toFloat() / totalPages.toFloat()

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        if (state.currentStep != OnboardingStep.WELCOME && state.currentStep != OnboardingStep.COMPLETE) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .height(4.dp),
                color = OpenAgentColors.EmberGold,
                trackColor = OpenAgentColors.StormGray,
            )
        }

        AnimatedContent(
            targetState = state.currentStep,
            transitionSpec = {
                if (targetState.index > initialState.index) {
                    slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                } else {
                    slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                }
            },
            label = "onboarding_step",
        ) { step ->
            when (step) {
                OnboardingStep.WELCOME -> WelcomeScreen(
                    onGetStarted = { viewModel.onEvent(OnboardingEvent.NextStep) },
                )

                OnboardingStep.PROVIDER_SELECTION -> ProviderSelectionScreen(
                    selectedProvider = state.selectedProviderType,
                    onProviderSelected = { viewModel.onEvent(OnboardingEvent.ProviderSelected(it)) },
                    onNext = { viewModel.onEvent(OnboardingEvent.NextStep) },
                    onBack = { viewModel.onEvent(OnboardingEvent.PreviousStep) },
                )

                OnboardingStep.API_KEY_SETUP -> {
                    val provider = state.selectedProviderType ?: return@AnimatedContent
                    ApiKeySetupScreen(
                        providerType = provider,
                        providerName = state.providerName,
                        apiKey = state.apiKey,
                        baseUrl = state.baseUrl,
                        apiKeyVisible = state.apiKeyVisible,
                        onApiKeyChanged = { viewModel.onEvent(OnboardingEvent.ApiKeyChanged(it)) },
                        onBaseUrlChanged = { viewModel.onEvent(OnboardingEvent.BaseUrlChanged(it)) },
                        onToggleApiKeyVisibility = { viewModel.onEvent(OnboardingEvent.ToggleApiKeyVisibility) },
                        onNext = { viewModel.onEvent(OnboardingEvent.NextStep) },
                        onBack = { viewModel.onEvent(OnboardingEvent.PreviousStep) },
                        isOllama = provider == ProviderType.OLLAMA,
                    )
                }

                OnboardingStep.MODEL_CONFIG -> ModelConfigScreen(
                    modelId = state.modelId,
                    temperature = state.temperature,
                    topP = state.topP,
                    maxTokens = state.maxTokens,
                    supportsStreaming = state.supportsStreaming,
                    onModelIdChanged = { viewModel.onEvent(OnboardingEvent.ModelIdChanged(it)) },
                    onTemperatureChanged = { viewModel.onEvent(OnboardingEvent.TemperatureChanged(it)) },
                    onTopPChanged = { viewModel.onEvent(OnboardingEvent.TopPChanged(it)) },
                    onMaxTokensChanged = { viewModel.onEvent(OnboardingEvent.MaxTokensChanged(it)) },
                    onSupportsStreamingChanged = {
                        val new = !state.supportsStreaming
                        viewModel.onEvent(OnboardingEvent.SupportsStreamingChanged(new))
                    },
                    onNext = { viewModel.onEvent(OnboardingEvent.CompleteOnboarding) },
                    onBack = { viewModel.onEvent(OnboardingEvent.PreviousStep) },
                    isProcessing = state.isProcessing,
                )

                OnboardingStep.COMPLETE -> OnboardingCompleteScreen(
                    onFinish = onFinish,
                    providerName = state.providerName,
                )
            }
        }

        if (state.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OpenAgentColors.RustRed.copy(alpha = 0.15f))
                    .padding(16.dp),
            ) {
                Text(
                    text = state.error!!,
                    color = OpenAgentColors.RustRed,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
