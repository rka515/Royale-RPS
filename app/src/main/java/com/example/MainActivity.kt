package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.audio.HapticManager
import com.example.audio.SoundEngine
import com.example.data.GameRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.RoyaleDatabase
import com.example.model.GameMode
import com.example.ui.RoyaleViewModel
import com.example.ui.components.RoyaleBackground
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.FriendsBattleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.RoyaleTheme

object RoyaleRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val ARENA = "arena"
    const val FRIENDS_BATTLE = "friends_battle"
    const val STATS = "stats"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    private lateinit var soundEngine: SoundEngine
    private lateinit var hapticManager: HapticManager
    private lateinit var repository: GameRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = RoyaleDatabase.getInstance(applicationContext)
        val prefs = PreferencesManager(applicationContext)
        repository = GameRepository(db.gameStatsDao(), prefs)
        soundEngine = SoundEngine(applicationContext)
        hapticManager = HapticManager(applicationContext)

        setContent {
            val viewModel: RoyaleViewModel = viewModel(
                factory = RoyaleViewModel.Factory(repository, soundEngine, hapticManager)
            )
            RoyaleAppRoot(viewModel = viewModel)
        }
    }

    override fun onStart() {
        super.onStart()
        if (::soundEngine.isInitialized) {
            soundEngine.onForegroundChanged(true)
        }
    }

    override fun onStop() {
        super.onStop()
        if (::soundEngine.isInitialized) {
            soundEngine.onForegroundChanged(false)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::soundEngine.isInitialized) {
            soundEngine.release()
        }
    }
}

