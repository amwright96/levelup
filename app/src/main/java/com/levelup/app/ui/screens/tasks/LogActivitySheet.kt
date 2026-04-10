package com.levelup.app.ui.screens.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.data.model.*
import com.levelup.app.ui.theme.GoldXp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogActivitySheet(
    onDismiss: () -> Unit,
    onLog: (String, ActivityCategory, Difficulty, Int, String) -> Unit
) {
    var title        by remember { mutableStateOf("") }
    var category     by remember { mutableStateOf(ActivityCategory.WORKOUT) }
    var difficulty   by remember { mutableStateOf(Difficulty.MEDIUM) }
    var duration     by remember { mutableStateOf("") }
    var notes        by remember { mutableStateOf("") }
    var titleError   by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Log Activity", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("What did you do?") },
                placeholder = { Text("e.g. Morning run, Read a book…") },
                isError = titleError,
                supportingText = if (titleError) ({ Text("Please enter a title") }) else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Category selector
            Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(110.dp)
            ) {
                items(ActivityCategory.values()) { cat ->
                    val selected = cat == category
                    FilterChip(
                        selected = selected,
                        onClick  = { category = cat },
                        label    = { Text(cat.displayName, fontSize = 11.sp,
                            maxLines = 1) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldXp.copy(alpha = 0.25f),
                            selectedLabelColor     = GoldXp
                        )
                    )
                }
            }

            // Difficulty selector
            Text("Difficulty", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.values().forEach { diff ->
                    val selected = diff == difficulty
                    val color = when (diff) {
                        Difficulty.EASY      -> Color(0xFF4CAF50)
                        Difficulty.MEDIUM    -> Color(0xFFFF9800)
                        Difficulty.HARD      -> Color(0xFFF44336)
                        Difficulty.LEGENDARY -> Color(0xFF9C27B0)
                    }
                    FilterChip(
                        selected = selected,
                        onClick  = { difficulty = diff },
                        label    = { Text(diff.displayName, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor     = color
                        )
                    )
                }
            }

            // Duration (optional)
            OutlinedTextField(
                value = duration,
                onValueChange = { if (it.all(Char::isDigit)) duration = it },
                label = { Text("Duration (minutes, optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            // XP preview
            val xpPreview = com.levelup.app.util.XpEngine.calculate(
                category, difficulty, duration.toIntOrNull() ?: 0
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoldXp.copy(alpha = 0.1f)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("⚡ You'll earn ", color = MaterialTheme.colorScheme.onSurface)
                    Text("+$xpPreview XP", color = GoldXp, fontWeight = FontWeight.Bold)
                    Text("  ${category.stat.emoji} ${category.stat.displayName}",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }

            // Submit
            Button(
                onClick = {
                    if (title.isBlank()) { titleError = true; return@Button }
                    onLog(title.trim(), category, difficulty, duration.toIntOrNull() ?: 0, notes)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldXp)
            ) {
                Text("Confirm & Earn XP", color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
