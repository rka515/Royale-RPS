package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerDashboardStats
import com.example.data.local.FriendsMatchHistoryEntity
import com.example.data.local.FriendsStatsEntity
import com.example.data.local.MatchHistoryEntity
import com.example.model.AvatarOption
import com.example.model.RpsMove
import com.example.ui.components.GlassCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.theme.RoyaleThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    stats: PlayerDashboardStats,
    recentMatches: List<MatchHistoryEntity>,
    friendsStats: FriendsStatsEntity = FriendsStatsEntity(),
    friendsMatches: List<FriendsMatchHistoryEntity> = emptyList(),
    onBack: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    BackHandler { onBack() }

    var showFriendsTab by remember { mutableStateOf(false) }

    val animatedWinRate by animateFloatAsState(
        targetValue = (stats.winPercentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "win_rate_ring"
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("stats_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = palette.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "STATISTICS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
            }

            // Tab Switcher: Solo vs CPU | Friends Battle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { showFriendsTab = false }
                        .testTag("stats_tab_solo"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (!showFriendsTab) palette.electricLime.copy(alpha = 0.22f) else palette.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (!showFriendsTab) palette.electricLime else palette.glassBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Solo vs CPU",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!showFriendsTab) palette.electricLime else palette.textSecondary
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { showFriendsTab = true }
                        .testTag("stats_tab_friends"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (showFriendsTab) palette.goldAccent.copy(alpha = 0.22f) else palette.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (showFriendsTab) palette.goldAccent else palette.glassBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Friends Battle",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (showFriendsTab) palette.goldAccent else palette.textSecondary
                        )
                    }
                }
            }

            if (showFriendsTab) {
                FriendsStatsSection(
                    friendsStats = friendsStats,
                    friendsMatches = friendsMatches
                )
            } else {
                // Win Rate Ring & Core Totals
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = palette.electricLime,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(104.dp)) {
                            val stroke = 10.dp.toPx()
                            drawArc(
                                color = palette.bgPrimary,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = palette.electricLime,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedWinRate,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${stats.winPercentage.toInt()}%",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = palette.electricLime
                            )
                            Text(
                                text = "WIN RATE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatLine("Total Matches", stats.raw.totalMatches.toString(), palette.textPrimary)
                        StatLine("Rounds Played", stats.raw.totalRounds.toString(), palette.textPrimary)
                        StatLine("Wins / Losses", "${stats.raw.totalWins} / ${stats.raw.totalLosses}", palette.electricLime)
                        StatLine("Draws", stats.raw.totalDraws.toString(), palette.drawAqua)
                    }
                }
            }

            // Streaks & Move Insights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HighlightMetricCard(
                    title = "Current Streak",
                    value = stats.raw.currentStreak.toString(),
                    icon = Icons.Rounded.LocalFireDepartment,
                    accent = palette.neonGreen,
                    modifier = Modifier.weight(1f)
                )
                HighlightMetricCard(
                    title = "Best Streak",
                    value = stats.raw.bestStreak.toString(),
                    icon = Icons.Rounded.SportsScore,
                    accent = palette.goldAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MoveInsightCard(
                    title = "Most Selected",
                    move = stats.mostSelectedMove,
                    accent = palette.softMint,
                    modifier = Modifier.weight(1f)
                )
                MoveInsightCard(
                    title = "Most Successful",
                    move = stats.mostSuccessfulMove,
                    accent = palette.electricLime,
                    modifier = Modifier.weight(1f)
                )
            }

            // Move Distribution Chart
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "MOVE PERFORMANCE",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.softMint
                    )
                    val totalPicks = (stats.raw.rockSelected + stats.raw.paperSelected + stats.raw.scissorsSelected).coerceAtLeast(1)
                    MoveBarRow(
                        label = "✊ Rock",
                        selected = stats.raw.rockSelected,
                        wins = stats.raw.rockWins,
                        fraction = stats.raw.rockSelected.toFloat() / totalPicks.toFloat(),
                        accent = palette.electricLime
                    )
                    MoveBarRow(
                        label = "✋ Paper",
                        selected = stats.raw.paperSelected,
                        wins = stats.raw.paperWins,
                        fraction = stats.raw.paperSelected.toFloat() / totalPicks.toFloat(),
                        accent = palette.neonGreen
                    )
                    MoveBarRow(
                        label = "✌️ Scissors",
                        selected = stats.raw.scissorsSelected,
                        wins = stats.raw.scissorsWins,
                        fraction = stats.raw.scissorsSelected.toFloat() / totalPicks.toFloat(),
                        accent = palette.goldAccent
                    )
                }
            }

            // Recent Match History
            Text(
                text = "RECENT MATCH HISTORY",
                style = MaterialTheme.typography.labelLarge,
                color = palette.softMint
            )

            if (recentMatches.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "No completed matches yet. Play Best of 5, Quick Match, or Tournament to build your Royale record!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                recentMatches.forEach { match ->
                    MatchHistoryRow(match = match)
                }
            }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun FriendsStatsSection(
    friendsStats: FriendsStatsEntity,
    friendsMatches: List<FriendsMatchHistoryEntity>
) {
    val palette = RoyaleThemeTokens.palette
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = palette.goldAccent,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "FRIENDS BATTLE SUMMARY",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.goldAccent
                )
                StatLine("Total 2P Matches", friendsStats.totalMatches.toString(), palette.textPrimary)
                StatLine("Total 2P Rounds", friendsStats.totalRounds.toString(), palette.textPrimary)
                StatLine("Player 1 Round Wins", friendsStats.player1Wins.toString(), palette.electricLime)
                StatLine("Player 2 Round Wins", friendsStats.player2Wins.toString(), palette.goldAccent)
                StatLine("Draws", friendsStats.totalDraws.toString(), palette.drawAqua)
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2P MOVE USAGE",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.softMint
                )
                val totalThrows = (friendsStats.rockPlayed + friendsStats.paperPlayed + friendsStats.scissorsPlayed).coerceAtLeast(1)
                MoveBarRow(
                    label = "✊ Rock",
                    selected = friendsStats.rockPlayed,
                    wins = friendsStats.rockPlayed,
                    fraction = friendsStats.rockPlayed.toFloat() / totalThrows.toFloat(),
                    accent = palette.electricLime
                )
                MoveBarRow(
                    label = "✋ Paper",
                    selected = friendsStats.paperPlayed,
                    wins = friendsStats.paperPlayed,
                    fraction = friendsStats.paperPlayed.toFloat() / totalThrows.toFloat(),
                    accent = palette.neonGreen
                )
                MoveBarRow(
                    label = "✌️ Scissors",
                    selected = friendsStats.scissorsPlayed,
                    wins = friendsStats.scissorsPlayed,
                    fraction = friendsStats.scissorsPlayed.toFloat() / totalThrows.toFloat(),
                    accent = palette.goldAccent
                )
            }
        }

        Text(
            text = "FRIENDS MATCH HISTORY",
            style = MaterialTheme.typography.labelLarge,
            color = palette.softMint
        )

        if (friendsMatches.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "No Friends Battle matches played yet. Grab a friend and pass the phone for a Best of 5 or Best of 10 showdown!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            friendsMatches.forEach { match ->
                FriendsMatchHistoryRow(match = match)
            }
        }
    }
}

