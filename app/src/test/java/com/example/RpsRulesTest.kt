package com.example

import com.example.data.GameRepository
import com.example.data.local.PlayerStatsEntity
import com.example.model.RoundOutcome
import com.example.model.RpsMove
import com.example.model.RpsRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RpsRulesTest {

    @Test
    fun `rock vs paper results in loss for player`() {
        assertEquals(RoundOutcome.LOSS, RpsRules.evaluateRound(RpsMove.ROCK, RpsMove.PAPER))
        assertEquals(RoundOutcome.WIN, RpsRules.evaluateRound(RpsMove.PAPER, RpsMove.ROCK))
    }

    @Test
    fun `paper vs scissors results in loss for player`() {
        assertEquals(RoundOutcome.LOSS, RpsRules.evaluateRound(RpsMove.PAPER, RpsMove.SCISSORS))
        assertEquals(RoundOutcome.WIN, RpsRules.evaluateRound(RpsMove.SCISSORS, RpsMove.PAPER))
    }

    @Test
    fun `scissors vs rock results in loss for player`() {
        assertEquals(RoundOutcome.LOSS, RpsRules.evaluateRound(RpsMove.SCISSORS, RpsMove.ROCK))
        assertEquals(RoundOutcome.WIN, RpsRules.evaluateRound(RpsMove.ROCK, RpsMove.SCISSORS))
    }

    @Test
    fun `all three draw combinations return draw`() {
        assertEquals(RoundOutcome.DRAW, RpsRules.evaluateRound(RpsMove.ROCK, RpsMove.ROCK))
        assertEquals(RoundOutcome.DRAW, RpsRules.evaluateRound(RpsMove.PAPER, RpsMove.PAPER))
        assertEquals(RoundOutcome.DRAW, RpsRules.evaluateRound(RpsMove.SCISSORS, RpsMove.SCISSORS))
    }

    @Test
    fun `computer move selection is fairly distributed`() {
        val rng = Random(12345)
        val counts = mutableMapOf(
            RpsMove.ROCK to 0,
            RpsMove.PAPER to 0,
            RpsMove.SCISSORS to 0
        )
        repeat(3000) {
            val move = RpsRules.randomMove(rng)
            counts[move] = (counts[move] ?: 0) + 1
        }
        // Expect roughly 1000 each (+/- 150)
        RpsMove.entries.forEach { move ->
            val count = counts[move] ?: 0
            assertTrue("Move $move count $count out of fair bounds", count in 850..1150)
        }
    }

    @Test
    fun `achievements unlock at exact targets`() {
        val stats = PlayerStatsEntity(
            totalWins = 7,
            matchesWon = 5,
            comebackWins = 1,
            perfectWins = 1,
            rockWins = 10,
            paperWins = 9,
            scissorsWins = 10
        )
        val achievements = GameRepository.computeAchievements(stats).associateBy { it.def.id }
        assertTrue(achievements["first_victory"]!!.unlocked)
        assertTrue(achievements["lucky_seven"]!!.unlocked)
        assertTrue(achievements["unbeatable"]!!.unlocked)
        assertTrue(achievements["comeback_king"]!!.unlocked)
        assertTrue(achievements["perfect_player"]!!.unlocked)
        assertTrue(achievements["rock_master"]!!.unlocked)
        assertEquals(false, achievements["paper_champion"]!!.unlocked)
        assertEquals(9, achievements["paper_champion"]!!.current)
        assertTrue(achievements["scissor_legend"]!!.unlocked)
    }
}
