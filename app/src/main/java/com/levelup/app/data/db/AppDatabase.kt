package com.levelup.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.levelup.app.data.model.*

@Database(
    entities = [ActivityLog::class, Character::class, Challenge::class, DailyStat::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun characterDao(): CharacterDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun dailyStatDao(): DailyStatDao
}
