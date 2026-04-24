package com.tanvirts.turja.openagent.feature.research.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.research.ResearchListRoute
import com.tanvirts.turja.openagent.feature.research.ResearchListScreen
import com.tanvirts.turja.openagent.feature.research.ResearchSessionRoute
import com.tanvirts.turja.openagent.feature.research.ResearchSessionScreen
import com.tanvirts.turja.openagent.feature.research.SourceViewerRoute
import com.tanvirts.turja.openagent.feature.research.SourceViewerScreen

fun NavGraphBuilder.researchGraph(
    onNavigateToSession: (String) -> Unit,
    onNavigateToNewResearch: () -> Unit,
    onNavigateToSource: (String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    composable<ResearchListRoute> {
        ResearchListScreen(
            onNavigateToSession = onNavigateToSession,
            onNavigateToNewResearch = onNavigateToNewResearch,
        )
    }

    composable<ResearchSessionRoute> {
        ResearchSessionScreen(
            onNavigateBack = onNavigateBack,
            onNavigateToSource = onNavigateToSource,
        )
    }

    composable<SourceViewerRoute> {
        SourceViewerScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToResearch() {
    navigate(ResearchListRoute) {
        popUpTo(ResearchListRoute) { inclusive = true }
    }
}

fun NavController.navigateToResearchSession(sessionId: String) {
    navigate(ResearchSessionRoute(sessionId = sessionId))
}

fun NavController.navigateToSourceViewer(sourceId: String) {
    navigate(SourceViewerRoute(sourceId = sourceId))
}
