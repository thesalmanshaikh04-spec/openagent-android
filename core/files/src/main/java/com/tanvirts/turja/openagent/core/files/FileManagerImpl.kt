package com.tanvirts.turja.openagent.core.files

import android.content.Context
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.FileChunk
import com.tanvirts.turja.openagent.core.common.model.FileItem
import com.tanvirts.turja.openagent.core.common.model.FileStatus
import com.tanvirts.turja.openagent.core.database.dao.FileChunkDao
import com.tanvirts.turja.openagent.core.database.dao.FileDao
import com.tanvirts.turja.openagent.core.database.entity.FileChunkEntity
import com.tanvirts.turja.openagent.core.database.entity.FileEntity
import com.tanvirts.turja.openagent.core.files.chunker.ChunkConfig
import com.tanvirts.turja.openagent.core.files.chunker.TextChunker
import com.tanvirts.turja.openagent.core.files.mapper.toDomain
import com.tanvirts.turja.openagent.core.files.parser.FileParserFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fileDao: FileDao,
    private val fileChunkDao: FileChunkDao,
    private val parserFactory: FileParserFactory,
    private val chunker: TextChunker,
    private val dispatchers: DispatcherProvider
) : FileManager {

    override suspend fun importFile(
        workspaceId: String,
        fileName: String,
        content: ByteArray,
        mime: String
    ): FileItem = withContext(dispatchers.io) {
        val fileId = UUID.randomUUID().toString()
        val checksum = sha256(content)
        val now = Instant.now()

        val workspaceDir = File(context.filesDir, "workspace_$workspaceId")
        workspaceDir.mkdirs()
        val extension = extensionFromMime(mime, fileName)
        val localFile = File(workspaceDir, "$fileId.$extension")
        localFile.writeBytes(content)

        val entity = FileEntity(
            id = fileId,
            workspaceId = workspaceId,
            name = fileName,
            mime = mime,
            size = content.size.toLong(),
            localPath = localFile.absolutePath,
            checksum = checksum,
            status = FileStatus.IMPORTING.name,
            createdAt = now.toEpochMilli(),
            updatedAt = now.toEpochMilli()
        )
        fileDao.insert(entity)

        processFile(entity, content)
    }

    override suspend fun deleteFile(fileId: String) = withContext(dispatchers.io) {
        val entity = fileDao.getById(fileId) ?: return@withContext

        val localFile = File(entity.localPath)
        if (localFile.exists()) localFile.delete()

        entity.parsedTextPath?.let { path ->
            val parsedFile = File(path)
            if (parsedFile.exists()) parsedFile.delete()
        }

        fileChunkDao.deleteByFile(fileId)
        fileDao.deleteById(fileId)
    }

    override suspend fun getFile(fileId: String): FileItem? = withContext(dispatchers.io) {
        fileDao.getById(fileId)?.toDomain()
    }

    override fun observeFile(fileId: String): Flow<FileItem?> {
        return fileDao.observeById(fileId).map { it?.toDomain() }
    }

    override suspend fun getFilesByWorkspace(workspaceId: String): List<FileItem> =
        withContext(dispatchers.io) {
            fileDao.getByWorkspace(workspaceId).map { it.toDomain() }
        }

    override fun observeFilesByWorkspace(workspaceId: String): Flow<List<FileItem>> {
        return fileDao.observeByWorkspace(workspaceId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getChunks(fileId: String): List<FileChunk> =
        withContext(dispatchers.io) {
            fileChunkDao.getByFile(fileId).map { it.toDomain() }
        }

    override suspend fun reprocessFile(fileId: String): FileItem = withContext(dispatchers.io) {
        val entity = fileDao.getById(fileId)
            ?: throw IllegalArgumentException("File not found: $fileId")

        val localFile = File(entity.localPath)
        if (!localFile.exists()) {
            throw IllegalStateException("Original file missing: ${entity.localPath}")
        }

        fileChunkDao.deleteByFile(fileId)
        processFile(entity, localFile.readBytes())
    }

    override suspend fun getParsedText(fileId: String): String? = withContext(dispatchers.io) {
        val entity = fileDao.getById(fileId) ?: return@withContext null
        entity.parsedTextPath?.let { path ->
            val file = File(path)
            if (file.exists()) file.readText() else null
        }
    }

    override suspend fun isSupported(mime: String): Boolean = parserFactory.isSupported(mime)

    private suspend fun processFile(entity: FileEntity, content: ByteArray): FileItem {
        val parser = parserFactory.getParser(entity.mime)
        if (parser == null) {
            val updated = entity.copy(
                status = FileStatus.READY.name,
                updatedAt = Instant.now().toEpochMilli()
            )
            fileDao.update(updated)
            return updated.toDomain()
        }

        val rawText = String(content, Charsets.UTF_8)
        val parsedText = parser.parse(rawText)

        val parsedFile = File(entity.localPath + ".parsed.txt")
        parsedFile.writeText(parsedText)

        val chunks = chunker.chunk(parsedText, ChunkConfig())
        val now = Instant.now()

        val chunkEntities = chunks.mapIndexed { index, text ->
            FileChunkEntity(
                id = UUID.randomUUID().toString(),
                fileId = entity.id,
                chunkIndex = index,
                text = text,
                tokenCount = estimateTokenCount(text)
            )
        }

        if (chunkEntities.isNotEmpty()) {
            fileChunkDao.insertAll(chunkEntities)
        }

        val updated = entity.copy(
            parsedTextPath = parsedFile.absolutePath,
            status = FileStatus.READY.name,
            updatedAt = now.toEpochMilli()
        )
        fileDao.update(updated)
        return updated.toDomain()
    }

    private fun sha256(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(data).joinToString("") { "%02x".format(it) }
    }

    private fun extensionFromMime(mime: String, fileName: String): String {
        val dotIndex = fileName.lastIndexOf('.')
        if (dotIndex >= 0 && dotIndex < fileName.length - 1) {
            return fileName.substring(dotIndex + 1).lowercase()
        }
        return mime.substringAfter('/', "bin")
    }

    private fun estimateTokenCount(text: String): Int {
        return (text.length / 4).coerceAtLeast(1)
    }
}
