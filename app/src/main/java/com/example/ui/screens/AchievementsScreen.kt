package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Filter7
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerDashboardStats
import com.example.model.AchievementProgress
import com.example.ui.components.GlassCard
import com.example.ui.theme.RoyaleThemeTokens

@Composable
fun AchievementsScreen(
    stats: PlayerDashboardStats,
    onBack: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("achievements_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = palette.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ACHIEVEMENTS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
            }

            // XP & Unlock Summary Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = palette.goldAccent,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${stats.unlockedCount} / ${stats.achievements.size} Unlocked",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Level ${1 + (stats.raw.xpPoints / 250)} • ${stats.raw.xpPoints} Total XP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.goldAccent
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.goldAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, palette.goldAccent),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            stats.achievements.forEach { item ->
                AchievementCard(item = item)
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AchievementCard(item: AchievementProgress) {
    val palette = RoyaleThemeTokens.palette
    val icon = when (item.def.iconKey) {
        "star" -> Icons.Rounded.Star
        "seven" -> Icons.Rounded.Filter7
        "crown" -> Icons.Rounded.AutoAwesome
        "bolt" -> Icons.Rounded.Bolt
        "shield" -> Icons.Rounded.Shield
        "rock" -> Icons.Rounded.SportsMma
        "paper" -> Icons.Rounded.Description
        "scissors" -> Icons.Rounded.ContentCut
        else -> Icons.Rounded.EmojiEvents
    }
    val accent = if (item.unlocked) palette.electricLime else palette.textSecondary

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = if (item.unlocked) palette.electricLime else null,
        borderColor = if (item.unlocked) palette.electricLime.copy(alpha = 0.65f) else palette.glassBorder,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (item.unlocked) icon else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.def.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (item.unlocked) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (item.unlocked) palette.goldAccent.copy(alpha = 0.20f) else palette.bgPrimary
                    ) {
                        Text(
                            text = if (item.unlocked) "UNLOCKED • +${item.def.xpReward} XP" else "+${item.def.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (item.unlocked) palette.goldAccent else palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.def.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { item.progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (item.unlocked) palette.electricLime else palette.neonGreen.copy(alpha = 0.6f),
                        trackColor = palette.bgPrimary
                    )
                    Text(
                        text = "${item.current}/${item.def.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
        }
    }
}
