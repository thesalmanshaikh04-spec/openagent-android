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
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients
import com.tanvirts.turja.openagent.core.datastore.ThemeMode

@Composable
fun SettingsHubScreen(
    onNavigateToProviders: () -> Unit,
    onNavigateToMcpServers: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SettingsHubViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents
    val context = LocalContext.current
    val openPrivacyPolicy = {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://tanvirturja.github.io/openagent-android/PRIVACY/"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is SettingsNavigationEvent.NavigateToProviders -> onNavigateToProviders()
                is SettingsNavigationEvent.NavigateToMcpServers -> onNavigateToMcpServers()
                is SettingsNavigationEvent.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Settings",
                accentColor = OpenAgentColors.SoftViolet,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OpenAgentGradients.surfaceGradient()),
        ) {
            if (uiState.isLoading) {
                LoadingState(message = "Loading settings...")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    SettingsSectionHeader(title = "Appearance")
                    SettingsChipGroup(
                        options = listOf("System", "Light", "Dark"),
                        selectedIndex = when (uiState.themeMode) {
                            ThemeMode.SYSTEM -> 0
                            ThemeMode.LIGHT -> 1
                            ThemeMode.DARK -> 2
                        },
                        onSelect = { index ->
                            val mode = when (index) {
                                0 -> ThemeMode.SYSTEM
                                1 -> ThemeMode.LIGHT
                                else -> ThemeMode.DARK
                            }
                            viewModel.onEvent(SettingsHubEvent.SetThemeMode(mode))
                        },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsToggleRow(
                        title = "Dynamic Color",
                        subtitle = "Use Material You colors from wallpaper",
                        checked = uiState.dynamicColorEnabled,
                        onCheckedChange = { viewModel.onEvent(SettingsHubEvent.SetDynamicColor(it)) },
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSectionHeader(title = "Chat")
                    SettingsToggleRow(
                        title = "Stream Responses",
                        subtitle = "Show LLM responses in real-time",
                        checked = uiState.streamResponses,
                        onCheckedChange = { viewModel.onEvent(SettingsHubEvent.SetStreamResponses(it)) },
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsToggleRow(
                        title = "Send with Enter",
                        subtitle = "Press Enter to send messages",
                        checked = uiState.sendWithEnter,
                        onCheckedChange = { viewModel.onEvent(SettingsHubEvent.SetSendWithEnter(it)) },
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsToggleRow(
                        title = "Show Token Count",
                        subtitle = "Display token usage per message",
                        checked = uiState.showTokenCount,
                        onCheckedChange = { viewModel.onEvent(SettingsHubEvent.SetShowTokenCount(it)) },
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsToggleRow(
                        title = "Verbose Tool Calls",
                        subtitle = "Show detailed tool execution info",
                        checked = uiState.verboseToolCalls,
                        onCheckedChange = { viewModel.onEvent(SettingsHubEvent.SetVerboseToolCalls(it)) },
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSectionHeader(title = "Voice")
                    SettingsToggleRow(
                        title = "Auto-Save Sessions",
                        subtitle = "Save voice sessions automatically",
                        checked = uiState.autoSaveVoiceSessions,
                        onCheckedChange = { viewModel.onEvent(SettingsHubEvent.SetAutoSaveVoiceSessions(it)) },
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSectionHeader(title = "Research")
                    SettingsChipGroup(
                        options = listOf("Depth 1", "Depth 2", "Depth 3", "Depth 4", "Depth 5"),
                        selectedIndex = (uiState.maxResearchDepth - 1).coerceIn(0, 4),
                        onSelect = { viewModel.onEvent(SettingsHubEvent.SetMaxResearchDepth(it + 1)) },
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSectionHeader(title = "Providers")
                    SettingsNavigationRow(
                        title = "Provider Profiles",
                        subtitle = "${uiState.providerCount} providers configured",
                        onClick = { viewModel.onEvent(SettingsHubEvent.NavigateToProviders) },
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsSectionHeader(title = "Integrations")
                    SettingsNavigationRow(
                        title = "MCP Servers",
                        subtitle = "${uiState.mcpServerCount} servers configured",
                        onClick = { viewModel.onEvent(SettingsHubEvent.NavigateToMcpServers) },
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSectionHeader(title = "About")
                    SettingsNavigationRow(
                        title = "Privacy Policy",
                        subtitle = "View the privacy policy in your browser",
                        onClick = { openPrivacyPolicy() },
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
