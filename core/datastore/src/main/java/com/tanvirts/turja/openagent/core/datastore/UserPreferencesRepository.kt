package com.tanvirts.turja.openagent.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

interface UserPreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun updateOnboardingCompleted(completed: Boolean)
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun setActiveWorkspaceId(id: String?)
    suspend fun setActiveProviderProfileId(id: String?)
    suspend fun setLastUsedModel(model: String?)
    suspend fun setLastUsedProviderType(type: String?)
    suspend fun setDynamicColorEnabled(enabled: Boolean)
    suspend fun setSendWithEnter(enabled: Boolean)
    suspend fun setStreamResponses(enabled: Boolean)
    suspend fun setShowTokenCount(enabled: Boolean)
    suspend fun setVerboseToolCalls(enabled: Boolean)
    suspend fun setAutoSaveVoiceSessions(enabled: Boolean)
    suspend fun setMaxResearchDepth(depth: Int)
    suspend fun setDefaultSearchProviderId(id: String?)
    suspend fun setDefaultSttProviderId(id: String?)
    suspend fun setDefaultTtsProviderId(id: String?)
    suspend fun setDefaultSafeSearch(level: String)
    suspend fun setLanguage(language: String)
    suspend fun clearAll()
}

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    override val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
            themeMode = prefs[PreferencesKeys.THEME_MODE]?.toThemeMode() ?: ThemeMode.SYSTEM,
            activeWorkspaceId = prefs[PreferencesKeys.ACTIVE_WORKSPACE_ID],
            activeProviderProfileId = prefs[PreferencesKeys.ACTIVE_PROVIDER_PROFILE_ID],
            lastUsedModel = prefs[PreferencesKeys.LAST_USED_MODEL],
            lastUsedProviderType = prefs[PreferencesKeys.LAST_USED_PROVIDER_TYPE],
            dynamicColorEnabled = prefs[PreferencesKeys.DYNAMIC_COLOR_ENABLED] ?: true,
            sendWithEnter = prefs[PreferencesKeys.SEND_WITH_ENTER] ?: false,
            streamResponses = prefs[PreferencesKeys.STREAM_RESPONSES] ?: true,
            showTokenCount = prefs[PreferencesKeys.SHOW_TOKEN_COUNT] ?: false,
            verboseToolCalls = prefs[PreferencesKeys.VERBOSE_TOOL_CALLS] ?: false,
            autoSaveVoiceSessions = prefs[PreferencesKeys.AUTO_SAVE_VOICE_SESSIONS] ?: true,
            maxResearchDepth = prefs[PreferencesKeys.MAX_RESEARCH_DEPTH] ?: 3,
            defaultSearchProviderId = prefs[PreferencesKeys.DEFAULT_SEARCH_PROVIDER_ID],
            defaultSttProviderId = prefs[PreferencesKeys.DEFAULT_STT_PROVIDER_ID],
            defaultTtsProviderId = prefs[PreferencesKeys.DEFAULT_TTS_PROVIDER_ID],
            defaultSafeSearch = prefs[PreferencesKeys.DEFAULT_SAFE_SEARCH] ?: "STRICT",
            language = prefs[PreferencesKeys.LANGUAGE] ?: "en"
        )
    }

    override suspend fun updateOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[PreferencesKeys.ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        dataStore.edit { it[PreferencesKeys.THEME_MODE] = mode.name }
    }

    override suspend fun setActiveWorkspaceId(id: String?) {
        dataStore.edit { prefs ->
            if (id != null) prefs[PreferencesKeys.ACTIVE_WORKSPACE_ID] = id
            else prefs.remove(PreferencesKeys.ACTIVE_WORKSPACE_ID)
        }
    }

    override suspend fun setActiveProviderProfileId(id: String?) {
        dataStore.edit { prefs ->
            if (id != null) prefs[PreferencesKeys.ACTIVE_PROVIDER_PROFILE_ID] = id
            else prefs.remove(PreferencesKeys.ACTIVE_PROVIDER_PROFILE_ID)
        }
    }

    override suspend fun setLastUsedModel(model: String?) {
        dataStore.edit { prefs ->
            if (model != null) prefs[PreferencesKeys.LAST_USED_MODEL] = model
            else prefs.remove(PreferencesKeys.LAST_USED_MODEL)
        }
    }

    override suspend fun setLastUsedProviderType(type: String?) {
        dataStore.edit { prefs ->
            if (type != null) prefs[PreferencesKeys.LAST_USED_PROVIDER_TYPE] = type
            else prefs.remove(PreferencesKeys.LAST_USED_PROVIDER_TYPE)
        }
    }

    override suspend fun setDynamicColorEnabled(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.DYNAMIC_COLOR_ENABLED] = enabled }
    }

    override suspend fun setSendWithEnter(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.SEND_WITH_ENTER] = enabled }
    }

    override suspend fun setStreamResponses(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.STREAM_RESPONSES] = enabled }
    }

    override suspend fun setShowTokenCount(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.SHOW_TOKEN_COUNT] = enabled }
    }

    override suspend fun setVerboseToolCalls(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.VERBOSE_TOOL_CALLS] = enabled }
    }

    override suspend fun setAutoSaveVoiceSessions(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.AUTO_SAVE_VOICE_SESSIONS] = enabled }
    }

    override suspend fun setMaxResearchDepth(depth: Int) {
        dataStore.edit { it[PreferencesKeys.MAX_RESEARCH_DEPTH] = depth.coerceIn(1, 10) }
    }

    override suspend fun setDefaultSearchProviderId(id: String?) {
        dataStore.edit { prefs ->
            if (id != null) prefs[PreferencesKeys.DEFAULT_SEARCH_PROVIDER_ID] = id
            else prefs.remove(PreferencesKeys.DEFAULT_SEARCH_PROVIDER_ID)
        }
    }

    override suspend fun setDefaultSttProviderId(id: String?) {
        dataStore.edit { prefs ->
            if (id != null) prefs[PreferencesKeys.DEFAULT_STT_PROVIDER_ID] = id
            else prefs.remove(PreferencesKeys.DEFAULT_STT_PROVIDER_ID)
        }
    }

    override suspend fun setDefaultTtsProviderId(id: String?) {
        dataStore.edit { prefs ->
            if (id != null) prefs[PreferencesKeys.DEFAULT_TTS_PROVIDER_ID] = id
            else prefs.remove(PreferencesKeys.DEFAULT_TTS_PROVIDER_ID)
        }
    }

    override suspend fun setDefaultSafeSearch(level: String) {
        dataStore.edit { it[PreferencesKeys.DEFAULT_SAFE_SEARCH] = level }
    }

    override suspend fun setLanguage(language: String) {
        dataStore.edit { it[PreferencesKeys.LANGUAGE] = language }
    }

    override suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}

private fun String.toThemeMode(): ThemeMode = try {
    ThemeMode.valueOf(this)
} catch (_: IllegalArgumentException) {
    ThemeMode.SYSTEM
}
