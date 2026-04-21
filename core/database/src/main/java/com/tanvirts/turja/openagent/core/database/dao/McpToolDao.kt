package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.McpToolEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface McpToolDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tool: McpToolEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tools: List<McpToolEntity>)

    @Update
    suspend fun update(tool: McpToolEntity)

    @Delete
    suspend fun delete(tool: McpToolEntity)

    @Query("DELETE FROM mcp_tools WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM mcp_tools WHERE id = :id")
    suspend fun getById(id: String): McpToolEntity?

    @Query("SELECT * FROM mcp_tools WHERE server_id = :serverId ORDER BY tool_name ASC")
    fun observeByServer(serverId: String): Flow<List<McpToolEntity>>

    @Query("SELECT * FROM mcp_tools WHERE server_id = :serverId ORDER BY tool_name ASC")
    suspend fun getByServer(serverId: String): List<McpToolEntity>

    @Query("SELECT * FROM mcp_tools WHERE server_id = :serverId AND enabled = 1 ORDER BY tool_name ASC")
    suspend fun getEnabledByServer(serverId: String): List<McpToolEntity>

    @Query("DELETE FROM mcp_tools WHERE server_id = :serverId")
    suspend fun deleteByServer(serverId: String)
}
