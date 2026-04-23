package com.tanvirts.turja.openagent.feature.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.FileChunkDao
import com.tanvirts.turja.openagent.core.database.dao.FileDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DocumentViewerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val fileDao: FileDao,
    private val fileChunkDao: FileChunkDao,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val fileId: String = savedStateHandle["fileId"] ?: ""

    private val _uiState = MutableStateFlow(DocumentViewerUiState())
    val uiState: StateFlow<DocumentViewerUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<WorkspaceNavigationEvent>()
    val navigationEvents: SharedFlow<WorkspaceNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        loadDocument()
    }

    private fun loadDocument() {
        viewModelScope.launch(dispatchers.io) {
            try {
                val file = fileDao.getById(fileId)
                if (file == null) {
                    _uiState.update { it.copy(isLoading = false, error = "File not found") }
                    return@launch
                }

                val chunks = fileChunkDao.getByFile(fileId)

                val fullContent = chunks.sortedBy { it.chunkIndex }
                    .joinToString("\n\n") { it.text }

                _uiState.update {
                    it.copy(
                        fileId = file.id,
                        fileName = file.name,
                        mime = file.mime,
                        size = file.size,
                        content = fullContent,
                        chunks = chunks.map { chunk ->
                            DocumentChunkUi(
                                id = chunk.id,
                                index = chunk.chunkIndex,
                                text = chunk.text,
                                tokenCount = chunk.tokenCount,
                                pageNumber = chunk.pageNumber,
                                sectionTitle = chunk.sectionTitle,
                            )
                        },
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onEvent(event: DocumentViewerEvent) {
        when (event) {
            DocumentViewerEvent.RetryLoad -> {
                _uiState.update { it.copy(isLoading = true, error = null) }
                loadDocument()
            }
            DocumentViewerEvent.GoBack -> {
                viewModelScope.launch { _navigationEvents.emit(WorkspaceNavigationEvent.NavigateBack) }
            }
        }
    }
}
