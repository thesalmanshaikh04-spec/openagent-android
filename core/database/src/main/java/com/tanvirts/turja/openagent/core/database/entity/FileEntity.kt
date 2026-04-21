package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "files",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspace_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workspace_id")]
)
data class FileEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "workspace_id")
    val workspaceId: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "mime")
    val mime: String,
    @ColumnInfo(name = "size")
    val size: Long,
    @ColumnInfo(name = "local_path")
    val localPath: String,
    @ColumnInfo(name = "checksum")
    val checksum: String? = null,
    @ColumnInfo(name = "parsed_text_path")
    val parsedTextPath: String? = null,
    @ColumnInfo(name = "preview_path")
    val previewPath: String? = null,
    @ColumnInfo(name = "status")
    val status: String = "READY",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
