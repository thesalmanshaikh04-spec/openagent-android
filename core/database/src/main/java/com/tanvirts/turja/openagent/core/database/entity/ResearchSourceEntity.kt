package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "research_sources",
    foreignKeys = [
        ForeignKey(
            entity = ResearchSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["research_session_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("research_session_id")]
)
data class ResearchSourceEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "research_session_id")
    val researchSessionId: String,
    @ColumnInfo(name = "url")
    val url: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "domain")
    val domain: String,
    @ColumnInfo(name = "snippet")
    val snippet: String = "",
    @ColumnInfo(name = "extracted_text_path")
    val extractedTextPath: String? = null,
    @ColumnInfo(name = "score")
    val score: Float? = null,
    @ColumnInfo(name = "selected")
    val selected: Boolean = false,
    @ColumnInfo(name = "fetched_at")
    val fetchedAt: Long? = null
)
