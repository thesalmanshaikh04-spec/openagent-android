package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tanvirts.turja.openagent.core.database.entity.ScheduleRunEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleRunDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(run: ScheduleRunEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(runs: List<ScheduleRunEntity>)

    @Delete
    suspend fun delete(run: ScheduleRunEntity)

    @Query("DELETE FROM schedule_runs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM schedule_runs WHERE id = :id")
    suspend fun getById(id: String): ScheduleRunEntity?

    @Query("SELECT * FROM schedule_runs WHERE job_id = :jobId ORDER BY started_at DESC")
    fun observeByJob(jobId: String): Flow<List<ScheduleRunEntity>>

    @Query("SELECT * FROM schedule_runs WHERE job_id = :jobId ORDER BY started_at DESC")
    suspend fun getByJob(jobId: String): List<ScheduleRunEntity>

    @Query("SELECT * FROM schedule_runs WHERE job_id = :jobId ORDER BY started_at DESC LIMIT 1")
    suspend fun getLastByJob(jobId: String): ScheduleRunEntity?

    @Query("UPDATE schedule_runs SET finished_at = :finishedAt, status = :status, output_conversation_id = :conversationId, output_message_id = :messageId, error = :error WHERE id = :id")
    suspend fun updateResult(
        id: String,
        finishedAt: Long,
        status: String,
        conversationId: String?,
        messageId: String?,
        error: String?
    )

    @Query("DELETE FROM schedule_runs WHERE job_id = :jobId")
    suspend fun deleteByJob(jobId: String)
}
