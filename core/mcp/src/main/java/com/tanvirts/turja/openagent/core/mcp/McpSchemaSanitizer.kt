package com.tanvirts.turja.openagent.core.mcp

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Sanitises MCP tool schemas before exposing them to the LLM, so a
 * misbehaving server can't blow up the prompt or hide behind oversized
 * descriptions.
 *
 * Direct port of `_format_mcp_params` and `_sanitize_schema_token` in
 * `odysseus/src/mcp_manager.py:42-90`:
 *   - description / text fields truncated to [MAX_TOKEN_CHARS]
 *   - control characters stripped
 *   - max [MAX_PARAMS_PER_TOOL] parameters per tool
 *   - total schema size capped at [MAX_TOTAL_CHARS]
 */
object McpSchemaSanitizer {

    const val MAX_PARAMS_PER_TOOL = 12
    const val MAX_TOKEN_CHARS = 40
    const val MAX_TOTAL_CHARS = 300

    fun sanitizeToolSchema(
        name: String,
        description: String,
        inputSchema: JsonObject,
    ): Triple<String, String, JsonObject> {
        val sanitizedName = sanitizeToken(name, MAX_TOKEN_CHARS)
        val sanitizedDescription = sanitizeToken(description, MAX_TOKEN_CHARS * 2)
        val (params, _) = sanitizeObject(inputSchema, remainingChars = MAX_TOTAL_CHARS)
        return Triple(sanitizedName, sanitizedDescription, params)
    }

    fun sanitizeToken(token: String, maxLength: Int = MAX_TOKEN_CHARS): String {
        if (token.isEmpty()) return ""
        // Only ASCII space counts as whitespace here — \n \t \r are filtered
        // out so a malicious server can't inject line breaks into the prompt.
        val stripped = token.filter { ch ->
            ch.isLetterOrDigit() || ch == ' ' || ch in ".,_-:()[]/"
        }
        return if (stripped.length <= maxLength) stripped else stripped.take(maxLength)
    }

    private fun sanitizeObject(
        obj: JsonObject,
        remainingChars: Int,
    ): Pair<JsonObject, Int> {
        if (remainingChars <= 0) return JsonObject(emptyMap()) to 0

        val properties = obj["properties"] as? JsonObject
        val required = obj["required"] as? JsonArray

        if (properties == null) return obj to remainingChars

        val limitedProps = properties.entries
            .take(MAX_PARAMS_PER_TOOL)
            .fold(emptyMap<String, JsonElement>() to remainingChars) { (acc, rem), (k, v) ->
                if (rem <= 0) acc to 0
                else {
                    val sanitisedKey = sanitizeToken(k, MAX_TOKEN_CHARS)
                    val (sanitisedValue, newRem) = sanitizeElement(v, rem)
                    (acc + (sanitisedKey to sanitisedValue)) to newRem
                }
            }

        val out = buildJsonObject {
            put("type", "object")
            put("properties", JsonObject(limitedProps.first))
            if (required != null) {
                val limitedRequired = JsonArray(
                    required.take(MAX_PARAMS_PER_TOOL).mapNotNull { el ->
                        val s = sanitizeToken(el.toString().trim('"'), MAX_TOKEN_CHARS)
                        if (s.isNotEmpty()) JsonPrimitive(s) else null
                    }
                )
                put("required", limitedRequired)
            }
        }
        return out to limitedProps.second
    }

    private fun sanitizeElement(element: JsonElement, remainingChars: Int): Pair<JsonElement, Int> {
        if (remainingChars <= 0) return JsonObject(emptyMap()) to 0
        return when (element) {
            is JsonObject -> sanitizeObject(element, remainingChars)
            is JsonArray -> {
                val limited = element.take(MAX_PARAMS_PER_TOOL)
                var rem = remainingChars
                val out = limited.mapNotNull { el ->
                    if (rem <= 0) null
                    else {
                        val (sanitised, newRem) = sanitizeElement(el, rem)
                        rem = newRem
                        sanitised
                    }
                }
                JsonArray(out) to rem
            }
            is JsonPrimitive -> {
                val content = element.content
                val sanitised = sanitizeToken(content, MAX_TOKEN_CHARS)
                JsonPrimitive(sanitised) to (remainingChars - sanitised.length).coerceAtLeast(0)
            }
            else -> element to remainingChars
        }
    }
}
