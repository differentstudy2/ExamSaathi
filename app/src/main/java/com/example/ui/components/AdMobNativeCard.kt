package com.example.ui.components

import android.app.Activity
import android.content.ContextWrapper
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.util.AdMobManager
import com.google.android.gms.ads.*
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Theme-aware, Google Play compliant Google AdMob NativeAd card.
 * Collapses cleanly if no ad fills and uses standard "Ad" disclosure.
 */
@Composable
fun AdMobNativeCard(
    isBengali: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isAdsSuppressed by AdMobManager.adsSuppressed.collectAsState()
    val context = LocalContext.current
    val hasAgeBand = remember(context) { com.example.util.AgeGatePreferences.hasSelectedAgeBand(context) }
    if (isAdsSuppressed || !hasAgeBand) return
    var loadedNativeAd by remember { mutableStateOf<NativeAd?>(null) }
    var isAdReady by remember { mutableStateOf(false) }

    val onSurfaceArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val onSurfaceVariantArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val onPrimaryArgb = MaterialTheme.colorScheme.onPrimary.toArgb()
    val badgeBgArgb = MaterialTheme.colorScheme.secondaryContainer.toArgb()
    val badgeTextArgb = MaterialTheme.colorScheme.onSecondaryContainer.toArgb()

    val activity = remember(context) {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return@remember ctx
            ctx = ctx.baseContext
        }
        null
    }

    DisposableEffect(context) {
        val targetContext = activity ?: context
        try {
            AdMobManager.initialize(targetContext)
            val adLoader = AdLoader.Builder(targetContext, AdMobManager.NATIVE_ADVANCED_AD_UNIT)
                .forNativeAd { nativeAd ->
                    loadedNativeAd?.destroy()
                    loadedNativeAd = nativeAd
                    isAdReady = true
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.d("AdMobNativeCard", "Native ad not filled: ${error.code}")
                        isAdReady = false
                    }
                })
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build()
                )
                .build()
            adLoader.loadAd(AdMobManager.buildAdRequest())
        } catch (e: Throwable) {
            Log.e("AdMobNativeCard", "AdLoader exception: ${e.message}")
            isAdReady = false
        }

        onDispose {
            loadedNativeAd?.destroy()
        }
    }

    // Collapse cleanly when no ad is available
    val activeAd = loadedNativeAd
    if (!isAdReady || activeAd == null) return

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    val nativeAdView = NativeAdView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }
                    val dp = ctx.resources.displayMetrics.density
                    val p = (12 * dp).toInt()

                    val cardContainer = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(p, p, p, p)
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    }

                    // Top row: Standard Ad disclosure pill + Advertiser
                    val topRow = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            bottomMargin = (8 * dp).toInt()
                        }
                    }

                    val adBadge = TextView(ctx).apply {
                        text = if (isBengali) "বিজ্ঞাপন • Ad" else "Ad"
                        setTextColor(badgeTextArgb)
                        textSize = 10f
                        typeface = Typeface.DEFAULT_BOLD
                        val hp = (6 * dp).toInt()
                        val vp = (2 * dp).toInt()
                        setPadding(hp, vp, hp, vp)
                        background = GradientDrawable().apply {
                            setColor(badgeBgArgb)
                            cornerRadius = 4 * dp
                        }
                    }
                    topRow.addView(adBadge)

                    val advertiserView = TextView(ctx).apply {
                        setTextColor(onSurfaceVariantArgb)
                        textSize = 11f
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                            marginStart = (8 * dp).toInt()
                        }
                    }
                    topRow.addView(advertiserView)
                    nativeAdView.advertiserView = advertiserView
                    cardContainer.addView(topRow)

                    // Middle: Icon + Headline & Body
                    val middleRow = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            bottomMargin = (10 * dp).toInt()
                        }
                    }

                    val iconView = ImageView(ctx).apply {
                        val s = (40 * dp).toInt()
                        layoutParams = LinearLayout.LayoutParams(s, s).apply {
                            marginEnd = (10 * dp).toInt()
                        }
                    }
                    middleRow.addView(iconView)
                    nativeAdView.iconView = iconView

                    val textCol = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }

                    val headlineView = TextView(ctx).apply {
                        setTextColor(onSurfaceArgb)
                        textSize = 14f
                        typeface = Typeface.DEFAULT_BOLD
                        maxLines = 2
                    }
                    textCol.addView(headlineView)
                    nativeAdView.headlineView = headlineView

                    val bodyView = TextView(ctx).apply {
                        setTextColor(onSurfaceVariantArgb)
                        textSize = 12f
                        maxLines = 2
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            topMargin = (2 * dp).toInt()
                        }
                    }
                    textCol.addView(bodyView)
                    nativeAdView.bodyView = bodyView

                    middleRow.addView(textCol)
                    cardContainer.addView(middleRow)

                    val ctaBtn = android.widget.Button(ctx).apply {
                        setTextColor(onPrimaryArgb)
                        textSize = 13f
                        typeface = Typeface.DEFAULT_BOLD
                        isAllCaps = false
                        background = GradientDrawable().apply {
                            setColor(primaryArgb)
                            cornerRadius = 10 * dp
                        }
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            (44 * dp).toInt()
                        )
                    }
                    cardContainer.addView(ctaBtn)
                    nativeAdView.callToActionView = ctaBtn

                    nativeAdView.addView(cardContainer)
                    nativeAdView
                },
                update = { view ->
                    (view.headlineView as? TextView)?.apply {
                        text = activeAd.headline
                        setTextColor(onSurfaceArgb)
                    }
                    (view.bodyView as? TextView)?.apply {
                        text = activeAd.body
                        setTextColor(onSurfaceVariantArgb)
                    }
                    (view.callToActionView as? android.widget.Button)?.text =
                        activeAd.callToAction ?: if (isBengali) "দেখুন" else "Learn More"
                    if (activeAd.icon != null) {
                        view.iconView?.visibility = View.VISIBLE
                        (view.iconView as? ImageView)?.setImageDrawable(activeAd.icon?.drawable)
                    } else {
                        view.iconView?.visibility = View.GONE
                    }
                    if (activeAd.advertiser != null) {
                        view.advertiserView?.visibility = View.VISIBLE
                        (view.advertiserView as? TextView)?.apply {
                            text = activeAd.advertiser
                            setTextColor(onSurfaceVariantArgb)
                        }
                    } else {
                        view.advertiserView?.visibility = View.GONE
                    }
                    view.setNativeAd(activeAd)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
