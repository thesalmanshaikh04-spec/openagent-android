package com.tanvirts.turja.openagent.core.tools.di

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.builtin.CalculatorTool
import com.tanvirts.turja.openagent.core.tools.builtin.DateTimeTool
import com.tanvirts.turja.openagent.core.tools.builtin.FileReadTool
import com.tanvirts.turja.openagent.core.tools.builtin.FileSearchTool
import com.tanvirts.turja.openagent.core.tools.builtin.FileWriteTool
import com.tanvirts.turja.openagent.core.tools.builtin.McpCallTool
import com.tanvirts.turja.openagent.core.tools.builtin.NoteCreateTool
import com.tanvirts.turja.openagent.core.tools.builtin.NoteDeleteTool
import com.tanvirts.turja.openagent.core.tools.builtin.NoteReadTool
import com.tanvirts.turja.openagent.core.tools.builtin.NoteUpdateTool
import com.tanvirts.turja.openagent.core.tools.builtin.ScheduleCreateTool
import com.tanvirts.turja.openagent.core.tools.builtin.ScheduleDeleteTool
import com.tanvirts.turja.openagent.core.tools.builtin.ScheduleListTool
import com.tanvirts.turja.openagent.core.tools.builtin.ScheduleUpdateTool
import com.tanvirts.turja.openagent.core.tools.builtin.TriggerResearchTool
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

    @Binds
    @IntoSet
    abstract fun bindNoteUpdateTool(impl: NoteUpdateTool): Tool

    @Binds
    @IntoSet
    abstract fun bindNoteDeleteTool(impl: NoteDeleteTool): Tool

    @Binds
    @IntoSet
    abstract fun bindFileReadTool(impl: FileReadTool): Tool

    @Binds
    @IntoSet
    abstract fun bindFileWriteTool(impl: FileWriteTool): Tool

    @Binds
    @IntoSet
    abstract fun bindScheduleUpdateTool(impl: ScheduleUpdateTool): Tool

    @Binds
    @IntoSet
    abstract fun bindScheduleDeleteTool(impl: ScheduleDeleteTool): Tool

    @Binds
    @IntoSet
    abstract fun bindTriggerResearchTool(impl: TriggerResearchTool): Tool
}
