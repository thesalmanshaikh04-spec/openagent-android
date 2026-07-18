package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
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
 * Deletes a note by ID. Irreversible.
 */
class NoteDeleteTool @Inject constructor(
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "note_delete"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Permanently delete a note by its ID. This cannot be undone.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("note_id", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The ID of the note to delete"))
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

        return withContext(dispatchers.io) {
            val existing = noteDao.getById(noteId)
                ?: return@withContext ToolResult.Error("Note not found: $noteId")
            noteDao.deleteById(noteId)
            ToolResult.Success("Note deleted.\nID: $noteId\nTitle: ${existing.title}")
        }
    }
}
