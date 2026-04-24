package com.tanvirts.turja.openagent.feature.files.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tanvirts.turja.openagent.feature.files.FileImportRoute
import com.tanvirts.turja.openagent.feature.files.FileImportScreen
import com.tanvirts.turja.openagent.feature.files.FileListRoute
import com.tanvirts.turja.openagent.feature.files.FileListScreen

fun NavGraphBuilder.filesGraph(
    onNavigateBack: () -> Unit,
    onNavigateToImport: () -> Unit,
) {
    composable<FileListRoute> {
        FileListScreen(
            onNavigateBack = onNavigateBack,
            onNavigateToImport = onNavigateToImport,
        )
    }

    composable<FileImportRoute> {
        FileImportScreen(
            onNavigateBack = onNavigateBack,
        )
    }
}

fun NavController.navigateToFileList() {
    navigate(FileListRoute)
}

fun NavController.navigateToFileImport(workspaceId: String = "default") {
    navigate(FileImportRoute(workspaceId = workspaceId))
}
