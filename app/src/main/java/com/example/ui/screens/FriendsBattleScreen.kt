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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.model.AvatarOption
import com.example.model.FriendsMatchFormat
import com.example.model.FriendsRoundRecord
import com.example.model.RockyMood
import com.example.model.RoundOutcome
import com.example.model.RpsMove
import com.example.ui.FriendsBattlePhase
import com.example.ui.FriendsBattleUiState
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.ChoiceMoveButton
import com.example.ui.components.GlassCard
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.HandGestureIcon
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.RockyMascot
import com.example.ui.theme.RoyaleThemeTokens

@Composable
fun FriendsBattleScreen(
    state: FriendsBattleUiState,
    settings: UserSettings,
    onUpdateSetup: (String?, String?, AvatarOption?, AvatarOption?, FriendsMatchFormat?) -> Unit,
    onStartMatch: () -> Unit,
    onSelectPlayer1Move: (RpsMove) -> Unit,
    onConfirmPassPhone: () -> Unit,
    onSelectPlayer2Move: (RpsMove) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToSetup: () -> Unit,
    onNavigateHome: () -> Unit
) {
    BackHandler { onNavigateHome() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
    ) {
        when (state.phase) {
            FriendsBattlePhase.SETUP -> {
                FriendsSetupContent(
                    state = state,
                    onUpdateSetup = onUpdateSetup,
                    onStartMatch = onStartMatch,
                    onBack = onNavigateHome,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.Center)
                )
            }

            FriendsBattlePhase.PASS_TO_PLAYER_2 -> {
                PassPhoneOverlayScreen(
                    player1Name = state.player1Name,
                    player2Name = state.player2Name,
                    player2Avatar = state.player2Avatar,
                    roundNumber = state.roundNumber,
                    onContinue = onConfirmPassPhone,
                    onExitHome = onNavigateHome
                )
            }

            else -> {
                FriendsArenaContent(
                    state = state,
                    onSelectMove = { move ->
                        when (state.phase) {
                            FriendsBattlePhase.PLAYER_1_TURN -> onSelectPlayer1Move(move)
                            FriendsBattlePhase.PLAYER_2_TURN -> onSelectPlayer2Move(move)
                            else -> Unit
                        }
                    },
                    onNextRound = onNextRound,
                    onPlayAgain = onPlayAgain,
                    onBackToSetup = onBackToSetup,
                    onNavigateHome = onNavigateHome,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.Center)
                )
            }
        }

        CelebrationOverlay(
            triggerKey = state.celebrationTrigger,
            isGrandVictory = state.isGrandVictory,
            showFireworks = state.showFireworks,
            animationIntensity = settings.animationIntensity,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun FriendsSetupContent(
    state: FriendsBattleUiState,
    onUpdateSetup: (String?, String?, AvatarOption?, AvatarOption?, FriendsMatchFormat?) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette

    Column(
        modifier = modifier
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
                    .testTag("friends_setup_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "FRIENDS BATTLE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.electricLime
                )
                Text(
                    text = "Same-phone pass & play showdown",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        // Player 1 Setup Card
        PlayerSetupCard(
            playerLabel = "PLAYER 1",
            name = state.player1Name,
            avatar = state.player1Avatar,
            accent = palette.electricLime,
            inputTestTag = "p1_name_input",
            onNameChange = { onUpdateSetup(it, null, null, null, null) },
            onAvatarSelect = { onUpdateSetup(null, null, it, null, null) }
        )

        // Player 2 Setup Card
        PlayerSetupCard(
            playerLabel = "PLAYER 2",
            name = state.player2Name,
            avatar = state.player2Avatar,
            accent = palette.goldAccent,
            inputTestTag = "p2_name_input",
            onNameChange = { onUpdateSetup(null, it, null, null, null) },
            onAvatarSelect = { onUpdateSetup(null, null, null, it, null) }
        )

        // Match Format Selector
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "MATCH LENGTH",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.softMint
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FriendsMatchFormat.entries.forEach { format ->
                        val selected = state.format == format
                        val tag = if (format == FriendsMatchFormat.BEST_OF_5) {
                            "friends_format_bo5"
                        } else {
                            "friends_format_bo10"
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateSetup(null, null, null, null, format) }
                                .testTag(tag),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) palette.electricLime.copy(alpha = 0.20f) else palette.bgPrimary,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) palette.electricLime else palette.glassBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = format.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) palette.electricLime else palette.textPrimary
                                )
                                Text(
                                    text = format.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Glossy3DButton(
            text = "START BATTLE",
            onClick = onStartMatch,
            icon = Icons.Rounded.PlayArrow,
            primaryStyle = true,
            height = 60.dp,
            testTag = "friends_start_battle_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PlayerSetupCard(
    playerLabel: String,
    name: String,
    avatar: AvatarOption,
    accent: Color,
    inputTestTag: String,
    onNameChange: (String) -> Unit,
    onAvatarSelect: (AvatarOption) -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.45f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = playerLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                PlayerAvatarBadge(avatar = avatar, size = 36.dp)
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 16) onNameChange(it) },
                label = { Text("$playerLabel Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(inputTestTag)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AvatarOption.entries.forEach { option ->
                    val selected = option == avatar
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onAvatarSelect(option) },
                        contentAlignment = Alignment.Center
                    ) {
                        PlayerAvatarBadge(
                            avatar = option,
                            size = if (selected) 44.dp else 34.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassPhoneOverlayScreen(
    player1Name: String,
    player2Name: String,
    player2Avatar: AvatarOption,
    roundNumber: Int,
    onContinue: () -> Unit,
    onExitHome: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.bgPrimary,
                        palette.bgSecondary,
                        palette.bgPrimary
                    )
                )
            )
            .testTag("pass_phone_screen")
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.electricLime.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, palette.electricLime.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = palette.electricLime,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ROUND $roundNumber • SECRET MOVE LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.electricLime
                    )
                }
            }

            RockyMascot(mood = RockyMood.COVER_FACE, size = 104.dp)

            Text(
                text = "PASS THE PHONE TO PLAYER 2",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp
                ),
                color = palette.electricLime,
                textAlign = TextAlign.Center
            )

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = palette.goldAccent,
                borderColor = palette.goldAccent.copy(alpha = 0.6f),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlayerAvatarBadge(avatar = player2Avatar, size = 56.dp)
                    Text(
                        text = "Up Next: $player2Name",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "$player1Name's selection is safely hidden. Tap Continue when $player2Name is holding the phone!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Glossy3DButton(
                text = "CONTINUE",
                onClick = onContinue,
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                primaryStyle = true,
                height = 60.dp,
                testTag = "pass_phone_continue_button",
                modifier = Modifier.fillMaxWidth()
            )

            Glossy3DButton(
                text = "Return Home",
                onClick = onExitHome,
                icon = Icons.Rounded.Home,
                primaryStyle = false,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
    }
}

