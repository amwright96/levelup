package com.levelup.app.data.repository

import com.levelup.app.data.db.*
import com.levelup.app.data.model.*
import com.levelup.app.util.XpEngine
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val activityDao: ActivityLogDao,
    private val characterDao: CharacterDao,
    private val challengeDao: ChallengeDao,
    private val dailyStatDao: DailyStatDao
) {

    // ── Observations ──────────────────────────────────────────────────────────

    fun observeCharacter(): Flow<Character?> = characterDao.observe()
    fun observeRecentLogs(): Flow<List<ActivityLog>> = activityDao.observeAll()
    fun observeActiveChallenges(): Flow<List<Challenge>> = challengeDao.observeActive()
    fun observeAllChallenges(): Flow<List<Challenge>> = challengeDao.observeAll()
    fun observeRecentStats(days: Int = 30): Flow<List<DailyStat>> = dailyStatDao.observeRecent(days)
    fun observeStatRange(from: LocalDate, to: LocalDate): Flow<List<DailyStat>> =
        dailyStatDao.observeRange(from, to)
    fun observeLogsRange(from: LocalDate, to: LocalDate): Flow<List<ActivityLog>> =
        activityDao.observeRange(from, to)

    // ── Log an Activity ───────────────────────────────────────────────────────

    suspend fun logActivity(
        title: String,
        category: ActivityCategory,
        difficulty: Difficulty,
        durationMinutes: Int,
        notes: String = ""
    ): LogResult {
        val xp = XpEngine.calculate(category, difficulty, durationMinutes)
        val stat = category.stat

        val log = ActivityLog(
            title = title,
            category = category,
            difficulty = difficulty,
            durationMinutes = durationMinutes,
            xpEarned = xp,
            statGained = stat,
            notes = notes
        )
        activityDao.insert(log)

        // Update character
        val char = characterDao.get() ?: Character()
        val updatedChar = applyXpToCharacter(char, xp, stat)
        characterDao.upsert(updatedChar)

        // Update daily stats
        updateDailyStats(xp, stat, challengeCompleted = false)

        // Check challenges
        val completedChallenges = tickChallenges(category, durationMinutes, xp)

        val leveledUp = updatedChar.level > char.level
        return LogResult(xpEarned = xp, leveledUp = leveledUp, newLevel = updatedChar.level,
            completedChallenges = completedChallenges)
    }

    private fun applyXpToCharacter(char: Character, xp: Int, stat: CharacterStat): Character {
        val newTotal = char.totalXp + xp
        val newLevel = Character.xpToLevel(newTotal)
        val title    = XpEngine.titleForLevel(newLevel)

        // Update streak
        val today = LocalDate.now()
        val newStreak = when (char.lastActiveDate) {
            today            -> char.streakDays                 // already logged today
            today.minusDays(1) -> char.streakDays + 1           // consecutive day
            else -> if (char.streakShields > 0 &&
                char.lastActiveDate == today.minusDays(2)) 1    // shield used
            else 1                                              // reset
        }
        val shieldsUsed = char.lastActiveDate == today.minusDays(2) &&
                char.streakShields > 0 && newStreak > 0
        val newShields = if (shieldsUsed) char.streakShields - 1 else char.streakShields

        return char.copy(
            totalXp = newTotal,
            level   = newLevel,
            title   = title,
            lastActiveDate = today,
            streakDays = newStreak,
            streakShields = newShields,
            strengthXp     = if (stat == CharacterStat.STRENGTH)     char.strengthXp + xp else char.strengthXp,
            intelligenceXp = if (stat == CharacterStat.INTELLIGENCE) char.intelligenceXp + xp else char.intelligenceXp,
            wisdomXp       = if (stat == CharacterStat.WISDOM)       char.wisdomXp + xp else char.wisdomXp,
            vitalityXp     = if (stat == CharacterStat.VITALITY)     char.vitalityXp + xp else char.vitalityXp,
            charismaXp     = if (stat == CharacterStat.CHARISMA)     char.charismaXp + xp else char.charismaXp
        )
    }

    private suspend fun updateDailyStats(xp: Int, stat: CharacterStat, challengeCompleted: Boolean) {
        val today   = LocalDate.now()
        val current = dailyStatDao.getForDate(today) ?: DailyStat(today)
        dailyStatDao.upsert(
            current.copy(
                totalXp = current.totalXp + xp,
                activitiesCompleted = current.activitiesCompleted + 1,
                challengesCompleted = current.challengesCompleted + if (challengeCompleted) 1 else 0,
                strengthXp     = if (stat == CharacterStat.STRENGTH)     current.strengthXp + xp else current.strengthXp,
                intelligenceXp = if (stat == CharacterStat.INTELLIGENCE) current.intelligenceXp + xp else current.intelligenceXp,
                wisdomXp       = if (stat == CharacterStat.WISDOM)       current.wisdomXp + xp else current.wisdomXp,
                vitalityXp     = if (stat == CharacterStat.VITALITY)     current.vitalityXp + xp else current.vitalityXp,
                charismaXp     = if (stat == CharacterStat.CHARISMA)     current.charismaXp + xp else current.charismaXp
            )
        )
    }

    // ── Challenges ────────────────────────────────────────────────────────────

    suspend fun acceptChallenge(challengeId: Long) {
        val c = challengeDao.getById(challengeId) ?: return
        challengeDao.update(c.copy(
            status = ChallengeStatus.ACTIVE,
            acceptedAt = LocalDateTime.now()
        ))
    }

    private suspend fun tickChallenges(
        category: ActivityCategory,
        duration: Int,
        xp: Int
    ): List<Challenge> {
        val active = challengeDao.getActiveChallenges()
        val completed = mutableListOf<Challenge>()

        active.forEach { challenge ->
            val relevant = challenge.targetCategory == null || challenge.targetCategory == category
            if (!relevant) return@forEach

            val newCount    = challenge.progressCount + 1
            val newDuration = challenge.progressDuration + duration
            val bossHpLost  = if (challenge.isBossChallenge) xp else 0
            val newBossHp   = (challenge.currentBossHp - bossHpLost).coerceAtLeast(0)

            val isDone = when {
                challenge.isBossChallenge          -> newBossHp <= 0
                challenge.targetDurationMinutes > 0 -> newDuration >= challenge.targetDurationMinutes
                else                               -> newCount >= challenge.targetCount
            }

            val updated = challenge.copy(
                progressCount    = newCount,
                progressDuration = newDuration,
                currentBossHp    = newBossHp,
                status           = if (isDone) ChallengeStatus.COMPLETED else ChallengeStatus.ACTIVE,
                completedAt      = if (isDone) LocalDateTime.now() else null
            )
            challengeDao.update(updated)

            if (isDone) {
                // Award challenge XP to character
                val char = characterDao.get() ?: Character()
                characterDao.upsert(applyXpToCharacter(char, challenge.xpReward, challenge.statReward))
                updateDailyStats(challenge.xpReward, challenge.statReward, challengeCompleted = true)
                completed += updated
            }
        }
        return completed
    }

    suspend fun addChallenge(challenge: Challenge) = challengeDao.insert(challenge)
    suspend fun deleteChallenge(challenge: Challenge) = challengeDao.delete(challenge)

    // ── Seed Default Challenges ───────────────────────────────────────────────

    suspend fun seedDefaultChallenges() {
        val defaults = listOf(
            Challenge(title = "Morning Warrior", description = "Complete 3 workouts this week",
                type = ChallengeType.WEEKLY, targetCategory = ActivityCategory.WORKOUT,
                targetCount = 3, xpReward = 300, statReward = CharacterStat.STRENGTH,
                expiresAt = LocalDateTime.now().plusDays(7)),

            Challenge(title = "Brain Gains", description = "Study for 2 hours total",
                type = ChallengeType.WEEKLY, targetCategory = ActivityCategory.STUDY,
                targetDurationMinutes = 120, targetCount = 0, xpReward = 250,
                statReward = CharacterStat.INTELLIGENCE,
                expiresAt = LocalDateTime.now().plusDays(7)),

            Challenge(title = "Daily Grind", description = "Log 3 activities today",
                type = ChallengeType.DAILY, targetCategory = null,
                targetCount = 3, xpReward = 150, statReward = CharacterStat.VITALITY,
                expiresAt = LocalDateTime.now().plusDays(1)),

            Challenge(title = "⚔️ BOSS: The Iron Titan",
                description = "Defeat the Iron Titan by completing enough activities! Each XP point deals 1 damage.",
                type = ChallengeType.BOSS, targetCategory = null,
                targetCount = 0, xpReward = 1000, statReward = CharacterStat.STRENGTH,
                isBossChallenge = true, bossHp = 500, currentBossHp = 500,
                expiresAt = LocalDateTime.now().plusDays(14))
        )
        defaults.forEach { challengeDao.insert(it) }
    }

    // ── Init character if not exists ──────────────────────────────────────────

    suspend fun initIfNeeded() {
        if (characterDao.get() == null) {
            characterDao.upsert(Character())
            seedDefaultChallenges()
        }
    }

    suspend fun updateCharacterName(name: String) {
        val char = characterDao.get() ?: Character()
        characterDao.upsert(char.copy(name = name))
    }
}

data class LogResult(
    val xpEarned: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val completedChallenges: List<Challenge>
)
