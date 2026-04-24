package com.tanvirts.turja.openagent.di

import com.tanvirts.turja.openagent.provider.api.LlmProviderFactory
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppProviderModule {

    @Binds
    @Singleton
    abstract fun bindLlmProviderFactory(impl: LlmProviderFactoryImpl): LlmProviderFactory

    @Binds
    @Singleton
    abstract fun bindSearchProvider(impl: DelegatingSearchProvider): SearchProvider

    @Binds
    @Singleton
    abstract fun bindSpeechToTextProvider(impl: DelegatingSttProvider): SpeechToTextProvider

    @Binds
    @Singleton
    abstract fun bindTextToSpeechProvider(impl: DelegatingTtsProvider): TextToSpeechProvider
}
