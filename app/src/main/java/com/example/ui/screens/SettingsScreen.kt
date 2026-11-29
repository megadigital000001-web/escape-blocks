package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.Screen
import com.example.ui.components.ArcadeBottomNav
import com.example.ui.components.ArcadeOutlinedText
import com.example.ui.components.ImmersiveDialogEffect
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.SkyNavBorderGold
import com.example.ui.theme.SkyRoyalDeep
import com.example.ui.theme.SkyRoyalTop

private enum class SettingsModalType {
    PRIVACY, TERMS, SUPPORT, HELP, INFO
}

@Composable
fun SettingsScreen(
    isSoundEnabled: Boolean,
    isMusicEnabled: Boolean,
    isHapticsEnabled: Boolean,
    masterVolume: Float,
    showPolicyDialog: Boolean,
    showTermsDialog: Boolean,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onShowPolicy: (Boolean) -> Unit,
    onShowTerms: (Boolean) -> Unit,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    var activeModal by remember { mutableStateOf<SettingsModalType?>(null) }

    LaunchedEffect(showPolicyDialog, showTermsDialog) {
        if (showPolicyDialog) activeModal = SettingsModalType.PRIVACY
        else if (showTermsDialog) activeModal = SettingsModalType.TERMS
    }

    BackHandler {
        if (activeModal != null) {
            activeModal = null
            onShowPolicy(false)
            onShowTerms(false)
        } else {
            onBack()
        }
    }

    val audioActive = isSoundEnabled || isMusicEnabled
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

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
                .background(Color(0x73052468))
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header matching circle_back | gear_badge + SETTINGS | circle_help + circle_info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .align(Alignment.CenterHorizontally)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                        .testTag("settings_back_btn")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.set_gear_badge),
                        contentDescription = "Settings Gear",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
                    ArcadeOutlinedText(
                        text = "SETTINGS",
                        fontSize = 24.sp,
                        color = Color.White,
                        strokeColor = Color(0xFF07225A),
                        strokeWidthDp = 3.dp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(
                        painter = painterResource(R.drawable.set_circle_help),
                        contentDescription = "Help",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { activeModal = SettingsModalType.HELP }
                            .testTag("settings_help_btn")
                    )
                    Image(
                        painter = painterResource(R.drawable.set_circle_info),
                        contentDescription = "Info",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { activeModal = SettingsModalType.INFO }
                            .testTag("settings_info_btn")
                    )
                }
            }

            // Scrollable Arcade Settings Card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xF20B6DFF),
                                    Color(0xF20748C4),
                                    Color(0xF2052E8A)
                                )
                            )
                        )
                        .border(3.dp, SkyNavBorderGold, RoundedCornerShape(28.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Row 1: Music, Sound, Vibration Tiles + Toggles + ON/OFF Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsTileButton(
                            tileRes = R.drawable.set_tile_music,
                            toggleRes = if (isMusicEnabled) R.drawable.set_toggle_blue_on else R.drawable.set_toggle_off,
                            toggleAspect = if (isMusicEnabled) (193f / 117f) else (167f / 119f),
                            pillRes = if (isMusicEnabled) R.drawable.set_pill_on else R.drawable.set_pill_off,
                            pillAspect = if (isMusicEnabled) (238f / 136f) else (229f / 135f),
                            label = "Music",
                            onClick = onToggleMusic,
                            tag = "settings_tile_music",
                            modifier = Modifier.weight(1f)
                        )
                        SettingsTileButton(
                            tileRes = R.drawable.set_tile_sound,
                            toggleRes = if (isSoundEnabled) R.drawable.set_toggle_green_on else R.drawable.set_toggle_off,
                            toggleAspect = if (isSoundEnabled) (176f / 119f) else (167f / 119f),
                            pillRes = if (isSoundEnabled) R.drawable.set_pill_on else R.drawable.set_pill_off,
                            pillAspect = if (isSoundEnabled) (238f / 136f) else (229f / 135f),
                            label = "Sound",
                            onClick = onToggleSound,
                            tag = "settings_tile_sound",
                            modifier = Modifier.weight(1f)
                        )
                        SettingsTileButton(
                            tileRes = R.drawable.set_tile_vibration,
                            toggleRes = if (isHapticsEnabled) R.drawable.set_toggle_blue_on else R.drawable.set_toggle_off,
                            toggleAspect = if (isHapticsEnabled) (193f / 117f) else (167f / 119f),
                            pillRes = if (isHapticsEnabled) R.drawable.set_pill_on else R.drawable.set_pill_off,
                            pillAspect = if (isHapticsEnabled) (238f / 136f) else (229f / 135f),
                            label = "Vibration",
                            onClick = onToggleHaptics,
                            tag = "settings_tile_vibration",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: Audio Status Pill + Quick Circular Icons + Enabled/Disabled Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xB2042368))
                            .border(1.dp, Color(0x4D38B6FF), RoundedCornerShape(18.dp))
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.set_pill_audio),
                                contentDescription = "Audio",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .height(34.dp)
                                    .aspectRatio(324f / 136f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.set_circle_music_blue),
                                    contentDescription = "Music Quick Toggle",
                                    contentScale = ContentScale.Fit,
                                    colorFilter = if (isMusicEnabled) null else grayscaleFilter,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .alpha(if (isMusicEnabled) 1f else 0.45f)
                                        .clickable(onClick = onToggleMusic)
                                        .testTag("settings_quick_music")
                                )
                                Image(
                                    painter = painterResource(R.drawable.set_circle_sound_blue),
                                    contentDescription = "Sound Quick Toggle",
                                    contentScale = ContentScale.Fit,
                                    colorFilter = if (isSoundEnabled) null else grayscaleFilter,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .alpha(if (isSoundEnabled) 1f else 0.45f)
                                        .clickable(onClick = onToggleSound)
                                        .testTag("settings_quick_sound")
                                )
                                Image(
                                    painter = painterResource(R.drawable.set_circle_vib_blue),
                                    contentDescription = "Vibration Quick Toggle",
                                    contentScale = ContentScale.Fit,
                                    colorFilter = if (isHapticsEnabled) null else grayscaleFilter,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .alpha(if (isHapticsEnabled) 1f else 0.45f)
                                        .clickable(onClick = onToggleHaptics)
                                        .testTag("settings_quick_vib")
                                )
                            }
                        }

                        Image(
                            painter = painterResource(
                                if (audioActive) R.drawable.set_pill_enabled else R.drawable.set_pill_disabled
                            ),
                            contentDescription = if (audioActive) "Enabled" else "Disabled",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(34.dp)
                                .aspectRatio(if (audioActive) (366f / 136f) else (362f / 136f))
                                .clickable {
                                    if (audioActive) {
                                        if (isMusicEnabled) onToggleMusic()
                                        if (isSoundEnabled) onToggleSound()
                                    } else {
                                        if (!isMusicEnabled) onToggleMusic()
                                        if (!isSoundEnabled) onToggleSound()
                                    }
                                }
                                .testTag("settings_master_audio_toggle")
                        )
                    }

                    // Row 3: Volume Pill + Percentage Badge + Styled Cyan-to-Gold Slider
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xB2042368))
                            .border(1.dp, Color(0x4D38B6FF), RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                painter = painterResource(R.drawable.set_pill_volume),
                                contentDescription = "Volume",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .height(34.dp)
                                    .aspectRatio(335f / 136f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xFF021747))
                                    .border(1.5.dp, Color(0xB3FFB800), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${(masterVolume * 100).toInt()}%",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Track Backdrop
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xFF02153D))
                                    .border(1.dp, Color(0x99FFB800), RoundedCornerShape(999.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(masterVolume.coerceIn(0.02f, 1f))
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFF22D3EE), Color(0xFF38BDF8), ArcadeGold)
                                            )
                                        )
                                )
                            }

                            Slider(
                                value = masterVolume,
                                onValueChange = onVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ArcadeGold,
                                    activeTrackColor = Color.Transparent,
                                    inactiveTrackColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_volume_slider")
                            )
                        }
                    }

                    // Row 4: Horizontal 3-Column Row for Support, Terms, Privacy preserving each PNG's exact ratio & shape
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsActionImageBtn(
                            resId = R.drawable.set_btn_support,
                            aspectRatio = 428f / 184f,
                            contentDescription = "Support",
                            onClick = { activeModal = SettingsModalType.SUPPORT },
                            tag = "settings_btn_support",
                            modifier = Modifier.weight(428f / 184f)
                        )
                        SettingsActionImageBtn(
                            resId = R.drawable.set_btn_terms,
                            aspectRatio = 342f / 189f,
                            contentDescription = "Terms of Service",
                            onClick = {
                                onShowTerms(true)
                                activeModal = SettingsModalType.TERMS
                            },
                            tag = "settings_btn_terms",
                            modifier = Modifier.weight(342f / 189f)
                        )
                        SettingsActionImageBtn(
                            resId = R.drawable.set_btn_privacy,
                            aspectRatio = 371f / 185f,
                            contentDescription = "Privacy Policy",
                            onClick = {
                                onShowPolicy(true)
                                activeModal = SettingsModalType.PRIVACY
                            },
                            tag = "settings_btn_privacy",
                            modifier = Modifier.weight(371f / 185f)
                        )
                    }
                }
            }

            ArcadeBottomNav(
                activeTab = Screen.SETTINGS,
                onSelectScreen = onNavigate
            )
        }

        if (activeModal != null) {
            SettingsInfoDialog(
                type = activeModal!!,
                onDismiss = {
                    activeModal = null
                    onShowPolicy(false)
                    onShowTerms(false)
                }
            )
        }
    }
}

