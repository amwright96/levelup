package com.levelup.app.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.data.model.*
import com.levelup.app.ui.theme.*
import com.levelup.app.viewmodel.GameUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(
    uiState: GameUiState,
    modifier: Modifier = Modifier
) {
    val stats = uiState.recentStats
    val char  = uiState.character

    val totalActivities = stats.sumOf { it.activitiesCompleted }
    val totalXpEarned   = stats.sumOf { it.totalXp }
    val activeDays      = stats.count { it.activitiesCompleted > 0 }
    val completionRate  = if (stats.isNotEmpty())
        (activeDays.toFloat() / stats.size * 100).toInt() else 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Progress", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }

        // ── Summary cards ──────────────────────────────────────────────────
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard("$totalActivities", "Activities\n(30 days)", GoldXp, Modifier.weight(1f))
                SummaryCard("$activeDays", "Active\nDays", EmeraldStreak, Modifier.weight(1f))
                SummaryCard("$completionRate%", "Consistency\nRate", IntelligenceColor, Modifier.weight(1f))
            }
        }

        // ── XP Bar chart (last 14 days) ────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = CardBg),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Daily XP — Last 14 Days", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(12.dp))
                    MiniBarChart(stats = stats.takeLast(14))
                }
            }
        }

        // ── Stat breakdown ─────────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = CardBg),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("XP by Stat (30 days)", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    StatBreakdownRow("💪 Strength",
                        stats.sumOf { it.strengthXp }, StrengthColor)
                    StatBreakdownRow("🧠 Intelligence",
                        stats.sumOf { it.intelligenceXp }, IntelligenceColor)
                    StatBreakdownRow("🧘 Wisdom",
                        stats.sumOf { it.wisdomXp }, WisdomColor)
                    StatBreakdownRow("❤️ Vitality",
                        stats.sumOf { it.vitalityXp }, VitalityColor)
                    StatBreakdownRow("✨ Charisma",
                        stats.sumOf { it.charismaXp }, CharismaColor)
                }
            }
        }

        // ── Activity heat map (last 30 days) ───────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = CardBg),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Activity Heat Map", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(12.dp))
                    HeatMap(stats = stats)
                }
            }
        }

        // ── Recent completions ─────────────────────────────────────────────
        item {
            Text("Completed Missions", fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
        }
        val completedChallenges = uiState.allChallenges
            .filter { it.status == ChallengeStatus.COMPLETED }
            .sortedByDescending { it.completedAt }

        if (completedChallenges.isEmpty()) {
            item {
                Text("Complete a mission to see it here.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
            }
        } else {
            items(completedChallenges) { c ->
                CompletedMissionRow(c)
            }
        }
    }
}

@Composable
fun SummaryCard(value: String, label: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors   = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Column(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = color.copy(alpha = 0.75f),
                lineHeight = 14.sp)
        }
    }
}

@Composable
fun MiniBarChart(stats: List<DailyStat>) {
    val maxXp = stats.maxOfOrNull { it.totalXp } ?: 1
    val fmt   = DateTimeFormatter.ofPattern("d")
    Row(
        Modifier.fillMaxWidth().height(80.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment     = Alignment.Bottom
    ) {
        stats.forEach { stat ->
            val frac = if (maxXp > 0) stat.totalXp.toFloat() / maxXp else 0f
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(frac.coerceAtLeast(0.02f))
                        .background(GoldXp.copy(alpha = 0.75f), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                )
                Text(stat.date.format(fmt), fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            }
        }
    }
}

@Composable
fun StatBreakdownRow(label: String, xp: Int, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = color, modifier = Modifier.width(120.dp))
        Box(Modifier.weight(1f).height(8.dp)) {
            LinearProgressIndicator(
                progress   = { if (xp > 0) 1f else 0f }, // visual placeholder
                modifier   = Modifier.fillMaxSize(),
                color      = color,
                trackColor = StatBarBg
            )
        }
        Text("  $xp xp", fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
    }
}

@Composable
fun HeatMap(stats: List<DailyStat>) {
    val today = LocalDate.now()
    // build a 30-day map for quick lookup
    val xpByDate = stats.associate { it.date to it.totalXp }
    val maxXp = (xpByDate.values.maxOrNull() ?: 1).coerceAtLeast(1)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (0..29).reversed().chunked(5).forEach { chunk ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                chunk.forEach { daysAgo ->
                    val date = today.minusDays(daysAgo.toLong())
                    val xp   = xpByDate[date] ?: 0
                    val alpha = if (maxXp > 0) (xp.toFloat() / maxXp).coerceIn(0.05f, 1f) else 0.05f
                    Box(
                        Modifier
                            .size(16.dp)
                            .background(EmeraldStreak.copy(alpha = alpha), RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun CompletedMissionRow(challenge: Challenge) {
    val fmt = DateTimeFormatter.ofPattern("MMM d")
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = EmeraldStreak.copy(alpha = 0.08f)),
        shape    = RoundedCornerShape(10.dp)
    ) {
        Row(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("✅ ${challenge.title}", fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                challenge.completedAt?.let {
                    Text(it.format(fmt), fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
            Text("+${challenge.xpReward} XP", color = GoldXp,
                fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
