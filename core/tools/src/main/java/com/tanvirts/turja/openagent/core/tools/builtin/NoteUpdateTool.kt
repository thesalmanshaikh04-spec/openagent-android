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
 * Updates an existing note. Supports partial updates — only the supplied
 * fields (title / body / tags) are changed; the rest stay as-is.
 */
class NoteUpdateTool @Inject constructor(
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "note_update"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Update an existing note by ID. Only the fields you supply are changed; " +
            "omitted fields are preserved. Returns the updated note summary.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("note_id", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The ID of the note to update"))
                })
                put("title", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("New title (optional)"))
                })
                put("body", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("New body content (optional)"))
                })
                put("tags", buildJsonObject {
                    put("type", JsonPrimitive("array"))
                    put("items", buildJsonObject { put("type", JsonPrimitive("string")) })
                    put("description", JsonPrimitive("Replacement tags list (optional, replaces all)"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("note_id"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val noteId = arguments["note_id"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: note_id")

        val newTitle = arguments["title"]?.toString()?.trim('"')
        val newBody = arguments["body"]?.toString()?.trim('"')
        val newTags = arguments["tags"]?.let { tags ->
            try { Json.decodeFromString<List<String>>(tags.toString()) } catch (_: Exception) { null }
        }

        if (newTitle == null && newBody == null && newTags == null) {
            return ToolResult.Error("Nothing to update — supply at least one of: title, body, tags")
        }

        return withContext(dispatchers.io) {
            val existing = noteDao.getById(noteId)
                ?: return@withContext ToolResult.Error("Note not found: $noteId")

            val updated = NoteEntity(
                id = existing.id,
                workspaceId = existing.workspaceId,
                title = newTitle ?: existing.title,
                body = newBody ?: existing.body,
                tags = if (newTags != null) Json.encodeToString(newTags) else existing.tags,
                createdAt = existing.createdAt,
                updatedAt = Instant.now().toEpochMilli(),
            )
            noteDao.update(updated)
            ToolResult.Success("Note updated.\nID: ${updated.id}\nTitle: ${updated.title}")
        }
    }
}
