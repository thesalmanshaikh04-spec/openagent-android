package com.tanvirts.turja.openagent.feature.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun VoiceSessionScreen(
    onNavigateBack: () -> Unit,
    viewModel: VoiceSessionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                VoiceNavigationEvent.NavigateBack -> onNavigateBack()
                else -> { }
            }
        }
    }

    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = uiState.title,
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = { viewModel.onEvent(VoiceChatEvent.GoBack) },
                accentColor = OpenAgentColors.TealGlow,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OpenAgentGradients.surfaceGradient()),
        ) {
            when {
                uiState.isLoading -> {
                    LoadingState(message = "Loading voice session...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Error",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(VoiceChatEvent.RetryLoad) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(VoiceChatEvent.DismissError) },
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (uiState.messages.isEmpty()) {
                            VoiceEmptyContent(
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.weight(1f),
                            ) {
                                items(
                                    items = uiState.messages,
                                    key = { it.id },
                                ) { item ->
                                    VoiceTranscriptBubble(item = item)
                                }
                            }
                        }

                        if (uiState.isSpeaking) {
                            VoiceWaveformPanel(
                                amplitudes = uiState.playbackAmplitudes,
                                isPlaying = uiState.isSpeaking,
                                activeIndex = uiState.playbackPosition,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )

                            VoicePlaybackControls(
                                isSpeaking = uiState.isSpeaking,
                                isPaused = uiState.isPaused,
                                onStop = { viewModel.onEvent(VoiceChatEvent.StopSpeaking) },
                                onTogglePause = { viewModel.onEvent(VoiceChatEvent.TogglePause) },
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                        } else if (uiState.amplitudes.isNotEmpty() && uiState.isListening) {
                            VoiceWaveformPanel(
                                amplitudes = uiState.amplitudes,
                                isPlaying = true,
                                activeIndex = uiState.amplitudes.size - 1,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }

                        if (uiState.currentTranscription.isNotBlank() && uiState.isListening) {
                            Text(
                                text = uiState.currentTranscription,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                            )
                        }

                        VoiceMicButton(
                            isListening = uiState.isListening,
                            isStreaming = uiState.isStreaming,
                            isSpeaking = uiState.isSpeaking,
                            onClick = { viewModel.onEvent(VoiceChatEvent.ToggleListening) },
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                }
            }
        }
    }
}
