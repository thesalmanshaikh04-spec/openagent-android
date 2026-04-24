package com.tanvirts.turja.openagent.core.tools

import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ToolRegistry @Inject constructor(
    tools: @JvmSuppressWildcards Set<Tool>
) {
    private val toolMap: Map<String, Tool> = tools.associateBy { it.name }

    fun get(name: String): Tool? = toolMap[name]

    fun getAllDefinitions(): List<FunctionTool> = toolMap.values.map { it.definition() }

    fun getDefinitions(names: List<String>): List<FunctionTool> =
        names.mapNotNull { toolMap[it]?.definition() }

    fun listToolNames(): List<String> = toolMap.keys.toList()
}
