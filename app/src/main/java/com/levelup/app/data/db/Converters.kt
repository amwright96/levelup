package com.levelup.app.data.db

import androidx.room.TypeConverter
import com.levelup.app.data.model.*
import java.time.LocalDate
import java.time.LocalDateTime

class Converters {
    @TypeConverter fun fromLocalDate(v: LocalDate?): String? = v?.toString()
    @TypeConverter fun toLocalDate(v: String?): LocalDate? = v?.let { LocalDate.parse(it) }

    @TypeConverter fun fromLocalDateTime(v: LocalDateTime?): String? = v?.toString()
    @TypeConverter fun toLocalDateTime(v: String?): LocalDateTime? = v?.let { LocalDateTime.parse(it) }

    @TypeConverter fun fromCategory(v: ActivityCategory): String = v.name
    @TypeConverter fun toCategory(v: String): ActivityCategory = ActivityCategory.valueOf(v)

    @TypeConverter fun fromStat(v: CharacterStat): String = v.name
    @TypeConverter fun toStat(v: String): CharacterStat = CharacterStat.valueOf(v)

    @TypeConverter fun fromDifficulty(v: Difficulty): String = v.name
    @TypeConverter fun toDifficulty(v: String): Difficulty = Difficulty.valueOf(v)

    @TypeConverter fun fromChallengeStatus(v: ChallengeStatus): String = v.name
    @TypeConverter fun toChallengeStatus(v: String): ChallengeStatus = ChallengeStatus.valueOf(v)

    @TypeConverter fun fromChallengeType(v: ChallengeType): String = v.name
    @TypeConverter fun toChallengeType(v: String): ChallengeType = ChallengeType.valueOf(v)

    @TypeConverter fun fromNullableCategory(v: ActivityCategory?): String? = v?.name
    @TypeConverter fun toNullableCategory(v: String?): ActivityCategory? = v?.let { ActivityCategory.valueOf(it) }
}
