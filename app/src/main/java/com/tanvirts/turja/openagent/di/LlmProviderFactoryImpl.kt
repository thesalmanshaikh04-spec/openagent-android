package com.tanvirts.turja.openagent.di

import android.util.Log
import com.tanvirts.turja.openagent.core.common.result.AppResult
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import com.tanvirts.turja.openagent.core.database.entity.ProviderProfileEntity
import com.tanvirts.turja.openagent.core.security.repository.SecretRepository
import com.tanvirts.turja.openagent.provider.api.LlmProvider
import com.tanvirts.turja.openagent.provider.api.LlmProviderFactory
import com.tanvirts.turja.openagent.provider.anthropic.AnthropicLlmProvider
import com.tanvirts.turja.openagent.provider.custom.CustomLlmProvider
import com.tanvirts.turja.openagent.provider.custom.config.CustomProviderConfig
import com.tanvirts.turja.openagent.provider.gemini.GeminiLlmProvider
import com.tanvirts.turja.openagent.provider.ollama.OllamaLlmProvider
import com.tanvirts.turja.openagent.provider.openai.OpenAiLlmProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LlmProviderFactoryImpl @Inject constructor(
    private val openAiProvider: OpenAiLlmProvider,
    private val anthropicProvider: AnthropicLlmProvider,
    private val geminiProvider: GeminiLlmProvider,
    private val ollamaProvider: OllamaLlmProvider,
    private val customProvider: CustomLlmProvider,
    private val customConfig: CustomProviderConfig,
    private val secretRepository: SecretRepository,
    preferencesRepository: UserPreferencesRepository,
    providerProfileDao: ProviderProfileDao,
) : LlmProviderFactory {

    private val cachedProfile: StateFlow<ProviderProfileEntity?> = combine(
        preferencesRepository.userPreferences,
        providerProfileDao.observeAll(),
    ) { prefs, profiles ->
        val activeId = prefs.activeProviderProfileId
        if (activeId != null) {
            profiles.find { it.id == activeId }
        } else {
            null
        }
    }.stateIn(
        CoroutineScope(SupervisorJob() + Dispatchers.IO),
        SharingStarted.Eagerly,
        null,
    )

    override fun getActiveProvider(): LlmProvider? {
        val profile = cachedProfile.value ?: return null
        return when (profile.providerType) {
            "OPENAI" -> openAiProvider
            "ANTHROPIC" -> anthropicProvider
            "GEMINI" -> geminiProvider
            "OLLAMA" -> ollamaProvider
            "CUSTOM_REST" -> {
                customConfig.baseUrl = profile.baseUrl
                customConfig.apiKey = decryptApiKey(profile.id)
                customProvider
            }
            else -> null
        }
    }

    private fun decryptApiKey(profileId: String): String {
        return try {
            runBlocking {
                val result = secretRepository.retrieveByAlias(profileId, "api_key")
                when (result) {
                    is AppResult.Success -> {
                        Log.d("LlmProviderFactory", "API key decrypted for profile $profileId")
                        result.data.decryptedValue
                    }
                    is AppResult.Error -> {
                        Log.w("LlmProviderFactory", "Failed to decrypt API key: ${result.error.getDisplayMessage()}")
                        ""
                    }
                    is AppResult.Loading -> {
                        Log.w("LlmProviderFactory", "API key retrieval returned Loading state")
                        ""
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("LlmProviderFactory", "Error decrypting API key", e)
            ""
        }
    }
}
