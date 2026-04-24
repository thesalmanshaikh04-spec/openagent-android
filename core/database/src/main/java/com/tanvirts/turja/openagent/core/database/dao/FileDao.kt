package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.FileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(file: FileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(files: List<FileEntity>)

    @Update
    suspend fun update(file: FileEntity)

    @Delete
    suspend fun delete(file: FileEntity)

    @Query("DELETE FROM files WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM files WHERE id = :id")
    suspend fun getById(id: String): FileEntity?

    @Query("SELECT * FROM files WHERE id = :id")
    fun observeById(id: String): Flow<FileEntity?>

    @Query("SELECT * FROM files WHERE workspace_id = :workspaceId ORDER BY updated_at DESC")
    fun observeByWorkspace(workspaceId: String): Flow<List<FileEntity>>

    @Query("SELECT * FROM files WHERE workspace_id = :workspaceId ORDER BY updated_at DESC")
    suspend fun getByWorkspace(workspaceId: String): List<FileEntity>

    @Query("SELECT * FROM files WHERE checksum = :checksum LIMIT 1")
    suspend fun getByChecksum(checksum: String): FileEntity?

    @Query("SELECT SUM(size) FROM files WHERE workspace_id = :workspaceId")
    suspend fun totalSizeByWorkspace(workspaceId: String): Long?

    @Query("SELECT SUM(size) FROM files")
    suspend fun totalSize(): Long?

    @Query("DELETE FROM files WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)

    @Query("SELECT * FROM files ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<FileEntity>>
}
