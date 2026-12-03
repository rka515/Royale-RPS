package com.example.data

import com.example.data.local.FriendsMatchHistoryEntity
import com.example.data.local.FriendsStatsEntity
import com.example.data.local.GameStatsDao
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.PlayerStatsEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserSettings
import com.example.model.AchievementProgress
import com.example.model.AnimationIntensity
import com.example.model.AvatarOption
import com.example.model.FriendsMatchFormat
import com.example.model.GameContent
import com.example.model.GameMode
import com.example.model.RoundOutcome
import com.example.model.RpsMove
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class PlayerDashboardStats(
    val raw: PlayerStatsEntity = PlayerStatsEntity(),
    val winPercentage: Float = 0f,
    val mostSelectedMove: RpsMove? = null,
    val mostSuccessfulMove: RpsMove? = null,
    val achievements: List<AchievementProgress> = emptyList(),
    val unlockedCount: Int = 0
)

class GameRepository(
    private val statsDao: GameStatsDao,
    private val preferencesManager: PreferencesManager
) {
    private val writeMutex = Mutex()

    val settingsFlow: Flow<UserSettings> = preferencesManager.settingsFlow

    val dashboardStatsFlow: Flow<PlayerDashboardStats> = statsDao.observeStats().map { entity ->
        val stats = entity ?: PlayerStatsEntity()
        buildDashboardStats(stats)
    }

    val recentMatchesFlow: Flow<List<MatchHistoryEntity>> = statsDao.observeRecentMatches()

    val friendsStatsFlow: Flow<FriendsStatsEntity> = statsDao.observeFriendsStats().map { entity ->
        entity ?: FriendsStatsEntity()
    }

    val friendsMatchesFlow: Flow<List<FriendsMatchHistoryEntity>> = statsDao.observeFriendsMatches()

    suspend fun recordRound(
        playerMove: RpsMove,
        outcome: RoundOutcome,
        isPractice: Boolean
    ) {
        if (isPractice) return
        writeMutex.withLock {
            val current = statsDao.getStatsOnce() ?: PlayerStatsEntity()
            val newStreak = when (outcome) {
                RoundOutcome.WIN -> current.currentStreak + 1
                RoundOutcome.LOSS -> 0
                RoundOutcome.DRAW -> current.currentStreak
            }
            val newBest = maxOf(current.bestStreak, newStreak)

            val beforeAchievements = computeAchievements(current)
            val preBonus = current.copy(
                totalRounds = current.totalRounds + 1,
                totalWins = current.totalWins + if (outcome == RoundOutcome.WIN) 1 else 0,
                totalLosses = current.totalLosses + if (outcome == RoundOutcome.LOSS) 1 else 0,
                totalDraws = current.totalDraws + if (outcome == RoundOutcome.DRAW) 1 else 0,
                currentStreak = newStreak,
                bestStreak = newBest,
                rockSelected = current.rockSelected + if (playerMove == RpsMove.ROCK) 1 else 0,
                paperSelected = current.paperSelected + if (playerMove == RpsMove.PAPER) 1 else 0,
                scissorsSelected = current.scissorsSelected + if (playerMove == RpsMove.SCISSORS) 1 else 0,
                rockWins = current.rockWins + if (playerMove == RpsMove.ROCK && outcome == RoundOutcome.WIN) 1 else 0,
                paperWins = current.paperWins + if (playerMove == RpsMove.PAPER && outcome == RoundOutcome.WIN) 1 else 0,
                scissorsWins = current.scissorsWins + if (playerMove == RpsMove.SCISSORS && outcome == RoundOutcome.WIN) 1 else 0,
                xpPoints = current.xpPoints + when (outcome) {
                    RoundOutcome.WIN -> 25
                    RoundOutcome.DRAW -> 5
                    RoundOutcome.LOSS -> 2
                }
            )
            val afterAchievements = computeAchievements(preBonus)
            val newlyUnlockedXp = afterAchievements
                .zip(beforeAchievements)
                .sumOf { (after, before) ->
                    if (after.unlocked && !before.unlocked) after.def.xpReward else 0
                }
            val updated = if (newlyUnlockedXp > 0) {
                preBonus.copy(xpPoints = preBonus.xpPoints + newlyUnlockedXp)
            } else {
                preBonus
            }
            statsDao.upsertStats(updated)
        }
    }

    suspend fun recordMatchCompleted(
        mode: GameMode,
        playerScore: Int,
        computerScore: Int,
        draws: Int,
        fellBehind: Boolean,
        stageLabel: String? = null,
        wonWholeTournament: Boolean = false
    ) {
        if (mode == GameMode.PRACTICE) return
        if (playerScore == 0 && computerScore == 0 && draws == 0) return

        val outcome = when {
            playerScore > computerScore -> RoundOutcome.WIN
            playerScore < computerScore -> RoundOutcome.LOSS
            else -> RoundOutcome.DRAW
        }

        writeMutex.withLock {
            val current = statsDao.getStatsOnce() ?: PlayerStatsEntity()
            val didWin = outcome == RoundOutcome.WIN
            val isPerfect = didWin && computerScore == 0
            val isComeback = didWin && fellBehind

            val beforeUnlocked = computeAchievements(current).count { it.unlocked }
            val preBonus = current.copy(
                totalMatches = current.totalMatches + 1,
                matchesWon = current.matchesWon + if (didWin) 1 else 0,
                comebackWins = current.comebackWins + if (isComeback) 1 else 0,
                perfectWins = current.perfectWins + if (isPerfect) 1 else 0,
                tournamentsWon = current.tournamentsWon + if (wonWholeTournament) 1 else 0,
                xpPoints = current.xpPoints +
                    (if (didWin) 100 else 20) +
                    (if (wonWholeTournament) 250 else 0)
            )

            // Award achievement XP delta for newly unlocked achievements
            val afterAchievements = computeAchievements(preBonus)
            val newlyUnlockedXp = afterAchievements
                .zip(computeAchievements(current))
                .sumOf { (after, before) ->
                    if (after.unlocked && !before.unlocked) after.def.xpReward else 0
                }
            val finalStats = if (newlyUnlockedXp > 0 || afterAchievements.count { it.unlocked } > beforeUnlocked) {
                preBonus.copy(xpPoints = preBonus.xpPoints + newlyUnlockedXp)
            } else {
                preBonus
            }

            statsDao.upsertStats(finalStats)
            statsDao.insertMatch(
                MatchHistoryEntity(
                    mode = mode.title,
                    playerScore = playerScore,
                    computerScore = computerScore,
                    draws = draws,
                    outcome = outcome.name,
                    stageLabel = stageLabel
                )
            )
        }
    }

    suspend fun recordFriendsRound(
        player1Move: RpsMove,
        player2Move: RpsMove,
        outcome: RoundOutcome
    ) {
        writeMutex.withLock {
            val current = statsDao.getFriendsStatsOnce() ?: FriendsStatsEntity()
            val rockCount = (if (player1Move == RpsMove.ROCK) 1 else 0) + (if (player2Move == RpsMove.ROCK) 1 else 0)
            val paperCount = (if (player1Move == RpsMove.PAPER) 1 else 0) + (if (player2Move == RpsMove.PAPER) 1 else 0)
            val scissorsCount = (if (player1Move == RpsMove.SCISSORS) 1 else 0) + (if (player2Move == RpsMove.SCISSORS) 1 else 0)

            val updated = current.copy(
                totalRounds = current.totalRounds + 1,
                player1Wins = current.player1Wins + if (outcome == RoundOutcome.WIN) 1 else 0,
                player2Wins = current.player2Wins + if (outcome == RoundOutcome.LOSS) 1 else 0,
                totalDraws = current.totalDraws + if (outcome == RoundOutcome.DRAW) 1 else 0,
                rockPlayed = current.rockPlayed + rockCount,
                paperPlayed = current.paperPlayed + paperCount,
                scissorsPlayed = current.scissorsPlayed + scissorsCount
            )
            statsDao.upsertFriendsStats(updated)
        }
    }

    suspend fun recordFriendsMatchCompleted(
        player1Name: String,
        player2Name: String,
        player1Avatar: AvatarOption,
        player2Avatar: AvatarOption,
        format: FriendsMatchFormat,
        player1Score: Int,
        player2Score: Int,
        draws: Int
    ) {
        if (player1Score == 0 && player2Score == 0 && draws == 0) return
        val winnerName = when {
            player1Score > player2Score -> player1Name
            player2Score > player1Score -> player2Name
            else -> "Draw"
        }
        writeMutex.withLock {
            val current = statsDao.getFriendsStatsOnce() ?: FriendsStatsEntity()
            statsDao.upsertFriendsStats(
                current.copy(totalMatches = current.totalMatches + 1)
            )
            statsDao.insertFriendsMatch(
                FriendsMatchHistoryEntity(
                    player1Name = player1Name,
                    player2Name = player2Name,
                    player1Avatar = player1Avatar.id,
                    player2Avatar = player2Avatar.id,
                    formatLabel = format.title,
                    player1Score = player1Score,
                    player2Score = player2Score,
                    draws = draws,
                    winnerName = winnerName
                )
            )
        }
    }

    suspend fun resetAllStatistics() {
        writeMutex.withLock {
            statsDao.clearStats()
            statsDao.clearHistory()
            statsDao.clearFriendsStats()
            statsDao.clearFriendsHistory()
        }
    }

    suspend fun updateNickname(nickname: String) = preferencesManager.updateNickname(nickname)
    suspend fun updateAvatar(avatar: AvatarOption) = preferencesManager.updateAvatar(avatar)
    suspend fun setSoundEnabled(enabled: Boolean) = preferencesManager.setSoundEnabled(enabled)
    suspend fun setMusicEnabled(enabled: Boolean) = preferencesManager.setMusicEnabled(enabled)
    suspend fun setSfxVolume(volume: Float) = preferencesManager.setSfxVolume(volume)
    suspend fun setMusicVolume(volume: Float) = preferencesManager.setMusicVolume(volume)
    suspend fun setHapticsEnabled(enabled: Boolean) = preferencesManager.setHapticsEnabled(enabled)
    suspend fun setAnimationIntensity(intensity: AnimationIntensity) =
        preferencesManager.setAnimationIntensity(intensity)
    suspend fun setDarkTheme(dark: Boolean) = preferencesManager.setDarkTheme(dark)

    companion object {
        fun buildDashboardStats(stats: PlayerStatsEntity): PlayerDashboardStats {
            val decided = stats.totalWins + stats.totalLosses
            val winPct = if (decided > 0) (stats.totalWins.toFloat() / decided.toFloat()) * 100f else 0f

            val selections = listOf(
                RpsMove.ROCK to stats.rockSelected,
                RpsMove.PAPER to stats.paperSelected,
                RpsMove.SCISSORS to stats.scissorsSelected
            )
            val mostSelected = selections.maxByOrNull { it.second }?.takeIf { it.second > 0 }?.first

            val winsByMove = listOf(
                RpsMove.ROCK to stats.rockWins,
                RpsMove.PAPER to stats.paperWins,
                RpsMove.SCISSORS to stats.scissorsWins
            )
            val mostSuccessful = winsByMove.maxByOrNull { it.second }?.takeIf { it.second > 0 }?.first

            val achievements = computeAchievements(stats)
            return PlayerDashboardStats(
                raw = stats,
                winPercentage = winPct,
                mostSelectedMove = mostSelected,
                mostSuccessfulMove = mostSuccessful,
                achievements = achievements,
                unlockedCount = achievements.count { it.unlocked }
            )
        }

        fun computeAchievements(stats: PlayerStatsEntity): List<AchievementProgress> {
            return GameContent.achievements.map { def ->
                val current = when (def.id) {
                    "first_victory" -> stats.totalWins
                    "lucky_seven" -> stats.totalWins
                    "unbeatable" -> stats.matchesWon
                    "comeback_king" -> stats.comebackWins
                    "perfect_player" -> stats.perfectWins
                    "rock_master" -> stats.rockWins
                    "paper_champion" -> stats.paperWins
                    "scissor_legend" -> stats.scissorsWins
                    else -> 0
                }
                AchievementProgress(
                    def = def,
                    current = current.coerceAtMost(def.target),
                    unlocked = current >= def.target
                )
            }
        }
    }
}
