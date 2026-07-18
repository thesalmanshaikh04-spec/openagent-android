package com.tanvirts.turja.openagent.core.database.di

import android.content.Context
import androidx.room.Room
import com.tanvirts.turja.openagent.core.database.AppDatabase
import com.tanvirts.turja.openagent.core.database.migration.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "openagent.db"
        )
            .addMigrations(MIGRATION_1_2)
            // Last-resort safety net for unforeseen future schema drift.
            // Real migrations are the supported path; this only fires if a
            // user skips multiple versions.
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideWorkspaceDao(database: AppDatabase) = database.workspaceDao()

    @Provides
    fun provideConversationDao(database: AppDatabase) = database.conversationDao()

    @Provides
    fun provideMessageDao(database: AppDatabase) = database.messageDao()

    @Provides
    fun provideAttachmentDao(database: AppDatabase) = database.attachmentDao()

    @Provides
    fun provideFileDao(database: AppDatabase) = database.fileDao()

    @Provides
    fun provideFileChunkDao(database: AppDatabase) = database.fileChunkDao()

    @Provides
    fun provideResearchSessionDao(database: AppDatabase) = database.researchSessionDao()

    @Provides
    fun provideResearchSourceDao(database: AppDatabase) = database.researchSourceDao()

    @Provides
    fun provideResearchFindingDao(database: AppDatabase) = database.researchFindingDao()

    @Provides
    fun provideProviderProfileDao(database: AppDatabase) = database.providerProfileDao()

    @Provides
    fun provideSecretRefDao(database: AppDatabase) = database.secretRefDao()

    @Provides
    fun provideMcpServerDao(database: AppDatabase) = database.mcpServerDao()

    @Provides
    fun provideMcpToolDao(database: AppDatabase) = database.mcpToolDao()

    @Provides
    fun provideToolPermissionDao(database: AppDatabase) = database.toolPermissionDao()

    @Provides
    fun provideScheduleJobDao(database: AppDatabase) = database.scheduleJobDao()

    @Provides
    fun provideScheduleRunDao(database: AppDatabase) = database.scheduleRunDao()

    @Provides
    fun provideNoteDao(database: AppDatabase) = database.noteDao()

    @Provides
    fun providePromptTemplateDao(database: AppDatabase) = database.promptTemplateDao()

    @Provides
    fun provideToolCallDao(database: AppDatabase) = database.toolCallDao()
}
