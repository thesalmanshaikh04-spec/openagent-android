package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.ResearchSourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchSourceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(source: ResearchSourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sources: List<ResearchSourceEntity>)

    @Update
    suspend fun update(source: ResearchSourceEntity)

    @Delete
    suspend fun delete(source: ResearchSourceEntity)

    @Query("DELETE FROM research_sources WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM research_sources WHERE id = :id")
    suspend fun getById(id: String): ResearchSourceEntity?

    @Query("SELECT * FROM research_sources WHERE research_session_id = :sessionId ORDER BY score DESC")
    fun observeBySession(sessionId: String): Flow<List<ResearchSourceEntity>>

    @Query("SELECT * FROM research_sources WHERE research_session_id = :sessionId ORDER BY score DESC")
    suspend fun getBySession(sessionId: String): List<ResearchSourceEntity>

    @Query("SELECT * FROM research_sources WHERE research_session_id = :sessionId AND selected = 1")
    suspend fun getSelectedBySession(sessionId: String): List<ResearchSourceEntity>

    @Query("UPDATE research_sources SET selected = :selected WHERE id = :id")
    suspend fun setSelected(id: String, selected: Boolean)

    @Query("UPDATE research_sources SET extracted_text_path = :path, fetched_at = :fetchedAt WHERE id = :id")
    suspend fun setExtractedText(id: String, path: String?, fetchedAt: Long?)

    /**
     * Writes the real fetched content + OG image URL + fetch timestamp.
     * Replaces the old [setExtractedText] which stored a fake URI.
     *
     * Added in v2 migration.
     */
    @Query(
        "UPDATE research_sources " +
            "SET extracted_text = :extractedText, og_image_url = :ogImageUrl, " +
            "fetched_at = :fetchedAt WHERE id = :id"
    )
    suspend fun setExtractedContent(
        id: String,
        extractedText: String?,
        ogImageUrl: String?,
        fetchedAt: Long?,
    )

    @Query("DELETE FROM research_sources WHERE research_session_id = :sessionId")
    suspend fun deleteBySession(sessionId: String)
}
