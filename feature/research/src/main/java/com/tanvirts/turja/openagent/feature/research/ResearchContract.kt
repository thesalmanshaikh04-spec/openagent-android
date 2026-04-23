package com.tanvirts.turja.openagent.feature.research

import com.tanvirts.turja.openagent.core.common.model.ResearchStatus

data class ResearchSessionListUiState(
    val sessions: List<ResearchSessionListItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ResearchSessionListItem(
    val id: String,
    val query: String,
    val status: ResearchStatus,
    val sourceCount: Int,
    val updatedAt: Long,
    val workspaceName: String? = null,
)

data class ResearchSessionUiState(
    val sessionId: String = "",
    val query: String = "",
    val status: ResearchStatus = ResearchStatus.QUEUED,
    val sources: List<ResearchSourceItem> = emptyList(),
    val summary: String = "",
    val isStreamingSummary: Boolean = false,
    val streamingContent: String = "",
    val selectedSourceCount: Int = 0,
    val totalSourceCount: Int = 0,
    val maxResearchDepth: Int = 3,
    val searchQueryText: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ResearchSourceItem(
    val id: String,
    val url: String,
    val title: String,
    val domain: String,
    val snippet: String,
    val score: Float?,
    val selected: Boolean,
    val hasExtractedText: Boolean,
)

data class SourceViewerUiState(
    val sourceId: String = "",
    val title: String = "",
    val url: String = "",
    val domain: String = "",
    val content: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)

sealed interface ResearchListEvent {
    data class Search(val query: String) : ResearchListEvent()
    data class SessionClicked(val id: String) : ResearchListEvent()
    data class DeleteSession(val id: String) : ResearchListEvent()
    data object NewResearch : ResearchListEvent()
    data object Refresh : ResearchListEvent()
    data object DismissError : ResearchListEvent()
}

sealed interface ResearchSessionEvent {
    data class SubmitQuery(val query: String) : ResearchSessionEvent()
    data class ToggleSource(val sourceId: String) : ResearchSessionEvent()
    data object ReResearch : ResearchSessionEvent()
    data object ReSynthesize : ResearchSessionEvent()
    data class ViewSource(val sourceId: String) : ResearchSessionEvent()
    data object RetryLoad : ResearchSessionEvent()
    data object DismissError : ResearchSessionEvent()
    data object GoBack : ResearchSessionEvent()
    data object CancelResearch : ResearchSessionEvent()
}

sealed interface ResearchNavigationEvent {
    data class OpenSession(val sessionId: String) : ResearchNavigationEvent()
    data class OpenSource(val sourceId: String) : ResearchNavigationEvent()
    data object OpenNewResearch : ResearchNavigationEvent()
    data object NavigateBack : ResearchNavigationEvent()
}
