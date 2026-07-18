package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One piece of evidence gathered during research. Phase 4 (single-shot
 * pipeline) inserts one row per fetched source so future Phase 4b
 * iterations have a stable place to grow into (multiple rounds, multiple
 * queries per round).
 *
 * Added in v2 migration.
 */
@Entity(
    tableName = "research_findings",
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
data class ResearchFindingEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "research_session_id")
    val researchSessionId: String,
    @ColumnInfo(name = "url")
    val url: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "snippet")
    val snippet: String = "",
    @ColumnInfo(name = "extracted_text")
    val extractedText: String? = null,
    @ColumnInfo(name = "score")
    val score: Float? = null,
    @ColumnInfo(name = "round", defaultValue = "1")
    val round: Int = 1,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
)
