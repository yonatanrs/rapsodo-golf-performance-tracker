package com.yonatan.rapsodogolf.di

import android.content.Context
import androidx.room.Room
import com.yonatan.rapsodogolf.data.local.RapsodoGolfDatabase
import com.yonatan.rapsodogolf.data.local.dao.GolfDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RapsodoGolfDatabase =
        Room.databaseBuilder(
            context,
            RapsodoGolfDatabase::class.java,
            "rapsodo_golf.db"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideGolfDao(database: RapsodoGolfDatabase): GolfDao = database.golfDao()
}
