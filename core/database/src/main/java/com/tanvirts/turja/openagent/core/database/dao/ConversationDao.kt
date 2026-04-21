package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conversation: ConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(conversations: List<ConversationEntity>)

    @Update
    suspend fun update(conversation: ConversationEntity)

    @Delete
    suspend fun delete(conversation: ConversationEntity)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM conversations WHERE id = :id")
    suspend fun getById(id: String): ConversationEntity?

    @Query("SELECT * FROM conversations WHERE id = :id")
    fun observeById(id: String): Flow<ConversationEntity?>

    @Query("SELECT * FROM conversations WHERE workspace_id = :workspaceId ORDER BY pinned DESC, updated_at DESC")
    fun observeByWorkspace(workspaceId: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE workspace_id = :workspaceId ORDER BY updated_at DESC LIMIT :limit")
    suspend fun getRecentByWorkspace(workspaceId: String, limit: Int): List<ConversationEntity>

    @Query("SELECT * FROM conversations WHERE workspace_id = :workspaceId AND pinned = 1 ORDER BY updated_at DESC")
    fun observePinnedByWorkspace(workspaceId: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE workspace_id = :workspaceId AND mode = :mode ORDER BY updated_at DESC")
    fun observeByWorkspaceAndMode(workspaceId: String, mode: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations ORDER BY updated_at DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<ConversationEntity>

    @Query("SELECT * FROM conversations ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<ConversationEntity>>

    @Query("UPDATE conversations SET title = :title, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateTitle(id: String, title: String, updatedAt: Long)

    @Query("UPDATE conversations SET pinned = :pinned, updated_at = :updatedAt WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean, updatedAt: Long)

    @Query("UPDATE conversations SET model_profile_id = :modelProfileId, updated_at = :updatedAt WHERE id = :id")
    suspend fun setModelProfile(id: String, modelProfileId: String?, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM conversations WHERE workspace_id = :workspaceId")
    suspend fun countByWorkspace(workspaceId: String): Int

    @Query("DELETE FROM conversations WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)
}
