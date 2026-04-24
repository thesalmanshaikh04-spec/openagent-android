package com.tanvirts.turja.openagent.feature.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.home.HomeRoute
import com.tanvirts.turja.openagent.feature.home.HomeScreen

fun NavGraphBuilder.homeGraph(
    onNavigateToChat: (String) -> Unit,
    onNavigateToWorkspace: (String) -> Unit,
    onNavigateToNewChat: () -> Unit,
    onNavigateToNewVoiceChat: () -> Unit,
    onNavigateToNewResearch: () -> Unit,
    onNavigateToWorkspaceFiles: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToScheduler: () -> Unit,
) {
    composable<HomeRoute> {
        HomeScreen(
            onNavigateToChat = onNavigateToChat,
            onNavigateToWorkspace = onNavigateToWorkspace,
            onNavigateToNewChat = onNavigateToNewChat,
            onNavigateToNewVoiceChat = onNavigateToNewVoiceChat,
            onNavigateToNewResearch = onNavigateToNewResearch,
            onNavigateToWorkspaceFiles = onNavigateToWorkspaceFiles,
            onNavigateToSettings = onNavigateToSettings,
            onNavigateToScheduler = onNavigateToScheduler,
        )
    }
}

fun NavController.navigateToHome() {
    navigate(HomeRoute) {
        popUpTo(0) { inclusive = true }
    }
}
