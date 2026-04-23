package com.tanvirts.turja.openagent.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
fun ConversationListScreen(
    onNavigateToChatDetail: (String) -> Unit,
    onNavigateToNewChat: () -> Unit,
    viewModel: ConversationListViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is ChatNavigationEvent.OpenChatDetail -> onNavigateToChatDetail(event.conversationId)
                ChatNavigationEvent.OpenNewChat -> onNavigateToNewChat()
                ChatNavigationEvent.NavigateBack -> { }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = OpenAgentGradients.surfaceGradient()),
    ) {
        when {
            state.isLoading -> LoadingState(message = "Loading conversations")
            state.error != null -> ErrorState(
                title = "Something went wrong",
                message = state.error ?: "Unknown error",
                onRetry = { viewModel.onEvent(ConversationListEvent.Refresh) },
                secondaryActionLabel = "Dismiss",
                onSecondaryAction = { viewModel.onEvent(ConversationListEvent.DismissError) },
            )
            else -> ConversationListContent(
                state = state,
                onEvent = viewModel::onEvent,
            )
        }

        FloatingActionButton(
            onClick = { viewModel.onEvent(ConversationListEvent.NewChat) },
            shape = ComponentShapes.FloatingActionButtonShape,
            containerColor = OpenAgentColors.EmberGold,
            contentColor = OpenAgentColors.DeepNavy,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "New Chat",
            )
        }
    }
}

@Composable
private fun ConversationListContent(
    state: ConversationListUiState,
    onEvent: (ConversationListEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            AppTopBar(
                title = "Conversations",
                accentColor = OpenAgentColors.EmberGold,
            )
        }

        item {
            Spacer(Modifier.height(12.dp))
            ChatSearchBar(
                query = state.searchQuery,
                onQueryChange = { onEvent(ConversationListEvent.Search(it)) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Spacer(Modifier.height(12.dp))
            FilterChipRow(
                selectedMode = state.filterMode,
                onModeSelected = { onEvent(ConversationListEvent.FilterByMode(it)) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        if (state.conversations.isEmpty()) {
            item {
                Spacer(Modifier.height(48.dp))
                EmptyState(
                    title = "No conversations yet",
                    message = "Start a new chat to begin a conversation.",
                    actionLabel = "New Chat",
                    onAction = { onEvent(ConversationListEvent.NewChat) },
                )
            }
        } else {
            item { Spacer(Modifier.height(16.dp)) }

            items(
                items = state.conversations,
                key = { it.id },
            ) { conversation ->
                ConversationCard(
                    item = conversation,
                    onClick = { onEvent(ConversationListEvent.ConversationClicked(conversation.id)) },
                    onTogglePin = { onEvent(ConversationListEvent.TogglePin(conversation.id)) },
                    onDelete = { onEvent(ConversationListEvent.DeleteConversation(conversation.id)) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }

        item {
            Spacer(Modifier.height(80.dp))
        }
    }
}
