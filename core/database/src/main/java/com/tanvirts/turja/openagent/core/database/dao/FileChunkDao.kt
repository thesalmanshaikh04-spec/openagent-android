package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tanvirts.turja.openagent.core.database.entity.FileChunkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FileChunkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chunk: FileChunkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chunks: List<FileChunkEntity>)

    @Delete
    suspend fun delete(chunk: FileChunkEntity)

    @Query("DELETE FROM file_chunks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM file_chunks WHERE file_id = :fileId ORDER BY chunk_index ASC")
    fun observeByFile(fileId: String): Flow<List<FileChunkEntity>>

    @Query("SELECT * FROM file_chunks WHERE file_id = :fileId ORDER BY chunk_index ASC")
    suspend fun getByFile(fileId: String): List<FileChunkEntity>

    @Query("SELECT * FROM file_chunks WHERE file_id = :fileId AND chunk_index = :chunkIndex LIMIT 1")
    suspend fun getByFileAndIndex(fileId: String, chunkIndex: Int): FileChunkEntity?

    @Query("SELECT COUNT(*) FROM file_chunks WHERE file_id = :fileId")
    suspend fun countByFile(fileId: String): Int

    @Query("DELETE FROM file_chunks WHERE file_id = :fileId")
    suspend fun deleteByFile(fileId: String)
}
