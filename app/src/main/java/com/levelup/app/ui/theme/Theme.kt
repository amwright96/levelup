package com.levelup.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── RPG Palette ───────────────────────────────────────────────────────────────
val GoldXp        = Color(0xFFFFD700)
val PurpleLevel   = Color(0xFF9C27B0)
val CrimsonBoss   = Color(0xFFD32F2F)
val EmeraldStreak = Color(0xFF00C853)
val NavyBg        = Color(0xFF0D1B2A)
val CardBg        = Color(0xFF1A2D40)
val StatBarBg     = Color(0xFF263547)

val StrengthColor    = Color(0xFFEF5350)
val IntelligenceColor = Color(0xFF42A5F5)
val WisdomColor      = Color(0xFF26C6DA)
val VitalityColor    = Color(0xFF66BB6A)
val CharismaColor    = Color(0xFFAB47BC)

private val DarkColorScheme = darkColorScheme(
    primary          = GoldXp,
    onPrimary        = Color(0xFF1A1A1A),
    primaryContainer = Color(0xFF3D2E00),
    secondary        = PurpleLevel,
    onSecondary      = Color.White,
    background       = NavyBg,
    surface          = CardBg,
    onBackground     = Color(0xFFE8F0FE),
    onSurface        = Color(0xFFE8F0FE),
    error            = CrimsonBoss,
    tertiary         = EmeraldStreak
)

@Composable
fun LevelUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = Typography(),
        content     = content
    )
}
