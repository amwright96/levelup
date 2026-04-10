package com.levelup.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.*
import com.levelup.app.navigation.*
import com.levelup.app.ui.screens.challenges.ChallengesScreen
import com.levelup.app.ui.screens.character.CharacterScreen
import com.levelup.app.ui.screens.home.*
import com.levelup.app.ui.screens.stats.StatsScreen
import com.levelup.app.ui.screens.tasks.LogActivitySheet
import com.levelup.app.ui.theme.LevelUpTheme
import com.levelup.app.viewmodel.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LevelUpTheme {
                LevelUpApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelUpApp() {
    val navController = rememberNavController()
    val vm: GameViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()

    // Event handling — level-up and challenge complete dialogs
    var levelUpEvent       by remember { mutableStateOf<Int?>(null) }
    var challengeCompleted by remember { mutableStateOf<com.levelup.app.data.model.Challenge?>(null) }
    var showLogSheet       by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is GameEvent.ActivityLogged -> {
                    if (event.result.leveledUp) levelUpEvent = event.result.newLevel
                }
                is GameEvent.ChallengeCompleted -> challengeCompleted = event.challenge
                is GameEvent.Error -> { /* TODO: snackbar */ }
            }
        }
    }

    // Dialogs
    levelUpEvent?.let { level ->
        LevelUpDialog(newLevel = level) { levelUpEvent = null }
    }
    challengeCompleted?.let { c ->
        ChallengeCompleteDialog(
            challengeTitle = c.title,
            xpReward       = c.xpReward
        ) { challengeCompleted = null }
    }
    if (showLogSheet) {
        LogActivitySheet(
            onDismiss = { showLogSheet = false },
            onLog     = { title, cat, diff, dur, notes ->
                vm.logActivity(title, cat, diff, dur, notes)
            }
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                val current = navController.currentBackStackEntryAsState().value?.destination?.route
                bottomNavScreens.forEach { screen ->
                    NavigationBarItem(
                        selected = current == screen.route,
                        onClick  = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        NavHost(
            navController    = navController,
            startDestination = Screen.Home.route,
            modifier         = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    uiState       = uiState,
                    onLogActivity = { showLogSheet = true }
                )
            }
            composable(Screen.Character.route) {
                CharacterScreen(
                    uiState       = uiState,
                    onNameChange  = vm::updateCharacterName
                )
            }
            composable(Screen.Challenges.route) {
                ChallengesScreen(
                    uiState  = uiState,
                    onAccept = vm::acceptChallenge,
                    onDelete = vm::deleteChallenge
                )
            }
            composable(Screen.Stats.route) {
                StatsScreen(uiState = uiState)
            }
        }
    }
}
