package com.tanvirts.turja.openagent.feature.onboarding.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.onboarding.OnboardingRoute
import com.tanvirts.turja.openagent.feature.onboarding.OnboardingScreen

fun NavGraphBuilder.onboardingGraph(
    onFinish: () -> Unit,
) {
    composable<OnboardingRoute> {
        OnboardingScreen(onFinish = onFinish)
    }
}

fun NavController.navigateToOnboarding() {
    navigate(OnboardingRoute) {
        popUpTo(0) { inclusive = true }
    }
}
