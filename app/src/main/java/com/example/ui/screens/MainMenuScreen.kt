package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.GameMode
import com.example.ui.Screen
import com.example.ui.components.*
import com.example.ui.theme.SkyNavBorderGold

@Composable
fun MainMenuScreen(
    gameMode: GameMode,
    unlockedClassicLevel: Int,
    unlockedScrewLevel: Int,
    coins: Int,
    lives: Int,
    timeUntilNextLife: Int,
    hasAdsRemoved: Boolean,
    showAdsPopup: Boolean,
    onSelectMode: (GameMode) -> Unit,
    onPlayClick: () -> Unit,
    onLevelSelectClick: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onDismissAdsPopup: () -> Unit,
    onBuyRemoveAds: () -> Unit
) {
    val activeLevel = if (gameMode == GameMode.CLASSIC) unlockedClassicLevel else unlockedScrewLevel

    Box(modifier = Modifier.fillMaxSize()) {
        // Sky Arcade Background anchored bottom cleanly
        Image(
            painter = painterResource(R.drawable.bg_sky_arcade),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle top readability shade under HUD capsules
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x55042868), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Primary Green LEVEL X play button centered on home screen
            ArcadePillButton(
                text = "LEVEL $activeLevel",
                bgResId = R.drawable.btn_arcade_green,
                onClick = onPlayClick,
                tag = "btn_play_current_level",
                fontSize = 24.sp,
                modifier = Modifier
                    .width(230.dp)
                    .aspectRatio(1037f / 422f)
            )

            Spacer(modifier = Modifier.weight(1f))

            ArcadeBottomNav(
                activeTab = Screen.MENU,
                onSelectScreen = onNavigate
            )
        }

        if (showAdsPopup && !hasAdsRemoved) {
            RemoveAdsPopupDialog(
                onBuy = onBuyRemoveAds,
                onDismiss = onDismissAdsPopup
            )
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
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
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun RemoveAdsPopupDialog(
    onBuy: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE002050A))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            // Standalone btn_removeads artwork at exact 888:968 ratio with buy button correctly placed inside bottom container tray
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 345.dp)
                    .aspectRatio(888f / 968f)
            ) {
                val cardH = maxHeight
                Image(
                    painter = painterResource(R.drawable.btn_removeads),
                    contentDescription = "Remove Ads",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                Image(
                    painter = painterResource(R.drawable.set_circle_close),
                    contentDescription = "Close",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                        .size(42.dp)
                        .clickable(onClick = onDismiss)
                        .zIndex(10f)
                        .testTag("ads_popup_close")
                )

                ArcadePillButton(
                    text = "$2.99",
                    bgResId = R.drawable.btn_arcade_purple,
                    onClick = onBuy,
                    tag = "ads_popup_buy_btn",
                    fontSize = 15.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = -(cardH * 0.125f))
                        .width(148.dp)
                        .aspectRatio(1036f / 422f)
                        .zIndex(10f)
                )
            }
        }
    }
}
