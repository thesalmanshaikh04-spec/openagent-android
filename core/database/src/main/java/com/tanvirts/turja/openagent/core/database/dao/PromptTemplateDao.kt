package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.PromptTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PromptTemplateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: PromptTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(templates: List<PromptTemplateEntity>)

    @Update
    suspend fun update(template: PromptTemplateEntity)

    @Delete
    suspend fun delete(template: PromptTemplateEntity)

    @Query("DELETE FROM prompt_templates WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM prompt_templates WHERE id = :id")
    suspend fun getById(id: String): PromptTemplateEntity?

    @Query("SELECT * FROM prompt_templates WHERE id = :id")
    fun observeById(id: String): Flow<PromptTemplateEntity?>

    @Query("SELECT * FROM prompt_templates WHERE workspace_id = :workspaceId ORDER BY name ASC")
    fun observeByWorkspace(workspaceId: String): Flow<List<PromptTemplateEntity>>

    @Query("SELECT * FROM prompt_templates WHERE workspace_id = :workspaceId ORDER BY name ASC")
    suspend fun getByWorkspace(workspaceId: String): List<PromptTemplateEntity>

    @Query("SELECT * FROM prompt_templates WHERE workspace_id = :workspaceId AND category = :category ORDER BY name ASC")
    suspend fun getByWorkspaceAndCategory(workspaceId: String, category: String): List<PromptTemplateEntity>

    @Query("DELETE FROM prompt_templates WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)
}
