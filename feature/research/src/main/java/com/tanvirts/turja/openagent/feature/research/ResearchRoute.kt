package com.tanvirts.turja.openagent.feature.research

import kotlinx.serialization.Serializable

@Serializable
data object ResearchListRoute

@Serializable
data class ResearchSessionRoute(val sessionId: String)

@Serializable
data class SourceViewerRoute(val sourceId: String)
