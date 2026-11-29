package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PowerUpInventory
import com.example.model.PowerUpType
import com.example.ui.theme.MeadowCreamBottom
import com.example.ui.theme.MeadowCreamTop
import com.example.ui.theme.MeadowWoodDark

@Composable
fun PowerUpBar(
    inventory: PowerUpInventory,
    activePowerUp: PowerUpType?,
    canUndo: Boolean,
    hintCooldown: Boolean,
    onPowerUpClick: (PowerUpType) -> Unit,
    onHintClick: () -> Unit,
    onRestartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 400.dp)
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Warm Cream-Wood Booster Tray (Hammer | +5 Moves | Shuffle | Ghost)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MeadowCreamTop, MeadowCreamBottom)
                    )
                )
                .border(2.5.dp, Color(0xFF8C4E24), RoundedCornerShape(22.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoosterSlot(
                type = PowerUpType.HAMMER,
                label = "HAMMER",
                count = inventory.hammer,
                isActive = activePowerUp == PowerUpType.HAMMER,
                normalRes = R.drawable.pu_hammer_normal,
                activeRes = R.drawable.pu_hammer_active,
                disabledRes = R.drawable.pu_hammer_disabled,
                onClick = { onPowerUpClick(PowerUpType.HAMMER) },
                modifier = Modifier.weight(1f)
            )
            BoosterSlot(
                type = PowerUpType.MOVE_BOOST,
                label = "+5 MOVES",
                count = inventory.moveBoost,
                isActive = activePowerUp == PowerUpType.MOVE_BOOST,
                normalRes = R.drawable.pu_moves_normal,
                activeRes = R.drawable.pu_moves_active,
                disabledRes = R.drawable.pu_moves_disabled,
                onClick = { onPowerUpClick(PowerUpType.MOVE_BOOST) },
                modifier = Modifier.weight(1f)
            )
            BoosterSlot(
                type = PowerUpType.SHUFFLE,
                label = "SHUFFLE",
                count = inventory.shuffle,
                isActive = activePowerUp == PowerUpType.SHUFFLE,
                normalRes = R.drawable.pu_shuffle_normal,
                activeRes = R.drawable.pu_shuffle_active,
                disabledRes = R.drawable.pu_shuffle_disabled,
                onClick = { onPowerUpClick(PowerUpType.SHUFFLE) },
                modifier = Modifier.weight(1f)
            )
            BoosterSlot(
                type = PowerUpType.GHOST,
                label = "GHOST",
                count = inventory.ghost,
                isActive = activePowerUp == PowerUpType.GHOST,
                normalRes = R.drawable.pu_ghost_normal,
                activeRes = R.drawable.pu_ghost_active,
                disabledRes = R.drawable.pu_ghost_disabled,
                onClick = { onPowerUpClick(PowerUpType.GHOST) },
                modifier = Modifier.weight(1f)
            )
        }

        // Bottom Primary Dock: [Settings Gear] + [Centered Cream Pill (372:135): Hint | Undo | Reset] + [Spacer]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DockIconButton(
                resId = R.drawable.meadow_btn_settings,
                contentDescription = "Pause Settings",
                onClick = onSettingsClick,
                tag = "btn_game_settings",
                modifier = Modifier
                    .height(52.dp)
                    .aspectRatio(195f / 207f)
            )

            // Cream Pill Background locked to its exact 372:135 natural aspect ratio
            Box(
                modifier = Modifier
                    .height(58.dp)
                    .aspectRatio(372f / 135f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.meadow_dock_pill_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockIconButton(
                        resId = R.drawable.meadow_btn_hint,
                        contentDescription = "Hint",
                        enabled = !hintCooldown,
                        onClick = onHintClick,
                        tag = "btn_game_hint",
                        modifier = Modifier
                            .height(44.dp)
                            .aspectRatio(194f / 207f)
                    )
                    Box(contentAlignment = Alignment.Center) {
                        DockIconButton(
                            resId = R.drawable.meadow_btn_undo,
                            contentDescription = "Undo",
                            enabled = canUndo,
                            onClick = { onPowerUpClick(PowerUpType.UNDO) },
                            tag = "btn_game_undo",
                            modifier = Modifier
                                .height(44.dp)
                                .aspectRatio(195f / 207f)
                        )
                        val undoCount = inventory.undo
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (undoCount > 0) Color(0xFFFFD400) else Color(0xFFEF4444))
                                .border(1.5.dp, Color(0xFF6B3310), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (undoCount > 0) "$undoCount" else "+",
                                color = if (undoCount > 0) MeadowWoodDark else Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    DockIconButton(
                        resId = R.drawable.meadow_btn_reset,
                        contentDescription = "Reset Level",
                        onClick = onRestartClick,
                        tag = "btn_game_reset",
                        modifier = Modifier
                            .height(44.dp)
                            .aspectRatio(195f / 207f)
                    )
                }
            }

            // Balancing spacer so cream pill sits dead-center
            Spacer(modifier = Modifier.width(49.dp))
        }
    }
}

@Composable
private fun BoosterSlot(
    type: PowerUpType,
    label: String,
    count: Int,
    isActive: Boolean,
    @DrawableRes normalRes: Int,
    @DrawableRes activeRes: Int,
    @DrawableRes disabledRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else if (isActive) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
        label = "booster_scale"
    )

    val spriteRes = when {
        isActive -> activeRes
        count <= 0 -> disabledRes
        else -> normalRes
    }

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isActive) Color(0x33FFD400) else Color(0x66FFFDF7)
            )
            .border(
                width = if (isActive) 2.dp else 1.5.dp,
                color = if (isActive) Color(0xFFFFB800) else Color(0x448C4E24),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("powerup_${type.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Image(
                painter = painterResource(spriteRes),
                contentDescription = type.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = label,
                color = MeadowWoodDark,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 2.dp, end = 3.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(if (count > 0) Color(0xFFFBBF24) else Color(0xFFEF4444))
                .border(1.2.dp, Color(0xFF6B3310), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (count > 0) "$count" else "+",
                color = if (count > 0) MeadowWoodDark else Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun DockIconButton(
    @DrawableRes resId: Int,
    contentDescription: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
        label = "dock_btn_scale"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .alpha(if (enabled) 1f else 0.55f)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
