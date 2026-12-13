package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.BadgeCategory
import com.example.data.model.BadgeItem
import com.example.data.model.BadgeTier
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ExamGold
import com.example.ui.viewmodel.DeshExamViewModel

private fun Int.formatBadgeNum(isBengali: Boolean): String =
    if (isBengali) this.toBengaliDigits() else this.toString()

private fun cleanPureBengaliBadgeTitle(raw: String): String =
    raw.replace(Regex("\\s*\\([^)]*\\)"), "").trim()

private fun badgeTierLabel(tier: BadgeTier, isBengali: Boolean): String = when (tier) {
    BadgeTier.BRONZE -> if (isBengali) "ব্রোঞ্জ" else "Bronze"
    BadgeTier.SILVER -> if (isBengali) "রৌপ্য" else "Silver"
    BadgeTier.GOLD -> if (isBengali) "স্বর্ণ" else "Gold"
    BadgeTier.DIAMOND -> if (isBengali) "হীরক" else "Diamond"
}

private fun badgeTierColor(tier: BadgeTier): Color = when (tier) {
    BadgeTier.BRONZE -> Color(0xFFB45309)
    BadgeTier.SILVER -> Color(0xFF64748B)
    BadgeTier.GOLD -> Color(0xFFD97706)
    BadgeTier.DIAMOND -> Color(0xFF0284C7)
}

