package com.tanvirts.turja.openagent.feature.voice.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.voice.VoiceChatRoute
import com.tanvirts.turja.openagent.feature.voice.VoiceChatScreen
import com.tanvirts.turja.openagent.feature.voice.VoiceSessionRoute
import com.tanvirts.turja.openagent.feature.voice.VoiceSessionScreen

fun NavGraphBuilder.voiceGraph(
    onNavigateToVoiceSession: (String) -> Unit,
    onNavigateToNewVoiceSession: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    composable<VoiceChatRoute> {
        VoiceChatScreen(
            onNavigateToVoiceSession = onNavigateToVoiceSession,
            onNavigateToNewVoiceSession = onNavigateToNewVoiceSession,
        )
    }

    composable<VoiceSessionRoute> {
        VoiceSessionScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToVoiceChat() {
    navigate(VoiceChatRoute) {
        popUpTo(VoiceChatRoute) { inclusive = true }
    }
}

fun NavController.navigateToVoiceSession(conversationId: String) {
    navigate(VoiceSessionRoute(conversationId = conversationId))
}
