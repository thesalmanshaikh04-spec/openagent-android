package com.tanvirts.turja.openagent.core.datastore

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val activeWorkspaceId: String? = null,
    val activeProviderProfileId: String? = null,
    val lastUsedModel: String? = null,
    val lastUsedProviderType: String? = null,
    val dynamicColorEnabled: Boolean = true,
    val sendWithEnter: Boolean = false,
    val streamResponses: Boolean = true,
    val showTokenCount: Boolean = false,
    val verboseToolCalls: Boolean = false,
    val autoSaveVoiceSessions: Boolean = true,
    val maxResearchDepth: Int = 3,
    val defaultSearchProviderId: String? = null,
    val defaultSttProviderId: String? = null,
    val defaultTtsProviderId: String? = null,
    val language: String = "en"
)
