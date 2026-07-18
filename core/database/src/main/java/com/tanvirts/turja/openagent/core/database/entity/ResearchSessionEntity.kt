package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "research_sessions",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspace_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversation_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("workspace_id"),
        Index("conversation_id")
    ]
)
data class ResearchSessionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "workspace_id")
    val workspaceId: String,
    @ColumnInfo(name = "conversation_id")
    val conversationId: String? = null,
    @ColumnInfo(name = "query")
    val query: String,
    @ColumnInfo(name = "status")
    val status: String = "QUEUED",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    /**
     * Synthesized summary (markdown). Populated by [ResearchSessionViewModel]
     * when synthesis completes so it survives process death. NULL until then.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "summary")
    val summary: String? = null,
    /**
     * Final long-form markdown report. NULL until the user opts to expand
     * the summary into a full report (Phase 4b+). Reserved now so the
     * migration is in place.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "final_report_markdown")
    val finalReportMarkdown: String? = null,
    /**
     * Auto-detected category (product / comparison / howto / factcheck /
     * general). Reserved for Phase 4b. NULL until then.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "category")
    val category: String? = null,
    /**
     * How many search rounds ran. 1 for the current single-shot pipeline.
     * Reserved for Phase 4b iterative engine.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "total_rounds", defaultValue = "0")
    val totalRounds: Int = 0,
    /**
     * How many findings were collected. Same as sources count for the
     * current pipeline; reserved for Phase 4b.
     *
     * Added in v2 migration.
     */
    @ColumnInfo(name = "total_findings", defaultValue = "0")
    val totalFindings: Int = 0,
)
