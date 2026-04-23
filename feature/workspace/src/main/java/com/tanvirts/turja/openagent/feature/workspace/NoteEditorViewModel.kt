package com.tanvirts.turja.openagent.feature.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
import com.tanvirts.turja.openagent.core.database.entity.NoteEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val noteId: String = savedStateHandle["noteId"] ?: ""
    private val workspaceId: String = savedStateHandle["workspaceId"] ?: ""

    private val _uiState = MutableStateFlow(NoteEditorUiState())
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<WorkspaceNavigationEvent>()
    val navigationEvents: SharedFlow<WorkspaceNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        if (noteId.isNotBlank()) {
            loadExistingNote()
        } else {
            _uiState.update {
                it.copy(
                    workspaceId = workspaceId,
                    isNewNote = true,
                    isLoading = false,
                )
            }
        }
    }

    private fun loadExistingNote() {
        viewModelScope.launch(dispatchers.io) {
            try {
                val note = noteDao.getById(noteId)
                if (note != null) {
                    _uiState.update {
                        it.copy(
                            noteId = note.id,
                            workspaceId = note.workspaceId,
                            title = note.title,
                            body = note.body,
                            tags = note.tags,
                            isNewNote = false,
                            isLoading = false,
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            workspaceId = workspaceId,
                            isNewNote = true,
                            isLoading = false,
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onEvent(event: NoteEditorEvent) {
        when (event) {
            is NoteEditorEvent.TitleChanged -> {
                _uiState.update { it.copy(title = event.title) }
            }
            is NoteEditorEvent.BodyChanged -> {
                _uiState.update { it.copy(body = event.body) }
            }
            is NoteEditorEvent.TagsChanged -> {
                _uiState.update { it.copy(tags = event.tags) }
            }
            NoteEditorEvent.Save -> saveNote()
            NoteEditorEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(WorkspaceNavigationEvent.NavigateBack) }
            }
            NoteEditorEvent.RetryLoad -> loadExistingNote()
        }
    }

    private fun saveNote() {
        val state = _uiState.value
        if (state.title.isBlank() && state.body.isBlank()) return

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val now = System.currentTimeMillis()
                if (state.isNewNote) {
                    val entity = NoteEntity(
                        id = UUID.randomUUID().toString(),
                        workspaceId = state.workspaceId,
                        title = state.title.ifBlank { "Untitled Note" },
                        body = state.body,
                        tags = state.tags.ifBlank { "[]" },
                        createdAt = now,
                        updatedAt = now,
                    )
                    noteDao.insert(entity)
                    _uiState.update { it.copy(noteId = entity.id, isNewNote = false) }
                } else {
                    val existing = noteDao.getById(state.noteId)
                    if (existing != null) {
                        noteDao.update(
                            existing.copy(
                                title = state.title.ifBlank { "Untitled Note" },
                                body = state.body,
                                tags = state.tags.ifBlank { "[]" },
                                updatedAt = now,
                            )
                        )
                    }
                }
                _uiState.update { it.copy(isSaving = false, savedAt = now) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }
}
