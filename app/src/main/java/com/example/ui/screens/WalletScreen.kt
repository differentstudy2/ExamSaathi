package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.components.AdRewardType
import com.example.ui.components.RewardedAdDialog
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ExamGold
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import java.text.SimpleDateFormat
import java.util.*

data class WalletTransaction(
    val id: String = "",
    val title: String = "",
    val amount: Int = 0, // Positive for earned, negative for spent
    val isCredit: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "REWARD"
)

data class EarnTask(
    val id: String,
    val title: String,
    val description: String,
    val reward: Int,
    val icon: ImageVector
)

private fun Int.walletDigits(isBengali: Boolean): String =
    if (isBengali) this.toBengaliDigits() else this.toString()

@Composable
fun EarnTaskCard(
    title: String,
    reward: String,
    description: String,
    icon: ImageVector,
    isBengali: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isClaimed) colorScheme.surface.copy(alpha = 0.7f) else colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isClaimed) colorScheme.outlineVariant.copy(alpha = 0.35f) else colorScheme.outlineVariant.copy(alpha = 0.65f)
        ),
        shadowElevation = if (isClaimed) 0.dp else 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isClaimed) colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        else ExamGold.copy(alpha = 0.14f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isClaimed) Icons.Default.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (isClaimed) CorrectGreen else Color(0xFFB45309),
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isClaimed) colorScheme.onSurface.copy(alpha = 0.62f) else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isClaimed) colorScheme.onSurfaceVariant.copy(alpha = 0.65f) else colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onClaim,
                enabled = !isClaimed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    disabledContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    disabledContentColor = colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 38.dp)
            ) {
                Text(
                    text = reward,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun RedeemCard(
    title: String,
    cost: Int,
    currentTokens: Int,
    description: String,
    icon: ImageVector,
    isBengali: Boolean,
    onRedeem: () -> Unit
) {
    val canAfford = currentTokens >= cost
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (canAfford) colorScheme.primary.copy(alpha = 0.38f) else colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        shadowElevation = 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onRedeem,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    disabledContainerColor = colorScheme.surfaceVariant,
                    disabledContentColor = colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 38.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = cost.walletDigits(isBengali),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val proPassStatus by viewModel.proPassStatus.collectAsStateWithLifecycle()
    val currentTokens = profile.coins
    val claimedTaskIds by viewModel.claimedCoinTaskIds.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Earn, 1 = Redeem, 2 = Transactions
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessMessage by remember { mutableStateOf(true) }
    var pendingRewardedAdType by remember { mutableStateOf<AdRewardType?>(null) }
    var remainingDailyRewardedAds by remember { mutableIntStateOf(viewModel.getRemainingDailyRewardedAds()) }

    val colorScheme = MaterialTheme.colorScheme

    var transactions by remember {
        mutableStateOf(
            listOf(
                WalletTransaction("tx_1", if (isBengali) "দৈনিক লগইন পুরস্কার" else "Daily Login Reward", 50, true, System.currentTimeMillis() - 3600000, "DAILY"),
                WalletTransaction("tx_2", if (isBengali) "মক টেস্ট সম্পন্ন বোনাস" else "Mock Test Finished Bonus", 100, true, System.currentTimeMillis() - 86400000, "TEST"),
                WalletTransaction("tx_3", if (isBengali) "সাজেশন ও ডাউট বুস্ট আনলক" else "Study Boost Unlock", -150, false, System.currentTimeMillis() - 172800000, "REDEEM")
            )
        )
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    fun addTransaction(title: String, amount: Int, isCredit: Boolean, category: String, claimedTaskId: String? = null) {
        val newTx = WalletTransaction(
            id = "tx_${System.currentTimeMillis()}",
            title = title,
            amount = amount,
            isCredit = isCredit,
            timestamp = System.currentTimeMillis(),
            category = category
        )
        transactions = listOf(newTx) + transactions

        val updatedCoins = if (isCredit) currentTokens + amount else (currentTokens - amount).coerceAtLeast(0)
        val updatedClaimedSet = if (claimedTaskId != null) profile.claimedCoinTaskIds + claimedTaskId else profile.claimedCoinTaskIds
        viewModel.updateStudentProfile(profile.copy(coins = updatedCoins, claimedCoinTaskIds = updatedClaimedSet))

        actionMessage = if (isCredit) {
            if (isBengali) "+${amount.toBengaliDigits()} কয়েন আপনার ওয়ালেটে যোগ হয়েছে।" else "+$amount Coins added to your wallet."
        } else {
            if (isBengali) "${amount.toBengaliDigits()} কয়েন সফলভাবে ব্যবহার করা হয়েছে।" else "$amount Coins redeemed successfully."
        }
        isSuccessMessage = true
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        containerColor = colorScheme.background,
        topBar = {
            Column(modifier = Modifier.background(colorScheme.surface)) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "কয়েন ও ওয়ালেট" else "Coins & Wallet",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) "পুরস্কার সংগ্রহ ও স্টাডি সুবিধা আনলক" else "Earn rewards & unlock study boosts",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("wallet_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "পিছনে যান" else "Back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.surface,
                        titleContentColor = colorScheme.onSurface,
                        navigationIconContentColor = colorScheme.onSurface
                    )
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // 1. Editorial Illustrated Balance Hero Card
                item(key = "wallet_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_tool_trophy),
                                    contentDescription = if (isBengali) "ওয়ালেট পুরস্কার" else "Wallet Rewards",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isBengali) "বর্তমান ব্যালেন্স" else "Current Balance",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MonetizationOn,
                                            contentDescription = null,
                                            tint = ExamGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = currentTokens.walletDigits(isBengali),
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isBengali) "কয়েন" else "Coins",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = ExamGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, ExamGold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isBengali) "স্বর্ণ সদস্য" else "Gold",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isBengali) "সুরক্ষিত স্টাডি ওয়ালেট" else "Verified Study Wallet",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = profile.name.ifBlank { if (isBengali) "শিক্ষার্থী" else "Student" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 1.5 Study Coin Pro Pass Banner
                item(key = "wallet_pro_pass_banner") {
                    val isProActive = profile.isPro || proPassStatus.isActive
                    val remainingDays = proPassStatus.remainingDays
                    Surface(
                        onClick = { viewModel.navigateTo(AppScreen.PRO_UPGRADE) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isProActive) CorrectGreen.copy(alpha = 0.08f) else ExamGold.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            if (isProActive) CorrectGreen.copy(alpha = 0.35f) else ExamGold.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_pro_pass_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (isProActive) CorrectGreen.copy(alpha = 0.16f)
                                        else ExamGold.copy(alpha = 0.24f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (isProActive) CorrectGreen else Color(0xFFB45309),
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isProActive) {
                                        if (isBengali) "প্রো মোড চালু আছে" else "Pro Mode Active"
                                    } else {
                                        if (isBengali) "কয়েন দিয়ে প্রো পাস আনলক করুন" else "Unlock Pro Pass with Coins"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isProActive && remainingDays > 0) {
                                        if (isBengali) "বাকি ${remainingDays.walletDigits(true)} দিন • মেয়াদ বাড়ান বা প্ল্যান দেখুন"
                                        else "$remainingDays days left • Extend or manage plan"
                                    } else {
                                        if (isBengali) "৩০০ কয়েনে ৭ দিন বিজ্ঞাপনমুক্ত ও সব PDF নোটস আনলক"
                                        else "7 days ad-free & all PDF notes from 300 coins"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isProActive) CorrectGreen else PrimaryIndigo
                            ) {
                                Text(
                                    text = if (isProActive) {
                                        if (isBengali) "দেখুন" else "View"
                                    } else {
                                        if (isBengali) "প্রো পাস" else "Get Pro"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Action Feedback Banner (when present)
                actionMessage?.let { msg ->
                    item(key = "wallet_feedback") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSuccessMessage) CorrectGreen.copy(alpha = 0.12f) else WrongRed.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, (if (isSuccessMessage) CorrectGreen else WrongRed).copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSuccessMessage) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = null,
                                    tint = if (isSuccessMessage) CorrectGreen else WrongRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { actionMessage = null },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isBengali) "বন্ধ করুন" else "Dismiss",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Clean Monochrome Segmented Tab Switcher
                item(key = "wallet_tabs") {
                    val tabs = listOf(
                        Pair(Icons.Default.Stars, if (isBengali) "কয়েন অর্জন" else "Earn"),
                        Pair(Icons.Default.CardGiftcard, if (isBengali) "রিডিম" else "Redeem"),
                        Pair(Icons.Default.History, if (isBengali) "ইতিহাস" else "History")
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tabs.forEachIndexed { index, (icon, label) ->
                                val isSelected = selectedTab == index
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) colorScheme.primary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedTab = index }
                                        .testTag("wallet_tab_$index")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Dynamic Tab Content
                when (selectedTab) {
                    0 -> {
                        item(key = "wallet_rewarded_ads") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colorScheme.surface,
                                    border = BorderStroke(1.dp, ExamGold.copy(alpha = 0.5f)),
                                    shadowElevation = 0.5.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ExamGold.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.OndemandVideo,
                                                contentDescription = null,
                                                tint = Color(0xFFB45309),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isBengali) "ভিডিও দেখে কয়েন অর্জন" else "Watch Video for Coins",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isBengali)
                                                    "প্রতি ভিডিওতে +৫০ কয়েন (আজ বাকি: ${remainingDailyRewardedAds.toBengaliDigits()}/৫)"
                                                else
                                                    "Earn +50 coins per video ($remainingDailyRewardedAds/5 left today)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = { pendingRewardedAdType = AdRewardType.BONUS_COINS },
                                            enabled = remainingDailyRewardedAds > 0,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PrimaryIndigo,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .heightIn(min = 38.dp)
                                                .testTag("wallet_watch_ad_coins_btn")
                                        ) {
                                            Text(
                                                text = if (isBengali) "+৫০" else "+50",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colorScheme.surface,
                                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f)),
                                    shadowElevation = 0.5.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colorScheme.primary.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isBengali) "বিনামূল্যে ডাউট ক্রেডিট নিন" else "Earn Free Doubt Credits",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isBengali)
                                                    "ছোট রিওয়ার্ড ভিডিও দেখে +৩টি অতিরিক্ত প্রশ্ন করার ক্রেডিট পান"
                                                else
                                                    "Watch a short video to unlock +3 Doubt Solver credits",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = { pendingRewardedAdType = AdRewardType.AI_CREDITS },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CorrectGreen,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .heightIn(min = 38.dp)
                                                .testTag("wallet_watch_ad_ai_btn")
                                        ) {
                                            Text(
                                                text = if (isBengali) "+৩টি" else "+3",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val tasks = listOf(
                            EarnTask(
                                id = "task_daily_login",
                                title = if (isBengali) "দৈনিক লগইন বোনাস" else "Daily Login Bonus",
                                description = if (isBengali) "প্রতিদিন অ্যাপে লগইন করে বিনামূল্যে কয়েন সংগ্রহ করুন" else "Claim free coins by logging into the app daily",
                                reward = 50,
                                icon = Icons.Default.CalendarToday
                            ),
                            EarnTask(
                                id = "task_mock_test",
                                title = if (isBengali) "মক টেস্ট সম্পূর্ণ করুন" else "Complete a Mock Test",
                                description = if (isBengali) "যেকোনো বিষয়ে একটি পূর্ণাঙ্গ মক টেস্ট শেষ করুন" else "Finish a full-length mock test in any subject",
                                reward = 100,
                                icon = Icons.Default.AssignmentTurnedIn
                            ),
                            EarnTask(
                                id = "task_practice_10",
                                title = if (isBengali) "১০টি প্র্যাকটিস প্রশ্ন সমাধান" else "Solve 10 Practice Questions",
                                description = if (isBengali) "অধ্যায়ভিত্তিক অনুশীলনে ১০টি প্রশ্নের সঠিক উত্তর দিন" else "Answer 10 questions correctly in chapter practice mode",
                                reward = 30,
                                icon = Icons.Default.Quiz
                            ),
                            EarnTask(
                                id = "task_referral",
                                title = if (isBengali) "সহপাঠীকে আমন্ত্রণ জানান" else "Invite a Classmate",
                                description = if (isBengali) "অ্যাপটি শেয়ার করে আপনার বন্ধুদের যুক্ত করুন" else "Share the app with a classmate to study together",
                                reward = 200,
                                icon = Icons.Default.Share
                            )
                        )

                        items(tasks, key = { it.id }) { task ->
                            val isClaimed = claimedTaskIds.contains(task.id)
                            EarnTaskCard(
                                title = task.title,
                                reward = if (isClaimed) {
                                    if (isBengali) "সংগৃহীত" else "Claimed"
                                } else {
                                    "+${task.reward.walletDigits(isBengali)}"
                                },
                                description = task.description,
                                icon = task.icon,
                                isBengali = isBengali,
                                isClaimed = isClaimed,
                                onClaim = {
                                    if (!isClaimed) {
                                        addTransaction(
                                            title = task.title,
                                            amount = task.reward,
                                            isCredit = true,
                                            category = "REWARD",
                                            claimedTaskId = task.id
                                        )
                                    }
                                }
                            )
                        }
                    }

                    1 -> {
                        val rewards = listOf(
                            Triple(
                                if (isBengali) "+৫টি ডাউট সলভার ক্রেডিট" else "+5 Doubt Solver Credits",
                                if (isBengali) "ডাউট সলভারে তাৎক্ষণিক অতিরিক্ত ৫টি প্রশ্ন করার সুবিধা যোগ করুন" else "Add 5 extra Doubt Solver question credits immediately",
                                250
                            ),
                            Triple(
                                if (isBengali) "সাজেশন ও রিভিশন নোটস বুস্ট" else "Suggestion & Revision Notes Boost",
                                if (isBengali) "অধ্যায়ের গুরুত্বপূর্ণ রিভিশন নোট ও স্টাডি ব্যাজ অগ্রগতি বাড়ান" else "Boost chapter revision notes & study milestone progress",
                                300
                            ),
                            Triple(
                                if (isBengali) "স্টাডি স্ট্রিক শিল্ড সুরক্ষা" else "Study Streak Shield",
                                if (isBengali) "একদিন পড়া বাদ পড়লেও আপনার দৈনিক স্ট্রিক সুরক্ষিত রাখুন" else "Protect and reinforce your daily study streak",
                                500
                            )
                        )

                        items(rewards, key = { it.third }) { reward ->
                            RedeemCard(
                                title = reward.first,
                                cost = reward.third,
                                currentTokens = currentTokens,
                                description = reward.second,
                                icon = when (reward.third) {
                                    250 -> Icons.Default.AutoAwesome
                                    300 -> Icons.AutoMirrored.Filled.MenuBook
                                    else -> Icons.Default.Shield
                                },
                                isBengali = isBengali,
                                onRedeem = {
                                    if (reward.third == 250) {
                                        viewModel.addAiCreditsFromAd(5)
                                    } else if (reward.third == 500) {
                                        viewModel.repairDailyStreakFromAd()
                                    }
                                    addTransaction(
                                        title = reward.first,
                                        amount = reward.third,
                                        isCredit = false,
                                        category = "REDEEM"
                                    )
                                }
                            )
                        }
                    }

                    2 -> {
                        if (transactions.isEmpty()) {
                            item(key = "wallet_tx_empty") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colorScheme.surface,
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp, horizontal = 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text(
                                            text = if (isBengali) "কোনো লেনদেনের ইতিহাস পাওয়া যায়নি" else "No transactions found",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(transactions, key = { it.id }) { tx ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colorScheme.surface,
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (tx.isCredit) CorrectGreen.copy(alpha = 0.14f)
                                                    else WrongRed.copy(alpha = 0.14f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (tx.isCredit) Icons.Default.AddCircle else Icons.Default.RemoveCircle,
                                                contentDescription = null,
                                                tint = if (tx.isCredit) CorrectGreen else WrongRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tx.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val formattedDate = dateFormat.format(Date(tx.timestamp))
                                            Text(
                                                text = if (isBengali) formattedDate.toBengaliDigits() else formattedDate,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "${if (tx.isCredit) "+" else "-"}${kotlin.math.abs(tx.amount).walletDigits(isBengali)}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (tx.isCredit) CorrectGreen else WrongRed
                                            )
                                            Icon(
                                                imageVector = Icons.Default.MonetizationOn,
                                                contentDescription = null,
                                                tint = ExamGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "wallet_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    pendingRewardedAdType?.let { rewardType ->
        RewardedAdDialog(
            rewardType = rewardType,
            isBengali = isBengali,
            onRewardEarned = {
                when (rewardType) {
                    AdRewardType.BONUS_COINS -> {
                        if (viewModel.recordRewardedAdCoinClaim()) {
                            remainingDailyRewardedAds = viewModel.getRemainingDailyRewardedAds()
                            addTransaction(
                                title = if (isBengali) "রিওয়ার্ড ভিডিও বোনাস" else "Rewarded Video Ad Bonus",
                                amount = 50,
                                isCredit = true,
                                category = "AD_REWARD"
                            )
                        }
                    }
                    AdRewardType.AI_CREDITS -> {
                        viewModel.addAiCreditsFromAd(3)
                        actionMessage = if (isBengali)
                            "+৩টি ফ্রি ডাউট সলভার ক্রেডিট যুক্ত হয়েছে।"
                        else
                            "+3 Free Doubt Solver credits added."
                        isSuccessMessage = true
                    }
                    else -> Unit
                }
                pendingRewardedAdType = null
            },
            onDismiss = { pendingRewardedAdType = null }
        )
    }
}
