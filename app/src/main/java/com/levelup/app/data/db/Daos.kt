package com.levelup.app.data.db

import androidx.room.*
import com.levelup.app.data.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

// ─── Activity Log DAO ────────────────────────────────────────────────────────

@Dao
interface ActivityLogDao {
    @Insert
    suspend fun insert(log: ActivityLog): Long

    @Query("SELECT * FROM activity_logs ORDER BY loggedAt DESC")
    fun observeAll(): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs WHERE dateOnly = :date ORDER BY loggedAt DESC")
    fun observeByDate(date: LocalDate): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs WHERE dateOnly BETWEEN :from AND :to ORDER BY loggedAt DESC")
    fun observeRange(from: LocalDate, to: LocalDate): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs WHERE category = :category ORDER BY loggedAt DESC LIMIT :limit")
    suspend fun getByCategory(category: ActivityCategory, limit: Int = 50): List<ActivityLog>

    @Query("SELECT COUNT(*) FROM activity_logs WHERE dateOnly = :date")
    suspend fun countForDate(date: LocalDate): Int

    @Query("SELECT SUM(xpEarned) FROM activity_logs WHERE dateOnly = :date")
    suspend fun totalXpForDate(date: LocalDate): Int?

    @Query("SELECT DISTINCT dateOnly FROM activity_logs ORDER BY dateOnly DESC")
    suspend fun getActiveDates(): List<LocalDate>

    @Delete
    suspend fun delete(log: ActivityLog)
}

// ─── Character DAO ───────────────────────────────────────────────────────────

@Dao
interface CharacterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(character: Character)

    @Query("SELECT * FROM character WHERE id = 1")
    fun observe(): Flow<Character?>

    @Query("SELECT * FROM character WHERE id = 1")
    suspend fun get(): Character?
}

// ─── Challenge DAO ───────────────────────────────────────────────────────────

@Dao
interface ChallengeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(challenge: Challenge): Long

    @Update
    suspend fun update(challenge: Challenge)

    @Query("SELECT * FROM challenges ORDER BY type ASC, status ASC")
    fun observeAll(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE status = :status ORDER BY type ASC")
    fun observeByStatus(status: ChallengeStatus): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE status IN ('AVAILABLE','ACTIVE') ORDER BY type ASC")
    fun observeActive(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE id = :id")
    suspend fun getById(id: Long): Challenge?

    @Query("SELECT * FROM challenges WHERE status = 'ACTIVE'")
    suspend fun getActiveChallenges(): List<Challenge>

    @Delete
    suspend fun delete(challenge: Challenge)
}

// ─── Daily Stats DAO ─────────────────────────────────────────────────────────

@Dao
interface DailyStatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stat: DailyStat)

    @Query("SELECT * FROM daily_stats WHERE date BETWEEN :from AND :to ORDER BY date ASC")
    fun observeRange(from: LocalDate, to: LocalDate): Flow<List<DailyStat>>

    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<DailyStat>>

    @Query("SELECT * FROM daily_stats WHERE date = :date")
    suspend fun getForDate(date: LocalDate): DailyStat?

    @Query("SELECT COUNT(*) FROM daily_stats WHERE activitiesCompleted > 0")
    suspend fun countActiveDays(): Int
}
