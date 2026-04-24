package com.tanvirts.turja.openagent.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import android.util.Log
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.EmptyState
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.component.WorkspaceCard
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun HomeScreen(
    onNavigateToChat: (String) -> Unit,
    onNavigateToWorkspace: (String) -> Unit,
    onNavigateToNewChat: () -> Unit,
    onNavigateToNewVoiceChat: () -> Unit,
    onNavigateToNewResearch: () -> Unit,
    onNavigateToWorkspaceFiles: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToScheduler: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    Log.d("HomeScreen", "Composing: isLoading=${state.isLoading}, error=${state.error}, greeting=${state.greeting}")

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is HomeNavigationEvent.OpenChat -> onNavigateToChat(event.chatId)
                is HomeNavigationEvent.OpenWorkspace -> onNavigateToWorkspace(event.workspaceId)
                HomeNavigationEvent.OpenNewChat -> onNavigateToNewChat()
                HomeNavigationEvent.OpenNewVoiceChat -> onNavigateToNewVoiceChat()
                HomeNavigationEvent.OpenNewResearch -> onNavigateToNewResearch()
                HomeNavigationEvent.OpenWorkspaceFiles -> onNavigateToWorkspaceFiles()
                HomeNavigationEvent.OpenSettings -> onNavigateToSettings()
                HomeNavigationEvent.OpenScheduler -> onNavigateToScheduler()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = OpenAgentGradients.surfaceGradient()),
    ) {
        when {
            state.isLoading -> LoadingState(message = "Loading dashboard")
            state.error != null -> ErrorState(
                title = "Something went wrong",
                message = state.error ?: "Unknown error",
                onRetry = { viewModel.onEvent(HomeEvent.Refresh) },
                secondaryActionLabel = "Dismiss",
                onSecondaryAction = { viewModel.onEvent(HomeEvent.DismissError) },
            )
            else -> DashboardContent(
                state = state,
                onEvent = viewModel::onEvent,
            )
        }
    }
}

@Composable
private fun DashboardContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            AppTopBar(
                title = state.greeting,
                subtitle = buildProviderSubtitle(state),
                accentColor = OpenAgentColors.EmberGold,
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            QuickActionsSection(
                onNewChat = { onEvent(HomeEvent.NewChat) },
                onNewVoiceChat = { onEvent(HomeEvent.NewVoiceChat) },
                onNewResearch = { onEvent(HomeEvent.NewResearch) },
                onBrowseFiles = { onEvent(HomeEvent.BrowseFiles) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            MoreActionsRow(
                onSettings = { onEvent(HomeEvent.OpenSettings) },
                onScheduler = { onEvent(HomeEvent.OpenScheduler) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Spacer(Modifier.height(24.dp))
            StatsBar(
                totalConversations = state.totalConversations,
                totalWorkspaces = state.totalWorkspaces,
                totalFiles = state.totalFiles,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        if (state.recentChats.isNotEmpty()) {
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeader(
                    title = "Recent Conversations",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(12.dp))
            }

            items(
                items = state.recentChats,
                key = { it.id },
            ) { chat ->
                RecentChatCard(
                    chat = chat,
                    onClick = { onEvent(HomeEvent.ChatClicked(chat.id)) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }

        if (state.activeWorkspaces.isNotEmpty()) {
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeader(
                    title = "Workspaces",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(12.dp))
            }

            items(
                items = state.activeWorkspaces,
                key = { it.id },
            ) { workspace ->
                WorkspaceCard(
                    name = workspace.name,
                    chatCount = workspace.chatCount,
                    fileCount = workspace.fileCount,
                    accentColor = Color(workspace.color),
                    onClick = { onEvent(HomeEvent.WorkspaceClicked(workspace.id)) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }

        if (state.recentChats.isEmpty() && state.activeWorkspaces.isEmpty()) {
            item {
                Spacer(Modifier.height(48.dp))
                EmptyState(
                    title = "Welcome to OpenAgent",
                    message = "Start a new chat, voice conversation, or research session to get going.",
                    actionLabel = "New Chat",
                    onAction = { onEvent(HomeEvent.NewChat) },
                )
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun buildProviderSubtitle(state: HomeUiState): String? {
    if (state.activeProviderName == null) return null
    val model = state.activeModelId ?: ""
    return "${state.activeProviderName} $model".trim()
}
