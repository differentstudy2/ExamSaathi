package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.util.AdMobManager

/**
 * Play-policy-compliant inline ad slot.
 * Renders only real Families-safe Google AdMob banner inventory and collapses cleanly when unfilled.
 */
@Composable
fun AdBannerCard(
    isBengali: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    AdMobBanner(
        modifier = modifier,
        adUnitId = AdMobManager.BANNER_AD_UNIT,
        isBengali = isBengali
    )
}
