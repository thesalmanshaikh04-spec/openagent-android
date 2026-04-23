package com.tanvirts.turja.openagent.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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

private val AuthTypes = listOf("NONE", "API_KEY", "BEARER", "BASIC")

@Composable
fun McpServerEditScreen(
    onNavigateBack: () -> Unit,
    viewModel: McpServerEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is SettingsNavigationEvent.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (uiState.serverId != null) "Edit Server" else "New Server",
                accentColor = OpenAgentColors.TealGlow,
            )
        },
        floatingActionButton = {
            if (uiState.isLoaded && !uiState.isSaving) {
                FloatingActionButton(
                    onClick = { viewModel.onEvent(McpServerEditEvent.Save) },
                    shape = ComponentShapes.FloatingActionButtonShape,
                    containerColor = OpenAgentColors.TealGlow,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Save",
                        tint = OpenAgentColors.DeepNavy,
                    )
                }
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
                !uiState.isLoaded -> {
                    LoadingState(message = "Loading server...")
                }
                uiState.error != null && uiState.serverId != null && !uiState.isSaving -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(McpServerEditEvent.DismissError) },
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    ) {
                        SettingsFormTextField(
                            label = "Server Name",
                            value = uiState.name,
                            onValueChange = { viewModel.onEvent(McpServerEditEvent.SetName(it)) },
                            placeholder = "My MCP Server",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsFormTextField(
                            label = "Base URL",
                            value = uiState.baseUrl,
                            onValueChange = { viewModel.onEvent(McpServerEditEvent.SetBaseUrl(it)) },
                            placeholder = "ws://localhost:8080/mcp",
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSectionHeader(title = "Authentication")
                        SettingsChipGroup(
                            options = AuthTypes.map { it.replace("_", " ").lowercase().replaceFirstChar { c -> c.uppercase() } },
                            selectedIndex = AuthTypes.indexOf(uiState.authType).coerceAtLeast(0),
                            onSelect = { viewModel.onEvent(McpServerEditEvent.SetAuthType(AuthTypes[it])) },
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsToggleRow(
                            title = "Enabled",
                            subtitle = "Connect to this server automatically",
                            checked = uiState.enabled,
                            onCheckedChange = { viewModel.onEvent(McpServerEditEvent.SetEnabled(it)) },
                        )

                        if (uiState.error != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            ErrorState(
                                title = "Save Failed",
                                message = uiState.error ?: "Unknown error",
                                onRetry = { viewModel.onEvent(McpServerEditEvent.DismissError) },
                            )
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}
