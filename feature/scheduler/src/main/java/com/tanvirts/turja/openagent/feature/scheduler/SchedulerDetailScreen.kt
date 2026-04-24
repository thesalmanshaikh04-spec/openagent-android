package com.tanvirts.turja.openagent.feature.scheduler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun SchedulerDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: SchedulerDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is SchedulerNavigationEvent.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Job Detail",
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { viewModel.onEvent(SchedulerDetailEvent.GoBack) },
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
                    LoadingState(message = "Loading job...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(SchedulerDetailEvent.RetryLoad) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(SchedulerDetailEvent.DismissError) },
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        item {
                            SchedulerJobDetailHeader(
                                type = uiState.type,
                                prompt = uiState.prompt,
                                intervalType = uiState.intervalType,
                                enabled = uiState.enabled,
                                onToggle = { viewModel.onEvent(SchedulerDetailEvent.ToggleEnabled(it)) },
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            JobTimingInfo(
                                nextRunAt = uiState.nextRunAt,
                                lastRunAt = uiState.lastRunAt,
                                cronExpression = uiState.cronExpression,
                            )
                        }

                        if (uiState.runs.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Run History (${uiState.runs.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            items(
                                items = uiState.runs,
                                key = { it.id },
                            ) { run ->
                                ScheduleRunCard(
                                    run = run,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )
                            }
                        } else {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No runs recorded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OpenAgentColors.IronGray,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobTimingInfo(
    nextRunAt: Long?,
    lastRunAt: Long?,
    cronExpression: String?,
) {
    Column {
        if (nextRunAt != null) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(
                    text = "Next run: ",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.IronGray,
                )
                Text(
                    text = formatTimestamp(nextRunAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.EmberGold,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        if (lastRunAt != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(
                    text = "Last run: ",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.IronGray,
                )
                Text(
                    text = formatTimestamp(lastRunAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.FrostWhite,
                )
            }
        }
        if (cronExpression != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(
                    text = "Cron: ",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.IronGray,
                )
                Text(
                    text = cronExpression,
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.SoftViolet,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
