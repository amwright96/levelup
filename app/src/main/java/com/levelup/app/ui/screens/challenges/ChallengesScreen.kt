package com.levelup.app.ui.screens.challenges

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.data.model.*
import com.levelup.app.ui.screens.home.ChallengeCard
import com.levelup.app.ui.theme.*
import com.levelup.app.viewmodel.GameUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengesScreen(
    uiState: GameUiState,
    onAccept: (Long) -> Unit,
    onDelete: (Challenge) -> Unit,
    modifier: Modifier = Modifier
) {
    val (tab, setTab) = remember { mutableStateOf(0) }
    val tabs = listOf("Available", "Active", "Completed")

    val filtered = remember(uiState.allChallenges, tab) {
        when (tab) {
            0 -> uiState.allChallenges.filter { it.status == ChallengeStatus.AVAILABLE }
            1 -> uiState.allChallenges.filter { it.status == ChallengeStatus.ACTIVE }
            2 -> uiState.allChallenges.filter { it.status == ChallengeStatus.COMPLETED }
            else -> emptyList()
        }
    }

    Column(modifier.fillMaxSize()) {
        // Header
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Missions", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
            Text("${uiState.activeChallenges.size} active",
                color = GoldXp, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        // Tab row
        TabRow(
            selectedTabIndex = tab,
            containerColor   = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { i, title ->
                Tab(selected = tab == i, onClick = { setTab(i) }) {
                    Text(title, modifier = Modifier.padding(vertical = 12.dp),
                        color = if (tab == i) GoldXp
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 48.dp),
                        contentAlignment = Alignment.Center) {
                        Text(
                            when (tab) {
                                0 -> "No missions available — check back later!"
                                1 -> "No active missions. Accept one to get started!"
                                else -> "No completed missions yet. You've got this!"
                            },
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { challenge ->
                SwipeToDismissBox(
                    state = rememberSwipeToDismissBoxState(
                        confirmValueChange = {
                            if (it == SwipeToDismissBoxValue.EndToStart) {
                                onDelete(challenge); true
                            } else false
                        }
                    ),
                    backgroundContent = {
                        Box(
                            Modifier.fillMaxSize()
                                .padding(end = 16.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error)
                        }
                    }
                ) {
                    Column {
                        ChallengeCard(challenge = challenge, compact = false)
                        if (challenge.status == ChallengeStatus.AVAILABLE) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick  = { onAccept(challenge.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape    = RoundedCornerShape(10.dp),
                                colors   = ButtonDefaults.buttonColors(containerColor = PurpleLevel)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Accept Mission", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
