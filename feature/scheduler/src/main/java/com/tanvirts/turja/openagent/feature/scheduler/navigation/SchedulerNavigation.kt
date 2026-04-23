package com.tanvirts.turja.openagent.feature.scheduler.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.scheduler.SchedulerDetailRoute
import com.tanvirts.turja.openagent.feature.scheduler.SchedulerDetailScreen
import com.tanvirts.turja.openagent.feature.scheduler.SchedulerListRoute
import com.tanvirts.turja.openagent.feature.scheduler.SchedulerListScreen

fun NavGraphBuilder.schedulerGraph(
    onNavigateBack: () -> Unit,
    onNavigateToJob: (String) -> Unit,
) {
    composable<SchedulerListRoute> {
        SchedulerListScreen(
            onNavigateToJob = onNavigateToJob,
        )
    }

    composable<SchedulerDetailRoute> {
        SchedulerDetailScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToScheduler() {
    navigate(SchedulerListRoute) {
        popUpTo(SchedulerListRoute) { inclusive = true }
    }
}

fun NavController.navigateToSchedulerJob(jobId: String) {
    navigate(SchedulerDetailRoute(jobId = jobId))
}
