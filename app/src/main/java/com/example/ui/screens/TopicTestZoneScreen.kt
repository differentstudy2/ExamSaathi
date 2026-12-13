package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
import com.example.data.model.AssessmentMode
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppDesign
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoLight
import com.example.ui.theme.TertiaryAmber
import com.example.ui.viewmodel.DeshExamViewModel

private val BossPurple = Color(0xFF7C3AED)
private val SpeedAmber = Color(0xFFD97706)

private enum class TopicTestTab(
    val index: Int,
    val labelBn: String,
    val labelEn: String,
    val icon: ImageVector,
    val mode: AssessmentMode
) {
    MOCK(0, "মক টেস্ট", "Mock Test", Icons.Filled.Timer, AssessmentMode.MOCK_TEST),
    SPEED(1, "স্পিড টেস্ট", "Speed Test", Icons.Filled.Bolt, AssessmentMode.SPEED_BLITZ),
    BOSS(2, "বস ব্যাটল", "Boss Battle", Icons.Filled.Shield, AssessmentMode.BOSS_BATTLE)
}

private data class TopicTestListItem(
    val setNumber: Int,
    val title: String,
    val subtitle: String,
    val questionCount: Int,
    val durationLabel: String,
    val scorePercent: Int,
    val passThreshold: Int,
    val isMegaMix: Boolean = false
)

