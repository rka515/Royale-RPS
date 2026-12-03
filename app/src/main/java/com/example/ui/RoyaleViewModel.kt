package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticManager
import com.example.audio.HapticStyle
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.GameRepository
import com.example.data.PlayerDashboardStats
import com.example.data.local.FriendsMatchHistoryEntity
import com.example.data.local.FriendsStatsEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.UserSettings
import com.example.model.AnimationIntensity
import com.example.model.AvatarOption
import com.example.model.FriendsMatchFormat
import com.example.model.FriendsRoundRecord
import com.example.model.GameContent
import com.example.model.GameMode
import com.example.model.RockyMood
import com.example.model.RoundOutcome
import com.example.model.RoundRecord
import com.example.model.RpsMove
import com.example.model.RpsRules
import com.example.model.TournamentStage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class ArenaPhase {
    READY,
    COUNTDOWN,
    REVEAL,
    MATCH_COMPLETE
}

data class ArenaUiState(
    val mode: GameMode = GameMode.BEST_OF_5,
    val phase: ArenaPhase = ArenaPhase.READY,
    val countdownText: String = "",
    val playerScore: Int = 0,
    val computerScore: Int = 0,
    val draws: Int = 0,
    val roundNumber: Int = 1,
    val selectedPlayerMove: RpsMove? = null,
    val computerMove: RpsMove? = null,
    val lastOutcome: RoundOutcome? = null,
    val announcementTitle: String = "Choose Your Move",
    val announcementSubtitle: String = "Tap Rock, Paper, or Scissors to battle",
    val rockyMood: RockyMood = RockyMood.IDLE,
    val roundHistory: List<RoundRecord> = emptyList(),
    val celebrationTrigger: Int = 0,
    val isGrandVictory: Boolean = false,
    val tournamentStage: TournamentStage = TournamentStage.QUARTERFINAL,
    val tournamentChampion: Boolean = false,
    val fellBehindDuringMatch: Boolean = false,
    val matchSaved: Boolean = false
) {
    val targetWins: Int?
        get() = when (mode) {
            GameMode.BEST_OF_5 -> 3
            GameMode.TOURNAMENT -> tournamentStage.targetWins
            else -> null
        }

    val opponentName: String
        get() = when (mode) {
            GameMode.TOURNAMENT -> tournamentStage.opponentName
            GameMode.PRACTICE -> "Coach Bot"
            else -> "CPU Rival"
        }

    val isInputLocked: Boolean
        get() = phase == ArenaPhase.COUNTDOWN || phase == ArenaPhase.MATCH_COMPLETE
}

enum class FriendsBattlePhase {
    SETUP,
    PLAYER_1_TURN,
    PASS_TO_PLAYER_2,
    PLAYER_2_TURN,
    COUNTDOWN,
    ROUND_REVEAL,
    MATCH_COMPLETE
}

data class FriendsBattleUiState(
    val phase: FriendsBattlePhase = FriendsBattlePhase.SETUP,
    val player1Name: String = "Player 1",
    val player2Name: String = "Player 2",
    val player1Avatar: AvatarOption = AvatarOption.CROWN_ACE,
    val player2Avatar: AvatarOption = AvatarOption.NEON_FIST,
    val format: FriendsMatchFormat = FriendsMatchFormat.BEST_OF_5,
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val draws: Int = 0,
    val roundNumber: Int = 1,
    val countdownText: String = "",
    // Strictly null until simultaneous reveal so Player 1's move is never leaked
    val revealedPlayer1Move: RpsMove? = null,
    val revealedPlayer2Move: RpsMove? = null,
    val lastOutcome: RoundOutcome? = null,
    val announcementTitle: String = "Friends Battle",
    val announcementSubtitle: String = "Pass & Play on the same phone",
    val rockyMood: RockyMood = RockyMood.IDLE,
    val roundHistory: List<FriendsRoundRecord> = emptyList(),
    val celebrationTrigger: Int = 0,
    val isGrandVictory: Boolean = false,
    val showFireworks: Boolean = false,
    val matchSaved: Boolean = false
) {
    val winnerName: String?
        get() = when {
            phase != FriendsBattlePhase.MATCH_COMPLETE -> null
            player1Score > player2Score -> player1Name
            player2Score > player1Score -> player2Name
            else -> null
        }
}

