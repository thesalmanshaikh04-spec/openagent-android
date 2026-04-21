package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Update
    suspend fun update(message: MessageEntity)

    @Delete
    suspend fun delete(message: MessageEntity)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getById(id: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE id = :id")
    fun observeById(id: String): Flow<MessageEntity?>

    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    fun observeByConversation(conversationId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    suspend fun getByConversation(conversationId: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId ORDER BY created_at DESC LIMIT 1")
    suspend fun getLastInConversation(conversationId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE parent_message_id = :parentId ORDER BY created_at ASC")
    suspend fun getByParentId(parentId: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId AND parent_message_id IS NULL ORDER BY created_at DESC")
    fun observeRootMessages(conversationId: String): Flow<List<MessageEntity>>

    @Query("DELETE FROM messages WHERE conversation_id = :conversationId")
    suspend fun deleteByConversation(conversationId: String)

    @Query("DELETE FROM messages WHERE conversation_id = :conversationId AND created_at > (SELECT created_at FROM messages WHERE id = :messageId)")
    suspend fun deleteAfterMessage(conversationId: String, messageId: String)

    @Query("SELECT COUNT(*) FROM messages WHERE conversation_id = :conversationId")
    suspend fun countByConversation(conversationId: String): Int

    @Query("SELECT SUM(token_count) FROM messages WHERE conversation_id = :conversationId")
    suspend fun totalTokensByConversation(conversationId: String): Int?

    @Query("SELECT SUM(cost_estimate) FROM messages WHERE conversation_id = :conversationId")
    suspend fun totalCostByConversation(conversationId: String): Double?
}
