package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.model.AnimationIntensity
import com.example.model.AvatarOption
import com.example.ui.components.GlassCard
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.theme.RoyaleThemeTokens

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onChangeSfxVolume: (Float) -> Unit,
    onChangeMusicVolume: (Float) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSelectIntensity: (AnimationIntensity) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onUpdateProfile: (String, AvatarOption) -> Unit,
    onResetStats: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    BackHandler { onBack() }

    var showResetConfirm by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showInstructions by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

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
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = palette.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
            }

            // Player Profile Row
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showProfileDialog = true },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAvatarBadge(avatar = settings.avatar, size = 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = settings.nickname,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Tap to customize nickname & avatar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit player",
                        tint = palette.electricLime
                    )
                }
            }

            // Audio & Haptics Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Sound Effects",
                        subtitle = "Arcade countdown, reveal, and win SFX",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "switch_sound"
                    )
                    if (settings.soundEnabled) {
                        Column(modifier = Modifier.padding(start = 34.dp)) {
                            Text(
                                text = "SFX Volume (${(settings.sfxVolume * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Slider(
                                value = settings.sfxVolume,
                                onValueChange = onChangeSfxVolume,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.electricLime,
                                    activeTrackColor = palette.electricLime
                                )
                            )
                        }
                    }

                    SettingsSwitchRow(
                        icon = Icons.Rounded.MusicNote,
                        title = "Background Music",
                        subtitle = "Subtle emerald lounge synth loop",
                        checked = settings.musicEnabled,
                        onCheckedChange = onToggleMusic,
                        testTag = "switch_music"
                    )
                    if (settings.musicEnabled) {
                        Column(modifier = Modifier.padding(start = 34.dp)) {
                            Text(
                                text = "Music Volume (${(settings.musicVolume * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Slider(
                                value = settings.musicVolume,
                                onValueChange = onChangeMusicVolume,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.neonGreen,
                                    activeTrackColor = palette.neonGreen
                                )
                            )
                        }
                    }

                    SettingsSwitchRow(
                        icon = Icons.Rounded.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Tactile vibration on taps and reveals",
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        testTag = "switch_haptics"
                    )
                }
            }

            // Visuals & Theme Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Animation,
                            contentDescription = null,
                            tint = palette.electricLime
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Animation Intensity",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimationIntensity.entries.forEach { level ->
                            val selected = settings.animationIntensity == level
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectIntensity(level) }
                                    .testTag("intensity_${level.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) palette.electricLime.copy(alpha = 0.22f) else palette.bgPrimary,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) palette.electricLime else palette.glassBorder
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = level.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) palette.electricLime else palette.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    SettingsSwitchRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Dark Emerald Theme",
                        subtitle = "Deep emerald gaming arena (recommended)",
                        checked = settings.darkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        testTag = "switch_dark_theme"
                    )
                }
            }

            // Instructions, About, and Reset
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsActionRow(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = "Game Instructions",
                        subtitle = "Rules, scoring & mode guide",
                        onClick = { showInstructions = true },
                        testTag = "settings_instructions_button"
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = "About Royale RPS",
                        subtitle = "Version 1.0 • 100% Offline Edition",
                        onClick = { showAbout = true },
                        testTag = "settings_about_button"
                    )
                }
            }

            Glossy3DButton(
                text = "Reset Statistics",
                onClick = { showResetConfirm = true },
                icon = Icons.Rounded.DeleteForever,
                accentColor = palette.lossCoral,
                testTag = "reset_stats_button",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.cardSurface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text("Reset All Statistics?") },
            text = {
                Text("This permanently clears your wins, losses, streaks, XP, achievements, and match history. Your nickname and audio preferences will stay intact.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStats()
                        showResetConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset", color = palette.lossCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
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

    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            containerColor = palette.cardSurface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text("How to Play") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Rock (✊) crushes Scissors (✌️)")
                    Text("• Scissors (✌️) slice Paper (✋)")
                    Text("• Paper (✋) wraps Rock (✊)")
                    Text("• Same choice = Draw (no points awarded)")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Modes:", fontWeight = FontWeight.Bold, color = palette.electricLime)
                    Text("• Best of 5: First to 3 wins takes the match.")
                    Text("• Tournament: Conquer Quarterfinal, Semifinal & Grand Final to win the Royale Trophy.")
                    Text("• Quick Match: Unlimited rounds counted toward your stats.")
                    Text("• Practice: Train freely without changing your stats.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showInstructions = false }) {
                    Text("Got it", color = palette.electricLime, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = palette.cardSurface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text("About Royale RPS") },
            text = {
                Text("Royale RPS is a native Android Rock Paper Scissors arena built with Kotlin, Jetpack Compose, custom synthesized audio, and Room local storage. Everything runs 100% offline with fair randomized CPU throws.")
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Close", color = palette.electricLime, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.electricLime,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.bgPrimary,
                checkedTrackColor = palette.electricLime,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.bgPrimary
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.softMint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
    }
}
