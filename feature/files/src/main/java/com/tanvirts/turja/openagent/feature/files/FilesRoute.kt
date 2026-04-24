package com.tanvirts.turja.openagent.feature.files

import kotlinx.serialization.Serializable

@Serializable
data object FileListRoute

@Serializable
data class FileImportRoute(val workspaceId: String = "default")
