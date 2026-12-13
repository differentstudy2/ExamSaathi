package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.data.local.ChapterEntity
import com.example.data.local.TopicEntity
import com.example.data.model.AssessmentMode
import com.example.data.model.VideoLesson
import com.example.data.model.toBengaliDigits
import com.example.ui.components.ConceptDetailDialog
import com.example.ui.components.VideoLessonPlayerDialog
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.CardBorderLavender
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryContainerDark
import com.example.ui.theme.PrimaryContainerLight
import com.example.ui.theme.ProgressTrackDark
import com.example.ui.theme.ProgressTrackLight
import com.example.ui.theme.SecondaryContainerDark
import com.example.ui.theme.SecondaryContainerLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDetailScreen(
    chapter: ChapterEntity,
    topics: List<TopicEntity>,
    subjectColorLong: Long = 0xFF2563EBL,
    isBengali: Boolean,
    onBack: () -> Unit,
    onSelectTopic: (String) -> Unit,
    onStartAssessment: (AssessmentMode, String, String) -> Unit,
    onViewContent: (String, String?, String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: com.example.ui.viewmodel.DeshExamViewModel? = null
) {
    BackHandler { onBack() }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val borderColor = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    } else {
        CardBorderLavender
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var activeVideoLesson by remember { mutableStateOf<VideoLesson?>(null) }
    var showConceptDialog by remember { mutableStateOf(false) }
    var conceptTitle by remember { mutableStateOf("") }
    var conceptSummaryText by remember { mutableStateOf("") }

    var showSolutionDialog by remember { mutableStateOf(false) }
    var solutionTitle by remember { mutableStateOf("") }
    var solutionText by remember { mutableStateOf("") }

    val testScoresVersion by (viewModel?.testScoresVersion?.collectAsStateWithLifecycle() ?: remember { mutableIntStateOf(0) })
    var selectedTestTab by remember { mutableIntStateOf(0) }

    val fallbackTopicQCount = remember(topics) {
        if (topics.isNotEmpty()) topics.sumOf { it.questionCount } else 0
    }
    var totalChapterQuestions by remember(chapter.id) {
        mutableIntStateOf(if (fallbackTopicQCount > 0) fallbackTopicQCount else 0)
    }
    LaunchedEffect(chapter.id) {
        if (viewModel != null) {
            val count = viewModel.getChapterQuestionCount(chapter.id)
            if (count > 0) totalChapterQuestions = count
        }
    }
    val displayedQuestionCount = if (totalChapterQuestions > 0) totalChapterQuestions else fallbackTopicQCount
    val chunkSize = 15
    val safeTotalQ = if (displayedQuestionCount > 0) displayedQuestionCount else 45
    val baseUniqueChunks = (safeTotalQ / chunkSize).coerceIn(1, 10)
    val baseSets = (baseUniqueChunks * 2).coerceAtLeast(2)
    val extraSets = remember(chapter.id, testScoresVersion) {
        viewModel?.getTopicExtraSets(chapter.id) ?: 0
    }
    val totalSets = baseSets + extraSets

    val setScores = remember(chapter.id, totalSets, testScoresVersion) {
        (1..totalSets).associateWith { setIdx ->
            viewModel?.getTopicSetScore(chapter.id, setIdx) ?: -1
        }
    }
    val setUnlocks = remember(chapter.id, totalSets, testScoresVersion, setScores) {
        (1..totalSets).associateWith { setIdx ->
            if (setIdx == 1) true
            else true
        }
    }

    val mockScores = remember(chapter.id, testScoresVersion) {
        (1..3).associateWith { idx -> viewModel?.getTopicMockScore(chapter.id, idx) ?: -1 }
    }
    val mockUnlocks = remember(chapter.id, testScoresVersion, mockScores) {
        (1..3).associateWith { idx -> if (idx == 1) true else true }
    }

    val speedScores = remember(chapter.id, testScoresVersion) {
        (1..3).associateWith { idx -> viewModel?.getTopicSpeedScore(chapter.id, idx) ?: -1 }
    }
    val speedUnlocks = remember(chapter.id, testScoresVersion, speedScores) {
        (1..3).associateWith { idx -> if (idx == 1) true else true }
    }

    val bossScores = remember(chapter.id, testScoresVersion) {
        (1..3).associateWith { idx -> viewModel?.getTopicBossScore(chapter.id, idx) ?: -1 }
    }
    val bossUnlocks = remember(chapter.id, testScoresVersion, bossScores) {
        (1..3).associateWith { idx -> if (idx == 1) true else true }
    }

    val pyqScores = remember(chapter.id, testScoresVersion) {
        (1..3).associateWith { idx -> viewModel?.getTopicPYQScore(chapter.id, idx) ?: -1 }
    }
    val pyqUnlocks = remember(chapter.id, testScoresVersion, pyqScores) {
        (1..3).associateWith { idx -> if (idx == 1) true else true }
    }

    var chapterMainTab by remember(topics.isEmpty()) { mutableIntStateOf(if (topics.isEmpty()) 1 else 0) }

    val lastSetPassed = (setScores[totalSets] ?: -1) >= 60
    LaunchedEffect(lastSetPassed, totalSets) {
        if (lastSetPassed && totalSets > 0 && viewModel != null) {
            viewModel.generateNewDynamicSet(chapter.id)
        }
    }

    if (showConceptDialog) {
        ConceptDetailDialog(
            title = conceptTitle,
            conceptSummary = conceptSummaryText,
            onDismiss = { showConceptDialog = false }
        )
    }

    if (showSolutionDialog) {
        ConceptDetailDialog(
            title = solutionTitle,
            subtitle = "টপিক সমাধান ও প্রশ্নোত্তর নোটস",
            conceptSummary = solutionText,
            onDismiss = { showSolutionDialog = false }
        )
    }

    val firestoreTestTemplates by (viewModel?.firestoreTestTemplates?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) })

    LaunchedEffect(chapter.id) {
        viewModel?.fetchFirestoreTestTemplates(chapter.classId, chapter.subjectId)
    }

    val attachedChapterTests = remember(firestoreTestTemplates, chapter) {
        firestoreTestTemplates.filter { test ->
            val chId = chapter.id.lowercase().trim()
            val chNumStr = "ch${chapter.chapterNumber}"
            val testChId = (test.chapterId ?: "").lowercase().trim()
            val testSubId = (test.subjectId ?: "").lowercase().trim()
            val testId = test.id.lowercase().trim()

            val matchesDirectChapter = testChId.isNotBlank() && (testChId == chId || testChId.contains(chId) || chId.contains(testChId))
            val matchesTestId = (chId.length > 2 && testId.contains(chId)) || testId.contains(chNumStr)
            val matchesQuestions = test.questions.any { q ->
                val qCh = q.chapterId.lowercase().trim()
                qCh.isNotBlank() && (qCh == chId || qCh.contains(chId) || chId.contains(qCh))
            }
            val matchesSubjectFallback = (testChId.isBlank() || testChId == "null") && testSubId.isNotBlank() && (testSubId == chapter.subjectId.lowercase().trim() || chapter.subjectId.lowercase().trim().contains(testSubId))

            matchesDirectChapter || matchesTestId || matchesQuestions || matchesSubjectFallback
        }
    }

    // Real per-topic mastery and real chapter progress
    val topicMasteryMap = remember(topics, testScoresVersion) {
        topics.associate { topic ->
            val s1 = viewModel?.getTopicSetScore(topic.id, 1) ?: -1
            val s2 = viewModel?.getTopicSetScore(topic.id, 2) ?: -1
            val mock = viewModel?.getTopicMockScore(topic.id) ?: -1
            val validScores = listOf(s1, s2, mock).filter { it >= 0 }
            val mastery = if (validScores.isNotEmpty()) {
                validScores.average().toInt().coerceIn(0, 100)
            } else {
                0
            }
            topic.id to mastery
        }
    }

    val completedTopicsCount = remember(topics, topicMasteryMap) {
        topics.count { (topicMasteryMap[it.id] ?: 0) >= 60 }
    }
    val completedSetsCount = remember(setScores, totalSets) {
        (1..totalSets).count { (setScores[it] ?: -1) >= 60 }
    }
    val realProgressTotal = if (topics.isNotEmpty()) topics.size else totalSets
    val realProgressDone = if (topics.isNotEmpty()) completedTopicsCount else completedSetsCount
    val realProgressPercent = if (realProgressTotal > 0) {
        ((realProgressDone * 100) / realProgressTotal).coerceIn(0, 100)
    } else {
        0
    }

    val chapterDisplayTitle = if (isBengali) chapter.titleBengali else chapter.titleEnglish
    val activeTopicId = remember(topics, topicMasteryMap) {
        topics.firstOrNull { (topicMasteryMap[it.id] ?: 0) < 60 }?.id
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            // 1. Compact Single-Line Deep Violet Top Header
            Surface(
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_indigo_header")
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
                            .testTag("chapter_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "পেছনে যান" else "Back",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = chapterDisplayTitle,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 52.dp)
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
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
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // 2. Slim Progress & Chapter Test Toggle Card
            item(key = "chapter_progress_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, borderColor),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isDark) 0.dp else 2.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chapter_progress_card")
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
                                text = if (topics.isNotEmpty()) {
                                    if (isBengali) {
                                        "${realProgressDone.toBengaliDigits()}/${realProgressTotal.toBengaliDigits()} টপিক"
                                    } else {
                                        "$realProgressDone/$realProgressTotal topics"
                                    }
                                } else {
                                    if (isBengali) {
                                        "${realProgressDone.toBengaliDigits()}/${realProgressTotal.toBengaliDigits()} সেট"
                                    } else {
                                        "$realProgressDone/$realProgressTotal sets"
                                    }
                                },
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )

                            if (topics.isNotEmpty()) {
                                val showingTests = chapterMainTab == 1
                                Surface(
                                    onClick = { chapterMainTab = if (showingTests) 0 else 1 },
                                    shape = CircleShape,
                                    color = if (showingTests) {
                                        MaterialTheme.colorScheme.primary
                                    } else if (isDark) {
                                        PrimaryContainerDark
                                    } else {
                                        Color(0xFFF3F0FF)
                                    },
                                    border = if (showingTests) null else BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 34.dp)
                                        .testTag("chapter_toggle_tests_btn")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (showingTests) {
                                                if (isBengali) "টপিকসমূহ" else "Topics"
                                            } else {
                                                if (isBengali) "অধ্যায় টেস্ট" else "Chapter Tests"
                                            },
                                            style = TextStyle(
                                                fontFamily = AppFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                lineHeight = 17.sp,
                                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                                            ),
                                            color = if (showingTests) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else if (isDark) {
                                                PrimaryContainerLight
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            },
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Compact Topics List OR Chapter Test Hub
            if (chapterMainTab == 0 && topics.isNotEmpty()) {
                item(key = "topics_section_header") {
                    Text(
                        text = if (isBengali) "টপিকসমূহ" else "Topics",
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

                itemsIndexed(topics, key = { _, topic -> topic.id }) { index, topic ->
                    val effectiveMastery = topicMasteryMap[topic.id] ?: 0
                    val isCompleted = effectiveMastery >= 60
                    val topicTitleText = if (isBengali) topic.titleBengali else topic.titleEnglish
                    val numberLabel = if (isBengali) (index + 1).toBengaliDigits() else "${index + 1}"
                    val displayTitle = remember(topicTitleText, numberLabel) {
                        val trimmed = topicTitleText.trim()
                        val alreadyPrefixed = trimmed.startsWith("$numberLabel.") ||
                            trimmed.startsWith("${index + 1}.") ||
                            trimmed.startsWith("${chapter.chapterNumber}.")
                        if (alreadyPrefixed) trimmed else "$numberLabel. $trimmed"
                    }
                    val subtitleText = when {
                        topic.author.isNotBlank() -> topic.author
                        topic.questionCount > 0 -> if (isBengali) {
                            "${topic.questionCount.toBengaliDigits()}টি প্রশ্ন"
                        } else {
                            "${topic.questionCount} questions"
                        }
                        else -> if (isBengali) {
                            "অধ্যায় ${chapter.chapterNumber.toBengaliDigits()} • টপিক $numberLabel"
                        } else {
                            "Chapter ${chapter.chapterNumber} • Topic $numberLabel"
                        }
                    }

                    CompactTopicRow(
                        numberLabel = numberLabel,
                        title = displayTitle,
                        subtitle = subtitleText,
                        isCompleted = isCompleted,
                        isPrimaryAction = topic.id == activeTopicId,
                        isBengali = isBengali,
                        isDark = isDark,
                        borderColor = borderColor,
                        onClick = { onSelectTopic(topic.id) },
                        cardTestTag = "chapter_topic_card_${topic.id}",
                        buttonTestTag = "chapter_topic_start_${topic.id}"
                    )
                }
            } else {
                // CHAPTER TEST HUB (Compact pill chips & rows)
                item(key = "chapter_test_tabs") {
                    val tabs = listOfNotNull(
                        if (isBengali) "কুইজ (${totalSets.toBengaliDigits()})" else "Quiz ($totalSets)",
                        if (isBengali) "মক টেস্ট (৩)" else "Mock (3)",
                        if (isBengali) "স্পিড (৩)" else "Speed (3)",
                        if (isBengali) "বস ব্যাটল (৩)" else "Boss (3)",
                        if (isBengali) "বোর্ড প্রশ্ন (৩)" else "PYQ (3)",
                        if (attachedChapterTests.isNotEmpty()) {
                            if (isBengali) "অনলাইন (${attachedChapterTests.size.toBengaliDigits()})"
                            else "Online (${attachedChapterTests.size})"
                        } else null
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isBengali) "অধ্যায়ের টেস্টসমূহ" else "Chapter Tests",
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(tabs.size) { tabIdx ->
                                val isSelected = selectedTestTab == tabIdx
                                Surface(
                                    onClick = { selectedTestTab = tabIdx },
                                    shape = CircleShape,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    border = if (isSelected) null else BorderStroke(1.dp, borderColor),
                                    modifier = Modifier.heightIn(min = 36.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = tabs[tabIdx],
                                            style = TextStyle(
                                                fontFamily = AppFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                lineHeight = 17.sp,
                                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 0: QUIZ TEST SERIES
                if (selectedTestTab == 0) {
                    for (setIdx in 1..totalSets) {
                        val isUnlocked = true
                        val score = setScores[setIdx] ?: -1
                        val isDynamicExtra = setIdx > baseSets
                        val startQ = (setIdx - 1) * chunkSize + 1
                        val endQ = (setIdx * chunkSize).coerceAtMost(safeTotalQ.coerceAtLeast(setIdx * chunkSize))
                        val setQCount = if (isDynamicExtra) 15 else (endQ - startQ + 1).coerceIn(10, 15)

                        item(key = "chap_set_$setIdx") {
                            CompactChapterTestRow(
                                numberLabel = if (isBengali) setIdx.toBengaliDigits() else "$setIdx",
                                title = if (isBengali) "কুইজ সেট ${setIdx.toBengaliDigits()}" else "Quiz Set $setIdx",
                                subtitle = when {
                                    score >= 0 -> if (isBengali) "স্কোর: ${score.toBengaliDigits()}% • ${setQCount.toBengaliDigits()} প্রশ্ন" else "Score: $score% • $setQCount Qs"
                                    else -> if (isBengali) "${setQCount.toBengaliDigits()}টি প্রশ্ন • ${setQCount.toBengaliDigits()} মি." else "$setQCount Qs • $setQCount min"
                                },
                                isUnlocked = isUnlocked,
                                isPassed = score >= 60,
                                isBengali = isBengali,
                                isDark = isDark,
                                borderColor = borderColor,
                                onStart = {
                                    if (viewModel != null) {
                                        viewModel.startAssessment(
                                            AssessmentMode.PRACTICE,
                                            chapter.id,
                                            "${chapter.titleBengali} - কুইজ সেট ${setIdx.toBengaliDigits()}",
                                            setIdx
                                        )
                                    } else {
                                        onStartAssessment(
                                            AssessmentMode.PRACTICE,
                                            chapter.id,
                                            "${chapter.titleBengali} - কুইজ সেট ${setIdx.toBengaliDigits()}"
                                        )
                                    }
                                },
                                onLockedClick = {},
                                modifier = Modifier.testTag("chapter_quiz_set_card_$setIdx")
                            )
                        }
                    }
                }

                // TAB 1: FULL MOCK TEST SERIES
                if (selectedTestTab == 1) {
                    for (idx in 1..3) {
                        val isUnlocked = true
                        val score = mockScores[idx] ?: -1
                        item(key = "chap_mock_$idx") {
                            CompactChapterTestRow(
                                numberLabel = if (isBengali) idx.toBengaliDigits() else "$idx",
                                title = if (isBengali) "পূর্ণাঙ্গ মক টেস্ট ${idx.toBengaliDigits()}" else "Full Mock Test $idx",
                                subtitle = when {
                                    score >= 0 -> if (isBengali) "স্কোর: ${score.toBengaliDigits()}%" else "Score: $score%"
                                    else -> if (isBengali) "৩০ প্রশ্ন • ৩০ মি. • বোর্ড স্ট্যান্ডার্ড" else "30 Qs • 30 min • Board Standard"
                                },
                                isUnlocked = isUnlocked,
                                isPassed = score >= 60,
                                isBengali = isBengali,
                                isDark = isDark,
                                borderColor = borderColor,
                                onStart = {
                                    if (viewModel != null) {
                                        viewModel.startAssessment(
                                            AssessmentMode.MOCK_TEST,
                                            chapter.id,
                                            "${chapter.titleBengali} - পূর্ণাঙ্গ মক টেস্ট ${idx.toBengaliDigits()}",
                                            idx
                                        )
                                    } else {
                                        onStartAssessment(
                                            AssessmentMode.MOCK_TEST,
                                            chapter.id,
                                            "${chapter.titleBengali} - পূর্ণাঙ্গ মক টেস্ট ${idx.toBengaliDigits()}"
                                        )
                                    }
                                },
                                onLockedClick = {}
                            )
                        }
                    }
                }

                // TAB 2: SPEED BLITZ SERIES
                if (selectedTestTab == 2) {
                    for (idx in 1..3) {
                        val isUnlocked = true
                        val score = speedScores[idx] ?: -1
                        item(key = "chap_speed_$idx") {
                            CompactChapterTestRow(
                                numberLabel = if (isBengali) idx.toBengaliDigits() else "$idx",
                                title = if (isBengali) "স্পিড টেস্ট ${idx.toBengaliDigits()}" else "Speed Blitz $idx",
                                subtitle = when {
                                    score >= 0 -> if (isBengali) "স্কোর: ${score.toBengaliDigits()}%" else "Score: $score%"
                                    else -> if (isBengali) "১৫ প্রশ্ন • র‍্যাপিড স্পিড চ্যালেঞ্জ" else "15 Qs • Rapid Speed Challenge"
                                },
                                isUnlocked = isUnlocked,
                                isPassed = score >= 60,
                                isBengali = isBengali,
                                isDark = isDark,
                                borderColor = borderColor,
                                onStart = {
                                    if (viewModel != null) {
                                        viewModel.startAssessment(
                                            AssessmentMode.SPEED_BLITZ,
                                            chapter.id,
                                            "${chapter.titleBengali} - স্পিড টেস্ট ${idx.toBengaliDigits()}",
                                            idx
                                        )
                                    } else {
                                        onStartAssessment(
                                            AssessmentMode.SPEED_BLITZ,
                                            chapter.id,
                                            "${chapter.titleBengali} - স্পিড টেস্ট ${idx.toBengaliDigits()}"
                                        )
                                    }
                                },
                                onLockedClick = {}
                            )
                        }
                    }
                }

                // TAB 3: BOSS BATTLE SERIES
                if (selectedTestTab == 3) {
                    for (idx in 1..3) {
                        val isUnlocked = true
                        val score = bossScores[idx] ?: -1
                        item(key = "chap_boss_$idx") {
                            CompactChapterTestRow(
                                numberLabel = if (isBengali) idx.toBengaliDigits() else "$idx",
                                title = if (isBengali) "বস ব্যাটল ${idx.toBengaliDigits()}" else "Boss Battle $idx",
                                subtitle = when {
                                    score >= 0 -> if (isBengali) "স্কোর: ${score.toBengaliDigits()}%" else "Score: $score%"
                                    else -> if (isBengali) "কঠিন প্রশ্ন ও চ্যালেঞ্জিং লড়াই" else "Hard mastery challenge"
                                },
                                isUnlocked = isUnlocked,
                                isPassed = score >= 60,
                                isBengali = isBengali,
                                isDark = isDark,
                                borderColor = borderColor,
                                onStart = {
                                    if (viewModel != null) {
                                        viewModel.startAssessment(
                                            AssessmentMode.BOSS_BATTLE,
                                            chapter.id,
                                            "${chapter.titleBengali} - বস ব্যাটল ${idx.toBengaliDigits()}",
                                            idx
                                        )
                                    } else {
                                        onStartAssessment(
                                            AssessmentMode.BOSS_BATTLE,
                                            chapter.id,
                                            "${chapter.titleBengali} - বস ব্যাটল ${idx.toBengaliDigits()}"
                                        )
                                    }
                                },
                                onLockedClick = {}
                            )
                        }
                    }
                }

                // TAB 4: PYQ BOARD QUESTIONS SERIES
                if (selectedTestTab == 4) {
                    for (idx in 1..3) {
                        val isUnlocked = true
                        val score = pyqScores[idx] ?: -1
                        item(key = "chap_pyq_$idx") {
                            CompactChapterTestRow(
                                numberLabel = if (isBengali) idx.toBengaliDigits() else "$idx",
                                title = if (isBengali) "বোর্ড প্রশ্নপত্র ${idx.toBengaliDigits()}" else "Board PYQ Set $idx",
                                subtitle = when {
                                    score >= 0 -> if (isBengali) "স্কোর: ${score.toBengaliDigits()}%" else "Score: $score%"
                                    else -> if (isBengali) "বিগত বছরের বোর্ড প্রশ্নাবলি" else "Previous year board questions"
                                },
                                isUnlocked = isUnlocked,
                                isPassed = score >= 60,
                                isBengali = isBengali,
                                isDark = isDark,
                                borderColor = borderColor,
                                onStart = {
                                    if (viewModel != null) {
                                        viewModel.startAssessment(
                                            AssessmentMode.CHAPTER_PYQ,
                                            chapter.id,
                                            "${chapter.titleBengali} - বিগত বছরের বোর্ড প্রশ্ন ${idx.toBengaliDigits()}",
                                            idx
                                        )
                                    } else {
                                        onStartAssessment(
                                            AssessmentMode.CHAPTER_PYQ,
                                            chapter.id,
                                            "${chapter.titleBengali} - বিগত বছরের বোর্ড প্রশ্ন ${idx.toBengaliDigits()}"
                                        )
                                    }
                                },
                                onLockedClick = {}
                            )
                        }
                    }
                }

                // TAB 5: ATTACHED FIRESTORE CHAPTER TESTS
                if (selectedTestTab == 5 && attachedChapterTests.isNotEmpty()) {
                    itemsIndexed(attachedChapterTests, key = { _, test -> test.id }) { idx, test ->
                        CompactChapterTestRow(
                            numberLabel = if (isBengali) (idx + 1).toBengaliDigits() else "${idx + 1}",
                            title = test.title,
                            subtitle = if (isBengali) {
                                "${test.durationMinutes.toBengaliDigits()} মি. • ${test.totalMarks.toBengaliDigits()} নম্বর"
                            } else {
                                "${test.durationMinutes} min • ${test.totalMarks} marks"
                            },
                            isUnlocked = true,
                            isPassed = false,
                            isBengali = isBengali,
                            isDark = isDark,
                            borderColor = borderColor,
                            onStart = {
                                onStartAssessment(AssessmentMode.MOCK_TEST, test.id, test.title)
                            },
                            onLockedClick = {}
                        )
                    }
                }
            }
        }
        }
    }

    val currentLesson = activeVideoLesson
    if (currentLesson != null) {
        VideoLessonPlayerDialog(
            lesson = currentLesson,
            onDismiss = { activeVideoLesson = null },
            onStartQuiz = {
                val topicId = currentLesson.safeTopicId
                activeVideoLesson = null
                onStartAssessment(
                    AssessmentMode.PRACTICE,
                    topicId,
                    "ভিডিও অনুশীলন টেস্ট"
                )
            },
            viewModel = viewModel
        )
    }
}

@Composable
private fun CompactTopicRow(
    numberLabel: String,
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isPrimaryAction: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    borderColor: Color,
    onClick: () -> Unit,
    cardTestTag: String,
    buttonTestTag: String
) {
    val badgeBg = when {
        isCompleted -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
        else -> if (isDark) PrimaryContainerDark else PrimaryContainerLight
    }
    val badgeTint = when {
        isCompleted -> CorrectGreen
        else -> if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) CorrectGreen.copy(alpha = 0.35f) else borderColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .testTag(cardTestTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Small circular topic number badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberLabel,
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

            Spacer(modifier = Modifier.width(11.dp))

            // Middle: Crisp Bengali topic title + compact subtitle
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                            fontWeight = FontWeight.Normal,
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

            // Right: Compact pill button ("শুরু" / "রিভিশন")
            val pillBg = when {
                isPrimaryAction -> MaterialTheme.colorScheme.primary
                isCompleted -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
                else -> if (isDark) PrimaryContainerDark else Color(0xFFF3F0FF)
            }
            val pillContent = when {
                isPrimaryAction -> MaterialTheme.colorScheme.onPrimary
                isCompleted -> CorrectGreen
                else -> if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary
            }
            val pillBorder = when {
                isPrimaryAction -> null
                isCompleted -> BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.4f))
                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            }

            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = pillBg,
                border = pillBorder,
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .testTag(buttonTestTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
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
                        text = if (isCompleted) {
                            if (isBengali) "রিভিশন" else "Review"
                        } else {
                            if (isBengali) "শুরু" else "Start"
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

@Composable
private fun CompactChapterTestRow(
    numberLabel: String,
    title: String,
    subtitle: String,
    isUnlocked: Boolean,
    isPassed: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    borderColor: Color,
    onStart: () -> Unit,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeBg = when {
        isPassed -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
        else -> if (isDark) PrimaryContainerDark else PrimaryContainerLight
    }
    val badgeTint = when {
        isPassed -> CorrectGreen
        else -> if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isPassed) CorrectGreen.copy(alpha = 0.35f) else borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable { onStart() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                run {
                    Text(
                        text = numberLabel,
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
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
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = if (isPassed) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                onClick = { onStart() },
                shape = CircleShape,
                color = when {
                    isPassed -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
                    else -> MaterialTheme.colorScheme.primary
                },
                border = when {
                    isPassed -> BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.4f))
                    else -> null
                },
                modifier = Modifier.heightIn(min = 34.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPassed) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = CorrectGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = when {
                            isPassed -> if (isBengali) "পুনরায়" else "Retry"
                            else -> if (isBengali) "শুরু" else "Start"
                        },
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = when {
                            isPassed -> CorrectGreen
                            else -> MaterialTheme.colorScheme.onPrimary
                        },
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
