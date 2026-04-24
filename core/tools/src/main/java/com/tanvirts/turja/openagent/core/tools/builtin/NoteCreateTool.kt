package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
import com.tanvirts.turja.openagent.core.database.entity.NoteEntity
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject

class NoteCreateTool @Inject constructor(
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider
) : Tool {

    override val name: String = "note_create"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Create a new note in the current workspace. Returns the created note's ID.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("title", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Title of the note"))
                })
                put("body", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Content/body of the note"))
                })
                put("tags", buildJsonObject {
                    put("type", JsonPrimitive("array"))
                    put("items", buildJsonObject { put("type", JsonPrimitive("string")) })
                    put("description", JsonPrimitive("Optional tags for categorization"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("title"))
                add(JsonPrimitive("body"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val title = arguments["title"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: title")
        val body = arguments["body"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: body")

        val tagsArray = arguments["tags"]?.let { tags ->
            try {
                Json.decodeFromString<List<String>>(tags.toString())
            } catch (_: Exception) {
                emptyList()
            }
        } ?: emptyList()

        val now = Instant.now()
        val noteId = java.util.UUID.randomUUID().toString()

        return withContext(dispatchers.io) {
            noteDao.insert(
                NoteEntity(
                    id = noteId,
                    workspaceId = context.workspaceId,
                    title = title,
                    body = body,
                    tags = Json.encodeToString(tagsArray),
                    createdAt = now.toEpochMilli(),
                    updatedAt = now.toEpochMilli()
                )
            )
            ToolResult.Success("Note created successfully.\nID: $noteId\nTitle: $title")
        }
    }
}
