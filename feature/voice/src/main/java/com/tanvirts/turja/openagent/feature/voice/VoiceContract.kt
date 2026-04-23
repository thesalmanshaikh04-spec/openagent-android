package com.tanvirts.turja.openagent.feature.voice

import com.tanvirts.turja.openagent.core.designsystem.component.ToolCallStatus

data class VoiceChatUiState(
    val conversationId: String = "",
    val title: String = "Voice Chat",
    val messages: List<VoiceTranscriptItem> = emptyList(),
    val isListening: Boolean = false,
    val isStreaming: Boolean = false,
    val isSpeaking: Boolean = false,
    val streamingContent: String = "",
    val currentTranscription: String = "",
    val amplitudes: List<Float> = emptyList(),
    val playbackAmplitudes: List<Float> = emptyList(),
    val playbackPosition: Int = -1,
    val activeProviderName: String? = null,
    val activeModelId: String? = null,
    val tokenCount: Int? = null,
    val verboseToolCalls: Boolean = false,
    val autoSaveVoiceSessions: Boolean = true,
    val language: String = "en",
    val isPaused: Boolean = false,
    val sessionDurationMs: Long = 0L,
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class VoiceTranscriptItem(
    val id: String,
    val role: VoiceMessageRole,
    val content: String,
    val timestamp: Long,
    val isStreaming: Boolean = false,
    val toolCalls: List<VoiceToolCallItem> = emptyList(),
)

enum class VoiceMessageRole { USER, ASSISTANT, SYSTEM, TOOL }

data class VoiceToolCallItem(
    val id: String,
    val toolName: String,
    val status: ToolCallStatus,
    val inputPreview: String?,
    val outputPreview: String?,
    val executionTimeMs: Long?,
)

sealed interface VoiceChatEvent {
    data object ToggleListening : VoiceChatEvent()
    data object StopSpeaking : VoiceChatEvent()
    data object StopStreaming : VoiceChatEvent()
    data object TogglePause : VoiceChatEvent()
    data object RetryLoad : VoiceChatEvent()
    data object DismissError : VoiceChatEvent()
    data object GoBack : VoiceChatEvent()
    data object NewVoiceSession : VoiceChatEvent()
    data class DeleteSession(val conversationId: String) : VoiceChatEvent()
}

sealed interface VoiceNavigationEvent {
    data class OpenVoiceSession(val conversationId: String) : VoiceNavigationEvent()
    data object OpenNewVoiceSession : VoiceNavigationEvent()
    data object NavigateBack : VoiceNavigationEvent()
}
