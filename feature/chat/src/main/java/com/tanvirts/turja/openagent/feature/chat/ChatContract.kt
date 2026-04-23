package com.tanvirts.turja.openagent.feature.chat

import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.designsystem.component.ToolCallStatus

data class ConversationListUiState(
    val conversations: List<ConversationListItem> = emptyList(),
    val searchQuery: String = "",
    val filterMode: ConversationMode? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ConversationListItem(
    val id: String,
    val title: String,
    val mode: ConversationMode,
    val updatedAt: Long,
    val workspaceName: String?,
    val pinned: Boolean,
    val lastMessagePreview: String?,
    val messageCount: Int,
)

data class ChatDetailUiState(
    val conversationId: String = "",
    val title: String = "",
    val messages: List<ChatMessageItem> = emptyList(),
    val inputText: String = "",
    val isStreaming: Boolean = false,
    val streamingContent: String = "",
    val activeToolCalls: List<ActiveToolCallItem> = emptyList(),
    val activeProviderName: String? = null,
    val activeModelId: String? = null,
    val tokenCount: Int? = null,
    val sendWithEnter: Boolean = false,
    val streamResponses: Boolean = true,
    val showTokenCount: Boolean = false,
    val verboseToolCalls: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ChatMessageItem(
    val id: String,
    val role: MessageRole,
    val content: String,
    val timestamp: Long,
    val isStreaming: Boolean = false,
    val toolCalls: List<ToolCallItem> = emptyList(),
    val attachments: List<AttachmentItem> = emptyList(),
    val tokenCount: Int? = null,
)

enum class MessageRole { USER, ASSISTANT, SYSTEM, TOOL }

data class ToolCallItem(
    val id: String,
    val toolName: String,
    val status: ToolCallStatus,
    val inputPreview: String?,
    val outputPreview: String?,
    val executionTimeMs: Long?,
)

data class ActiveToolCallItem(
    val id: String,
    val toolName: String,
    val status: ToolCallStatus,
    val inputPreview: String?,
    val outputPreview: String?,
    val executionTimeMs: Long?,
)

data class AttachmentItem(
    val id: String,
    val name: String,
    val mime: String,
    val size: Long,
)

sealed interface ConversationListEvent {
    data class Search(val query: String) : ConversationListEvent()
    data class FilterByMode(val mode: ConversationMode?) : ConversationListEvent()
    data class ConversationClicked(val id: String) : ConversationListEvent()
    data class TogglePin(val id: String) : ConversationListEvent()
    data class DeleteConversation(val id: String) : ConversationListEvent()
    data object NewChat : ConversationListEvent()
    data object Refresh : ConversationListEvent()
    data object DismissError : ConversationListEvent()
}

sealed interface ChatDetailEvent {
    data class InputChanged(val text: String) : ChatDetailEvent()
    data object SendMessage : ChatDetailEvent()
    data object StopStreaming : ChatDetailEvent()
    data class RegenerateFrom(val messageId: String) : ChatDetailEvent()
    data object RetryLoad : ChatDetailEvent()
    data object DismissError : ChatDetailEvent()
    data object GoBack : ChatDetailEvent()
}

sealed interface ChatNavigationEvent {
    data class OpenChatDetail(val conversationId: String) : ChatNavigationEvent()
    data object OpenNewChat : ChatNavigationEvent()
    data object NavigateBack : ChatNavigationEvent()
}
