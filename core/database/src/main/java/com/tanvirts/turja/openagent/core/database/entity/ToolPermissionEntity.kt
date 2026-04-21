package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tool_permissions",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspace_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("workspace_id"),
        Index(value = ["workspace_id", "tool_key"], unique = true)
    ]
)
data class ToolPermissionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "workspace_id")
    val workspaceId: String,
    @ColumnInfo(name = "tool_key")
    val toolKey: String,
    @ColumnInfo(name = "allowed")
    val allowed: Boolean = false,
    @ColumnInfo(name = "ask_every_time")
    val askEveryTime: Boolean = true
)