private fun badgeVectorIcon(iconName: String): ImageVector = when (iconName) {
    "CheckCircle" -> Icons.Default.CheckCircle
    "WbSunny" -> Icons.Default.WbSunny
    "Bedtime" -> Icons.Default.Bedtime
    "LocalFireDepartment" -> Icons.Default.LocalFireDepartment
    "Bolt" -> Icons.Default.Bolt
    "Shield" -> Icons.Default.Shield
    "WorkspacePremium" -> Icons.Default.WorkspacePremium
    "AutoAwesome" -> Icons.Default.AutoAwesome
    "EmojiEvents" -> Icons.Default.EmojiEvents
    "AutoStories" -> Icons.Default.AutoStories
    "Whatshot" -> Icons.Default.Whatshot
    else -> Icons.Default.MilitaryTech
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgesScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val badges by viewModel.badges.collectAsStateWithLifecycle()
    var selectedBadgeForDetail by remember { mutableStateOf<BadgeItem?>(null) }

    var statusFilter by remember { mutableStateOf("ALL") } // ALL, EARNED, LOCKED
    var selectedCategoryFilter by remember { mutableStateOf(BadgeCategory.ALL) }

    val colorScheme = MaterialTheme.colorScheme

    val totalCount = badges.size
    val unlockedCount = remember(badges) { badges.count { it.isUnlocked } }
    val lockedCount = (totalCount - unlockedCount).coerceAtLeast(0)
    val totalPointsEarned = remember(badges) { badges.filter { it.isUnlocked }.sumOf { it.xpReward } }
    val completionFraction = if (totalCount > 0) (unlockedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
    val completionPercent = (completionFraction * 100).toInt().coerceIn(0, 100)

    val filteredBadges = remember(badges, statusFilter, selectedCategoryFilter) {
        badges.filter { badge ->
            val matchesStatus = when (statusFilter) {
                "EARNED" -> badge.isUnlocked
                "LOCKED" -> !badge.isUnlocked
                else -> true
            }
            val matchesCategory = selectedCategoryFilter == BadgeCategory.ALL || badge.category == selectedCategoryFilter
            matchesStatus && matchesCategory
        }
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
                                text = if (isBengali) "মেডেল ও কৃতী অর্জন" else "Badges & Achievements",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "${unlockedCount.formatBadgeNum(true)}/${totalCount.formatBadgeNum(true)} অর্জিত • ${completionPercent.formatBadgeNum(true)}%"
                                } else {
                                    "$unlockedCount/$totalCount earned • $completionPercent%"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("badges_back_btn")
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
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("badges_grid")
            ) {
                // 1. Compact SaaS Summary Overview Card
                item(span = { GridItemSpan(maxLineSpan) }, key = "badges_summary") {
                    BadgesOverviewCard(
                        unlockedCount = unlockedCount,
                        totalCount = totalCount,
                        totalPointsEarned = totalPointsEarned,
                        completionFraction = completionFraction,
                        completionPercent = completionPercent,
                        isBengali = isBengali
                    )
                }

                // 2. Unified Segmented Status Bar + Monochrome Category Pills
                item(span = { GridItemSpan(maxLineSpan) }, key = "badges_filters") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Segmented 3-tab Status Switcher
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val statusItems = listOf(
                                    Triple("ALL", if (isBengali) "সব (${totalCount.formatBadgeNum(true)})" else "All ($totalCount)", "badges_filter_all"),
                                    Triple("EARNED", if (isBengali) "অর্জিত (${unlockedCount.formatBadgeNum(true)})" else "Earned ($unlockedCount)", "badges_filter_earned"),
                                    Triple("LOCKED", if (isBengali) "বাকি (${lockedCount.formatBadgeNum(true)})" else "Locked ($lockedCount)", "badges_filter_locked")
                                )
                                statusItems.forEach { (key, label, tag) ->
                                    val isSelected = statusFilter == key
                                    Surface(
                                        onClick = { statusFilter = key },
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (isSelected) colorScheme.primary else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag(tag)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Monochrome Indigo Category Pills
                        val categoryFilters = listOf(
                            BadgeCategory.ALL to (if (isBengali) "সকল" else "All"),
                            BadgeCategory.ACCURACY to (if (isBengali) "শতভাগ মেধা" else "Accuracy"),
                            BadgeCategory.CONSISTENCY to (if (isBengali) "ধারাবাহিকতা" else "Consistency"),
                            BadgeCategory.TIME to (if (isBengali) "সময় সাধনা" else "Time"),
                            BadgeCategory.MASTERY to (if (isBengali) "পারদর্শিতা" else "Mastery"),
                            BadgeCategory.EXAM to (if (isBengali) "পরীক্ষা প্রস্তুতি" else "Exam")
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(categoryFilters, key = { it.first.name }) { (cat, label) ->
                                val isSelected = selectedCategoryFilter == cat
                                Surface(
                                    onClick = { selectedCategoryFilter = cat },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isSelected) colorScheme.primaryContainer else colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) colorScheme.primary.copy(alpha = 0.45f) else colorScheme.outlineVariant.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier.testTag("badges_cat_${cat.name.lowercase()}")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Badge Grid Cards
                if (filteredBadges.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "badges_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_tool_trophy),
                                    contentDescription = if (isBengali) "মেডেল সংগ্রহ" else "Badges",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Text(
                                    text = if (isBengali) "এই বিভাগে কোনো মেডেল পাওয়া যায়নি" else "No badges in this category",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredBadges, key = { it.id }) { badge ->
                        EducationalBadgeGridCard(
                            badge = badge,
                            isBengali = isBengali,
                            onClick = { selectedBadgeForDetail = badge }
                        )
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "badges_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // Clean Modal Bottom Sheet for Badge Details
    selectedBadgeForDetail?.let { badge ->
        EducationalBadgeDetailDialog(
            badge = badge,
            isBengali = isBengali,
            onDismiss = { selectedBadgeForDetail = null }
        )
    }
}

@Composable
private fun BadgesOverviewCard(
    unlockedCount: Int,
    totalCount: Int,
    totalPointsEarned: Int,
    completionFraction: Float,
    completionPercent: Int,
    isBengali: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val animatedFraction by animateFloatAsState(
        targetValue = completionFraction,
        animationSpec = tween(450),
        label = "badges_overview_progress"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badges_overview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(54.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { animatedFraction },
                        strokeWidth = 5.dp,
                        color = colorScheme.primary,
                        trackColor = colorScheme.primaryContainer,
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "${completionPercent.formatBadgeNum(isBengali)}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isBengali) "আপনার অর্জন সংগ্রহ" else "Achievement Collection",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBengali) {
                            "${totalCount.formatBadgeNum(true)}টির মধ্যে ${unlockedCount.formatBadgeNum(true)}টি মেডেল অর্জিত"
                        } else {
                            "$unlockedCount of $totalCount badges unlocked"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stars,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isBengali) {
                                "+${totalPointsEarned.formatBadgeNum(true)}"
                            } else {
                                "+$totalPointsEarned XP"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = colorScheme.primary
                        )
                    }
                }
            }

            // Clean capsule progress bar without stop-dot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.85f))
            ) {
                if (animatedFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
fun EducationalBadgeGridCard(
    badge: BadgeItem,
    isBengali: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val tierColor = badgeTierColor(badge.tier)
    val accentColor = if (badge.isUnlocked) tierColor else colorScheme.onSurfaceVariant
    val progressFraction = if (badge.maxProgress > 0) {
        (badge.currentProgress.toFloat() / badge.maxProgress.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val displayTitle = if (isBengali) cleanPureBengaliBadgeTitle(badge.nameBengali) else badge.nameEnglish

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (badge.isUnlocked) colorScheme.surface else colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(
            width = 1.dp,
            color = if (badge.isUnlocked) {
                colorScheme.outlineVariant.copy(alpha = 0.85f)
            } else {
                colorScheme.outlineVariant.copy(alpha = 0.45f)
            }
        ),
        shadowElevation = if (badge.isUnlocked) 1.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("badge_card_${badge.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top micro-row: Tier pill + Status icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (badge.isUnlocked) tierColor.copy(alpha = 0.12f) else colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = badgeTierLabel(badge.tier, isBengali),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                if (badge.isUnlocked) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = if (isBengali) "অর্জিত" else "Unlocked",
                        tint = CorrectGreen,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = if (isBengali) "বাকি" else "Locked",
                        tint = colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compact Emblem with Progress Ring
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackRingColor = colorScheme.outlineVariant.copy(alpha = 0.35f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = trackRingColor,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    if (progressFraction > 0f) {
                        drawArc(
                            color = if (badge.isUnlocked) tierColor else colorScheme.primary.copy(alpha = 0.55f),
                            startAngle = -90f,
                            sweepAngle = 360f * progressFraction,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (badge.isUnlocked) tierColor.copy(alpha = 0.12f)
                            else colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeVectorIcon(badge.iconName),
                        contentDescription = displayTitle,
                        tint = if (badge.isUnlocked) tierColor else colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pure Bengali / English Title (2 lines max, no awkward truncation)
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (badge.isUnlocked) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress ratio & Reward footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${badge.currentProgress.formatBadgeNum(isBengali)}/${badge.maxProgress.formatBadgeNum(isBengali)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = if (badge.isUnlocked) CorrectGreen else colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isBengali) {
                        "+${badge.xpReward.formatBadgeNum(true)} পয়েন্ট"
                    } else {
                        "+${badge.xpReward} XP"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp
                    ),
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationalBadgeDetailDialog(
    badge: BadgeItem,
    isBengali: Boolean,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tierColor = badgeTierColor(badge.tier)
    val displayTitle = if (isBengali) cleanPureBengaliBadgeTitle(badge.nameBengali) else badge.nameEnglish
    val progressFraction = if (badge.maxProgress > 0) {
        (badge.currentProgress.toFloat() / badge.maxProgress.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        if (badge.isUnlocked) tierColor.copy(alpha = 0.14f)
                        else colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeVectorIcon(badge.iconName),
                    contentDescription = displayTitle,
                    tint = if (badge.isUnlocked) tierColor else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                textAlign = TextAlign.Center,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = tierColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isBengali) {
                            "${badgeTierLabel(badge.tier, true)} স্তর"
                        } else {
                            "${badgeTierLabel(badge.tier, false)} Tier"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = tierColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (badge.isUnlocked) CorrectGreen.copy(alpha = 0.12f) else colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (badge.isUnlocked) {
                            if (isBengali) "অর্জিত" else "Earned"
                        } else {
                            if (isBengali) "অসম্পূর্ণ" else "Locked"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (badge.isUnlocked) CorrectGreen else colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isBengali) badge.descriptionBengali else badge.descriptionEnglish,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Requirement + Progress Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBengali) "অর্জনের লক্ষ্য" else "Requirement",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "${badge.currentProgress.formatBadgeNum(isBengali)}/${badge.maxProgress.formatBadgeNum(isBengali)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.primary
                        )
                    }

                    Text(
                        text = if (isBengali) badge.milestoneRequirementBengali else badge.milestoneRequirementEnglish,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ) {
                        if (progressFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (badge.isUnlocked) CorrectGreen else colorScheme.primary)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Stars,
                    contentDescription = null,
                    tint = ExamGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isBengali) {
                        "+${badge.xpReward.formatBadgeNum(true)} পয়েন্ট পুরস্কার"
                    } else {
                        "+${badge.xpReward} XP Bonus"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("badge_detail_close_btn")
            ) {
                Text(
                    text = if (isBengali) "ঠিক আছে" else "Got it",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
