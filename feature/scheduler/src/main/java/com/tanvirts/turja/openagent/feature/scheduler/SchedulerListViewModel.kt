package com.tanvirts.turja.openagent.feature.scheduler

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ScheduleJobDao
import com.tanvirts.turja.openagent.core.database.dao.ScheduleRunDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SchedulerListViewModel @Inject constructor(
    private val scheduleJobDao: ScheduleJobDao,
    private val scheduleRunDao: ScheduleRunDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SchedulerListUiState())
    val uiState: StateFlow<SchedulerListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SchedulerNavigationEvent>()
    val navigationEvents: SharedFlow<SchedulerNavigationEvent> = _navigationEvents.asSharedFlow()

    private var searchQuery = ""

    init {
        loadJobs()
    }

    private fun loadJobs() {
        viewModelScope.launch(dispatchers.io) {
            try {
                scheduleJobDao.observeAll().collect { jobs ->
                    val filtered = jobs.filter { job ->
                        val matchesSearch = searchQuery.isBlank() ||
                            job.prompt.contains(searchQuery, ignoreCase = true) ||
                            job.type.contains(searchQuery, ignoreCase = true)
                        val matchesFilter = _uiState.value.filterEnabled == null ||
                            job.enabled == _uiState.value.filterEnabled
                        matchesSearch && matchesFilter
                    }
                    val items = filtered.map { job ->
                        val lastRun = runCatching { scheduleRunDao.getLastByJob(job.id) }.getOrNull()
                        val runCount = runCatching { scheduleRunDao.getByJob(job.id) }.getOrNull()?.size ?: 0
                        SchedulerJobItem(
                            id = job.id,
                            type = job.type,
                            prompt = job.prompt,
                            intervalType = job.intervalType,
                            enabled = job.enabled,
                            nextRunAt = job.nextRunAt,
                            lastRunAt = job.lastRunAt,
                            workspaceId = job.workspaceId,
                            runCount = runCount,
                            lastRunStatus = lastRun?.status,
                        )
                    }
                    _uiState.update { it.copy(jobs = items, isLoading = false, error = null) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onEvent(event: SchedulerListEvent) {
        when (event) {
            is SchedulerListEvent.Search -> {
                searchQuery = event.query
                _uiState.update { it.copy(searchQuery = event.query) }
            }
            is SchedulerListEvent.FilterEnabled -> {
                _uiState.update { it.copy(filterEnabled = event.enabled) }
            }
            is SchedulerListEvent.JobClicked -> {
                viewModelScope.launch { _navigationEvents.emit(SchedulerNavigationEvent.OpenJob(event.jobId)) }
            }
            is SchedulerListEvent.DeleteJob -> {
                viewModelScope.launch(dispatchers.io) {
                    scheduleJobDao.deleteById(event.jobId)
                }
            }
            is SchedulerListEvent.ToggleJob -> {
                viewModelScope.launch(dispatchers.io) {
                    scheduleJobDao.setEnabled(event.jobId, event.enabled, System.currentTimeMillis())
                }
            }
            SchedulerListEvent.Refresh -> {
                _uiState.update { it.copy(error = null) }
            }
            SchedulerListEvent.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }
}
