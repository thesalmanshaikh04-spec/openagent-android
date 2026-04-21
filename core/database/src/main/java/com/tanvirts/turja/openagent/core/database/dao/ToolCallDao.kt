package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tanvirts.turja.openagent.core.database.entity.ToolCallEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ToolCallDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(toolCall: ToolCallEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(toolCalls: List<ToolCallEntity>)

    @Delete
    suspend fun delete(toolCall: ToolCallEntity)

    @Query("DELETE FROM tool_calls WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM tool_calls WHERE id = :id")
    suspend fun getById(id: String): ToolCallEntity?

    @Query("SELECT * FROM tool_calls WHERE message_id = :messageId")
    fun observeByMessage(messageId: String): Flow<List<ToolCallEntity>>

    @Query("SELECT * FROM tool_calls WHERE message_id = :messageId")
    suspend fun getByMessage(messageId: String): List<ToolCallEntity>

    @Query("DELETE FROM tool_calls WHERE message_id = :messageId")
    suspend fun deleteByMessage(messageId: String)

    @Query("DELETE FROM tool_calls WHERE message_id IN (SELECT id FROM messages WHERE conversation_id = :conversationId)")
    suspend fun deleteByConversation(conversationId: String)
}
