package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.*
import com.example.ui.components.BossBattleCard
import com.example.ui.components.InteractiveJourneyMap
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.SubjectRoadmapComponent
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeshExamViewModel

enum class JourneyViewMode {
    ROADMAP,
    ADVENTURE,
    LIST
}

@Composable
fun JourneyMapScreen(
    viewModel: DeshExamViewModel,
    activeSubjectStudents: Map<String, Int>,
    isBengali: Boolean,
    onOpenTopicStudy: (String) -> Unit,
    onStartAssessment: (AssessmentMode, String?, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.goBack() }

    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val selectedSubjectId by viewModel.selectedSubjectId.collectAsStateWithLifecycle()
    val chaptersFlow = remember(selectedSubjectId) { viewModel.repository.getChapters(selectedSubjectId) }
    val chapters by chaptersFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedChapterId by viewModel.selectedChapterId.collectAsStateWithLifecycle()
    val topicsFlow = remember(selectedChapterId) { viewModel.repository.getTopics(selectedChapterId) }
    val topics by topicsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val subjectTopicsFlow = remember(selectedSubjectId) { viewModel.repository.getTopicsForSubject(selectedSubjectId) }
    val subjectTopics by subjectTopicsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val questions by viewModel.questions.collectAsStateWithLifecycle()

    val currentSubject = subjects.find { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val currentChapter = chapters.find { it.id == selectedChapterId } ?: chapters.firstOrNull()
    var viewMode by remember { mutableStateOf(JourneyViewMode.LIST) }

    val recommendedPractices = remember(selectedSubjectId, chapters, subjectTopics) {
        viewModel.repository.getRecommendedPracticesForSubject(selectedSubjectId, chapters, subjectTopics)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("journey_map_screen")
    ) {
        ScreenHeaderBar(
            title = if (isBengali) "লার্নিং রোডম্যাপ" else "Learning Roadmap",
            subtitle = if (isBengali) "${currentSubject?.getTitle(true) ?: ""} অধ্যায় ও বিষয়সমূহ" else "${currentSubject?.getTitle(false) ?: ""} Chapters & Topics",
            isBengali = isBengali,
            showBackButton = true,
            onBack = { viewModel.goBack() }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val activeCount = activeSubjectStudents[selectedSubjectId] ?: 0

            // 0. Illustrated Editorial Journey Hero Card
            item {
                JourneyHeroBanner(
                    currentSubject = currentSubject,
                    chaptersCount = chapters.size,
                    activeCount = activeCount,
                    isBengali = isBengali,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            // Active Count Chip
            if (activeCount > 0) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = CorrectGreen.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CorrectGreen))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBengali) "${activeCount.toBengaliDigits()} জন শিক্ষার্থী এখন এই বিষয়টি পড়ছেন" else "$activeCount students studying now",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = CorrectGreen
                                )
                            }
                        }
                    }
                }
            }

            // 1. Subject Selector
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(subjects) { subject ->
                            val isSelected = subject.id == selectedSubjectId
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    viewModel.selectSubject(subject.id)
                                },
                                label = {
                                    Text(
                                        text = subject.getTitle(isBengali),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = com.example.ui.components.SubjectSvgIconProvider.getIconForSubjectCode(subject.code),
                                        contentDescription = subject.getTitle(isBengali),
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) Color.White else Color(subject.colorHex)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(subject.colorHex),
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("subject_chip_${subject.id}")
                            )
                        }
                    }
                }
            }

        // 2. Chapter Selector Tabs (Visible when in Chapter Adventure or List mode)
        if (viewMode != JourneyViewMode.ROADMAP && chapters.isNotEmpty()) {
            item {
                ScrollableTabRow(
                    selectedTabIndex = chapters.indexOfFirst { it.id == selectedChapterId }.coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    divider = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    chapters.forEach { chapter ->
                        val isSelected = chapter.id == selectedChapterId
                        Tab(
                            selected = isSelected,
                            onClick = { viewModel.selectChapter(chapter.id) },
                            text = {
                                Text(
                                    text = "অধ্যায় ${chapter.chapterNumber.toBengaliDigits()}: ${chapter.getTitle(true)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("chapter_tab_${chapter.id}")
                        )
                    }
                }
            }
        }

        // View Mode Switcher Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (viewMode) {
                        JourneyViewMode.ROADMAP -> if (isBengali) "রোডম্যাপ" else "Roadmap"
                        JourneyViewMode.ADVENTURE -> if (isBengali) "অধ্যয়ন পথ" else "Path"
                        JourneyViewMode.LIST -> if (isBengali) "অধ্যায় তালিকা" else "Chapters"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("journey_view_mode_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val modeItems = listOf(
                            Triple(JourneyViewMode.ROADMAP, Icons.Default.Map, if (isBengali) "ম্যাপ" else "Map"),
                            Triple(JourneyViewMode.ADVENTURE, Icons.Default.Route, if (isBengali) "পথ" else "Path"),
                            Triple(JourneyViewMode.LIST, Icons.AutoMirrored.Filled.List, if (isBengali) "তালিকা" else "List")
                        )
                        modeItems.forEach { (mode, icon, label) ->
                            val selected = viewMode == mode
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { viewMode = mode }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Main Content
        when (viewMode) {
            JourneyViewMode.ROADMAP -> {
                // Full Visual Learning Roadmap for Selected Subject
                item {
                    currentSubject?.let { subj ->
                        SubjectRoadmapComponent(
                            subject = subj,
                            chapters = chapters,
                            topics = subjectTopics,
                            recommendedPractices = recommendedPractices,
                            isBengali = isBengali,
                            onOpenTopicStudy = onOpenTopicStudy,
                            onStartAssessment = onStartAssessment,
                            questions = questions,
                            viewModel = viewModel
                        )
                    }
                }
            }

            JourneyViewMode.ADVENTURE -> {
                // Chapter Header Card
                item {
                    currentChapter?.let { ch ->
                        ChapterBannerCard(
                            chapter = ch,
                            isBengali = isBengali,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                if (currentChapter != null) {
                    // Interactive Adventure Path with Unlockable Nodes
                    item {
                        InteractiveJourneyMap(
                            chapter = currentChapter,
                            topics = topics,
                            isBengali = isBengali,
                            onOpenStudy = onOpenTopicStudy,
                            onStartPractice = { topicId, title ->
                                onStartAssessment(AssessmentMode.PRACTICE, topicId, title)
                            },
                            onStartBossBattle = {
                                onStartAssessment(
                                    AssessmentMode.BOSS_BATTLE,
                                    currentChapter.id,
                                    if (isBengali) "অধ্যায় চ্যালেঞ্জ: ${currentChapter.getTitle(true)}" else "Chapter Boss: ${currentChapter.getTitle(false)}"
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            JourneyViewMode.LIST -> {
                if (chapters.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isBengali) "কোনো অধ্যায় খুঁজে পাওয়া যায়নি।" else "No chapters found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    chapters.forEach { chapter ->
                        val chapterTopics = subjectTopics.filter { it.chapterId == chapter.id }
                        item {
                            val isExpanded = remember { mutableStateOf(true) }
                            com.example.ui.components.ChapterRoadmapCard(
                                chapter = chapter,
                                topics = chapterTopics,
                                subjectColorHex = currentSubject?.colorHex ?: 0xFF4F46E5,
                                isBengali = isBengali,
                                isExpanded = isExpanded.value,
                                isLastInList = chapter == chapters.last(),
                                onToggleExpand = { isExpanded.value = !isExpanded.value },
                                onOpenStudy = onOpenTopicStudy,
                                onStartTopicPractice = { topicId, title ->
                                    onStartAssessment(AssessmentMode.PRACTICE, topicId, title)
                                },
                                onStartBossBattle = { },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                questions = questions,
                                viewModel = viewModel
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
fun ChapterBannerCard(
    chapter: ChapterItem,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.3f
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFEEF2FF)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) Color(0xFF334155) else Color(0xFFC7D2FE)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chapter_banner_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PrimaryIndigo
                ) {
                    Text(
                        text = "অধ্যায় ${chapter.chapterNumber.toBengaliDigits()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = if (chapter.totalTopics > 0) {
                        if (isBengali) "${chapter.completedTopics.toBengaliDigits()}/${chapter.totalTopics.toBengaliDigits()} টপিক সম্পন্ন"
                        else "${chapter.completedTopics}/${chapter.totalTopics} topics done"
                    } else {
                        if (isBengali) "কুইজ টেস্ট ও প্রস্তুতি" else "Quiz & Practice"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF4338CA)
                )
            }

            Text(
                text = chapter.getTitle(isBengali),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isDark) Color.White else Color(0xFF1E1B4B)
            )

            Text(
                text = chapter.getDescription(isBengali),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF3730A3)
            )

            LinearProgressIndicator(
                progress = { chapter.masteryPercentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (chapter.bossCompleted) CorrectGreen else PrimaryIndigo,
                trackColor = if (isDark) Color(0xFF334155) else Color(0xFFE0E7FF)
            )
        }
    }
}

@Composable
fun TopicNodeCard(
    topic: TopicItem,
    isBengali: Boolean,
    onOpenStudy: () -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMastered = topic.masteryPercentage >= 80
    val isLocked = false
    val isDark = MaterialTheme.colorScheme.background.red < 0.3f

    val cardBg = when {
        isMastered -> if (isDark) Color(0xFF022C22) else Color(0xFFECFDF5)
        else -> if (isDark) Color(0xFF1E293B) else Color.White
    }

    val cardBorder = when {
        isMastered -> if (isDark) Color(0xFF059669) else Color(0xFFA7F3D0)
        else -> if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
    }

    val titleColor = when {
        isMastered -> if (isDark) Color(0xFFA7F3D0) else Color(0xFF065F46)
        else -> if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    }

    val subtitleColor = when {
        isMastered -> if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
        else -> if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("topic_node_${topic.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Milestone Node Icon Circle
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isMastered -> if (isDark) Color(0xFF065F46) else Color(0xFFD1FAE5)
                            else -> if (isDark) Color(0xFF312E81) else Color(0xFFEEF2FF)
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = when {
                            isMastered -> CorrectGreen
                            else -> PrimaryIndigo
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isMastered) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Mastered",
                        tint = if (isDark) Color(0xFFA7F3D0) else CorrectGreen,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = if (isDark) Color(0xFF818CF8) else PrimaryIndigo,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.getTitle(isBengali),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = titleColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${topic.questionCount.toBengaliDigits()}টি প্রশ্ন • মাস্টারি ${topic.masteryPercentage.toBengaliDigits()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor
                )

                if (!isLocked) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenStudy,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF818CF8) else PrimaryIndigo.copy(alpha = 0.6f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isDark) Color(0xFF818CF8) else PrimaryIndigo
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("study_topic_btn_${topic.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = "Learn",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "পড়ুন",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            )
                        }

                        Button(
                            onClick = onStartPractice,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryIndigo,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("practice_topic_btn_${topic.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Practice",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "অনুশীলন",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BossBattleCitadelCard(
    chapter: ChapterItem,
    isBengali: Boolean,
    onStartBossBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlocked = true
    val isCompleted = chapter.bossCompleted
    val isDark = MaterialTheme.colorScheme.background.red < 0.45f

    run {
        BossBattleCard(
            bossName = "অধ্যায় বস: ${chapter.getTitle(true)}",
            chapterTitle = "অধ্যায় মাস্টারি দুর্গ",
            bossMaxHp = 1000,
            bossCurrentHp = if (isCompleted) 0 else 1000,
            playerMaxHp = 100,
            playerCurrentHp = 100,
            questionsCount = 8,
            questionsCompleted = if (isCompleted) 8 else 0,
            isBengali = isBengali,
            isDefeated = isCompleted,
            onStartBattle = onStartBossBattle,
            modifier = modifier
        )
    }
}

@DrawableRes
private fun journeySubjectDrawableRes(code: SubjectCode?): Int = when (code) {
    SubjectCode.BENGALI -> R.drawable.img_subject_bengali
    SubjectCode.ENGLISH -> R.drawable.img_subject_english
    SubjectCode.MATHEMATICS -> R.drawable.img_subject_math
    SubjectCode.PHYSICAL_SCIENCE -> R.drawable.img_subject_physics
    SubjectCode.LIFE_SCIENCE -> R.drawable.img_subject_biology
    SubjectCode.HISTORY -> R.drawable.img_subject_history
    SubjectCode.GEOGRAPHY -> R.drawable.img_subject_geography
    else -> R.drawable.img_subject_books
}

@Composable
fun JourneyHeroBanner(
    currentSubject: SubjectItem?,
    chaptersCount: Int,
    activeCount: Int,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val mastery = (currentSubject?.masteryPercentage ?: 0).coerceIn(0, 100)
    val colorScheme = MaterialTheme.colorScheme
    val subName = currentSubject?.getTitle(isBengali) ?: (if (isBengali) "সকল বিষয়" else "All Subjects")

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = journeySubjectDrawableRes(currentSubject?.code)),
                    contentDescription = subName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(15.dp))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isBengali) "পশ্চিমবঙ্গ পর্ষদ পাঠ্যক্রম" else "WB Board Syllabus",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = subName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (isBengali) {
                            "${chaptersCount.toBengaliDigits()}টি অধ্যায় • ধাপে ধাপে অনুশীলন"
                        } else {
                            "$chaptersCount chapters • Step-by-step practice"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { (mastery.toFloat() / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = colorScheme.primary,
                        trackColor = colorScheme.primaryContainer,
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        strokeWidth = 5.dp
                    )
                    Text(
                        text = if (isBengali) "${mastery.toBengaliDigits()}%" else "$mastery%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroFeaturePill(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    text = if (isBengali) "${chaptersCount.toBengaliDigits()}টি অধ্যায়" else "$chaptersCount Chapters"
                )
                if (activeCount > 0) {
                    HeroFeaturePill(
                        icon = Icons.Default.Groups,
                        text = if (isBengali) "${activeCount.toBengaliDigits()} জন সক্রিয়" else "$activeCount Active"
                    )
                }
                HeroFeaturePill(
                    icon = Icons.Default.CheckCircle,
                    text = if (isBengali) "মাস্টারি ট্র্যাকিং" else "Mastery Track"
                )
            }
        }
    }
}

@Composable
private fun HeroFeaturePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
