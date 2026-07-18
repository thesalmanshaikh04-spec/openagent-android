package com.tanvirts.turja.openagent.core.datastore

/**
 * User-level preferences, persisted via DataStore.
 *
 * Note: enum-typed prefs are stored as their `name` String and converted
 * at the use site, to avoid layering this core module on top of feature
 * modules. For example `defaultSafeSearch` is a String ("STRICT" /
 * "MODERATE" / "OFF") that the consumer maps to the actual SafeSearch enum.
 */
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
    val defaultSafeSearch: String = "STRICT",
    val language: String = "en"
)
