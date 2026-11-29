package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.CoinPack
import com.example.model.PowerUpType
import com.example.model.ShopBundle
import com.example.ui.Screen
import com.example.ui.components.ArcadeBottomNav
import com.example.ui.components.ArcadeLifeCoinsBar
import com.example.ui.components.ArcadeOutlinedText
import com.example.ui.components.ArcadePillButton
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeStrokeNavy
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ShopScreen(
    coins: Int,
    lives: Int,
    timeUntilNextLife: Int,
    hasAdsRemoved: Boolean,
    isWatchingAd: Boolean,
    bundles: List<ShopBundle>,
    coinPacks: List<CoinPack>,
    onBuyBundle: (ShopBundle) -> Unit,
    onBuyCoinPack: (Int) -> Unit,
    onBuyLifeCoins: () -> Unit,
    onWatchAdLife: () -> Unit,
    onBuyPowerUp: (PowerUpType) -> Unit,
    onBuyRemoveAds: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val starterBundle = bundles.firstOrNull { it.id == "bundle_starter" }
    val otherBundles = bundles.filter { it.id != "bundle_starter" }

    Box(modifier = Modifier.fillMaxSize()) {
        ShopDiamondBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            ShopAwningHeader(
                coins = coins,
                lives = lives,
                timeUntilNextLife = timeUntilNextLife,
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (starterBundle != null) {
                    item(key = starterBundle.id) {
                        ShopBundleCard(
                            bundle = starterBundle,
                            onBuy = { onBuyBundle(starterBundle) }
                        )
                    }
                }

                item(key = "banner_bundles") {
                    GoldSectionBanner(title = "Bundles")
                }

                otherBundles.forEach { bundle ->
                    item(key = bundle.id) {
                        ShopBundleCard(
                            bundle = bundle,
                            onBuy = { onBuyBundle(bundle) }
                        )
                    }
                }

                item(key = "banner_coins") {
                    GoldSectionBanner(title = "Coin Packs")
                }

                item(key = "coin_packs_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        coinPacks.chunked(3).forEach { rowPacks ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowPacks.forEach { pack ->
                                    ShopCoinPackCard(
                                        pack = pack,
                                        onBuy = { onBuyCoinPack(pack.coins) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowPacks.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Remove Ads Bar (2140x534 exact ratio; icon + "Remove Ads" text are already baked in)
                if (!hasAdsRemoved) {
                    item(key = "remove_ads_bar") {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2140f / 534f)
                                .testTag("shop_remove_ads_bar")
                        ) {
                            val barW = maxWidth
                            Image(
                                painter = painterResource(R.drawable.shop_remove_ads_bar),
                                contentDescription = "Remove Ads",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            ArcadePillButton(
                                text = "$2.99",
                                bgResId = R.drawable.btn_arcade_green,
                                onClick = onBuyRemoveAds,
                                tag = "shop_remove_ads_buy_btn",
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = barW * 0.045f)
                                    .width(104.dp)
                                    .aspectRatio(1037f / 422f)
                            )
                        }
                    }
                }

                item(key = "banner_powerups") {
                    GoldSectionBanner(title = "Power-Ups & Lives")
                }

                item(key = "lives_and_powerups") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // +1 Life (20 Coins)
                        ShopArcadeActionRow(
                            title = "+1 Life",
                            subtitle = "Refill with coins",
                            iconContent = {
                                Image(
                                    painter = painterResource(R.drawable.hud_heart),
                                    contentDescription = "Heart",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(34.dp)
                                )
                            },
                            buttonText = if (lives >= 5) "FULL" else "20 COINS",
                            buttonBg = R.drawable.btn_arcade_green,
                            enabled = lives < 5 && coins >= 20,
                            tag = "shop_buy_life_coins",
                            onClick = onBuyLifeCoins
                        )

                        // Free +1 Life (Watch Ad)
                        ShopArcadeActionRow(
                            title = "Free +1 Life",
                            subtitle = "Watch short ad",
                            iconContent = {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "Watch Ad",
                                    tint = Color(0xFF38D9FF),
                                    modifier = Modifier.size(34.dp)
                                )
                            },
                            buttonText = if (lives >= 5) "FULL" else "WATCH",
                            buttonBg = R.drawable.btn_arcade_purple,
                            enabled = lives < 5 && !isWatchingAd,
                            isLoading = isWatchingAd,
                            tag = "shop_watch_ad_life",
                            onClick = onWatchAdLife
                        )

                        PowerUpType.entries.forEach { type ->
                            ShopArcadeActionRow(
                                title = type.title,
                                subtitle = type.description,
                                iconContent = {
                                    Image(
                                        painter = painterResource(powerUpIcon(type)),
                                        contentDescription = type.title,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(36.dp)
                                    )
                                },
                                buttonText = "${type.cost} COINS",
                                buttonBg = R.drawable.btn_arcade_green,
                                enabled = coins >= type.cost,
                                tag = "shop_buy_${type.name.lowercase()}",
                                onClick = { onBuyPowerUp(type) }
                            )
                        }
                    }
                }
            }

            ArcadeBottomNav(
                activeTab = Screen.SHOP,
                onSelectScreen = onNavigate
            )
        }
    }
}

