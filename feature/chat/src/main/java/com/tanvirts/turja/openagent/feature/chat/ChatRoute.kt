package com.tanvirts.turja.openagent.feature.chat

import kotlinx.serialization.Serializable

@Serializable
object ConversationListRoute

@Serializable
data class ChatDetailRoute(val conversationId: String)
