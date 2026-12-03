package com.example.model

import kotlin.random.Random

enum class RpsMove(val label: String, val emoji: String) {
    ROCK("ROCK", "✊"),
    PAPER("PAPER", "✋"),
    SCISSORS("SCISSORS", "✌️")
}

enum class RoundOutcome {
    WIN,
    LOSS,
    DRAW
}

enum class GameMode(val title: String, val subtitle: String, val targetWins: Int?, val maxRounds: Int?) {
    QUICK_MATCH("Quick Match", "Unlimited casual rounds", null, null),
    BEST_OF_5("Best of 5", "First to 3 wins takes the crown", 3, 5),
    TOURNAMENT("Tournament", "3-stage knockout championship", 2, 3),
    PRACTICE("Practice Mode", "Zero-pressure training arena", null, null)
}

enum class AnimationIntensity(val label: String, val particleMultiplier: Float, val durationScale: Float) {
    LOW("Low", 0.35f, 0.7f),
    NORMAL("Normal", 1.0f, 1.0f),
    HIGH("High", 1.6f, 1.15f)
}

enum class RockyMood {
    IDLE,
    HAPPY,
    SHOCKED,
    LAUGHING,
    CELEBRATING,
    FALL_DOWN,
    CONFUSED,
    COVER_FACE,
    SARCASTIC_THUMBS_UP
}

enum class AvatarOption(val id: String, val label: String) {
    NEON_FIST("neon_fist", "Emerald Fist"),
    CROWN_ACE("crown_ace", "Royale Crown"),
    CYBER_VISOR("cyber_visor", "Neon Ace"),
    LIGHTNING_BOLT("lightning_bolt", "Volt Striker"),
    TROPHY_STAR("trophy_star", "Grand Star");

    companion object {
        fun fromId(id: String): AvatarOption = entries.firstOrNull { it.id == id } ?: CROWN_ACE
    }
}

object RpsRules {
    fun evaluateRound(player: RpsMove, computer: RpsMove): RoundOutcome {
        if (player == computer) return RoundOutcome.DRAW
        return when (player) {
            RpsMove.ROCK -> if (computer == RpsMove.SCISSORS) RoundOutcome.WIN else RoundOutcome.LOSS
            RpsMove.PAPER -> if (computer == RpsMove.ROCK) RoundOutcome.WIN else RoundOutcome.LOSS
            RpsMove.SCISSORS -> if (computer == RpsMove.PAPER) RoundOutcome.WIN else RoundOutcome.LOSS
        }
    }

    fun randomMove(random: Random = Random.Default): RpsMove {
        val moves = RpsMove.entries
        return moves[random.nextInt(moves.size)]
    }
}

data class RoundRecord(
    val roundNumber: Int,
    val playerMove: RpsMove,
    val computerMove: RpsMove,
    val outcome: RoundOutcome
)

enum class FriendsMatchFormat(val title: String, val subtitle: String, val targetWins: Int) {
    BEST_OF_5("Best of 5", "First to 3 wins", 3),
    BEST_OF_10("Best of 10", "First to 6 wins", 6)
}

data class FriendsRoundRecord(
    val roundNumber: Int,
    val player1Move: RpsMove,
    val player2Move: RpsMove,
    val outcome: RoundOutcome // WIN = Player 1 won, LOSS = Player 2 won, DRAW = Draw
)

enum class TournamentStage(val stageIndex: Int, val title: String, val opponentName: String, val targetWins: Int) {
    QUARTERFINAL(0, "Quarterfinal", "Volt Bot", 2),
    SEMIFINAL(1, "Semifinal", "Jade Viper", 2),
    FINAL(2, "Grand Final", "Grandmaster Rex", 3);

    fun nextStage(): TournamentStage? = entries.getOrNull(stageIndex + 1)
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val xpReward: Int,
    val iconKey: String
)

data class AchievementProgress(
    val def: AchievementDef,
    val current: Int,
    val unlocked: Boolean
) {
    val progressFraction: Float
        get() = if (def.target <= 0) 1f else (current.toFloat() / def.target.toFloat()).coerceIn(0f, 1f)
}

