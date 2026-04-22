package com.tanvirts.turja.openagent.speech.local.di

import android.content.Context
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.local.AndroidSpeechToTextProvider
import com.tanvirts.turja.openagent.speech.local.qualifier.LocalStt
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalSttModule {

    @Provides
    @Singleton
    @LocalStt
    fun provideAndroidSttProvider(
        @ApplicationContext context: Context
    ): SpeechToTextProvider = AndroidSpeechToTextProvider(context)
}
