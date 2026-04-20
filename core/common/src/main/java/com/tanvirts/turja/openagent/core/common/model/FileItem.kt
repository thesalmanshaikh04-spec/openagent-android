package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

enum class FileStatus {
    IMPORTING,
    READY,
    PROCESSING,
    ERROR
}

data class FileItem(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val name: String,
    val mime: String,
    val size: Long,
    val localPath: String,
    val checksum: String? = null,
    val parsedTextPath: String? = null,
    val previewPath: String? = null,
    val status: FileStatus = FileStatus.READY,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class FileChunk(
    val id: String = UUID.randomUUID().toString(),
    val fileId: String,
    val chunkIndex: Int,
    val text: String,
    val embeddingRef: String? = null,
    val tokenCount: Int? = null,
    val pageNumber: Int? = null,
    val sectionTitle: String? = null
)
