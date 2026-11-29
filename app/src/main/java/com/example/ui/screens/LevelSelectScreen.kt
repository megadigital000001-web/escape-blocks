package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.ui.components.ArcadeLifeCoinsBar
import com.example.ui.components.ArcadeOutlinedText
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.SkyNavBorderGold
import com.example.ui.theme.SkyRoyalDeep
import com.example.ui.theme.SkyRoyalTop

@Composable
fun LevelSelectScreen(
    gameMode: GameMode,
    unlockedLevel: Int,
    coins: Int,
    lives: Int,
    timeUntilNextLife: Int,
    getStarsForLevel: (Int) -> Int,
    onSelectMode: (GameMode) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onOpenShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val totalDisplayLevels = maxOf(50, unlockedLevel + 10)
    val levels = (1..totalDisplayLevels).toList()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_sky_arcade),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x55041030))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(top = 10.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(R.drawable.set_circle_back),
                    contentDescription = "Back",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack)
                        .testTag("level_select_back")
                )
                ArcadeOutlinedText(
                    text = "SELECT LEVEL",
                    fontSize = 22.sp,
                    color = ArcadeGold,
                    strokeWidthDp = 3.dp
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            ArcadeLifeCoinsBar(
                lives = lives,
                timeUntilNextLife = timeUntilNextLife,
                coins = coins,
                onAddLifeClick = onOpenShop,
                onAddCoinsClick = onOpenShop
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xA6041840))
                    .border(2.dp, SkyNavBorderGold.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ModePillTab(
                    label = "CLASSIC",
                    selected = gameMode == GameMode.CLASSIC,
                    onClick = { onSelectMode(GameMode.CLASSIC) },
                    tag = "tab_classic"
                )
                ModePillTab(
                    label = "SCREW ESCAPE",
                    selected = gameMode == GameMode.SCREW,
                    onClick = { onSelectMode(GameMode.SCREW) },
                    tag = "tab_screw"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 84.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                items(levels, key = { it }) { lvl ->
                    val unlocked = lvl <= unlockedLevel
                    val isCurrent = lvl == unlockedLevel
                    val stars = getStarsForLevel(lvl)

                    LevelGridCard(
                        level = lvl,
                        unlocked = unlocked,
                        isCurrent = isCurrent,
                        stars = stars,
                        onClick = { if (unlocked) onSelectLevel(lvl) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFF47DB1A), Color(0xFF1F9E0A)))
                else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color(0xFFD5E7FF),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun LevelGridCard(
    level: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    stars: Int,
    onClick: () -> Unit
) {
    val bgBrush = when {
        isCurrent -> Brush.verticalGradient(listOf(Color(0xFF47DB1A), Color(0xFF1A8E09)))
        unlocked -> Brush.verticalGradient(listOf(SkyRoyalTop, SkyRoyalDeep))
        else -> Brush.verticalGradient(listOf(Color(0xFF1A2B4C), Color(0xFF0E182D)))
    }
    val borderCol = when {
        isCurrent -> Color.White
        unlocked -> SkyNavBorderGold
        else -> Color(0xFF334766)
    }

    Column(
        modifier = Modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(2.5.dp, borderCol, RoundedCornerShape(18.dp))
            .alpha(if (unlocked) 1f else 0.7f)
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(6.dp)
            .testTag("level_card_$level"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!unlocked) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked",
                tint = Color(0xFF8AA2C7),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$level",
                color = Color(0xFF8AA2C7),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            ArcadeOutlinedText(
                text = "$level",
                fontSize = 22.sp,
                strokeWidthDp = 2.5.dp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (s in 1..3) {
                    Image(
                        painter = painterResource(
                            if (s <= stars) R.drawable.meadow_star_gold else R.drawable.meadow_star_empty
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
