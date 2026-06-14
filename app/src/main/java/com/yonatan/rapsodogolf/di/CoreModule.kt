package com.yonatan.rapsodogolf.di

import com.yonatan.rapsodogolf.core.DefaultDispatcherProvider
import com.yonatan.rapsodogolf.core.DispatcherProvider
import com.yonatan.rapsodogolf.core.network.ConnectivityNetworkMonitor
import com.yonatan.rapsodogolf.core.network.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {
    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(
        provider: DefaultDispatcherProvider
    ): DispatcherProvider

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        monitor: ConnectivityNetworkMonitor
    ): NetworkMonitor
}