@Composable
private fun FriendsMatchHistoryRow(match: FriendsMatchHistoryEntity) {
    val palette = RoyaleThemeTokens.palette
    val timeText = remember(match.timestamp) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(match.timestamp))
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                PlayerAvatarBadge(avatar = AvatarOption.fromId(match.player1Avatar), size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "${match.player1Name} vs ${match.player2Name}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${match.formatLabel} • $timeText • ${match.draws} draws",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${match.player1Score} - ${match.player2Score}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.electricLime
                )
                Text(
                    text = "Winner: ${match.winnerName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.goldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String, valueColor: Color) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
private fun HighlightMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun MoveInsightCard(
    title: String,
    move: RpsMove?,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (move != null) "${move.emoji} ${move.label}" else "—",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}

@Composable
private fun MoveBarRow(
    label: String,
    selected: Int,
    wins: Int,
    fraction: Float,
    accent: Color
) {
    val palette = RoyaleThemeTokens.palette
    val animFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "move_bar"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary
            )
            Text(
                text = "$selected picks • $wins wins",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { animFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = palette.bgPrimary
        )
    }
}

@Composable
private fun MatchHistoryRow(match: MatchHistoryEntity) {
    val palette = RoyaleThemeTokens.palette
    val outcomeColor = when (match.outcome) {
        "WIN" -> palette.electricLime
        "LOSS" -> palette.lossCoral
        else -> palette.drawAqua
    }
    val timeText = remember(match.timestamp) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(match.timestamp))
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = if (match.stageLabel != null) "${match.mode} (${match.stageLabel})" else match.mode,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$timeText • ${match.draws} draws",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${match.playerScore} - ${match.computerScore}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = outcomeColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, outcomeColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = match.outcome,
                        style = MaterialTheme.typography.labelSmall,
                        color = outcomeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
