package com.tanvirts.turja.openagent.feature.scheduler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.EmptyState
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun SchedulerListScreen(
    onNavigateToJob: (String) -> Unit,
    viewModel: SchedulerListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is SchedulerNavigationEvent.OpenJob -> onNavigateToJob(event.jobId)
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Scheduler",
                accentColor = OpenAgentColors.EmberGold,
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
                    LoadingState(message = "Loading scheduled jobs...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(SchedulerListEvent.Refresh) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(SchedulerListEvent.DismissError) },
                    )
                }
                uiState.jobs.isEmpty() && uiState.searchQuery.isEmpty() -> {
                    SchedulerEmptyContent()
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SchedulerSearchBar(
                            query = uiState.searchQuery,
                            onQueryChanged = { viewModel.onEvent(SchedulerListEvent.Search(it)) },
                            modifier = Modifier.padding(16.dp),
                        )

                        SchedulerFilterBar(
                            filterEnabled = uiState.filterEnabled,
                            onFilterChanged = { viewModel.onEvent(SchedulerListEvent.FilterEnabled(it)) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(
                                items = uiState.jobs,
                                key = { it.id },
                            ) { job ->
                                SchedulerJobCard(
                                    job = job,
                                    onClick = { viewModel.onEvent(SchedulerListEvent.JobClicked(job.id)) },
                                    onDelete = { viewModel.onEvent(SchedulerListEvent.DeleteJob(job.id)) },
                                    onToggle = { viewModel.onEvent(SchedulerListEvent.ToggleJob(job.id, it)) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }

                            if (uiState.jobs.isEmpty() && uiState.searchQuery.isNotBlank()) {
                                item {
                                    EmptyState(
                                        title = "No Results",
                                        message = "No jobs match \"${uiState.searchQuery}\"",
                                        icon = Icons.Outlined.Search,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
