package com.tanvirts.turja.openagent.feature.workspace.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.workspace.DocumentViewerRoute
import com.tanvirts.turja.openagent.feature.workspace.DocumentViewerScreen
import com.tanvirts.turja.openagent.feature.workspace.NoteEditorRoute
import com.tanvirts.turja.openagent.feature.workspace.NoteEditorScreen
import com.tanvirts.turja.openagent.feature.workspace.WorkspaceDetailRoute
import com.tanvirts.turja.openagent.feature.workspace.WorkspaceDetailScreen

fun NavGraphBuilder.workspaceGraph(
    onNavigateBack: () -> Unit,
    onNavigateToFile: (String) -> Unit,
    onNavigateToNote: (String, String) -> Unit,
    onNavigateToCreateNote: (String) -> Unit,
) {
    composable<WorkspaceDetailRoute> {
        WorkspaceDetailScreen(
            onNavigateBack = onNavigateBack,
            onNavigateToFile = onNavigateToFile,
            onNavigateToNote = onNavigateToNote,
            onNavigateToCreateNote = onNavigateToCreateNote,
        )
    }

    composable<NoteEditorRoute> {
        NoteEditorScreen(
            onNavigateBack = onNavigateBack,
        )
    }

    composable<DocumentViewerRoute> {
        DocumentViewerScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToWorkspace(workspaceId: String) {
    navigate(WorkspaceDetailRoute(workspaceId = workspaceId))
}

fun NavController.navigateToNoteEditor(workspaceId: String, noteId: String = "") {
    navigate(NoteEditorRoute(workspaceId = workspaceId, noteId = noteId))
}

fun NavController.navigateToDocumentViewer(fileId: String) {
    navigate(DocumentViewerRoute(fileId = fileId))
}
