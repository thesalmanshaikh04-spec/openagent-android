package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

enum class ScheduleInterval {
    ONE_TIME,
    HOURLY,
    DAILY,
    WEEKLY,
    MONTHLY,
    CUSTOM_CRON
}

enum class ScheduleJobType {
    RUN_PROMPT,
    RUN_RESEARCH,
    RUN_WORKSPACE_SUMMARY,
    RUN_MCP_TOOL,
    CLEANUP_FILES
}

enum class ScheduleRunStatus {
    RUNNING,
    SUCCESS,
    FAILED,
    CANCELLED
}

data class ScheduleJob(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val type: ScheduleJobType,
    val prompt: String,
    val intervalType: ScheduleInterval = ScheduleInterval.ONE_TIME,
    val cronExpression: String? = null,
    val constraintsJson: String? = null,
    val enabled: Boolean = true,
    val nextRunAt: Instant? = null,
    val lastRunAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class ScheduleRun(
    val id: String = UUID.randomUUID().toString(),
    val jobId: String,
    val startedAt: Instant = Instant.now(),
    val finishedAt: Instant? = null,
    val status: ScheduleRunStatus = ScheduleRunStatus.RUNNING,
    val outputConversationId: String? = null,
    val outputMessageId: String? = null,
    val error: String? = null
)

data class ScheduleConstraints(
    val wifiOnly: Boolean = false,
    val chargingOnly: Boolean = false,
    val idlePreferred: Boolean = false
)
