package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val title: String,
    val body: String,
    val tags: List<String> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class PromptTemplate(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val name: String,
    val content: String,
    val category: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
