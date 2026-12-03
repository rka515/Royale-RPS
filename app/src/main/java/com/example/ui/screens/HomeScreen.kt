package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerDashboardStats
import com.example.data.local.UserSettings
import com.example.model.AvatarOption
import com.example.model.GameContent
import com.example.model.GameMode
import com.example.model.RockyMood
import com.example.ui.components.GlassCard
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.RockyMascot
import com.example.ui.components.RoyaleLogoBadge
import com.example.ui.theme.RoyaleThemeTokens

@Composable
fun HomeScreen(
    settings: UserSettings,
    stats: PlayerDashboardStats,
    rockyMood: RockyMood,
    funFactIndex: Int,
    onPlayMode: (GameMode) -> Unit,
    onOpenFriendsBattle: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onCycleFunFact: () -> Unit,
    onUpdateProfile: (String, AvatarOption) -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    var showProfileDialog by remember { mutableStateOf(false) }

    val taglinePulse = rememberInfiniteTransition(label = "tagline_pulse")
    val taglineAlpha by taglinePulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tagline_alpha"
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: ROYALE RPS Logo + Settings Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoyaleLogoBadge()
                Surface(
                    shape = CircleShape,
                    color = palette.cardElevated,
                    border = BorderStroke(1.dp, palette.glassBorder)
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = palette.softMint
                        )
                    }
                }
            }

            // Animated Tagline
            Text(
                text = "Think Fast. Play Smart. Rule the Game.",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                ),
                color = palette.electricLime.copy(alpha = taglineAlpha)
            )

            // Player Profile + Rocky Mascot + Record Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = palette.neonGreen,
                onClick = { showProfileDialog = true },
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("profile_edit_row")
                        ) {
                            PlayerAvatarBadge(avatar = settings.avatar, size = 50.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = settings.nickname,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit nickname",
                                        tint = palette.electricLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${stats.raw.xpPoints} XP • Level ${1 + (stats.raw.xpPoints / 250)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldAccent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniStatPill(
                                label = "WINS",
                                value = stats.raw.totalWins.toString(),
                                accent = palette.electricLime,
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatPill(
                                label = "LOSSES",
                                value = stats.raw.totalLosses.toString(),
                                accent = palette.lossCoral,
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatPill(
                                label = "BEST STREAK",
                                value = stats.raw.bestStreak.toString(),
                                accent = palette.goldAccent,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RockyMascot(mood = rockyMood, size = 86.dp)
                        Text(
                            text = "Rocky",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.softMint
                        )
                    }
                }
            }

            // Large PLAY NOW CTA
            Glossy3DButton(
                text = "PLAY NOW",
                onClick = { onPlayMode(GameMode.BEST_OF_5) },
                icon = Icons.Rounded.PlayArrow,
                primaryStyle = true,
                height = 62.dp,
                testTag = "play_now_button",
                modifier = Modifier.fillMaxWidth()
            )

            // Local Multiplayer Friends Battle CTA Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_friends_battle"),
                glowColor = palette.goldAccent,
                borderColor = palette.goldAccent.copy(alpha = 0.65f),
                onClick = onOpenFriendsBattle,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.goldAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.65f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = "Friends Battle local multiplayer",
                                    tint = palette.goldAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "FRIENDS BATTLE",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "2 Players • Same-Phone Pass & Play",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = palette.textSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.goldAccent.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "2P LOCAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = palette.goldAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Game Modes Grid
            Text(
                text = "GAME MODES",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                color = palette.softMint
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeSelectCard(
                    mode = GameMode.BEST_OF_5,
                    icon = Icons.Rounded.SportsKabaddi,
                    accent = palette.electricLime,
                    onClick = { onPlayMode(GameMode.BEST_OF_5) },
                    testTag = "mode_best_of_5",
                    modifier = Modifier.weight(1f)
                )
                ModeSelectCard(
                    mode = GameMode.QUICK_MATCH,
                    icon = Icons.Rounded.Bolt,
                    accent = palette.neonGreen,
                    onClick = { onPlayMode(GameMode.QUICK_MATCH) },
                    testTag = "mode_quick_match",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeSelectCard(
                    mode = GameMode.TOURNAMENT,
                    icon = Icons.Rounded.EmojiEvents,
                    accent = palette.goldAccent,
                    onClick = { onPlayMode(GameMode.TOURNAMENT) },
                    testTag = "mode_tournament",
                    modifier = Modifier.weight(1f)
                )
                ModeSelectCard(
                    mode = GameMode.PRACTICE,
                    icon = Icons.Rounded.FitnessCenter,
                    accent = palette.drawAqua,
                    onClick = { onPlayMode(GameMode.PRACTICE) },
                    testTag = "mode_practice",
                    modifier = Modifier.weight(1f)
                )
            }

            // Achievements & Statistics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Glossy3DButton(
                    text = "Achievements (${stats.unlockedCount}/${GameContent.achievements.size})",
                    onClick = onOpenAchievements,
                    icon = Icons.Rounded.MilitaryTech,
                    primaryStyle = false,
                    height = 52.dp,
                    testTag = "home_achievements_button",
                    modifier = Modifier.weight(1f)
                )
                Glossy3DButton(
                    text = "Statistics",
                    onClick = onOpenStats,
                    icon = Icons.Rounded.BarChart,
                    primaryStyle = false,
                    height = 52.dp,
                    testTag = "home_stats_button",
                    modifier = Modifier.weight(0.85f)
                )
            }

            // Fun Fact of the Day Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fun_fact_card"),
                onClick = onCycleFunFact,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "FUN FACT OF THE DAY",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = palette.goldAccent
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Next fun fact",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AnimatedContent(
                        targetState = GameContent.funFacts[funFactIndex % GameContent.funFacts.size],
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                        label = "fun_fact_anim"
                    ) { fact ->
                        Text(
                            text = fact,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = GameContent.motivationalMessages[funFactIndex % GameContent.motivationalMessages.size],
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.softMint.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showProfileDialog) {
        ProfileEditDialog(
            currentNickname = settings.nickname,
            currentAvatar = settings.avatar,
            onDismiss = { showProfileDialog = false },
            onSave = { name, avatar ->
                onUpdateProfile(name, avatar)
                showProfileDialog = false
            }
        )
    }
}

@Composable
private fun MiniStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = palette.bgPrimary.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = palette.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModeSelectCard(
    mode: GameMode,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    GlassCard(
        modifier = modifier.testTag(testTag),
        borderColor = accent.copy(alpha = 0.45f),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mode.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProfileEditDialog(
    currentNickname: String,
    currentAvatar: AvatarOption,
    onDismiss: () -> Unit,
    onSave: (String, AvatarOption) -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    var draftName by remember { mutableStateOf(currentNickname) }
    var draftAvatar by remember { mutableStateOf(currentAvatar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = {
            Text(
                text = "Customize Player",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 18) draftName = it },
                    label = { Text("Nickname") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nickname_input")
                )
                Text(
                    text = "Choose Avatar",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.softMint
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AvatarOption.entries.forEach { option ->
                        val selected = option == draftAvatar
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { draftAvatar = option },
                            contentAlignment = Alignment.Center
                        ) {
                            PlayerAvatarBadge(
                                avatar = option,
                                size = if (selected) 46.dp else 38.dp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(draftName, draftAvatar) },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save", color = palette.electricLime, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        }
    )
}
