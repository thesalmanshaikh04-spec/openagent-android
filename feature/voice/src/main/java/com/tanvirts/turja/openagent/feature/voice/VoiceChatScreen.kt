package com.tanvirts.turja.openagent.feature.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Mic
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
fun VoiceChatScreen(
    onNavigateToVoiceSession: (String) -> Unit,
    onNavigateToNewVoiceSession: () -> Unit,
    viewModel: VoiceChatListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is VoiceNavigationEvent.OpenVoiceSession -> onNavigateToVoiceSession(event.conversationId)
                VoiceNavigationEvent.OpenNewVoiceSession -> onNavigateToNewVoiceSession()
                VoiceNavigationEvent.NavigateBack -> { }
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "Voice Sessions")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(VoiceListEvent.NewVoiceSession) },
                shape = ComponentShapes.FloatingActionButtonShape,
                containerColor = OpenAgentColors.EmberGold,
                contentColor = OpenAgentColors.DeepNavy,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "New voice session",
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
                    LoadingState(message = "Loading voice sessions...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(VoiceListEvent.Refresh) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(VoiceListEvent.DismissError) },
                    )
                }
                uiState.sessions.isEmpty() && uiState.searchQuery.isEmpty() -> {
                    EmptyState(
                        title = "No Voice Sessions",
                        message = "Start your first voice conversation",
                        icon = Icons.Outlined.Mic,
                        actionLabel = "New Session",
                        onAction = { viewModel.onEvent(VoiceListEvent.NewVoiceSession) },
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        VoiceSearchBar(
                            query = uiState.searchQuery,
                            onQueryChanged = { viewModel.onEvent(VoiceListEvent.Search(it)) },
                            modifier = Modifier.padding(16.dp),
                        )

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(
                                items = uiState.sessions,
                                key = { it.id },
                            ) { session ->
                                VoiceSessionCard(
                                    session = session,
                                    onClick = { viewModel.onEvent(VoiceListEvent.SessionClicked(session.id)) },
                                    onTogglePin = { viewModel.onEvent(VoiceListEvent.TogglePin(session.id)) },
                                    onDelete = { viewModel.onEvent(VoiceListEvent.DeleteSession(session.id)) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }

                            if (uiState.sessions.isEmpty() && uiState.searchQuery.isNotBlank()) {
                                item {
                                    EmptyState(
                                        title = "No Results",
                                        message = "No voice sessions match \"${uiState.searchQuery}\"",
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