@Composable
private fun ShopDiamondBackdrop() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1D4EC8), Color(0xFF133598), Color(0xFF0B226B))
            )
        )
        val step = 44.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        val fillCol = Color(0x282563EB)
        val strokeCol = Color(0x30091C5C)
        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step + if (r % 2 == 1) step / 2f else 0f
                val cy = r * step
                val d = step * 0.42f
                val path = Path().apply {
                    moveTo(cx, cy - d)
                    lineTo(cx + d, cy)
                    lineTo(cx, cy + d)
                    lineTo(cx - d, cy)
                    close()
                }
                drawPath(path, fillCol)
                drawPath(path, strokeCol, style = Stroke(width = 1.5f))
            }
        }
    }
}

@Composable
private fun ShopAwningHeader(
    coins: Int,
    lives: Int,
    timeUntilNextLife: Int,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B47B8), Color(0xFF083591))
                )
            )
    ) {
        // 8 Scalloped Stripes matching ShopAwningHeader
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .height(74.dp)
        ) {
            for (idx in 0 until 8) {
                val isLight = idx % 2 == 0
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(bottomStartPercent = 50, bottomEndPercent = 50))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isLight) {
                                    listOf(Color(0xFF4EC8FF), Color(0xFF1EA0F7), Color(0xFF0D7BE2))
                                } else {
                                    listOf(Color(0xFF1A5DE0), Color(0xFF1047BA), Color(0xFF0A3494))
                                }
                            )
                        )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.set_circle_back),
                contentDescription = "Back",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onBack)
                    .testTag("shop_back_btn")
            )
            ArcadeLifeCoinsBar(
                lives = lives,
                timeUntilNextLife = timeUntilNextLife,
                coins = coins,
                onAddLifeClick = {},
                onAddCoinsClick = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GoldSectionBanner(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3973f / 397f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.shop_banner_gold),
            contentDescription = title,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        ArcadeOutlinedText(
            text = title,
            fontSize = 18.sp,
            color = Color.White,
            strokeColor = ArcadeStrokeNavy,
            strokeWidthDp = 3.dp,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun ShopBundleCard(
    bundle: ShopBundle,
    onBuy: () -> Unit
) {
    val (panelRes, panelRatio) = when (bundle.panelVariant) {
        "gold" -> R.drawable.shop_panel_bundle_gold to (2047f / 638f)
        "purple" -> R.drawable.shop_panel_bundle_purple to (1984f / 639f)
        else -> R.drawable.shop_panel_bundle_blue to (2028f / 686f)
    }
    val coinPileRes = coinPileDrawable(bundle.coinPileIndex)
    val coinsStr = NumberFormat.getNumberInstance(Locale.US).format(bundle.coins)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(panelRatio)
            .testTag("shop_bundle_${bundle.id}")
    ) {
        val cardW = maxWidth
        val cardH = maxHeight

        Image(
            painter = painterResource(panelRes),
            contentDescription = bundle.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Slot 1 (Left Recessed Compartment: left=3.6%, top=11.5%, w=21.4%, h=44%)
        Column(
            modifier = Modifier
                .offset(x = cardW * 0.036f, y = cardH * 0.115f)
                .width(cardW * 0.214f)
                .height(cardH * 0.44f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(coinPileRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size((cardH * 0.25f).coerceAtLeast(24.dp))
            )
            ArcadeOutlinedText(
                text = coinsStr,
                fontSize = 12.sp,
                strokeWidthDp = 2.dp
            )
        }

        // Slot 2 (Center Wide Recessed Compartment: left=26.8%, top=11.5%, w=46.4%, h=44%)
        Row(
            modifier = Modifier
                .offset(x = cardW * 0.268f, y = cardH * 0.115f)
                .width(cardW * 0.464f)
                .height(cardH * 0.44f)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bundle.slotBadges.forEach { slot ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(powerUpIcon(slot.type)),
                        contentDescription = slot.type.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(
                            if (bundle.slotBadges.size == 1) (cardH * 0.28f).coerceAtLeast(28.dp)
                            else (cardH * 0.23f).coerceAtLeast(22.dp)
                        )
                    )
                    ArcadeOutlinedText(
                        text = slot.badge,
                        fontSize = 10.5.sp,
                        strokeWidthDp = 2.dp,
                        modifier = Modifier.offset(y = (-2).dp)
                    )
                }
            }
        }

        // Slot 3 (Right Recessed Compartment: left=75%, top=11.5%, w=21.4%, h=44%)
        Column(
            modifier = Modifier
                .offset(x = cardW * 0.75f, y = cardH * 0.115f)
                .width(cardW * 0.214f)
                .height(cardH * 0.44f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (bundle.noAds) {
                NoAdsVectorBadge(modifier = Modifier.size((cardH * 0.27f).coerceAtLeast(28.dp)))
                ArcadeOutlinedText(
                    text = "No Ads",
                    fontSize = 10.sp,
                    strokeWidthDp = 2.dp,
                    modifier = Modifier.offset(y = (-2).dp)
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.hud_heart),
                    contentDescription = "Full Hearts",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size((cardH * 0.26f).coerceAtLeast(26.dp))
                )
                ArcadeOutlinedText(
                    text = "Full",
                    fontSize = 10.sp,
                    strokeWidthDp = 2.dp,
                    modifier = Modifier.offset(y = (-2).dp)
                )
            }
        }

        // Bottom Strip (left=4.2%, right=3.8%, bottom=6%, h=35%)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = cardW * 0.045f,
                    end = cardW * 0.038f,
                    bottom = cardH * 0.055f
                )
                .fillMaxWidth()
                .height(cardH * 0.36f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ArcadeOutlinedText(
                text = bundle.name,
                fontSize = 16.sp,
                strokeWidthDp = 2.5.dp,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            ArcadePillButton(
                text = bundle.priceLabel,
                bgResId = R.drawable.btn_arcade_green,
                onClick = onBuy,
                tag = "buy_${bundle.id}",
                fontSize = 13.sp,
                modifier = Modifier
                    .width(98.dp)
                    .aspectRatio(1037f / 422f)
            )
        }

        // Optional Top-Right Ribbon clipped cleanly to corner
        if (bundle.ribbon != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(84.dp)
                    .clipToBounds()
                    .zIndex(10f)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 22.dp, y = 12.dp)
                        .width(104.dp)
                        .graphicsLayer { rotationZ = 34f }
                        .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))))
                        .border(1.dp, Color.White.copy(alpha = 0.85f))
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = bundle.ribbon,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun NoAdsVectorBadge(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = Color(0xFF182236), radius = r * 0.82f, center = c)
            drawCircle(
                color = Color(0xFFFF2438),
                radius = r * 0.82f,
                center = c,
                style = Stroke(width = r * 0.22f)
            )
            val d = r * 0.56f
            drawLine(
                color = Color(0xFFFF2438),
                start = Offset(c.x - d, c.y - d),
                end = Offset(c.x + d, c.y + d),
                strokeWidth = r * 0.22f,
                cap = StrokeCap.Round
            )
        }
        ArcadeOutlinedText(
            text = "ADS",
            fontSize = 9.sp,
            color = Color.White,
            strokeColor = Color.Black,
            strokeWidthDp = 1.5.dp
        )
    }
}

