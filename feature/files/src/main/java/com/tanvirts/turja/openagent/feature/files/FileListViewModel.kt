package com.tanvirts.turja.openagent.feature.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.FileDao
import com.tanvirts.turja.openagent.core.database.dao.WorkspaceDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FileListViewModel @Inject constructor(
    private val fileDao: FileDao,
    private val workspaceDao: WorkspaceDao,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FileListUiState())
    val uiState: StateFlow<FileListUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<FileNavigationEvent>()
    val navigationEvents: SharedFlow<FileNavigationEvent> = _navigationEvents.asSharedFlow()

    private var observeJob: Job? = null

    init {
        loadFiles()
    }

    fun onEvent(event: FileListEvent) {
        when (event) {
            is FileListEvent.Search -> _uiState.update { it.copy(searchQuery = event.query) }
            is FileListEvent.DeleteFile -> deleteFile(event.fileId)
            FileListEvent.NavigateToImport -> viewModelScope.launch {
                _navigationEvents.emit(FileNavigationEvent.OpenImport)
            }
            FileListEvent.Refresh -> loadFiles()
            FileListEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadFiles() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                combine(
                    fileDao.observeAll(),
                    workspaceDao.observeActive(),
                ) { files, workspaces ->
                    val items = files
                        .sortedByDescending { it.updatedAt }
                        .map { entity ->
                            val ws = workspaces.find { it.id == entity.workspaceId }
                            FileListItem(
                                id = entity.id,
                                name = entity.name,
                                workspaceName = ws?.name,
                                mimeType = entity.mime,
                                size = entity.size,
                                chunkCount = 0,
                                importedAt = entity.createdAt,
                            )
                        }

                    _uiState.update { it.copy(
                        files = items,
                        isLoading = false,
                        error = null,
                    ) }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load files",
                ) }
            }
        }
    }

    private fun deleteFile(fileId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                fileDao.deleteById(fileId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete file") }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        observeJob?.cancel()
    }
}
