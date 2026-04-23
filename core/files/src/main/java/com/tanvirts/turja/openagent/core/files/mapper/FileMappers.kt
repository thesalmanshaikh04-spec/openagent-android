package com.tanvirts.turja.openagent.core.files.mapper

import com.tanvirts.turja.openagent.core.common.model.FileChunk
import com.tanvirts.turja.openagent.core.common.model.FileItem
import com.tanvirts.turja.openagent.core.common.model.FileStatus
import com.tanvirts.turja.openagent.core.database.entity.FileChunkEntity
import com.tanvirts.turja.openagent.core.database.entity.FileEntity
import java.time.Instant

fun FileEntity.toDomain(): FileItem = FileItem(
    id = id,
    workspaceId = workspaceId,
    name = name,
    mime = mime,
    size = size,
    localPath = localPath,
    checksum = checksum,
    parsedTextPath = parsedTextPath,
    previewPath = previewPath,
    status = try {
        FileStatus.valueOf(status)
    } catch (_: IllegalArgumentException) {
        FileStatus.ERROR
    },
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt)
)

fun FileItem.toEntity(): FileEntity = FileEntity(
    id = id,
    workspaceId = workspaceId,
    name = name,
    mime = mime,
    size = size,
    localPath = localPath,
    checksum = checksum,
    parsedTextPath = parsedTextPath,
    previewPath = previewPath,
    status = status.name,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli()
)

fun FileChunkEntity.toDomain(): FileChunk = FileChunk(
    id = id,
    fileId = fileId,
    chunkIndex = chunkIndex,
    text = text,
    embeddingRef = embeddingRef,
    tokenCount = tokenCount,
    pageNumber = pageNumber,
    sectionTitle = sectionTitle
)

fun FileChunk.toEntity(): FileChunkEntity = FileChunkEntity(
    id = id,
    fileId = fileId,
    chunkIndex = chunkIndex,
    text = text,
    embeddingRef = embeddingRef,
    tokenCount = tokenCount,
    pageNumber = pageNumber,
    sectionTitle = sectionTitle
)
