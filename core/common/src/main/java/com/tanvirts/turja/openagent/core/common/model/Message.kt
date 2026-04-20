package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

enum class MessageRole {
    USER,
    ASSISTANT,
    TOOL,
    SYSTEM
}

enum class ContentFormat {
    PLAIN_TEXT,
    MARKDOWN,
    JSON,
    HTML
}

enum class MessageStatus {
    PENDING,
    STREAMING,
    COMPLETE,
    ERROR
}

data class Message(
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val role: MessageRole,
    val content: String,
    val contentFormat: ContentFormat = ContentFormat.MARKDOWN,
    val status: MessageStatus = MessageStatus.COMPLETE,
    val createdAt: Instant = Instant.now(),
    val parentMessageId: String? = null,
    val tokenCount: Int? = null,
    val costEstimate: Double? = null,
    val error: String? = null,
    val toolCalls: List<ToolCall> = emptyList(),
    val attachments: List<Attachment> = emptyList()
)
