package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.FileChunkDao
import com.tanvirts.turja.openagent.core.database.dao.FileDao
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
 * Reads the parsed text content of a workspace file by its ID. Returns the
 * concatenated chunk text (the same content that's indexed for search).
 *
 * For files whose parse status is not READY, returns the status so the
 * caller knows the content may be incomplete.
 */
class FileReadTool @Inject constructor(
    private val fileDao: FileDao,
    private val fileChunkDao: FileChunkDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "file_read"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Read the parsed text content of a workspace file by ID. Returns " +
            "concatenated chunks (up to max_chars). Use file_search to find the ID first.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("file_id", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The ID of the file to read"))
                })
                put("max_chars", buildJsonObject {
                    put("type", JsonPrimitive("integer"))
                    put("description", JsonPrimitive("Maximum characters to return (default 8000)"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("file_id"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val fileId = arguments["file_id"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: file_id")
        val maxChars = arguments["max_chars"]?.let {
            it.toString().trim('"').toIntOrNull()
        } ?: DEFAULT_MAX_CHARS

        return withContext(dispatchers.io) {
            val file = fileDao.getById(fileId)
                ?: return@withContext ToolResult.Error("File not found: $fileId")

            if (file.status != "READY") {
                return@withContext ToolResult.Success(
                    "File \"${file.name}\" is not yet parsed (status: ${file.status}). " +
                        "Try again once parsing completes."
                )
            }

            val chunks = fileChunkDao.getByFile(fileId)
            if (chunks.isEmpty()) {
                return@withContext ToolResult.Success(
                    "File \"${file.name}\" has no parsed text content. " +
                        "It may be a binary file or empty."
                )
            }

            val builder = StringBuilder()
            builder.appendLine("File: ${file.name}")
            builder.appendLine("Type: ${file.mime} | Size: ${file.size} bytes | Chunks: ${chunks.size}")
            builder.appendLine()
            for (chunk in chunks) {
                if (builder.length >= maxChars) {
                    builder.append("\n…[truncated at $maxChars chars]")
                    break
                }
                chunk.sectionTitle?.takeIf { it.isNotBlank() }?.let {
                    builder.appendLine("\n## $it")
                }
                builder.append(chunk.text)
                if (builder.length < maxChars) builder.append("\n\n")
            }
            ToolResult.Success(builder.toString())
        }
    }

    private companion object {
        const val DEFAULT_MAX_CHARS = 8000
    }
}
