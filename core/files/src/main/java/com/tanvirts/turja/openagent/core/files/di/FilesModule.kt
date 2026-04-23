package com.tanvirts.turja.openagent.core.files.di

import com.tanvirts.turja.openagent.core.files.FileManager
import com.tanvirts.turja.openagent.core.files.FileManagerImpl
import com.tanvirts.turja.openagent.core.files.parser.FileParser
import com.tanvirts.turja.openagent.core.files.parser.HtmlFileParser
import com.tanvirts.turja.openagent.core.files.parser.MarkdownFileParser
import com.tanvirts.turja.openagent.core.files.parser.PlainTextParser
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FilesModule {

    @Binds
    @Singleton
    abstract fun bindFileManager(impl: FileManagerImpl): FileManager

    companion object {
        @IntoSet
        @dagger.Provides
        fun providePlainTextParser(): FileParser = PlainTextParser()

        @IntoSet
        @dagger.Provides
        fun provideHtmlFileParser(): FileParser = HtmlFileParser()

        @IntoSet
        @dagger.Provides
        fun provideMarkdownFileParser(): FileParser = MarkdownFileParser()
    }
}
