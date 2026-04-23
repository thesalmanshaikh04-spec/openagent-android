package com.tanvirts.turja.openagent.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.settings.McpServerEditRoute
import com.tanvirts.turja.openagent.feature.settings.McpServerEditScreen
import com.tanvirts.turja.openagent.feature.settings.McpServerListRoute
import com.tanvirts.turja.openagent.feature.settings.McpServerListScreen
import com.tanvirts.turja.openagent.feature.settings.ProviderEditRoute
import com.tanvirts.turja.openagent.feature.settings.ProviderEditScreen
import com.tanvirts.turja.openagent.feature.settings.ProviderListRoute
import com.tanvirts.turja.openagent.feature.settings.ProviderListScreen
import com.tanvirts.turja.openagent.feature.settings.SettingsHubRoute
import com.tanvirts.turja.openagent.feature.settings.SettingsHubScreen

fun NavGraphBuilder.settingsGraph(
    onNavigateBack: () -> Unit,
    onNavigateToProviders: () -> Unit,
    onNavigateToMcpServers: () -> Unit,
    onNavigateToProviderEdit: (String?) -> Unit,
    onNavigateToMcpServerEdit: (String?) -> Unit,
) {
    composable<SettingsHubRoute> {
        SettingsHubScreen(
            onNavigateToProviders = onNavigateToProviders,
            onNavigateToMcpServers = onNavigateToMcpServers,
            onNavigateBack = onNavigateBack,
        )
    }

    composable<ProviderListRoute> {
        ProviderListScreen(
            onNavigateToProviderEdit = onNavigateToProviderEdit,
            onNavigateBack = onNavigateBack,
        )
    }

    composable<ProviderEditRoute> {
        ProviderEditScreen(
            onNavigateBack = onNavigateBack,
        )
    }

    composable<McpServerListRoute> {
        McpServerListScreen(
            onNavigateToServerEdit = onNavigateToMcpServerEdit,
            onNavigateBack = onNavigateBack,
        )
    }

    composable<McpServerEditRoute> {
        McpServerEditScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToSettings() {
    navigate(SettingsHubRoute) {
        popUpTo(SettingsHubRoute) { inclusive = true }
    }
}

fun NavController.navigateToProviders() {
    navigate(ProviderListRoute)
}

fun NavController.navigateToProviderEdit(providerId: String? = null) {
    navigate(ProviderEditRoute(providerId = providerId))
}

fun NavController.navigateToMcpServers() {
    navigate(McpServerListRoute)
}

fun NavController.navigateToMcpServerEdit(serverId: String? = null) {
    navigate(McpServerEditRoute(serverId = serverId))
}