object GameContent {
    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_victory",
            title = "First Victory",
            description = "Win your first round",
            target = 1,
            xpReward = 50,
            iconKey = "star"
        ),
        AchievementDef(
            id = "lucky_seven",
            title = "Lucky Seven",
            description = "Win 7 rounds total",
            target = 7,
            xpReward = 150,
            iconKey = "seven"
        ),
        AchievementDef(
            id = "unbeatable",
            title = "Unbeatable",
            description = "Win 5 matches",
            target = 5,
            xpReward = 300,
            iconKey = "crown"
        ),
        AchievementDef(
            id = "comeback_king",
            title = "Comeback King",
            description = "Win a match after falling behind",
            target = 1,
            xpReward = 250,
            iconKey = "bolt"
        ),
        AchievementDef(
            id = "perfect_player",
            title = "Perfect Player",
            description = "Win a match without losing a round",
            target = 1,
            xpReward = 300,
            iconKey = "shield"
        ),
        AchievementDef(
            id = "rock_master",
            title = "Rock Master",
            description = "Win using Rock 10 times",
            target = 10,
            xpReward = 200,
            iconKey = "rock"
        ),
        AchievementDef(
            id = "paper_champion",
            title = "Paper Champion",
            description = "Win using Paper 10 times",
            target = 10,
            xpReward = 200,
            iconKey = "paper"
        ),
        AchievementDef(
            id = "scissor_legend",
            title = "Scissor Legend",
            description = "Win using Scissors 10 times",
            target = 10,
            xpReward = 200,
            iconKey = "scissors"
        )
    )

    val funFacts: List<String> = listOf(
        "The game is known as Jan-Ken in Japan, where it became wildly popular in the 19th century.",
        "Rock Paper Scissors is used around the world to settle everyday debates and even official tiebreakers!",
        "Your opponent might be more predictable than you think — humans rarely pick the same move three times in a row.",
        "Statistically, Rock is the most common opening throw for beginners, making Paper a clever first move.",
        "Scissors is thrown slightly less often than Rock or Paper in casual play — about 29.6% of the time.",
        "In 2005, two Japanese art auction houses used Rock Paper Scissors to decide who would sell a $20 million collection.",
        "World Rock Paper Scissors championships feature real strategy, psychology, and pattern reading.",
        "Players who just won a round tend to repeat their winning throw on the very next turn!",
        "Players who just lost often subconsciously switch to whatever move would have beaten what they just saw.",
        "The earliest version of a hand-gesture game dates back over 2,000 years to the Han Dynasty in China."
    )

    val losingMessages: List<String> = listOf(
        "Ouch! That was embarrassing 😂",
        "Even my grandma plays better!",
        "Rocky needs a moment to recover!",
        "The computer is showing off now!",
        "That move was... interesting 💀",
        "Don't worry, legends lose too!",
        "The computer read your mind!",
        "Your fingers need a training session!"
    )

    val drawMessages: List<String> = listOf(
        "Great minds think alike!",
        "Mirror match! Try again!",
        "Deadlock! Break the tie!",
        "Same wavelength! Nobody scores!"
    )

    val winMessages: List<String> = listOf(
        "YOU WIN!",
        "CRUSHED IT!",
        "CLEAN STRIKE!",
        "UNSTOPPABLE!",
        "MASTER MOVE!"
    )

    val motivationalMessages: List<String> = listOf(
        "Stay sharp — every champion started with one bold throw.",
        "Mix up your rhythm to keep the CPU guessing!",
        "Ready for a Best of 5 showdown or the Royale Tournament?",
        "Trust your instincts, then surprise yourself!"
    )

    val funnyRockyLossMoods: List<RockyMood> = listOf(
        RockyMood.SHOCKED,
        RockyMood.FALL_DOWN,
        RockyMood.CONFUSED,
        RockyMood.COVER_FACE,
        RockyMood.SARCASTIC_THUMBS_UP
    )
}
