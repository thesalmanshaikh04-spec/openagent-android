package com.tanvirts.turja.openagent.core.mcp

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class McpSchemaSanitizerTest {

    @Test fun `sanitizeToken strips control chars`() {
        val dirty = "hello\n\tworld\r\nfoo"
        val clean = McpSchemaSanitizer.sanitizeToken(dirty)
        assertTrue("Newlines removed: '$clean'", !clean.contains("\n"))
        assertTrue("Tabs removed: '$clean'", !clean.contains("\t"))
    }

    @Test fun `sanitizeToken truncates to max length`() {
        val long = "x".repeat(200)
        val out = McpSchemaSanitizer.sanitizeToken(long, maxLength = 20)
        assertEquals(20, out.length)
    }

    @Test fun `sanitizeToken preserves safe punctuation`() {
        val input = "name_like-this.and:more()"
        val out = McpSchemaSanitizer.sanitizeToken(input)
        assertEquals(input, out)
    }

    @Test fun `sanitizeToken strips dangerous chars`() {
        val input = "name<script>alert(1)</script>"
        val out = McpSchemaSanitizer.sanitizeToken(input)
        assertTrue("Expected no angle brackets: '$out'", !out.contains("<"))
        assertTrue("Expected no angle brackets: '$out'", !out.contains(">"))
    }

    @Test fun `sanitizeToolSchema limits params`() {
        val props = buildJsonObject {
            for (i in 1..20) {
                put("arg$i", buildJsonObject {
                    put("type", "string")
                    put("description", "Arg $i description")
                })
            }
        }
        val inputSchema = buildJsonObject {
            put("type", "object")
            put("properties", props)
        }
        val (_, _, sanitized) = McpSchemaSanitizer.sanitizeToolSchema(
            name = "huge_tool",
            description = "Has many params",
            inputSchema = inputSchema,
        )
        val sanitizedProps = sanitized["properties"] as? JsonObject
        assertTrue("Expected properties object", sanitizedProps != null)
        assertTrue(
            "Expected at most ${McpSchemaSanitizer.MAX_PARAMS_PER_TOOL} params, got ${sanitizedProps!!.size}",
            sanitizedProps.size <= McpSchemaSanitizer.MAX_PARAMS_PER_TOOL,
        )
    }

    @Test fun `sanitizeToolSchema handles empty schema`() {
        val (name, desc, schema) = McpSchemaSanitizer.sanitizeToolSchema(
            name = "empty",
            description = "",
            inputSchema = JsonObject(emptyMap()),
        )
        assertEquals("empty", name)
        assertEquals("", desc)
        // No properties → returns the object schema shell.
        assertTrue(schema["properties"] == null || (schema["properties"] as JsonObject).isEmpty())
    }

    @Test fun `sanitizeToolSchema preserves required array`() {
        val schema = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("x", buildJsonObject { put("type", "string") })
                put("y", buildJsonObject { put("type", "integer") })
            })
            put("required", kotlinx.serialization.json.JsonArray(listOf(JsonPrimitive("x"))))
        }
        val (_, _, sanitized) = McpSchemaSanitizer.sanitizeToolSchema(
            name = "test", description = "test", inputSchema = schema,
        )
        val required = sanitized["required"]
        assertTrue("Expected required array preserved", required != null)
    }
}
