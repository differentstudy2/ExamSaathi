package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.util.AdMobManager

enum class AdRewardType {
    DOUBLE_XP,
    AI_CREDITS,
    STREAK_REPAIR,
    FIFTY_FIFTY,
    PDF_UNLOCK,
    EXTRA_TIME,
    BATTLE_REVIVE,
    OFFLINE_PODCAST,
    BONUS_COINS
}

sealed interface AdLoadState {
    object Loaded : AdLoadState
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Play-policy-compliant Rewarded Ad coordinator.
 * Shows only real Families-safe Google AdMob rewarded ads; never renders fake/simulated video ads.
 */
@Composable
fun RewardedAdDialog(
    rewardType: AdRewardType,
    isBengali: Boolean,
    onRewardEarned: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showUnavailableDialog by remember { mutableStateOf(false) }

    fun tryShowRealRewardedAd() {
        val activity = context.findActivity()
        if (activity != null) {
            val shown = AdMobManager.showAnyRewardedAd(
                activity = activity,
                onRewardEarned = { _, _ -> onRewardEarned() },
                onAdDismissed = { onDismiss() }
            )
            if (!shown) {
                showUnavailableDialog = true
            }
        } else {
            showUnavailableDialog = true
        }
    }

    LaunchedEffect(Unit) {
        tryShowRealRewardedAd()
    }

    if (!showUnavailableDialog) return

    val rewardTitle = when (rewardType) {
        AdRewardType.DOUBLE_XP -> if (isBengali) "২X বোনাস XP ও কয়েন" else "2X Bonus XP & Coins"
        AdRewardType.AI_CREDITS -> if (isBengali) "৩টি ফ্রি AI ডাউট ক্রেডিট" else "3 Free AI Doubt Credits"
        AdRewardType.STREAK_REPAIR -> if (isBengali) "স্টাডি স্ট্রিক পুনরুদ্ধার" else "Study Streak Repair"
        AdRewardType.FIFTY_FIFTY -> if (isBengali) "৫০:৫০ লাইফলাইন" else "50:50 Lifeline"
        AdRewardType.PDF_UNLOCK -> if (isBengali) "সাজেশন PDF আনলক" else "Unlock Suggestion PDF"
        AdRewardType.EXTRA_TIME -> if (isBengali) "+৬০ সেকেন্ড অতিরিক্ত সময়" else "+60s Extra Time"
        AdRewardType.BATTLE_REVIVE -> if (isBengali) "ব্যাটল এনার্জি রিফিল" else "Battle Energy Refill"
        AdRewardType.OFFLINE_PODCAST -> if (isBengali) "অফলাইন অডিও পডকাস্ট" else "Offline Audio Podcast"
        AdRewardType.BONUS_COINS -> if (isBengali) "+৫০ বোনাস কয়েন" else "+50 Bonus Coins"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.OndemandVideo,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = if (isBengali) "বিজ্ঞাপন এখনো প্রস্তুত নয়" else "Ad Not Ready Yet",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = if (isBengali)
                    "'$rewardTitle' পাওয়ার জন্য রিওয়ার্ড বিজ্ঞাপনটি লোড হচ্ছে। ইন্টারনেট সংযোগ চালু রেখে কয়েক সেকেন্ড পরে আবার চেষ্টা করুন।"
                else
                    "The rewarded ad for '$rewardTitle' is still loading. Please check your connection and try again in a few seconds.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    showUnavailableDialog = false
                    tryShowRealRewardedAd()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("retry_rewarded_ad_btn")
            ) {
                Text(if (isBengali) "আবার চেষ্টা করুন" else "Try Again")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("dismiss_rewarded_ad_btn")
            ) {
                Text(if (isBengali) "বন্ধ করুন" else "Close")
            }
        }
    )
}
