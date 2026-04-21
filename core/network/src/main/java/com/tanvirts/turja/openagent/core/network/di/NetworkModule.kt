package com.tanvirts.turja.openagent.core.network.di

import com.tanvirts.turja.openagent.core.network.client.DefaultHttpClientFactory
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.connectivity.ConnectivityManagerNetworkMonitor
import com.tanvirts.turja.openagent.core.network.connectivity.NetworkMonitor
import com.tanvirts.turja.openagent.core.network.retrofit.DefaultRetrofitFactory
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindHttpClientFactory(impl: DefaultHttpClientFactory): HttpClientFactory

    @Binds
    @Singleton
    abstract fun bindRetrofitFactory(impl: DefaultRetrofitFactory): RetrofitFactory
}
