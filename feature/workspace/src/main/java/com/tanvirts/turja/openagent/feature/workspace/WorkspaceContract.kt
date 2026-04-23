package com.tanvirts.turja.openagent.feature.workspace

data class WorkspaceDetailUiState(
    val workspaceId: String = "",
    val workspaceName: String = "",
    val workspaceDescription: String = "",
    val workspaceColor: Long = 0xFF6750A4,
    val workspaceIcon: String? = null,
    val files: List<FileItemUi> = emptyList(),
    val notes: List<NoteItemUi> = emptyList(),
    val activeTab: WorkspaceTab = WorkspaceTab.FILES,
    val searchQuery: String = "",
    val totalFileSize: Long = 0L,
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class FileItemUi(
    val id: String,
    val name: String,
    val mime: String,
    val size: Long,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
)

data class NoteItemUi(
    val id: String,
    val title: String,
    val body: String,
    val tags: String,
    val createdAt: Long,
    val updatedAt: Long,
)

data class NoteEditorUiState(
    val noteId: String = "",
    val workspaceId: String = "",
    val title: String = "",
    val body: String = "",
    val tags: String = "",
    val isSaving: Boolean = false,
    val isNewNote: Boolean = true,
    val isLoading: Boolean = true,
    val error: String? = null,
    val savedAt: Long? = null,
)

data class DocumentViewerUiState(
    val fileId: String = "",
    val fileName: String = "",
    val mime: String = "",
    val size: Long = 0L,
    val content: String = "",
    val chunks: List<DocumentChunkUi> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class DocumentChunkUi(
    val id: String,
    val index: Int,
    val text: String,
    val tokenCount: Int?,
    val pageNumber: Int?,
    val sectionTitle: String?,
)

enum class WorkspaceTab { FILES, NOTES }

sealed interface WorkspaceDetailEvent {
    data class Search(val query: String) : WorkspaceDetailEvent()
    data class TabSelected(val tab: WorkspaceTab) : WorkspaceDetailEvent()
    data class FileClicked(val fileId: String) : WorkspaceDetailEvent()
    data class DeleteFile(val fileId: String) : WorkspaceDetailEvent()
    data class NoteClicked(val noteId: String) : WorkspaceDetailEvent()
    data class DeleteNote(val noteId: String) : WorkspaceDetailEvent()
    data class CreateNote(val workspaceId: String) : WorkspaceDetailEvent()
    data object Refresh : WorkspaceDetailEvent()
    data object DismissError : WorkspaceDetailEvent()
}

sealed interface NoteEditorEvent {
    data class TitleChanged(val title: String) : NoteEditorEvent()
    data class BodyChanged(val body: String) : NoteEditorEvent()
    data class TagsChanged(val tags: String) : NoteEditorEvent()
    data object Save : NoteEditorEvent()
    data object GoBack : NoteEditorEvent()
    data object RetryLoad : NoteEditorEvent()
}

sealed interface DocumentViewerEvent {
    data object RetryLoad : DocumentViewerEvent()
    data object GoBack : DocumentViewerEvent()
}

sealed interface WorkspaceNavigationEvent {
    data class OpenFile(val fileId: String) : WorkspaceNavigationEvent()
    data class OpenNote(val workspaceId: String, val noteId: String) : WorkspaceNavigationEvent()
    data class CreateNote(val workspaceId: String) : WorkspaceNavigationEvent()
    data object NavigateBack : WorkspaceNavigationEvent()
}
