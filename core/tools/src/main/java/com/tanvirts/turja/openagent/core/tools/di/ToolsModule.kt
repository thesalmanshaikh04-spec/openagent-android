package com.tanvirts.turja.openagent.core.tools.di

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.builtin.CalculatorTool
import com.tanvirts.turja.openagent.core.tools.builtin.DateTimeTool
import com.tanvirts.turja.openagent.core.tools.builtin.FileSearchTool
import com.tanvirts.turja.openagent.core.tools.builtin.McpCallTool
import com.tanvirts.turja.openagent.core.tools.builtin.NoteCreateTool
import com.tanvirts.turja.openagent.core.tools.builtin.NoteReadTool
import com.tanvirts.turja.openagent.core.tools.builtin.ScheduleCreateTool
import com.tanvirts.turja.openagent.core.tools.builtin.ScheduleListTool
import com.tanvirts.turja.openagent.core.tools.builtin.WebFetchTool
import com.tanvirts.turja.openagent.core.tools.builtin.WebSearchTool
import com.tanvirts.turja.openagent.core.tools.builtin.WorkspaceSearchTool
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class ToolsModule {

    @Binds
    @IntoSet
    abstract fun bindCalculatorTool(impl: CalculatorTool): Tool

    @Binds
    @IntoSet
    abstract fun bindDateTimeTool(impl: DateTimeTool): Tool

    @Binds
    @IntoSet
    abstract fun bindWorkspaceSearchTool(impl: WorkspaceSearchTool): Tool

    @Binds
    @IntoSet
    abstract fun bindNoteCreateTool(impl: NoteCreateTool): Tool

    @Binds
    @IntoSet
    abstract fun bindNoteReadTool(impl: NoteReadTool): Tool

    @Binds
    @IntoSet
    abstract fun bindFileSearchTool(impl: FileSearchTool): Tool

    @Binds
    @IntoSet
    abstract fun bindWebSearchTool(impl: WebSearchTool): Tool

    @Binds
    @IntoSet
    abstract fun bindWebFetchTool(impl: WebFetchTool): Tool

    @Binds
    @IntoSet
    abstract fun bindScheduleCreateTool(impl: ScheduleCreateTool): Tool

    @Binds
    @IntoSet
    abstract fun bindScheduleListTool(impl: ScheduleListTool): Tool

    @Binds
    @IntoSet
    abstract fun bindMcpCallTool(impl: McpCallTool): Tool
}
