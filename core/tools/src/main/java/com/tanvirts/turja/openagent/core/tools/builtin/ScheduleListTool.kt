package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ScheduleJobDao
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject

class ScheduleListTool @Inject constructor(
    private val scheduleJobDao: ScheduleJobDao,
    private val dispatchers: DispatcherProvider
) : Tool {

    override val name: String = "schedule_list"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "List all scheduled jobs in the current workspace. Shows job type, interval, status, and next run time.",
        parameters = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("enabled_only", buildJsonObject {
                    put("type", "boolean")
                    put("description", "If true, only show enabled jobs (default: false)")
                })
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val enabledOnly = arguments["enabled_only"]?.toString()?.toBooleanStrictOrNull() ?: false

        return withContext(dispatchers.io) {
            val jobs = if (enabledOnly) {
                scheduleJobDao.getEnabledJobs()
                    .filter { it.workspaceId == context.workspaceId }
            } else {
                scheduleJobDao.observeByWorkspace(context.workspaceId).first()
            }

            if (jobs.isEmpty()) {
                return@withContext ToolResult.Success("No scheduled jobs found in this workspace.")
            }

            val output = buildString {
                appendLine("Scheduled jobs (${jobs.size}):")
                appendLine()
                jobs.forEach { job ->
                    val nextRun = job.nextRunAt?.let {
                        Instant.ofEpochMilli(it).toString()
                    } ?: "N/A"
                    val lastRun = job.lastRunAt?.let {
                        Instant.ofEpochMilli(it).toString()
                    } ?: "Never"

                    appendLine("• [${job.id}] ${job.type}")
                    appendLine("  Prompt: ${job.prompt.take(80)}${if (job.prompt.length > 80) "..." else ""}")
                    appendLine("  Interval: ${job.intervalType} | Enabled: ${job.enabled}")
                    appendLine("  Next run: $nextRun | Last run: $lastRun")
                }
            }
            ToolResult.Success(output)
        }
    }
}
