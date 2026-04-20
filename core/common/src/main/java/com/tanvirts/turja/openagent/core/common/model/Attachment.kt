package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

data class Attachment(
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val messageId: String? = null,
    val fileId: String? = null,
    val type: AttachmentType,
    val mime: String,
    val name: String,
    val size: Long,
    val localPath: String? = null,
    val createdAt: Instant = Instant.now()
)

enum class AttachmentType {
    IMAGE,
    FILE,
    AUDIO,
    VIDEO
}
