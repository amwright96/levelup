package com.levelup.app.di

import android.content.Context
import androidx.room.Room
import com.levelup.app.data.db.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "levelup.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideActivityLogDao(db: AppDatabase) = db.activityLogDao()
    @Provides fun provideCharacterDao(db: AppDatabase)   = db.characterDao()
    @Provides fun provideChallengeDao(db: AppDatabase)   = db.challengeDao()
    @Provides fun provideDailyStatDao(db: AppDatabase)   = db.dailyStatDao()
}