@Composable
fun RoyaleAppRoot(
    viewModel: RoyaleViewModel,
    startDestination: String = RoyaleRoutes.SPLASH
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val recentMatches by viewModel.recentMatches.collectAsStateWithLifecycle()
    val friendsStats by viewModel.friendsStats.collectAsStateWithLifecycle()
    val friendsMatches by viewModel.friendsMatches.collectAsStateWithLifecycle()
    val arenaState by viewModel.arenaState.collectAsStateWithLifecycle()
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val homeRockyMood by viewModel.homeRockyMood.collectAsStateWithLifecycle()
    val funFactIndex by viewModel.funFactIndex.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val context = LocalContext.current

    LaunchedEffect(settings.darkTheme) {
        val activity = context as? ComponentActivity ?: return@LaunchedEffect
        val barStyle = if (settings.darkTheme) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        }
        activity.enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle
        )
    }

    val navigateFromHome: (String) -> Unit = { route ->
        if (navController.currentDestination?.route == RoyaleRoutes.HOME) {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }
    val popBackToHome: () -> Unit = {
        if (navController.currentDestination?.route != RoyaleRoutes.HOME) {
            navController.popBackStack(RoyaleRoutes.HOME, inclusive = false)
        }
    }

    RoyaleTheme(darkTheme = settings.darkTheme) {
        RoyaleBackground(animationIntensity = settings.animationIntensity) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 12 }
                },
                exitTransition = {
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 16 }
                },
                popEnterTransition = {
                    fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 12 }
                },
                popExitTransition = {
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 12 }
                }
            ) {
                composable(RoyaleRoutes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            if (navController.currentDestination?.route == RoyaleRoutes.SPLASH) {
                                navController.navigate(RoyaleRoutes.HOME) {
                                    popUpTo(RoyaleRoutes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(RoyaleRoutes.HOME) {
                    HomeScreen(
                        settings = settings,
                        stats = stats,
                        rockyMood = homeRockyMood,
                        funFactIndex = funFactIndex,
                        onPlayMode = { mode: GameMode ->
                            if (navController.currentDestination?.route == RoyaleRoutes.HOME) {
                                viewModel.playButtonClick()
                                viewModel.startMode(mode)
                                navigateFromHome(RoyaleRoutes.ARENA)
                            }
                        },
                        onOpenFriendsBattle = {
                            if (navController.currentDestination?.route == RoyaleRoutes.HOME) {
                                viewModel.playButtonClick()
                                viewModel.openFriendsBattleSetup()
                                navigateFromHome(RoyaleRoutes.FRIENDS_BATTLE)
                            }
                        },
                        onOpenAchievements = {
                            viewModel.playButtonClick()
                            navigateFromHome(RoyaleRoutes.ACHIEVEMENTS)
                        },
                        onOpenStats = {
                            viewModel.playButtonClick()
                            navigateFromHome(RoyaleRoutes.STATS)
                        },
                        onOpenSettings = {
                            viewModel.playButtonClick()
                            navigateFromHome(RoyaleRoutes.SETTINGS)
                        },
                        onCycleFunFact = { viewModel.cycleFunFact() },
                        onUpdateProfile = { name, avatar ->
                            viewModel.updateNickname(name)
                            viewModel.updateAvatar(avatar)
                        }
                    )
                }

                composable(RoyaleRoutes.ARENA) {
                    ArenaScreen(
                        arenaState = arenaState,
                        settings = settings,
                        onSelectMove = { move -> viewModel.playMove(move) },
                        onRestartMatch = { advance -> viewModel.restartMatchOrNextStage(advance) },
                        onNavigateHome = {
                            viewModel.playButtonClick()
                            viewModel.onExitArena()
                            popBackToHome()
                        }
                    )
                }

                composable(RoyaleRoutes.FRIENDS_BATTLE) {
                    FriendsBattleScreen(
                        state = friendsState,
                        settings = settings,
                        onUpdateSetup = { p1Name, p2Name, p1Avatar, p2Avatar, format ->
                            viewModel.updateFriendsSetup(p1Name, p2Name, p1Avatar, p2Avatar, format)
                        },
                        onStartMatch = { viewModel.startFriendsMatch() },
                        onSelectPlayer1Move = { move -> viewModel.selectFriendsPlayer1Move(move) },
                        onConfirmPassPhone = { viewModel.confirmPassToPlayer2() },
                        onSelectPlayer2Move = { move -> viewModel.selectFriendsPlayer2Move(move) },
                        onNextRound = { viewModel.nextFriendsRound() },
                        onPlayAgain = { viewModel.playFriendsAgain() },
                        onBackToSetup = { viewModel.backToFriendsSetup() },
                        onNavigateHome = {
                            viewModel.playButtonClick()
                            viewModel.onExitFriendsBattle()
                            popBackToHome()
                        }
                    )
                }

                composable(RoyaleRoutes.STATS) {
                    StatsScreen(
                        stats = stats,
                        recentMatches = recentMatches,
                        friendsStats = friendsStats,
                        friendsMatches = friendsMatches,
                        onBack = {
                            viewModel.playButtonClick()
                            popBackToHome()
                        }
                    )
                }

                composable(RoyaleRoutes.ACHIEVEMENTS) {
                    AchievementsScreen(
                        stats = stats,
                        onBack = {
                            viewModel.playButtonClick()
                            popBackToHome()
                        }
                    )
                }

                composable(RoyaleRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        onBack = {
                            viewModel.playButtonClick()
                            popBackToHome()
                        },
                        onToggleSound = { viewModel.setSoundEnabled(it) },
                        onToggleMusic = { viewModel.setMusicEnabled(it) },
                        onChangeSfxVolume = { viewModel.setSfxVolume(it) },
                        onChangeMusicVolume = { viewModel.setMusicVolume(it) },
                        onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                        onSelectIntensity = { viewModel.setAnimationIntensity(it) },
                        onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                        onUpdateProfile = { name, avatar ->
                            viewModel.updateNickname(name)
                            viewModel.updateAvatar(avatar)
                        },
                        onResetStats = { viewModel.resetStatistics() }
                    )
                }
            }
        }
    }
}
