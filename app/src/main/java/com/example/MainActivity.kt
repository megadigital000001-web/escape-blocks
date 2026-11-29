package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameMode
import com.example.ui.GameViewModel
import com.example.ui.Screen
import com.example.ui.components.QuitConfirmDialog
import com.example.ui.screens.*
import com.example.ui.theme.EscapeBlockTheme
import com.example.ui.theme.SkyRoyalDeep

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        hideSystemUI()
        setContent {
            EscapeBlockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SkyRoyalDeep
                ) {
                    EscapeBlockRoot()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
fun EscapeBlockRoot(viewModel: GameViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val currentLevel by viewModel.currentLevel.collectAsStateWithLifecycle()
    val levelData by viewModel.levelData.collectAsStateWithLifecycle()
    val blocks by viewModel.blocks.collectAsStateWithLifecycle()
    val movesLeft by viewModel.movesLeft.collectAsStateWithLifecycle()
    val timerSeconds by viewModel.timerSeconds.collectAsStateWithLifecycle()
    val maxTimerSeconds by viewModel.maxTimerSeconds.collectAsStateWithLifecycle()
    val coins by viewModel.coins.collectAsStateWithLifecycle()
    val lives by viewModel.lives.collectAsStateWithLifecycle()
    val timeUntilNextLife by viewModel.timeUntilNextLife.collectAsStateWithLifecycle()
    val powerups by viewModel.powerups.collectAsStateWithLifecycle()
    val activePowerUp by viewModel.activePowerUp.collectAsStateWithLifecycle()
    val isGhostActive by viewModel.isGhostActive.collectAsStateWithLifecycle()
    val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
    val isExiting by viewModel.isExiting.collectAsStateWithLifecycle()
    val isWon by viewModel.isWon.collectAsStateWithLifecycle()
    val isFailed by viewModel.isFailed.collectAsStateWithLifecycle()
    val puppyMood by viewModel.puppyMood.collectAsStateWithLifecycle()
    val activeHint by viewModel.activeHint.collectAsStateWithLifecycle()
    val hintCooldown by viewModel.hintCooldown.collectAsStateWithLifecycle()
    val smashingBlockId by viewModel.smashingBlockId.collectAsStateWithLifecycle()
    val hammerSmashTarget by viewModel.hammerSmashTarget.collectAsStateWithLifecycle()
    val earnedStars by viewModel.earnedStars.collectAsStateWithLifecycle()
    val earnedCoins by viewModel.earnedCoins.collectAsStateWithLifecycle()
    val hasAdsRemoved by viewModel.hasAdsRemoved.collectAsStateWithLifecycle()
    val showAdsPopup by viewModel.showAdsPopup.collectAsStateWithLifecycle()
    val showQuitDialog by viewModel.showQuitDialog.collectAsStateWithLifecycle()
    val showGameQuitDialog by viewModel.showGameQuitDialog.collectAsStateWithLifecycle()
    val showRestartDialog by viewModel.showRestartDialog.collectAsStateWithLifecycle()
    val showPolicyDialog by viewModel.showPolicyDialog.collectAsStateWithLifecycle()
    val showTermsDialog by viewModel.showTermsDialog.collectAsStateWithLifecycle()
    val refillPowerUp by viewModel.refillPowerUp.collectAsStateWithLifecycle()
    val isWatchingAd by viewModel.isWatchingAd.collectAsStateWithLifecycle()
    val showTutorial by viewModel.showTutorial.collectAsStateWithLifecycle()
    val tutorialStep by viewModel.tutorialStep.collectAsStateWithLifecycle()
    val particles by viewModel.particles.collectAsStateWithLifecycle()
    val timeBonuses by viewModel.timeBonuses.collectAsStateWithLifecycle()
    val shakeCount by viewModel.shakeCount.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val isSoundEnabled by viewModel.isSoundEnabled.collectAsStateWithLifecycle()
    val isMusicEnabled by viewModel.isMusicEnabled.collectAsStateWithLifecycle()
    val isHapticsEnabled by viewModel.isHapticsEnabled.collectAsStateWithLifecycle()
    val masterVolume by viewModel.masterVolume.collectAsStateWithLifecycle()

    Crossfade(
        targetState = currentScreen,
        animationSpec = tween(240),
        label = "screen_crossfade"
    ) { screen ->
        when (screen) {
            Screen.SPLASH -> {
                SplashScreen(
                    onFinished = { viewModel.navigateTo(Screen.MENU) }
                )
            }

            Screen.MENU -> {
                MainMenuScreen(
                    gameMode = gameMode,
                    unlockedClassicLevel = viewModel.preferences.unlockedClassicLevel,
                    unlockedScrewLevel = viewModel.preferences.unlockedScrewLevel,
                    coins = coins,
                    lives = lives,
                    timeUntilNextLife = timeUntilNextLife,
                    hasAdsRemoved = hasAdsRemoved,
                    showAdsPopup = showAdsPopup,
                    onSelectMode = { viewModel.setGameMode(it) },
                    onPlayClick = {
                        val activeLvl = if (gameMode == GameMode.CLASSIC) {
                            viewModel.preferences.unlockedClassicLevel
                        } else {
                            viewModel.preferences.unlockedScrewLevel
                        }
                        viewModel.startLevel(gameMode, activeLvl)
                    },
                    onLevelSelectClick = { viewModel.navigateTo(Screen.LEVEL_SELECT) },
                    onNavigate = { viewModel.navigateTo(it) },
                    onDismissAdsPopup = { viewModel.dismissAdsPopup() },
                    onBuyRemoveAds = { viewModel.buyRemoveAds() }
                )

                if (showQuitDialog) {
                    QuitConfirmDialog(
                        isGameScreen = false,
                        onConfirm = { viewModel.setQuitDialog(false) },
                        onCancel = { viewModel.setQuitDialog(false) }
                    )
                }
            }

            Screen.LEVEL_SELECT -> {
                val unlockedLvl = if (gameMode == GameMode.CLASSIC) {
                    viewModel.preferences.unlockedClassicLevel
                } else {
                    viewModel.preferences.unlockedScrewLevel
                }
                LevelSelectScreen(
                    gameMode = gameMode,
                    unlockedLevel = unlockedLvl,
                    coins = coins,
                    lives = lives,
                    timeUntilNextLife = timeUntilNextLife,
                    getStarsForLevel = { lvl ->
                        if (gameMode == GameMode.CLASSIC) {
                            viewModel.preferences.getClassicStars(lvl)
                        } else {
                            viewModel.preferences.getScrewStars(lvl)
                        }
                    },
                    onSelectMode = { viewModel.setGameMode(it) },
                    onSelectLevel = { lvl -> viewModel.startLevel(gameMode, lvl) },
                    onOpenShop = { viewModel.navigateTo(Screen.SHOP) },
                    onBack = { viewModel.navigateTo(Screen.MENU) }
                )
            }

            Screen.GAME -> {
                GameScreen(
                    gameMode = gameMode,
                    levelNumber = currentLevel,
                    levelData = levelData,
                    blocks = blocks,
                    movesLeft = movesLeft,
                    timerSeconds = timerSeconds,
                    maxTimerSeconds = maxTimerSeconds,
                    coins = coins,
                    lives = lives,
                    powerups = powerups,
                    activePowerUp = activePowerUp,
                    isGhostActive = isGhostActive,
                    isPaused = isPaused,
                    isExiting = isExiting,
                    isWon = isWon,
                    isFailed = isFailed,
                    puppyMood = puppyMood,
                    activeHint = activeHint,
                    hintCooldown = hintCooldown,
                    smashingBlockId = smashingBlockId,
                    hammerSmashTarget = hammerSmashTarget,
                    earnedStars = earnedStars,
                    earnedCoins = earnedCoins,
                    hasAdsRemoved = hasAdsRemoved,
                    isSoundEnabled = isSoundEnabled,
                    isMusicEnabled = isMusicEnabled,
                    isHapticsEnabled = isHapticsEnabled,
                    showTutorial = showTutorial,
                    tutorialStep = tutorialStep,
                    particles = particles,
                    timeBonuses = timeBonuses,
                    shakeCount = shakeCount,
                    canUndo = canUndo,
                    refillPowerUp = refillPowerUp,
                    isWatchingAd = isWatchingAd,
                    showRestartDialog = showRestartDialog,
                    showQuitDialog = showGameQuitDialog,
                    onBackClick = { viewModel.setGameQuitDialog(true) },
                    onMoveBlock = { id, nx, ny -> viewModel.moveBlock(id, nx, ny) },
                    onRotateBlock = { id -> viewModel.rotateBlock(id) },
                    onBlockTapped = { block -> viewModel.onBlockTapped(block) },
                    onCellStep = { step -> viewModel.soundManager.playCellStep(step) },
                    onTileAppear = { idx -> viewModel.soundManager.playTileAppear(idx) },
                    onHammerImpact = { viewModel.onHammerImpact() },
                    onHammerComplete = { viewModel.onHammerComplete() },
                    onPowerUpClick = { type -> viewModel.togglePowerUp(type) },
                    onHintClick = { viewModel.triggerHint() },
                    onPauseClick = { viewModel.setPaused(true) },
                    onResumeClick = { viewModel.setPaused(false) },
                    onToggleSound = {
                        viewModel.setSoundEnabled(!isSoundEnabled)
                        viewModel.soundManager.playButtonPress()
                    },
                    onToggleMusic = {
                        viewModel.setMusicEnabled(!isMusicEnabled)
                        viewModel.soundManager.playButtonPress()
                    },
                    onToggleHaptics = {
                        viewModel.setHapticsEnabled(!isHapticsEnabled)
                        viewModel.soundManager.playButtonPress()
                    },
                    onRestartClick = { viewModel.setRestartDialog(true) },
                    onConfirmRestart = { viewModel.restartLevel(deductLife = true) },
                    onDismissRestart = { viewModel.setRestartDialog(false) },
                    onConfirmQuit = { viewModel.confirmQuitGameToMenu() },
                    onDismissQuit = { viewModel.setGameQuitDialog(false) },
                    onRefillWatchAd = { viewModel.refillPowerUpWithAd() },
                    onRefillBuyCoins = { viewModel.refillPowerUpWithCoins() },
                    onDismissRefill = { viewModel.dismissRefillModal() },
                    onPlayStar = { idx -> viewModel.soundManager.playStar(idx) },
                    onPlayCoin = { viewModel.soundManager.playCoin() },
                    onPlaySuccessSwell = { viewModel.soundManager.playSuccessSwell() },
                    onClaimAndNext = { doubled -> viewModel.claimRewardAndNext(doubled) },
                    onContinueWithAd = { viewModel.continueWithAd() },
                    onRetryAfterFail = { viewModel.restartLevel(deductLife = false) },
                    onMenuAfterFail = { viewModel.navigateTo(Screen.MENU) }
                )
            }

            Screen.SHOP -> {
                ShopScreen(
                    coins = coins,
                    lives = lives,
                    timeUntilNextLife = timeUntilNextLife,
                    hasAdsRemoved = hasAdsRemoved,
                    isWatchingAd = isWatchingAd,
                    bundles = viewModel.shopBundles,
                    coinPacks = viewModel.shopCoinPacks,
                    onBuyBundle = { bundle -> viewModel.buyBundle(bundle) },
                    onBuyCoinPack = { amount -> viewModel.buyCoinPack(amount) },
                    onBuyLifeCoins = { viewModel.buyLifeWithCoins() },
                    onWatchAdLife = { viewModel.watchAdForLife() },
                    onBuyPowerUp = { type -> viewModel.buyPowerupItem(type) },
                    onBuyRemoveAds = { viewModel.buyRemoveAds() },
                    onNavigate = { viewModel.navigateTo(it) },
                    onBack = { viewModel.navigateTo(Screen.MENU) }
                )
            }

            Screen.SETTINGS -> {
                SettingsScreen(
                    isSoundEnabled = isSoundEnabled,
                    isMusicEnabled = isMusicEnabled,
                    isHapticsEnabled = isHapticsEnabled,
                    masterVolume = masterVolume,
                    showPolicyDialog = showPolicyDialog,
                    showTermsDialog = showTermsDialog,
                    onToggleSound = {
                        viewModel.setSoundEnabled(!isSoundEnabled)
                        viewModel.soundManager.playButtonPress()
                    },
                    onToggleMusic = {
                        viewModel.setMusicEnabled(!isMusicEnabled)
                        viewModel.soundManager.playButtonPress()
                    },
                    onToggleHaptics = {
                        viewModel.setHapticsEnabled(!isHapticsEnabled)
                        viewModel.soundManager.playButtonPress()
                    },
                    onVolumeChange = { vol -> viewModel.setMasterVolume(vol) },
                    onShowPolicy = { viewModel.setPolicyDialog(it) },
                    onShowTerms = { viewModel.setTermsDialog(it) },
                    onNavigate = { viewModel.navigateTo(it) },
                    onBack = { viewModel.navigateTo(Screen.MENU) }
                )
            }
        }
    }
}
