package com.tanvirts.turja.openagent.feature.chat.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.chat.ChatDetailRoute
import com.tanvirts.turja.openagent.feature.chat.ChatDetailScreen
import com.tanvirts.turja.openagent.feature.chat.ConversationListRoute
import com.tanvirts.turja.openagent.feature.chat.ConversationListScreen

fun NavGraphBuilder.chatGraph(
    onNavigateToChatDetail: (String) -> Unit,
    onNavigateToNewChat: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    composable<ConversationListRoute> {
        ConversationListScreen(
            onNavigateToChatDetail = onNavigateToChatDetail,
            onNavigateToNewChat = onNavigateToNewChat,
        )
    }

    composable<ChatDetailRoute> {
        ChatDetailScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToConversationList() {
    navigate(ConversationListRoute) {
        popUpTo(ConversationListRoute) { inclusive = true }
    }
}

fun NavController.navigateToChatDetail(conversationId: String) {
    navigate(ChatDetailRoute(conversationId = conversationId))
}
