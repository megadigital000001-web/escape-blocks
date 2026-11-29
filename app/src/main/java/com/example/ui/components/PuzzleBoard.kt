package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.engine.LevelGenerator
import com.example.model.*
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.NeonRed
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PuzzleBoard(
    levelNumber: Int,
    blocks: List<BlockData>,
    gates: List<ScrewGate>,
    gridSize: Int,
    gameMode: GameMode,
    activePowerUp: PowerUpType?,
    isGhostActive: Boolean,
    isWon: Boolean,
    isExiting: Boolean,
    activeHint: HintMove?,
    smashingBlockId: Int?,
    hammerSmashTarget: HammerSmashTarget?,
    showTutorial: Boolean,
    tutorialStep: Int,
    particles: List<BoardParticle>,
    timeBonuses: List<TimeBonusPopup>,
    shakeCount: Int,
    onMoveBlock: (Int, Int, Int) -> Unit,
    onRotateBlock: (Int) -> Unit,
    onBlockTapped: (BlockData) -> Unit,
    onCellStep: (Int) -> Unit,
    onTileAppear: (Int) -> Unit,
    onHammerImpact: () -> Unit,
    onHammerComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeCount) {
        if (shakeCount > 0) {
            for (v in listOf(-8f, 8f, -6f, 6f, -3f, 3f, 0f)) {
                shakeOffset.animateTo(v, tween(35))
            }
        }
    }

    LaunchedEffect(levelNumber, gameMode) {
        val count = blocks.size.coerceAtMost(8)
        for (i in 0 until count) {
            onTileAppear(i)
            delay(42L)
        }
    }

    val isClassic = gameMode == GameMode.CLASSIC

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 445.dp)
            .graphicsLayer { translationX = shakeOffset.value },
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(963f / 957f),
            contentAlignment = Alignment.Center
        ) {
            val frameW = maxWidth
            val frameH = maxHeight

            // Meadow Wooden & Golden Clay Frame Artwork (963x957 exact ratio)
            Image(
                painter = painterResource(R.drawable.meadow_board_frame),
                contentDescription = "Puzzle Board Frame",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // Red Exit Arrow (row 2 exit on right edge for Classic mode)
            if (isClassic) {
                val exitPulse by rememberInfiniteTransition(label = "exit_pulse").animateFloat(
                    initialValue = 0f,
                    targetValue = 4.5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(if (isExiting) 420 else 780, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "exit_shift"
                )
                Image(
                    painter = painterResource(R.drawable.meadow_exit_arrow_red),
                    contentDescription = "Exit",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = frameW * 0.876f + exitPulse.dp,
                            y = frameH * 0.382f
                        )
                        .width(frameW * 0.098f)
                        .height(frameH * 0.120f)
                        .zIndex(7f)
                )
            }

            // Inner Grid Window aligned 1:1 with the 6x6 baked golden clay tiles in meadow_board_frame
            val pitW = frameW * 0.75597f
            val pitH = frameH * 0.75758f
            val pitLeft = frameW * 0.11942f
            val pitTop = frameH * 0.12644f
            val cellW = pitW / gridSize.toFloat()
            val cellH = pitH / gridSize.toFloat()
            val cellWPx = with(LocalDensity.current) { cellW.toPx() }
            val cellHPx = with(LocalDensity.current) { cellH.toPx() }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = pitLeft, y = pitTop)
                    .width(pitW)
                    .height(pitH)
                    .zIndex(10f)
            ) {
                // Only show the 8x8 pit backdrop + lines in Screw Escape mode;
                // Classic mode uses the hand-painted 6x6 clay tiles directly from meadow_board_frame!
                if (!isClassic) {
                    Image(
                        painter = painterResource(R.drawable.meadow_board_pit),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val lineCol = Color(0x365B2D0C)
                        for (i in 1 until gridSize) {
                            val x = size.width * (i.toFloat() / gridSize)
                            drawLine(lineCol, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                            val y = size.height * (i.toFloat() / gridSize)
                            drawLine(lineCol, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                        }
                    }

                    gates.forEach { gate ->
                        ScrewGateIndicator(
                            gate = gate,
                            cellW = cellW,
                            cellH = cellH,
                            pitW = pitW,
                            pitH = pitH
                        )
                    }
                }

                // Active Puzzle Blocks
                blocks.forEachIndexed { idx, block ->
                    key(block.id) {
                        val isTargetExiting = isClassic && isExiting && block.type == BlockType.TARGET
                        val isSmashing = smashingBlockId == block.id
                        val isTutorialActive = showTutorial && (
                            (isClassic && ((tutorialStep == 0 && block.id == 2) || (tutorialStep == 1 && block.id == 1))) ||
                                (!isClassic && ((tutorialStep == 0 && block.id == 101) || (tutorialStep == 1 && block.id == 101) || (tutorialStep == 2 && block.id == 102)))
                            )
                        val hintForBlock = activeHint?.takeIf { it.blockId == block.id }

                        MeadowBlockItem(
                            block = block,
                            allBlocks = blocks,
                            gates = gates,
                            gridSize = gridSize,
                            gameMode = gameMode,
                            cellW = cellW,
                            cellH = cellH,
                            cellWPx = cellWPx,
                            cellHPx = cellHPx,
                            isHammerMode = activePowerUp == PowerUpType.HAMMER,
                            isGhostActive = isGhostActive,
                            isTargetExiting = isTargetExiting,
                            isSmashing = isSmashing,
                            isTutorialHighlight = isTutorialActive,
                            hintMove = hintForBlock,
                            appearIndex = idx,
                            onMoveBlock = onMoveBlock,
                            onRotateBlock = onRotateBlock,
                            onBlockTapped = onBlockTapped,
                            onCellStep = onCellStep
                        )
                    }
                }

                // Tutorial Arrow & Label Overlay for Classic Level 1
                if (showTutorial && isClassic) {
                    ClassicTutorialOverlay(
                        tutorialStep = tutorialStep,
                        cellW = cellW,
                        cellH = cellH
                    )
                }

                // Hammer Parabolic Smash Overlay
                if (hammerSmashTarget != null) {
                    HammerSmashOverlay(
                        target = hammerSmashTarget,
                        pitW = pitW,
                        pitH = pitH,
                        onImpact = onHammerImpact,
                        onComplete = onHammerComplete
                    )
                }

                // Particle Burst Overlay
                if (particles.isNotEmpty()) {
                    ParticlesOverlay(particles = particles)
                }

                // Time/Move Bonus Floating Text
                timeBonuses.forEach { bonus ->
                    TimeBonusToast(text = bonus.text, modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Composable
private fun MeadowBlockItem(
    block: BlockData,
    allBlocks: List<BlockData>,
    gates: List<ScrewGate>,
    gridSize: Int,
    gameMode: GameMode,
    cellW: Dp,
    cellH: Dp,
    cellWPx: Float,
    cellHPx: Float,
    isHammerMode: Boolean,
    isGhostActive: Boolean,
    isTargetExiting: Boolean,
    isSmashing: Boolean,
    isTutorialHighlight: Boolean,
    hintMove: HintMove?,
    appearIndex: Int,
    onMoveBlock: (Int, Int, Int) -> Unit,
    onRotateBlock: (Int) -> Unit,
    onBlockTapped: (BlockData) -> Unit,
    onCellStep: (Int) -> Unit
) {
    val wCells = if (block.dir == Direction.H) block.size else 1
    val hCells = if (block.dir == Direction.V) block.size else 1

    val constraints = remember(block, allBlocks, gates, gridSize, gameMode, isGhostActive) {
        if (gameMode == GameMode.CLASSIC) {
            LevelGenerator.getConstraints(block, allBlocks, isGhostActive, gridSize)
        } else {
            LevelGenerator.getScrewConstraints(block, allBlocks, gridSize, gates, isScrambling = false)
        }
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragGridX by remember(block.x) { mutableFloatStateOf(block.x.toFloat()) }
    var dragGridY by remember(block.y) { mutableFloatStateOf(block.y.toFloat()) }
    var lastStepCell by remember(block.x, block.y) { mutableIntStateOf(if (block.dir == Direction.H) block.x else block.y) }
    var stepCounter by remember { mutableIntStateOf(0) }

    val targetX = if (isTargetExiting) 6.8f else if (isDragging) dragGridX else block.x.toFloat()
    val targetY = if (isDragging) dragGridY else block.y.toFloat()

    val animX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = if (isDragging) snap() else if (isTargetExiting) tween(480, easing = FastOutSlowInEasing) else spring(dampingRatio = 0.72f, stiffness = 460f),
        label = "block_x"
    )
    val animY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = if (isDragging) snap() else spring(dampingRatio = 0.72f, stiffness = 460f),
        label = "block_y"
    )

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((appearIndex * 38L).coerceAtMost(280L))
        appeared = true
    }
    val appearScale by animateFloatAsState(
        targetValue = if (isSmashing) 1.06f else if (appeared) 1f else 0.76f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "appear_scale"
    )

    val isTarget = block.type == BlockType.TARGET
    val drawableRes = when {
        gameMode == GameMode.CLASSIC && (isTarget || block.color == BlockColor.RED) -> R.drawable.block_target_bone_h2
        block.dir == Direction.H && block.size >= 3 -> R.drawable.block_blue_h3
        block.dir == Direction.H -> R.drawable.block_blue_h2
        block.size >= 3 -> R.drawable.block_blue_v3
        else -> R.drawable.block_blue_v2
    }

    val zOrder = when {
        isDragging -> 40f
        hintMove != null || isTutorialHighlight -> 35f
        isTarget -> 20f
        else -> 10f
    }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (animX * cellWPx).roundToInt(),
                    y = (animY * cellHPx).roundToInt()
                )
            }
            .width(cellW * wCells)
            .height(cellH * hCells)
            .zIndex(zOrder)
            .padding(2.5.dp)
            .scale(appearScale)
            .alpha(if (isGhostActive) 0.85f else 1f)
            .clickable(enabled = isHammerMode || gameMode == GameMode.SCREW) {
                if (isHammerMode) {
                    onBlockTapped(block)
                } else if (gameMode == GameMode.SCREW) {
                    onRotateBlock(block.id)
                }
            }
            .pointerInput(block.id, block.x, block.y, constraints, isHammerMode, gameMode) {
                if (isHammerMode) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        isDragging = true
                        dragGridX = block.x.toFloat()
                        dragGridY = block.y.toFloat()
                        lastStepCell = if (block.dir == Direction.H) block.x else block.y
                    },
                    onDragEnd = {
                        val finalX = dragGridX.roundToInt().coerceIn(constraints.minX, constraints.maxX)
                        val finalY = dragGridY.roundToInt().coerceIn(constraints.minY, constraints.maxY)
                        isDragging = false
                        onMoveBlock(block.id, finalX, finalY)
                    },
                    onDragCancel = {
                        isDragging = false
                        dragGridX = block.x.toFloat()
                        dragGridY = block.y.toFloat()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (gameMode == GameMode.CLASSIC) {
                            if (block.dir == Direction.H) {
                                dragGridX = (dragGridX + dragAmount.x / cellWPx)
                                    .coerceIn(constraints.minX.toFloat(), constraints.maxX.toFloat())
                                val currCell = dragGridX.roundToInt()
                                if (currCell != lastStepCell) {
                                    lastStepCell = currCell
                                    stepCounter++
                                    onCellStep(stepCounter)
                                }
                            } else {
                                dragGridY = (dragGridY + dragAmount.y / cellHPx)
                                    .coerceIn(constraints.minY.toFloat(), constraints.maxY.toFloat())
                                val currCell = dragGridY.roundToInt()
                                if (currCell != lastStepCell) {
                                    lastStepCell = currCell
                                    stepCounter++
                                    onCellStep(stepCounter)
                                }
                            }
                        } else {
                            if (abs(dragAmount.x) >= abs(dragAmount.y)) {
                                dragGridX = (dragGridX + dragAmount.x / cellWPx)
                                    .coerceIn(constraints.minX.toFloat(), constraints.maxX.toFloat())
                            } else {
                                dragGridY = (dragGridY + dragAmount.y / cellHPx)
                                    .coerceIn(constraints.minY.toFloat(), constraints.maxY.toFloat())
                            }
                            val currCell = if (block.dir == Direction.H) dragGridX.roundToInt() else dragGridY.roundToInt()
                            if (currCell != lastStepCell) {
                                lastStepCell = currCell
                                stepCounter++
                                onCellStep(stepCounter)
                            }
                        }
                    }
                )
            }
            .testTag("puzzle_block_${block.id}"),
        contentAlignment = Alignment.Center
    ) {
        if (gameMode == GameMode.CLASSIC) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = if (isTarget) "Bone Target Block" else "Obstacle Block",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (hintMove != null || isTutorialHighlight) {
                            Modifier.border(2.5.dp, ArcadeGold, RoundedCornerShape(10.dp))
                        } else if (isDragging) {
                            Modifier.border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
            )
        } else {
            val baseColor = block.color?.let { Color(it.hex) } ?: Color(0xFF475569)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(baseColor.copy(alpha = 0.95f), baseColor.copy(alpha = 0.65f))
                        )
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                    contentDescription = "Tap to rotate",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (isHammerMode && !isTarget) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(NeonRed.copy(alpha = 0.25f))
                    .border(2.dp, NeonRed, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("TAP", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        } else if (isHammerMode && isTarget) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xD90A1328))
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text("SAFE", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
            }
        }

        if (hintMove != null) {
            val icon = when (hintMove.direction) {
                HintDirection.LEFT -> Icons.AutoMirrored.Filled.ArrowBack
                HintDirection.RIGHT -> Icons.AutoMirrored.Filled.ArrowForward
                HintDirection.UP -> Icons.Default.ArrowUpward
                HintDirection.DOWN -> Icons.Default.ArrowDownward
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xDD091B42))
                    .border(1.5.dp, ArcadeGold, RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Hint Direction",
                    tint = ArcadeGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ClassicTutorialOverlay(
    tutorialStep: Int,
    cellW: Dp,
    cellH: Dp
) {
    val pulse by rememberInfiniteTransition(label = "tut").animateFloat(
        initialValue = 0f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "tut_slide"
    )
    if (tutorialStep == 0) {
        Box(
            modifier = Modifier
                .offset(x = cellW * 4.15f, y = cellH * 2.2f + pulse.dp)
                .zIndex(50f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xDD091B42))
                .border(2.dp, ArcadeGold, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Default.TouchApp, contentDescription = "Slide Down", tint = ArcadeGold, modifier = Modifier.size(18.dp))
                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    } else {
        Box(
            modifier = Modifier
                .offset(x = cellW * 1.4f + pulse.dp, y = cellH * 2.15f)
                .zIndex(50f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xDD091B42))
                .border(2.dp, ArcadeGold, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Default.TouchApp, contentDescription = "Slide Right", tint = ArcadeGold, modifier = Modifier.size(18.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ScrewGateIndicator(
    gate: ScrewGate,
    cellW: Dp,
    cellH: Dp,
    pitW: Dp,
    pitH: Dp
) {
    val c = Color(gate.color.hex)
    val modifier = when (gate.side) {
        GateSide.TOP -> Modifier
            .offset(x = cellW * gate.index + cellW * 0.1f, y = (-5).dp)
            .width(cellW * 0.8f)
            .height(8.dp)
        GateSide.BOTTOM -> Modifier
            .offset(x = cellW * gate.index + cellW * 0.1f, y = pitH - 3.dp)
            .width(cellW * 0.8f)
            .height(8.dp)
        GateSide.LEFT -> Modifier
            .offset(x = (-5).dp, y = cellH * gate.index + cellH * 0.1f)
            .width(8.dp)
            .height(cellH * 0.8f)
        GateSide.RIGHT -> Modifier
            .offset(x = pitW - 3.dp, y = cellH * gate.index + cellH * 0.1f)
            .width(8.dp)
            .height(cellH * 0.8f)
    }
    Box(
        modifier = modifier
            .zIndex(25f)
            .clip(RoundedCornerShape(4.dp))
            .background(c)
            .border(1.5.dp, Color.White, RoundedCornerShape(4.dp))
    )
}

@Composable
private fun HammerSmashOverlay(
    target: HammerSmashTarget,
    pitW: Dp,
    pitH: Dp,
    onImpact: () -> Unit,
    onComplete: () -> Unit
) {
    var phase by remember { mutableIntStateOf(0) }
    var strikeFrame by remember { mutableIntStateOf(0) }
    val flyProgress = remember { Animatable(0f) }

    LaunchedEffect(target.blockId) {
        phase = 0
        flyProgress.snapTo(0f)
        flyProgress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        phase = 1
        strikeFrame = 0
        delay(50L)
        strikeFrame = 1
        delay(60L)
        strikeFrame = 2
        delay(60L)
        strikeFrame = 3
        phase = 2
        onImpact()
        delay(590L)
        onComplete()
    }

    val endX = pitW * target.targetNormX
    val endY = pitH * target.targetNormY
    val startX = pitW * 0.85f
    val startY = pitH * 1.05f
    val t = flyProgress.value
    val curX = startX + (endX - startX) * t
    val arcLift = (4f * t * (1f - t)) * 68f
    val curY = startY + (endY - startY) * t - arcLift.dp

    Box(modifier = Modifier.fillMaxSize().zIndex(60f)) {
        when (phase) {
            0 -> {
                Image(
                    painter = painterResource(R.drawable.meadow_hammer_prop),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = curX - 38.dp, y = curY - 38.dp)
                        .size(76.dp)
                        .graphicsLayer { rotationZ = -25f + t * 50f }
                )
            }
            1 -> {
                SpriteSheetFrame(
                    resId = R.drawable.meadow_hammer_smash_sheet,
                    frameCount = 4,
                    frameIndex = strikeFrame,
                    modifier = Modifier
                        .offset(x = endX - 58.dp, y = endY - 58.dp)
                        .size(116.dp)
                )
            }
            else -> {
                Image(
                    painter = painterResource(R.drawable.meadow_hammer_impact_burst),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = endX - 60.dp, y = endY - 60.dp)
                        .size(120.dp)
                )
            }
        }
    }
}

@Composable
private fun ParticlesOverlay(particles: List<BoardParticle>) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(particles.size) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, tween(800, easing = LinearOutSlowInEasing))
    }
    Canvas(modifier = Modifier.fillMaxSize().zIndex(55f)) {
        val p = animProgress.value
        particles.forEach { pt ->
            val cx = (pt.normX + pt.vx * p) * size.width
            val cy = (pt.normY + pt.vy * p + 0.18f * p * p) * size.height
            drawCircle(
                color = Color(pt.colorHex).copy(alpha = (1f - p).coerceIn(0f, 1f)),
                radius = (8f * (1f - p * 0.5f)).coerceAtLeast(2f),
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
private fun TimeBonusToast(text: String, modifier: Modifier = Modifier) {
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, tween(900))
    }
    Box(
        modifier = modifier
            .zIndex(70f)
            .offset(y = (-rise.value * 44f).dp)
            .alpha(1f - rise.value * 0.85f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xDD091B42))
            .border(2.dp, ArcadeGold, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        ArcadeOutlinedText(
            text = text,
            fontSize = 18.sp,
            color = ArcadeGold,
            strokeWidthDp = 2.5.dp
        )
    }
}
