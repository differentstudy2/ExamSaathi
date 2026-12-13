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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentMode
import com.example.data.model.TopicItem
import com.example.data.model.VideoLessonProvider
import com.example.data.model.toBengaliDigits
import com.example.ui.components.ConceptDetailDialog
import com.example.ui.components.VideoLessonPlayerDialog
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppItemState
import com.example.ui.theme.AppPrimaryButton
import com.example.ui.theme.AppSecondaryButton
import com.example.ui.theme.AppStateIndicator
import com.example.ui.theme.CardBorderLavender
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryContainerDark
import com.example.ui.theme.PrimaryContainerLight
import com.example.ui.theme.ProgressTrackDark
import com.example.ui.theme.ProgressTrackLight
import com.example.ui.theme.SecondaryContainerDark
import com.example.ui.theme.SecondaryContainerLight
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.ui.theme.ScrollAwareHeaderVisibility
import com.example.ui.theme.rememberScrollAwareHeaderState
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.launch

/**
 * Tracks session step completion per topic so returning from Content, Video,
 * Flashcards, or Solution preserves unlocked progress along the 6-step path.
 */
internal object TopicLearningStepCache {
    val completedStepsByTopic = mutableStateMapOf<String, Set<Int>>()

    fun markCompleted(topicId: String, stepNumber: Int) {
        val current = completedStepsByTopic[topicId] ?: emptySet()
        completedStepsByTopic[topicId] = current + stepNumber
    }

    fun isCompleted(topicId: String, stepNumber: Int): Boolean {
        return completedStepsByTopic[topicId]?.contains(stepNumber) == true
    }
}

