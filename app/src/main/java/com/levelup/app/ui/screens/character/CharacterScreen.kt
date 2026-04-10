package com.levelup.app.ui.screens.character

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.data.model.Character
import com.levelup.app.data.model.CharacterStat
import com.levelup.app.ui.components.StatBar
import com.levelup.app.ui.components.XpProgressBar
import com.levelup.app.ui.theme.*
import com.levelup.app.viewmodel.GameUiState

@Composable
fun CharacterScreen(
    uiState: GameUiState,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val char = uiState.character
    var showRename by remember { mutableStateOf(false) }

    if (showRename) {
        RenameDialog(
            currentName = char.name,
            onConfirm   = { onNameChange(it); showRename = false },
            onDismiss   = { showRename = false }
        )
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Avatar card ──────────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors   = CardDefaults.cardColors(containerColor = CardBg),
            shape    = RoundedCornerShape(24.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(PurpleLevel.copy(alpha = 0.3f), CardBg)
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Avatar circle with level glow
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(PurpleLevel.copy(alpha = 0.6f), GoldXp.copy(alpha = 0.3f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = avatarEmoji(char.level), fontSize = 48.sp)
                        }
                        Surface(
                            shape = CircleShape,
                            color = GoldXp
                        ) {
                            Text(
                                "${char.level}",
                                Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Name + rename button
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(char.name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showRename = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Rename",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                    Text(char.title, color = GoldXp, fontWeight = FontWeight.Medium)

                    Spacer(Modifier.height(8.dp))
                    XpProgressBar(char.totalXp, char.level)

                    Spacer(Modifier.height(8.dp))

                    // Streak
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoPill("🔥 ${char.streakDays} Day Streak")
                        InfoPill("🛡️ ${char.streakShields} Shields")
                        InfoPill("⚡ ${char.totalXp} Total XP")
                    }
                }
            }
        }

        // ── Stat breakdown ───────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors   = CardDefaults.cardColors(containerColor = CardBg),
            shape    = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Character Stats", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                CharacterStat.values().forEach { stat ->
                    StatDetailRow(stat, char)
                }
            }
        }

        // ── Class description ────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors   = CardDefaults.cardColors(containerColor = PurpleLevel.copy(alpha = 0.12f)),
            shape    = RoundedCornerShape(16.dp),
            border   = BorderStroke(1.dp, PurpleLevel.copy(alpha = 0.3f))
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Your Class", fontWeight = FontWeight.Bold, color = PurpleLevel)
                Spacer(Modifier.height(4.dp))
                Text(
                    classDescription(char),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun StatDetailRow(stat: CharacterStat, char: Character) {
    val xp    = char.statXp(stat)
    val level = Character.xpToLevel(xp)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            StatBar(stat = stat, xp = xp)
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(60.dp)) {
            Text("$xp xp", fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun InfoPill(text: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = StatBarBg) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
    }
}

@Composable
fun RenameDialog(currentName: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title   = { Text("Rename Character") },
        text    = {
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Character name") }, singleLine = true)
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim()) }) {
                Text("Save", color = GoldXp)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

// Emoji avatar evolves with level
fun avatarEmoji(level: Int) = when {
    level >= 50 -> "🐉"
    level >= 40 -> "⚔️"
    level >= 30 -> "🏆"
    level >= 20 -> "🛡️"
    level >= 10 -> "🦸"
    level >= 5  -> "🌱"
    else        -> "🧑"
}

fun classDescription(char: Character): String {
    val dominantStat = CharacterStat.values().maxByOrNull { char.statXp(it) }
    return when (dominantStat) {
        CharacterStat.STRENGTH     -> "A warrior who pushes their body to the limit. Physical discipline is your foundation. The gym is your temple."
        CharacterStat.INTELLIGENCE -> "A scholar driven by the relentless pursuit of knowledge. Your mind is your greatest weapon."
        CharacterStat.WISDOM       -> "A sage in tune with inner calm and self-awareness. Mindfulness guides your every action."
        CharacterStat.VITALITY     -> "A guardian who treats their body as a sacred vessel. Sleep, nutrition, and recovery are your priorities."
        CharacterStat.CHARISMA     -> "A performer who thrives on connection and expression. You inspire others just by showing up."
        null                       -> "An adventurer on the verge of discovering their true path. Keep going!"
    }
}
