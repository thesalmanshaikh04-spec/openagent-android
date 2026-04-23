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

private val ProviderTypes = listOf("openai", "anthropic", "gemini", "ollama", "custom")

@Composable
fun ProviderEditScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProviderEditViewModel = hiltViewModel(),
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
                title = if (uiState.providerId != null) "Edit Provider" else "New Provider",
                accentColor = OpenAgentColors.SoftViolet,
            )
        },
        floatingActionButton = {
            if (uiState.isLoaded && !uiState.isSaving) {
                FloatingActionButton(
                    onClick = { viewModel.onEvent(ProviderEditEvent.Save) },
                    shape = ComponentShapes.FloatingActionButtonShape,
                    containerColor = OpenAgentColors.SoftViolet,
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
                    LoadingState(message = "Loading provider...")
                }
                uiState.error != null && uiState.providerId != null && !uiState.isSaving -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(ProviderEditEvent.DismissError) },
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    ) {
                        SettingsSectionHeader(title = "General")
                        SettingsFormTextField(
                            label = "Name",
                            value = uiState.name,
                            onValueChange = { viewModel.onEvent(ProviderEditEvent.SetName(it)) },
                            placeholder = "My Provider",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSectionHeader(title = "Provider Type")
                        SettingsChipGroup(
                            options = ProviderTypes.map { it.replaceFirstChar { c -> c.uppercase() } },
                            selectedIndex = ProviderTypes.indexOf(uiState.providerType).coerceAtLeast(0),
                            onSelect = { viewModel.onEvent(ProviderEditEvent.SetProviderType(ProviderTypes[it])) },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsFormTextField(
                            label = "Base URL",
                            value = uiState.baseUrl,
                            onValueChange = { viewModel.onEvent(ProviderEditEvent.SetBaseUrl(it)) },
                            placeholder = "https://api.openai.com/v1",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsFormTextField(
                            label = "Model ID",
                            value = uiState.modelId,
                            onValueChange = { viewModel.onEvent(ProviderEditEvent.SetModelId(it)) },
                            placeholder = "gpt-4",
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSectionHeader(title = "Parameters")
                        SettingsFormTextField(
                            label = "Temperature",
                            value = uiState.temperature,
                            onValueChange = { viewModel.onEvent(ProviderEditEvent.SetTemperature(it)) },
                            placeholder = "0.7",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsFormTextField(
                            label = "Top P",
                            value = uiState.topP,
                            onValueChange = { viewModel.onEvent(ProviderEditEvent.SetTopP(it)) },
                            placeholder = "1.0",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsFormTextField(
                            label = "Max Tokens",
                            value = uiState.maxTokens,
                            onValueChange = { viewModel.onEvent(ProviderEditEvent.SetMaxTokens(it)) },
                            placeholder = "4096",
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSectionHeader(title = "Capabilities")
                        SettingsToggleRow(
                            title = "Vision",
                            subtitle = "Supports image inputs",
                            checked = uiState.supportsVision,
                            onCheckedChange = { viewModel.onEvent(ProviderEditEvent.SetSupportsVision(it)) },
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        SettingsToggleRow(
                            title = "Tools",
                            subtitle = "Supports function calling",
                            checked = uiState.supportsTools,
                            onCheckedChange = { viewModel.onEvent(ProviderEditEvent.SetSupportsTools(it)) },
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        SettingsToggleRow(
                            title = "Streaming",
                            subtitle = "Supports streaming responses",
                            checked = uiState.supportsStreaming,
                            onCheckedChange = { viewModel.onEvent(ProviderEditEvent.SetSupportsStreaming(it)) },
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        SettingsToggleRow(
                            title = "JSON Mode",
                            subtitle = "Supports structured JSON output",
                            checked = uiState.supportsJson,
                            onCheckedChange = { viewModel.onEvent(ProviderEditEvent.SetSupportsJson(it)) },
                        )

                        if (uiState.error != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            ErrorState(
                                title = "Save Failed",
                                message = uiState.error ?: "Unknown error",
                                onRetry = { viewModel.onEvent(ProviderEditEvent.DismissError) },
                            )
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}