class RoyaleViewModel(
    private val repository: GameRepository,
    private val soundEngine: SoundEngine,
    private val hapticManager: HapticManager,
    private val moveSelector: () -> RpsMove = { RpsRules.randomMove() },
    private val stepDelayMs: Long = 240L
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val dashboardStats: StateFlow<PlayerDashboardStats> = repository.dashboardStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerDashboardStats())

    val recentMatches: StateFlow<List<MatchHistoryEntity>> = repository.recentMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friendsStats: StateFlow<FriendsStatsEntity> = repository.friendsStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FriendsStatsEntity())

    val friendsMatches: StateFlow<List<FriendsMatchHistoryEntity>> = repository.friendsMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _arenaState = MutableStateFlow(ArenaUiState())
    val arenaState: StateFlow<ArenaUiState> = _arenaState.asStateFlow()

    private val _friendsState = MutableStateFlow(FriendsBattleUiState())
    val friendsState: StateFlow<FriendsBattleUiState> = _friendsState.asStateFlow()

    private val _homeRockyMood = MutableStateFlow(RockyMood.IDLE)
    val homeRockyMood: StateFlow<RockyMood> = _homeRockyMood.asStateFlow()

    private val _funFactIndex = MutableStateFlow(0)
    val funFactIndex: StateFlow<Int> = _funFactIndex.asStateFlow()

    private var roundJob: Job? = null
    private var friendsRoundJob: Job? = null
    private var secretPlayer1Move: RpsMove? = null

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.applySettings(
                    soundEnabled = s.soundEnabled,
                    musicEnabled = s.musicEnabled,
                    sfxVolume = s.sfxVolume,
                    musicVolume = s.musicVolume
                )
                hapticManager.hapticsEnabled = s.hapticsEnabled
            }
        }
    }

    fun cycleFunFact() {
        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)
        _funFactIndex.update { (it + 1) % GameContent.funFacts.size }
    }

    fun startMode(mode: GameMode) {
        roundJob?.cancel()
        roundJob = null
        val stage = TournamentStage.QUARTERFINAL
        _arenaState.value = ArenaUiState(
            mode = mode,
            phase = ArenaPhase.READY,
            tournamentStage = stage,
            announcementTitle = when (mode) {
                GameMode.TOURNAMENT -> "${stage.title} vs ${stage.opponentName}"
                GameMode.BEST_OF_5 -> "Best of 5 Showdown"
                GameMode.PRACTICE -> "Practice Arena"
                GameMode.QUICK_MATCH -> "Quick Match Ready"
            },
            announcementSubtitle = when (mode) {
                GameMode.TOURNAMENT -> "First to ${stage.targetWins} wins advances"
                GameMode.BEST_OF_5 -> "First to 3 wins takes the crown"
                GameMode.PRACTICE -> "Stats paused — sharpen your instincts!"
                GameMode.QUICK_MATCH -> "Unlimited rounds — pick your throw!"
            }
        )
    }

    fun playMove(playerMove: RpsMove) {
        val current = _arenaState.value
        if (current.isInputLocked) return
        if (roundJob?.isActive == true) return

        // Fair independent CPU roll before animation begins
        val cpuMove = moveSelector()

        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        val intensityScale = settings.value.animationIntensity.durationScale
        val beatDelay = (stepDelayMs * intensityScale).toLong().coerceAtLeast(10L)

        roundJob = viewModelScope.launch {
            _arenaState.update {
                it.copy(
                    phase = ArenaPhase.COUNTDOWN,
                    selectedPlayerMove = playerMove,
                    computerMove = null,
                    lastOutcome = null,
                    countdownText = "3",
                    announcementTitle = "Get Ready...",
                    announcementSubtitle = "3 • 2 • 1 • SHOOT!",
                    rockyMood = RockyMood.IDLE
                )
            }
            soundEngine.play(SoundEffect.COUNTDOWN_TICK)
            hapticManager.trigger(HapticStyle.COUNTDOWN_PULSE)
            delay(beatDelay)

            _arenaState.update { it.copy(countdownText = "2") }
            soundEngine.play(SoundEffect.COUNTDOWN_TICK)
            hapticManager.trigger(HapticStyle.COUNTDOWN_PULSE)
            delay(beatDelay)

            _arenaState.update { it.copy(countdownText = "1") }
            soundEngine.play(SoundEffect.COUNTDOWN_TICK)
            hapticManager.trigger(HapticStyle.COUNTDOWN_PULSE)
            delay(beatDelay)

            _arenaState.update { it.copy(countdownText = "SHOOT!") }
            soundEngine.play(SoundEffect.COUNTDOWN_SHOOT)
            delay((beatDelay * 0.7f).toLong().coerceAtLeast(10L))

            resolveRound(playerMove = playerMove, cpuMove = cpuMove)
        }
    }

    private suspend fun resolveRound(playerMove: RpsMove, cpuMove: RpsMove) {
        val state = _arenaState.value
        val outcome = RpsRules.evaluateRound(playerMove, cpuMove)

        val newPlayerScore = state.playerScore + if (outcome == RoundOutcome.WIN) 1 else 0
        val newCpuScore = state.computerScore + if (outcome == RoundOutcome.LOSS) 1 else 0
        val newDraws = state.draws + if (outcome == RoundOutcome.DRAW) 1 else 0
        val fellBehind = state.fellBehindDuringMatch || (newCpuScore > newPlayerScore)

        val record = RoundRecord(
            roundNumber = state.roundNumber,
            playerMove = playerMove,
            computerMove = cpuMove,
            outcome = outcome
        )

        val target = state.targetWins
        val matchFinished = target != null && (newPlayerScore >= target || newCpuScore >= target)
        val matchWon = matchFinished && newPlayerScore > newCpuScore
        val wonWholeTournament = matchWon &&
            state.mode == GameMode.TOURNAMENT &&
            state.tournamentStage == TournamentStage.FINAL

        val rockyReaction = when {
            wonWholeTournament || matchWon -> RockyMood.CELEBRATING
            outcome == RoundOutcome.WIN -> RockyMood.HAPPY
            outcome == RoundOutcome.DRAW -> RockyMood.LAUGHING
            else -> GameContent.funnyRockyLossMoods[Random.nextInt(GameContent.funnyRockyLossMoods.size)]
        }
        _homeRockyMood.value = rockyReaction

        val title = when (outcome) {
            RoundOutcome.WIN -> GameContent.winMessages[Random.nextInt(GameContent.winMessages.size)]
            RoundOutcome.LOSS -> GameContent.losingMessages[Random.nextInt(GameContent.losingMessages.size)]
            RoundOutcome.DRAW -> GameContent.drawMessages[Random.nextInt(GameContent.drawMessages.size)]
        }

        val subtitle = buildMatchupReason(playerMove, cpuMove, outcome)

        soundEngine.play(SoundEffect.HAND_REVEAL)
        when {
            matchWon -> {
                soundEngine.play(SoundEffect.CONFETTI_POP)
                soundEngine.play(SoundEffect.MATCH_FANFARE)
                hapticManager.trigger(HapticStyle.CELEBRATION_FANFARE)
            }
            outcome == RoundOutcome.WIN -> {
                soundEngine.play(SoundEffect.ROUND_WIN)
                soundEngine.play(SoundEffect.CONFETTI_POP)
                hapticManager.trigger(HapticStyle.WIN_BURST)
            }
            outcome == RoundOutcome.LOSS -> {
                soundEngine.play(SoundEffect.ROUND_LOSS)
                hapticManager.trigger(HapticStyle.LOSS_THUD)
            }
            outcome == RoundOutcome.DRAW -> {
                soundEngine.play(SoundEffect.ROUND_DRAW)
                hapticManager.trigger(HapticStyle.LIGHT_TAP)
            }
        }

        val shouldCelebrate = outcome == RoundOutcome.WIN || matchWon
        val wasMatchSaved = state.matchSaved
        val stageLabel = if (state.mode == GameMode.TOURNAMENT) state.tournamentStage.title else null

        _arenaState.update {
            it.copy(
                phase = if (matchFinished) ArenaPhase.MATCH_COMPLETE else ArenaPhase.REVEAL,
                countdownText = "",
                playerScore = newPlayerScore,
                computerScore = newCpuScore,
                draws = newDraws,
                roundNumber = if (matchFinished) it.roundNumber else it.roundNumber + 1,
                selectedPlayerMove = playerMove,
                computerMove = cpuMove,
                lastOutcome = outcome,
                announcementTitle = title,
                announcementSubtitle = subtitle,
                rockyMood = rockyReaction,
                roundHistory = it.roundHistory + record,
                celebrationTrigger = if (shouldCelebrate) it.celebrationTrigger + 1 else it.celebrationTrigger,
                isGrandVictory = matchWon,
                tournamentChampion = wonWholeTournament,
                fellBehindDuringMatch = fellBehind,
                matchSaved = if (matchFinished) true else it.matchSaved
            )
        }

        roundJob = null

        // Persist round & match atomically (Practice mode does not alter main stats)
        viewModelScope.launch {
            repository.recordRound(
                playerMove = playerMove,
                outcome = outcome,
                isPractice = state.mode == GameMode.PRACTICE
            )

            if (matchFinished && !wasMatchSaved) {
                repository.recordMatchCompleted(
                    mode = state.mode,
                    playerScore = newPlayerScore,
                    computerScore = newCpuScore,
                    draws = newDraws,
                    fellBehind = fellBehind,
                    stageLabel = stageLabel,
                    wonWholeTournament = wonWholeTournament
                )
            }
        }
    }

    fun restartMatchOrNextStage(advanceTournament: Boolean = false) {
        roundJob?.cancel()
        roundJob = null
        val current = _arenaState.value
        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        // If restarting Quick Match with rounds played, archive the casual session cleanly
        if (current.mode == GameMode.QUICK_MATCH &&
            (current.playerScore + current.computerScore + current.draws) > 0 &&
            !current.matchSaved
        ) {
            val snap = current
            viewModelScope.launch {
                repository.recordMatchCompleted(
                    mode = GameMode.QUICK_MATCH,
                    playerScore = snap.playerScore,
                    computerScore = snap.computerScore,
                    draws = snap.draws,
                    fellBehind = snap.fellBehindDuringMatch
                )
            }
        }

        val nextStage = if (advanceTournament && current.mode == GameMode.TOURNAMENT) {
            current.tournamentStage.nextStage() ?: TournamentStage.QUARTERFINAL
        } else {
            TournamentStage.QUARTERFINAL
        }

        _arenaState.value = ArenaUiState(
            mode = current.mode,
            phase = ArenaPhase.READY,
            tournamentStage = nextStage,
            announcementTitle = when (current.mode) {
                GameMode.TOURNAMENT -> "${nextStage.title} vs ${nextStage.opponentName}"
                GameMode.BEST_OF_5 -> "Best of 5 Showdown"
                GameMode.PRACTICE -> "Practice Arena"
                GameMode.QUICK_MATCH -> "Fresh Quick Match"
            },
            announcementSubtitle = when (current.mode) {
                GameMode.TOURNAMENT -> "First to ${nextStage.targetWins} wins advances"
                GameMode.BEST_OF_5 -> "First to 3 wins takes the crown"
                GameMode.PRACTICE -> "Try any strategy — zero stat penalty"
                GameMode.QUICK_MATCH -> "Unlimited rounds — ready when you are!"
            },
            rockyMood = RockyMood.IDLE
        )
    }

    fun onExitArena() {
        roundJob?.cancel()
        roundJob = null
        val current = _arenaState.value
        if (current.mode == GameMode.QUICK_MATCH &&
            (current.playerScore + current.computerScore + current.draws) > 0 &&
            !current.matchSaved
        ) {
            _arenaState.update { it.copy(matchSaved = true) }
            val snap = current
            viewModelScope.launch {
                repository.recordMatchCompleted(
                    mode = GameMode.QUICK_MATCH,
                    playerScore = snap.playerScore,
                    computerScore = snap.computerScore,
                    draws = snap.draws,
                    fellBehind = snap.fellBehindDuringMatch
                )
            }
        }
    }

    fun playButtonClick() {
        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)
    }

    fun updateNickname(name: String) {
        viewModelScope.launch { repository.updateNickname(name) }
    }

    fun updateAvatar(avatar: AvatarOption) {
        playButtonClick()
        viewModelScope.launch { repository.updateAvatar(avatar) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
            if (enabled) soundEngine.play(SoundEffect.BUTTON_TAP)
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        playButtonClick()
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun setSfxVolume(volume: Float) {
        viewModelScope.launch { repository.setSfxVolume(volume) }
    }

    fun setMusicVolume(volume: Float) {
        viewModelScope.launch { repository.setMusicVolume(volume) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
            if (enabled) hapticManager.trigger(HapticStyle.LIGHT_TAP)
        }
    }

    fun setAnimationIntensity(intensity: AnimationIntensity) {
        playButtonClick()
        viewModelScope.launch { repository.setAnimationIntensity(intensity) }
    }

    fun setDarkTheme(dark: Boolean) {
        playButtonClick()
        viewModelScope.launch { repository.setDarkTheme(dark) }
    }

    fun resetStatistics() {
        playButtonClick()
        viewModelScope.launch {
            repository.resetAllStatistics()
            _homeRockyMood.value = RockyMood.IDLE
        }
    }

    // --- FRIENDS BATTLE (LOCAL SAME-PHONE MULTIPLAYER) ---

    fun openFriendsBattleSetup() {
        friendsRoundJob?.cancel()
        friendsRoundJob = null
        secretPlayer1Move = null
        val currentSettings = settings.value
        _friendsState.value = FriendsBattleUiState(
            phase = FriendsBattlePhase.SETUP,
            player1Name = currentSettings.nickname.takeIf { it.isNotBlank() && it != "Challenger" } ?: "Player 1",
            player2Name = "Player 2",
            player1Avatar = currentSettings.avatar,
            player2Avatar = if (currentSettings.avatar == AvatarOption.NEON_FIST) {
                AvatarOption.LIGHTNING_BOLT
            } else {
                AvatarOption.NEON_FIST
            }
        )
    }

    fun updateFriendsSetup(
        player1Name: String? = null,
        player2Name: String? = null,
        player1Avatar: AvatarOption? = null,
        player2Avatar: AvatarOption? = null,
        format: FriendsMatchFormat? = null
    ) {
        _friendsState.update { state ->
            if (state.phase != FriendsBattlePhase.SETUP) return@update state
            state.copy(
                player1Name = player1Name?.take(16) ?: state.player1Name,
                player2Name = player2Name?.take(16) ?: state.player2Name,
                player1Avatar = player1Avatar ?: state.player1Avatar,
                player2Avatar = player2Avatar ?: state.player2Avatar,
                format = format ?: state.format
            )
        }
    }

    fun startFriendsMatch() {
        friendsRoundJob?.cancel()
        friendsRoundJob = null
        secretPlayer1Move = null
        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        _friendsState.update { state ->
            val p1 = state.player1Name.trim().ifBlank { "Player 1" }
            val p2 = state.player2Name.trim().ifBlank { "Player 2" }
            state.copy(
                phase = FriendsBattlePhase.PLAYER_1_TURN,
                player1Name = p1,
                player2Name = p2,
                player1Score = 0,
                player2Score = 0,
                draws = 0,
                roundNumber = 1,
                countdownText = "",
                revealedPlayer1Move = null,
                revealedPlayer2Move = null,
                lastOutcome = null,
                announcementTitle = "$p1's Turn",
                announcementSubtitle = "Pick your move in secret — ${state.format.title} (${state.format.subtitle})",
                rockyMood = RockyMood.IDLE,
                roundHistory = emptyList(),
                celebrationTrigger = 0,
                isGrandVictory = false,
                showFireworks = false,
                matchSaved = false
            )
        }
    }

    fun selectFriendsPlayer1Move(move: RpsMove) {
        val current = _friendsState.value
        if (current.phase != FriendsBattlePhase.PLAYER_1_TURN) return

        secretPlayer1Move = move
        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        _friendsState.update {
            it.copy(
                phase = FriendsBattlePhase.PASS_TO_PLAYER_2,
                revealedPlayer1Move = null,
                revealedPlayer2Move = null,
                lastOutcome = null,
                announcementTitle = "PASS THE PHONE TO PLAYER 2",
                announcementSubtitle = "${it.player1Name}'s move is locked and hidden!",
                rockyMood = RockyMood.COVER_FACE
            )
        }
    }

    fun confirmPassToPlayer2() {
        val current = _friendsState.value
        if (current.phase != FriendsBattlePhase.PASS_TO_PLAYER_2) return

        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        _friendsState.update {
            it.copy(
                phase = FriendsBattlePhase.PLAYER_2_TURN,
                revealedPlayer1Move = null,
                revealedPlayer2Move = null,
                announcementTitle = "${it.player2Name}'s Turn",
                announcementSubtitle = "${it.player1Name} is locked in — make your choice!",
                rockyMood = RockyMood.IDLE
            )
        }
    }

    fun selectFriendsPlayer2Move(move: RpsMove) {
        val current = _friendsState.value
        if (current.phase != FriendsBattlePhase.PLAYER_2_TURN) return
        if (friendsRoundJob?.isActive == true) return
        val p1Move = secretPlayer1Move ?: return

        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        val intensityScale = settings.value.animationIntensity.durationScale
        val beatDelay = (stepDelayMs * intensityScale).toLong().coerceAtLeast(10L)

        friendsRoundJob = viewModelScope.launch {
            _friendsState.update {
                it.copy(
                    phase = FriendsBattlePhase.COUNTDOWN,
                    revealedPlayer1Move = null,
                    revealedPlayer2Move = null,
                    countdownText = "3",
                    announcementTitle = "Revealing Moves...",
                    announcementSubtitle = "3 • 2 • 1 • SHOOT!",
                    rockyMood = RockyMood.IDLE
                )
            }
            soundEngine.play(SoundEffect.COUNTDOWN_TICK)
            hapticManager.trigger(HapticStyle.COUNTDOWN_PULSE)
            delay(beatDelay)

            _friendsState.update { it.copy(countdownText = "2") }
            soundEngine.play(SoundEffect.COUNTDOWN_TICK)
            hapticManager.trigger(HapticStyle.COUNTDOWN_PULSE)
            delay(beatDelay)

            _friendsState.update { it.copy(countdownText = "1") }
            soundEngine.play(SoundEffect.COUNTDOWN_TICK)
            hapticManager.trigger(HapticStyle.COUNTDOWN_PULSE)
            delay(beatDelay)

            _friendsState.update { it.copy(countdownText = "SHOOT!") }
            soundEngine.play(SoundEffect.COUNTDOWN_SHOOT)
            delay((beatDelay * 0.7f).toLong().coerceAtLeast(10L))

            resolveFriendsRound(p1Move = p1Move, p2Move = move)
        }
    }

    private fun resolveFriendsRound(p1Move: RpsMove, p2Move: RpsMove) {
        secretPlayer1Move = null
        val state = _friendsState.value
        val outcome = RpsRules.evaluateRound(p1Move, p2Move)

        val newP1Score = state.player1Score + if (outcome == RoundOutcome.WIN) 1 else 0
        val newP2Score = state.player2Score + if (outcome == RoundOutcome.LOSS) 1 else 0
        val newDraws = state.draws + if (outcome == RoundOutcome.DRAW) 1 else 0

        val record = FriendsRoundRecord(
            roundNumber = state.roundNumber,
            player1Move = p1Move,
            player2Move = p2Move,
            outcome = outcome
        )

        val targetWins = state.format.targetWins
        val matchFinished = newP1Score >= targetWins || newP2Score >= targetWins
        val hasRoundWinner = outcome != RoundOutcome.DRAW

        val roundWinnerName = when (outcome) {
            RoundOutcome.WIN -> state.player1Name
            RoundOutcome.LOSS -> state.player2Name
            RoundOutcome.DRAW -> null
        }
        val roundLoserName = when (outcome) {
            RoundOutcome.WIN -> state.player2Name
            RoundOutcome.LOSS -> state.player1Name
            RoundOutcome.DRAW -> null
        }

        val funnyBanter = when {
            roundWinnerName != null && roundLoserName != null -> {
                val templates = listOf(
                    "$roundWinnerName takes the round! 🎉",
                    "$roundWinnerName read $roundLoserName's mind! 🧠",
                    "Ouch, $roundLoserName! That was rough 😂",
                    "$roundWinnerName is unstoppable right now! 🔥"
                )
                templates[Random.nextInt(templates.size)]
            }
            else -> GameContent.drawMessages[Random.nextInt(GameContent.drawMessages.size)]
        }

        val rockyReaction = when {
            matchFinished -> RockyMood.CELEBRATING
            hasRoundWinner -> RockyMood.HAPPY
            else -> RockyMood.LAUGHING
        }
        _homeRockyMood.value = rockyReaction

        soundEngine.play(SoundEffect.HAND_REVEAL)
        when {
            matchFinished -> {
                soundEngine.play(SoundEffect.CONFETTI_POP)
                soundEngine.play(SoundEffect.MATCH_FANFARE)
                hapticManager.trigger(HapticStyle.CELEBRATION_FANFARE)
            }
            hasRoundWinner -> {
                soundEngine.play(SoundEffect.ROUND_WIN)
                soundEngine.play(SoundEffect.CONFETTI_POP)
                hapticManager.trigger(HapticStyle.WIN_BURST)
            }
            else -> {
                soundEngine.play(SoundEffect.ROUND_DRAW)
                hapticManager.trigger(HapticStyle.LIGHT_TAP)
            }
        }

        val wasMatchSaved = state.matchSaved
        _friendsState.update {
            it.copy(
                phase = if (matchFinished) FriendsBattlePhase.MATCH_COMPLETE else FriendsBattlePhase.ROUND_REVEAL,
                countdownText = "",
                player1Score = newP1Score,
                player2Score = newP2Score,
                draws = newDraws,
                revealedPlayer1Move = p1Move,
                revealedPlayer2Move = p2Move,
                lastOutcome = outcome,
                announcementTitle = funnyBanter,
                announcementSubtitle = buildMatchupReason(p1Move, p2Move, outcome),
                rockyMood = rockyReaction,
                roundHistory = it.roundHistory + record,
                celebrationTrigger = if (hasRoundWinner || matchFinished) it.celebrationTrigger + 1 else it.celebrationTrigger,
                isGrandVictory = matchFinished,
                showFireworks = hasRoundWinner || matchFinished,
                matchSaved = if (matchFinished) true else it.matchSaved
            )
        }

        friendsRoundJob = null

        viewModelScope.launch {
            repository.recordFriendsRound(
                player1Move = p1Move,
                player2Move = p2Move,
                outcome = outcome
            )
            if (matchFinished && !wasMatchSaved) {
                repository.recordFriendsMatchCompleted(
                    player1Name = state.player1Name,
                    player2Name = state.player2Name,
                    player1Avatar = state.player1Avatar,
                    player2Avatar = state.player2Avatar,
                    format = state.format,
                    player1Score = newP1Score,
                    player2Score = newP2Score,
                    draws = newDraws
                )
            }
        }
    }

    fun nextFriendsRound() {
        val current = _friendsState.value
        if (current.phase != FriendsBattlePhase.ROUND_REVEAL) return

        secretPlayer1Move = null
        soundEngine.play(SoundEffect.BUTTON_TAP)
        hapticManager.trigger(HapticStyle.LIGHT_TAP)

        _friendsState.update {
            it.copy(
                phase = FriendsBattlePhase.PLAYER_1_TURN,
                roundNumber = it.roundNumber + 1,
                revealedPlayer1Move = null,
                revealedPlayer2Move = null,
                lastOutcome = null,
                announcementTitle = "${it.player1Name}'s Turn",
                announcementSubtitle = "Pass to ${it.player1Name} — pick your move in secret!",
                rockyMood = RockyMood.IDLE
            )
        }
    }

    fun playFriendsAgain() {
        startFriendsMatch()
    }

    fun backToFriendsSetup() {
        friendsRoundJob?.cancel()
        friendsRoundJob = null
        secretPlayer1Move = null
        playButtonClick()
        _friendsState.update {
            it.copy(
                phase = FriendsBattlePhase.SETUP,
                player1Score = 0,
                player2Score = 0,
                draws = 0,
                roundNumber = 1,
                revealedPlayer1Move = null,
                revealedPlayer2Move = null,
                lastOutcome = null,
                roundHistory = emptyList(),
                matchSaved = false
            )
        }
    }

    fun onExitFriendsBattle() {
        friendsRoundJob?.cancel()
        friendsRoundJob = null
        secretPlayer1Move = null
    }

    private fun buildMatchupReason(player: RpsMove, cpu: RpsMove, outcome: RoundOutcome): String {
        if (outcome == RoundOutcome.DRAW) return "Both threw ${player.label.lowercase().replaceFirstChar { it.uppercase() }}"
        return when (player to cpu) {
            RpsMove.ROCK to RpsMove.SCISSORS -> "Rock crushes Scissors!"
            RpsMove.PAPER to RpsMove.ROCK -> "Paper wraps Rock!"
            RpsMove.SCISSORS to RpsMove.PAPER -> "Scissors slice Paper!"
            RpsMove.SCISSORS to RpsMove.ROCK -> "Rock crushes Scissors!"
            RpsMove.ROCK to RpsMove.PAPER -> "Paper wraps Rock!"
            else -> "Scissors slice Paper!"
        }
    }

    class Factory(
        private val repository: GameRepository,
        private val soundEngine: SoundEngine,
        private val hapticManager: HapticManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RoyaleViewModel(repository, soundEngine, hapticManager) as T
        }
    }
}
