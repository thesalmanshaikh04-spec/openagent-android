package com.tanvirts.turja.openagent.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tanvirts.turja.openagent.core.database.entity.SecretRefEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SecretRefDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(secret: SecretRefEntity)

    @Update
    suspend fun update(secret: SecretRefEntity)

    @Delete
    suspend fun delete(secret: SecretRefEntity)

    @Query("DELETE FROM secret_refs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM secret_refs WHERE id = :id")
    suspend fun getById(id: String): SecretRefEntity?

    @Query("SELECT * FROM secret_refs WHERE profile_id = :profileId")
    suspend fun getByProfileId(profileId: String): List<SecretRefEntity>

    @Query("SELECT * FROM secret_refs WHERE profile_id = :profileId AND alias = :alias LIMIT 1")
    suspend fun getByProfileAndAlias(profileId: String, alias: String): SecretRefEntity?

    @Query("DELETE FROM secret_refs WHERE profile_id = :profileId")
    suspend fun deleteByProfileId(profileId: String)
}
