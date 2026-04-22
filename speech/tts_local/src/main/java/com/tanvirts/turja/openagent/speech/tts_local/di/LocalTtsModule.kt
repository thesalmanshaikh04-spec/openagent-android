package com.tanvirts.turja.openagent.speech.tts_local.di

import android.content.Context
import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.tts_local.AndroidTextToSpeechProvider
import com.tanvirts.turja.openagent.speech.tts_local.qualifier.LocalTts
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalTtsModule {

    @Provides
    @Singleton
    @LocalTts
    fun provideAndroidTtsProvider(
        @ApplicationContext context: Context
    ): TextToSpeechProvider = AndroidTextToSpeechProvider(context)
}
