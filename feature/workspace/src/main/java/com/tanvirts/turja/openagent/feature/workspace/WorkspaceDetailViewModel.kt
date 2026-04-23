package com.tanvirts.turja.openagent.feature.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.FileDao
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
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
class WorkspaceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val workspaceDao: WorkspaceDao,
    private val fileDao: FileDao,
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val workspaceId: String = savedStateHandle["workspaceId"] ?: ""

    private val _uiState = MutableStateFlow(WorkspaceDetailUiState())
    val uiState: StateFlow<WorkspaceDetailUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<WorkspaceNavigationEvent>()
    val navigationEvents: SharedFlow<WorkspaceNavigationEvent> = _navigationEvents.asSharedFlow()

    private var searchQuery = ""
    private var observerJob: Job? = null
    private var sizeJob: Job? = null

    init {
        startObserving()
    }

    private fun startObserving() {
        observerJob?.cancel()
        sizeJob?.cancel()

        observerJob = viewModelScope.launch(dispatchers.io) {
            try {
                combine(
                    workspaceDao.observeById(workspaceId),
                    fileDao.observeByWorkspace(workspaceId),
                    noteDao.observeByWorkspace(workspaceId),
                ) { workspace, files, notes ->
                    val filteredFiles = if (searchQuery.isBlank()) files else {
                        files.filter { it.name.contains(searchQuery, ignoreCase = true) }
                    }
                    val filteredNotes = if (searchQuery.isBlank()) notes else {
                        notes.filter {
                            it.title.contains(searchQuery, ignoreCase = true) ||
                                it.body.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    _uiState.update { current ->
                        current.copy(
                            workspaceId = workspaceId,
                            workspaceName = workspace?.name ?: "",
                            workspaceDescription = workspace?.description ?: "",
                            workspaceColor = workspace?.color ?: 0xFF6750A4,
                            workspaceIcon = workspace?.icon,
                            files = filteredFiles.map { file ->
                                FileItemUi(
                                    id = file.id,
                                    name = file.name,
                                    mime = file.mime,
                                    size = file.size,
                                    status = file.status,
                                    createdAt = file.createdAt,
                                    updatedAt = file.updatedAt,
                                )
                            },
                            notes = filteredNotes.map { note ->
                                NoteItemUi(
                                    id = note.id,
                                    title = note.title,
                                    body = note.body,
                                    tags = note.tags,
                                    createdAt = note.createdAt,
                                    updatedAt = note.updatedAt,
                                )
                            },
                            isLoading = false,
                            error = null,
                        )
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }

        sizeJob = viewModelScope.launch(dispatchers.io) {
            fileDao.totalSizeByWorkspace(workspaceId)?.let { total ->
                _uiState.update { it.copy(totalFileSize = total) }
            }
        }
    }

    fun onEvent(event: WorkspaceDetailEvent) {
        when (event) {
            is WorkspaceDetailEvent.Search -> {
                searchQuery = event.query
                _uiState.update { it.copy(searchQuery = event.query) }
            }
            is WorkspaceDetailEvent.TabSelected -> {
                _uiState.update { it.copy(activeTab = event.tab) }
            }
            is WorkspaceDetailEvent.FileClicked -> {
                viewModelScope.launch {
                    _navigationEvents.emit(WorkspaceNavigationEvent.OpenFile(event.fileId))
                }
            }
            is WorkspaceDetailEvent.DeleteFile -> {
                viewModelScope.launch(dispatchers.io) {
                    fileDao.deleteById(event.fileId)
                }
            }
            is WorkspaceDetailEvent.NoteClicked -> {
                viewModelScope.launch {
                    _navigationEvents.emit(
                        WorkspaceNavigationEvent.OpenNote(workspaceId, event.noteId)
                    )
                }
            }
            is WorkspaceDetailEvent.DeleteNote -> {
                viewModelScope.launch(dispatchers.io) {
                    noteDao.deleteById(event.noteId)
                }
            }
            is WorkspaceDetailEvent.CreateNote -> {
                viewModelScope.launch {
                    _navigationEvents.emit(
                        WorkspaceNavigationEvent.CreateNote(event.workspaceId)
                    )
                }
            }
            WorkspaceDetailEvent.Refresh -> {
                _uiState.update { it.copy(isLoading = true, error = null) }
                startObserving()
            }
            WorkspaceDetailEvent.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        observerJob?.cancel()
        sizeJob?.cancel()
    }
}
