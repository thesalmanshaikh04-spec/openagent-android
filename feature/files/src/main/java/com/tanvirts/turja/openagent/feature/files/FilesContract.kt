package com.tanvirts.turja.openagent.feature.files

data class FileListUiState(
    val files: List<FileListItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class FileListItem(
    val id: String,
    val name: String,
    val workspaceName: String?,
    val mimeType: String,
    val size: Long,
    val chunkCount: Int,
    val importedAt: Long,
)

data class FileImportUiState(
    val workspaceId: String = "default",
    val isImporting: Boolean = false,
    val importedCount: Int = 0,
    val error: String? = null,
    val isComplete: Boolean = false,
)

sealed interface FileListEvent {
    data class Search(val query: String) : FileListEvent
    data class DeleteFile(val fileId: String) : FileListEvent
    data object NavigateToImport : FileListEvent
    data object Refresh : FileListEvent
    data object DismissError : FileListEvent
}

sealed interface FileImportEvent {
    data class ImportFile(val fileName: String, val content: ByteArray, val mime: String) : FileImportEvent
    data object DismissError : FileImportEvent
}

sealed interface FileNavigationEvent {
    data object OpenImport : FileNavigationEvent
    data object NavigateBack : FileNavigationEvent
}