@Composable
private fun ShopCoinPackCard(
    pack: CoinPack,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coinsStr = NumberFormat.getNumberInstance(Locale.US).format(pack.coins)
    // Exact 1806:3790 tall golden/purple frame ratio
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1806f / 3790f)
            .clickable(onClick = onBuy)
            .testTag("shop_coin_${pack.id}")
    ) {
        val cardW = maxWidth
        val cardH = maxHeight

        Image(
            painter = painterResource(R.drawable.shop_panel_coin_tall),
            contentDescription = "$coinsStr Coins",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Top Purple Recessed Box (left=10%, right=10%, top=5%, h=44%)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = cardH * 0.055f, start = cardW * 0.10f, end = cardW * 0.10f)
                .fillMaxWidth()
                .height(cardH * 0.43f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(coinPileDrawable(pack.coinPileIndex)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.height(2.dp))
            ArcadeOutlinedText(
                text = coinsStr,
                fontSize = 13.sp,
                color = Color.White,
                strokeWidthDp = 2.5.dp
            )
        }

        // Bottom Yellow Area (top=51%, bottom=6%): Green ArcadePillButton at exact 2.457:1 ratio
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = cardH * 0.06f, start = cardW * 0.08f, end = cardW * 0.08f)
                .fillMaxWidth()
                .height(cardH * 0.42f),
            contentAlignment = Alignment.Center
        ) {
            ArcadePillButton(
                text = pack.priceLabel,
                bgResId = R.drawable.btn_arcade_green,
                onClick = onBuy,
                tag = "shop_coin_buy_${pack.id}",
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1037f / 422f)
            )
        }
    }
}

