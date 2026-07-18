package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ScheduleJobDao
import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject

/**
 * Updates a scheduled job. Currently supports toggling enabled and
 * replacing the prompt / interval. (Cron / constraints are surfaced in
 * Phase 6 alongside the scheduler UI.)
 */
class ScheduleUpdateTool @Inject constructor(
    private val scheduleJobDao: ScheduleJobDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "schedule_update"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Update an existing scheduled job. Supply at least one field to change. " +
            "Currently supports: enabled (bool), prompt (string), interval " +
            "(ONE_TIME / HOURLY / DAILY / WEEKLY / MONTHLY).",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("job_id", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The ID of the scheduled job to update"))
                })
                put("enabled", buildJsonObject {
                    put("type", JsonPrimitive("boolean"))
                    put("description", JsonPrimitive("Pause (false) or resume (true) the job"))
                })
                put("prompt", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Replacement prompt for the job"))
                })
                put("interval", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("New interval: ONE_TIME, HOURLY, DAILY, WEEKLY, MONTHLY"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("job_id"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val jobId = arguments["job_id"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: job_id")

        val newEnabled = arguments["enabled"]?.toString()?.trim('"')?.lowercase()?.let {
            when (it) {
                "true" -> true
                "false" -> false
                else -> null
            }
        }
        val newPrompt = arguments["prompt"]?.toString()?.trim('"')
        val newInterval = arguments["interval"]?.toString()?.trim('"')

        if (newEnabled == null && newPrompt == null && newInterval == null) {
            return ToolResult.Error("Nothing to update — supply enabled, prompt, or interval")
        }

        return withContext(dispatchers.io) {
            val existing = scheduleJobDao.getById(jobId)
                ?: return@withContext ToolResult.Error("Scheduled job not found: $jobId")

            val now = Instant.now().toEpochMilli()
            val updated = existing.copy(
                enabled = newEnabled ?: existing.enabled,
                prompt = newPrompt ?: existing.prompt,
                intervalType = newInterval?.uppercase() ?: existing.intervalType,
                updatedAt = now,
            )
            scheduleJobDao.update(updated)
            ToolResult.Success(
                "Scheduled job updated.\nID: ${updated.id}\nEnabled: ${updated.enabled}\n" +
                    "Interval: ${updated.intervalType}\nPrompt: ${updated.prompt}"
            )
        }
    }
}
