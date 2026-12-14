package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AppDesign
import com.example.util.AdMobManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobManager.BANNER_AD_UNIT,
    isBengali: Boolean = true,
    showAdLabel: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isAdsSuppressed by AdMobManager.adsSuppressed.collectAsState()
    val hasAgeBand = remember(context) { com.example.util.AgeGatePreferences.hasSelectedAgeBand(context) }
    var hasLoadFailed by remember { mutableStateOf(false) }
    var isAdLoaded by remember { mutableStateOf(false) }

    // Hide banner cleanly if AdMob is suppressed, age gate not completed, or ad does not fill
    if (isAdsSuppressed || !hasAgeBand || hasLoadFailed) return

    val bannerView: @Composable () -> Unit = {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                factory = { ctx ->
                    AdMobManager.initialize(ctx)
                    AdView(ctx).apply {
                        setAdSize(AdSize.BANNER)
                        this.adUnitId = adUnitId
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                isAdLoaded = true
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                hasLoadFailed = true
                            }
                        }
                        loadAd(AdMobManager.buildAdRequest())
                    }
                }
            )
        }
    }

    if (showAdLabel) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isAdLoaded) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.background
            },
            border = if (isAdLoaded) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            } else {
                null
            },
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = if (isAdLoaded) 4.dp else 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (isAdLoaded) {
                    Text(
                        text = if (isBengali) "বিজ্ঞাপন" else "Ad",
                        style = AppDesign.Text.Caption.copy(fontSize = 9.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                bannerView()
            }
        }
    } else {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            bannerView()
        }
    }
}
