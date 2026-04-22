package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class DateTimeTool @Inject constructor() : Tool {

    override val name: String = "datetime_now"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Get the current date and time. Returns ISO-8601, formatted date, time, and epoch milliseconds.",
        parameters = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("timezone", buildJsonObject {
                    put("type", "string")
                    put("description", "Optional timezone ID (e.g. 'UTC', 'America/New_York'). Defaults to system timezone.")
                })
                put("format", buildJsonObject {
                    put("type", "string")
                    put("description", "Optional format: 'iso', 'date', 'time', 'full', or 'epoch'. Defaults to 'full'.")
                })
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val now = Instant.now()
        val zoneId = arguments["timezone"]?.toString()?.trim('"')?.let { ZoneId.of(it) }
            ?: ZoneId.systemDefault()
        val format = arguments["format"]?.toString()?.trim('"') ?: "full"

        val output = when (format) {
            "iso" -> now.toString()
            "date" -> DateTimeFormatter.ISO_LOCAL_DATE
                .format(now.atZone(zoneId).toLocalDate())
            "time" -> DateTimeFormatter.ofPattern("HH:mm:ss")
                .format(now.atZone(zoneId).toLocalTime())
            "epoch" -> now.toEpochMilli().toString()
            else -> buildString {
                appendLine("ISO-8601: $now")
                appendLine("Date: ${DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy").format(now.atZone(zoneId))}")
                appendLine("Time: ${DateTimeFormatter.ofPattern("h:mm:ss a z").format(now.atZone(zoneId))}")
                append("Epoch (ms): ${now.toEpochMilli()}")
            }
        }

        return ToolResult.Success(output)
    }
}
