package com.tanvirts.turja.openagent.core.security.repository

import com.tanvirts.turja.openagent.core.common.result.AppError
import com.tanvirts.turja.openagent.core.common.result.AppResult
import com.tanvirts.turja.openagent.core.database.dao.SecretRefDao
import com.tanvirts.turja.openagent.core.database.entity.SecretRefEntity
import com.tanvirts.turja.openagent.core.security.crypto.CryptoHelper
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class SecretRef(
    val id: String,
    val profileId: String,
    val alias: String,
    val decryptedValue: String
)

interface SecretRepository {
    suspend fun store(profileId: String, alias: String, plaintext: String): AppResult<SecretRef>
    suspend fun retrieve(id: String): AppResult<SecretRef>
    suspend fun retrieveByAlias(profileId: String, alias: String): AppResult<SecretRef>
    suspend fun retrieveAllByProfile(profileId: String): AppResult<List<SecretRef>>
    suspend fun update(id: String, plaintext: String): AppResult<SecretRef>
    suspend fun delete(id: String): AppResult<Unit>
    suspend fun deleteByProfile(profileId: String): AppResult<Unit>
}

@Singleton
class SecretRepositoryImpl @Inject constructor(
    private val secretRefDao: SecretRefDao,
    private val cryptoHelper: CryptoHelper
) : SecretRepository {

    override suspend fun store(
        profileId: String,
        alias: String,
        plaintext: String
    ): AppResult<SecretRef> {
        return try {
            val existing = secretRefDao.getByProfileAndAlias(profileId, alias)
            if (existing != null) {
                return AppResult.Error(
                    AppError.InvalidConfig("alias", "Secret with alias '$alias' already exists for this profile")
                )
            }
            val encryptedBlob = cryptoHelper.encrypt(plaintext)
            val now = Instant.now().toEpochMilli()
            val id = UUID.randomUUID().toString()
            val entity = SecretRefEntity(
                id = id,
                profileId = profileId,
                alias = alias,
                encryptedBlob = encryptedBlob,
                createdAt = now,
                updatedAt = now
            )
            secretRefDao.insert(entity)
            AppResult.Success(
                SecretRef(
                    id = id,
                    profileId = profileId,
                    alias = alias,
                    decryptedValue = plaintext
                )
            )
        } catch (e: Exception) {
            AppResult.Error(AppError.Storage(e.message ?: "Failed to store secret"))
        }
    }

    override suspend fun retrieve(id: String): AppResult<SecretRef> = try {
        val entity = secretRefDao.getById(id)
            ?: return AppResult.Error(AppError.Storage("Secret not found"))
        decryptEntity(entity)
    } catch (e: Exception) {
        AppResult.Error(AppError.Storage(e.message ?: "Failed to retrieve secret"))
    }

    override suspend fun retrieveByAlias(
        profileId: String,
        alias: String
    ): AppResult<SecretRef> = try {
        val entity = secretRefDao.getByProfileAndAlias(profileId, alias)
            ?: return AppResult.Error(AppError.Storage("Secret not found"))
        decryptEntity(entity)
    } catch (e: Exception) {
        AppResult.Error(AppError.Storage(e.message ?: "Failed to retrieve secret"))
    }

    override suspend fun retrieveAllByProfile(
        profileId: String
    ): AppResult<List<SecretRef>> = try {
        val entities = secretRefDao.getByProfileId(profileId)
        val secrets = entities.mapNotNull { entity ->
            try {
                decryptEntity(entity).let { result ->
                    if (result is AppResult.Success) result.data else null
                }
            } catch (_: Exception) {
                null
            }
        }
        AppResult.Success(secrets)
    } catch (e: Exception) {
        AppResult.Error(AppError.Storage(e.message ?: "Failed to retrieve secrets"))
    }

    override suspend fun update(id: String, plaintext: String): AppResult<SecretRef> = try {
        val entity = secretRefDao.getById(id)
            ?: return AppResult.Error(AppError.Storage("Secret not found"))
        val encryptedBlob = cryptoHelper.encrypt(plaintext)
        val updated = entity.copy(
            encryptedBlob = encryptedBlob,
            updatedAt = Instant.now().toEpochMilli()
        )
        secretRefDao.update(updated)
        AppResult.Success(
            SecretRef(
                id = entity.id,
                profileId = entity.profileId,
                alias = entity.alias,
                decryptedValue = plaintext
            )
        )
    } catch (e: Exception) {
        AppResult.Error(AppError.Storage(e.message ?: "Failed to update secret"))
    }

    override suspend fun delete(id: String): AppResult<Unit> = try {
        secretRefDao.deleteById(id)
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(AppError.Storage(e.message ?: "Failed to delete secret"))
    }

    override suspend fun deleteByProfile(profileId: String): AppResult<Unit> = try {
        secretRefDao.deleteByProfileId(profileId)
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(AppError.Storage(e.message ?: "Failed to delete secrets"))
    }

    private fun decryptEntity(entity: SecretRefEntity): AppResult<SecretRef> {
        val plaintext = cryptoHelper.decrypt(entity.encryptedBlob)
        return AppResult.Success(
            SecretRef(
                id = entity.id,
                profileId = entity.profileId,
                alias = entity.alias,
                decryptedValue = plaintext
            )
        )
    }
}
