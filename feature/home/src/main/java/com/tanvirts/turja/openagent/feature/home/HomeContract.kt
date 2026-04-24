package com.tanvirts.turja.openagent.feature.home

import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.common.model.ProviderType

data class HomeUiState(
    val greeting: String = "Good Day",
    val activeProviderName: String? = null,
    val activeProviderType: ProviderType? = null,
    val activeModelId: String? = null,
    val totalConversations: Int = 0,
    val totalWorkspaces: Int = 0,
    val totalFiles: Int = 0,
    val recentChats: List<RecentChatItem> = emptyList(),
    val activeWorkspaces: List<ActiveWorkspaceItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

data class RecentChatItem(
    val id: String,
    val title: String,
    val mode: ConversationMode,
    val updatedAt: Long,
    val workspaceName: String?,
    val pinned: Boolean,
)

data class ActiveWorkspaceItem(
    val id: String,
    val name: String,
    val color: Long,
    val chatCount: Int,
    val fileCount: Int,
)

sealed interface HomeEvent {
    data object Refresh : HomeEvent
    data class ChatClicked(val chatId: String) : HomeEvent
    data class WorkspaceClicked(val workspaceId: String) : HomeEvent
    data object NewChat : HomeEvent
    data object NewVoiceChat : HomeEvent
    data object NewResearch : HomeEvent
    data object BrowseFiles : HomeEvent
    data object OpenSettings : HomeEvent
    data object OpenScheduler : HomeEvent
    data object DismissError : HomeEvent
}
