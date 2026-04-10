package com.levelup.app.ui.screens.home

import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.data.model.*
import com.levelup.app.ui.components.*
import com.levelup.app.ui.theme.*
import com.levelup.app.viewmodel.GameUiState
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onLogActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val char = uiState.character

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // ── Hero Card ──────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(CardBg, PurpleLevel.copy(alpha = 0.2f)))
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    char.name,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    char.title,
                                    fontSize = 13.sp,
                                    color = GoldXp.copy(alpha = 0.8f)
                                )
                            }
                            // Level badge
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldXp.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    "LV.${char.level}",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = GoldXp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        XpProgressBar(char.totalXp, char.level)

                        Spacer(Modifier.height(16.dp))

                        // Streak row
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            StatChip("🔥 ${char.streakDays} day streak", EmeraldStreak)
                            StatChip("🛡️ ${char.streakShields} shields", GoldXp)
                        }
                    }
                }
            }
        }

        item {
            // ── Stat Bars ──────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Character Stats", fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface)
                    CharacterStat.values().forEach { stat ->
                        StatBar(stat = stat, xp = char.statXp(stat))
                    }
                }
            }
        }

        item {
            // ── Quick Log FAB row ──────────────────────────────────────────
            Button(
                onClick = onLogActivity,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldXp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Log Activity", color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        // ── Active Challenges Preview ──────────────────────────────────────
        if (uiState.activeChallenges.isNotEmpty()) {
            item {
                Text("Active Missions", fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }
            items(uiState.activeChallenges.take(3)) { challenge ->
                ChallengeCard(challenge = challenge, compact = true)
            }
        }

        // ── Recent Activity Log ────────────────────────────────────────────
        if (uiState.recentLogs.isNotEmpty()) {
            item {
                Text("Recent Activity", fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }
            items(uiState.recentLogs.take(10)) { log ->
                ActivityLogItem(log)
            }
        }
    }
}

@Composable
fun StatChip(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ChallengeCard(challenge: Challenge, compact: Boolean = false) {
    val progress = when {
        challenge.isBossChallenge -> 1f - challenge.currentBossHp.toFloat() / challenge.bossHp.coerceAtLeast(1)
        challenge.targetDurationMinutes > 0 ->
            challenge.progressDuration.toFloat() / challenge.targetDurationMinutes
        else -> challenge.progressCount.toFloat() / challenge.targetCount.coerceAtLeast(1)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (challenge.isBossChallenge)
                CrimsonBoss.copy(alpha = 0.12f) else CardBg
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (challenge.isBossChallenge)
            BorderStroke(1.dp, CrimsonBoss.copy(alpha = 0.5f)) else null
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(challenge.title, fontWeight = FontWeight.SemiBold,
                    color = if (challenge.isBossChallenge) CrimsonBoss
                    else MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp)
                Text("+${challenge.xpReward} XP", color = GoldXp,
                    fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            if (!compact) {
                Spacer(Modifier.height(4.dp))
                Text(challenge.description, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier  = Modifier.fillMaxWidth().height(6.dp)
                    .then(Modifier),
                color     = if (challenge.isBossChallenge) CrimsonBoss else GoldXp,
                trackColor = StatBarBg
            )
            if (!compact) {
                Spacer(Modifier.height(4.dp))
                val progressText = when {
                    challenge.isBossChallenge ->
                        "Boss HP: ${challenge.currentBossHp} / ${challenge.bossHp}"
                    challenge.targetDurationMinutes > 0 ->
                        "${challenge.progressDuration} / ${challenge.targetDurationMinutes} min"
                    else ->
                        "${challenge.progressCount} / ${challenge.targetCount}"
                }
                Text(progressText, fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun ActivityLogItem(log: ActivityLog) {
    val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a")
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(log.title, fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                Text(
                    "${log.category.displayName} • ${log.difficulty.displayName}" +
                    if (log.durationMinutes > 0) " • ${log.durationMinutes}min" else "",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(log.loggedAt.format(formatter), fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))
            }
            Text("+${log.xpEarned} XP", color = GoldXp,
                fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
