package com.levelup.app.util

import com.levelup.app.data.model.*

/**
 * Central XP calculation rules.
 * All XP awards go through here so tweaking numbers is easy.
 */
object XpEngine {

    // Base XP per activity category (per occurrence)
    private val BASE_XP = mapOf(
        ActivityCategory.WORKOUT     to 60,
        ActivityCategory.STUDY       to 50,
        ActivityCategory.MEDITATION  to 40,
        ActivityCategory.SLEEP       to 30,
        ActivityCategory.NUTRITION   to 25,
        ActivityCategory.CREATIVITY  to 45,
        ActivityCategory.SOCIAL      to 35,
        ActivityCategory.PRODUCTIVITY to 55,
        ActivityCategory.CUSTOM      to 40
    )

    // Bonus XP per 10 minutes of duration
    private const val XP_PER_10_MIN = 10

    fun calculate(category: ActivityCategory, difficulty: Difficulty, durationMinutes: Int): Int {
        val base = BASE_XP[category] ?: 40
        val durationBonus = (durationMinutes / 10) * XP_PER_10_MIN
        return ((base + durationBonus) * difficulty.xpMultiplier).toInt()
    }

    /** Titles based on overall level */
    fun titleForLevel(level: Int) = when {
        level >= 50 -> "Legendary"
        level >= 40 -> "Champion"
        level >= 30 -> "Veteran"
        level >= 20 -> "Adept"
        level >= 15 -> "Journeyman"
        level >= 10 -> "Apprentice"
        level >= 5  -> "Initiate"
        else        -> "Novice"
    }

    /** XP needed to go from level N to N+1 */
    fun xpNeededForNextLevel(currentLevel: Int): Int =
        Character.xpForNextLevel(currentLevel) - Character.xpForLevel(currentLevel)

    /** Progress 0..1 through current level */
    fun levelProgress(totalXp: Int, level: Int): Float {
        val floor = Character.xpForLevel(level)
        val ceil  = Character.xpForNextLevel(level)
        if (ceil == floor) return 1f
        return ((totalXp - floor).toFloat() / (ceil - floor)).coerceIn(0f, 1f)
    }
}