@Composable
fun TopicTestZoneScreen(
    targetId: String,
    title: String,
    initialQuestionCount: Int = 0,
    initialTab: Int = 0,
    isBengali: Boolean = true,
    viewModel: DeshExamViewModel,
    onBack: () -> Unit,
    onStartAssessment: (mode: AssessmentMode, targetId: String, title: String, setNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val testScoresVersion by viewModel.testScoresVersion.collectAsStateWithLifecycle()
    var selectedTab by remember(targetId, initialTab) {
        mutableIntStateOf(initialTab.coerceIn(0, 2))
    }
    var totalQuestions by remember(targetId, initialQuestionCount) {
        mutableIntStateOf(initialQuestionCount.coerceAtLeast(0))
    }

    LaunchedEffect(targetId) {
        if (targetId.isNotBlank()) {
            val realCount = viewModel.getTopicQuestionCount(targetId)
            if (realCount > 0) {
                totalQuestions = realCount
            }
        }
    }

    val activeTab = TopicTestTab.entries[selectedTab]
    val safeQuestionCount = totalQuestions.coerceAtLeast(15)

    // Build concrete, playable test list for the active tab directly from the topic's question pool
    val testItems = remember(activeTab, safeQuestionCount, targetId, isBengali, testScoresVersion) {
        when (activeTab) {
            TopicTestTab.MOCK -> {
                val chunkSize = 20
                val setCount = ((safeQuestionCount + chunkSize - 1) / chunkSize).coerceIn(1, 8)
                val list = mutableListOf<TopicTestListItem>()
                for (setIdx in 1..setCount) {
                    val startQ = (setIdx - 1) * chunkSize + 1
                    val endQ = (setIdx * chunkSize).coerceAtMost(safeQuestionCount)
                    val qCount = (endQ - startQ + 1).coerceAtLeast(1)
                    val score = viewModel.getTopicMockScore(targetId, setIdx)
                    list.add(
                        TopicTestListItem(
                            setNumber = setIdx,
                            title = if (isBengali) "মক টেস্ট ${setIdx.toBengaliDigits()}" else "Mock Test $setIdx",
                            subtitle = if (isBengali) {
                                "প্রশ্ন ${startQ.toBengaliDigits()}–${endQ.toBengaliDigits()} • টপিক ভিত্তিক সময়বদ্ধ পরীক্ষা"
                            } else {
                                "Questions $startQ–$endQ • Timed topic exam"
                            },
                            questionCount = qCount,
                            durationLabel = if (isBengali) "${qCount.toBengaliDigits()} মিনিট" else "$qCount min",
                            scorePercent = score,
                            passThreshold = 60
                        )
                    )
                }
                if (safeQuestionCount > chunkSize) {
                    val megaSetNumber = setCount + 1
                    val megaQCount = safeQuestionCount.coerceAtMost(30)
                    val megaScore = viewModel.getTopicMockScore(targetId, megaSetNumber)
                    list.add(
                        TopicTestListItem(
                            setNumber = megaSetNumber,
                            title = if (isBengali) "সম্পূর্ণ টপিক মেগা মক টেস্ট" else "Full Topic Mega Mock",
                            subtitle = if (isBengali) "সম্পূর্ণ টপিক থেকে মিশ্র গুরুত্বপূর্ণ প্রশ্ন" else "Mixed questions across the full topic",
                            questionCount = megaQCount,
                            durationLabel = if (isBengali) "${megaQCount.toBengaliDigits()} মিনিট" else "$megaQCount min",
                            scorePercent = megaScore,
                            passThreshold = 60,
                            isMegaMix = true
                        )
                    )
                }
                list
            }

            TopicTestTab.SPEED -> {
                val chunkSize = 15
                val setCount = ((safeQuestionCount + chunkSize - 1) / chunkSize).coerceIn(1, 8)
                (1..setCount).map { setIdx ->
                    val startQ = (setIdx - 1) * chunkSize + 1
                    val endQ = (setIdx * chunkSize).coerceAtMost(safeQuestionCount)
                    val qCount = (endQ - startQ + 1).coerceAtLeast(1)
                    val totalSecs = qCount * 15
                    val mins = (totalSecs / 60).coerceAtLeast(1)
                    val score = viewModel.getTopicSpeedScore(targetId, setIdx)
                    TopicTestListItem(
                        setNumber = setIdx,
                        title = if (isBengali) "স্পিড টেস্ট ${setIdx.toBengaliDigits()}" else "Speed Blitz $setIdx",
                        subtitle = if (isBengali) {
                            "প্রশ্ন ${startQ.toBengaliDigits()}–${endQ.toBengaliDigits()} • প্রতি প্রশ্নে ১৫ সেকেন্ড"
                        } else {
                            "Questions $startQ–$endQ • 15s per question"
                        },
                        questionCount = qCount,
                        durationLabel = if (isBengali) "${mins.toBengaliDigits()} মিনিট" else "$mins min",
                        scorePercent = score,
                        passThreshold = 60
                    )
                }
            }

            TopicTestTab.BOSS -> {
                val chunkSize = 15
                val setCount = ((safeQuestionCount + chunkSize - 1) / chunkSize).coerceIn(1, 6)
                val bossTiersBn = listOf(
                    "প্রারম্ভিক বস চ্যালেঞ্জ",
                    "দক্ষতা যাচাই চ্যালেঞ্জ",
                    "উন্নত বস লড়াই",
                    "চ্যাম্পিয়ন বস চ্যালেঞ্জ",
                    "মাস্টার বস লড়াই",
                    "চূড়ান্ত আল্টিমেট বস"
                )
                val bossTiersEn = listOf(
                    "Starter Boss Challenge",
                    "Skill Check Battle",
                    "Advanced Boss Fight",
                    "Champion Boss Challenge",
                    "Master Boss Battle",
                    "Ultimate Topic Boss"
                )
                (1..setCount).map { setIdx ->
                    val startQ = (setIdx - 1) * chunkSize + 1
                    val endQ = (setIdx * chunkSize).coerceAtMost(safeQuestionCount)
                    val qCount = (endQ - startQ + 1).coerceAtLeast(1)
                    val mins = ((qCount * 40) / 60).coerceAtLeast(1)
                    val score = viewModel.getTopicBossScore(targetId, setIdx)
                    val tierName = if (isBengali) {
                        bossTiersBn.getOrElse(setIdx - 1) { "বস চ্যালেঞ্জ ${setIdx.toBengaliDigits()}" }
                    } else {
                        bossTiersEn.getOrElse(setIdx - 1) { "Boss Challenge $setIdx" }
                    }
                    TopicTestListItem(
                        setNumber = setIdx,
                        title = if (isBengali) "বস ব্যাটল ${setIdx.toBengaliDigits()}" else "Boss Battle $setIdx",
                        subtitle = tierName,
                        questionCount = qCount,
                        durationLabel = if (isBengali) "${mins.toBengaliDigits()} মিনিট" else "$mins min",
                        scorePercent = score,
                        passThreshold = 50
                    )
                }
            }
        }
    }

    val tabAccent = when (activeTab) {
        TopicTestTab.MOCK -> PrimaryIndigo
        TopicTestTab.SPEED -> SpeedAmber
        TopicTestTab.BOSS -> BossPurple
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topic_test_zone_header")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("topic_test_zone_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title.ifBlank { if (isBengali) "টেস্ট জোন" else "Test Zone" },
                                style = AppDesign.Text.Title,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "মক, স্পিড ও বস ব্যাটল • ${safeQuestionCount.toBengaliDigits()}টি প্রশ্ন"
                                } else {
                                    "Mock, Speed & Boss Battles • $safeQuestionCount Questions"
                                },
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 3-Segment Tab Bar
                    TopicTestSegmentedTabs(
                        selectedTab = selectedTab,
                        isBengali = isBengali,
                        onSelectTab = { selectedTab = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                }
            }
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("topic_test_zone_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val dir = if (targetState.index >= initialState.index) 1 else -1
                    (slideInHorizontally(tween(200)) { w -> dir * (w / 5) } + fadeIn(tween(180)))
                        .togetherWith(
                            slideOutHorizontally(tween(160)) { w -> -dir * (w / 5) } + fadeOut(tween(140))
                        )
                },
                label = "topic_test_zone_tab_content",
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) { currentTab ->
                val completedCount = testItems.count { it.scorePercent >= it.passThreshold }
                val bestScore = testItems.map { it.scorePercent }.filter { it >= 0 }.maxOrNull() ?: -1
                val recommendedItem = testItems.firstOrNull { it.scorePercent < it.passThreshold } ?: testItems.firstOrNull()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tab Mode Hero Summary + Quick Launch Card
                    item(key = "hero_${currentTab.name}") {
                        TopicTestModeHeroCard(
                            tab = currentTab,
                            accentColor = tabAccent,
                            totalTests = testItems.size,
                            completedTests = completedCount,
                            bestScore = bestScore,
                            isBengali = isBengali,
                            onQuickStart = {
                                val nextTest = recommendedItem ?: return@TopicTestModeHeroCard
                                TopicLearningStepCache.markCompleted(targetId, 5)
                                onStartAssessment(
                                    currentTab.mode,
                                    targetId,
                                    "$title - ${nextTest.title}",
                                    nextTest.setNumber
                                )
                            }
                        )
                    }

                    // Section Heading for Test List
                    item(key = "section_${currentTab.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (currentTab) {
                                    TopicTestTab.MOCK -> if (isBengali) "মক টেস্ট তালিকা" else "Mock Test List"
                                    TopicTestTab.SPEED -> if (isBengali) "স্পিড টেস্ট তালিকা" else "Speed Test List"
                                    TopicTestTab.BOSS -> if (isBengali) "বস ব্যাটল তালিকা" else "Boss Battle List"
                                },
                                style = AppDesign.Text.BodyBold.copy(fontSize = 15.5.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (isBengali) {
                                    "${testItems.size.toBengaliDigits()}টি টেস্ট"
                                } else {
                                    "${testItems.size} Tests"
                                },
                                style = AppDesign.Text.CaptionBold,
                                color = tabAccent
                            )
                        }
                    }

                    // Real Per-Set Test Cards
                    items(
                        items = testItems,
                        key = { "${currentTab.name}_${it.setNumber}" }
                    ) { item ->
                        TopicTestCardRow(
                            item = item,
                            tab = currentTab,
                            accentColor = tabAccent,
                            isBengali = isBengali,
                            onStart = {
                                TopicLearningStepCache.markCompleted(targetId, 5)
                                onStartAssessment(
                                    currentTab.mode,
                                    targetId,
                                    "$title - ${item.title}",
                                    item.setNumber
                                )
                            }
                        )
                    }

                    item(key = "bottom_nav_spacer") {
                        Spacer(modifier = Modifier.navigationBarsPadding().height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicTestSegmentedTabs(
    selectedTab: Int,
    isBengali: Boolean,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else PrimaryIndigo.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TopicTestTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab.index
                val tabColor = when (tab) {
                    TopicTestTab.MOCK -> PrimaryIndigo
                    TopicTestTab.SPEED -> SpeedAmber
                    TopicTestTab.BOSS -> BossPurple
                }
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) tabColor else Color.Transparent,
                    animationSpec = tween(180),
                    label = "tab_bg_${tab.index}"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "tab_fg_${tab.index}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .clickable { onSelectTab(tab.index) }
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                        .testTag("topic_test_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBengali) tab.labelBn else tab.labelEn,
                            style = AppDesign.Text.CaptionBold.copy(
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicTestModeHeroCard(
    tab: TopicTestTab,
    accentColor: Color,
    totalTests: Int,
    completedTests: Int,
    bestScore: Int,
    isBengali: Boolean,
    onQuickStart: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val gradientStart = if (isDark) lerp(MaterialTheme.colorScheme.surface, accentColor, 0.24f)
    else lerp(Color.White, accentColor, 0.08f)
    val gradientEnd = MaterialTheme.colorScheme.surface

    val heroTitle = when (tab) {
        TopicTestTab.MOCK -> if (isBengali) "পূর্ণাঙ্গ মক টেস্ট" else "Full Mock Tests"
        TopicTestTab.SPEED -> if (isBengali) "স্পিড টেস্ট চ্যালেঞ্জ" else "Speed Test Challenge"
        TopicTestTab.BOSS -> if (isBengali) "টপিক বস ব্যাটল" else "Topic Boss Battles"
    }
    val heroDesc = when (tab) {
        TopicTestTab.MOCK -> if (isBengali) {
            "পরীক্ষার মতো সময়বদ্ধ পরিবেশে টপিক ভিত্তিক পূর্ণাঙ্গ প্রস্তুতি যাচাই করুন।"
        } else {
            "Test your complete topic readiness in a timed exam environment."
        }
        TopicTestTab.SPEED -> if (isBengali) {
            "প্রতিটি প্রশ্নে দ্রুত উত্তর দিয়ে সময় ব্যবস্থাপনা ও স্পিড বাড়ান।"
        } else {
            "Sharpen speed and reflexes with rapid-fire timed challenges."
        }
        TopicTestTab.BOSS -> if (isBengali) {
            "চূড়ান্ত দক্ষতা যাচাইয়ের বস চ্যালেঞ্জ জিতে অতিরিক্ত কয়েন ও ব্যাজ অর্জন করুন।"
        } else {
            "Conquer boss stages to prove mastery and earn bonus rewards."
        }
    }
    val ctaText = when (tab) {
        TopicTestTab.MOCK -> if (isBengali) "দ্রুত মক টেস্ট শুরু করুন" else "Quick Start Mock Test"
        TopicTestTab.SPEED -> if (isBengali) "দ্রুত স্পিড টেস্ট শুরু করুন" else "Quick Start Speed Test"
        TopicTestTab.BOSS -> if (isBengali) "বস ব্যাটল শুরু করুন" else "Start Boss Battle"
    }
    val heroArtworkRes = when (tab) {
        TopicTestTab.MOCK -> R.drawable.img_tool_exam
        TopicTestTab.SPEED -> R.drawable.img_tool_trophy
        TopicTestTab.BOSS -> R.drawable.img_tool_battle
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (isDark) 0.35f else 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 1.dp else 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(gradientStart, gradientEnd)))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(id = heroArtworkRes),
                        contentDescription = heroTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = heroTitle,
                        style = AppDesign.Text.Title.copy(fontSize = 17.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = heroDesc,
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = if (isDark) 0.20f else 0.10f)
                ) {
                    Text(
                        text = if (isBengali) {
                            "সম্পন্ন: ${completedTests.toBengaliDigits()}/${totalTests.toBengaliDigits()}"
                        } else {
                            "Done: $completedTests/$totalTests"
                        },
                        style = AppDesign.Text.CaptionBold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                if (bestScore >= 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CorrectGreen.copy(alpha = if (isDark) 0.20f else 0.11f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = CorrectGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isBengali) "সেরা: ${bestScore.toBengaliDigits()}%" else "Best: $bestScore%",
                                style = AppDesign.Text.CaptionBold,
                                color = CorrectGreen
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onQuickStart,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("topic_test_quick_start_${tab.name.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ctaText,
                    style = AppDesign.Text.BodyBold
                )
            }
        }
    }
}

@Composable
private fun TopicTestCardRow(
    item: TopicTestListItem,
    tab: TopicTestTab,
    accentColor: Color,
    isBengali: Boolean,
    onStart: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val isPassed = item.scorePercent >= item.passThreshold
    val isAttempted = item.scorePercent >= 0

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (item.isMegaMix) 1.5.dp else 1.dp,
            color = when {
                isPassed -> CorrectGreen.copy(alpha = 0.4f)
                item.isMegaMix -> accentColor.copy(alpha = 0.45f)
                else -> AppDesign.Colors.cardBorder()
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 1.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onStart)
            .testTag("topic_test_item_${tab.name.lowercase()}_${item.setNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Set Number / Status Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isPassed -> CorrectGreen.copy(alpha = 0.14f)
                            item.isMegaMix -> accentColor
                            else -> accentColor.copy(alpha = if (isDark) 0.22f else 0.10f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            isPassed -> CorrectGreen.copy(alpha = 0.35f)
                            item.isMegaMix -> accentColor
                            else -> accentColor.copy(alpha = 0.22f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isPassed) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = if (isBengali) "সম্পন্ন" else "Completed",
                        tint = CorrectGreen,
                        modifier = Modifier.size(22.dp)
                    )
                } else if (item.isMegaMix) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (isBengali) item.setNumber.toBengaliDigits() else "${item.setNumber}",
                        style = AppDesign.Text.BodyBold,
                        color = accentColor
                    )
                }
            }

            // Title, Subtitle & Meta Pills
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.title,
                    style = AppDesign.Text.BodyBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = AppDesign.Text.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isBengali) "${item.questionCount.toBengaliDigits()} প্রশ্ন" else "${item.questionCount} Qs",
                            style = AppDesign.Text.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = item.durationLabel,
                            style = AppDesign.Text.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isAttempted) {
                        val scoreColor = if (isPassed) CorrectGreen else TertiaryAmber
                        Surface(
                            shape = CircleShape,
                            color = scoreColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (isBengali) "${item.scorePercent.toBengaliDigits()}%" else "${item.scorePercent}%",
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                color = scoreColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Action Pill Button
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isPassed) CorrectGreen.copy(alpha = 0.12f) else accentColor,
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onStart)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isAttempted) Icons.Filled.Refresh else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (isPassed) CorrectGreen else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isAttempted) {
                            if (isBengali) "আবার" else "Retry"
                        } else {
                            if (isBengali) "শুরু" else "Start"
                        },
                        style = AppDesign.Text.CaptionBold,
                        color = if (isPassed) CorrectGreen else Color.White
                    )
                }
            }
        }
    }
}
