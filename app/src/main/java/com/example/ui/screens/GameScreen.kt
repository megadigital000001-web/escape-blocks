package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.NeonRed

@Composable
fun GameScreen(
    gameMode: GameMode,
    levelNumber: Int,
    levelData: LevelData?,
    blocks: List<BlockData>,
    movesLeft: Int,
    timerSeconds: Int,
    maxTimerSeconds: Int,
    coins: Int,
    lives: Int = 5,
    powerups: PowerUpInventory,
    activePowerUp: PowerUpType?,
    isGhostActive: Boolean,
    isPaused: Boolean,
    isExiting: Boolean,
    isWon: Boolean,
    isFailed: Boolean,
    puppyMood: PuppyMood,
    activeHint: HintMove?,
    hintCooldown: Boolean,
    smashingBlockId: Int?,
    hammerSmashTarget: HammerSmashTarget?,
    earnedStars: Int,
    earnedCoins: Int,
    hasAdsRemoved: Boolean,
    isSoundEnabled: Boolean,
    isMusicEnabled: Boolean,
    isHapticsEnabled: Boolean,
    showTutorial: Boolean,
    tutorialStep: Int,
    particles: List<BoardParticle>,
    timeBonuses: List<TimeBonusPopup>,
    shakeCount: Int,
    canUndo: Boolean,
    refillPowerUp: PowerUpType?,
    isWatchingAd: Boolean,
    showRestartDialog: Boolean,
    showQuitDialog: Boolean,
    onBackClick: () -> Unit,
    onMoveBlock: (Int, Int, Int) -> Unit,
    onRotateBlock: (Int) -> Unit,
    onBlockTapped: (BlockData) -> Unit,
    onCellStep: (Int) -> Unit,
    onTileAppear: (Int) -> Unit,
    onHammerImpact: () -> Unit,
    onHammerComplete: () -> Unit,
    onPowerUpClick: (PowerUpType) -> Unit,
    onHintClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRestartClick: () -> Unit,
    onConfirmRestart: () -> Unit,
    onDismissRestart: () -> Unit,
    onConfirmQuit: () -> Unit,
    onDismissQuit: () -> Unit,
    onRefillWatchAd: () -> Unit,
    onRefillBuyCoins: () -> Unit,
    onDismissRefill: () -> Unit,
    onPlayStar: (Int) -> Unit,
    onPlayCoin: () -> Unit,
    onPlaySuccessSwell: () -> Unit,
    onClaimAndNext: (Boolean) -> Unit,
    onContinueWithAd: () -> Unit,
    onRetryAfterFail: () -> Unit,
    onMenuAfterFail: () -> Unit
) {
    BackHandler {
        when {
            refillPowerUp != null -> onDismissRefill()
            showRestartDialog -> onDismissRestart()
            showQuitDialog -> onDismissQuit()
            isPaused -> onResumeClick()
            else -> onBackClick()
        }
    }

    val targetBlockX = remember(blocks) {
        blocks.firstOrNull { it.type == BlockType.TARGET }?.x ?: 0
    }
    val progressRatio = remember(gameMode, targetBlockX, timerSeconds, maxTimerSeconds, isExiting, isWon) {
        when {
            isExiting || isWon -> 1f
            gameMode == GameMode.CLASSIC -> ((targetBlockX + 0.35f) / 4.35f).coerceIn(0.08f, 1f)
            else -> (timerSeconds.toFloat() / maxTimerSeconds.coerceAtLeast(1).toFloat()).coerceIn(0.05f, 1f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_meadow_grass),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            GameTopHud(
                gameMode = gameMode,
                levelNumber = levelNumber,
                movesLeft = movesLeft,
                timerSeconds = timerSeconds,
                progressRatio = progressRatio,
                puppyMood = puppyMood,
                isWon = isWon,
                isExiting = isExiting
            )

            val bannerText = when {
                activePowerUp == PowerUpType.HAMMER -> "HAMMER ACTIVE — TAP ANY BLUE BLOCK TO SMASH"
                isGhostActive -> "GHOST ACTIVE — SLIDE THROUGH 1 OBSTACLE"
                activeHint != null -> "HINT — SLIDE HIGHLIGHTED BLOCK TOWARD ARROW"
                gameMode == GameMode.SCREW -> "SCREW ESCAPE — ROTATE & SLIDE TO MATCHING GATES"
                else -> null
            }
            Box(
                modifier = Modifier.height(26.dp),
                contentAlignment = Alignment.Center
            ) {
                if (bannerText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xD9091B42))
                            .border(1.5.dp, ArcadeGold, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = bannerText,
                            color = ArcadeGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.4.sp
                        )
                    }
                }
            }

            PuzzleBoard(
                levelNumber = levelNumber,
                blocks = blocks,
                gates = levelData?.gates ?: emptyList(),
                gridSize = levelData?.gridSize ?: 6,
                gameMode = gameMode,
                activePowerUp = activePowerUp,
                isGhostActive = isGhostActive,
                isWon = isWon,
                isExiting = isExiting,
                activeHint = activeHint,
                smashingBlockId = smashingBlockId,
                hammerSmashTarget = hammerSmashTarget,
                showTutorial = showTutorial,
                tutorialStep = tutorialStep,
                particles = particles,
                timeBonuses = timeBonuses,
                shakeCount = shakeCount,
                onMoveBlock = onMoveBlock,
                onRotateBlock = onRotateBlock,
                onBlockTapped = onBlockTapped,
                onCellStep = onCellStep,
                onTileAppear = onTileAppear,
                onHammerImpact = onHammerImpact,
                onHammerComplete = onHammerComplete,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(vertical = 2.dp)
            )

            PowerUpBar(
                inventory = powerups,
                activePowerUp = activePowerUp,
                canUndo = canUndo,
                hintCooldown = hintCooldown,
                onPowerUpClick = onPowerUpClick,
                onHintClick = onHintClick,
                onRestartClick = onRestartClick,
                onSettingsClick = onPauseClick,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (isPaused) {
            PauseModal(
                levelNumber = levelNumber,
                isSoundEnabled = isSoundEnabled,
                isMusicEnabled = isMusicEnabled,
                isHapticsEnabled = isHapticsEnabled,
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                onToggleHaptics = onToggleHaptics,
                onResume = onResumeClick,
                onRestart = {
                    onResumeClick()
                    onRestartClick()
                },
                onQuit = {
                    onResumeClick()
                    onBackClick()
                }
            )
        }

        if (isWon) {
            VictoryDialog(
                level = levelNumber,
                stars = earnedStars,
                rewardCoins = earnedCoins,
                currentCoins = coins,
                hasAdsRemoved = hasAdsRemoved,
                onPlayStar = onPlayStar,
                onPlayCoin = onPlayCoin,
                onPlaySuccessSwell = onPlaySuccessSwell,
                onClaimAndNext = onClaimAndNext
            )
        }

        if (isFailed) {
            FailDialog(
                levelNumber = levelNumber,
                lives = lives,
                gameMode = gameMode,
                isWatchingAd = isWatchingAd,
                onContinueAd = onContinueWithAd,
                onRetry = onRetryAfterFail,
                onMenu = onMenuAfterFail
            )
        }

        if (refillPowerUp != null) {
            RefillPowerUpDialog(
                type = refillPowerUp,
                coins = coins,
                isWatchingAd = isWatchingAd,
                onWatchAd = onRefillWatchAd,
                onBuyWithCoins = onRefillBuyCoins,
                onDismiss = onDismissRefill
            )
        }

        if (showRestartDialog) {
            RestartConfirmDialog(
                lives = lives,
                onConfirm = onConfirmRestart,
                onCancel = onDismissRestart
            )
        }

        if (showQuitDialog) {
            QuitConfirmDialog(
                isGameScreen = true,
                onConfirm = onConfirmQuit,
                onCancel = onDismissQuit
            )
        }
    }
}

