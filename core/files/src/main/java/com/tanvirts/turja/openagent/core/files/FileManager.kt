package com.tanvirts.turja.openagent.core.files

import com.tanvirts.turja.openagent.core.common.model.FileChunk
import com.tanvirts.turja.openagent.core.common.model.FileItem
import kotlinx.coroutines.flow.Flow

interface FileManager {

    suspend fun importFile(
        workspaceId: String,
        fileName: String,
        content: ByteArray,
        mime: String
    ): FileItem

    suspend fun deleteFile(fileId: String)

    suspend fun getFile(fileId: String): FileItem?

    fun observeFile(fileId: String): Flow<FileItem?>

    suspend fun getFilesByWorkspace(workspaceId: String): List<FileItem>

    fun observeFilesByWorkspace(workspaceId: String): Flow<List<FileItem>>

    suspend fun getChunks(fileId: String): List<FileChunk>

    suspend fun reprocessFile(fileId: String): FileItem

    suspend fun getParsedText(fileId: String): String?

    suspend fun isSupported(mime: String): Boolean
}
