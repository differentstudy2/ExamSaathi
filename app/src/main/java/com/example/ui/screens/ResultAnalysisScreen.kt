package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import com.example.util.AdMobManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AdBannerCard
import com.example.ui.components.AdRewardType
import com.example.ui.components.ConfettiAnimationOverlay
import com.example.ui.components.InterstitialAdDialog
import com.example.ui.components.RewardedAdDialog
import com.example.ui.theme.*

private enum class QuestionFilter {
    ALL,
    CORRECT,
    INCORRECT
}

private fun Int.fmtResultNum(isBengali: Boolean): String =
    if (isBengali) this.toBengaliDigits() else this.toString()

@Composable
fun ResultAnalysisScreen(
    result: AssessmentResult,
    isBengali: Boolean,
    onRetryWeakArea: () -> Unit,
    onReturnHome: () -> Unit,
    onDoubleReward: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onReturnHome)

    val isPassed = result.accuracyPercentage >= 50
    var selectedFilter by remember { mutableStateOf(QuestionFilter.ALL) }
    var expandedQuestionIndices by remember { mutableStateOf(setOf<Int>()) }
    var isDoubleClaimed by remember { mutableStateOf(false) }
    var showRewardedAd by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var headerVisible by remember { mutableStateOf(true) }
    val headerNestedScrollConnection = remember {
        object : NestedScrollConnection {
            private var accumulatedScroll = 0f
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                accumulatedScroll = if ((accumulatedScroll >= 0f && delta > 0f) || (accumulatedScroll <= 0f && delta < 0f)) {
                    accumulatedScroll + delta
                } else delta
                if (accumulatedScroll <= -24f && headerVisible) headerVisible = false
                if (accumulatedScroll <= -24f) accumulatedScroll = 0f
                if (accumulatedScroll >= 24f && !headerVisible) headerVisible = true
                if (accumulatedScroll >= 24f) accumulatedScroll = 0f
                return Offset.Zero
            }
            override suspend fun onPostFling(
                consumed: androidx.compose.ui.unit.Velocity,
                available: androidx.compose.ui.unit.Velocity
            ): androidx.compose.ui.unit.Velocity {
                val flingVelocity = consumed + available
                if (flingVelocity.y != 0f) headerVisible = flingVelocity.y > 0f
                accumulatedScroll = 0f
                return super.onPostFling(consumed, available)
            }
        }
    }
    val scope = rememberCoroutineScope()
    var showFallbackInterstitial by remember { mutableStateOf(false) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val activity = context as? Activity
        if (activity != null) {
            var attempts = 0
            while (attempts < 6 && !AdMobManager.hasInterstitialAd()) {
                delay(300L)
                attempts++
            }
            val shown = AdMobManager.showInterstitialAd(activity) {}
            if (!shown) {
                showFallbackInterstitial = true
            }
        }
    }

    val avgTimePerQ = if (result.totalQuestions > 0) {
        result.timeSpentSeconds / result.totalQuestions
    } else 0

    val minutes = result.timeSpentSeconds / 60
    val seconds = result.timeSpentSeconds % 60
    val formattedTotalTimeRaw = String.format("%02d:%02d", minutes, seconds)
    val formattedTotalTime = if (isBengali) formattedTotalTimeRaw.toBengaliDigits() else formattedTotalTimeRaw

    val filteredAnswerIndices = remember(selectedFilter, result.answers) {
        result.answers.mapIndexedNotNull { index, ans ->
            when (selectedFilter) {
                QuestionFilter.ALL -> index
                QuestionFilter.CORRECT -> if (ans.isCorrect) index else null
                QuestionFilter.INCORRECT -> if (!ans.isCorrect) index else null
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(headerNestedScrollConnection),
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                Surface(
                    modifier = Modifier
                        .animateContentSize()
                        .then(if (headerVisible) Modifier else Modifier.height(0.dp)),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onReturnHome,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("result_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isBengali) "ফিরে যান" else "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBengali) "ফলাফল বিশ্লেষণ" else "Result Analysis",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = result.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            TextButton(
                                onClick = {
                                    scope.launch {
                                        listState.animateScrollToItem(
                                            index = (listState.layoutInfo.totalItemsCount - filteredAnswerIndices.size - 2).coerceAtLeast(0)
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("review_answers_btn")
                            ) {
                                Text(
                                    text = if (isBengali) "উত্তর দেখুন" else "Review",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (result.incorrectCount > 0) {
                                OutlinedButton(
                                    onClick = onRetryWeakArea,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WrongRed),
                                    border = BorderStroke(1.2.dp, WrongRed.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("retry_mistakes_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Replay,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBengali) {
                                            "ভুল সংশোধন (${result.incorrectCount.toBengaliDigits()})"
                                        } else {
                                            "Retry (${result.incorrectCount})"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Button(
                                onClick = onReturnHome,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("result_home_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBengali) "হোমে ফিরে যান" else "Back Home",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .testTag("result_analysis_screen"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Hero Score & Performance Summary Card
                    item {
                        ScoreSummaryHeroCard(
                            result = result,
                            formattedTotalTime = formattedTotalTime,
                            avgTimePerQ = avgTimePerQ,
                            isBengali = isBengali
                        )
                    }

                    // 1.1 Rewarded Ad: 2X Bonus Points Card (clean theme-aware surface)
                    item {
                        val bonusAccent = if (isDoubleClaimed) CorrectGreen else Color(0xFFD97706)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isDoubleClaimed) CorrectGreen.copy(alpha = 0.1f) else ExamGold.copy(alpha = 0.13f),
                            border = BorderStroke(1.dp, bonusAccent.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rewarded_2x_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(bonusAccent.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isDoubleClaimed) Icons.Default.CheckCircle else Icons.Default.Stars,
                                            contentDescription = null,
                                            tint = bonusAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isDoubleClaimed) {
                                                if (isBengali) "দ্বিগুণ বোনাস যোগ হয়েছে!" else "2X Bonus Activated!"
                                            } else {
                                                if (isBengali) "অর্জিত পয়েন্ট দ্বিগুণ করুন" else "Double Your Earned Points"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isDoubleClaimed) {
                                                if (isBengali) "+${result.xpEarned.toBengaliDigits()} অতিরিক্ত পয়েন্ট ও কয়েন যোগ হয়েছে"
                                                else "+${result.xpEarned} bonus XP & coins added"
                                            } else {
                                                if (isBengali) "ছোট বিজ্ঞাপন দেখে +${result.xpEarned.toBengaliDigits()} অতিরিক্ত পয়েন্ট জিতুন"
                                                else "Watch a short ad to earn +${result.xpEarned} bonus XP"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (!isDoubleClaimed) {
                                    Button(
                                        onClick = { showRewardedAd = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFD97706),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("watch_2x_ad_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isBengali) "বিজ্ঞাপন দেখে দ্বিগুণ পয়েন্ট নিন" else "Watch Ad for 2X Points",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 1.2 Sponsored Native Banner
                    item {
                        AdBannerCard(isBengali = isBengali)
                    }

                    // 2. Level Up Banner
                    if (result.levelUp) {
                        item {
                            LevelUpCard(result = result, isBengali = isBengali)
                        }
                    }

                    // 2.1 Newly Unlocked Badges Banner
                    if (result.newlyUnlockedBadges.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ExamGold.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, ExamGold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MilitaryTech,
                                            contentDescription = null,
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = if (isBengali) "নতুন পদক অর্জিত হয়েছে!" else "New Badges Unlocked!",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    result.newlyUnlockedBadges.forEach { badge ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, ExamGold.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(ExamGold.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.EmojiEvents,
                                                        contentDescription = null,
                                                        tint = Color(0xFFB45309),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = badge.name,
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = badge.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }

                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = ExamGold.copy(alpha = 0.18f)
                                                ) {
                                                    Text(
                                                        text = if (isBengali) "+${badge.xpReward.toBengaliDigits()} পয়েন্ট" else "+${badge.xpReward} XP",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color(0xFFB45309),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Category-Wise Performance Analysis Section
                    if (result.categoryBreakdowns.isNotEmpty()) {
                        item {
                            SectionTitle(
                                title = if (isBengali) "বিষয় ও অধ্যায়ভিত্তিক বিশ্লেষণ" else "Topic Breakdown",
                                subtitle = if (isBengali) "প্রতিটি বিভাগে অর্জিত স্কোর ও দক্ষতার মূল্যায়ন" else "Accuracy across each section",
                                icon = Icons.Default.Category
                            )
                        }

                        itemsIndexed(result.categoryBreakdowns) { _, cat ->
                            CategoryPerformanceCard(
                                category = cat,
                                isBengali = isBengali
                            )
                        }
                    }

                    // 4. Difficulty Level Performance Matrix
                    if (result.difficultyBreakdowns.isNotEmpty()) {
                        item {
                            DifficultyBreakdownSection(
                                difficulties = result.difficultyBreakdowns,
                                isBengali = isBengali
                            )
                        }
                    }

                    // 5. Weak Area Recommendations Callout
                    if (result.incorrectCount > 0) {
                        item {
                            WeakAreaRecommendationCard(
                                result = result,
                                isBengali = isBengali,
                                onRetryWeakArea = onRetryWeakArea
                            )
                        }
                    }

                    // 6. Detailed Question-by-Question Solution Section Header & Filter Tabs
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionTitle(
                                title = if (isBengali) "প্রশ্ন ও সমাধান বিশ্লেষণ" else "Question Review",
                                subtitle = if (isBengali) "যেকোনো প্রশ্নে ট্যাপ করে নির্ভুল সমাধান ও ব্যাখ্যা দেখুন" else "Tap any question to view explanation",
                                icon = Icons.Default.Quiz
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedFilter == QuestionFilter.ALL,
                                    onClick = { selectedFilter = QuestionFilter.ALL },
                                    label = {
                                        Text(
                                            text = if (isBengali) "সব (${result.totalQuestions.toBengaliDigits()})" else "All (${result.totalQuestions})",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    },
                                    modifier = Modifier.testTag("filter_all_questions")
                                )

                                FilterChip(
                                    selected = selectedFilter == QuestionFilter.CORRECT,
                                    onClick = { selectedFilter = QuestionFilter.CORRECT },
                                    label = {
                                        Text(
                                            text = if (isBengali) "সঠিক (${result.correctCount.toBengaliDigits()})" else "Right (${result.correctCount})",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = CorrectGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("filter_correct_questions")
                                )

                                FilterChip(
                                    selected = selectedFilter == QuestionFilter.INCORRECT,
                                    onClick = { selectedFilter = QuestionFilter.INCORRECT },
                                    label = {
                                        Text(
                                            text = if (isBengali) "ভুল (${result.incorrectCount.toBengaliDigits()})" else "Wrong (${result.incorrectCount})",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = WrongRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("filter_incorrect_questions")
                                )
                            }
                        }
                    }

                    // 7. Question Cards Review List
                    if (filteredAnswerIndices.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isBengali) "এই ফিল্টারে কোনো প্রশ্ন নেই" else "No questions match this filter",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(filteredAnswerIndices) { _, originalIndex ->
                            val ans = result.answers.getOrNull(originalIndex)
                            val question = result.questions.getOrNull(originalIndex)
                            val isExpanded = expandedQuestionIndices.contains(originalIndex)

                            if (ans != null) {
                                DetailedQuestionSolutionCard(
                                    questionNumber = originalIndex + 1,
                                    answer = ans,
                                    question = question,
                                    isBengali = isBengali,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        expandedQuestionIndices = if (isExpanded) {
                                            expandedQuestionIndices - originalIndex
                                        } else {
                                            expandedQuestionIndices + originalIndex
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Confetti celebration overlay for passing
        ConfettiAnimationOverlay(
            visible = isPassed
        )

        if (showRewardedAd) {
            RewardedAdDialog(
                rewardType = AdRewardType.DOUBLE_XP,
                isBengali = isBengali,
                onRewardEarned = {
                    isDoubleClaimed = true
                    onDoubleReward?.invoke()
                },
                onDismiss = { showRewardedAd = false }
            )
        }

        if (showFallbackInterstitial) {
            InterstitialAdDialog(
                isBengali = isBengali,
                onDismiss = { showFallbackInterstitial = false }
            )
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Sub-Components
// -------------------------------------------------------------------------------------------------

@Composable
private fun ScoreSummaryHeroCard(
    result: AssessmentResult,
    formattedTotalTime: String,
    avgTimePerQ: Int,
    isBengali: Boolean
) {
    val isPassed = result.accuracyPercentage >= 50
    val gradeText = if (isBengali) {
        when {
            result.accuracyPercentage >= 90 -> "অসামান্য কৃতিত্ব • শীর্ষ মান"
            result.accuracyPercentage >= 75 -> "চমৎকার পারফরম্যান্স"
            result.accuracyPercentage >= 60 -> "ভালো ফলাফল"
            result.accuracyPercentage >= 40 -> "উন্নতির সুযোগ আছে"
            else -> "আরও অনুশীলন প্রয়োজন"
        }
    } else {
        when {
            result.accuracyPercentage >= 90 -> "Outstanding • Grade A+"
            result.accuracyPercentage >= 75 -> "Great Performance • Grade A"
            result.accuracyPercentage >= 60 -> "Good Result • Grade B"
            result.accuracyPercentage >= 40 -> "Room to Improve • Grade C"
            else -> "Needs Practice • Grade D"
        }
    }

    val isDark = MaterialTheme.colorScheme.background.red < 0.45f
    val skippedCount = (result.totalQuestions - result.correctCount - result.incorrectCount).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("score_summary_hero_card")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isPassed) CorrectGreen.copy(alpha = 0.14f) else WrongRed.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, if (isPassed) CorrectGreen.copy(alpha = 0.4f) else WrongRed.copy(alpha = 0.4f))
            ) {
                Text(
                    text = gradeText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isPassed) CorrectGreen else WrongRed,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${result.totalScore.fmtResultNum(isBengali)} / ${result.maxScore.fmtResultNum(isBengali)}",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBengali) "অর্জিত মোট নম্বর" else "Total Marks Scored",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBox(
                    title = if (isBengali) "সঠিকতা" else "Accuracy",
                    value = "${result.accuracyPercentage.fmtResultNum(isBengali)}%",
                    valueColor = if (isPassed) CorrectGreen else WrongRed,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = if (isBengali) "সময়" else "Time",
                    value = formattedTotalTime,
                    subValue = if (isBengali) "${avgTimePerQ.toBengaliDigits()} সে./প্রশ্ন" else "${avgTimePerQ}s/Q",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = if (isBengali) "প্রশ্ন বণ্টন" else "Split",
                    value = "✓${result.correctCount.fmtResultNum(isBengali)}  ✗${result.incorrectCount.fmtResultNum(isBengali)}",
                    subValue = if (isBengali) "${skippedCount.toBengaliDigits()}টি বাদ" else "$skippedCount skipped",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = if (isBengali) "অর্জিত পয়েন্ট" else "Earned XP",
                    value = "+${result.xpEarned.fmtResultNum(isBengali)}",
                    valueColor = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    subValue: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor,
            maxLines = 1
        )
        if (subValue != null) {
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryPerformanceCard(
    category: CategoryPerformance,
    isBengali: Boolean
) {
    val statusColor = when (category.status) {
        PerformanceStatus.STRONG -> CorrectGreen
        PerformanceStatus.MODERATE -> Color(0xFFD97706)
        PerformanceStatus.WEAK -> WrongRed
    }

    val statusBadge = when (category.status) {
        PerformanceStatus.STRONG -> if (isBengali) "সবল ক্ষেত্র" else "Strong"
        PerformanceStatus.MODERATE -> if (isBengali) "সন্তোষজনক" else "Moderate"
        PerformanceStatus.WEAK -> if (isBengali) "পুনরাবৃত্তি প্রয়োজন" else "Needs Review"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = category.categoryName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = statusBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { (category.accuracyPercentage / 100f).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isBengali) {
                            "${category.correctCount.toBengaliDigits()}/${category.totalQuestions.toBengaliDigits()} প্রশ্ন সঠিক"
                        } else {
                            "${category.correctCount}/${category.totalQuestions} Correct"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = if (isBengali) {
                            "স্কোর: ${category.scoredMarks.toBengaliDigits()}/${category.totalMarks.toBengaliDigits()} (${category.accuracyPercentage.toBengaliDigits()}%)"
                        } else {
                            "Score: ${category.scoredMarks}/${category.totalMarks} (${category.accuracyPercentage}%)"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }
            }
        }
    }
}

@Composable
private fun DifficultyBreakdownSection(
    difficulties: List<DifficultyPerformance>,
    isBengali: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isBengali) "কঠিনতার স্তর অনুযায়ী ফলাফল" else "Performance by Difficulty",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                difficulties.forEach { diff ->
                    val diffLabel = when (diff.difficulty) {
                        Difficulty.EASY -> if (isBengali) "সহজ" else "Easy"
                        Difficulty.MEDIUM -> if (isBengali) "মাঝারি" else "Medium"
                        Difficulty.HARD -> if (isBengali) "কঠিন" else "Hard"
                    }

                    val diffColor = when (diff.difficulty) {
                        Difficulty.EASY -> CorrectGreen
                        Difficulty.MEDIUM -> Color(0xFFD97706)
                        Difficulty.HARD -> WrongRed
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, diffColor.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = diffLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = diffColor
                            )
                            Text(
                                text = "${diff.accuracyPercentage.fmtResultNum(isBengali)}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBengali) {
                                    "${diff.correctCount.toBengaliDigits()}/${diff.totalQuestions.toBengaliDigits()}টি প্রশ্ন"
                                } else {
                                    "${diff.correctCount}/${diff.totalQuestions} Q"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeakAreaRecommendationCard(
    result: AssessmentResult,
    isBengali: Boolean,
    onRetryWeakArea: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WrongRed.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onRetryWeakArea)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(WrongRed.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = WrongRed,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBengali) "স্মার্ট প্রস্তুতি পরামর্শ" else "Smart Study Recommendation",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isBengali) {
                        "আপনার ${result.incorrectCount.toBengaliDigits()}টি প্রশ্নের উত্তর সঠিক হয়নি। ভুল সংশোধন সেশন করে এখনই ধারণা পরিষ্কার করে নিন।"
                    } else {
                        "You missed ${result.incorrectCount} questions. Quick revision helps retain concepts much faster."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DetailedQuestionSolutionCard(
    questionNumber: Int,
    answer: UserAnswer,
    question: QuestionItem?,
    isBengali: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val isCorrect = answer.isCorrect
    val statusColor = if (isCorrect) CorrectGreen else WrongRed
    val optionLabels = if (isBengali) listOf("ক", "খ", "গ", "ঘ") else listOf("A", "B", "C", "D")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggleExpand() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isBengali) "প্রশ্ন ${questionNumber.toBengaliDigits()}" else "Question $questionNumber",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = if (isBengali) "${answer.timeSpentSeconds.toBengaliDigits()} সে." else "${answer.timeSpentSeconds}s",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isBengali) "বিস্তারিত" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (question != null) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    if (question != null) {
                        question.options.forEachIndexed { optIdx, optText ->
                            val isSelectedByUser = answer.selectedOptionIndex == optIdx
                            val isOptionCorrect = question.correctOptionIndex == optIdx

                            val optBgColor = when {
                                isOptionCorrect -> CorrectGreen.copy(alpha = 0.12f)
                                isSelectedByUser && !isCorrect -> WrongRed.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            }

                            val optBorderColor = when {
                                isOptionCorrect -> CorrectGreen
                                isSelectedByUser && !isCorrect -> WrongRed
                                else -> Color.Transparent
                            }

                            val optPrefix = optionLabels.getOrElse(optIdx) { (optIdx + 1).fmtResultNum(isBengali) }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = optBgColor,
                                border = if (optBorderColor != Color.Transparent) BorderStroke(1.dp, optBorderColor) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$optPrefix.",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isOptionCorrect) CorrectGreen else if (isSelectedByUser) WrongRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isOptionCorrect) {
                                        Text(
                                            text = if (isBengali) "সঠিক উত্তর" else "Correct",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CorrectGreen
                                        )
                                    } else if (isSelectedByUser) {
                                        Text(
                                            text = if (isBengali) "আপনার উত্তর" else "Your Answer",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = WrongRed
                                        )
                                    }
                                }
                            }
                        }

                        if (question.explanation.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PrimaryIndigo.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = PrimaryIndigo,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isBengali) "ব্যাখ্যা ও সমাধান" else "Explanation",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PrimaryIndigo
                                        )
                                    }
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelUpCard(
    result: AssessmentResult,
    isBengali: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ExamGold.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(ExamGold.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Upgrade,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isBengali) {
                        "নতুন ধাপে উন্নীত! লেভেল ${result.currentLevel.toBengaliDigits()}"
                    } else {
                        "Level Up! Reached Level ${result.currentLevel}"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBengali) "নতুন র‍্যাঙ্ক ব্যাজ ও বোনাস আনলক হয়েছে!" else "New rank badge & bonus unlocked!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryIndigo,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
