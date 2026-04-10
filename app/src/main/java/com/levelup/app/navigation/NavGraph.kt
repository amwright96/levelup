package com.levelup.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home       : Screen("home",       "Home",       Icons.Default.Home)
    object Character  : Screen("character",  "Character",  Icons.Default.Person)
    object Challenges : Screen("challenges", "Missions",   Icons.Default.Star)
    object Stats      : Screen("stats",      "Progress",   Icons.Default.BarChart)
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Character,
    Screen.Challenges,
    Screen.Stats
)