@Composable
private fun FriendsArenaContent(
    state: FriendsBattleUiState,
    onSelectMove: (RpsMove) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToSetup: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    val canPick = state.phase == FriendsBattlePhase.PLAYER_1_TURN ||
        state.phase == FriendsBattlePhase.PLAYER_2_TURN

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onNavigateHome,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("friends_arena_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = palette.textPrimary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "FRIENDS BATTLE • ${state.format.title.uppercase()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.electricLime
                )
                Text(
                    text = "Round ${state.roundNumber} • ${state.format.subtitle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }

            IconButton(
                onClick = onBackToSetup,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Change players or format",
                    tint = palette.softMint
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Scoreboard Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = when (state.lastOutcome) {
                RoundOutcome.WIN -> palette.electricLime
                RoundOutcome.LOSS -> palette.goldAccent
                RoundOutcome.DRAW -> palette.drawAqua
                null -> null
            },
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Player 1
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        PlayerAvatarBadge(avatar = state.player1Avatar, size = 40.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = state.player1Name,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = if (state.phase == FriendsBattlePhase.PLAYER_1_TURN) palette.electricLime else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "PLAYER 1",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = palette.electricLime
                            )
                        }
                    }

                    // Center Score
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = state.player1Score.toString(),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold),
                            color = palette.electricLime,
                            modifier = Modifier.testTag("friends_p1_score")
                        )
                        Text(
                            text = " : ",
                            style = MaterialTheme.typography.headlineLarge,
                            color = palette.textSecondary
                        )
                        Text(
                            text = state.player2Score.toString(),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold),
                            color = palette.goldAccent,
                            modifier = Modifier.testTag("friends_p2_score")
                        )
                    }

                    // Player 2
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = state.player2Name,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = if (state.phase == FriendsBattlePhase.PLAYER_2_TURN) palette.goldAccent else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "PLAYER 2",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = palette.goldAccent
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        PlayerAvatarBadge(avatar = state.player2Avatar, size = 40.dp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val targetWins = state.format.targetWins
                val progress = (maxOf(state.player1Score, state.player2Score).toFloat() / targetWins.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (state.player1Score >= state.player2Score) palette.electricLime else palette.goldAccent,
                    trackColor = palette.bgPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${state.format.title} • ${state.format.subtitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "Draws: ${state.draws}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.drawAqua,
                        modifier = Modifier.testTag("friends_draws_text")
                    )
                }

                if (state.roundHistory.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FriendsRoundBadgesRow(records = state.roundHistory.takeLast(8))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Battle Stage Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(248.dp),
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                FriendsBattleStage(
                    state = state,
                    modifier = Modifier.fillMaxSize()
                )
                RockyMascot(
                    mood = state.rockyMood,
                    size = 62.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Announcement Banner
        AnimatedContent(
            targetState = state.announcementTitle to state.announcementSubtitle,
            transitionSpec = {
                (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(150))
            },
            label = "friends_announcement"
        ) { (title, subtitle) ->
            val titleColor = when {
                state.phase == FriendsBattlePhase.PLAYER_1_TURN -> palette.electricLime
                state.phase == FriendsBattlePhase.PLAYER_2_TURN -> palette.goldAccent
                state.lastOutcome == RoundOutcome.WIN -> palette.electricLime
                state.lastOutcome == RoundOutcome.LOSS -> palette.goldAccent
                state.lastOutcome == RoundOutcome.DRAW -> palette.drawAqua
                else -> palette.softMint
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("friends_announcement"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp
                    ),
                    color = titleColor,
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

        Spacer(modifier = Modifier.height(14.dp))

        when (state.phase) {
            FriendsBattlePhase.PLAYER_1_TURN,
            FriendsBattlePhase.PLAYER_2_TURN,
            FriendsBattlePhase.COUNTDOWN -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RpsMove.entries.forEach { move ->
                        ChoiceMoveButton(
                            move = move,
                            selected = false,
                            enabled = canPick,
                            onClick = { onSelectMove(move) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            FriendsBattlePhase.ROUND_REVEAL -> {
                Glossy3DButton(
                    text = "NEXT ROUND",
                    onClick = onNextRound,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    primaryStyle = true,
                    height = 58.dp,
                    testTag = "friends_next_round_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FriendsBattlePhase.MATCH_COMPLETE -> {
                FriendsChampionCard(
                    state = state,
                    onPlayAgain = onPlayAgain,
                    onHome = onNavigateHome
                )
            }

            else -> Unit
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun FriendsBattleStage(
    state: FriendsBattleUiState,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    val infinite = rememberInfiniteTransition(label = "friends_shake")
    val shakeY by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "friends_shake_y"
    )
    val revealed = state.phase == FriendsBattlePhase.ROUND_REVEAL ||
        state.phase == FriendsBattlePhase.MATCH_COMPLETE
    val revealScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "friends_reveal_scale"
    )

    Row(
        modifier = modifier.padding(bottom = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Player 1 Left Side (NEVER reveals move until ROUND_REVEAL / MATCH_COMPLETE)
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (revealed && state.revealedPlayer1Move != null) {
                HandGestureIcon(
                    move = state.revealedPlayer1Move,
                    accentColor = palette.electricLime,
                    mirrored = false,
                    modifier = Modifier
                        .size(102.dp)
                        .graphicsLayer {
                            scaleX = revealScale
                            scaleY = revealScale
                        }
                )
                Text(
                    text = state.revealedPlayer1Move.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.electricLime
                )
            } else if (state.phase == FriendsBattlePhase.PLAYER_2_TURN) {
                Surface(
                    modifier = Modifier.size(86.dp),
                    shape = CircleShape,
                    color = palette.electricLime.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, palette.electricLime)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Player 1 choice hidden",
                            tint = palette.electricLime,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "LOCKED IN",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.electricLime
                )
            } else {
                HandGestureIcon(
                    move = RpsMove.ROCK,
                    accentColor = palette.electricLime.copy(alpha = 0.55f),
                    mirrored = false,
                    modifier = Modifier
                        .size(98.dp)
                        .graphicsLayer {
                            translationY = if (state.phase == FriendsBattlePhase.COUNTDOWN) shakeY else 0f
                        }
                )
                Text(
                    text = if (state.phase == FriendsBattlePhase.PLAYER_1_TURN) "PICKING..." else "READY",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }

        // Center VS / Countdown
        Box(
            modifier = Modifier.width(84.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.phase == FriendsBattlePhase.COUNTDOWN) {
                AnimatedContent(
                    targetState = state.countdownText,
                    transitionSpec = {
                        (scaleIn(initialScale = 1.45f) + fadeIn()) togetherWith (scaleOut(targetScale = 0.6f) + fadeOut())
                    },
                    label = "friends_countdown"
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
                    border = BorderStroke(1.dp, palette.glassBorder)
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

        // Player 2 Right Side
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (revealed && state.revealedPlayer2Move != null) {
                HandGestureIcon(
                    move = state.revealedPlayer2Move,
                    accentColor = palette.goldAccent,
                    mirrored = true,
                    modifier = Modifier
                        .size(102.dp)
                        .graphicsLayer {
                            scaleX = revealScale
                            scaleY = revealScale
                        }
                )
                Text(
                    text = state.revealedPlayer2Move.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.goldAccent
                )
            } else {
                HandGestureIcon(
                    move = RpsMove.ROCK,
                    accentColor = palette.goldAccent.copy(alpha = 0.55f),
                    mirrored = true,
                    modifier = Modifier
                        .size(98.dp)
                        .graphicsLayer {
                            translationY = if (state.phase == FriendsBattlePhase.COUNTDOWN) -shakeY else 0f
                        }
                )
                Text(
                    text = if (state.phase == FriendsBattlePhase.PLAYER_2_TURN) "PICKING..." else "WAITING",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun FriendsRoundBadgesRow(records: List<FriendsRoundRecord>) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        records.forEach { rec ->
            val (label, color) = when (rec.outcome) {
                RoundOutcome.WIN -> "P1" to palette.electricLime
                RoundOutcome.LOSS -> "P2" to palette.goldAccent
                RoundOutcome.DRAW -> "D" to palette.drawAqua
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = color.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.75f))
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = color,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun FriendsChampionCard(
    state: FriendsBattleUiState,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    val p1Won = state.player1Score > state.player2Score
    val championName = if (p1Won) state.player1Name else state.player2Name
    val championAvatar = if (p1Won) state.player1Avatar else state.player2Avatar

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("friends_match_complete_card"),
        glowColor = palette.goldAccent,
        borderColor = palette.goldAccent,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlayerAvatarBadge(avatar = championAvatar, size = 56.dp)
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        color = palette.goldAccent.copy(alpha = 0.2f),
                        border = BorderStroke(2.dp, palette.goldAccent)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "CHAMPION: ${championName.uppercase()}!",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.goldAccent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Final Score: ${state.player1Name} ${state.player1Score} - ${state.player2Score} ${state.player2Name} (${state.draws} draws)",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Glossy3DButton(
                    text = "PLAY AGAIN",
                    onClick = onPlayAgain,
                    icon = Icons.Rounded.Refresh,
                    primaryStyle = true,
                    testTag = "friends_play_again_button",
                    modifier = Modifier.weight(1f)
                )
                Glossy3DButton(
                    text = "RETURN HOME",
                    onClick = onHome,
                    icon = Icons.Rounded.Home,
                    primaryStyle = false,
                    testTag = "friends_home_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
