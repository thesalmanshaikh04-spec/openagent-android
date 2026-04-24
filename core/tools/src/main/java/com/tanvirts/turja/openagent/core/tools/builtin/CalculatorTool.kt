package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import net.objecthunter.exp4j.ExpressionBuilder
import javax.inject.Inject

class CalculatorTool @Inject constructor() : Tool {

    override val name: String = "calculator"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Evaluate a mathematical expression. Supports +, -, *, /, ^, %, parentheses, and functions: sin, cos, tan, sqrt, log, ln, abs, ceil, floor, max, min. Constants: pi, e.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("expression", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The mathematical expression to evaluate, e.g. \"2 + 3 * 4\" or \"sqrt(144) + pi\""))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray { add(JsonPrimitive("expression")) })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val expression = arguments["expression"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: expression")

        return try {
            val result = ExpressionBuilder(expression).build().evaluate()
            val formatted = if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                String.format("%.6f", result).trimEnd('0').trimEnd('.')
            }
            ToolResult.Success(formatted)
        } catch (e: IllegalArgumentException) {
            ToolResult.Error("Invalid expression: ${e.message}")
        } catch (e: Exception) {
            ToolResult.Error("Calculation error: ${e.message}")
        }
    }
}
