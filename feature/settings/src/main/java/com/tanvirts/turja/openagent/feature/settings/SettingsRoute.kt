package com.tanvirts.turja.openagent.feature.settings

import kotlinx.serialization.Serializable

@Serializable
data object SettingsHubRoute

@Serializable
data object ProviderListRoute

@Serializable
data class ProviderEditRoute(val providerId: String? = null)

@Serializable
data object McpServerListRoute

@Serializable
data class McpServerEditRoute(val serverId: String? = null)
