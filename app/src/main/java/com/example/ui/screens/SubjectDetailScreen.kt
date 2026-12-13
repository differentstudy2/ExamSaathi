package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.model.AcademicTestItem
import com.example.data.model.AcademicTestSeriesProvider
import com.example.data.model.AssessmentMode
import com.example.data.model.SubjectCode
import com.example.data.model.TestType
import com.example.data.firestore.FirestoreTestTemplate
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.CardBorderLavender
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.LockedGrey
import com.example.ui.theme.PrimaryContainerDark
import com.example.ui.theme.PrimaryContainerLight
import com.example.ui.theme.ProgressTrackDark
import com.example.ui.theme.ProgressTrackLight
import com.example.ui.theme.SecondaryContainerDark
import com.example.ui.theme.SecondaryContainerLight

private fun Int.toBengaliDigits(): String {
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return this.toString().map { if (it in '0'..'9') bengaliDigits[it - '0'] else it }.joinToString("")
}

/**
 * Reusable UI model for any subject's chapter row.
 */
data class CompactSubjectChapter(
    val id: String,
    val number: Int,
    val title: String,
    val topicCount: Int,
    val isLocked: Boolean = false,
    val isCompleted: Boolean = false
)

private data class RealChapterProgress(
    val completedTopics: Int,
    val totalTopics: Int,
    val percent: Int,
    val isCompleted: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subject: SubjectEntity,
    chapters: List<ChapterEntity>,
    topics: List<TopicEntity>,
    questions: List<QuestionEntity>,
    isBengali: Boolean,
    onBack: () -> Unit,
    onOpenChapterDetail: (ChapterEntity) -> Unit,
    onStartAssessment: (AssessmentMode, String, String) -> Unit,
    onLearnTopic: (String, String) -> Unit,
    getTestScore: ((String) -> Int)? = null,
    modifier: Modifier = Modifier,
    viewModel: com.example.ui.viewmodel.DeshExamViewModel? = null
) {
    BackHandler { onBack() }

    var showMockTestsSheet by remember { mutableStateOf(false) }

    val firestoreTestTemplates by (viewModel?.firestoreTestTemplates?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val testScoresVersion by (viewModel?.testScoresVersion?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(0) })

    LaunchedEffect(subject.id) {
        viewModel?.fetchFirestoreTestTemplates(subject.classId, subject.id)
    }

    val attachedFirestoreTests = remember(firestoreTestTemplates, subject) {
        firestoreTestTemplates.filter { test ->
            val sId = subject.id.lowercase().trim()
            val sCode = subject.code.lowercase().trim()
            val testSubId = (test.subjectId ?: "").lowercase().trim()
            val testId = test.id.lowercase().trim()

            val matchesDirectSubject = testSubId.isNotBlank() && (
                testSubId == sId ||
                    testSubId == sCode ||
                    testSubId.contains(sId) ||
                    sId.contains(testSubId) ||
                    (sCode.length > 2 && testSubId.contains(sCode))
                )
            val matchesTestId = (sId.length > 2 && testId.contains(sId)) ||
                (sCode.length > 2 && testId.contains(sCode))
            val matchesQuestions = test.questions.any { q ->
                val qSub = q.subjectId.lowercase().trim()
                qSub.isNotBlank() && (
                    qSub == sId ||
                        qSub == sCode ||
                        qSub.contains(sId) ||
                        sId.contains(qSub) ||
                        (sCode.length > 2 && qSub.contains(sCode))
                    )
            }

            matchesDirectSubject || matchesTestId || matchesQuestions
        }
    }

    val subjectCodeEnum = remember(subject.code) {
        SubjectCode.values().find { it.id == subject.code } ?: SubjectCode.PHYSICAL_SCIENCE
    }

    val subjectTests = remember(subjectCodeEnum, subject, isBengali) {
        AcademicTestSeriesProvider.getTestsForClassAndSubject(subject.classId, subjectCodeEnum)
    }

    val subjectTitle = remember(subject, isBengali) {
        if (isBengali) {
            subject.nameBengali.ifBlank { subject.name }
        } else {
            subject.nameEnglish.ifBlank { subject.name }
        }
    }

    // Real per-chapter and overall progress from actual scores
    val chapterProgressMap = remember(chapters, topics, testScoresVersion) {
        chapters.associate { chapter ->
            val chTopics = topics.filter { it.chapterId == chapter.id }
            if (chTopics.isNotEmpty()) {
                val completedTopics = chTopics.count { topic ->
                    val s1 = viewModel?.getTopicSetScore(topic.id, 1) ?: -1
                    val s2 = viewModel?.getTopicSetScore(topic.id, 2) ?: -1
                    val mock = viewModel?.getTopicMockScore(topic.id) ?: -1
                    maxOf(s1, s2, mock) >= 60
                }
                val percent = ((completedTopics * 100) / chTopics.size).coerceIn(0, 100)
                chapter.id to RealChapterProgress(
                    completedTopics = completedTopics,
                    totalTopics = chTopics.size,
                    percent = percent,
                    isCompleted = completedTopics == chTopics.size
                )
            } else {
                val s1 = viewModel?.getTopicSetScore(chapter.id, 1) ?: -1
                val s2 = viewModel?.getTopicSetScore(chapter.id, 2) ?: -1
                val mock = viewModel?.getTopicMockScore(chapter.id) ?: -1
                val boss = viewModel?.getTopicBossScore(chapter.id) ?: -1
                val validScores = listOf(s1, s2, mock, boss).filter { it >= 0 }
                val avg = if (validScores.isNotEmpty()) validScores.average().toInt().coerceIn(0, 100) else 0
                chapter.id to RealChapterProgress(
                    completedTopics = 0,
                    totalTopics = 0,
                    percent = avg,
                    isCompleted = avg >= 60
                )
            }
        }
    }

    val totalChaptersCount = chapters.size
    val completedChaptersCount = remember(chapters, chapterProgressMap) {
        chapters.count { chapterProgressMap[it.id]?.isCompleted == true }
    }
    val totalTopicsInSubject = remember(chapters, chapterProgressMap) {
        chapters.sumOf { chapterProgressMap[it.id]?.totalTopics ?: 0 }
    }
    val completedTopicsInSubject = remember(chapters, chapterProgressMap) {
        chapters.sumOf { chapterProgressMap[it.id]?.completedTopics ?: 0 }
    }
    val overallProgressPercent = remember(
        totalTopicsInSubject,
        completedTopicsInSubject,
        totalChaptersCount,
        completedChaptersCount
    ) {
        when {
            totalTopicsInSubject > 0 -> ((completedTopicsInSubject * 100) / totalTopicsInSubject).coerceIn(0, 100)
            totalChaptersCount > 0 -> ((completedChaptersCount * 100) / totalChaptersCount).coerceIn(0, 100)
            else -> 0
        }
    }

    val chapterUiModels = remember(chapters, chapterProgressMap, isBengali) {
        chapters.mapIndexed { idx, chapter ->
            val progress = chapterProgressMap[chapter.id]
            CompactSubjectChapter(
                id = chapter.id,
                number = if (chapter.chapterNumber > 0) chapter.chapterNumber else idx + 1,
                title = if (isBengali) chapter.titleBengali else chapter.titleEnglish,
                topicCount = progress?.totalTopics ?: 0,
                isLocked = false,
                isCompleted = progress?.isCompleted == true
            )
        }
    }

    val chapterEntityById = remember(chapters) { chapters.associateBy { it.id } }

    val subjectArtworkRes = remember(subjectCodeEnum, subject.nameEnglish, subject.nameBengali) {
        subjectArtworkResFor(subjectCodeEnum, subject.nameEnglish, subject.nameBengali)
    }

    CompactSubjectScreenLayout(
        subjectTitle = subjectTitle,
        progressPercentage = overallProgressPercent,
        completedChapters = completedChaptersCount,
        totalChapters = totalChaptersCount,
        chapters = chapterUiModels,
        isBengali = isBengali,
        onBack = onBack,
        onMockTestClick = { showMockTestsSheet = true },
        onChapterClick = { item ->
            chapterEntityById[item.id]?.let { onOpenChapterDetail(it) }
        },
        subjectArtworkRes = subjectArtworkRes,
        modifier = modifier
    )

    if (showMockTestsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMockTestsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            SubjectMockTestsSheetContent(
                subjectId = subject.id,
                subjectTitle = subjectTitle,
                attachedFirestoreTests = attachedFirestoreTests,
                subjectTests = subjectTests,
                isBengali = isBengali,
                getTestScore = getTestScore,
                onStartAssessment = { mode, targetId, title ->
                    showMockTestsSheet = false
                    onStartAssessment(mode, targetId, title)
                },
                onClose = { showMockTestsSheet = false }
            )
        }
    }
}

