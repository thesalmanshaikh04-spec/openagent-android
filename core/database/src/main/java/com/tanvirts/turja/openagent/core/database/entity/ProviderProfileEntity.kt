package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "provider_profiles")
data class ProviderProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "provider_type")
    val providerType: String,
    @ColumnInfo(name = "base_url")
    val baseUrl: String,
    @ColumnInfo(name = "model_id")
    val modelId: String? = null,
    @ColumnInfo(name = "temperature")
    val temperature: Float? = null,
    @ColumnInfo(name = "top_p")
    val topP: Float? = null,
    @ColumnInfo(name = "max_tokens")
    val maxTokens: Int? = null,
    @ColumnInfo(name = "supports_vision")
    val supportsVision: Boolean = false,
    @ColumnInfo(name = "supports_tools")
    val supportsTools: Boolean = false,
    @ColumnInfo(name = "supports_streaming")
    val supportsStreaming: Boolean = true,
    @ColumnInfo(name = "supports_json")
    val supportsJson: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
