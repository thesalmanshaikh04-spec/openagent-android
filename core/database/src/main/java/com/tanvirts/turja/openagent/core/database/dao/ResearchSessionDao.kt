package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.ResearchSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ResearchSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<ResearchSessionEntity>)

    @Update
    suspend fun update(session: ResearchSessionEntity)

    @Delete
    suspend fun delete(session: ResearchSessionEntity)

    @Query("DELETE FROM research_sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM research_sessions WHERE id = :id")
    suspend fun getById(id: String): ResearchSessionEntity?

    @Query("SELECT * FROM research_sessions WHERE id = :id")
    fun observeById(id: String): Flow<ResearchSessionEntity?>

    @Query("SELECT * FROM research_sessions WHERE workspace_id = :workspaceId ORDER BY updated_at DESC")
    fun observeByWorkspace(workspaceId: String): Flow<List<ResearchSessionEntity>>

    @Query("SELECT * FROM research_sessions WHERE workspace_id = :workspaceId ORDER BY updated_at DESC")
    suspend fun getByWorkspace(workspaceId: String): List<ResearchSessionEntity>

    @Query("SELECT * FROM research_sessions WHERE conversation_id = :conversationId")
    suspend fun getByConversation(conversationId: String): ResearchSessionEntity?

    @Query("UPDATE research_sessions SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, updatedAt: Long)

    @Query("DELETE FROM research_sessions WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)
}
