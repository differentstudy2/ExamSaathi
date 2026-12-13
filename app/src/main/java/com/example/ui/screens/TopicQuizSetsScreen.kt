package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentMode
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppProgressBar
import com.example.ui.theme.ScrollAwareHeaderVisibility
import com.example.ui.theme.TertiaryAmber
import com.example.ui.theme.rememberScrollAwareHeaderState
import com.example.ui.viewmodel.DeshExamViewModel

private enum class QuizSetFilter {
    ALL,
    PENDING,
    PASSED
}

@Composable
fun TopicQuizSetsScreen(
    targetId: String,
    title: String,
    initialQuestionCount: Int = 0,
    isChapter: Boolean = false,
    isBengali: Boolean = true,
    viewModel: DeshExamViewModel,
    onBack: () -> Unit,
    onStartPractice: (mode: AssessmentMode, targetId: String, title: String, setNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val headerState = rememberScrollAwareHeaderState()
    val snackbarHostState = remember { SnackbarHostState() }
    val testScoresVersion by viewModel.testScoresVersion.collectAsStateWithLifecycle()

    var totalQuestions by remember(targetId, initialQuestionCount) {
        mutableIntStateOf(initialQuestionCount.coerceAtLeast(0))
    }
    var selectedFilter by remember(targetId) { mutableStateOf(QuizSetFilter.ALL) }

    LaunchedEffect(targetId, isChapter) {
        val count = if (isChapter) {
            viewModel.getChapterQuestionCount(targetId)
        } else {
            viewModel.getTopicQuestionCount(targetId)
        }
        if (count > 0) {
            totalQuestions = count
        }
    }

    val chunkSize = 15
    val safeQuestionTotal = if (totalQuestions > 0) totalQuestions else 60
    val baseSets = (safeQuestionTotal / chunkSize).coerceIn(2, 10)
    val extraSets = remember(targetId, testScoresVersion) {
        viewModel.getTopicExtraSets(targetId)
    }
    val totalSets = baseSets + extraSets

    val setScores = remember(targetId, totalSets, testScoresVersion) {
        (1..totalSets).associateWith { setIdx ->
            viewModel.getTopicSetScore(targetId, setIdx)
        }
    }

    val lastSetPassed = (setScores[totalSets] ?: -1) >= 60
    LaunchedEffect(lastSetPassed, totalSets) {
        if (lastSetPassed && totalSets > 0) {
            viewModel.generateNewDynamicSet(targetId)
        }
    }

    val setIndices = remember(totalSets) { (1..totalSets).toList() }
    val passedCount = remember(setScores) { setScores.values.count { it >= 60 } }
    val attemptedScores = remember(setScores) { setScores.values.filter { it >= 0 } }
    val bestScore = remember(attemptedScores) { attemptedScores.maxOrNull() ?: -1 }
    val recommendedSet = remember(setIndices, setScores) {
        setIndices.firstOrNull { (setScores[it] ?: -1) < 60 } ?: 1
    }
    val progressFraction = remember(passedCount, totalSets) {
        if (totalSets > 0) passedCount.toFloat() / totalSets.toFloat() else 0f
    }

    val filteredSetIndices = remember(setIndices, setScores, selectedFilter) {
        when (selectedFilter) {
            QuizSetFilter.ALL -> setIndices
            QuizSetFilter.PENDING -> setIndices.filter { (setScores[it] ?: -1) < 60 }
            QuizSetFilter.PASSED -> setIndices.filter { (setScores[it] ?: -1) >= 60 }
        }
    }

    val displayTitle = title.ifBlank { if (isBengali) "অনুশীলন কুইজ" else "Practice Quiz" }
    val totalSetQuestions = totalSets * chunkSize
    val headerSubtitle = remember(totalSets, totalSetQuestions, isBengali) {
        if (isBengali) {
            "কুইজ • ${totalSets.toBengaliDigits()}টি সেট • ${totalSetQuestions.toBengaliDigits()}টি প্রশ্ন"
        } else {
            "Quiz • $totalSets Sets • $totalSetQuestions Questions"
        }
    }

    val launchSet: (Int) -> Unit = { setIdx ->
        if (!isChapter) {
            TopicLearningStepCache.markCompleted(targetId, 3)
        }
        onStartPractice(
            AssessmentMode.PRACTICE,
            targetId,
            if (isBengali) "$displayTitle - সেট ${setIdx.toBengaliDigits()}" else "$displayTitle - Set $setIdx",
            setIdx
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ScrollAwareHeaderVisibility(
                visible = headerState.isVisible,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = AppDesign.Elevation.None,
                    shadowElevation = AppDesign.Elevation.None,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_quiz_header")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(AppDesign.Spacing.MinTouchTarget)
                                    .testTag("topic_quiz_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = displayTitle,
                                    style = AppDesign.Text.Title,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = headerSubtitle,
                                    style = AppDesign.Text.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            val allDone = passedCount >= totalSets && totalSets > 0
                            Surface(
                                shape = CircleShape,
                                color = if (allDone) {
                                    AppDesign.Colors.CompletedGreen.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "${passedCount.toBengaliDigits()}/${totalSets.toBengaliDigits()}"
                                    } else {
                                        "$passedCount/$totalSets"
                                    },
                                    style = AppDesign.Text.CaptionBold,
                                    color = if (allDone) AppDesign.Colors.CompletedGreen else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(headerState.nestedScrollConnection)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 10.dp,
                    bottom = 22.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Compact overview & 1-tap quick launch strip
                item(key = "quiz_sets_overview") {
                    QuizSetsOverviewCard(
                        passedCount = passedCount,
                        totalSets = totalSets,
                        bestScore = bestScore,
                        chunkSize = chunkSize,
                        progressFraction = progressFraction,
                        recommendedSet = recommendedSet,
                        isBengali = isBengali,
                        onQuickStart = { launchSet(recommendedSet) }
                    )
                }

                // Compact filter chips only when there are 4+ sets to scan
                if (totalSets >= 4) {
                    item(key = "quiz_sets_filters") {
                        val pendingCount = (totalSets - passedCount).coerceAtLeast(0)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedFilter == QuizSetFilter.ALL,
                                    onClick = { selectedFilter = QuizSetFilter.ALL },
                                    label = {
                                        Text(
                                            text = if (isBengali) "সব (${totalSets.toBengaliDigits()})" else "All ($totalSets)",
                                            style = AppDesign.Text.CaptionBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("quiz_filter_all")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedFilter == QuizSetFilter.PENDING,
                                    onClick = { selectedFilter = QuizSetFilter.PENDING },
                                    label = {
                                        Text(
                                            text = if (isBengali) "বাকি (${pendingCount.toBengaliDigits()})" else "To Do ($pendingCount)",
                                            style = AppDesign.Text.CaptionBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("quiz_filter_pending")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedFilter == QuizSetFilter.PASSED,
                                    onClick = { selectedFilter = QuizSetFilter.PASSED },
                                    label = {
                                        Text(
                                            text = if (isBengali) "পাস (${passedCount.toBengaliDigits()})" else "Passed ($passedCount)",
                                            style = AppDesign.Text.CaptionBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AppDesign.Colors.CompletedGreen,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("quiz_filter_passed")
                                )
                            }
                        }
                    }
                }

                // Compact empty state when a filter has no matches
                if (filteredSetIndices.isEmpty()) {
                    item(key = "quiz_sets_filter_empty") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (selectedFilter == QuizSetFilter.PASSED) {
                                    if (isBengali) "এখনো কোনো সেটে পাস হয়নি। যেকোনো সেট দিয়ে অনুশীলন শুরু করুন।"
                                    else "No passed sets yet. Tap any set to start practicing."
                                } else {
                                    if (isBengali) "সব সেট সম্পূর্ণ হয়েছে!" else "All sets are completed!"
                                },
                                style = AppDesign.Text.Body,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredSetIndices, key = { setIdx -> "quiz_set_$setIdx" }) { setIdx ->
                        val scorePercent = setScores[setIdx] ?: -1
                        val isPassed = scorePercent >= 60
                        val isRecommended = setIdx == recommendedSet && !isPassed
                        val isExtraSet = setIdx > baseSets

                        QuizSetCard(
                            setNumber = setIdx,
                            questionCount = chunkSize,
                            durationMinutes = chunkSize,
                            scorePercent = scorePercent,
                            isUnlocked = true,
                            isPassed = isPassed,
                            isRecommended = isRecommended,
                            isExtraSet = isExtraSet,
                            isBengali = isBengali,
                            onClick = { launchSet(setIdx) },
                            modifier = Modifier.testTag("quiz_set_card_$setIdx")
                        )
                    }
                }

                // Compact option to generate an extra practice set when all current sets are passed
                if (passedCount >= totalSets && totalSets > 0) {
                    item(key = "quiz_add_extra_set") {
                        OutlinedButton(
                            onClick = { viewModel.generateNewDynamicSet(targetId) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = AppDesign.Spacing.MinTouchTarget)
                                .testTag("quiz_add_extra_set_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBengali) "আরও একটি নতুন অনুশীলন সেট যোগ করুন" else "Add Another Practice Set",
                                style = AppDesign.Text.BodyBold
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(4.dp)) }
            }
        }
    }
}

@Composable
private fun QuizSetsOverviewCard(
    passedCount: Int,
    totalSets: Int,
    bestScore: Int,
    chunkSize: Int,
    progressFraction: Float,
    recommendedSet: Int,
    isBengali: Boolean,
    onQuickStart: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_sets_overview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (isBengali) {
                            "সম্পন্ন ${passedCount.toBengaliDigits()}/${totalSets.toBengaliDigits()} সেট"
                        } else {
                            "Completed $passedCount/$totalSets Sets"
                        },
                        style = AppDesign.Text.BodyBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = if (bestScore >= 0) {
                            if (isBengali) "সর্বোচ্চ স্কোর ${bestScore.toBengaliDigits()}% • পাস ৬০%"
                            else "Best Score $bestScore% • Pass 60%"
                        } else {
                            if (isBengali) "সব সেট উন্মুক্ত • পাস মার্ক ৬০%"
                            else "All sets open • Pass mark 60%"
                        },
                        style = AppDesign.Text.Caption,
                        color = if (bestScore >= 60) AppDesign.Colors.CompletedGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onQuickStart)
                        .testTag("quiz_sets_quick_start_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isBengali) {
                                "সেট ${recommendedSet.toBengaliDigits()}"
                            } else {
                                "Set $recommendedSet"
                            },
                            style = AppDesign.Text.CaptionBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }

            AppProgressBar(progress = progressFraction)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactMetaItem(
                    icon = Icons.Outlined.Quiz,
                    text = if (isBengali) "${chunkSize.toBengaliDigits()} প্রশ্ন/সেট" else "$chunkSize Qs/set"
                )
                CompactMetaItem(
                    icon = Icons.Outlined.Schedule,
                    text = if (isBengali) "${chunkSize.toBengaliDigits()} মিনিট" else "$chunkSize min"
                )
                if (bestScore >= 60) {
                    CompactMetaItem(
                        icon = Icons.Outlined.WorkspacePremium,
                        text = if (isBengali) "সেরা ${bestScore.toBengaliDigits()}%" else "Best $bestScore%",
                        tint = AppDesign.Colors.CompletedGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactMetaItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = AppDesign.Text.Caption,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
internal fun QuizSetCard(
    setNumber: Int,
    questionCount: Int,
    durationMinutes: Int,
    scorePercent: Int,
    isUnlocked: Boolean = true,
    isPassed: Boolean,
    isRecommended: Boolean = false,
    isExtraSet: Boolean = false,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val hasAttempt = scorePercent >= 0
    val isRetry = hasAttempt && !isPassed

    val correctCount = remember(scorePercent, questionCount) {
        if (scorePercent >= 0) ((scorePercent * questionCount) + 50) / 100 else 0
    }

    val titleText = if (isBengali) {
        "সেট ${setNumber.toBengaliDigits()} — অনুশীলন কুইজ"
    } else {
        "Set $setNumber — Practice Quiz"
    }

    val subtitleText = when {
        isPassed -> if (isBengali) {
            "সঠিক ${correctCount.toBengaliDigits()}/${questionCount.toBengaliDigits()} (${scorePercent.toBengaliDigits()}%) • পুনরায় অনুশীলন"
        } else {
            "Score $correctCount/$questionCount ($scorePercent%) • Replay"
        }
        isRetry -> if (isBengali) {
            "সঠিক ${correctCount.toBengaliDigits()}/${questionCount.toBengaliDigits()} (${scorePercent.toBengaliDigits()}%) • আবার চেষ্টা"
        } else {
            "Score $correctCount/$questionCount ($scorePercent%) • Retry"
        }
        else -> if (isBengali) {
            "${questionCount.toBengaliDigits()}টি প্রশ্ন • ${durationMinutes.toBengaliDigits()} মিনিট"
        } else {
            "$questionCount Questions • $durationMinutes min"
        }
    }

    val subtitleColor = when {
        isPassed -> AppDesign.Colors.CompletedGreen
        isRetry -> TertiaryAmber
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val borderColor = when {
        isPassed -> AppDesign.Colors.CompletedGreen.copy(alpha = 0.45f)
        isRecommended -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val badgeContainerColor = when {
        isPassed -> AppDesign.Colors.CompletedGreen.copy(alpha = 0.14f)
        isRecommended -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeContentColor = when {
        isPassed -> AppDesign.Colors.CompletedGreen
        isRecommended -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isRecommended || isPassed) 1.25.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact rounded-square set badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeContainerColor),
                contentAlignment = Alignment.Center
            ) {
                if (isPassed) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = if (isBengali) "সম্পূর্ণ" else "Passed",
                        tint = badgeContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (isBengali) setNumber.toBengaliDigits() else "$setNumber",
                        style = AppDesign.Text.BodyBold,
                        color = badgeContentColor
                    )
                }
            }

            // Middle title + compact status metadata
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = titleText,
                        style = AppDesign.Text.BodyBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isExtraSet) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isBengali) "নতুন" else "Extra",
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Text(
                    text = subtitleText,
                    style = AppDesign.Text.Caption,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right-aligned compact action pill / pass indicator
            when {
                isPassed -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AppDesign.Colors.CompletedGreen.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = AppDesign.Colors.CompletedGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) "পাস" else "Pass",
                                style = AppDesign.Text.CaptionBold,
                                color = AppDesign.Colors.CompletedGreen,
                                maxLines = 1
                            )
                        }
                    }
                }
                isRetry -> {
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("quiz_set_start_$setNumber")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBengali) "আবার" else "Retry",
                            style = AppDesign.Text.CaptionBold,
                            maxLines = 1
                        )
                    }
                }
                else -> {
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecommended) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (isRecommended) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("quiz_set_start_$setNumber")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (isBengali) "শুরু" else "Start",
                            style = AppDesign.Text.CaptionBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
