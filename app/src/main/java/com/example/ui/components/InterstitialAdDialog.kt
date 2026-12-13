package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.util.AdMobManager

private fun Context.findActivityForInterstitial(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivityForInterstitial()
    else -> null
}

/**
 * Play-policy-compliant Interstitial Ad trigger.
 * Invokes only real Families-safe Google AdMob interstitial ads subject to frequency capping.
 * Never displays simulated or fake ad overlays if no real ad is ready.
 */
@Composable
fun InterstitialAdDialog(
    isBengali: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val activity = context.findActivityForInterstitial()
        if (activity != null) {
            AdMobManager.showInterstitialAd(
                activity = activity,
                onAdDismissed = onDismiss
            )
        } else {
            onDismiss()
        }
    }
}