/**
 * Reusable compact Subject Screen layout driven purely by props.
 * Works across all subjects (Classes 1-12) with consistent lavender-gray canvas (#F6F5FC),
 * crisp white cards (#FFFFFF), subtle lavender borders (#EAE7F7), and deep violet primary (#3B14B9).
 */
@Composable
fun CompactSubjectScreenLayout(
    subjectTitle: String,
    progressPercentage: Int,
    completedChapters: Int,
    totalChapters: Int,
    chapters: List<CompactSubjectChapter>,
    isBengali: Boolean,
    onBack: () -> Unit,
    onMockTestClick: () -> Unit,
    onChapterClick: (CompactSubjectChapter) -> Unit,
    subjectArtworkRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val clampedProgress = progressPercentage.coerceIn(0, 100)
    val cardBorderColor = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    } else {
        CardBorderLavender
    }
    val activeChapterId = remember(chapters) {
        chapters.firstOrNull { !it.isLocked && !it.isCompleted }?.id
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            // 1. Compact Single-Line Deep Violet Top Header
            Surface(
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_indigo_header")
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
                            .testTag("subject_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "পেছনে যান" else "Back",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = subjectTitle,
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
            // 2. Slim Progress & Mock Test Card
            item(key = "progress_summary_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, cardBorderColor),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isDark) 0.dp else 2.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subject_progress_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (subjectArtworkRes != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDark) PrimaryContainerDark else Color(0xFFF3F0FF),
                                    border = BorderStroke(1.dp, cardBorderColor),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = subjectArtworkRes),
                                        contentDescription = subjectTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBengali) {
                                        "অগ্রগতি ${clampedProgress.toBengaliDigits()}%"
                                    } else {
                                        "Progress $clampedProgress%"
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
                                Spacer(modifier = Modifier.height(6.dp))
                                // Thin rounded progress bar (7dp height, full pill radius)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isDark) ProgressTrackDark else ProgressTrackLight)
                                ) {
                                    if (clampedProgress > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(clampedProgress / 100f)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Bottom row: Chapter completion count on left + compact "মক টেস্ট" pill on right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) {
                                    "${completedChapters.toBengaliDigits()}/${totalChapters.toBengaliDigits()} অধ্যায়"
                                } else {
                                    "$completedChapters/$totalChapters chapters"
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

                            Surface(
                                onClick = onMockTestClick,
                                shape = CircleShape,
                                color = if (isDark) PrimaryContainerDark else Color(0xFFF3F0FF),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .testTag("subject_tab_tests")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isBengali) "মক টেস্ট" else "Mock Test",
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

            // 3. Compact Chapter List Section Heading
            item(key = "chapters_section_heading") {
                Text(
                    text = if (isBengali) "অধ্যায়সমূহ" else "Chapters",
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

            if (chapters.isEmpty()) {
                item(key = "chapters_empty_state") {
                    Card(
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, cardBorderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isBengali) "এই বিষয়ের অধ্যায় শীঘ্রই যুক্ত হচ্ছে।" else "Chapters will be added soon.",
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp)
                        )
                    }
                }
            } else {
                items(chapters, key = { it.id }) { chapter ->
                    CompactChapterRow(
                        chapter = chapter,
                        isPrimaryAction = chapter.id == activeChapterId,
                        isBengali = isBengali,
                        isDark = isDark,
                        borderColor = cardBorderColor,
                        onClick = { onChapterClick(chapter) }
                    )
                }
            }
        }
        }
    }
}

