package com.tanvirts.turja.openagent.feature.scheduler

data class SchedulerListUiState(
    val jobs: List<SchedulerJobItem> = emptyList(),
    val searchQuery: String = "",
    val filterEnabled: Boolean? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class SchedulerJobItem(
    val id: String,
    val type: String,
    val prompt: String,
    val intervalType: String,
    val enabled: Boolean,
    val nextRunAt: Long?,
    val lastRunAt: Long?,
    val workspaceId: String,
    val runCount: Int = 0,
    val lastRunStatus: String? = null,
)

data class SchedulerDetailUiState(
    val jobId: String = "",
    val type: String = "",
    val prompt: String = "",
    val intervalType: String = "ONE_TIME",
    val cronExpression: String? = null,
    val enabled: Boolean = true,
    val nextRunAt: Long? = null,
    val lastRunAt: Long? = null,
    val workspaceId: String = "",
    val runs: List<ScheduleRunItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ScheduleRunItem(
    val id: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val status: String,
    val outputConversationId: String?,
    val error: String?,
)

sealed interface SchedulerListEvent {
    data class Search(val query: String) : SchedulerListEvent()
    data class FilterEnabled(val enabled: Boolean?) : SchedulerListEvent()
    data class JobClicked(val jobId: String) : SchedulerListEvent()
    data class DeleteJob(val jobId: String) : SchedulerListEvent()
    data class ToggleJob(val jobId: String, val enabled: Boolean) : SchedulerListEvent()
    data object Refresh : SchedulerListEvent()
    data object DismissError : SchedulerListEvent()
}

sealed interface SchedulerDetailEvent {
    data class ToggleEnabled(val enabled: Boolean) : SchedulerDetailEvent()
    data object DeleteJob : SchedulerDetailEvent()
    data object RetryLoad : SchedulerDetailEvent()
    data object DismissError : SchedulerDetailEvent()
    data object GoBack : SchedulerDetailEvent()
}

sealed interface SchedulerNavigationEvent {
    data class OpenJob(val jobId: String) : SchedulerNavigationEvent()
    data object NavigateBack : SchedulerNavigationEvent()
}
