package com.tanvirts.turja.openagent.feature.research

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.common.model.ResearchStatus
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.HeroHeader
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun ResearchSessionScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSource: (String) -> Unit,
    viewModel: ResearchSessionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents
    val context = LocalContext.current

    var queryText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                ResearchNavigationEvent.NavigateBack -> onNavigateBack()
                is ResearchNavigationEvent.OpenSource -> onNavigateToSource(event.sourceId)
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (uiState.query.isNotBlank()) uiState.query.take(30) else "Research",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = { viewModel.onEvent(ResearchSessionEvent.GoBack) },
                accentColor = OpenAgentColors.SoftViolet,
                actionIcon = if (uiState.status == ResearchStatus.COMPLETE && uiState.summary.isNotBlank()) {
                    Icons.Filled.Share
                } else null,
                onActionClick = if (uiState.status == ResearchStatus.COMPLETE && uiState.summary.isNotBlank()) {
                    {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, uiState.query)
                            putExtra(
                                Intent.EXTRA_TEXT,
                                buildString {
                                    appendLine("# ${uiState.query}")
                                    appendLine()
                                    appendLine(uiState.summary)
                                    if (uiState.sources.isNotEmpty()) {
                                        appendLine()
                                        appendLine("## Sources")
                                        uiState.sources.take(10).forEach { src ->
                                            appendLine("- [${src.title}](${src.url})")
                                        }
                                    }
                                },
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Research"))
                    }
                } else null,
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
                    LoadingState(message = "Loading research session...")
                }
                uiState.error != null && uiState.sessionId.isBlank() -> {
                    ErrorState(
                        title = "Error",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(ResearchSessionEvent.RetryLoad) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(ResearchSessionEvent.DismissError) },
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (uiState.sessionId.isBlank()) {
                            ResearchEmptyContent(
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            val isActive = uiState.status != ResearchStatus.COMPLETE &&
                                    uiState.status != ResearchStatus.ERROR &&
                                    uiState.status != ResearchStatus.QUEUED

                            if (isActive) {
                                ResearchProgressStepper(
                                    status = uiState.status,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }

                            LazyColumn(modifier = Modifier.weight(1f)) {
                                // Hero header on completed research.
                                if (uiState.status == ResearchStatus.COMPLETE) {
                                    item {
                                        HeroHeader(
                                            title = uiState.query,
                                            subtitle = if (uiState.summary.isNotBlank()) {
                                                uiState.summary.take(160) + if (uiState.summary.length > 160) "…" else ""
                                            } else null,
                                            categoryBadge = "Research",
                                            sourceCount = uiState.totalSourceCount,
                                            accentColor = OpenAgentColors.SoftViolet,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        )
                                    }
                                }

                                if (uiState.summary.isNotBlank() || uiState.isStreamingSummary) {
                                    item {
                                        ResearchSummarySection(
                                            summary = uiState.summary,
                                            streamingContent = uiState.streamingContent,
                                            isStreaming = uiState.isStreamingSummary,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        )
                                    }

                                    if (uiState.sources.isNotEmpty()) {
                                        item {
                                            Row(
                                                modifier = Modifier.padding(
                                                    start = 16.dp, end = 16.dp,
                                                    top = 16.dp, bottom = 8.dp,
                                                ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = "Sources",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = OpenAgentColors.SoftViolet,
                                                    ),
                                                )
                                                Text(
                                                    text = "(${uiState.selectedSourceCount}/${uiState.totalSourceCount})",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    ),
                                                )
                                                Spacer(Modifier.weight(1f))
                                                IconButton(
                                                    onClick = { viewModel.onEvent(ResearchSessionEvent.ReResearch) },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Refresh,
                                                        contentDescription = "Re-research",
                                                        tint = OpenAgentColors.SoftViolet,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                items(
                                    items = uiState.sources,
                                    key = { it.id },
                                ) { source ->
                                    ResearchSourceCard(
                                        source = source,
                                        onToggleSelect = { viewModel.onEvent(ResearchSessionEvent.ToggleSource(source.id)) },
                                        onViewSource = { viewModel.onEvent(ResearchSessionEvent.ViewSource(source.id)) },
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp),
                                    )
                                }

                                if (uiState.sources.isEmpty() && !isActive) {
                                    item {
                                        ResearchEmptyContent(
                                            modifier = Modifier.height(300.dp),
                                        )
                                    }
                                }

                                item { Spacer(modifier = Modifier.height(80.dp)) }
                            }
                        }

                        ResearchQueryInput(
                            query = queryText,
                            onQueryChanged = { queryText = it },
                            onSubmit = {
                                if (queryText.isNotBlank()) {
                                    viewModel.onEvent(ResearchSessionEvent.SubmitQuery(queryText))
                                    queryText = ""
                                }
                            },
                            isResearching = uiState.status.let {
                                it != ResearchStatus.COMPLETE && it != ResearchStatus.ERROR && it != ResearchStatus.QUEUED
                            } && uiState.sessionId.isNotBlank(),
                            onCancel = { viewModel.onEvent(ResearchSessionEvent.CancelResearch) },
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}
