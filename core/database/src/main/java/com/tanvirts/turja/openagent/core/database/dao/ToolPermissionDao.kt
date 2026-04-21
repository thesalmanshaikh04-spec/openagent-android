package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.ToolPermissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ToolPermissionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(permission: ToolPermissionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(permissions: List<ToolPermissionEntity>)

    @Update
    suspend fun update(permission: ToolPermissionEntity)

    @Delete
    suspend fun delete(permission: ToolPermissionEntity)

    @Query("DELETE FROM tool_permissions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM tool_permissions WHERE id = :id")
    suspend fun getById(id: String): ToolPermissionEntity?

    @Query("SELECT * FROM tool_permissions WHERE workspace_id = :workspaceId ORDER BY tool_key ASC")
    fun observeByWorkspace(workspaceId: String): Flow<List<ToolPermissionEntity>>

    @Query("SELECT * FROM tool_permissions WHERE workspace_id = :workspaceId ORDER BY tool_key ASC")
    suspend fun getByWorkspace(workspaceId: String): List<ToolPermissionEntity>

    @Query("SELECT * FROM tool_permissions WHERE workspace_id = :workspaceId AND tool_key = :toolKey LIMIT 1")
    suspend fun getByWorkspaceAndToolKey(workspaceId: String, toolKey: String): ToolPermissionEntity?

    @Query("DELETE FROM tool_permissions WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)
}
