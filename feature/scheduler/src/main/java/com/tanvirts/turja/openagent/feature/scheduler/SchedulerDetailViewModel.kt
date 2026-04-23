package com.tanvirts.turja.openagent.feature.scheduler

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ScheduleJobDao
import com.tanvirts.turja.openagent.core.database.dao.ScheduleRunDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SchedulerDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val scheduleJobDao: ScheduleJobDao,
    private val scheduleRunDao: ScheduleRunDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val jobId: String = savedStateHandle["jobId"] ?: ""

    private val _uiState = MutableStateFlow(SchedulerDetailUiState())
    val uiState: StateFlow<SchedulerDetailUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SchedulerNavigationEvent>()
    val navigationEvents: SharedFlow<SchedulerNavigationEvent> = _navigationEvents.asSharedFlow()

    private var observerJob: Job? = null

    init {
        startObserving()
    }

    private fun startObserving() {
        observerJob?.cancel()
        observerJob = viewModelScope.launch(dispatchers.io) {
            try {
                combine(
                    scheduleJobDao.observeById(jobId),
                    scheduleRunDao.observeByJob(jobId),
                ) { job, runs ->
                    if (job == null) {
                        _uiState.update { it.copy(isLoading = false, error = "Job not found") }
                        return@combine
                    }
                    _uiState.update {
                        it.copy(
                            jobId = job.id,
                            type = job.type,
                            prompt = job.prompt,
                            intervalType = job.intervalType,
                            cronExpression = job.cronExpression,
                            enabled = job.enabled,
                            nextRunAt = job.nextRunAt,
                            lastRunAt = job.lastRunAt,
                            workspaceId = job.workspaceId,
                            runs = runs.map { run ->
                                ScheduleRunItem(
                                    id = run.id,
                                    startedAt = run.startedAt,
                                    finishedAt = run.finishedAt,
                                    status = run.status,
                                    outputConversationId = run.outputConversationId,
                                    error = run.error,
                                )
                            },
                            isLoading = false,
                            error = null,
                        )
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onEvent(event: SchedulerDetailEvent) {
        when (event) {
            is SchedulerDetailEvent.ToggleEnabled -> {
                viewModelScope.launch(dispatchers.io) {
                    scheduleJobDao.setEnabled(jobId, event.enabled, System.currentTimeMillis())
                }
            }
            SchedulerDetailEvent.DeleteJob -> {
                viewModelScope.launch(dispatchers.io) {
                    scheduleRunDao.deleteByJob(jobId)
                    scheduleJobDao.deleteById(jobId)
                    _navigationEvents.emit(SchedulerNavigationEvent.NavigateBack)
                }
            }
            SchedulerDetailEvent.RetryLoad -> {
                _uiState.update { it.copy(isLoading = true, error = null) }
                startObserving()
            }
            SchedulerDetailEvent.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }
            SchedulerDetailEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(SchedulerNavigationEvent.NavigateBack) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        observerJob?.cancel()
    }
}
