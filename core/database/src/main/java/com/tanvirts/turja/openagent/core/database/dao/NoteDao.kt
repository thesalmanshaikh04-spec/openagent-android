package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: String): NoteEntity?

    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeById(id: String): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE workspace_id = :workspaceId ORDER BY updated_at DESC")
    fun observeByWorkspace(workspaceId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE workspace_id = :workspaceId ORDER BY updated_at DESC")
    suspend fun getByWorkspace(workspaceId: String): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE workspace_id = :workspaceId AND (title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%')")
    suspend fun search(workspaceId: String, query: String): List<NoteEntity>

    @Query("DELETE FROM notes WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)
}
