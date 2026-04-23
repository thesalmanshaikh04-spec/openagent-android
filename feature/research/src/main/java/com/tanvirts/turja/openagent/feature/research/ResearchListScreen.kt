package com.tanvirts.turja.openagent.feature.research

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun ResearchListScreen(
    onNavigateToSession: (String) -> Unit,
    onNavigateToNewResearch: () -> Unit,
    viewModel: ResearchListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is ResearchNavigationEvent.OpenSession -> onNavigateToSession(event.sessionId)
                ResearchNavigationEvent.OpenNewResearch -> onNavigateToNewResearch()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "Research")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(ResearchListEvent.NewResearch) },
                shape = ComponentShapes.FloatingActionButtonShape,
                containerColor = OpenAgentColors.SoftViolet,
                contentColor = OpenAgentColors.DeepNavy,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "New research",
                )
            }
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
                    LoadingState(message = "Loading research...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(ResearchListEvent.Refresh) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(ResearchListEvent.DismissError) },
                    )
                }
                uiState.sessions.isEmpty() && uiState.searchQuery.isEmpty() -> {
                    EmptyState(
                        title = "No Research",
                        message = "Start your first research session",
                        icon = Icons.Outlined.Search,
                        actionLabel = "New Research",
                        onAction = { viewModel.onEvent(ResearchListEvent.NewResearch) },
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ResearchSearchBar(
                            query = uiState.searchQuery,
                            onQueryChanged = { viewModel.onEvent(ResearchListEvent.Search(it)) },
                            modifier = Modifier.padding(16.dp),
                        )

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(
                                items = uiState.sessions,
                                key = { it.id },
                            ) { session ->
                                ResearchSessionCard(
                                    session = session,
                                    onClick = { viewModel.onEvent(ResearchListEvent.SessionClicked(session.id)) },
                                    onDelete = { viewModel.onEvent(ResearchListEvent.DeleteSession(session.id)) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }

                            if (uiState.sessions.isEmpty() && uiState.searchQuery.isNotBlank()) {
                                item {
                                    EmptyState(
                                        title = "No Results",
                                        message = "No research matches \"${uiState.searchQuery}\"",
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
