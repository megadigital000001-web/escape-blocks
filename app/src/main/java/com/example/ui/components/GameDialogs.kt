package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.GameMode
import com.example.model.PowerUpType
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.MeadowWoodDark
import com.example.ui.theme.SkyRoyalTop
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PauseModal(
    levelNumber: Int = 1,
    isSoundEnabled: Boolean,
    isMusicEnabled: Boolean,
    isHapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onQuit: () -> Unit
) {
    Dialog(
        onDismissRequest = onResume,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8153907))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 335.dp)
                    .aspectRatio(706f / 929f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.meadow_pause_panel_bg),
                    contentDescription = "Pause Menu",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "PAUSED",
                        color = Color(0xFF78350F),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )

                    // Golden Bone Level Plaque
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .aspectRatio(236f / 126f),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.meadow_bone_banner_gold),
                            contentDescription = "Level $levelNumber",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "LEVEL $levelNumber",
                            color = Color(0xFF6D2D0A),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                    }

                    // Quick Audio & Vibration Pills using meadow_dock_pill_bg
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PausePillToggle(
                            iconRes = R.drawable.set_circle_music_blue,
                            label = if (isMusicEnabled) "Music" else "Muted",
                            enabled = isMusicEnabled,
                            onToggle = onToggleMusic,
                            tag = "pause_toggle_music",
                            modifier = Modifier.weight(1f)
                        )
                        PausePillToggle(
                            iconRes = R.drawable.set_circle_sound_blue,
                            label = if (isSoundEnabled) "Sound" else "Muted",
                            enabled = isSoundEnabled,
                            onToggle = onToggleSound,
                            tag = "pause_toggle_sound",
                            modifier = Modifier.weight(1f)
                        )
                        PausePillToggle(
                            iconRes = R.drawable.set_circle_vib_blue,
                            label = if (isHapticsEnabled) "Haptic" else "Off",
                            enabled = isHapticsEnabled,
                            onToggle = onToggleHaptics,
                            tag = "pause_toggle_vibration",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Action Buttons sized at natural ~2.45:1 proportions
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArcadePillButton(
                            text = "RESUME",
                            bgResId = R.drawable.btn_arcade_green,
                            onClick = onResume,
                            tag = "pause_resume_btn",
                            fontSize = 15.sp,
                            modifier = Modifier
                                .width(146.dp)
                                .aspectRatio(1037f / 422f)
                        )
                        ArcadePillButton(
                            text = "RESTART",
                            bgResId = R.drawable.btn_arcade_purple,
                            onClick = onRestart,
                            tag = "pause_restart_btn",
                            fontSize = 13.5.sp,
                            modifier = Modifier
                                .width(146.dp)
                                .aspectRatio(1036f / 422f)
                        )
                        ArcadePillButton(
                            text = "MAIN MENU",
                            bgResId = R.drawable.btn_arcade_purple,
                            onClick = onQuit,
                            tag = "pause_home_btn",
                            fontSize = 13.5.sp,
                            modifier = Modifier
                                .width(146.dp)
                                .aspectRatio(1036f / 422f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PausePillToggle(
    @DrawableRes iconRes: Int,
    label: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val grayscale = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }
    Box(
        modifier = modifier
            .height(44.dp)
            .alpha(if (enabled) 1f else 0.65f)
            .clickable(onClick = onToggle)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.meadow_dock_pill_bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                colorFilter = if (enabled) null else grayscale,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = Color(0xFF6B3310),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VictoryDialog(
    level: Int,
    stars: Int,
    rewardCoins: Int,
    currentCoins: Int,
    hasAdsRemoved: Boolean,
    onPlayStar: (Int) -> Unit,
    onPlayCoin: () -> Unit,
    onPlaySuccessSwell: () -> Unit,
    onClaimAndNext: (Boolean) -> Unit
) {
    var revealedStars by remember { mutableIntStateOf(0) }
    var claimingDoubled by remember { mutableStateOf<Boolean?>(null) }
    var displayedCoins by remember { mutableIntStateOf(currentCoins) }
    var flyingCoinProgress by remember { mutableFloatStateOf(-1f) }

    val confetti = remember {
        List(28) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat() * 0.6f,
                listOf(0xFFFFD400, 0xFF4CC914, 0xFF1FC4F7, 0xFFFF5E5E, 0xFFD400FF)[it % 5]
            )
        }
    }
    val confettiTime by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "confetti_fall"
    )
    val sunburstRotation by rememberInfiniteTransition(label = "sunburst").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "sun_rot"
    )

    LaunchedEffect(Unit) {
        onPlaySuccessSwell()
        for (i in 1..stars) {
            delay(260L)
            revealedStars = i
            onPlayStar(i - 1)
        }
    }

    LaunchedEffect(claimingDoubled) {
        val doubled = claimingDoubled ?: return@LaunchedEffect
        val total = rewardCoins * (if (doubled) 2 else 1)
        val steps = 10
        val startTime = System.currentTimeMillis()
        while (true) {
            val elapsed = (System.currentTimeMillis() - startTime) / 850f
            flyingCoinProgress = elapsed.coerceIn(0f, 1f)
            displayedCoins = currentCoins + (total * flyingCoinProgress).toInt()
            if (elapsed >= 1f) break
            if ((elapsed * steps).toInt() != ((elapsed - 0.08f) * steps).toInt()) {
                onPlayCoin()
            }
            delay(16L)
        }
        onPlayCoin()
        delay(120L)
        onClaimAndNext(doubled)
    }

    val coinsFormatted = remember(displayedCoins) {
        NumberFormat.getNumberInstance(Locale.US).format(displayedCoins)
    }
    val coinGain = rewardCoins * (if (claimingDoubled == true) 2 else 1)

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC803122E))
                .windowInsetsPadding(WindowInsets.displayCutout)
        ) {
            Canvas(
                modifier = Modifier
                    .size(460.dp)
                    .align(Alignment.Center)
                    .offset(y = (-40).dp)
                    .graphicsLayer { rotationZ = sunburstRotation }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f
                for (i in 0 until 12) {
                    val a = (i * 30.0) * PI / 180.0
                    drawLine(
                        color = Color(0x28FFD400),
                        start = center,
                        end = Offset(
                            center.x + (cos(a) * radius).toFloat(),
                            center.y + (sin(a) * radius).toFloat()
                        ),
                        strokeWidth = 34f
                    )
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                confetti.forEachIndexed { idx, (rx, ry, hex) ->
                    val y = ((ry + confettiTime + idx * 0.03f) % 1.0f) * size.height
                    val x = rx * size.width + sin(confettiTime * 8f + idx) * 18f
                    drawCircle(
                        color = Color(hex).copy(alpha = 0.8f),
                        radius = 7f,
                        center = Offset(x, y)
                    )
                }
            }

            // Top Right Coin Counter Rack
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 16.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(Color(0xCC061B44))
                    .border(2.dp, ArcadeGold, RoundedCornerShape(21.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.hud_coin),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                    ArcadeOutlinedText(
                        text = coinsFormatted,
                        fontSize = 15.sp,
                        strokeWidthDp = 2.dp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Victory Ribbon locked to exact 1300:458 ratio
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1300f / 458f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.meadow_victory_ribbon),
                        contentDescription = "Level Complete",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    ArcadeOutlinedText(
                        text = "LEVEL $level",
                        fontSize = 22.sp,
                        color = Color.White,
                        strokeColor = Color(0xFF4B1D05),
                        strokeWidthDp = 3.dp,
                        modifier = Modifier.offset(y = (-8).dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 3 Arced Stars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        val isEarned = i <= revealedStars
                        val yShift = if (i == 2) (-12).dp else 0.dp
                        val scale by animateFloatAsState(
                            targetValue = if (isEarned) 1f else 0.84f,
                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
                            label = "star_scale_$i"
                        )
                        Box(
                            modifier = Modifier
                                .offset(y = yShift)
                                .size(if (i == 2) 70.dp else 58.dp)
                                .scale(scale),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isEarned) {
                                SparkleBurstSprite(modifier = Modifier.size(82.dp))
                            }
                            Image(
                                painter = painterResource(
                                    if (isEarned) R.drawable.meadow_star_gold else R.drawable.meadow_star_empty
                                ),
                                contentDescription = if (isEarned) "Earned Star" else "Empty Star",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Puppy Celebration on Meadow Victory Stage (exact 1074:489 ratio)
                Box(
                    modifier = Modifier
                        .size(width = 250.dp, height = 175.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Image(
                        painter = painterResource(R.drawable.meadow_victory_stage),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1074f / 489f)
                    )
                    PuppyCatchCelebration(
                        modifier = Modifier
                            .size(156.dp)
                            .offset(y = (-14).dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Spinning Coin Reward Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF0A2A6A), Color(0xFF1547A0))
                            )
                        )
                        .border(2.dp, ArcadeGold, RoundedCornerShape(24.dp))
                        .padding(horizontal = 20.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpinningCoinSprite(modifier = Modifier.size(32.dp))
                        ArcadeOutlinedText(
                            text = "+$coinGain",
                            fontSize = 23.sp,
                            color = ArcadeGold,
                            strokeWidthDp = 3.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (claimingDoubled == null) {
                    if (!hasAdsRemoved) {
                        ArcadePillButton(
                            text = "2X COINS (AD)",
                            bgResId = R.drawable.btn_arcade_purple,
                            onClick = { claimingDoubled = true },
                            tag = "victory_double_btn",
                            fontSize = 15.sp,
                            modifier = Modifier
                                .width(188.dp)
                                .aspectRatio(1036f / 422f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    ArcadePillButton(
                        text = if (hasAdsRemoved) "NEXT LEVEL" else "COLLECT",
                        bgResId = R.drawable.btn_arcade_green,
                        onClick = { claimingDoubled = hasAdsRemoved },
                        tag = "victory_next_btn",
                        fontSize = 17.sp,
                        modifier = Modifier
                            .width(188.dp)
                            .aspectRatio(1037f / 422f)
                    )
                } else {
                    ArcadeOutlinedText(
                        text = "COLLECTING COINS...",
                        fontSize = 16.sp,
                        color = ArcadeGold,
                        strokeWidthDp = 2.5.dp
                    )
                }
            }

            if (flyingCoinProgress in 0f..1f) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val w = maxWidth
                    val h = maxHeight
                    for (i in 0 until 6) {
                        val stagger = (flyingCoinProgress - i * 0.06f).coerceIn(0f, 1f)
                        if (stagger > 0f) {
                            val startX = w * 0.5f + ((i - 2.5f) * 12).dp
                            val startY = h * 0.64f
                            val endX = w - 64.dp
                            val endY = 34.dp
                            val curX = startX + (endX - startX) * stagger
                            val curY = startY + (endY - startY) * stagger - (4f * stagger * (1f - stagger) * 50f).dp
                            SpinningCoinSprite(
                                modifier = Modifier
                                    .offset(x = curX - 16.dp, y = curY - 16.dp)
                                    .size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FailDialog(
    levelNumber: Int = 1,
    lives: Int = 5,
    gameMode: GameMode,
    isWatchingAd: Boolean,
    onContinueAd: () -> Unit,
    onRetry: () -> Unit,
    onMenu: () -> Unit
) {
    val grayscale = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xBA0F2904))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 344.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Wooden cream frame locked to 706:929 aspect ratio
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(706f / 929f)
                ) {
                    Image(
                        painter = painterResource(R.drawable.meadow_pause_panel_bg),
                        contentDescription = "Level Failed",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 28.dp, end = 28.dp, top = 46.dp, bottom = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .aspectRatio(236f / 126f),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.meadow_bone_banner_gold),
                                contentDescription = "Level $levelNumber",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = "LEVEL $levelNumber",
                                color = Color(0xFF6D2D0A),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Text(
                            text = if (gameMode == GameMode.CLASSIC) {
                                "Almost there! Give the puppy 5 more moves."
                            } else {
                                "Time's up! Watch a quick ad for +30s."
                            },
                            color = Color(0xFF8B4513),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        PuppySadSprite(modifier = Modifier.size(110.dp))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                for (i in 0 until 5) {
                                    val active = i < lives
                                    Image(
                                        painter = painterResource(R.drawable.hud_heart),
                                        contentDescription = if (active) "Life Available" else "Life Lost",
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (active) null else grayscale,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .alpha(if (active) 1f else 0.3f)
                                    )
                                }
                            }
                            Text(
                                text = "$lives / 5 LIVES REMAINING",
                                color = Color(0xFF7C3B12),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.4.sp
                            )
                        }

                        if (isWatchingAd) {
                            CircularProgressIndicator(color = SkyRoyalTop, modifier = Modifier.size(36.dp))
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ArcadePillButton(
                                    text = "CONTINUE (+5)",
                                    bgResId = R.drawable.btn_arcade_green,
                                    onClick = onContinueAd,
                                    tag = "fail_continue_btn",
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .width(164.dp)
                                        .aspectRatio(1037f / 422f)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArcadePillButton(
                                        text = "TRY AGAIN",
                                        bgResId = R.drawable.btn_arcade_purple,
                                        onClick = onRetry,
                                        tag = "fail_retry_btn",
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .width(126.dp)
                                            .aspectRatio(1036f / 422f)
                                    )
                                    ArcadePillButton(
                                        text = "MAIN MENU",
                                        bgResId = R.drawable.btn_arcade_purple,
                                        onClick = onMenu,
                                        tag = "fail_menu_btn",
                                        fontSize = 11.5.sp,
                                        modifier = Modifier
                                            .width(126.dp)
                                            .aspectRatio(1036f / 422f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Overlapping Coral-Gold Ribbon at Top
                Box(
                    modifier = Modifier
                        .offset(y = (-30).dp)
                        .width(292.dp)
                        .aspectRatio(1179f / 361f)
                        .zIndex(20f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.meadow_fail_ribbon),
                        contentDescription = "Level Failed Ribbon",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    ArcadeOutlinedText(
                        text = if (gameMode == GameMode.CLASSIC) "OUT OF MOVES!" else "TIME'S UP!",
                        fontSize = 18.sp,
                        strokeColor = Color(0xFF6E2306),
                        strokeWidthDp = 3.dp,
                        modifier = Modifier.offset(y = (-6).dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RefillPowerUpDialog(
    type: PowerUpType,
    coins: Int,
    isWatchingAd: Boolean,
    onWatchAd: () -> Unit,
    onBuyWithCoins: () -> Unit,
    onDismiss: () -> Unit
) {
    val iconRes = when (type) {
        PowerUpType.HAMMER -> R.drawable.pu_hammer_normal
        PowerUpType.MOVE_BOOST -> R.drawable.pu_moves_normal
        PowerUpType.SHUFFLE -> R.drawable.pu_shuffle_normal
        PowerUpType.GHOST -> R.drawable.pu_ghost_normal
        PowerUpType.UNDO -> R.drawable.pu_undo_normal
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8030C22))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 335.dp)
                    .aspectRatio(706f / 929f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.meadow_pause_panel_bg),
                    contentDescription = "Refill Power-Up",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = type.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(66.dp)
                    )
                    ArcadeOutlinedText(
                        text = "REFILL ${type.title.uppercase()}",
                        fontSize = 18.sp,
                        color = ArcadeGold,
                        strokeColor = Color(0xFF4B1D05),
                        strokeWidthDp = 2.5.dp
                    )
                    Text(
                        text = type.description,
                        color = MeadowWoodDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    if (isWatchingAd) {
                        CircularProgressIndicator(color = SkyRoyalTop, modifier = Modifier.size(34.dp))
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ArcadePillButton(
                                text = "FREE +1 (AD)",
                                bgResId = R.drawable.btn_arcade_purple,
                                onClick = onWatchAd,
                                tag = "refill_ad_btn",
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .width(168.dp)
                                    .aspectRatio(1036f / 422f)
                            )
                            ArcadePillButton(
                                text = "GET 3 (${type.refillCost})",
                                bgResId = R.drawable.btn_arcade_green,
                                onClick = onBuyWithCoins,
                                enabled = coins >= type.refillCost,
                                tag = "refill_coins_btn",
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .width(168.dp)
                                    .aspectRatio(1037f / 422f)
                            )
                            Text(
                                text = "Cancel",
                                color = Color(0xFF6B3A18),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .clickable(onClick = onDismiss)
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .testTag("refill_cancel_btn")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RestartConfirmDialog(
    lives: Int = 5,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val remainingAfterRestart = (lives - 1).coerceAtLeast(0)
    val grayscale = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xDD02050A))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 350.dp)
                    .aspectRatio(410f / 559f)
            ) {
                val cardH = maxHeight
                Image(
                    painter = painterResource(R.drawable.dialog_restartgame),
                    contentDescription = "Restart Game",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                // 5 Hearts + Remaining lives count inside the designated red box (top ~ 56.5%)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = cardH * 0.565f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 5) {
                            val active = i < remainingAfterRestart
                            Image(
                                painter = painterResource(R.drawable.hud_heart),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                colorFilter = if (active) null else grayscale,
                                modifier = Modifier
                                    .size(22.dp)
                                    .alpha(if (active) 1f else 0.25f)
                            )
                        }
                    }
                    Text(
                        text = "$remainingAfterRestart LIVES REMAINING",
                        color = Color(0xFF4DB8FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp
                    )
                }

                // Bottom CANCEL & CONFIRM pills positioned inside bottom dark tray (bottom ~ 8%)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = -(cardH * 0.082f))
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcadePillButton(
                        text = "CANCEL",
                        bgResId = R.drawable.btn_arcade_purple,
                        onClick = onCancel,
                        tag = "restart_cancel_btn",
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .width(122.dp)
                            .aspectRatio(1036f / 422f)
                    )
                    ArcadePillButton(
                        text = "CONFIRM",
                        bgResId = R.drawable.btn_arcade_green,
                        onClick = onConfirm,
                        tag = "restart_confirm_btn",
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .width(122.dp)
                            .aspectRatio(1037f / 422f)
                    )
                }
            }
        }
    }
}

@Composable
fun QuitConfirmDialog(
    isGameScreen: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xDD02050A))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 350.dp)
                    .aspectRatio(388f / 482f)
            ) {
                val cardH = maxHeight
                Image(
                    painter = painterResource(R.drawable.dialog_quitgame),
                    contentDescription = if (isGameScreen) "Quit Level" else "Quit Game",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                // CANCEL & CONFIRM buttons inside bottom empty dark tray (bottom ~ 8.5%)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = -(cardH * 0.085f))
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcadePillButton(
                        text = "CANCEL",
                        bgResId = R.drawable.btn_arcade_purple,
                        onClick = onCancel,
                        tag = "quit_cancel_btn",
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .width(122.dp)
                            .aspectRatio(1036f / 422f)
                    )
                    ArcadePillButton(
                        text = "CONFIRM",
                        bgResId = R.drawable.btn_arcade_green,
                        onClick = onConfirm,
                        tag = "quit_confirm_btn",
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .width(122.dp)
                            .aspectRatio(1037f / 422f)
                    )
                }
            }
        }
    }
}
