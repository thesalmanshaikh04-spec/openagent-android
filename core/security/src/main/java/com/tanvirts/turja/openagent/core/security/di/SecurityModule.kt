package com.tanvirts.turja.openagent.core.security.di

import com.tanvirts.turja.openagent.core.security.crypto.AesGcmCryptoHelper
import com.tanvirts.turja.openagent.core.security.crypto.CryptoHelper
import com.tanvirts.turja.openagent.core.security.keystore.AndroidKeystoreManager
import com.tanvirts.turja.openagent.core.security.keystore.KeystoreManager
import com.tanvirts.turja.openagent.core.security.redaction.LogRedactor
import com.tanvirts.turja.openagent.core.security.redaction.RegexLogRedactor
import com.tanvirts.turja.openagent.core.security.repository.SecretRepository
import com.tanvirts.turja.openagent.core.security.repository.SecretRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {

    @Binds
    @Singleton
    abstract fun bindKeystoreManager(impl: AndroidKeystoreManager): KeystoreManager

    @Binds
    @Singleton
    abstract fun bindCryptoHelper(impl: AesGcmCryptoHelper): CryptoHelper

    @Binds
    @Singleton
    abstract fun bindSecretRepository(impl: SecretRepositoryImpl): SecretRepository

    @Binds
    @Singleton
    abstract fun bindLogRedactor(impl: RegexLogRedactor): LogRedactor
}
