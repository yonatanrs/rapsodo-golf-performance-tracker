package com.yonatan.rapsodogolf.di

import com.yonatan.rapsodogolf.data.repository.GolfRepositoryImpl
import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindGolfRepository(repository: GolfRepositoryImpl): GolfRepository
}