private fun subjectArtworkResFor(code: SubjectCode, nameEnglish: String, nameBengali: String): Int {
    val combined = "${code.id} $nameEnglish $nameBengali".lowercase()
    return when {
        combined.contains("grammar") || combined.contains("ব্যাকরণ") -> R.drawable.img_subject_grammar
        combined.contains("bengali") || combined.contains("বাংলা") -> R.drawable.img_subject_bengali
        combined.contains("english") || combined.contains("ইংরেজি") -> R.drawable.img_subject_english
        combined.contains("math") || combined.contains("গণিত") -> R.drawable.img_subject_math
        combined.contains("physic") || combined.contains("ভৌত") || combined.contains("বিজ্ঞান") -> R.drawable.img_subject_physics
        combined.contains("life") || combined.contains("bio") || combined.contains("জীবন") || combined.contains("পরিবেশ") -> R.drawable.img_subject_biology
        combined.contains("history") || combined.contains("ইতিহাস") -> R.drawable.img_subject_history
        combined.contains("geography") || combined.contains("ভূগোল") -> R.drawable.img_subject_geography
        else -> R.drawable.img_subject_books
    }
}

@Composable
private fun CompactChapterRow(
    chapter: CompactSubjectChapter,
    isPrimaryAction: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    borderColor: Color,
    onClick: () -> Unit
) {
    val numberLabel = if (isBengali) chapter.number.toBengaliDigits() else "${chapter.number}"
    val cleanTitle = remember(chapter.title, numberLabel) {
        val trimmed = chapter.title.trim()
        val alreadyNumbered = trimmed.startsWith("$numberLabel.") ||
            trimmed.startsWith("${chapter.number}.")
        if (alreadyNumbered) trimmed else "$numberLabel. $trimmed"
    }
    val topicSubtitle = when {
        chapter.topicCount > 0 -> {
            if (isBengali) "${chapter.topicCount.toBengaliDigits()}টি টপিক"
            else if (chapter.topicCount == 1) "1 topic" else "${chapter.topicCount} topics"
        }
        else -> if (isBengali) "অধ্যায় $numberLabel" else "Chapter $numberLabel"
    }

    val badgeBg = when {
        chapter.isCompleted -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
        else -> if (isDark) PrimaryContainerDark else PrimaryContainerLight
    }
    val badgeTint = when {
        chapter.isCompleted -> CorrectGreen
        else -> if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (chapter.isCompleted) CorrectGreen.copy(alpha = 0.35f) else borderColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDark) 0.dp else 1.5.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Small circular chapter number badge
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

            // Middle: Bengali chapter title + compact topic count subtitle
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = cleanTitle,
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
                    if (chapter.isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = if (isBengali) "সম্পূর্ণ" else "Completed",
                            tint = CorrectGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = topicSubtitle,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = if (chapter.isCompleted) {
                            CorrectGreen
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right: Compact pill button ("শুরু") — clearly distinguishes locked vs unlocked
            ChapterActionPill(
                isLocked = false,
                isCompleted = chapter.isCompleted,
                isPrimaryAction = isPrimaryAction,
                isBengali = isBengali,
                isDark = isDark,
                onClick = onClick,
                modifier = Modifier.testTag("chapter_open_btn_${chapter.id}")
            )
        }
    }
}

