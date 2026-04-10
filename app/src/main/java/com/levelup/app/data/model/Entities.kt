package com.levelup.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

// ─── Activity Categories ────────────────────────────────────────────────────

enum class ActivityCategory(val displayName: String, val stat: CharacterStat) {
    WORKOUT("Workout", CharacterStat.STRENGTH),
    STUDY("Study", CharacterStat.INTELLIGENCE),
    MEDITATION("Meditation", CharacterStat.WISDOM),
    SLEEP("Sleep", CharacterStat.VITALITY),
    NUTRITION("Nutrition", CharacterStat.VITALITY),
    CREATIVITY("Creativity", CharacterStat.CHARISMA),
    SOCIAL("Social", CharacterStat.CHARISMA),
    PRODUCTIVITY("Productivity", CharacterStat.INTELLIGENCE),
    CUSTOM("Custom", CharacterStat.STRENGTH)
}

enum class CharacterStat(val displayName: String, val emoji: String) {
    STRENGTH("Strength", "💪"),
    INTELLIGENCE("Intelligence", "🧠"),
    WISDOM("Wisdom", "🧘"),
    VITALITY("Vitality", "❤️"),
    CHARISMA("Charisma", "✨")
}

enum class Difficulty(val xpMultiplier: Float, val displayName: String) {
    EASY(0.75f, "Easy"),
    MEDIUM(1.0f, "Medium"),
    HARD(1.5f, "Hard"),
    LEGENDARY(2.5f, "Legendary")
}

// ─── Activity Log ────────────────────────────────────────────────────────────

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: ActivityCategory,
    val difficulty: Difficulty,
    val durationMinutes: Int,          // 0 for non-timed tasks
    val xpEarned: Int,
    val statGained: CharacterStat,
    val notes: String = "",
    val loggedAt: LocalDateTime = LocalDateTime.now(),
    val dateOnly: LocalDate = LocalDate.now()   // for daily aggregation
)

// ─── Character ───────────────────────────────────────────────────────────────

@Entity(tableName = "character")
data class Character(
    @PrimaryKey val id: Int = 1,       // single row
    val name: String = "Hero",
    val title: String = "Novice",
    val totalXp: Int = 0,
    val level: Int = 1,
    val strengthXp: Int = 0,
    val intelligenceXp: Int = 0,
    val wisdomXp: Int = 0,
    val vitalityXp: Int = 0,
    val charismaXp: Int = 0,
    val streakDays: Int = 0,
    val lastActiveDate: LocalDate? = null,
    val streakShields: Int = 3
) {
    fun statXp(stat: CharacterStat) = when (stat) {
        CharacterStat.STRENGTH -> strengthXp
        CharacterStat.INTELLIGENCE -> intelligenceXp
        CharacterStat.WISDOM -> wisdomXp
        CharacterStat.VITALITY -> vitalityXp
        CharacterStat.CHARISMA -> charismaXp
    }

    fun statLevel(stat: CharacterStat): Int = xpToLevel(statXp(stat))

    companion object {
        // XP thresholds: level = floor(sqrt(totalXp / 100)) + 1
        fun xpToLevel(xp: Int): Int = (Math.sqrt(xp / 100.0) + 1).toInt().coerceAtLeast(1)
        fun xpForLevel(level: Int): Int = ((level - 1) * (level - 1)) * 100
        fun xpForNextLevel(level: Int): Int = xpForLevel(level + 1)
    }
}

// ─── Challenges (Missions) ───────────────────────────────────────────────────

enum class ChallengeStatus { AVAILABLE, ACTIVE, COMPLETED, FAILED, EXPIRED }
enum class ChallengeType   { DAILY, WEEKLY, BOSS, CUSTOM }

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val type: ChallengeType,
    val targetCategory: ActivityCategory?,        // null = any category counts
    val targetCount: Int,                         // e.g. "complete 5 workouts"
    val targetDurationMinutes: Int = 0,           // 0 = count-based, else duration sum
    val xpReward: Int,
    val statReward: CharacterStat,
    val status: ChallengeStatus = ChallengeStatus.AVAILABLE,
    val progressCount: Int = 0,
    val progressDuration: Int = 0,
    val acceptedAt: LocalDateTime? = null,
    val completedAt: LocalDateTime? = null,
    val expiresAt: LocalDateTime? = null,
    val isBossChallenge: Boolean = false,
    val bossHp: Int = 0,                         // HP lost per XP on boss fights
    val currentBossHp: Int = 0
)

// ─── Daily Stats Snapshot ───────────────────────────────────────────────────

@Entity(tableName = "daily_stats", primaryKeys = ["date"])
data class DailyStat(
    val date: LocalDate,
    val totalXp: Int = 0,
    val activitiesCompleted: Int = 0,
    val challengesCompleted: Int = 0,
    val strengthXp: Int = 0,
    val intelligenceXp: Int = 0,
    val wisdomXp: Int = 0,
    val vitalityXp: Int = 0,
    val charismaXp: Int = 0
)
