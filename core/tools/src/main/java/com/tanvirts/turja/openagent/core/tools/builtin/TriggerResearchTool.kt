package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ResearchSessionDao
import com.tanvirts.turja.openagent.core.database.entity.ResearchSessionEntity
import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject

/**
 * Kicks off a background deep-research job on the given topic. Returns
 * immediately with the session ID and a markdown link that the chat UI
 * can turn into a clickable jump target.
 *
 * Ported from `odysseus/src/tool_schemas.py:trigger_research` — the
 * IterResearch-equivalent in this app. The actual research pipeline runs
 * in [com.tanvirts.turja.openagent.feature.research.ResearchSessionViewModel]
 * when the user navigates to the session, but this tool creates the
 * session row so the user can open it from the Research tab.
 *
 * Note: the LLM-driven iterative loop (Phase 4b) will pick up sessions
 * created here automatically. Today the user opens the session and the
 * single-shot pipeline runs.
 */
class TriggerResearchTool @Inject constructor(
    private val researchSessionDao: ResearchSessionDao,
    private val dispatchers: DispatcherProvider,
) : Tool {

    override val name: String = "trigger_research"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Start a deep-research job on a topic. The job runs in the background " +
            "and shows up in the Research tab. Use this for 'research X', 'look into Y', " +
            "'do a deep dive on Z' — NOT for quick single-fact lookups (use web_search for those).",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("topic", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The research question or topic to investigate"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("topic"))
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val topic = arguments["topic"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: topic")
        if (topic.isBlank()) return ToolResult.Error("Topic cannot be empty")

        val sessionId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        return withContext(dispatchers.io) {
            researchSessionDao.insert(
                ResearchSessionEntity(
                    id = sessionId,
                    workspaceId = context.workspaceId,
                    conversationId = context.conversationId,
                    query = topic,
                    status = "QUEUED",
                    createdAt = now,
                    updatedAt = now,
                )
            )
            // Markdown link — the chat UI can render this as a jump button
            // once Phase 7 (markdown renderer) + Phase 8 (research report
            // UI) land. For now the LLM displays it as plain text.
            ToolResult.Success(
                "Research started on: $topic\n" +
                    "Open it in the Research tab. Link: [Research: $topic](#research-$sessionId)"
            )
        }
    }
}
