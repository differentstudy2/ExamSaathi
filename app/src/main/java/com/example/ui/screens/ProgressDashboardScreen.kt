package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.data.local.ChapterEntity
import com.example.data.model.AcademicClassProvider
import com.example.data.model.SubjectItem
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.viewmodel.DeshExamViewModel

private fun progressSubjectDrawableRes(subjectId: String, subjectName: String): Int {
    val key = "${subjectId.lowercase()} ${subjectName.lowercase()}"
    return when {
        key.contains("grammar") || key.contains("ব্যাকরণ") -> R.drawable.img_subject_grammar
        key.contains("bengali") || key.contains("bangla") || key.contains("বাংলা") -> R.drawable.img_subject_bengali
        key.contains("english") || key.contains("ইংরেজি") -> R.drawable.img_subject_english
        key.contains("math") || key.contains("গণিত") -> R.drawable.img_subject_math
        key.contains("phys") || key.contains("ভৌত") || key.contains("science") || key.contains("বিজ্ঞান") -> R.drawable.img_subject_physics
        key.contains("bio") || key.contains("life") || key.contains("জীবন") -> R.drawable.img_subject_biology
        key.contains("hist") || key.contains("ইতিহাস") -> R.drawable.img_subject_history
        key.contains("geo") || key.contains("ভূগোল") -> R.drawable.img_subject_geography
        else -> R.drawable.img_subject_books
    }
}

