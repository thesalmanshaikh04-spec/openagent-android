package com.tanvirts.turja.openagent.feature.workspace

import kotlinx.serialization.Serializable

@Serializable
data class WorkspaceDetailRoute(val workspaceId: String)

@Serializable
data class NoteEditorRoute(
    val workspaceId: String,
    val noteId: String = "",
)

@Serializable
data class DocumentViewerRoute(val fileId: String)
