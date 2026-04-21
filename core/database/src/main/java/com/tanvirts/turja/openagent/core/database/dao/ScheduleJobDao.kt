package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.ScheduleJobEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleJobDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(job: ScheduleJobEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(jobs: List<ScheduleJobEntity>)

    @Update
    suspend fun update(job: ScheduleJobEntity)

    @Delete
    suspend fun delete(job: ScheduleJobEntity)

    @Query("DELETE FROM schedule_jobs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM schedule_jobs WHERE id = :id")
    suspend fun getById(id: String): ScheduleJobEntity?

    @Query("SELECT * FROM schedule_jobs WHERE id = :id")
    fun observeById(id: String): Flow<ScheduleJobEntity?>

    @Query("SELECT * FROM schedule_jobs ORDER BY created_at DESC")
    fun observeAll(): Flow<List<ScheduleJobEntity>>

    @Query("SELECT * FROM schedule_jobs WHERE workspace_id = :workspaceId ORDER BY created_at DESC")
    fun observeByWorkspace(workspaceId: String): Flow<List<ScheduleJobEntity>>

    @Query("SELECT * FROM schedule_jobs WHERE enabled = 1 AND next_run_at <= :now")
    suspend fun getDueJobs(now: Long): List<ScheduleJobEntity>

    @Query("SELECT * FROM schedule_jobs WHERE enabled = 1 ORDER BY next_run_at ASC")
    suspend fun getEnabledJobs(): List<ScheduleJobEntity>

    @Query("UPDATE schedule_jobs SET next_run_at = :nextRunAt, last_run_at = :lastRunAt, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateRunTimes(id: String, nextRunAt: Long?, lastRunAt: Long?, updatedAt: Long)

    @Query("UPDATE schedule_jobs SET enabled = :enabled, updated_at = :updatedAt WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean, updatedAt: Long)

    @Query("DELETE FROM schedule_jobs WHERE workspace_id = :workspaceId")
    suspend fun deleteByWorkspace(workspaceId: String)
}
