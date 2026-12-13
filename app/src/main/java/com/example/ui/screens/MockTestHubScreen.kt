package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.firestore.FirestoreTestTemplate
import com.example.data.model.AcademicClassProvider
import com.example.data.model.AcademicTestItem
import com.example.data.model.AcademicTestSeriesProvider
import com.example.data.model.AssessmentMode
import com.example.data.model.SubjectItem
import com.example.data.model.TestType
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ExamRose
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.TertiaryAmber
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel

private fun Int.toBengaliDigits(): String {
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return this.toString().map { if (it in '0'..'9') bengaliDigits[it - '0'] else it }.joinToString("")
}

private data class ClassExamSpec(
    val fullMarks: Int,
    val durationBengali: String,
    val durationEnglish: String,
    val term1Marks: Int,
    val term2Marks: Int,
    val term3Marks: Int
)

private fun getClassExamSpec(classNumber: Int): ClassExamSpec = when {
    classNumber <= 7 -> ClassExamSpec(
        fullMarks = 50,
        durationBengali = "১ ঘ. ৩০ মি.",
        durationEnglish = "1h 30m",
        term1Marks = 15,
        term2Marks = 25,
        term3Marks = 50
    )
    classNumber == 8 -> ClassExamSpec(
        fullMarks = 70,
        durationBengali = "২ ঘ. ৩০ মি.",
        durationEnglish = "2h 30m",
        term1Marks = 15,
        term2Marks = 25,
        term3Marks = 70
    )
    else -> ClassExamSpec(
        fullMarks = 90,
        durationBengali = "৩ ঘ. ১৫ মি.",
        durationEnglish = "3h 15m",
        term1Marks = 40,
        term2Marks = 40,
        term3Marks = 90
    )
}

private fun matchesClassIdFlexible(templateClassId: String, activeClassId: String, classNumber: Int): Boolean {
    val tpl = templateClassId.lowercase().trim()
    val active = activeClassId.lowercase().trim()
    if (tpl.isBlank() || tpl == "all" || tpl == active) return true
    val numStr = classNumber.toString()
    return tpl == numStr ||
        tpl == "class_$numStr" ||
        tpl.startsWith("class_${numStr}_") ||
        tpl.endsWith("_$numStr")
}

private fun matchesSubjectFlexible(test: FirestoreTestTemplate, subject: SubjectItem): Boolean {
    val sId = subject.id.lowercase().trim()
    val sCode = subject.code.id.lowercase().trim()
    val testSubId = (test.subjectId ?: "").lowercase().trim()
    val testId = test.id.lowercase().trim()

    val matchesDirect = testSubId.isNotBlank() && (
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
    return matchesDirect || matchesTestId || matchesQuestions
}

private fun SubjectItem.localizedTitle(isBengali: Boolean): String =
    if (isBengali) nameBengali.ifBlank { displayName } else nameEnglish.ifBlank { displayName }

private data class HubMockTestEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val subjectName: String,
    val subject: SubjectItem?,
    val subjectIndex: Int,
    val isCloud: Boolean,
    val isMockType: Boolean,
    val questionCount: Int,
    val durationMinutes: Int,
    val badgeText: String,
    val launchTargetId: String?
)

