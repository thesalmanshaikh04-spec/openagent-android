package com.tanvirts.turja.openagent.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

internal object PreferencesKeys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val ACTIVE_WORKSPACE_ID = stringPreferencesKey("active_workspace_id")
    val ACTIVE_PROVIDER_PROFILE_ID = stringPreferencesKey("active_provider_profile_id")
    val LAST_USED_MODEL = stringPreferencesKey("last_used_model")
    val LAST_USED_PROVIDER_TYPE = stringPreferencesKey("last_used_provider_type")
    val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
    val SEND_WITH_ENTER = booleanPreferencesKey("send_with_enter")
    val STREAM_RESPONSES = booleanPreferencesKey("stream_responses")
    val SHOW_TOKEN_COUNT = booleanPreferencesKey("show_token_count")
    val VERBOSE_TOOL_CALLS = booleanPreferencesKey("verbose_tool_calls")
    val AUTO_SAVE_VOICE_SESSIONS = booleanPreferencesKey("auto_save_voice_sessions")
    val MAX_RESEARCH_DEPTH = intPreferencesKey("max_research_depth")
    val DEFAULT_SEARCH_PROVIDER_ID = stringPreferencesKey("default_search_provider_id")
    val DEFAULT_STT_PROVIDER_ID = stringPreferencesKey("default_stt_provider_id")
    val DEFAULT_TTS_PROVIDER_ID = stringPreferencesKey("default_tts_provider_id")
    val DEFAULT_SAFE_SEARCH = stringPreferencesKey("default_safe_search")
    val LANGUAGE = stringPreferencesKey("language")
}