@Composable
private fun ShopArcadeActionRow(
    title: String,
    subtitle: String,
    iconContent: @Composable () -> Unit,
    buttonText: String,
    @DrawableRes buttonBg: Int,
    enabled: Boolean,
    tag: String,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF1787FF), Color(0xFF0A54C9))))
            .border(2.5.dp, ArcadeGold, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF07307A))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Column(modifier = Modifier.weight(1f)) {
            ArcadeOutlinedText(
                text = title,
                fontSize = 15.sp,
                strokeWidthDp = 2.dp,
                modifier = Modifier.align(Alignment.Start)
            )
            Text(
                text = subtitle,
                color = Color(0xFFD5E7FF),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isLoading) {
            CircularProgressIndicator(color = ArcadeGold, modifier = Modifier.size(34.dp))
        } else {
            ArcadePillButton(
                text = buttonText,
                bgResId = buttonBg,
                onClick = onClick,
                enabled = enabled,
                tag = tag,
                fontSize = 11.5.sp,
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(1037f / 422f)
            )
        }
    }
}

@DrawableRes
private fun coinPileDrawable(idx: Int): Int = when (idx) {
    1 -> R.drawable.shop_coins_pile_1
    2 -> R.drawable.shop_coins_pile_2
    3 -> R.drawable.shop_coins_pile_3
    4 -> R.drawable.shop_coins_pile_4
    else -> R.drawable.shop_coins_pile_5
}

@DrawableRes
private fun powerUpIcon(type: PowerUpType): Int = when (type) {
    PowerUpType.HAMMER -> R.drawable.pu_hammer_normal
    PowerUpType.MOVE_BOOST -> R.drawable.pu_moves_normal
    PowerUpType.SHUFFLE -> R.drawable.pu_shuffle_normal
    PowerUpType.GHOST -> R.drawable.pu_ghost_normal
    PowerUpType.UNDO -> R.drawable.pu_undo_normal
}
