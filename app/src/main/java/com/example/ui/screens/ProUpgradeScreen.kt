package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.ExamGold
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.PlayBillingManager
import com.example.util.ProPassStatus
import com.example.util.ProSource
import com.example.util.ProSubscriptionPlan

private val DeepRoyalIndigo = Color(0xFF1A1647)
private val MidnightVelvet = Color(0xFF120F33)
private val WarmGoldLight = Color(0xFFFDE68A)
private val WarmGoldRich = Color(0xFFF59E0B)
private val WarmGoldDeep = Color(0xFFB45309)

@Composable
fun ProUpgradeScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val activity = context as? Activity
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val proStatus by viewModel.proPassStatus.collectAsStateWithLifecycle()
    val plans by viewModel.proSubscriptionPlans.collectAsStateWithLifecycle()
    val isPurchasing by viewModel.isPlayBillingPurchasing.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshProEntitlement()
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Play Plans, 1 = Coin Pass
    var selectedPlanId by remember { mutableStateOf(PlayBillingManager.PRODUCT_PRO_YEARLY) }
    val selectedPlan = plans.find { it.productId == selectedPlanId } ?: plans.lastOrNull()
    val isProActive = proStatus.isActive || profile.isPro

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (selectedTab == 0 && selectedPlan != null) {
                PremiumProStickyFooter(
                    selectedPlan = selectedPlan,
                    isPurchasing = isPurchasing,
                    isBengali = isBengali,
                    onPurchaseClick = {
                        if (activity != null) {
                            viewModel.purchasePlayProPlan(activity, selectedPlan.productId, isBengali)
                        }
                    }
                )
            }
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("pro_upgrade_screen")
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
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Seamless Royal Midnight-Indigo Luxury Hero (blends directly into status bar)
                item(key = "pro_luxury_hero") {
                    PremiumRoyalHeroHeader(
                        isProActive = isProActive,
                        proStatus = proStatus,
                        userCoins = profile.coins,
                        isBengali = isBengali,
                        onBack = onBack,
                        onOpenWallet = onOpenWallet,
                        onManagePlaySubscription = {
                            runCatching {
                                val uri = Uri.parse("https://play.google.com/store/account/subscriptions")
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            }
                        }
                    )
                }

                // 2. Elevated Dual Mode Switcher: Google Play Plans vs Study Coin Pass
                item(key = "pro_mode_tabs") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        PremiumSegmentedModeSwitcher(
                            selectedTab = selectedTab,
                            userCoins = profile.coins,
                            isBengali = isBengali,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                }

                // 3. Tab Content
                if (selectedTab == 0) {
                    // Section heading
                    item(key = "pro_plans_heading") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) "পছন্দের প্ল্যান বেছে নিন" else "Choose Your Plan",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.2).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryEmerald.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (isBengali) "তাৎক্ষণিক অ্যাক্টিভেশন" else "Instant Unlock",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = SecondaryEmerald,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Premium Subscription Plan Cards
                    items(plans.size) { index ->
                        val plan = plans[index]
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PremiumPricingPlanCard(
                                plan = plan,
                                isSelected = selectedPlanId == plan.productId,
                                isBengali = isBengali,
                                onSelect = { selectedPlanId = plan.productId }
                            )
                        }
                    }

                    // Trust micro-strip
                    item(key = "pro_trust_strip") {
                        PremiumTrustGuaranteeRow(
                            isBengali = isBengali,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    // Restore & Switch to Coin Pass Links
                    item(key = "pro_restore_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { viewModel.restorePlayProPurchases(isBengali) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("pro_restore_purchases_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBengali) "পুনরুদ্ধার করুন" else "Restore Purchases",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            TextButton(
                                onClick = { selectedTab = 1 },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("pro_switch_to_coins_btn")
                            ) {
                                Text(
                                    text = if (isBengali) "কয়েন পাস দেখুন →" else "Use Study Coins →",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WarmGoldDeep,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                } else {
                    // STUDY COIN PRO PASS TAB
                    item(key = "coin_balance_vault") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PremiumCoinVaultCard(
                                userCoins = profile.coins,
                                isBengali = isBengali,
                                onOpenWallet = onOpenWallet
                            )
                        }
                    }

                    item(key = "coin_pass_7_days") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PremiumCoinProPassCard(
                                title = if (isBengali) "৭ দিনের প্রো পাস" else "7-Day Pro Pass",
                                subtitle = if (isBengali) {
                                    "৭ দিন সম্পূর্ণ বিজ্ঞাপনমুক্ত পড়াশোনা, সব পিডিএফ ও অধ্যায় আনলক"
                                } else {
                                    "7 days ad-free study, all PDF notes & chapters unlocked"
                                },
                                coinCost = 300,
                                userCoins = profile.coins,
                                badge = if (isBengali) "সহজ শুরু • ৭ দিন" else "Quick Start • 7 Days",
                                isFeatured = false,
                                isBengali = isBengali,
                                onRedeem = {
                                    viewModel.redeemCoinProPass(
                                        durationDays = 7,
                                        coinCost = 300,
                                        passId = "coin_pass_7d",
                                        isBengali = isBengali
                                    ) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                modifier = Modifier.testTag("coin_pass_7d_card")
                            )
                        }
                    }

                    item(key = "coin_pass_30_days") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PremiumCoinProPassCard(
                                title = if (isBengali) "৩০ দিনের প্রো পাস" else "30-Day Pro Pass",
                                subtitle = if (isBengali) {
                                    "পুরো ১ মাস নিরবচ্ছিন্ন প্রো অভিজ্ঞতা • বর্তমান মেয়াদের সাথে যোগ হবে"
                                } else {
                                    "Full month of Pro access • Stacks onto active pass days"
                                },
                                coinCost = 1000,
                                userCoins = profile.coins,
                                badge = if (isBengali) "সেরা ভ্যালু • ৩০ দিন" else "Best Value • 30 Days",
                                isFeatured = true,
                                isBengali = isBengali,
                                onRedeem = {
                                    viewModel.redeemCoinProPass(
                                        durationDays = 30,
                                        coinCost = 1000,
                                        passId = "coin_pass_30d",
                                        isBengali = isBengali
                                    ) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                modifier = Modifier.testTag("coin_pass_30d_card")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumRoyalHeroHeader(
    isProActive: Boolean,
    proStatus: ProPassStatus,
    userCoins: Int,
    isBengali: Boolean,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onManagePlaySubscription: () -> Unit
) {
    val topColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        topColor,
                        DeepRoyalIndigo,
                        MidnightVelvet
                    )
                )
            )
            .drawBehind {
                // Soft golden-amber radial aura top-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WarmGoldRich.copy(alpha = 0.24f),
                            WarmGoldRich.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.16f),
                        radius = size.width * 0.62f
                    ),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.88f, size.height * 0.16f)
                )
                // Soft violet radial glow bottom-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF7C3AED).copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.86f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.12f, size.height * 0.86f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Utility Row: Glass Back Button + PRO Foil Brand Pill + Coin Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("pro_upgrade_back_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "ফিরে যান" else "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Metallic Gold PRO Pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, WarmGoldLight.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        WarmGoldRich.copy(alpha = 0.26f),
                                        WarmGoldLight.copy(alpha = 0.18f)
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = WarmGoldLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isBengali) "ExamSaathi প্রো" else "ExamSaathi PRO",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.3.sp
                            ),
                            color = WarmGoldLight,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Quick Coin Balance Pill
                Surface(
                    onClick = onOpenWallet,
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = ExamGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isBengali) userCoins.toBengaliDigits() else "$userCoins",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Active Pro Frosted Emerald Banner (when active)
            if (isProActive) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SecondaryEmerald.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(0xFF6EE7B7).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pro_active_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SecondaryEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = if (isBengali) "ExamSaathi প্রো সক্রিয় আছে" else "ExamSaathi Pro Active",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFFA7F3D0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val detailText = when (proStatus.source) {
                                ProSource.PLAY_SUBSCRIPTION ->
                                    if (isBengali) "গুগল প্লে সাবস্ক্রিপশন • সব সুবিধা চালু"
                                    else "Google Play Subscription • All benefits unlocked"
                                ProSource.COIN_PASS ->
                                    if (isBengali) "স্টাডি কয়েন পাস • আরও ${proStatus.remainingDays.toBengaliDigits()} দিন বাকি"
                                    else "Study Coin Pass • ${proStatus.remainingDays} days remaining"
                                ProSource.NONE ->
                                    if (isBengali) "সব প্রো সুবিধা চালু রয়েছে"
                                    else "All Pro features are unlocked"
                            }
                            Text(
                                text = detailText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (proStatus.source == ProSource.PLAY_SUBSCRIPTION) {
                            Surface(
                                onClick = onManagePlaySubscription,
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (isBengali) "ম্যানেজ" else "Manage",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Editorial Trophy Emblem + Display Headline
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(WarmGoldLight.copy(alpha = 0.35f), WarmGoldRich.copy(alpha = 0.16f))
                            )
                        )
                        .border(1.5.dp, WarmGoldLight.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tool_trophy),
                        contentDescription = if (isBengali) "ExamSaathi প্রো" else "ExamSaathi Pro",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isBengali) "টপারদের মতো স্মার্ট প্রস্তুতি" else "Distraction-Free Topper Prep",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            lineHeight = 24.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (isBengali) {
                            "কোনো বিজ্ঞাপন ছাড়াই সব PDF নোটস, অধ্যায় ও AI সমাধান আনলক করুন"
                        } else {
                            "Unlock all PDF notes, chapters & AI doubt solving with zero ads"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }

            // 2x2 Frosted Glass Perks Grid (Equal-height, zero truncation!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassHeroPerkTile(
                        icon = Icons.Default.Block,
                        iconTint = Color(0xFF6EE7B7),
                        title = if (isBengali) "১০০% বিজ্ঞাপনমুক্ত" else "100% Ad-Free",
                        subtitle = if (isBengali) "কোনো ব্যানার বা পপ-আপ নেই" else "Zero banners or pop-ups",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    GlassHeroPerkTile(
                        icon = Icons.Default.PictureAsPdf,
                        iconTint = Color(0xFFA5B4FC),
                        title = if (isBengali) "সব পিডিএফ নোটস" else "All PDF Notes",
                        subtitle = if (isBengali) "সাজেশন ও বোর্ড প্রশ্ন আনলক" else "Instant board guides",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassHeroPerkTile(
                        icon = Icons.Default.LockOpen,
                        iconTint = WarmGoldLight,
                        title = if (isBengali) "সব অধ্যায় ও বস" else "All Chapters & Boss",
                        subtitle = if (isBengali) "যেকোনো টপিক সরাসরি পড়ুন" else "Jump to any topic",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    GlassHeroPerkTile(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = Color(0xFFD8B4FE),
                        title = if (isBengali) "AI ডাউট সমাধান" else "Priority AI Tutor",
                        subtitle = if (isBengali) "দ্রুত ও সহজ বাংলায় ব্যাখ্যা" else "Faster step-by-step help",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassHeroPerkTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconTint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = Color.White,
                    maxLines = 2
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    ),
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun PremiumSegmentedModeSwitcher(
    selectedTab: Int,
    userCoins: Int,
    isBengali: Boolean,
    onSelectTab: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val tabs = listOf(
                Triple(0, Icons.Default.WorkspacePremium, if (isBengali) "প্রো প্ল্যান" else "Pro Plans"),
                Triple(1, Icons.Default.MonetizationOn, if (isBengali) "কয়েন পাস" else "Coin Pass")
            )
            tabs.forEach { (idx, icon, label) ->
                val isSelected = selectedTab == idx
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) {
                                Brush.horizontalGradient(listOf(PrimaryIndigo, Color(0xFF6D28D9)))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .clickable { onSelectTab(idx) }
                        .testTag("pro_tab_$idx")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = when {
                                isSelected && idx == 0 -> WarmGoldLight
                                isSelected -> ExamGold
                                idx == 1 -> WarmGoldDeep
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (idx == 1 && userCoins > 0) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) Color.White.copy(alpha = 0.2f) else ExamGold.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (isBengali) userCoins.toBengaliDigits() else "$userCoins",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) WarmGoldLight else WarmGoldDeep,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumPricingPlanCard(
    plan: ProSubscriptionPlan,
    isSelected: Boolean,
    isBengali: Boolean,
    onSelect: () -> Unit
) {
    val isYearly = plan.productId == PlayBillingManager.PRODUCT_PRO_YEARLY
    val isHalfYearly = plan.productId == PlayBillingManager.PRODUCT_PRO_HALFYEARLY
    val badgeText = if (isBengali) plan.badgeBn else plan.badgeEn

    val rawPrice = plan.formattedPrice
        ?: if (isBengali) plan.fallbackPriceBn else plan.fallbackPriceEn

    // Split "₹২৯৯ / বছর" into main amount ("₹২৯৯") and billing period ("/ বছর") for crisp typography
    val priceParts = remember(rawPrice) {
        val parts = rawPrice.split("/")
        if (parts.size >= 2) {
            parts[0].trim() to "/ ${parts[1].trim()}"
        } else {
            rawPrice to ""
        }
    }

    val perMonthNote = remember(plan.productId, isBengali) {
        when (plan.productId) {
            PlayBillingManager.PRODUCT_PRO_YEARLY ->
                if (isBengali) "মাত্র ₹২৫ / মাস • ৫০% সাশ্রয়" else "Just ₹25 / mo • Save 50%"
            PlayBillingManager.PRODUCT_PRO_HALFYEARLY ->
                if (isBengali) "মাত্র ₹৩৩ / মাস" else "Just ₹33 / mo"
            else ->
                if (isBengali) "মাসিক নবায়ন" else "Billed monthly"
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.012f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "plan_scale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "plan_elevation"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected && isYearly -> WarmGoldRich
            isSelected -> PrimaryIndigo
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        },
        label = "plan_border"
    )

    val cardBgBrush = when {
        isSelected && isYearly -> Brush.linearGradient(
            listOf(
                PrimaryIndigo.copy(alpha = 0.11f),
                WarmGoldRich.copy(alpha = 0.09f)
            )
        )
        isSelected -> Brush.linearGradient(
            listOf(
                PrimaryIndigo.copy(alpha = 0.10f),
                Color(0xFF7C3AED).copy(alpha = 0.06f)
            )
        )
        else -> Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surface
            )
        )
    }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = elevation,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = borderColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("pro_plan_${plan.productId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
        ) {
            // Signature Full-Width Metallic Top Ribbon for Featured / Best-Value Plans
            if (isYearly && !badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeepRoyalIndigo, PrimaryIndigo, Color(0xFF6D28D9))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = WarmGoldLight,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                color = WarmGoldLight,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = if (isBengali) "সর্বোচ্চ সাশ্রয়" else "BEST DEAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Precision Radio Indicator
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) {
                                    if (isYearly) WarmGoldRich else PrimaryIndigo
                                } else {
                                    Color.Transparent
                                }
                            )
                            .border(
                                width = if (isSelected) 0.dp else 1.8.dp,
                                color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isYearly) Color(0xFF2B1700) else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Plan Title, Optional Eyebrow Badge (6-Month) & Subtitle
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isHalfYearly && !badgeText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryEmerald.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = SecondaryEmerald,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isBengali) plan.titleBn else plan.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (isBengali) plan.subtitleBn else plan.subtitleEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }

                    // Editorial Price Block (Large Price + Period + Per-Month Value)
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = priceParts.first,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    letterSpacing = (-0.4).sp
                                ),
                                color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (priceParts.second.isNotBlank()) {
                                Text(
                                    text = priceParts.second,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isYearly) {
                                SecondaryEmerald.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            }
                        ) {
                            Text(
                                text = perMonthNote,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = if (isYearly) SecondaryEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Expandable Included Highlights Strip when selected
                AnimatedVisibility(
                    visible = isSelected,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(
                            color = borderColor.copy(alpha = 0.25f),
                            thickness = 0.8.dp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlanMicroPerkChip(
                                text = if (isBengali) "বিজ্ঞাপনমুক্ত" else "Ad-Free",
                                tint = SecondaryEmerald
                            )
                            PlanMicroPerkChip(
                                text = if (isBengali) "সব PDF নোটস" else "All PDFs",
                                tint = PrimaryIndigo
                            )
                            PlanMicroPerkChip(
                                text = if (isBengali) "সব অধ্যায় ও AI" else "All Chapters",
                                tint = WarmGoldDeep
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanMicroPerkChip(
    text: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun PremiumTrustGuaranteeRow(
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrustPill(
                icon = Icons.Default.Shield,
                label = if (isBengali) "নিরাপদ পেমেন্ট" else "Secure Pay"
            )
            TrustPill(
                icon = Icons.Default.Bolt,
                label = if (isBengali) "তাৎক্ষণিক আনলক" else "Instant"
            )
            TrustPill(
                icon = Icons.Default.Verified,
                label = if (isBengali) "বাতিলযোগ্য" else "Cancel Anytime"
            )
        }
    }
}

@Composable
private fun TrustPill(
    icon: ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SecondaryEmerald,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun PremiumCoinVaultCard(
    userCoins: Int,
    isBengali: Boolean,
    onOpenWallet: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, WarmGoldRich.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF451A03),
                            Color(0xFF78350F),
                            Color(0xFF92400E)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(WarmGoldLight.copy(alpha = 0.2f))
                        .border(1.dp, WarmGoldLight.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = WarmGoldLight,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isBengali) "আপনার স্টাডি কয়েন ব্যালেন্স" else "Your Study Coin Balance",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGoldLight.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBengali) "${userCoins.toBengaliDigits()} কয়েন" else "$userCoins Coins",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = onOpenWallet,
                shape = RoundedCornerShape(12.dp),
                color = WarmGoldLight,
                modifier = Modifier.testTag("pro_earn_more_coins_btn")
            ) {
                Text(
                    text = if (isBengali) "আরও অর্জন" else "Earn Coins",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF451A03),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun PremiumCoinProPassCard(
    title: String,
    subtitle: String,
    coinCost: Int,
    userCoins: Int,
    badge: String,
    isFeatured: Boolean,
    isBengali: Boolean,
    onRedeem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = userCoins >= coinCost
    val progress = (userCoins.toFloat() / coinCost.toFloat()).coerceIn(0f, 1f)
    val missingCoins = (coinCost - userCoins).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isFeatured) 4.dp else 1.dp,
        border = BorderStroke(
            width = if (isFeatured || canAfford) 1.5.dp else 1.dp,
            color = when {
                isFeatured -> WarmGoldRich.copy(alpha = 0.7f)
                canAfford -> SecondaryEmerald.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (isFeatured) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF92400E), WarmGoldRich))
                        )
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (!isFeatured) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryEmerald.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = SecondaryEmerald,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }

                    Button(
                        onClick = onRedeem,
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAfford) SecondaryEmerald else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 10.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = if (canAfford) WarmGoldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBengali) coinCost.toBengaliDigits() else "$coinCost",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Coin Progress Meter
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (canAfford) SecondaryEmerald else WarmGoldRich,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = if (canAfford) {
                            if (isBengali) "✓ আপনার পর্যাপ্ত কয়েন আছে — এখনই আনলক করতে পারবেন"
                            else "✓ You have enough coins — unlock instantly"
                        } else {
                            if (isBengali) "আরও ${missingCoins.toBengaliDigits()} কয়েন হলেই আনলক করতে পারবেন"
                            else "Earn $missingCoins more coins to unlock"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = if (canAfford) SecondaryEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumProStickyFooter(
    selectedPlan: ProSubscriptionPlan,
    isPurchasing: Boolean,
    isBengali: Boolean,
    onPurchaseClick: () -> Unit
) {
    val priceDisplay = selectedPlan.formattedPrice
        ?: if (isBengali) selectedPlan.fallbackPriceBn else selectedPlan.fallbackPriceEn

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPurchaseClick,
                enabled = !isPurchasing,
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("pro_subscribe_cta_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    DeepRoyalIndigo,
                                    PrimaryIndigo,
                                    Color(0xFF7C3AED)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                listOf(WarmGoldLight.copy(alpha = 0.45f), Color.White.copy(alpha = 0.25f))
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPurchasing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = WarmGoldLight,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = if (isBengali) {
                                    "প্রো চালু করুন • $priceDisplay"
                                } else {
                                    "Unlock Pro • $priceDisplay"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                ),
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Text(
                text = if (isBengali) {
                    "গুগল প্লে-র মাধ্যমে নিরাপদ পেমেন্ট • যেকোনো সময় বাতিলযোগ্য"
                } else {
                    "Secure Google Play billing • Cancel anytime in Play Store"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