private fun Int.formatProgressNum(isBengali: Boolean): String =
    if (isBengali) this.toBengaliDigits() else this.toString()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressDashboardScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liveSubjects by viewModel.subjects.collectAsStateWithLifecycle()
    val liveChapters by viewModel.chapters.collectAsStateWithLifecycle()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()

    var expandedSubjectId by remember { mutableStateOf<String?>(null) }
    // 0 = All, 1 = In Progress / Remaining, 2 = Completed
    var selectedFilter by remember { mutableIntStateOf(0) }

    val colorScheme = MaterialTheme.colorScheme

    val normalizedClassId = remember(profile.classId) {
        AcademicClassProvider.normalizeToWbbseClassId(profile.classId)
    }
    val activeClassName = remember(normalizedClassId, isBengali) {
        val cls = AcademicClassProvider.getClassById(normalizedClassId)
        if (isBengali) cls?.nameBengali ?: "দশম শ্রেণি" else cls?.nameEnglish ?: "Class 10"
    }

    val totalCompleted = remember(liveSubjects) { liveSubjects.sumOf { it.completedChapters } }
    val totalChaptersCount = remember(liveSubjects) { liveSubjects.sumOf { it.totalChapters } }
    val overallFraction = remember(totalCompleted, totalChaptersCount) {
        if (totalChaptersCount > 0) (totalCompleted.toFloat() / totalChaptersCount.toFloat()).coerceIn(0f, 1f) else 0f
    }
    val overallPercent = (overallFraction * 100).toInt().coerceIn(0, 100)
    val avgMastery = remember(liveSubjects) {
        if (liveSubjects.isEmpty()) 0 else liveSubjects.map { it.masteryPercentage }.average().toInt().coerceIn(0, 100)
    }

    val completedSubjectsCount = remember(liveSubjects) {
        liveSubjects.count { it.totalChapters > 0 && it.completedChapters >= it.totalChapters }
    }
    val remainingSubjectsCount = remember(liveSubjects) {
        liveSubjects.count { it.totalChapters == 0 || it.completedChapters < it.totalChapters }
    }

    val filteredSubjects = remember(liveSubjects, selectedFilter) {
        when (selectedFilter) {
            1 -> liveSubjects.filter { it.totalChapters == 0 || it.completedChapters < it.totalChapters }
            2 -> liveSubjects.filter { it.totalChapters > 0 && it.completedChapters >= it.totalChapters }
            else -> liveSubjects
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
                                text = if (isBengali) "অগ্রগতি ড্যাশবোর্ড" else "Progress Dashboard",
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
                                    "$activeClassName • সিলেবাস ও প্রস্তুতি"
                                } else {
                                    "$activeClassName • Syllabus & Mastery"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("progress_back_btn")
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("progress_dashboard_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Clean SaaS Overview Card (Syllabus Ring + 3 Real KPI Metrics)
                item(key = "overview_card") {
                    ProgressOverviewCard(
                        overallFraction = overallFraction,
                        overallPercent = overallPercent,
                        totalCompleted = totalCompleted,
                        totalChapters = totalChaptersCount,
                        avgMastery = avgMastery,
                        totalQuestions = profile.totalQuestionsAnswered,
                        overallAccuracy = profile.overallAccuracy,
                        currentStreak = profile.currentStreak,
                        isBengali = isBengali
                    )
                }

                // 2. Section Header + Filter Pills
                item(key = "subjects_header") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) "বিষয়ভিত্তিক সিলেবাস অগ্রগতি" else "Subject Syllabus Progress",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = colorScheme.onBackground
                            )
                            Text(
                                text = if (isBengali) "ট্যাপ করে অধ্যায় দেখুন" else "Tap to checklist",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val filters = listOf(
                                Triple(
                                    0,
                                    if (isBengali) "সবগুলো (${liveSubjects.size.formatProgressNum(true)})" else "All (${liveSubjects.size})",
                                    "progress_filter_all"
                                ),
                                Triple(
                                    1,
                                    if (isBengali) "বাকি (${remainingSubjectsCount.formatProgressNum(true)})" else "In Progress ($remainingSubjectsCount)",
                                    "progress_filter_remaining"
                                ),
                                Triple(
                                    2,
                                    if (isBengali) "সম্পন্ন (${completedSubjectsCount.formatProgressNum(true)})" else "Done ($completedSubjectsCount)",
                                    "progress_filter_done"
                                )
                            )
                            items(filters, key = { it.first }) { (index, label, tag) ->
                                val isSelected = selectedFilter == index
                                Surface(
                                    onClick = { selectedFilter = index },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isSelected) colorScheme.primary else colorScheme.surface,
                                    border = if (isSelected) null else BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    modifier = Modifier.testTag(tag)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Interactive Subject Progress Cards
                if (filteredSubjects.isEmpty()) {
                    item(key = "empty_subjects") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = if (selectedFilter == 2) {
                                        if (isBengali) "এখনও কোনো বিষয় ১০০% সম্পন্ন হয়নি" else "No subjects 100% completed yet"
                                    } else {
                                        if (isBengali) "কোনো বিষয় পাওয়া যায়নি" else "No subjects found"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBengali) {
                                        "যেকোনো বিষয়ে ট্যাপ করে সম্পন্ন অধ্যায়গুলো চিহ্নিত করুন।"
                                    } else {
                                        "Tap any subject card to mark chapters complete."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredSubjects, key = { it.id }) { subject ->
                        val isExpanded = expandedSubjectId == subject.id
                        val subjectChapters = remember(liveChapters, subject.id) {
                            liveChapters.filter { it.subjectId == subject.id }
                        }

                        SubjectProgressSaaSCard(
                            subject = subject,
                            isExpanded = isExpanded,
                            chapters = subjectChapters,
                            isBengali = isBengali,
                            onToggleExpand = {
                                expandedSubjectId = if (isExpanded) null else subject.id
                                if (!isExpanded) {
                                    viewModel.selectSubject(subject.id)
                                }
                            },
                            onToggleChapter = { chapter, isDone ->
                                viewModel.toggleChapterCompletion(
                                    chapterId = chapter.id,
                                    currentStatus = isDone,
                                    subjectId = subject.id
                                )
                            }
                        )
                    }
                }

                // 4. Real Subject Mastery Analytics Card (100% backed by liveSubjects + profile.subjectMockScores)
                if (liveSubjects.isNotEmpty()) {
                    item(key = "mastery_analytics") {
                        SubjectMasteryBreakdownCard(
                            subjects = liveSubjects,
                            mockScores = profile.subjectMockScores,
                            isBengali = isBengali
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ProgressOverviewCard(
    overallFraction: Float,
    overallPercent: Int,
    totalCompleted: Int,
    totalChapters: Int,
    avgMastery: Int,
    totalQuestions: Int,
    overallAccuracy: Int,
    currentStreak: Int,
    isBengali: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = overallFraction,
        animationSpec = tween(durationMillis = 500),
        label = "overview_ring_progress"
    )

    val headline = when {
        overallPercent >= 100 -> if (isBengali) "সম্পূর্ণ সিলেবাস শেষ!" else "Full Syllabus Complete!"
        overallPercent >= 80 -> if (isBengali) "প্রায় সম্পূর্ণ প্রস্তুতি" else "Almost Exam Ready"
        overallPercent >= 40 -> if (isBengali) "দারুণ গতিতে এগোচ্ছেন" else "Strong Momentum"
        overallPercent > 0 -> if (isBengali) "ভালো শুরু হয়েছে" else "Great Start"
        else -> if (isBengali) "সিলেবাস প্রস্তুতি শুরু করুন" else "Start Your Syllabus"
    }

    val subtitle = if (isBengali) {
        "মোট ${totalChapters.formatProgressNum(true)}টি অধ্যায়ের মধ্যে ${totalCompleted.formatProgressNum(true)}টি সম্পন্ন হয়েছে"
    } else {
        "${totalCompleted} of $totalChapters chapters completed"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("progress_overview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(64.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        strokeWidth = 6.dp,
                        color = if (overallPercent >= 100) CorrectGreen else colorScheme.primary,
                        trackColor = colorScheme.primaryContainer,
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "${overallPercent.formatProgressNum(isBengali)}%",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        ),
                        color = colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isBengali) "সামগ্রিক সিলেবাস" else "Overall Syllabus",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // 3-Column Clean KPI Summary Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressKpiCell(
                    label = if (isBengali) "সম্পন্ন অধ্যায়" else "Completed",
                    value = "${totalCompleted.formatProgressNum(isBengali)}/${totalChapters.formatProgressNum(isBengali)}",
                    accent = colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(28.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
                ProgressKpiCell(
                    label = if (isBengali) "গড় মাস্টারি" else "Avg Mastery",
                    value = "${avgMastery.formatProgressNum(isBengali)}%",
                    accent = if (avgMastery >= 70) CorrectGreen else colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(28.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
                if (totalQuestions > 0) {
                    ProgressKpiCell(
                        label = if (isBengali) "সঠিকতা" else "Accuracy",
                        value = "${overallAccuracy.formatProgressNum(isBengali)}%",
                        accent = if (overallAccuracy >= 75) CorrectGreen else colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    ProgressKpiCell(
                        label = if (isBengali) "স্ট্রিক" else "Streak",
                        value = if (isBengali) "${currentStreak.formatProgressNum(true)} দিন" else "${currentStreak}d",
                        accent = colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressKpiCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SubjectProgressSaaSCard(
    subject: SubjectItem,
    isExpanded: Boolean,
    chapters: List<ChapterEntity>,
    isBengali: Boolean,
    onToggleExpand: () -> Unit,
    onToggleChapter: (ChapterEntity, Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val progressFloat = if (subject.totalChapters > 0) {
        (subject.completedChapters.toFloat() / subject.totalChapters.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val displayPercent = (progressFloat * 100).toInt().coerceIn(0, 100)
    val isComplete = displayPercent >= 100
    val animatedBar by animateFloatAsState(
        targetValue = progressFloat,
        animationSpec = tween(350),
        label = "subject_bar_${subject.id}"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "subject_chevron_${subject.id}"
    )

    val accentColor = if (isComplete) CorrectGreen else colorScheme.primary
    val badgeBg = if (isComplete) CorrectGreen.copy(alpha = 0.12f) else colorScheme.primaryContainer
    val masteryColor = when {
        subject.masteryPercentage >= 75 -> CorrectGreen
        subject.masteryPercentage > 0 -> colorScheme.primary
        else -> colorScheme.onSurfaceVariant
    }

    val subjectTitle = if (isBengali) subject.nameBengali else subject.nameEnglish
    val monogram = subjectTitle.trim().take(1).uppercase()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) accentColor.copy(alpha = 0.75f) else colorScheme.outlineVariant.copy(alpha = 0.65f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("progress_subject_card_${subject.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable Subject Summary Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val subjectArt = remember(subject.id, subjectTitle) {
                            progressSubjectDrawableRes(subject.id, subjectTitle)
                        }
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = subjectArt),
                                contentDescription = subjectTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            if (isComplete) {
                                Surface(
                                    shape = CircleShape,
                                    color = CorrectGreen,
                                    border = BorderStroke(1.5.dp, colorScheme.surface),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(18.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subjectTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subject.textbookName.isNotBlank()) {
                                Text(
                                    text = subject.textbookName,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = if (isBengali) {
                                    "${displayPercent.formatProgressNum(true)}% সম্পূর্ণ"
                                } else {
                                    "$displayPercent% Done"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = if (isBengali) "অধ্যায় তালিকা দেখুন" else "Expand chapters",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(chevronRotation)
                        )
                    }
                }

                // Meta Row + Clean Rounded Capsule Progress Bar (no M3 stop-dot)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBengali) {
                                "${subject.completedChapters.formatProgressNum(true)}/${subject.totalChapters.formatProgressNum(true)} অধ্যায় সম্পন্ন"
                            } else {
                                "${subject.completedChapters}/${subject.totalChapters} Chapters Done"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isBengali) {
                                "মাস্টারি: ${subject.masteryPercentage.formatProgressNum(true)}%"
                            } else {
                                "Mastery: ${subject.masteryPercentage}%"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = masteryColor
                        )
                    }

                    CleanCapsuleProgressBar(
                        progress = animatedBar,
                        fillColor = accentColor,
                        trackColor = colorScheme.surfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }

            // Expandable Chapter Checklist
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isBengali) {
                                "অধ্যায় চেকলিস্ট • ট্যাপ করে সম্পন্ন চিহ্নিত করুন"
                            } else {
                                "Chapter Checklist • Tap to toggle complete"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                        )

                        if (chapters.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = colorScheme.primary
                                )
                            }
                        } else {
                            chapters.forEach { chapter ->
                                val isChapterDone = chapter.bossCompleted || chapter.masteryPercentage >= 100
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colorScheme.surface,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isChapterDone) {
                                            CorrectGreen.copy(alpha = 0.45f)
                                        } else {
                                            colorScheme.outlineVariant.copy(alpha = 0.55f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { onToggleChapter(chapter, isChapterDone) }
                                        .testTag("progress_chapter_row_${chapter.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(
                                                        if (isChapterDone) CorrectGreen.copy(alpha = 0.14f)
                                                        else colorScheme.primaryContainer.copy(alpha = 0.7f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = chapter.chapterNumber.formatProgressNum(isBengali),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = if (isChapterDone) CorrectGreen else colorScheme.primary
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isBengali) chapter.titleBengali else chapter.titleEnglish,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 13.sp
                                                    ),
                                                    color = if (isChapterDone) CorrectGreen else colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val desc = if (isBengali) chapter.descriptionBengali else chapter.descriptionEnglish
                                                if (desc.isNotBlank()) {
                                                    Text(
                                                        text = desc,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                        color = colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isChapterDone) CorrectGreen else Color.Transparent
                                                )
                                                .then(
                                                    if (!isChapterDone) {
                                                        Modifier.background(colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                                    } else {
                                                        Modifier
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isChapterDone) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = if (isBengali) "সম্পন্ন" else "Completed",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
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
        }
    }
}

@Composable
private fun SubjectMasteryBreakdownCard(
    subjects: List<SubjectItem>,
    mockScores: Map<String, Int>,
    isBengali: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val rankedSubjects = remember(subjects) {
        subjects.sortedByDescending { it.masteryPercentage }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag("progress_mastery_breakdown_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isBengali) "বিষয়ভিত্তিক মাস্টারি বিশ্লেষণ" else "Subject Mastery Overview",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = if (isBengali) "তোমার নির্বাচিত শ্রেণির সব বিষয়ের দক্ষতা" else "Performance across your active subjects",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rankedSubjects.forEach { subject ->
                    val scorePercent = subject.masteryPercentage.coerceIn(0, 100)
                    val mockScore = mockScores[subject.id]
                    val barColor = when {
                        scorePercent >= 75 -> CorrectGreen
                        scorePercent > 0 -> colorScheme.primary
                        else -> colorScheme.outlineVariant
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) subject.nameBengali else subject.nameEnglish,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (mockScore != null && mockScore > 0) {
                                    Text(
                                        text = if (isBengali) {
                                            "মক ${mockScore.formatProgressNum(true)}%"
                                        } else {
                                            "Mock $mockScore%"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${scorePercent.formatProgressNum(isBengali)}%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = if (scorePercent >= 75) CorrectGreen else colorScheme.primary
                                )
                            }
                        }

                        CleanCapsuleProgressBar(
                            progress = scorePercent / 100f,
                            fillColor = barColor,
                            trackColor = colorScheme.surfaceVariant.copy(alpha = 0.8f),
                            heightDp = 6
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanCapsuleProgressBar(
    progress: Float,
    fillColor: Color,
    trackColor: Color,
    heightDp: Int = 7
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(fillColor)
            )
        }
    }
}
