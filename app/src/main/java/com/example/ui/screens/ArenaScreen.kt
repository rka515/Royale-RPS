package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.model.GameMode
import com.example.model.RoundOutcome
import com.example.model.RoundRecord
import com.example.model.RpsMove
import com.example.model.TournamentStage
import com.example.ui.ArenaPhase
import com.example.ui.ArenaUiState
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.ChoiceMoveButton
import com.example.ui.components.GlassCard
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.HandGestureIcon
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.RockyMascot
import com.example.ui.theme.RoyaleThemeTokens

@Composable
fun ArenaScreen(
    arenaState: ArenaUiState,
    settings: UserSettings,
    onSelectMove: (RpsMove) -> Unit,
    onRestartMatch: (Boolean) -> Unit,
    onNavigateHome: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette

    BackHandler {
        onNavigateHome()
    }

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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onNavigateHome,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("arena_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = palette.textPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = arenaState.mode.title.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.1.sp),
                        color = palette.electricLime
                    )
                    Text(
                        text = if (arenaState.mode == GameMode.TOURNAMENT) {
                            "${arenaState.tournamentStage.title} • Round ${arenaState.roundNumber}"
                        } else {
                            "Round ${arenaState.roundNumber}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }

                IconButton(
                    onClick = { onRestartMatch(false) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("arena_restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Restart match",
                        tint = palette.softMint
                    )
                }
            }

            // Tournament Stage Progress Bar
            if (arenaState.mode == GameMode.TOURNAMENT) {
                Spacer(modifier = Modifier.height(6.dp))
                TournamentBracketStrip(currentStage = arenaState.tournamentStage)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Player vs CPU Scoreboard Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = when (arenaState.lastOutcome) {
                    RoundOutcome.WIN -> palette.electricLime
                    RoundOutcome.LOSS -> palette.lossCoral
                    RoundOutcome.DRAW -> palette.drawAqua
                    null -> null
                },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left: Player Info
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerAvatarBadge(avatar = settings.avatar, size = 42.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = settings.nickname,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "PLAYER",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = palette.electricLime
                                )
                            }
                        }

                        // Center: Live Score
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            AnimatedScoreDigit(
                                score = arenaState.playerScore,
                                accent = palette.electricLime,
                                testTag = "player_score_text"
                            )
                            Text(
                                text = " : ",
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.textSecondary
                            )
                            AnimatedScoreDigit(
                                score = arenaState.computerScore,
                                accent = palette.lossCoral,
                                testTag = "cpu_score_text"
                            )
                        }

                        // Right: Computer Info
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = arenaState.opponentName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "CPU",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = palette.softMint
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                color = palette.bgSecondary,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    palette.softMint.copy(alpha = 0.5f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.SmartToy,
                                        contentDescription = "Computer opponent",
                                        tint = palette.softMint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Match target progress & round badges
                    val targetWins = arenaState.targetWins
                    if (targetWins != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val progress = (maxOf(arenaState.playerScore, arenaState.computerScore).toFloat() / targetWins.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (arenaState.playerScore >= arenaState.computerScore) palette.electricLime else palette.lossCoral,
                            trackColor = palette.bgPrimary.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "First to $targetWins wins",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "Draws: ${arenaState.draws}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.drawAqua
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Draws: ${arenaState.draws} • Rounds: ${arenaState.roundHistory.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }

                    if (arenaState.roundHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        RoundBadgesRow(records = arenaState.roundHistory.takeLast(8))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Center Battle Stage (Hands Face-Off + Countdown + Mascot Rocky)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(255.dp),
                cornerRadius = 26.dp,
                glowColor = when (arenaState.lastOutcome) {
                    RoundOutcome.WIN -> palette.electricLime
                    RoundOutcome.LOSS -> palette.lossCoral
                    else -> null
                },
                contentPadding = PaddingValues(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Center Arena Hands
                    BattleStageContent(
                        arenaState = arenaState,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Rocky reacting in bottom-center corner
                    RockyMascot(
                        mood = arenaState.rockyMood,
                        size = 64.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Result / Status Announcement Banner
            AnimatedContent(
                targetState = arenaState.announcementTitle to arenaState.announcementSubtitle,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(150))
                },
                label = "announcement_banner"
            ) { (title, subtitle) ->
                val bannerColor = when (arenaState.lastOutcome) {
                    RoundOutcome.WIN -> palette.electricLime
                    RoundOutcome.LOSS -> palette.lossCoral
                    RoundOutcome.DRAW -> palette.drawAqua
                    null -> palette.softMint
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .testTag("arena_announcement"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        color = bannerColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Rock / Paper / Scissors Buttons OR Match End Action Panel
            if (arenaState.phase == ArenaPhase.MATCH_COMPLETE) {
                MatchCompleteCard(
                    arenaState = arenaState,
                    onPlayAgain = { onRestartMatch(false) },
                    onNextStage = { onRestartMatch(true) },
                    onHome = onNavigateHome
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RpsMove.entries.forEach { move ->
                        ChoiceMoveButton(
                            move = move,
                            selected = arenaState.selectedPlayerMove == move && arenaState.phase != ArenaPhase.READY,
                            enabled = !arenaState.isInputLocked,
                            onClick = { onSelectMove(move) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (arenaState.mode == GameMode.QUICK_MATCH || arenaState.mode == GameMode.PRACTICE) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Glossy3DButton(
                            text = "Reset Score",
                            icon = Icons.Rounded.Refresh,
                            primaryStyle = false,
                            onClick = { onRestartMatch(false) },
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Glossy3DButton(
                            text = "Home",
                            icon = Icons.Rounded.Home,
                            primaryStyle = false,
                            onClick = onNavigateHome,
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Non-blocking Party Celebration Confetti & Fireworks Overlay
        CelebrationOverlay(
            triggerKey = arenaState.celebrationTrigger,
            isGrandVictory = arenaState.isGrandVictory,
            animationIntensity = settings.animationIntensity,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun BattleStageContent(
    arenaState: ArenaUiState,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    val infinite = rememberInfiniteTransition(label = "shake_hands")
    val shakeY by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake_y"
    )

    val revealScale by animateFloatAsState(
        targetValue = if (arenaState.phase == ArenaPhase.REVEAL || arenaState.phase == ArenaPhase.MATCH_COMPLETE) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "reveal_scale"
    )

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 26.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Player Hand (Left)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val playerDisplayMove = when (arenaState.phase) {
                    ArenaPhase.COUNTDOWN -> RpsMove.ROCK
                    ArenaPhase.READY -> RpsMove.ROCK
                    else -> arenaState.selectedPlayerMove ?: RpsMove.ROCK
                }
                val playerGlow = when {
                    arenaState.phase == ArenaPhase.READY -> palette.softMint.copy(alpha = 0.5f)
                    arenaState.lastOutcome == RoundOutcome.WIN -> palette.electricLime
                    arenaState.lastOutcome == RoundOutcome.LOSS -> palette.lossCoral.copy(alpha = 0.7f)
                    else -> palette.neonGreen
                }
                val bounceOffset = if (arenaState.phase == ArenaPhase.COUNTDOWN) shakeY else 0f

                HandGestureIcon(
                    move = playerDisplayMove,
                    accentColor = playerGlow,
                    mirrored = false,
                    modifier = Modifier
                        .size(106.dp)
                        .graphicsLayer {
                            translationY = bounceOffset
                            scaleX = revealScale
                            scaleY = revealScale
                        }
                )
                if (arenaState.phase == ArenaPhase.REVEAL || arenaState.phase == ArenaPhase.MATCH_COMPLETE) {
                    Text(
                        text = playerDisplayMove.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.electricLime
                    )
                }
            }

            // Center VS / Countdown Pill
            Box(
                modifier = Modifier.width(86.dp),
                contentAlignment = Alignment.Center
            ) {
                if (arenaState.phase == ArenaPhase.COUNTDOWN) {
                    AnimatedContent(
                        targetState = arenaState.countdownText,
                        transitionSpec = {
                            (scaleIn(initialScale = 1.45f) + fadeIn()) togetherWith (scaleOut(targetScale = 0.6f) + fadeOut())
                        },
                        label = "countdown_pop"
                    ) { txt ->
                        Text(
                            text = txt,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = if (txt == "SHOOT!") 20.sp else 38.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (txt == "SHOOT!") palette.goldAccent else palette.electricLime,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = palette.bgPrimary.copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.glassBorder)
                    ) {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.softMint,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Computer Hand (Right)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val cpuDisplayMove = when (arenaState.phase) {
                    ArenaPhase.COUNTDOWN, ArenaPhase.READY -> RpsMove.ROCK
                    else -> arenaState.computerMove ?: RpsMove.ROCK
                }
                val cpuGlow = when {
                    arenaState.phase == ArenaPhase.READY -> palette.softMint.copy(alpha = 0.5f)
                    arenaState.lastOutcome == RoundOutcome.LOSS -> palette.lossCoral
                    arenaState.lastOutcome == RoundOutcome.WIN -> palette.softMint.copy(alpha = 0.65f)
                    else -> palette.drawAqua
                }
                val bounceOffset = if (arenaState.phase == ArenaPhase.COUNTDOWN) -shakeY else 0f

                HandGestureIcon(
                    move = cpuDisplayMove,
                    accentColor = cpuGlow,
                    mirrored = true,
                    modifier = Modifier
                        .size(106.dp)
                        .graphicsLayer {
                            translationY = bounceOffset
                            scaleX = revealScale
                            scaleY = revealScale
                        }
                )
                if (arenaState.phase == ArenaPhase.REVEAL || arenaState.phase == ArenaPhase.MATCH_COMPLETE) {
                    Text(
                        text = cpuDisplayMove.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.softMint
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedScoreDigit(score: Int, accent: Color, testTag: String) {
    AnimatedContent(
        targetState = score,
        transitionSpec = {
            (scaleIn(initialScale = 1.35f) + fadeIn()) togetherWith fadeOut()
        },
        label = "score_digit"
    ) { value ->
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp
            ),
            color = accent,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun RoundBadgesRow(records: List<RoundRecord>) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        records.forEach { rec ->
            val color = when (rec.outcome) {
                RoundOutcome.WIN -> palette.electricLime
                RoundOutcome.LOSS -> palette.lossCoral
                RoundOutcome.DRAW -> palette.drawAqua
            }
            val letter = when (rec.outcome) {
                RoundOutcome.WIN -> "W"
                RoundOutcome.LOSS -> "L"
                RoundOutcome.DRAW -> "D"
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.18f))
                    .border(1.dp, color.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = color
                )
            }
        }
    }
}

@Composable
private fun TournamentBracketStrip(currentStage: TournamentStage) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TournamentStage.entries.forEach { stage ->
            val isActive = stage == currentStage
            val isPassed = stage.stageIndex < currentStage.stageIndex
            val bg = when {
                isActive -> palette.electricLime.copy(alpha = 0.22f)
                isPassed -> palette.neonGreen.copy(alpha = 0.15f)
                else -> palette.cardSurface.copy(alpha = 0.6f)
            }
            val border = when {
                isActive -> palette.electricLime
                isPassed -> palette.neonGreen
                else -> palette.glassBorder
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(12.dp))
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (isActive || isPassed) palette.textPrimary else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MatchCompleteCard(
    arenaState: ArenaUiState,
    onPlayAgain: () -> Unit,
    onNextStage: () -> Unit,
    onHome: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    val playerWon = arenaState.playerScore > arenaState.computerScore
    val hasNextTournamentStage = arenaState.mode == GameMode.TOURNAMENT &&
        playerWon &&
        arenaState.tournamentStage.nextStage() != null

    val headline = when {
        arenaState.tournamentChampion -> "TOURNAMENT CHAMPION!"
        playerWon -> "CHAMPION!"
        else -> "DEFEATED!"
    }

    val subtext = when {
        arenaState.tournamentChampion -> "You conquered every rival and claimed the Royale Trophy!"
        hasNextTournamentStage -> "Stage cleared! Advance to the ${arenaState.tournamentStage.nextStage()?.title}!"
        playerWon -> "Victory! ${arenaState.playerScore} - ${arenaState.computerScore} (${arenaState.draws} draws)"
        else -> "CPU took the match ${arenaState.computerScore} - ${arenaState.playerScore}. Ready for revenge?"
    }

    val glowColor = if (playerWon) palette.goldAccent else palette.lossCoral

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_complete_card"),
        glowColor = glowColor,
        borderColor = glowColor,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn()
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    color = glowColor.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(2.dp, glowColor)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                arenaState.tournamentChampion -> Icons.Rounded.WorkspacePremium
                                playerWon -> Icons.Rounded.EmojiEvents
                                else -> Icons.Rounded.Close
                            },
                            contentDescription = null,
                            tint = glowColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = headline,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                color = glowColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Final Score: ${arenaState.playerScore} - ${arenaState.computerScore} • Draws: ${arenaState.draws}",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (hasNextTournamentStage) {
                Glossy3DButton(
                    text = "NEXT: ${arenaState.tournamentStage.nextStage()?.title?.uppercase()}",
                    onClick = onNextStage,
                    icon = Icons.Rounded.EmojiEvents,
                    accentColor = palette.goldAccent,
                    testTag = "next_stage_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Glossy3DButton(
                    text = if (arenaState.mode == GameMode.TOURNAMENT) "RETRY TOURNEY" else "PLAY AGAIN",
                    onClick = onPlayAgain,
                    icon = Icons.Rounded.Refresh,
                    primaryStyle = !hasNextTournamentStage,
                    testTag = "play_again_button",
                    modifier = Modifier.weight(1f)
                )
                Glossy3DButton(
                    text = "HOME",
                    onClick = onHome,
                    icon = Icons.Rounded.Home,
                    primaryStyle = false,
                    testTag = "match_home_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