@Composable
private fun SettingsTileButton(
    @DrawableRes tileRes: Int,
    @DrawableRes toggleRes: Int,
    toggleAspect: Float,
    @DrawableRes pillRes: Int,
    pillAspect: Float,
    label: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x99042368))
            .border(1.5.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Image(
            painter = painterResource(tileRes),
            contentDescription = label,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(72.dp)
        )
        Image(
            painter = painterResource(toggleRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(62.dp)
                .aspectRatio(toggleAspect)
        )
        Image(
            painter = painterResource(pillRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(54.dp)
                .aspectRatio(pillAspect)
        )
    }
}

@Composable
private fun SettingsActionImageBtn(
    @DrawableRes resId: Int,
    aspectRatio: Float,
    contentDescription: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clickable(onClick = onClick)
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

@Composable
private fun SettingsInfoDialog(
    type: SettingsModalType,
    onDismiss: () -> Unit
) {
    val (title, body) = when (type) {
        SettingsModalType.PRIVACY -> "PRIVACY POLICY" to
            "Escape Block stores your puzzle progress, coin balance, and audio preferences locally on your device. No personal contact lists or external user tracking profiles are collected."
        SettingsModalType.TERMS -> "TERMS OF SERVICE" to
            "Escape Block is provided for entertainment. Virtual coins, hearts, and power-ups have no real-world monetary value and persist locally in your installation."
        SettingsModalType.SUPPORT -> "PLAYER SUPPORT" to
            "Need help with a tough level? Use the Hint bulb for step-by-step guidance or the Hammer power-up to clear any blue obstacle block. Contact support at support@escapeblock.app."
        SettingsModalType.HELP -> "HOW TO PLAY" to
            "Slide the vertical and horizontal obstacle blocks out of the way so the Bone target block can reach the right Exit arrow and feed your puppy! Fewer moves earn 3 gold stars."
        SettingsModalType.INFO -> "ABOUT ESCAPE BLOCK" to
            "Escape Block — Version 1.0.12\nClassic 6x6 Bone Rush & 8x8 Screw Escape puzzle modes crafted natively for Android."
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC803143B))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.verticalGradient(listOf(SkyRoyalTop, SkyRoyalDeep)))
                        .border(3.dp, ArcadeGold, RoundedCornerShape(28.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ArcadeOutlinedText(
                        text = title,
                        fontSize = 19.sp,
                        color = Color.White,
                        strokeColor = Color(0xFF041D58),
                        strokeWidthDp = 2.5.dp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xCC042162))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = body,
                            color = Color(0xFFE6F1FF),
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Image(
                        painter = painterResource(R.drawable.set_circle_check),
                        contentDescription = "Confirm",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(50.dp)
                            .clickable(onClick = onDismiss)
                            .testTag("settings_modal_ok")
                    )
                }

                Image(
                    painter = painterResource(R.drawable.set_circle_close),
                    contentDescription = "Close",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-10).dp)
                        .size(44.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("settings_modal_close")
                )
            }
        }
    }
}
