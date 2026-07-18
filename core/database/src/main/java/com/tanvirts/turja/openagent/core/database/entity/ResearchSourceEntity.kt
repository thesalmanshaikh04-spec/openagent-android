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
    /**
     * @deprecated Kept for backwards compat with v1 rows. New code writes
     * [extractedText] instead. Phase 4b will drop this column entirely
     * once the iterative engine is the only writer.
     */
    @ColumnInfo(name = "extracted_text_path")
    val extractedTextPath: String? = null,
    /**
     * Actual fetched page content (capped at ~5000 chars by the fetcher).
     * Replaces the old `extracted_text_path` fake-URI hack.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "extracted_text")
    val extractedText: String? = null,
    /**
     * Open Graph image URL extracted from the page during fetch. Phase 8
     * (research report UI) renders this between sections.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "og_image_url")
    val ogImageUrl: String? = null,
    @ColumnInfo(name = "score")
    val score: Float? = null,
    @ColumnInfo(name = "selected")
    val selected: Boolean = false,
    @ColumnInfo(name = "fetched_at")
    val fetchedAt: Long? = null,
    /**
     * Which research round produced this source (1-based). 1 for the
     * current single-shot pipeline; Phase 4b sets this per round.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "round", defaultValue = "0")
    val round: Int = 0,
)