@Composable
private fun ChapterActionPill(
    isLocked: Boolean,
    isCompleted: Boolean,
    isPrimaryAction: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = when {
        isPrimaryAction -> MaterialTheme.colorScheme.primary
        isCompleted -> if (isDark) SecondaryContainerDark else SecondaryContainerLight
        else -> if (isDark) PrimaryContainerDark else Color(0xFFF3F0FF)
    }
    val contentColor = when {
        isPrimaryAction -> MaterialTheme.colorScheme.onPrimary
        isCompleted -> CorrectGreen
        else -> if (isDark) PrimaryContainerLight else MaterialTheme.colorScheme.primary
    }
    val borderStroke = when {
        isPrimaryAction -> null
        isCompleted -> BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.4f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    }

    val label = when {
        isCompleted -> if (isBengali) "রিভিশন" else "Review"
        else -> if (isBengali) "শুরু" else "Start"
    }

    Surface(
        onClick = onClick,
        enabled = true,
        shape = CircleShape,
        color = containerColor,
        border = borderStroke,
        modifier = modifier.heightIn(min = 34.dp)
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
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SubjectMockTestsSheetContent(
    subjectId: String,
    subjectTitle: String,
    attachedFirestoreTests: List<FirestoreTestTemplate>,
    subjectTests: List<AcademicTestItem>,
    isBengali: Boolean,
    getTestScore: ((String) -> Int)?,
    onStartAssessment: (AssessmentMode, String, String) -> Unit,
    onClose: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val borderColor = if (isDark) MaterialTheme.colorScheme.outlineVariant else CardBorderLavender

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("subject_mock_tests_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Quiz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isBengali) "$subjectTitle • মক টেস্ট" else "$subjectTitle • Mock Tests",
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = if (isBengali) "বন্ধ করুন" else "Close"
                )
            }
        }

        // Direct quick-start full subject mock test button
        Button(
            onClick = {
                onStartAssessment(
                    AssessmentMode.MOCK_TEST,
                    subjectId,
                    if (isBengali) "$subjectTitle পূর্ণাঙ্গ মক টেস্ট" else "$subjectTitle Full Mock Test"
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("subject_quick_full_mock_btn")
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isBengali) "পূর্ণাঙ্গ মক টেস্ট শুরু করুন" else "Start Full Mock Test",
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                ),
                maxLines = 1
            )
        }

        if (attachedFirestoreTests.isNotEmpty() || subjectTests.isNotEmpty()) {
            HorizontalDivider(color = borderColor)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                if (attachedFirestoreTests.isNotEmpty()) {
                    items(attachedFirestoreTests, key = { it.id }) { test ->
                        MockTestSheetRow(
                            title = test.title,
                            subtitle = if (isBengali) {
                                "${test.durationMinutes.toBengaliDigits()} মি. • ${test.totalMarks.toBengaliDigits()} নম্বর"
                            } else {
                                "${test.durationMinutes} min • ${test.totalMarks} marks"
                            },
                            isUnlocked = true,
                            isPassed = false,
                            buttonLabel = if (isBengali) "শুরু" else "Start",
                            borderColor = borderColor,
                            isDark = isDark,
                            onClick = {
                                onStartAssessment(AssessmentMode.MOCK_TEST, test.id, test.title)
                            }
                        )
                    }
                }

                itemsIndexed(subjectTests, key = { _, item -> item.id }) { testIdx, test ->
                    val isMock = test.type == TestType.MOCK_TEST
                    val prevTest = if (testIdx > 0) subjectTests[testIdx - 1] else null
                    val prevScore = if (prevTest != null && getTestScore != null) getTestScore(prevTest.id) else 100
                    val isUnlocked = testIdx == 0 || prevScore >= 60
                    val myScore = if (getTestScore != null) getTestScore(test.id) else -1
                    val isPassed = myScore >= 60

                    val subtitle = when {
                        !isUnlocked -> if (isBengali) "পূর্ববর্তী টেস্টে ৬০% প্রয়োজন" else "Need 60% in previous test"
                        myScore >= 0 -> if (isBengali) "স্কোর: ${myScore.toBengaliDigits()}%" else "Score: $myScore%"
                        else -> test.description
                    }
                    val btnLabel = when {
                        !isUnlocked -> if (isBengali) "লক" else "Lock"
                        myScore >= 0 -> if (isBengali) "পুনরায়" else "Retake"
                        else -> if (isBengali) "শুরু" else "Start"
                    }

                    MockTestSheetRow(
                        title = test.title,
                        subtitle = subtitle,
                        isUnlocked = isUnlocked,
                        isPassed = isPassed,
                        buttonLabel = btnLabel,
                        borderColor = borderColor,
                        isDark = isDark,
                        onClick = {
                            onStartAssessment(
                                if (isMock) AssessmentMode.MOCK_TEST else AssessmentMode.BOSS_BATTLE,
                                subjectId,
                                test.title
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MockTestSheetRow(
    title: String,
    subtitle: String,
    isUnlocked: Boolean,
    isPassed: Boolean,
    buttonLabel: String,
    borderColor: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPassed) CorrectGreen.copy(alpha = 0.4f) else borderColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = true, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 2,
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
                onClick = onClick,
                enabled = true,
                shape = CircleShape,
                color = if (isDark) PrimaryContainerDark else Color(0xFFF3F0FF),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                                        Text(
                        text = buttonLabel,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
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
