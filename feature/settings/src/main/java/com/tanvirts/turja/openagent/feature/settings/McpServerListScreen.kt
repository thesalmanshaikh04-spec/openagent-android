package com.tanvirts.turja.openagent.feature.settings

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
import androidx.compose.material.icons.filled.Extension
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
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun McpServerListScreen(
    onNavigateToServerEdit: (String?) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: McpServerListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is SettingsNavigationEvent.NavigateToMcpServerEdit -> onNavigateToServerEdit(event.serverId)
                is SettingsNavigationEvent.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "MCP Servers",
                accentColor = OpenAgentColors.TealGlow,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(McpServerListEvent.AddServer) },
                shape = ComponentShapes.FloatingActionButtonShape,
                containerColor = OpenAgentColors.TealGlow,
            ) {
                Icon(
                    imageVector = Icons.Filled.Extension,
                    contentDescription = "Add Server",
                    tint = OpenAgentColors.DeepNavy,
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
                    LoadingState(message = "Loading MCP servers...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(McpServerListEvent.Refresh) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(McpServerListEvent.DismissError) },
                    )
                }
                uiState.servers.isEmpty() -> {
                    SettingsEmptyContent(
                        icon = Icons.Filled.Extension,
                        title = "No MCP Servers",
                        subtitle = "Add a server to connect external tools",
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(
                            items = uiState.servers,
                            key = { it.id },
                        ) { server ->
                            McpServerCard(
                                server = server,
                                onClick = { viewModel.onEvent(McpServerListEvent.ServerClicked(server.id)) },
                                onDelete = { viewModel.onEvent(McpServerListEvent.DeleteServer(server.id)) },
                                onToggle = { viewModel.onEvent(McpServerListEvent.ToggleServer(server.id, it)) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
