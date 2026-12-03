package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.HapticManager
import com.example.audio.SoundEngine
import com.example.data.GameRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.RoyaleDatabase
import com.example.model.AvatarOption
import com.example.model.FriendsMatchFormat
import com.example.model.RoundOutcome
import com.example.model.RpsMove
import com.example.ui.FriendsBattlePhase
import com.example.ui.RoyaleViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
class FriendsBattleRobolectricTest {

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
    fun `all nine player move combinations evaluate scores draws and privacy accurately`() {
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            stepDelayMs = 10L
        )
        viewModel.openFriendsBattleSetup()
        viewModel.updateFriendsSetup(
            player1Name = "Alice",
            player2Name = "Bob",
            format = FriendsMatchFormat.BEST_OF_10
        )
        viewModel.startFriendsMatch()

        val allNineCombos = listOf(
            Triple(RpsMove.ROCK, RpsMove.ROCK, RoundOutcome.DRAW),
            Triple(RpsMove.ROCK, RpsMove.PAPER, RoundOutcome.LOSS),     // P2 wins
            Triple(RpsMove.ROCK, RpsMove.SCISSORS, RoundOutcome.WIN),   // P1 wins
            Triple(RpsMove.PAPER, RpsMove.ROCK, RoundOutcome.WIN),      // P1 wins
            Triple(RpsMove.PAPER, RpsMove.PAPER, RoundOutcome.DRAW),
            Triple(RpsMove.PAPER, RpsMove.SCISSORS, RoundOutcome.LOSS), // P2 wins
            Triple(RpsMove.SCISSORS, RpsMove.ROCK, RoundOutcome.LOSS),  // P2 wins
            Triple(RpsMove.SCISSORS, RpsMove.PAPER, RoundOutcome.WIN),  // P1 wins
            Triple(RpsMove.SCISSORS, RpsMove.SCISSORS, RoundOutcome.DRAW)
        )

        var expectedP1 = 0
        var expectedP2 = 0
        var expectedDraws = 0

        allNineCombos.forEachIndexed { idx, (p1Move, p2Move, expectedOutcome) ->
            assertEquals(FriendsBattlePhase.PLAYER_1_TURN, viewModel.friendsState.value.phase)
            assertNull(viewModel.friendsState.value.revealedPlayer1Move)

            // P1 chooses + accidental second tap must be ignored
            viewModel.selectFriendsPlayer1Move(p1Move)
            viewModel.selectFriendsPlayer1Move(RpsMove.entries[(p1Move.ordinal + 1) % 3])

            // Must be on Pass Phone screen with P1 move hidden
            val passState = viewModel.friendsState.value
            assertEquals(FriendsBattlePhase.PASS_TO_PLAYER_2, passState.phase)
            assertNull(passState.revealedPlayer1Move)
            assertNull(passState.revealedPlayer2Move)

            viewModel.confirmPassToPlayer2()
            val p2TurnState = viewModel.friendsState.value
            assertEquals(FriendsBattlePhase.PLAYER_2_TURN, p2TurnState.phase)
            assertNull(p2TurnState.revealedPlayer1Move)

            // P2 chooses + accidental repeat tap ignored
            viewModel.selectFriendsPlayer2Move(p2Move)
            viewModel.selectFriendsPlayer2Move(RpsMove.entries[(p2Move.ordinal + 1) % 3])
            waitUntilFriendsPhase(viewModel, FriendsBattlePhase.ROUND_REVEAL)

            when (expectedOutcome) {
                RoundOutcome.WIN -> expectedP1++
                RoundOutcome.LOSS -> expectedP2++
                RoundOutcome.DRAW -> expectedDraws++
            }

            val reveal = viewModel.friendsState.value
            assertEquals("Combo $idx p1Move", p1Move, reveal.revealedPlayer1Move)
            assertEquals("Combo $idx p2Move", p2Move, reveal.revealedPlayer2Move)
            assertEquals("Combo $idx outcome", expectedOutcome, reveal.lastOutcome)
            assertEquals("Combo $idx P1 score", expectedP1, reveal.player1Score)
            assertEquals("Combo $idx P2 score", expectedP2, reveal.player2Score)
            assertEquals("Combo $idx draws", expectedDraws, reveal.draws)

            viewModel.nextFriendsRound()
        }

