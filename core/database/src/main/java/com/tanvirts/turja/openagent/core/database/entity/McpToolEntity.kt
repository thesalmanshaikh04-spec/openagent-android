package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mcp_tools",
    foreignKeys = [
        ForeignKey(
            entity = McpServerEntity::class,
            parentColumns = ["id"],
            childColumns = ["server_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("server_id")]
)
data class McpToolEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "server_id")
    val serverId: String,
    @ColumnInfo(name = "tool_name")
    val toolName: String,
    @ColumnInfo(name = "description")
    val description: String = "",
    @ColumnInfo(name = "schema_json")
    val schemaJson: String,
    @ColumnInfo(name = "enabled")
    val enabled: Boolean = true
)
