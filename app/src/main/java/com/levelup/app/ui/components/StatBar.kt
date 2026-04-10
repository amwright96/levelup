package com.levelup.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.levelup.app.data.model.Character
import com.levelup.app.data.model.CharacterStat
import com.levelup.app.ui.theme.*

@Composable
fun StatBar(
    stat: CharacterStat,
    xp: Int,
    modifier: Modifier = Modifier
) {
    val level    = Character.xpToLevel(xp)
    val floor    = Character.xpForLevel(level)
    val ceil     = Character.xpForNextLevel(level)
    val progress = if (ceil > floor) (xp - floor).toFloat() / (ceil - floor) else 1f

    val color = when (stat) {
        CharacterStat.STRENGTH     -> StrengthColor
        CharacterStat.INTELLIGENCE -> IntelligenceColor
        CharacterStat.WISDOM       -> WisdomColor
        CharacterStat.VITALITY     -> VitalityColor
        CharacterStat.CHARISMA     -> CharismaColor
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800, easing = EaseOutCubic),
        label = "statProgress"
    )

    Column(modifier) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${stat.emoji} ${stat.displayName}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
            Text(
                text = "Lv.$level",
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.8f)
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxSize(),
                color    = color,
                trackColor = StatBarBg
            )
        }
    }
}

@Composable
fun XpProgressBar(totalXp: Int, level: Int, modifier: Modifier = Modifier) {
    val floor    = Character.xpForLevel(level)
    val ceil     = Character.xpForNextLevel(level)
    val progress = if (ceil > floor) (totalXp - floor).toFloat() / (ceil - floor) else 1f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = EaseOutCubic),
        label = "xpProgress"
    )

    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("⚡ XP", color = GoldXp, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("${totalXp - floor} / ${ceil - floor}",
                color = GoldXp.copy(alpha = 0.75f), fontSize = 12.sp)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier  = Modifier.fillMaxSize(),
                color     = GoldXp,
                trackColor = StatBarBg
            )
        }
    }
}
