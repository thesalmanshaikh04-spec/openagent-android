package com.tanvirts.turja.openagent.feature.voice

import kotlinx.serialization.Serializable

@Serializable
data object VoiceChatRoute

@Serializable
data class VoiceSessionRoute(val conversationId: String)
