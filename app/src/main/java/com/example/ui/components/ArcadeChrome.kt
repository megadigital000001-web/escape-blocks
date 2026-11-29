package com.example.ui.components

import android.graphics.BitmapFactory
import android.os.Build
import android.view.WindowManager
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.model.PuppyMood
import com.example.ui.Screen
import com.example.ui.theme.ArcadeStrokeNavy
import com.example.ui.theme.HudTextNavy
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun rememberDecodedBitmap(@DrawableRes resId: Int): ImageBitmap {
    val context = LocalContext.current
    return remember(resId) {
        BitmapFactory.decodeResource(context.resources, resId).asImageBitmap()
    }
}

@Composable
fun SpriteSheetFrame(
    @DrawableRes resId: Int,
    frameCount: Int,
    frameIndex: Int,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberDecodedBitmap(resId)
    val safeIndex = frameIndex.coerceIn(0, (frameCount - 1).coerceAtLeast(0))
    val frameWidth = (bitmap.width / frameCount.coerceAtLeast(1)).coerceAtLeast(1)

    Canvas(modifier = modifier) {
        drawImage(
            image = bitmap,
            srcOffset = IntOffset(safeIndex * frameWidth, 0),
            srcSize = IntSize(frameWidth, bitmap.height),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(
                size.width.roundToInt().coerceAtLeast(1),
                size.height.roundToInt().coerceAtLeast(1)
            )
        )
    }
}

@Composable
fun ArcadeOutlinedText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    strokeColor: Color = ArcadeStrokeNavy,
    strokeWidthDp: Dp = 3.dp,
    fontWeight: FontWeight = FontWeight.Black,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 1,
    letterSpacing: TextUnit = 0.4.sp
) {
    val strokePx = with(LocalDensity.current) { strokeWidthDp.toPx() }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            letterSpacing = letterSpacing,
            style = TextStyle(
                color = strokeColor,
                drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round)
            )
        )
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            letterSpacing = letterSpacing
        )
    }
}

@Composable
fun ImmersiveDialogEffect() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.parent as? DialogWindowProvider)?.window
        if (window != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        onDispose {}
    }
}

@Composable
fun ArcadePillButton(
    text: String,
    @DrawableRes bgResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "arcade_btn",
    fontSize: TextUnit = 16.sp,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "arcade_btn_scale"
    )

    // Keep the exact original artwork shape (no rounded clip or height stretching),
    // while maintaining at least a 48dp accessible hit wrapper around smaller sizes.
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = modifier
                .scale(scale)
                .alpha(if (enabled) 1f else 0.48f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(bgResId),
                contentDescription = text,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            ArcadeOutlinedText(
                text = text,
                fontSize = fontSize,
                strokeColor = Color(0xFF05163C),
                strokeWidthDp = 3.dp,
                letterSpacing = 0.7.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
fun ArcadeLifeCoinsBar(
    lives: Int,
    timeUntilNextLife: Int,
    coins: Int,
    onAddLifeClick: () -> Unit,
    onAddCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coinFmt = remember(coins) {
        NumberFormat.getNumberInstance(Locale.US).format(coins)
    }
    val lifeLabel = remember(lives, timeUntilNextLife) {
        if (lives >= 5 || timeUntilNextLife <= 0) "Full"
        else {
            val mins = timeUntilNextLife / 60
            val secs = timeUntilNextLife % 60
            String.format(Locale.US, "%d:%02d", mins, secs)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Lives Capsule (matches hud_capsule.png 2.464 ratio + overlapping heart)
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(onClick = onAddLifeClick)
                .padding(vertical = 3.dp)
                .testTag("header_lives_capsule"),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .height(38.dp)
                    .aspectRatio(993f / 403f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.hud_capsule),
                    contentDescription = "Lives Container",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = lifeLabel,
                    color = HudTextNavy,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 24.dp, end = 8.dp)
                )
            }

            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.hud_heart),
                    contentDescription = "Life Heart",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                ArcadeOutlinedText(
                    text = "$lives",
                    fontSize = 14.sp,
                    color = Color.White,
                    strokeColor = Color(0xFF5A000A),
                    strokeWidthDp = 2.dp,
                    modifier = Modifier.offset(y = (-1).dp)
                )
            }
        }

        // Coins Capsule (matches hud_capsule.png + overlapping gold coin + bottom-right plus badge)
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(onClick = onAddCoinsClick)
                .padding(vertical = 3.dp)
                .testTag("header_coins_capsule"),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .height(38.dp)
                    .aspectRatio(993f / 403f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.hud_capsule),
                    contentDescription = "Coins Container",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = coinFmt,
                    color = HudTextNavy,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 24.dp, end = 8.dp)
                )
            }

            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.hud_coin),
                    contentDescription = "Gold Coin",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Image(
                    painter = painterResource(R.drawable.hud_plus_btn),
                    contentDescription = "Buy Coins",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ArcadeBottomNav(
    activeTab: Screen,
    onSelectScreen: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val navRes = when (activeTab) {
        Screen.SHOP -> R.drawable.nav_shop
        Screen.SETTINGS -> R.drawable.nav_settings
        else -> R.drawable.nav_home
    }

    val (shopW, homeW, settingsW) = when (activeTab) {
        Screen.SHOP -> Triple(0.42f, 0.28f, 0.30f)
        Screen.SETTINGS -> Triple(0.28f, 0.28f, 0.44f)
        else -> Triple(0.31f, 0.38f, 0.31f)
    }

    // Anchored directly to the bottom edge of the screen (no system-bar bottom gap)
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        val navWidth = maxWidth.coerceAtMost(460.dp)
        val navHeight = navWidth * (288f / 943f)

        // Seamless royal-blue + gold-trimmed extension strip across full width behind lower 79% of nav bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(navHeight * 0.79f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0069FF), Color(0xFF0055E5), Color(0xFF003EC2))
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color(0xFFFFB800))
                    .align(Alignment.TopCenter)
            )
        }

        // Crisp unstretched Bottom Nav Bar Image (exact 943:288 aspect ratio) touching screen bottom
        Box(
            modifier = Modifier
                .width(navWidth)
                .height(navHeight)
                .align(Alignment.BottomCenter)
                .zIndex(2f)
        ) {
            Image(
                painter = painterResource(navRes),
                contentDescription = "Bottom Navigation",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(shopW)
                        .fillMaxHeight()
                        .clickable { onSelectScreen(Screen.SHOP) }
                        .testTag("nav_tab_shop")
                )
                Box(
                    modifier = Modifier
                        .weight(homeW)
                        .fillMaxHeight()
                        .clickable { onSelectScreen(Screen.MENU) }
                        .testTag("nav_tab_home")
                )
                Box(
                    modifier = Modifier
                        .weight(settingsW)
                        .fillMaxHeight()
                        .clickable { onSelectScreen(Screen.SETTINGS) }
                        .testTag("nav_tab_settings")
                )
            }
        }
    }
}

