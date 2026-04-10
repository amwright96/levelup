package com.levelup.app.ui.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.ui.theme.GoldXp
import com.levelup.app.ui.theme.PurpleLevel

@Composable
fun LevelUpDialog(newLevel: Int, onDismiss: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f),
        label = "levelUpScale"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(24.dp),
        title = {
            Column(
                Modifier.fillMaxWidth().scale(scale),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("✨", fontSize = 48.sp)
                Spacer(Modifier.height(4.dp))
                Text("LEVEL UP!", fontSize = 26.sp, fontWeight = FontWeight.Bold,
                    color = GoldXp, textAlign = TextAlign.Center)
                Text("You reached Level $newLevel", fontSize = 16.sp,
                    color = PurpleLevel, textAlign = TextAlign.Center)
            }
        },
        text = {
            Text(
                "Your dedication is paying off! Keep pushing — greatness awaits.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
        },
        confirmButton = {
            Button(onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = GoldXp)) {
                Text("Let's Go! 🚀", color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ChallengeCompleteDialog(challengeTitle: String, xpReward: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(24.dp),
        title = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⚔️", fontSize = 40.sp)
                Spacer(Modifier.height(4.dp))
                Text("Mission Complete!", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = GoldXp, textAlign = TextAlign.Center)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("\"$challengeTitle\"", textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text("+$xpReward XP Bonus!", color = GoldXp,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = GoldXp)) {
                Text("Claim Reward 🏆", color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold)
            }
        }
    )
}
