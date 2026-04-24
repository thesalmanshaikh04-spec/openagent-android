package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject

class NoteReadTool @Inject constructor(
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider
) : Tool {

    override val name: String = "note_read"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Read a note by its ID. Returns the note's title, body, tags, and timestamps.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("note_id", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The ID of the note to read"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray { add(JsonPrimitive("note_id")) })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val noteId = arguments["note_id"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: note_id")

        return withContext(dispatchers.io) {
            val note = noteDao.getById(noteId)
                ?: return@withContext ToolResult.Error("Note not found: $noteId")

            val tags = try {
                Json.decodeFromString<List<String>>(note.tags)
            } catch (_: Exception) {
                emptyList()
            }

            val output = buildString {
                appendLine("Title: ${note.title}")
                appendLine("ID: ${note.id}")
                appendLine("Created: ${Instant.ofEpochMilli(note.createdAt)}")
                appendLine("Updated: ${Instant.ofEpochMilli(note.updatedAt)}")
                if (tags.isNotEmpty()) {
                    appendLine("Tags: ${tags.joinToString(", ")}")
                }
                appendLine()
                append(note.body)
            }
            ToolResult.Success(output)
        }
    }
}