private enum class LearningStepStatus {
    COMPLETED,
    ACTIVE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnTopicScreen(
    topic: TopicItem,
    isBengali: Boolean,
    onBack: () -> Unit,
    onStartPractice: (AssessmentMode, String?, String?, Int) -> Unit,
    viewModel: DeshExamViewModel? = null,
    getQuestionCount: (suspend (String) -> Int)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val borderColor = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    } else {
        CardBorderLavender
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val headerState = rememberScrollAwareHeaderState()
    val coroutineScope = rememberCoroutineScope()

    var showVideoDialog by remember { mutableStateOf(false) }
    var showConceptFallbackDialog by remember { mutableStateOf(false) }
    var showQuizSheet by remember { mutableStateOf(false) }
    var showMockSheet by remember { mutableStateOf(false) }

    val topicTitle = remember(topic, isBengali) {
        if (isBengali) topic.titleBengali.ifBlank { topic.titleEnglish }
        else topic.titleEnglish.ifBlank { topic.titleBengali }
    }

    val videoLesson = remember(topic, isBengali) {
        VideoLessonProvider.getVideoForTopic(
            topicId = topic.id,
            topicTitle = topicTitle,
            subjectId = topic.subjectId,
            topicVideoUrl = topic.videoUrl,
            topicPlaylistJson = topic.playlistJson
        )
    }

    val testScoresVersion by (viewModel?.testScoresVersion?.collectAsStateWithLifecycle()
        ?: remember { mutableIntStateOf(0) })
    val videoProgressMap by (viewModel?.videoProgressMap?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyMap()) })
    val currentSavedProgress = videoProgressMap[videoLesson.safeId] ?: videoProgressMap[topic.id]

    var totalQuestions by remember(topic.id) {
        mutableIntStateOf(topic.questionCount.coerceAtLeast(0))
    }

    LaunchedEffect(topic.id) {
        if (getQuestionCount != null) {
            val count = getQuestionCount(topic.id)
            if (count > 0) {
                totalQuestions = count
            }
        }
    }

    val chunkSize = 15
    val safeQuestionTotal = if (totalQuestions > 0) totalQuestions else 30
    val baseSets = (safeQuestionTotal / chunkSize).coerceIn(2, 10)
    val extraSets = remember(topic.id, testScoresVersion) {
        viewModel?.getTopicExtraSets(topic.id) ?: 0
    }
    val totalSets = baseSets + extraSets

    val finalContent = remember(topic, isBengali) {
        topic.contentData?.takeIf { it.isNotBlank() } ?: buildString {
            append("# ${if (isBengali) topic.titleBengali else topic.titleEnglish}\n\n")
            val sumText = if (isBengali) topic.summaryBengali else topic.summary
            if (sumText.isNotBlank()) {
                append("## ${if (isBengali) "সারসংক্ষেপ" else "Summary"}\n$sumText\n\n")
            }
            if (topic.keyPoints.isNotEmpty()) {
                append("## ${if (isBengali) "মূল বিষয় ও পয়েন্টসমূহ" else "Key Points"}\n")
                topic.keyPoints.forEach { point ->
                    append("* $point\n")
                }
            }
        }
    }

    val finalSolution = remember(topic, isBengali) {
        if (!topic.solutionData.isNullOrBlank() &&
            !topic.solutionData.contains("এর প্রশ্নোত্তরগুলো এখানে থাকবে") &&
            topic.solutionData.trim() != "## সমাধান" &&
            !topic.solutionData.contains("খুব শীঘ্রই যুক্ত করা হবে")
        ) {
            topic.solutionData
        } else {
            null
        }
    }

    val setScores = remember(topic.id, totalSets, testScoresVersion) {
        (1..totalSets).associateWith { setIdx ->
            viewModel?.getTopicSetScore(topic.id, setIdx) ?: -1
        }
    }
    val setUnlocks = remember(topic.id, totalSets, testScoresVersion, setScores) {
        (1..totalSets).associateWith { setIdx ->
            if (setIdx == 1) true
            else true
        }
    }
    val mockScore = remember(topic.id, testScoresVersion) {
        viewModel?.getTopicMockScore(topic.id) ?: -1
    }
    val speedScore = remember(topic.id, testScoresVersion) {
        viewModel?.getTopicSpeedScore(topic.id) ?: -1
    }

    val lastSetPassed = (setScores[totalSets] ?: -1) >= 60
    LaunchedEffect(lastSetPassed, totalSets) {
        if (lastSetPassed && totalSets > 0 && viewModel != null) {
            viewModel.generateNewDynamicSet(topic.id)
        }
    }

    // Real completion status for each of the 6 learning steps
    val cachedSteps = TopicLearningStepCache.completedStepsByTopic[topic.id] ?: emptySet()
    val hasQuizCompleted = (setScores[1] ?: -1) >= 60
    val hasMockOrSpeedCompleted = mockScore >= 60 || speedScore >= 60
    val hasVideoCompleted = (currentSavedProgress?.isCompleted == true) ||
        ((currentSavedProgress?.percentage ?: 0f).toInt() >= 80) ||
        cachedSteps.contains(2)

    val step1Done = cachedSteps.contains(1) || hasVideoCompleted || hasQuizCompleted || hasMockOrSpeedCompleted
    val step2Done = hasVideoCompleted || hasQuizCompleted || hasMockOrSpeedCompleted
    val step3Done = hasQuizCompleted || cachedSteps.contains(3) || hasMockOrSpeedCompleted
    val step4Done = cachedSteps.contains(4) || hasMockOrSpeedCompleted
    val step5Done = hasMockOrSpeedCompleted || cachedSteps.contains(5)
    val step6Done = cachedSteps.contains(6)

    val completedStepsCount = listOf(step1Done, step2Done, step3Done, step4Done, step5Done, step6Done).count { it }
    val realProgressPercent = ((completedStepsCount * 100) / 6).coerceIn(0, 100)

    fun statusForStep(stepNumber: Int, isDone: Boolean, isPrevDone: Boolean): LearningStepStatus {
        return when {
            isDone -> LearningStepStatus.COMPLETED
            stepNumber == 1 || isPrevDone -> LearningStepStatus.ACTIVE
            else -> LearningStepStatus.ACTIVE
        }
    }

    val step1Status = statusForStep(1, step1Done, true)
    val step2Status = statusForStep(2, step2Done, step1Done)
    val step3Status = statusForStep(3, step3Done, step2Done)
    val step4Status = statusForStep(4, step4Done, step3Done)
    val step5Status = statusForStep(5, step5Done, step4Done)
    val step6Status = statusForStep(6, step6Done, step5Done)

    

    val openReadingStep: () -> Unit = {
        TopicLearningStepCache.markCompleted(topic.id, 1)
        if (viewModel != null) {
            viewModel.openContentSolution(
                title = topicTitle,
                content = finalContent,
                solution = finalSolution,
                initialTab = 0,
                topicId = topic.id
            )
        } else {
            showConceptFallbackDialog = true
        }
    }

    val openVideoStep: () -> Unit = {
        TopicLearningStepCache.markCompleted(topic.id, 2)
        if (viewModel != null) {
            viewModel.openVideoLesson(videoLesson, topic)
        } else {
            showVideoDialog = true
        }
    }

    val openQuizStep: () -> Unit = {
        if (viewModel != null) {
            viewModel.openTopicQuizSets(
                targetId = topic.id,
                title = topicTitle,
                questionCount = totalQuestions,
                isChapter = false
            )
        } else {
            showQuizSheet = true
        }
    }

    val openFlashcardStep: () -> Unit = {
        TopicLearningStepCache.markCompleted(topic.id, 4)
        if (viewModel != null) {
            viewModel.openTopicFlashcards(topic)
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    if (isBengali) "ফ্ল্যাশকার্ড রিভিশন চালু হয়েছে।" else "Flashcards revision opened."
                )
            }
        }
    }

    val openMockStep: () -> Unit = {
        if (viewModel != null) {
            viewModel.openTopicTestZone(
                targetId = topic.id,
                title = topicTitle,
                questionCount = totalQuestions,
                initialTab = 0
            )
        } else {
            showMockSheet = true
        }
    }

    val openSolutionStep: () -> Unit = {
        TopicLearningStepCache.markCompleted(topic.id, 6)
        if (viewModel != null) {
            viewModel.openContentSolution(
                title = topicTitle,
                content = finalContent,
                solution = finalSolution,
                initialTab = 1,
                topicId = topic.id
            )
        } else {
            showConceptFallbackDialog = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            // 1. Scroll-Aware Non-Sticky Top Header matching screen background
            ScrollAwareHeaderVisibility(
                visible = headerState.isVisible,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learn_topic_header")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("learn_topic_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = topicTitle,
                            style = AppDesign.Text.Title,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 52.dp)
                        )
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
                top = 12.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 2. Slim Progress & Quick Quiz Card
            item(key = "learn_topic_progress_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, borderColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learn_topic_progress_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (isBengali) {
                                "অগ্রগতি ${realProgressPercent.toBengaliDigits()}%"
                            } else {
                                "Progress $realProgressPercent%"
                            },
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(if (isDark) ProgressTrackDark else ProgressTrackLight)
                        ) {
                            if (realProgressPercent > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(realProgressPercent / 100f)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) {
                                    "${completedStepsCount.toBengaliDigits()}/৬ ধাপ • ${totalQuestions.toBengaliDigits()} প্রশ্ন"
                                } else {
                                    "$completedStepsCount/6 steps • $totalQuestions Qs"
                                },
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = openQuizStep,
                                shape = CircleShape,
                                color = if (isDark) PrimaryContainerDark else Color(0xFFF3F0FF),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .testTag("learn_topic_quick_quiz_btn")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isBengali) "কুইজ সেট" else "Quiz Sets",
                                        style = TextStyle(
                                            fontFamily = AppFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                                        ),
                                        color = if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Compact Section Heading
            item(key = "learn_steps_heading") {
                Text(
                    text = if (isBengali) "শেখার ধাপ" else "Learning Steps",
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, bottom = 1.dp, start = 2.dp)
                )
            }

            // 4. Six Compact Learning Step Rows
            item(key = "step_1") {
                CompactLearningStepRow(
                    stepNumberText = if (isBengali) "১" else "1",
                    title = if (isBengali) "পড়া" else "Read",
                    subtitle = if (isBengali) "সারসংক্ষেপ ও মূল পয়েন্ট" else "Summary & key notes",
                    status = step1Status,
                    isBengali = isBengali,
                    isDark = isDark,
                    borderColor = borderColor,
                    onAction = openReadingStep,
                    testTag = "learn_step_1_read"
                )
            }

            item(key = "step_2") {
                CompactLearningStepRow(
                    stepNumberText = if (isBengali) "২" else "2",
                    title = if (isBengali) "ভিডিও" else "Video",
                    subtitle = if (isBengali) "ভিডিও ক্লাস ও ব্যাখ্যা" else "Video lesson",
                    status = step2Status,
                    isBengali = isBengali,
                    isDark = isDark,
                    borderColor = borderColor,
                    onAction = {
                                                    openVideoStep()
                    },
                    testTag = "learn_step_2_video"
                )
            }

            item(key = "step_3") {
                CompactLearningStepRow(
                    stepNumberText = if (isBengali) "৩" else "3",
                    title = if (isBengali) "কুইজ" else "Quiz",
                    subtitle = if (isBengali) {
                        "${totalSets.toBengaliDigits()}টি সেট • ${chunkSize.toBengaliDigits()}টি প্রশ্ন"
                    } else {
                        "$totalSets Sets • $chunkSize Questions"
                    },
                    status = step3Status,
                    isBengali = isBengali,
                    isDark = isDark,
                    borderColor = borderColor,
                    onAction = {
                                                    openQuizStep()
                    },
                    testTag = "learn_step_3_quiz"
                )
            }

            item(key = "step_4") {
                CompactLearningStepRow(
                    stepNumberText = if (isBengali) "৪" else "4",
                    title = if (isBengali) "ফ্ল্যাশকার্ড" else "Flashcards",
                    subtitle = if (isBengali) "দ্রুত রিভিশন কার্ড" else "Quick revision cards",
                    status = step4Status,
                    isBengali = isBengali,
                    isDark = isDark,
                    borderColor = borderColor,
                    onAction = {
                                                    openFlashcardStep()
                    },
                    testTag = "learn_step_4_flashcards"
                )
            }

            item(key = "step_5") {
                CompactLearningStepRow(
                    stepNumberText = if (isBengali) "৫" else "5",
                    title = if (isBengali) "মক টেস্ট" else "Mock Test",
                    subtitle = if (isBengali) "স্পিড ও বস চ্যালেঞ্জ" else "Mock, Speed & Boss",
                    status = step5Status,
                    isBengali = isBengali,
                    isDark = isDark,
                    borderColor = borderColor,
                    onAction = {
                                                    openMockStep()
                    },
                    testTag = "learn_step_5_mock"
                )
            }

            item(key = "step_6") {
                CompactLearningStepRow(
                    stepNumberText = if (isBengali) "৬" else "6",
                    title = if (isBengali) "সমাধান" else "Solutions",
                    subtitle = if (isBengali) "উত্তর ও বিস্তারিত ব্যাখ্যা" else "Answers & explanations",
                    status = step6Status,
                    isBengali = isBengali,
                    isDark = isDark,
                    borderColor = borderColor,
                    onAction = {
                                                    openSolutionStep()
                    },
                    testTag = "learn_step_6_solution"
                )
            }
        }
        }
    }

    // Quiz Sets Picker Bottom Sheet
    if (showQuizSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuizSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppDesign.Spacing.ScreenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(AppDesign.Spacing.ItemGap)
            ) {
                Text(
                    text = if (isBengali) "অনুশীলন কুইজ সেট" else "Practice Quiz Sets",
                    style = AppDesign.Text.Title,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBengali) "প্রতি সেটে ১৫ প্রশ্ন" else "15 questions per set",
                    style = AppDesign.Text.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val recommendedSheetSet = (1..totalSets).firstOrNull { (setScores[it] ?: -1) < 60 } ?: 1
                for (setIdx in 1..totalSets) {
                    val score = setScores[setIdx] ?: -1
                    val isPassed = score >= 60

                    QuizSetCard(
                        setNumber = setIdx,
                        questionCount = chunkSize,
                        durationMinutes = chunkSize,
                        scorePercent = score,
                        isPassed = isPassed,
                        isRecommended = setIdx == recommendedSheetSet && !isPassed,
                        isExtraSet = setIdx > baseSets,
                        isBengali = isBengali,
                        onClick = {
                            showQuizSheet = false
                            TopicLearningStepCache.markCompleted(topic.id, 3)
                            onStartPractice(
                                AssessmentMode.PRACTICE,
                                topic.id,
                                if (isBengali) "$topicTitle - সেট ${setIdx.toBengaliDigits()}" else "$topicTitle - Set $setIdx",
                                setIdx
                            )
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Mock, Speed & Boss Battle Picker Bottom Sheet
    if (showMockSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMockSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = AppDesign.Spacing.ScreenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(AppDesign.Spacing.ItemGap)
            ) {
                Text(
                    text = if (isBengali) "মক ও স্পিড টেস্ট" else "Mock & Speed Tests",
                    style = AppDesign.Text.Title,
                    color = MaterialTheme.colorScheme.onSurface
                )

                AppCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(AppDesign.IconSize.Medium)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBengali) "পূর্ণাঙ্গ মক টেস্ট" else "Full Mock Test",
                                style = AppDesign.Text.BodyBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (mockScore >= 0) {
                                    if (isBengali) "শেষ স্কোর: ${mockScore.toBengaliDigits()}%" else "Last score: $mockScore%"
                                } else {
                                    if (isBengali) "টপিক ভিত্তিক সময়বদ্ধ মক পরীক্ষা" else "Timed full topic mock test"
                                },
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AppPrimaryButton(
                        text = if (isBengali) "মক টেস্ট শুরু করুন" else "Start Mock Test",
                        onClick = {
                            showMockSheet = false
                            TopicLearningStepCache.markCompleted(topic.id, 5)
                            onStartPractice(AssessmentMode.MOCK_TEST, topic.id, "$topicTitle - মক টেস্ট", 1)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AppCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(AppDesign.IconSize.Medium)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBengali) "স্পিড টেস্ট চ্যালেঞ্জ" else "Speed Test Challenge",
                                style = AppDesign.Text.BodyBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (speedScore >= 0) {
                                    if (isBengali) "শেষ স্কোর: ${speedScore.toBengaliDigits()}%" else "Last score: $speedScore%"
                                } else {
                                    if (isBengali) "দ্রুত উত্তর দেওয়ার স্পিড চ্যালেঞ্জ" else "Rapid-fire speed challenge"
                                },
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AppSecondaryButton(
                        text = if (isBengali) "স্পিড টেস্ট শুরু করুন" else "Start Speed Test",
                        onClick = {
                            showMockSheet = false
                            TopicLearningStepCache.markCompleted(topic.id, 5)
                            onStartPractice(AssessmentMode.SPEED_BLITZ, topic.id, "$topicTitle - স্পিড টেস্ট", 1)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AppCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(AppDesign.IconSize.Medium)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBengali) "টপিক বস ব্যাটল" else "Topic Boss Battle",
                                style = AppDesign.Text.BodyBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBengali) "চূড়ান্ত দক্ষতা যাচাই চ্যালেঞ্জ" else "Final mastery challenge",
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AppSecondaryButton(
                        text = if (isBengali) "বস ব্যাটল শুরু করুন" else "Start Boss Battle",
                        onClick = {
                            showMockSheet = false
                            TopicLearningStepCache.markCompleted(topic.id, 5)
                            onStartPractice(AssessmentMode.BOSS_BATTLE, topic.id, "$topicTitle - বস ব্যাটল", 1)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showVideoDialog) {
        VideoLessonPlayerDialog(
            lesson = videoLesson,
            onDismiss = { showVideoDialog = false },
            onStartQuiz = {
                showVideoDialog = false
                onStartPractice(AssessmentMode.PRACTICE, topic.id, "$topicTitle - অনুশীলন", 1)
            },
            viewModel = viewModel
        )
    }

    if (showConceptFallbackDialog) {
        val fallbackSummary = (if (isBengali) topic.summaryBengali else topic.summary).ifBlank { finalContent }
        ConceptDetailDialog(
            title = topicTitle,
            conceptSummary = fallbackSummary,
            keyPointsList = topic.keyPoints,
            onDismiss = { showConceptFallbackDialog = false }
        )
    }
}

@Composable
private fun CompactLearningStepRow(
    stepNumberText: String,
    title: String,
    subtitle: String,
    status: LearningStepStatus,
    isBengali: Boolean,
    isDark: Boolean,
    borderColor: Color,
    onAction: () -> Unit,
    testTag: String
) {
    val isCompleted = status == LearningStepStatus.COMPLETED
    val isActive = status == LearningStepStatus.ACTIVE

    val badgeBg = when (status) {
        LearningStepStatus.ACTIVE -> if (isDark) PrimaryContainerDark else PrimaryContainerLight
        LearningStepStatus.COMPLETED -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
    }
    val badgeTint = when (status) {
        LearningStepStatus.ACTIVE -> if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary
        LearningStepStatus.COMPLETED -> CorrectGreen
    }

    Card(
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = when (status) {
                LearningStepStatus.COMPLETED -> CorrectGreen.copy(alpha = 0.35f)
                LearningStepStatus.ACTIVE -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onAction)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Small circular step badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                run {
                    Text(
                        text = stepNumberText,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = badgeTint,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(11.dp))

            // Middle: Crisp Bengali step title + subtitle
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = if (isBengali) "সম্পূর্ণ" else "Completed",
                            tint = CorrectGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = subtitle,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = if (isCompleted) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right: Compact pill action button
            val pillBg = when (status) {
                LearningStepStatus.ACTIVE -> MaterialTheme.colorScheme.primary
                LearningStepStatus.COMPLETED -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
            }
            val pillContent = when (status) {
                LearningStepStatus.ACTIVE -> MaterialTheme.colorScheme.onPrimary
                LearningStepStatus.COMPLETED -> CorrectGreen
            }
            val pillBorder = when (status) {
                LearningStepStatus.ACTIVE -> null
                LearningStepStatus.COMPLETED -> BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.4f))
            }

            Surface(
                onClick = onAction,
                shape = CircleShape,
                color = pillBg,
                border = pillBorder,
                modifier = Modifier.heightIn(min = 34.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = pillContent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = when (status) {
                            LearningStepStatus.ACTIVE -> if (isBengali) "শুরু" else "Start"
                            LearningStepStatus.COMPLETED -> if (isBengali) "আবার" else "Again"
                        },
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = pillContent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