        // After 9 combinations: 3 P1 wins, 3 P2 wins, 3 draws
        assertEquals(3, expectedP1)
        assertEquals(3, expectedP2)
        assertEquals(3, expectedDraws)
    }

    @Test
    fun `friends battle best of 5 completes at 3 wins, saves separately from cpu stats, and restarts cleanly`() = runBlocking {
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            stepDelayMs = 10L
        )
        viewModel.openFriendsBattleSetup()
        viewModel.updateFriendsSetup(
            player1Name = "Maya",
            player2Name = "Liam",
            player1Avatar = AvatarOption.TROPHY_STAR,
            player2Avatar = AvatarOption.CYBER_VISOR,
            format = FriendsMatchFormat.BEST_OF_5
        )
        viewModel.startFriendsMatch()

        repeat(3) { roundIdx ->
            viewModel.selectFriendsPlayer1Move(RpsMove.PAPER)
            viewModel.confirmPassToPlayer2()
            viewModel.selectFriendsPlayer2Move(RpsMove.ROCK)
            val expectedPhase = if (roundIdx < 2) FriendsBattlePhase.ROUND_REVEAL else FriendsBattlePhase.MATCH_COMPLETE
            waitUntilFriendsPhase(viewModel, expectedPhase)
            if (roundIdx < 2) viewModel.nextFriendsRound()
        }

        val finalState = viewModel.friendsState.value
        assertEquals(FriendsBattlePhase.MATCH_COMPLETE, finalState.phase)
        assertEquals(3, finalState.player1Score)
        assertEquals(0, finalState.player2Score)
        assertEquals("Maya", finalState.winnerName)
        assertTrue(finalState.isGrandVictory)

        // Allow async Room writes (stats + match history) on Main/IO dispatchers to finish
        val dbDeadline = System.currentTimeMillis() + 3000L
        while (
            (repository.friendsStatsFlow.first().totalMatches < 1 || repository.friendsMatchesFlow.first().isEmpty()) &&
            System.currentTimeMillis() < dbDeadline
        ) {
            ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            Thread.sleep(15L)
        }

        // Solo CPU stats must remain untouched (0)
        val soloStats = repository.dashboardStatsFlow.first()
        assertEquals(0, soloStats.raw.totalMatches)
        assertEquals(0, soloStats.raw.totalRounds)
        assertTrue(repository.recentMatchesFlow.first().isEmpty())

        // Friends stats & match history must record separately
        val fStats = repository.friendsStatsFlow.first()
        assertEquals(1, fStats.totalMatches)
        assertEquals(3, fStats.totalRounds)
        assertEquals(3, fStats.player1Wins)
        assertEquals(0, fStats.player2Wins)
        val fMatches = repository.friendsMatchesFlow.first()
        assertEquals(1, fMatches.size)
        assertEquals("Maya", fMatches.first().winnerName)

        // Play Again resets scores and starts fresh Round 1
        viewModel.playFriendsAgain()
        val restarted = viewModel.friendsState.value
        assertEquals(FriendsBattlePhase.PLAYER_1_TURN, restarted.phase)
        assertEquals(0, restarted.player1Score)
        assertEquals(0, restarted.player2Score)
        assertEquals(0, restarted.draws)
        assertEquals(1, restarted.roundNumber)
    }

    @Test
    fun `compose friends battle ui flow hides p1 move on pass screen and navigates back home`() {
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            stepDelayMs = 10L
        )

        composeRule.setContent {
            RoyaleAppRoot(viewModel = viewModel, startDestination = RoyaleRoutes.HOME)
        }
        composeRule.waitForIdle()

        // Tap Friends Battle on Home
        composeRule.onNodeWithTag("mode_friends_battle").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Enter player names and start Best of 5
        composeRule.onNodeWithTag("p1_name_input").performScrollTo().performTextReplacement("Zoe")
        composeRule.onNodeWithTag("p2_name_input").performScrollTo().performTextReplacement("Kai")
        composeRule.onNodeWithTag("friends_format_bo5").performScrollTo().performClick()
        composeRule.onNodeWithTag("friends_start_battle_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Player 1 selects ROCK
        composeRule.onNodeWithTag("choice_rock").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Full-screen pass phone screen appears and ROCK is NOT visible anywhere
        composeRule.onNodeWithTag("pass_phone_screen").assertIsDisplayed()
        composeRule.onNodeWithText("PASS THE PHONE TO PLAYER 2").performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("ROCK").fetchSemanticsNodes().size)

        // Player 2 taps Continue
        composeRule.onNodeWithTag("pass_phone_continue_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Player 1's move is still hidden ("LOCKED IN"), Player 2 picks SCISSORS
        composeRule.onNodeWithText("LOCKED IN").performScrollTo().assertIsDisplayed()
        assertNull(viewModel.friendsState.value.revealedPlayer1Move)
        // Only the choice button label "ROCK" exists (not P1's revealed move)
        assertEquals(1, composeRule.onAllNodesWithText("ROCK").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("choice_scissors").performScrollTo().performClick()

        waitUntilFriendsPhase(viewModel, FriendsBattlePhase.ROUND_REVEAL)
        composeRule.waitForIdle()

        // Zoe (P1) won 1 - 0
        composeRule.onNodeWithTag("friends_p1_score").performScrollTo().assertTextEquals("1")
        composeRule.onNodeWithTag("friends_p2_score").performScrollTo().assertTextEquals("0")
        composeRule.onNodeWithTag("friends_next_round_button").performScrollTo().assertIsDisplayed()

        // Navigate back to Home
        composeRule.onNodeWithTag("friends_arena_back_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("play_now_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `friends battle best of 10 completes at 6 wins for player 2 and backToSetup resets state`() {
        val viewModel = RoyaleViewModel(
            repository = repository,
            soundEngine = soundEngine,
            hapticManager = hapticManager,
            stepDelayMs = 10L
        )
        viewModel.openFriendsBattleSetup()
        viewModel.updateFriendsSetup(
            player1Name = "Sam",
            player2Name = "Nora",
            format = FriendsMatchFormat.BEST_OF_10
        )
        viewModel.startFriendsMatch()

        repeat(6) { idx ->
            viewModel.selectFriendsPlayer1Move(RpsMove.SCISSORS)
            viewModel.confirmPassToPlayer2()
            viewModel.selectFriendsPlayer2Move(RpsMove.ROCK) // P2 wins
            val expected = if (idx < 5) FriendsBattlePhase.ROUND_REVEAL else FriendsBattlePhase.MATCH_COMPLETE
            waitUntilFriendsPhase(viewModel, expected)
            if (idx < 5) viewModel.nextFriendsRound()
        }

        val done = viewModel.friendsState.value
        assertEquals(FriendsBattlePhase.MATCH_COMPLETE, done.phase)
        assertEquals(0, done.player1Score)
        assertEquals(6, done.player2Score)
        assertEquals("Nora", done.winnerName)

        viewModel.backToFriendsSetup()
        val reset = viewModel.friendsState.value
        assertEquals(FriendsBattlePhase.SETUP, reset.phase)
        assertEquals(0, reset.player1Score)
        assertEquals(0, reset.player2Score)
        assertEquals(1, reset.roundNumber)
    }

    private fun waitUntilFriendsPhase(viewModel: RoyaleViewModel, expected: FriendsBattlePhase) {
        val deadline = System.currentTimeMillis() + 5000L
        while (viewModel.friendsState.value.phase != expected) {
            if (System.currentTimeMillis() > deadline) {
                throw AssertionError("Timed out waiting for phase $expected; current=${viewModel.friendsState.value.phase}")
            }
            ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            Thread.sleep(15L)
        }
    }
}
