package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tanvirts.turja.openagent.core.database.entity.ResearchFindingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchFindingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(findings: List<ResearchFindingEntity>)

    @Query("SELECT * FROM research_findings WHERE research_session_id = :sessionId ORDER BY round ASC, score DESC")
    fun observeBySession(sessionId: String): Flow<List<ResearchFindingEntity>>

    @Query("SELECT * FROM research_findings WHERE research_session_id = :sessionId ORDER BY round ASC, score DESC")
    suspend fun getBySession(sessionId: String): List<ResearchFindingEntity>

    @Query("DELETE FROM research_findings WHERE research_session_id = :sessionId")
    suspend fun deleteBySession(sessionId: String)
}
