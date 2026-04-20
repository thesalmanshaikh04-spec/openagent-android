package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

enum class ConversationMode {
    CHAT,
    VOICE,
    RESEARCH
}

data class Conversation(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val title: String,
    val mode: ConversationMode = ConversationMode.CHAT,
    val modelProfileId: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val pinned: Boolean = false
)