@Composable
fun MockTestHubScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onStartMockTest: (AssessmentMode, String?, String?) -> Unit,
    onOpenSubjectDetail: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val studentProfile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val firestoreTestTemplates by viewModel.firestoreTestTemplates.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.fetchFirestoreTestTemplates()
    }

    val subjectMockScores = studentProfile.subjectMockScores
    var activeTermDialog by remember { mutableStateOf<String?>(null) }
    var selectedSubjectForSheet by remember { mutableStateOf<SubjectItem?>(null) }
    var selectedTestFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Mock Tests, 2 = Unit Tests
    var showAllSeriesTests by remember { mutableStateOf(false) }

    val studentClassId = studentProfile.classId.ifBlank { "class_10_wbbse" }
    val currentClass = remember(studentClassId) {
        AcademicClassProvider.ALL_CLASSES.find { it.id == studentClassId }
    }
    val classNumber = currentClass?.classNumber ?: 10
    val className = if (isBengali) {
        currentClass?.nameBengali ?: "দশম শ্রেণি"
    } else {
        currentClass?.nameEnglish ?: "Class 10"
    }
    val examSpec = remember(classNumber) { getClassExamSpec(classNumber) }

    val filteredFirestoreTemplates = remember(firestoreTestTemplates, studentClassId, classNumber) {
        firestoreTestTemplates.filter { matchesClassIdFlexible(it.classId, studentClassId, classNumber) }
    }

    val attemptedCount = remember(subjects, subjectMockScores) {
        subjects.count { (subjectMockScores[it.id] ?: 0) > 0 }
    }

    // Build ready-to-take mock tests list combining Firestore cloud templates + board test series
    val allHubMockTests = remember(filteredFirestoreTemplates, subjects, studentClassId, isBengali) {
        val list = mutableListOf<HubMockTestEntry>()

        // 1. Cloud Firestore mock tests first
        filteredFirestoreTemplates.forEachIndexed { idx, tpl ->
            val matchedSubject = subjects.firstOrNull { matchesSubjectFlexible(tpl, it) }
            val matchedIndex = matchedSubject?.let { subjects.indexOf(it).coerceAtLeast(0) } ?: idx
            val qCount = tpl.questionCount.coerceAtLeast(tpl.questions.size).coerceAtLeast(10)
            list.add(
                HubMockTestEntry(
                    id = "cloud_${tpl.id}",
                    title = tpl.title,
                    subtitle = if (isBengali) {
                        "${qCount.toBengaliDigits()}টি প্রশ্ন • ${tpl.durationMinutes.toBengaliDigits()} মি. • ${tpl.totalMarks.toBengaliDigits()} নম্বর"
                    } else {
                        "$qCount Qs • ${tpl.durationMinutes} min • ${tpl.totalMarks} Marks"
                    },
                    subjectName = matchedSubject?.localizedTitle(isBengali)
                        ?: if (isBengali) "বোর্ড মডেল" else "Board Model",
                    subject = matchedSubject,
                    subjectIndex = matchedIndex,
                    isCloud = true,
                    isMockType = true,
                    questionCount = qCount,
                    durationMinutes = tpl.durationMinutes,
                    badgeText = if (isBengali) "ক্লাউড মক" else "Cloud",
                    launchTargetId = tpl.id
                )
            )
        }

        // 2. Structured Board Mock & Unit Test Series mapped to active class subjects
        val subjectByCode = subjects.associateBy { it.code }
        val seriesAddedIds = mutableSetOf<String>()
        subjects.forEachIndexed { subIdx, subject ->
            val subSeries = AcademicTestSeriesProvider.getTestsForClassAndSubject(studentClassId, subject.code)
            subSeries.forEach { item ->
                if (seriesAddedIds.add("${subject.id}_${item.id}")) {
                    val isMock = item.type == TestType.MOCK_TEST
                    val cleanTitle = (if (isBengali) item.titleBengali else item.titleEnglish)
                        .replace("🏆", "")
                        .trim()
                    list.add(
                        HubMockTestEntry(
                            id = "${subject.id}_${item.id}",
                            title = cleanTitle,
                            subtitle = if (isBengali) {
                                "${item.questionCount.toBengaliDigits()}টি প্রশ্ন • ${item.timeLimitMinutes.toBengaliDigits()} মি."
                            } else {
                                "${item.questionCount} Qs • ${item.timeLimitMinutes} min"
                            },
                            subjectName = subject.localizedTitle(isBengali),
                            subject = subject,
                            subjectIndex = subIdx,
                            isCloud = false,
                            isMockType = isMock,
                            questionCount = item.questionCount,
                            durationMinutes = item.timeLimitMinutes,
                            badgeText = if (isMock) {
                                if (isBengali) "মডেল মক" else "Mock Test"
                            } else {
                                if (isBengali) "ইউনিট টেস্ট" else "Unit Test"
                            },
                            launchTargetId = subject.id
                        )
                    )
                }
            }
        }

        // Fallback if subjects list is empty
        if (list.isEmpty() && subjectByCode.isEmpty()) {
            AcademicTestSeriesProvider.ALL_ACADEMIC_TESTS.take(6).forEachIndexed { idx, item ->
                val isMock = item.type == TestType.MOCK_TEST
                list.add(
                    HubMockTestEntry(
                        id = item.id,
                        title = (if (isBengali) item.titleBengali else item.titleEnglish).replace("🏆", "").trim(),
                        subtitle = if (isBengali) {
                            "${item.questionCount.toBengaliDigits()}টি প্রশ্ন • ${item.timeLimitMinutes.toBengaliDigits()} মি."
                        } else {
                            "${item.questionCount} Qs • ${item.timeLimitMinutes} min"
                        },
                        subjectName = if (isBengali) item.subjectCode.displayName else item.subjectCode.nameEnglish,
                        subject = null,
                        subjectIndex = idx,
                        isCloud = false,
                        isMockType = isMock,
                        questionCount = item.questionCount,
                        durationMinutes = item.timeLimitMinutes,
                        badgeText = if (isMock) {
                            if (isBengali) "মডেল মক" else "Mock Test"
                        } else {
                            if (isBengali) "ইউনিট টেস্ট" else "Unit Test"
                        },
                        launchTargetId = null
                    )
                )
            }
        }

        // Prioritize cloud tests, then full Mock Tests, then Unit Tests
        list.sortedWith(
            compareByDescending<HubMockTestEntry> { it.isCloud }
                .thenByDescending { it.isMockType }
        )
    }

    val displayedHubTests = remember(allHubMockTests, selectedTestFilter) {
        when (selectedTestFilter) {
            1 -> allHubMockTests.filter { it.isMockType }
            2 -> allHubMockTests.filter { !it.isMockType }
            else -> allHubMockTests
        }
    }

    val visibleSeriesTests = remember(displayedHubTests, showAllSeriesTests) {
        if (showAllSeriesTests) displayedHubTests else displayedHubTests.take(6)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("mock_test_hub_screen")
    ) {
        ScreenHeaderBar(
            title = if (isBengali) "মক টেস্ট কেন্দ্র" else "Mock Test Hub",
            subtitle = if (isBengali) "$className • বোর্ড প্রস্তুতি" else "$className • Board Prep",
            isBengali = isBengali,
            showBackButton = false,
            isVisible = true,
            onBack = { viewModel.goBack() },
            actions = {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PrimaryIndigo.copy(alpha = 0.1f),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = if (isBengali) {
                            "${allHubMockTests.size.toBengaliDigits()}টি টেস্ট"
                        } else {
                            "${allHubMockTests.size} Tests"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryIndigo,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Clean Executive Grand Mock Card
                item(key = "mock_hub_hero") {
                    MockHubHeroCard(
                        className = className,
                        examSpec = examSpec,
                        subjectsCount = subjects.size,
                        attemptedCount = attemptedCount,
                        isBengali = isBengali,
                        onStartGrandMock = {
                            onStartMockTest(
                                AssessmentMode.MOCK_TEST,
                                null,
                                if (isBengali) "$className - পূর্ণাঙ্গ গ্র্যান্ড মক টেস্ট" else "$className - Full Grand Mock Test"
                            )
                        }
                    )
                }

                // 2. Refined Live Mock Arena Row Card
                item(key = "mock_hub_live_arena") {
                    LiveArenaBanner(
                        isBengali = isBengali,
                        onClick = { viewModel.navigateTo(AppScreen.LIVE_MOCK_TEST) }
                    )
                }

                // 3. Summative Evaluations Strip
                item(key = "mock_hub_summative") {
                    SummativeEvaluationsSection(
                        examSpec = examSpec,
                        isBengali = isBengali,
                        onSelectTerm = { termId -> activeTermDialog = termId }
                    )
                }

                // 4. Ready-to-Take Mock Test Series (Cloud + Board Model Tests)
                if (allHubMockTests.isNotEmpty()) {
                    item(key = "mock_hub_series_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isBengali) "মডেল মক টেস্ট তালিকা" else "Model Mock Tests",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = if (isBengali) {
                                            "যেকোনো টেস্টে ট্যাপ করে সরাসরি পরীক্ষা শুরু করুন"
                                        } else {
                                            "Tap any test below to start immediately"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PrimaryIndigo.copy(alpha = 0.10f)
                                ) {
                                    Text(
                                        text = if (isBengali) {
                                            "${displayedHubTests.size.toBengaliDigits()}টি"
                                        } else {
                                            "${displayedHubTests.size}"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryIndigo,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Compact Filter Pills: All / Mock Tests / Unit Tests
                            val filterLabels = if (isBengali) {
                                listOf("সব টেস্ট", "মডেল মক", "ইউনিট টেস্ট")
                            } else {
                                listOf("All Tests", "Model Mocks", "Unit Tests")
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filterLabels.forEachIndexed { idx, label ->
                                    val isSelected = selectedTestFilter == idx
                                    Surface(
                                        onClick = {
                                            selectedTestFilter = idx
                                            showAllSeriesTests = false
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                        ),
                                        modifier = Modifier.testTag("mock_hub_filter_$idx")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(visibleSeriesTests, key = { it.id }) { testEntry ->
                        HubMockTestRowCard(
                            entry = testEntry,
                            isBengali = isBengali,
                            onStart = {
                                onStartMockTest(
                                    AssessmentMode.MOCK_TEST,
                                    testEntry.launchTargetId,
                                    testEntry.title
                                )
                            }
                        )
                    }

                    if (displayedHubTests.size > 6) {
                        item(key = "mock_hub_toggle_more_tests") {
                            OutlinedButton(
                                onClick = { showAllSeriesTests = !showAllSeriesTests },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .testTag("mock_hub_toggle_more_tests_btn")
                            ) {
                                Text(
                                    text = if (showAllSeriesTests) {
                                        if (isBengali) "কম দেখুন" else "Show Less"
                                    } else {
                                        if (isBengali) {
                                            "আরও ${(displayedHubTests.size - 6).toBengaliDigits()}টি মক টেস্ট দেখুন"
                                        } else {
                                            "Show ${displayedHubTests.size - 6} More Mock Tests"
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryIndigo
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (showAllSeriesTests) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Subject-wise Mock Test Section Header
                item(key = "mock_hub_subjects_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isBengali) "বিষয়ভিত্তিক মক টেস্ট" else "Subject-wise Mock Tests",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (isBengali) {
                                    "প্রতিটি বিষয়ের ${examSpec.fullMarks.toBengaliDigits()} নম্বরের বোর্ড মানের টেস্ট ও সেট"
                                } else {
                                    "${examSpec.fullMarks}-mark board standard test & sets per subject"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (attemptedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CorrectGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "${attemptedCount.toBengaliDigits()}/${subjects.size.toBengaliDigits()} সম্পন্ন"
                                    } else {
                                        "$attemptedCount/${subjects.size} Done"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CorrectGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 6. Illustrated Subject-wise Mock Test Cards (clicking opens Mock Test Sets Sheet, NEVER Subject Detail!)
                itemsIndexed(subjects, key = { _, sub -> "hub_sub_${sub.id}" }) { index, sub ->
                    val accent = subjectAccentFor(sub, index)
                    val subjectCloudCount = remember(filteredFirestoreTemplates, sub) {
                        filteredFirestoreTemplates.count { matchesSubjectFlexible(it, sub) }
                    }
                    val subjectSeriesCount = remember(studentClassId, sub.code) {
                        AcademicTestSeriesProvider.getTestsForClassAndSubject(studentClassId, sub.code).size
                    }
                    val totalSetsForSubject = (subjectCloudCount + subjectSeriesCount).coerceAtLeast(1)

                    MockSubjectCard(
                        subject = sub,
                        accent = accent,
                        examSpec = examSpec,
                        totalSetsCount = totalSetsForSubject,
                        userScore = subjectMockScores[sub.id],
                        isBengali = isBengali,
                        onOpenSubjectMockSets = { selectedSubjectForSheet = sub },
                        onStartMock = {
                            onStartMockTest(
                                AssessmentMode.MOCK_TEST,
                                sub.id,
                                if (isBengali) "${sub.nameBengali} পূর্ণাঙ্গ মক টেস্ট" else "${sub.nameEnglish} Full Mock Test"
                            )
                        }
                    )
                }
            }
        }
    }

    // Subject Mock Tests Bottom Sheet (shows all mock sets for the clicked subject)
    val sheetSubject = selectedSubjectForSheet
    if (sheetSubject != null) {
        val sheetSubjectIndex = subjects.indexOfFirst { it.id == sheetSubject.id }.coerceAtLeast(0)
        val sheetAccent = subjectAccentFor(sheetSubject, sheetSubjectIndex)
        val cloudTestsForSubject = remember(filteredFirestoreTemplates, sheetSubject) {
            filteredFirestoreTemplates.filter { matchesSubjectFlexible(it, sheetSubject) }
        }
        val seriesTestsForSubject = remember(studentClassId, sheetSubject.code) {
            AcademicTestSeriesProvider.getTestsForClassAndSubject(studentClassId, sheetSubject.code)
        }

        SubjectMockSetsBottomSheet(
            subject = sheetSubject,
            accent = sheetAccent,
            examSpec = examSpec,
            cloudTests = cloudTestsForSubject,
            seriesTests = seriesTestsForSubject,
            isBengali = isBengali,
            onDismiss = { selectedSubjectForSheet = null },
            onStartFullMock = {
                selectedSubjectForSheet = null
                onStartMockTest(
                    AssessmentMode.MOCK_TEST,
                    sheetSubject.id,
                    if (isBengali) "${sheetSubject.nameBengali} পূর্ণাঙ্গ মক টেস্ট" else "${sheetSubject.nameEnglish} Full Mock Test"
                )
            },
            onStartCloudTest = { tpl ->
                selectedSubjectForSheet = null
                onStartMockTest(AssessmentMode.MOCK_TEST, tpl.id, tpl.title)
            },
            onStartSeriesTest = { item ->
                selectedSubjectForSheet = null
                val title = (if (isBengali) item.titleBengali else item.titleEnglish)
                    .replace("🏆", "")
                    .trim()
                onStartMockTest(AssessmentMode.MOCK_TEST, sheetSubject.id, title)
            }
        )
    }

    if (activeTermDialog != null) {
        SummativeTermBottomSheet(
            termId = activeTermDialog!!,
            className = className,
            examSpec = examSpec,
            isBengali = isBengali,
            onDismiss = { activeTermDialog = null },
            onStartTermMock = { termId, termTitle ->
                activeTermDialog = null
                onStartMockTest(
                    AssessmentMode.MOCK_TEST,
                    termId,
                    "$className - $termTitle"
                )
            }
        )
    }
}

@Composable
private fun HubMockTestRowCard(
    entry: HubMockTestEntry,
    isBengali: Boolean,
    onStart: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accent = entry.subject?.let { subjectAccentFor(it, entry.subjectIndex) }
    val accentTint = accent?.tint ?: PrimaryIndigo

    Surface(
        onClick = onStart,
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hub_mock_test_row_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Editorial Illustration Thumbnail
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = accentTint.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accentTint.copy(alpha = 0.22f)),
                modifier = Modifier.size(48.dp)
            ) {
                if (accent != null) {
                    Image(
                        painter = painterResource(id = accent.illustrationRes),
                        contentDescription = entry.subjectName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (entry.isCloud) Icons.Default.CloudDone else Icons.Default.Quiz,
                            contentDescription = null,
                            tint = accentTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentTint.copy(alpha = if (isDark) 0.22f else 0.11f)
                    ) {
                        Text(
                            text = entry.badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = accentTint,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = entry.subjectName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onStart,
                shape = RoundedCornerShape(10.dp),
                color = accentTint,
                modifier = Modifier.height(34.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isBengali) "শুরু" else "Start",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MockHubHeroCard(
    className: String,
    examSpec: ClassExamSpec,
    subjectsCount: Int,
    attemptedCount: Int,
    isBengali: Boolean,
    onStartGrandMock: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            PrimaryIndigo.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryIndigo.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) "$className • মডেল টেস্ট" else "$className • Model Test",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryIndigo
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = if (isBengali) "পূর্ণমান ${examSpec.fullMarks.toBengaliDigits()}" else "${examSpec.fullMarks} Marks",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (isBengali) "পূর্ণাঙ্গ গ্র্যান্ড মক ও মূল্যায়ন" else "Full Grand Mock & Evaluation",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBengali) {
                            "বোর্ডের নির্ধারিত সময়ে সম্পূর্ণ পাঠ্যক্রমের মক টেস্ট দিয়ে নিজের প্রস্তুতি যাচাই করুন।"
                        } else {
                            "Test your readiness under real board timer conditions across all subjects."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                // Clean 3-column metrics rail
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroStatItem(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            tint = PrimaryIndigo,
                            label = if (isBengali) "${subjectsCount.toBengaliDigits()}টি বিষয়" else "$subjectsCount Subjects",
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatItem(
                            icon = Icons.Default.Schedule,
                            tint = PrimaryIndigo,
                            label = if (isBengali) examSpec.durationBengali else examSpec.durationEnglish,
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatItem(
                            icon = Icons.Default.CheckCircle,
                            tint = CorrectGreen,
                            label = if (isBengali) "${attemptedCount.toBengaliDigits()}টি সম্পন্ন" else "$attemptedCount Done",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Button(
                    onClick = onStartGrandMock,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryIndigo,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hero_grand_mock_cta")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBengali) "গ্র্যান্ড মক টেস্ট শুরু করুন" else "Start Grand Mock Test",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatItem(
    icon: ImageVector,
    tint: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiveArenaBanner(
    isBengali: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_pulse"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        shadowElevation = 0.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("live_mock_test_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(PrimaryIndigo.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = PrimaryIndigo,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isBengali) "সরাসরি মক টেস্ট মঞ্চ" else "Live Mock Arena",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ExamRose.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(ExamRose.copy(alpha = pulseAlpha))
                            )
                            Text(
                                text = if (isBengali) "সরাসরি" else "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = ExamRose
                            )
                        }
                    }
                }
                Text(
                    text = if (isBengali) "সারা বাংলার সময়বদ্ধ পরীক্ষা ও মেধা তালিকা" else "Statewide live timer & merit list",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (isBengali) "সরাসরি মঞ্চে যান" else "Open Live Arena",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SummativeEvaluationsSection(
    examSpec: ClassExamSpec,
    isBengali: Boolean,
    onSelectTerm: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (isBengali) "পর্যায়ক্রমিক মূল্যায়ন" else "Summative Evaluations",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummativeTermCard(
                badge = if (isBengali) "১ম পর্যায়" else "Term 1",
                title = if (isBengali) "প্রথম মূল্যায়ন" else "1st Summative",
                marks = if (isBengali) "পূর্ণমান ${examSpec.term1Marks.toBengaliDigits()}" else "${examSpec.term1Marks} Marks",
                period = if (isBengali) "এপ্রিল – মে" else "Apr – May",
                tag = "summative_1_card",
                onClick = { onSelectTerm("term_1") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            SummativeTermCard(
                badge = if (isBengali) "২য় পর্যায়" else "Term 2",
                title = if (isBengali) "দ্বিতীয় মূল্যায়ন" else "2nd Summative",
                marks = if (isBengali) "পূর্ণমান ${examSpec.term2Marks.toBengaliDigits()}" else "${examSpec.term2Marks} Marks",
                period = if (isBengali) "আগস্ট – সেপ্ট." else "Aug – Sep",
                tag = "summative_2_card",
                onClick = { onSelectTerm("term_2") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            SummativeTermCard(
                badge = if (isBengali) "৩য় পর্যায়" else "Term 3",
                title = if (isBengali) "বার্ষিক পরীক্ষা" else "Final Exam",
                marks = if (isBengali) "পূর্ণমান ${examSpec.term3Marks.toBengaliDigits()}" else "${examSpec.term3Marks} Marks",
                period = if (isBengali) "নভে. – ডিসে." else "Nov – Dec",
                tag = "summative_3_card",
                onClick = { onSelectTerm("term_3") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun SummativeTermCard(
    badge: String,
    title: String,
    marks: String,
    period: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = PrimaryIndigo.copy(alpha = 0.1f)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp
                    ),
                    color = PrimaryIndigo,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    maxLines = 1
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = marks,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                color = PrimaryIndigo,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = period,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MockSubjectCard(
    subject: SubjectItem,
    accent: SubjectStyleAccent,
    examSpec: ClassExamSpec,
    totalSetsCount: Int,
    userScore: Int?,
    isBengali: Boolean,
    onOpenSubjectMockSets: () -> Unit,
    onStartMock: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val hasScore = userScore != null && userScore > 0
    val chaptersCount = if (subject.totalChapters > 0) subject.totalChapters else 8
    val maxMarks = examSpec.fullMarks.coerceAtLeast(1)
    val scorePercent = if (hasScore) ((userScore.toFloat() / maxMarks) * 100).toInt().coerceIn(0, 100) else 0
    val progressFloat = if (hasScore) {
        (userScore.toFloat() / maxMarks).coerceIn(0f, 1f)
    } else {
        (subject.completedChapters.toFloat() / chaptersCount.toFloat()).coerceIn(0f, 1f)
    }

    val ringColor = when {
        hasScore && scorePercent >= 80 -> CorrectGreen
        hasScore && scorePercent >= 50 -> accent.tint
        hasScore -> TertiaryAmber
        progressFloat > 0f -> accent.tint
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = onOpenSubjectMockSets,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.tint.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.tint.copy(alpha = 0.22f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(id = accent.illustrationRes),
                        contentDescription = subject.localizedTitle(isBengali),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isBengali) subject.nameBengali else subject.nameEnglish,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBengali) {
                            "${totalSetsCount.toBengaliDigits()}টি সেট • ${examSpec.fullMarks.toBengaliDigits()} নম্বর • ${examSpec.durationBengali}"
                        } else {
                            "$totalSetsCount Sets • ${examSpec.fullMarks} Marks • ${examSpec.durationEnglish}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (hasScore || progressFloat > 0f) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 3.dp.toPx()
                            drawCircle(
                                color = trackColor,
                                style = Stroke(width = strokeWidth)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progressFloat,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = if (hasScore) userScore.toBengaliDigits() else "${(progressFloat * 100).toInt().toBengaliDigits()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.tint.copy(alpha = 0.11f)
                    ) {
                        Text(
                            text = if (isBengali) "+৫০০ পয়েন্ট" else "+500 XP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = accent.tint,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenSubjectMockSets,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.tint.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = accent.tint
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        tint = accent.tint,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isBengali) "সব সেট (${totalSetsCount.toBengaliDigits()})" else "Sets ($totalSetsCount)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onStartMock,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.tint,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasScore) {
                            if (isBengali) "পুনরায় মক দিন" else "Retake Mock"
                        } else {
                            if (isBengali) "মক শুরু করুন" else "Start Mock"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectMockSetsBottomSheet(
    subject: SubjectItem,
    accent: SubjectStyleAccent,
    examSpec: ClassExamSpec,
    cloudTests: List<FirestoreTestTemplate>,
    seriesTests: List<AcademicTestItem>,
    isBengali: Boolean,
    onDismiss: () -> Unit,
    onStartFullMock: () -> Unit,
    onStartCloudTest: (FirestoreTestTemplate) -> Unit,
    onStartSeriesTest: (AcademicTestItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val subjectTitle = subject.localizedTitle(isBengali)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
                .testTag("subject_mock_sets_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.tint.copy(alpha = 0.25f)),
                    modifier = Modifier.size(46.dp)
                ) {
                    Image(
                        painter = painterResource(id = accent.illustrationRes),
                        contentDescription = subjectTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isBengali) "$subjectTitle — মক টেস্ট সেট" else "$subjectTitle — Mock Test Sets",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBengali) {
                            "পূর্ণমান ${examSpec.fullMarks.toBengaliDigits()} • সময় ${examSpec.durationBengali}"
                        } else {
                            "${examSpec.fullMarks} Marks • ${examSpec.durationEnglish}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent.tint
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBengali) "বন্ধ করুন" else "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Button(
                onClick = onStartFullMock,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent.tint,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBengali) "পূর্ণাঙ্গ বোর্ড মক টেস্ট শুরু করুন" else "Start Full Board Mock Test",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                if (cloudTests.isNotEmpty()) {
                    items(cloudTests, key = { "sheet_cloud_${it.id}" }) { tpl ->
                        val qCount = tpl.questionCount.coerceAtLeast(tpl.questions.size).coerceAtLeast(10)
                        SubjectMockSetRow(
                            title = tpl.title,
                            subtitle = if (isBengali) {
                                "ক্লাউড মক • ${qCount.toBengaliDigits()}টি প্রশ্ন • ${tpl.durationMinutes.toBengaliDigits()} মি."
                            } else {
                                "Cloud Mock • $qCount Qs • ${tpl.durationMinutes} min"
                            },
                            accentTint = accent.tint,
                            isBengali = isBengali,
                            onClick = { onStartCloudTest(tpl) }
                        )
                    }
                }

                items(seriesTests, key = { "sheet_series_${it.id}" }) { item ->
                    val cleanTitle = (if (isBengali) item.titleBengali else item.titleEnglish)
                        .replace("🏆", "")
                        .trim()
                    val typeLabel = if (item.type == TestType.MOCK_TEST) {
                        if (isBengali) "মডেল মক" else "Model Mock"
                    } else {
                        if (isBengali) "ইউনিট টেস্ট" else "Unit Test"
                    }
                    SubjectMockSetRow(
                        title = cleanTitle,
                        subtitle = if (isBengali) {
                            "$typeLabel • ${item.questionCount.toBengaliDigits()}টি প্রশ্ন • ${item.timeLimitMinutes.toBengaliDigits()} মি."
                        } else {
                            "$typeLabel • ${item.questionCount} Qs • ${item.timeLimitMinutes} min"
                        },
                        accentTint = accent.tint,
                        isBengali = isBengali,
                        onClick = { onStartSeriesTest(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectMockSetRow(
    title: String,
    subtitle: String,
    accentTint: Color,
    isBengali: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(9.dp),
                color = accentTint
            ) {
                Text(
                    text = if (isBengali) "শুরু" else "Start",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SummativeTermBottomSheet(
    termId: String,
    className: String,
    examSpec: ClassExamSpec,
    isBengali: Boolean,
    onDismiss: () -> Unit,
    onStartTermMock: (String, String) -> Unit
) {
    val termTitle = when (termId) {
        "term_1" -> if (isBengali) "প্রথম পর্যায়ক্রমিক মূল্যায়ন" else "1st Summative Evaluation"
        "term_2" -> if (isBengali) "দ্বিতীয় পর্যায়ক্রমিক মূল্যায়ন" else "2nd Summative Evaluation"
        else -> if (isBengali) "তৃতীয় / বার্ষিক মূল্যায়ন" else "3rd / Final Evaluation"
    }
    val termMarks = when (termId) {
        "term_1" -> examSpec.term1Marks
        "term_2" -> examSpec.term2Marks
        else -> examSpec.term3Marks
    }
    val termPeriod = when (termId) {
        "term_1" -> if (isBengali) "এপ্রিল – মে • পূর্ণমান ${termMarks.toBengaliDigits()}" else "Apr – May • $termMarks Marks"
        "term_2" -> if (isBengali) "আগস্ট – সেপ্টেম্বর • পূর্ণমান ${termMarks.toBengaliDigits()}" else "Aug – Sep • $termMarks Marks"
        else -> if (isBengali) "নভেম্বর – ডিসেম্বর • পূর্ণমান ${termMarks.toBengaliDigits()}" else "Nov – Dec • $termMarks Marks"
    }
    val focusPoints = when (termId) {
        "term_1" -> listOf(
            if (isBengali) "প্রথম পর্যায়ের পাঠ্য অধ্যায়সমূহের সংক্ষিপ্ত ও বহুনির্বাচনী প্রশ্ন" else "Core chapter MCQs & short questions",
            if (isBengali) "ব্যাকরণ ও মূল ধারণার ভিত্তি যাচাই" else "Fundamentals & concept check",
            if (isBengali) "দ্রুত সময় ব্যবস্থাপনার অনুশীলন" else "Timed exam practice"
        )
        "term_2" -> listOf(
            if (isBengali) "দ্বিতীয় পর্যায়ের গুরুত্বপূর্ণ অধ্যায় ও বিশ্লেষণধর্মী প্রশ্ন" else "Mid-term analytical & application questions",
            if (isBengali) "বোর্ড প্যাটার্ন অনুযায়ী মাঝারি মানের মক টেস্ট" else "Board-pattern practice set",
            if (isBengali) "দুর্বল অধ্যায় চিহ্নিত করার তাৎক্ষণিক ফলাফল" else "Instant accuracy & weakness breakdown"
        )
        else -> listOf(
            if (isBengali) "সম্পূর্ণ বার্ষিক পাঠ্যক্রমের সমন্বিত বোর্ড মডেল টেস্ট" else "Complete annual syllabus model test",
            if (isBengali) "চূড়ান্ত পরীক্ষার পূর্ণাঙ্গ অনুশীলন" else "Final exam full-length practice",
            if (isBengali) "বিস্তারিত উত্তর বিশ্লেষণ ও ফলাফল সংরক্ষণ" else "Detailed review & score tracking"
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryIndigo.copy(alpha = 0.11f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = termTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$className • $termPeriod",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PrimaryIndigo
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBengali) "বন্ধ করুন" else "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                focusPoints.forEach { point ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onStartTermMock(termId, termTitle) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBengali) "মক টেস্ট শুরু করুন" else "Start Mock Test",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}
