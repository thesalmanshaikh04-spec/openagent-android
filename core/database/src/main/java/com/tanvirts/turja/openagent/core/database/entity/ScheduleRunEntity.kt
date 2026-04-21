package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "schedule_runs",
    foreignKeys = [
        ForeignKey(
            entity = ScheduleJobEntity::class,
            parentColumns = ["id"],
            childColumns = ["job_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("job_id")]
)
data class ScheduleRunEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "job_id")
    val jobId: String,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "finished_at")
    val finishedAt: Long? = null,
    @ColumnInfo(name = "status")
    val status: String = "RUNNING",
    @ColumnInfo(name = "output_conversation_id")
    val outputConversationId: String? = null,
    @ColumnInfo(name = "output_message_id")
    val outputMessageId: String? = null,
    @ColumnInfo(name = "error")
    val error: String? = null
)
