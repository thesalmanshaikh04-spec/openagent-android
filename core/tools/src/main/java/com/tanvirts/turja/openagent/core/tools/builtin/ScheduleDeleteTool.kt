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
import javax.inject.Inject

/**
 * Permanently deletes a scheduled job by ID.
 */
class ScheduleDeleteTool @Inject constructor(
    private val scheduleJobDao: ScheduleJobDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "schedule_delete"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Permanently delete a scheduled job by ID. Use schedule_list to find IDs. " +
            "This cannot be undone.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("job_id", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The ID of the scheduled job to delete"))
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

        return withContext(dispatchers.io) {
            val existing = scheduleJobDao.getById(jobId)
                ?: return@withContext ToolResult.Error("Scheduled job not found: $jobId")
            scheduleJobDao.deleteById(jobId)
            ToolResult.Success("Scheduled job deleted.\nID: $jobId\nPrompt: ${existing.prompt}")
        }
    }
}
