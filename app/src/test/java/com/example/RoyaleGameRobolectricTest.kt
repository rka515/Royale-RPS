package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.HapticManager
import com.example.audio.SoundEngine
import com.example.data.GameRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.RoyaleDatabase
import com.example.model.GameMode
import com.example.model.RoundOutcome
import com.example.model.RpsMove
import com.example.model.TournamentStage
import com.example.ui.ArenaPhase
import com.example.ui.RoyaleViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoyaleGameRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: RoyaleDatabase
    private lateinit var repository: GameRepository
    private lateinit var soundEngine: SoundEngine
    private lateinit var hapticManager: HapticManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, RoyaleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GameRepository(db.gameStatsDao(), PreferencesManager(context))
        soundEngine = SoundEngine(context)
        hapticManager = HapticManager(context)
    }

    @After
    fun tearDown() {
        soundEngine.release()
        db.close()
    }

    @Test
    fun `practice mode does not affect saved stats while normal rounds persist`() = runBlocking {
        repository.recordRound(RpsMove.ROCK, RoundOutcome.WIN, isPractice = true)
        var stats = repository.dashboardStatsFlow.first()
        assertEquals(0, stats.raw.totalRounds)
        assertEquals(0, stats.raw.totalWins)

        repository.recordRound(RpsMove.ROCK, RoundOutcome.WIN, isPractice = false)
        repository.recordRound(RpsMove.PAPER, RoundOutcome.DRAW, isPractice = false)
        stats = repository.dashboardStatsFlow.first()
        assertEquals(2, stats.raw.totalRounds)
        assertEquals(1, stats.raw.totalWins)
        assertEquals(1, stats.raw.totalDraws)
        assertEquals(1, stats.raw.currentStreak)

        repository.resetAllStatistics()
        val cleared = repository.dashboardStatsFlow.first()
        assertEquals(0, cleared.raw.totalRounds)
        assertEquals(0, cleared.raw.totalWins)
    }

    @Test
    fun `best of 5 ignores draws for win count, prevents double taps, and ends at 3 wins`() {
        val scriptedCpuMoves = ArrayDeque(
            listOf(
                RpsMove.ROCK,      // Round 1: Player ROCK vs ROCK -> DRAW
                RpsMove.SCISSORS,  // Round 2: Player ROCK vs SCISSORS -> WIN (1-0)
                RpsMove.SCISSORS,  // Round 3: Player ROCK vs SCISSORS -> WIN (2-0)
                RpsMove.SCISSORS   // Round 4: Player ROCK vs SCISSORS -> WIN (3-0 -> MATCH_COMPLETE)
            )
        )
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            moveSelector = { scriptedCpuMoves.removeFirst() },
            stepDelayMs = 15L
        )
        viewModel.startMode(GameMode.BEST_OF_5)

        // Round 1: Draw (double tap should only trigger once)
        viewModel.playMove(RpsMove.ROCK)
        viewModel.playMove(RpsMove.PAPER) // ignored while in countdown
        waitUntilPhase(viewModel, ArenaPhase.REVEAL)
        assertEquals(0, viewModel.arenaState.value.playerScore)
        assertEquals(0, viewModel.arenaState.value.computerScore)
        assertEquals(1, viewModel.arenaState.value.draws)

        // Rounds 2, 3, 4 -> Wins to 3
        viewModel.playMove(RpsMove.ROCK)
        waitUntilPhase(viewModel, ArenaPhase.REVEAL)
        assertEquals(1, viewModel.arenaState.value.playerScore)

        viewModel.playMove(RpsMove.ROCK)
        waitUntilPhase(viewModel, ArenaPhase.REVEAL)
        assertEquals(2, viewModel.arenaState.value.playerScore)

        viewModel.playMove(RpsMove.ROCK)
        waitUntilPhase(viewModel, ArenaPhase.MATCH_COMPLETE)
        assertEquals(3, viewModel.arenaState.value.playerScore)
        assertTrue(viewModel.arenaState.value.isGrandVictory)
    }

    @Test
    fun `tournament progresses through quarterfinal semifinal and grand final`() {
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            moveSelector = { RpsMove.SCISSORS },
            stepDelayMs = 10L
        )
        viewModel.startMode(GameMode.TOURNAMENT)
        assertEquals(TournamentStage.QUARTERFINAL, viewModel.arenaState.value.tournamentStage)

        // Win Quarterfinal (first to 2)
        repeat(2) { idx ->
            viewModel.playMove(RpsMove.ROCK)
            waitUntilPhase(viewModel, if (idx == 0) ArenaPhase.REVEAL else ArenaPhase.MATCH_COMPLETE)
        }
        assertFalse(viewModel.arenaState.value.tournamentChampion)

        // Advance to Semifinal (first to 2)
        viewModel.restartMatchOrNextStage(advanceTournament = true)
        assertEquals(TournamentStage.SEMIFINAL, viewModel.arenaState.value.tournamentStage)
        repeat(2) { idx ->
            viewModel.playMove(RpsMove.ROCK)
            waitUntilPhase(viewModel, if (idx == 0) ArenaPhase.REVEAL else ArenaPhase.MATCH_COMPLETE)
        }

        // Advance to Grand Final (first to 3)
        viewModel.restartMatchOrNextStage(advanceTournament = true)
        assertEquals(TournamentStage.FINAL, viewModel.arenaState.value.tournamentStage)
        repeat(3) { idx ->
            viewModel.playMove(RpsMove.ROCK)
            waitUntilPhase(viewModel, if (idx < 2) ArenaPhase.REVEAL else ArenaPhase.MATCH_COMPLETE)
        }
        assertTrue(viewModel.arenaState.value.tournamentChampion)
    }

    @Test
    fun `compose navigation flows across home arena stats achievements and settings`() {
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            moveSelector = { RpsMove.SCISSORS },
            stepDelayMs = 10L
        )

        composeRule.setContent {
            RoyaleAppRoot(viewModel = viewModel, startDestination = RoyaleRoutes.HOME)
        }
        composeRule.waitForIdle()

        // Home screen displays logo, Play Now, modes, and fun fact
        composeRule.onNodeWithTag("play_now_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mode_best_of_5").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("fun_fact_card").performScrollTo().assertIsDisplayed()

        // Navigate to Settings and toggle Sound
        composeRule.onNodeWithTag("home_settings_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_sound").performClick()
        composeRule.onNodeWithTag("settings_back_button").performClick()
        composeRule.waitForIdle()

        // Navigate to Achievements
        composeRule.onNodeWithTag("home_achievements_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ACHIEVEMENTS").assertIsDisplayed()
        composeRule.onNodeWithText("First Victory").assertIsDisplayed()
        composeRule.onNodeWithTag("achievements_back_button").performClick()
        composeRule.waitForIdle()

        // Navigate to Stats
        composeRule.onNodeWithTag("home_stats_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("STATISTICS").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_back_button").performClick()
        composeRule.waitForIdle()

        // Enter Arena via PLAY NOW and tap ROCK
        composeRule.onNodeWithTag("play_now_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("choice_rock").performScrollTo().assertIsDisplayed().performClick()
        waitUntilPhase(viewModel, ArenaPhase.REVEAL)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_score_text").performScrollTo().assertIsDisplayed().assertTextEquals("1")

        // Navigate back to Home (scroll to top bar button first after scrolling down to score/choices)
        composeRule.onNodeWithTag("arena_back_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("play_now_button").performScrollTo().assertIsDisplayed()

        // Stats screen switches between Solo and Friends tabs
        composeRule.onNodeWithTag("home_stats_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stats_tab_friends").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("FRIENDS BATTLE SUMMARY").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_tab_solo").performClick()
        composeRule.onNodeWithTag("stats_back_button").performClick()
        composeRule.waitForIdle()

        // Settings Reset Statistics confirmation flow clears stats
        composeRule.onNodeWithTag("home_settings_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reset_stats_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_reset_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_back_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("play_now_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `comeback king achievement and quick match archive persist accurately`() = runBlocking {
        // Script: lose round 1 (0-1), then win 3 rounds (3-1) -> Comeback King unlocked
        val scriptedCpu = ArrayDeque(
            listOf(
                RpsMove.PAPER,     // Player ROCK loses (0-1)
                RpsMove.SCISSORS,  // Player ROCK wins (1-1)
                RpsMove.SCISSORS,  // Player ROCK wins (2-1)
                RpsMove.SCISSORS,  // Player ROCK wins (3-1 -> Match Complete)
                RpsMove.SCISSORS   // Quick Match round 1 win
            )
        )
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            moveSelector = { scriptedCpu.removeFirst() },
            stepDelayMs = 10L
        )

        viewModel.startMode(GameMode.BEST_OF_5)
        repeat(4) { idx ->
            viewModel.playMove(RpsMove.ROCK)
            waitUntilPhase(viewModel, if (idx < 3) ArenaPhase.REVEAL else ArenaPhase.MATCH_COMPLETE)
        }

        // Quick match: play 1 round then exit -> must archive session to match_history
        viewModel.startMode(GameMode.QUICK_MATCH)
        viewModel.playMove(RpsMove.ROCK)
        waitUntilPhase(viewModel, ArenaPhase.REVEAL)
        viewModel.onExitArena()

        val deadline = System.currentTimeMillis() + 3000L
        while (repository.recentMatchesFlow.first().size < 2 && System.currentTimeMillis() < deadline) {
            ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            Thread.sleep(15L)
        }

        val stats = repository.dashboardStatsFlow.first()
        val achievements = stats.achievements.associateBy { it.def.id }
        assertEquals(2, stats.raw.totalMatches)
        assertEquals(2, stats.raw.matchesWon)
        assertTrue(achievements["comeback_king"]!!.unlocked)
        assertTrue(achievements["perfect_player"]!!.unlocked)
        assertTrue(achievements["first_victory"]!!.unlocked)
        assertEquals(2, repository.recentMatchesFlow.first().size)
    }

    private fun waitUntilPhase(viewModel: RoyaleViewModel, expected: ArenaPhase) {
        val deadline = System.currentTimeMillis() + 5000L
        while (viewModel.arenaState.value.phase != expected) {
            if (System.currentTimeMillis() > deadline) {
                throw AssertionError("Timed out waiting for phase $expected; current=${viewModel.arenaState.value.phase}")
            }
            ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            Thread.sleep(15L)
        }
    }
}
