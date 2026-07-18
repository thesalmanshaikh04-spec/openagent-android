package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
import com.tanvirts.turja.openagent.core.database.entity.NoteEntity
import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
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

/**
 * Creates a new note from text content. Acts as the "write content to disk"
 * affordance for the agent — when the LLM produces a long-form answer that
 * the user will likely want to save, it can persist it as a note in the
 * current workspace rather than dropping it into the chat scrollback.
 *
 * Semantically distinct from [NoteCreateTool]: that one is the user-facing
 * CRUD primitive, this one is optimised for the agent's "save a draft"
 * workflow. They share the same underlying notes table.
 */
class FileWriteTool @Inject constructor(
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "file_write"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Save text content as a note in the current workspace. Use this when " +
            "the user asks to 'save', 'write', or 'store' something — or when you've generated " +
            "long content (>15 lines) that's worth persisting. Returns the new note ID.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("title", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Title / filename for the saved content"))
                })
                put("content", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The full text content to save"))
                })
                put("tags", buildJsonObject {
                    put("type", JsonPrimitive("array"))
                    put("items", buildJsonObject { put("type", JsonPrimitive("string")) })
                    put("description", JsonPrimitive("Optional tags"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("title"))
                add(JsonPrimitive("content"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val title = arguments["title"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: title")
        val content = arguments["content"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: content")
        val tags = arguments["tags"]?.let {
            try { Json.decodeFromString<List<String>>(it.toString()) } catch (_: Exception) { emptyList() }
        } ?: emptyList()

        val now = Instant.now().toEpochMilli()
        val noteId = java.util.UUID.randomUUID().toString()

        return withContext(dispatchers.io) {
            noteDao.insert(
                NoteEntity(
                    id = noteId,
                    workspaceId = context.workspaceId,
                    title = title,
                    body = content,
                    tags = Json.encodeToString(tags),
                    createdAt = now,
                    updatedAt = now,
                )
            )
            ToolResult.Success("Saved.\nID: $noteId\nTitle: $title\nLength: ${content.length} chars")
        }
    }
}