@Composable
fun AnimatedPuppySprite(
    mood: PuppyMood,
    modifier: Modifier = Modifier
) {
    var frame by remember { mutableIntStateOf(0) }

    LaunchedEffect(mood) {
        when (mood) {
            PuppyMood.WON -> {
                var toggle = false
                while (true) {
                    frame = if (toggle) 2 else 3
                    toggle = !toggle
                    delay(220L)
                }
            }
            PuppyMood.HAPPY -> {
                frame = 2
                delay(420L)
                frame = 1
            }
            PuppyMood.IDLE -> {
                while (true) {
                    frame = 0
                    delay(1750L)
                    frame = 1
                    delay(360L)
                }
            }
        }
    }

    SpriteSheetFrame(
        resId = R.drawable.meadow_puppy_sprite_sheet,
        frameCount = 4,
        frameIndex = frame,
        modifier = modifier
    )
}

@Composable
fun PuppyCatchCelebration(modifier: Modifier = Modifier) {
    var phase by remember { mutableIntStateOf(0) } // 0=wait, 1=leap, 2=caught, 3=celebrate
    var joyFrame by remember { mutableIntStateOf(2) }
    var showSparkle by remember { mutableStateOf(false) }

    val boneProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        phase = 0
        boneProgress.snapTo(0f)
        boneProgress.animateTo(0.45f, tween(350, easing = FastOutSlowInEasing))
        phase = 1
        boneProgress.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        phase = 2
        showSparkle = true
        delay(450L)
        phase = 3
        delay(450L)
        showSparkle = false
        while (true) {
            joyFrame = if (joyFrame == 3) 2 else 3
            delay(280L)
        }
    }

    val activeFrame = when (phase) {
        0 -> 0
        1 -> 1
        2 -> 2
        else -> joyFrame
    }

    val bounceOffset by animateDpAsState(
        targetValue = when (phase) {
            1 -> (-10).dp
            2 -> 2.dp
            3 -> if (joyFrame == 3) (-8).dp else 0.dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "puppy_celebrate_bounce"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = phase <= 1,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.35f),
            modifier = Modifier.zIndex(30f)
        ) {
            val t = boneProgress.value
            val bx = 148f - 124f * t
            val by = -60f + 24f * t
            val rot = 200f - 214f * t
            Image(
                painter = painterResource(R.drawable.meadow_flying_bone),
                contentDescription = "Flying Dog Bone",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = bx.dp, y = by.dp)
                    .size(60.dp)
                    .graphicsLayer { rotationZ = rot }
            )
        }

        if (showSparkle) {
            SparkleBurstSprite(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(25f)
            )
        }

        SpriteSheetFrame(
            resId = R.drawable.meadow_puppy_catch_sheet,
            frameCount = 4,
            frameIndex = activeFrame,
            modifier = Modifier
                .fillMaxSize()
                .offset(y = bounceOffset)
                .zIndex(20f)
        )
    }
}

@Composable
fun PuppySadSprite(modifier: Modifier = Modifier) {
    val sequence = remember { listOf(0, 1, 2, 1, 3, 1) }
    var idx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(720L)
            idx = (idx + 1) % sequence.size
        }
    }
    SpriteSheetFrame(
        resId = R.drawable.meadow_puppy_sad_sheet,
        frameCount = 4,
        frameIndex = sequence[idx],
        modifier = modifier
    )
}

@Composable
fun SpinningCoinSprite(modifier: Modifier = Modifier) {
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(65L)
            frame = (frame + 1) % 6
        }
    }
    SpriteSheetFrame(
        resId = R.drawable.meadow_coin_spin_sheet,
        frameCount = 6,
        frameIndex = frame,
        modifier = modifier
    )
}

@Composable
fun SparkleBurstSprite(modifier: Modifier = Modifier) {
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(95L)
            frame = (frame + 1) % 4
        }
    }
    SpriteSheetFrame(
        resId = R.drawable.meadow_fx_sparkle_burst,
        frameCount = 4,
        frameIndex = frame,
        modifier = modifier
    )
}
