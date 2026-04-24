package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ScheduleInterval
import com.tanvirts.turja.openagent.core.common.model.ScheduleJob
import com.tanvirts.turja.openagent.core.common.model.ScheduleJobType
import com.tanvirts.turja.openagent.core.database.dao.ScheduleJobDao
import com.tanvirts.turja.openagent.core.database.entity.ScheduleJobEntity
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject

class ScheduleCreateTool @Inject constructor(
    private val scheduleJobDao: ScheduleJobDao,
    private val dispatchers: DispatcherProvider
) : Tool {

    override val name: String = "schedule_create"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Create a scheduled job that runs a prompt at a specified interval. Returns the job ID.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("prompt", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The prompt or task to execute on schedule"))
                })
                put("interval", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Interval: ONE_TIME, HOURLY, DAILY, WEEKLY, MONTHLY"))
                })
                put("job_type", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Type: RUN_PROMPT (default), RUN_RESEARCH, RUN_WORKSPACE_SUMMARY"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("prompt"))
                add(JsonPrimitive("interval"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val prompt = arguments["prompt"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: prompt")
        val intervalStr = arguments["interval"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: interval")

        val interval = try {
            ScheduleInterval.valueOf(intervalStr.uppercase())
        } catch (_: Exception) {
            return ToolResult.Error("Invalid interval: $intervalStr. Valid values: ${ScheduleInterval.entries.joinToString()}")
        }

        val jobTypeStr = arguments["job_type"]?.toString()?.trim('"') ?: "RUN_PROMPT"
        val jobType = try {
            ScheduleJobType.valueOf(jobTypeStr.uppercase())
        } catch (_: Exception) {
            return ToolResult.Error("Invalid job_type: $jobTypeStr. Valid values: ${ScheduleJobType.entries.joinToString()}")
        }

        val now = Instant.now()
        val jobId = java.util.UUID.randomUUID().toString()

        return withContext(dispatchers.io) {
            scheduleJobDao.insert(
                ScheduleJobEntity(
                    id = jobId,
                    workspaceId = context.workspaceId,
                    type = jobType.name,
                    prompt = prompt,
                    intervalType = interval.name,
                    enabled = true,
                    nextRunAt = now.toEpochMilli(),
                    createdAt = now.toEpochMilli(),
                    updatedAt = now.toEpochMilli()
                )
            )
            ToolResult.Success(
                "Scheduled job created.\nID: $jobId\nType: $jobType\nInterval: $interval\nPrompt: $prompt"
            )
        }
    }
}