@Composable
private fun GameTopHud(
    gameMode: GameMode,
    levelNumber: Int,
    movesLeft: Int,
    timerSeconds: Int,
    progressRatio: Float,
    puppyMood: PuppyMood,
    isWon: Boolean,
    isExiting: Boolean
) {
    val animFill by animateFloatAsState(
        targetValue = progressRatio,
        animationSpec = tween(280),
        label = "hud_progress"
    )
    val lowMoves = movesLeft <= 3 || (gameMode == GameMode.SCREW && timerSeconds <= 15)
    val bubbleBob by rememberInfiniteTransition(label = "bubble").animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "bubble_y"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .aspectRatio(1239f / 325f)
            .testTag("game_top_hud")
    ) {
        val hudW = maxWidth
        val hudH = maxHeight

        Image(
            painter = painterResource(R.drawable.meadow_hud_bar_panel),
            contentDescription = "Game HUD",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Level Number positioned cleanly to the right of the 3 gold stars (left = 40.4%, top = 15%, w = 11.4%, h = 38%)
        Column(
            modifier = Modifier
                .offset(x = hudW * 0.404f, y = hudH * 0.15f)
                .width(hudW * 0.114f)
                .height(hudH * 0.38f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "LEVEL",
                color = Color(0xFF9C4B1A),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
            Text(
                text = "$levelNumber",
                color = Color(0xFF7A340F),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }

        // Glossy Progress Track inside brown groove (left = 6.35%, top = 57.9%, w = 40.2%, h = 14.1%)
        Box(
            modifier = Modifier
                .offset(x = hudW * 0.0635f, y = hudH * 0.579f)
                .width(hudW * 0.402f)
                .height(hudH * 0.141f)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0x44102848))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animFill.coerceIn(0.06f, 1f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (lowMoves) {
                                listOf(Color(0xFFFF8A65), NeonRed, Color(0xFFB91C1C))
                            } else {
                                listOf(Color(0xFF6CF0FF), Color(0xFF14AAFF), Color(0xFF0277BD))
                            }
                        )
                    )
            )
        }

        // Center Moves / Timer Plaque Counter (left = 53.3%, top = 14.5%, w = 16.9%, h = 66.5%)
        Column(
            modifier = Modifier
                .offset(x = hudW * 0.533f, y = hudH * 0.145f)
                .width(hudW * 0.169f)
                .height(hudH * 0.665f)
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFD96E35))
                    .border(1.dp, Color(0xFF9E4519), RoundedCornerShape(999.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (gameMode == GameMode.CLASSIC) "Moves" else "Time",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            Text(
                text = if (gameMode == GameMode.CLASSIC) "$movesLeft" else "${timerSeconds}s",
                color = if (lowMoves) Color(0xFFDC2626) else Color(0xFF833C18),
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            if (gameMode == GameMode.SCREW) {
                Text(
                    text = "${movesLeft}M",
                    color = Color(0xFF833C18),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }

        // Animated Puppy Sprite (left = 76.2%, top = 13%, w = 18.8%, h = 68.5%)
        AnimatedPuppySprite(
            mood = puppyMood,
            modifier = Modifier
                .offset(x = hudW * 0.762f, y = hudH * 0.13f)
                .width(hudW * 0.188f)
                .height(hudH * 0.685f)
        )

        // Bone Thought Bubble (left = 66.8%, bottom overlap)
        if (!isWon && !isExiting) {
            Image(
                painter = painterResource(R.drawable.meadow_thought_bubble_bone),
                contentDescription = "Puppy wants the bone",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = hudW * 0.668f, y = hudH * 0.56f + bubbleBob.dp)
                    .width(hudW * 0.134f)
                    .aspectRatio(282f / 290f)
                    .zIndex(20f)
            )
        }

        if (isExiting) {
            Image(
                painter = painterResource(R.drawable.meadow_flying_bone),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = hudW * 0.72f, y = hudH * 0.34f)
                    .width(hudW * 0.14f)
                    .aspectRatio(1f)
                    .zIndex(20f)
            )
        }
    }
}
