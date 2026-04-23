package com.tanvirts.turja.openagent.feature.settings

import com.tanvirts.turja.openagent.core.datastore.ThemeMode

data class SettingsHubUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val streamResponses: Boolean = true,
    val sendWithEnter: Boolean = false,
    val showTokenCount: Boolean = false,
    val verboseToolCalls: Boolean = false,
    val autoSaveVoiceSessions: Boolean = true,
    val maxResearchDepth: Int = 3,
    val language: String = "en",
    val providerCount: Int = 0,
    val mcpServerCount: Int = 0,
    val isLoading: Boolean = true,
)

data class ProviderListUiState(
    val providers: List<ProviderItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ProviderItem(
    val id: String,
    val name: String,
    val providerType: String,
    val baseUrl: String,
    val modelId: String?,
    val supportsStreaming: Boolean,
    val supportsTools: Boolean,
    val supportsVision: Boolean,
)

data class ProviderEditUiState(
    val providerId: String? = null,
    val name: String = "",
    val providerType: String = "openai",
    val baseUrl: String = "",
    val modelId: String = "",
    val temperature: String = "",
    val topP: String = "",
    val maxTokens: String = "",
    val supportsVision: Boolean = false,
    val supportsTools: Boolean = true,
    val supportsStreaming: Boolean = true,
    val supportsJson: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isLoaded: Boolean = false,
)

data class McpServerListUiState(
    val servers: List<McpServerItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class McpServerItem(
    val id: String,
    val name: String,
    val baseUrl: String,
    val authType: String,
    val enabled: Boolean,
    val toolCount: Int = 0,
)

data class McpServerEditUiState(
    val serverId: String? = null,
    val name: String = "",
    val baseUrl: String = "",
    val authType: String = "NONE",
    val enabled: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isLoaded: Boolean = false,
)

sealed interface SettingsHubEvent {
    data class SetThemeMode(val mode: ThemeMode) : SettingsHubEvent()
    data class SetDynamicColor(val enabled: Boolean) : SettingsHubEvent()
    data class SetStreamResponses(val enabled: Boolean) : SettingsHubEvent()
    data class SetSendWithEnter(val enabled: Boolean) : SettingsHubEvent()
    data class SetShowTokenCount(val enabled: Boolean) : SettingsHubEvent()
    data class SetVerboseToolCalls(val enabled: Boolean) : SettingsHubEvent()
    data class SetAutoSaveVoiceSessions(val enabled: Boolean) : SettingsHubEvent()
    data class SetMaxResearchDepth(val depth: Int) : SettingsHubEvent()
    data class SetLanguage(val language: String) : SettingsHubEvent()
    data object NavigateToProviders : SettingsHubEvent()
    data object NavigateToMcpServers : SettingsHubEvent()
    data object GoBack : SettingsHubEvent()
}

sealed interface ProviderListEvent {
    data class Search(val query: String) : ProviderListEvent()
    data class ProviderClicked(val providerId: String) : ProviderListEvent()
    data class DeleteProvider(val providerId: String) : ProviderListEvent()
    data object AddProvider : ProviderListEvent()
    data object Refresh : ProviderListEvent()
    data object DismissError : ProviderListEvent()
    data object GoBack : ProviderListEvent()
}

sealed interface ProviderEditEvent {
    data class SetName(val name: String) : ProviderEditEvent()
    data class SetProviderType(val type: String) : ProviderEditEvent()
    data class SetBaseUrl(val url: String) : ProviderEditEvent()
    data class SetModelId(val modelId: String) : ProviderEditEvent()
    data class SetTemperature(val temp: String) : ProviderEditEvent()
    data class SetTopP(val topP: String) : ProviderEditEvent()
    data class SetMaxTokens(val maxTokens: String) : ProviderEditEvent()
    data class SetSupportsVision(val enabled: Boolean) : ProviderEditEvent()
    data class SetSupportsTools(val enabled: Boolean) : ProviderEditEvent()
    data class SetSupportsStreaming(val enabled: Boolean) : ProviderEditEvent()
    data class SetSupportsJson(val enabled: Boolean) : ProviderEditEvent()
    data object Save : ProviderEditEvent()
    data object DismissError : ProviderEditEvent()
    data object GoBack : ProviderEditEvent()
}

sealed interface McpServerListEvent {
    data class ServerClicked(val serverId: String) : McpServerListEvent()
    data class DeleteServer(val serverId: String) : McpServerListEvent()
    data class ToggleServer(val serverId: String, val enabled: Boolean) : McpServerListEvent()
    data object AddServer : McpServerListEvent()
    data object Refresh : McpServerListEvent()
    data object DismissError : McpServerListEvent()
    data object GoBack : McpServerListEvent()
}

sealed interface McpServerEditEvent {
    data class SetName(val name: String) : McpServerEditEvent()
    data class SetBaseUrl(val url: String) : McpServerEditEvent()
    data class SetAuthType(val authType: String) : McpServerEditEvent()
    data class SetEnabled(val enabled: Boolean) : McpServerEditEvent()
    data object Save : McpServerEditEvent()
    data object DismissError : McpServerEditEvent()
    data object GoBack : McpServerEditEvent()
}

sealed interface SettingsNavigationEvent {
    data object NavigateBack : SettingsNavigationEvent()
    data object NavigateToProviders : SettingsNavigationEvent()
    data object NavigateToMcpServers : SettingsNavigationEvent()
    data class NavigateToProviderEdit(val providerId: String?) : SettingsNavigationEvent()
    data class NavigateToMcpServerEdit(val serverId: String?) : SettingsNavigationEvent()
}
