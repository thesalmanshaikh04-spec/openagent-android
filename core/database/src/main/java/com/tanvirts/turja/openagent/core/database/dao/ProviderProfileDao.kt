package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.ProviderProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProviderProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ProviderProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<ProviderProfileEntity>)

    @Update
    suspend fun update(profile: ProviderProfileEntity)

    @Delete
    suspend fun delete(profile: ProviderProfileEntity)

    @Query("DELETE FROM provider_profiles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM provider_profiles WHERE id = :id")
    suspend fun getById(id: String): ProviderProfileEntity?

    @Query("SELECT * FROM provider_profiles WHERE id = :id")
    fun observeById(id: String): Flow<ProviderProfileEntity?>

    @Query("SELECT * FROM provider_profiles ORDER BY name ASC")
    fun observeAll(): Flow<List<ProviderProfileEntity>>

    @Query("SELECT * FROM provider_profiles ORDER BY name ASC")
    suspend fun getAll(): List<ProviderProfileEntity>

    @Query("SELECT * FROM provider_profiles WHERE provider_type = :type ORDER BY name ASC")
    fun observeByType(type: String): Flow<List<ProviderProfileEntity>>

    @Query("SELECT * FROM provider_profiles WHERE provider_type = :type ORDER BY name ASC")
    suspend fun getByType(type: String): List<ProviderProfileEntity>

    @Query("SELECT COUNT(*) FROM provider_profiles")
    suspend fun count(): Int
}
