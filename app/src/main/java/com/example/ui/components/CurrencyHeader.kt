package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CurrencyHeader(
    coins: Int,
    lives: Int,
    timeUntilNextLife: Int,
    hasAdsRemoved: Boolean = false,
    onAddCoinsClick: () -> Unit,
    onAddLifeClick: () -> Unit = onAddCoinsClick,
    onOpenSettingsClick: (() -> Unit)? = null,
    onRemoveAdsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    ArcadeLifeCoinsBar(
        lives = lives,
        timeUntilNextLife = timeUntilNextLife,
        coins = coins,
        onAddLifeClick = onAddLifeClick,
        onAddCoinsClick = onAddCoinsClick,
        modifier = modifier
    )
}
