package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

data class Workspace(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val color: Long = 0xFF6750A4,
    val icon: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val archived: Boolean = false,
    val systemInstruction: String? = null
)
