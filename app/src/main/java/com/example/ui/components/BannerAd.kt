package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.util.AdMobManager
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isAdsSuppressed by AdMobManager.adsSuppressed.collectAsState()
    val hasAgeBand = androidx.compose.runtime.remember(context) {
        com.example.util.AgeGatePreferences.hasSelectedAgeBand(context)
    }
    if (isAdsSuppressed || !hasAgeBand) return

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdMobManager.initialize(ctx)
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdMobManager.BANNER_AD_UNIT
                loadAd(AdMobManager.buildAdRequest())
            }
        }
    )
}
