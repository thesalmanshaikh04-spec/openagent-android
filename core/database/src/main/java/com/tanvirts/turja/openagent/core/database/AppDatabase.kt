package com.tanvirts.turja.openagent.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tanvirts.turja.openagent.core.database.converter.Converters
import com.tanvirts.turja.openagent.core.database.dao.AttachmentDao
import com.tanvirts.turja.openagent.core.database.dao.ConversationDao
import com.tanvirts.turja.openagent.core.database.dao.FileChunkDao
import com.tanvirts.turja.openagent.core.database.dao.FileDao
import com.tanvirts.turja.openagent.core.database.dao.McpServerDao
import com.tanvirts.turja.openagent.core.database.dao.McpToolDao
import com.tanvirts.turja.openagent.core.database.dao.MessageDao
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
import com.tanvirts.turja.openagent.core.database.dao.PromptTemplateDao
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import com.tanvirts.turja.openagent.core.database.dao.ResearchFindingDao
import com.tanvirts.turja.openagent.core.database.dao.ResearchSessionDao
import com.tanvirts.turja.openagent.core.database.dao.ResearchSourceDao
import com.tanvirts.turja.openagent.core.database.dao.ScheduleJobDao
import com.tanvirts.turja.openagent.core.database.dao.ScheduleRunDao
import com.tanvirts.turja.openagent.core.database.dao.SecretRefDao
import com.tanvirts.turja.openagent.core.database.dao.ToolCallDao
import com.tanvirts.turja.openagent.core.database.dao.ToolPermissionDao
import com.tanvirts.turja.openagent.core.database.dao.WorkspaceDao
import com.tanvirts.turja.openagent.core.database.entity.AttachmentEntity
import com.tanvirts.turja.openagent.core.database.entity.ConversationEntity
import com.tanvirts.turja.openagent.core.database.entity.FileChunkEntity
import com.tanvirts.turja.openagent.core.database.entity.FileEntity
import com.tanvirts.turja.openagent.core.database.entity.McpServerEntity
import com.tanvirts.turja.openagent.core.database.entity.McpToolEntity
import com.tanvirts.turja.openagent.core.database.entity.MessageEntity
import com.tanvirts.turja.openagent.core.database.entity.NoteEntity
import com.tanvirts.turja.openagent.core.database.entity.PromptTemplateEntity
import com.tanvirts.turja.openagent.core.database.entity.ProviderProfileEntity
import com.tanvirts.turja.openagent.core.database.entity.ResearchFindingEntity
import com.tanvirts.turja.openagent.core.database.entity.ResearchSessionEntity
import com.tanvirts.turja.openagent.core.database.entity.ResearchSourceEntity
import com.tanvirts.turja.openagent.core.database.entity.ScheduleJobEntity
import com.tanvirts.turja.openagent.core.database.entity.ScheduleRunEntity
import com.tanvirts.turja.openagent.core.database.entity.SecretRefEntity
import com.tanvirts.turja.openagent.core.database.entity.ToolCallEntity
import com.tanvirts.turja.openagent.core.database.entity.ToolPermissionEntity
import com.tanvirts.turja.openagent.core.database.entity.WorkspaceEntity

@Database(
    entities = [
        WorkspaceEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        AttachmentEntity::class,
        FileEntity::class,
        FileChunkEntity::class,
        ResearchSessionEntity::class,
        ResearchSourceEntity::class,
        ResearchFindingEntity::class,
        ProviderProfileEntity::class,
        SecretRefEntity::class,
        McpServerEntity::class,
        McpToolEntity::class,
        ToolPermissionEntity::class,
        ScheduleJobEntity::class,
        ScheduleRunEntity::class,
        NoteEntity::class,
        PromptTemplateEntity::class,
        ToolCallEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun fileDao(): FileDao
    abstract fun fileChunkDao(): FileChunkDao
    abstract fun researchSessionDao(): ResearchSessionDao
    abstract fun researchSourceDao(): ResearchSourceDao
    abstract fun researchFindingDao(): ResearchFindingDao
    abstract fun providerProfileDao(): ProviderProfileDao
    abstract fun secretRefDao(): SecretRefDao
    abstract fun mcpServerDao(): McpServerDao
    abstract fun mcpToolDao(): McpToolDao
    abstract fun toolPermissionDao(): ToolPermissionDao
    abstract fun scheduleJobDao(): ScheduleJobDao
    abstract fun scheduleRunDao(): ScheduleRunDao
    abstract fun noteDao(): NoteDao
    abstract fun promptTemplateDao(): PromptTemplateDao
    abstract fun toolCallDao(): ToolCallDao
}
