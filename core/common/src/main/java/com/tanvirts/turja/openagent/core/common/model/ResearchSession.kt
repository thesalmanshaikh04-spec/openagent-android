package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

enum class ResearchStatus {
    QUEUED,
    GENERATING_QUERIES,
    SEARCHING,
    FETCHING,
    EXTRACTING,
    SYNTHESIZING,
    COMPLETE,
    ERROR
}

data class ResearchSession(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val conversationId: String? = null,
    val query: String,
    val status: ResearchStatus = ResearchStatus.QUEUED,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class ResearchSource(
    val id: String = UUID.randomUUID().toString(),
    val researchSessionId: String,
    val url: String,
    val title: String,
    val domain: String,
    val snippet: String = "",
    val extractedTextPath: String? = null,
    val score: Float? = null,
    val selected: Boolean = false,
    val fetchedAt: Instant? = null
)
