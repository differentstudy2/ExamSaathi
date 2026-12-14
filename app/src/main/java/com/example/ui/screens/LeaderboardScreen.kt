package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AssessmentMode
import com.example.data.model.LeaderboardStudent
import com.example.data.model.SubjectItem
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.ExamSaathiConfig
import com.example.util.formatCompactNumber
import kotlin.math.roundToInt

enum class LeaderboardMainTab {
    OVERALL_XP,
    OVERALL_MOCK,
    SUBJECT_MOCKS,
    BOSS_BATTLES
}

enum class LeaderboardTimeframe {
    ALL_TIME,
    MONTHLY,
    WEEKLY
}

enum class LeaderboardRankFilter {
    ALL,
    TOP_10,
    NEAR_ME
}

data class SubjectLeaderboardItem(
    val student: LeaderboardStudent,
    val subjectRank: Int,
    val subjectScore: Int,
    val subjectPercentile: Double
)

private data class RankedDisplayEntry(
    val student: LeaderboardStudent,
    val displayRank: Int,
    val primaryMetricValue: Int,
    val primaryMetricText: String,
    val secondaryLabel: String,
    val percentile: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    viewModel: DeshExamViewModel,
    liveLeaderboard: List<LeaderboardStudent>,
    isBengali: Boolean,
    onStartAssessment: (AssessmentMode, String?, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.red < 0.45f

    var selectedTab by remember { mutableStateOf(LeaderboardMainTab.OVERALL_XP) }
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    var selectedSubjectId by remember { mutableStateOf("") }
    var selectedTimeframe by remember { mutableStateOf(LeaderboardTimeframe.ALL_TIME) }
    var selectedDistrict by remember { mutableStateOf<String?>(null) }
    var selectedSchool by remember { mutableStateOf<String?>(null) }
    var selectedRankFilter by remember { mutableStateOf(LeaderboardRankFilter.ALL) }

    var inspectedStudent by remember { mutableStateOf<LeaderboardStudent?>(null) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var showProfileLocationSetup by remember { mutableStateOf(false) }
    var showAllSubjectsComparison by remember { mutableStateOf(false) }
    var showShareCertificate by remember { mutableStateOf(false) }

    // Keep selectedSubjectId synced with the student's actual class subjects (Classes 5-10)
    LaunchedEffect(subjects) {
        if (subjects.isNotEmpty() && subjects.none { it.id == selectedSubjectId }) {
            selectedSubjectId = subjects.first().id
        }
    }

    val studentProfile by viewModel.studentProfile.collectAsStateWithLifecycle()

    // Merge real Firestore leaderboard + guaranteed current user profile entry
    val mergedLeaderboard = remember(liveLeaderboard, studentProfile, subjects, isBengali) {
        val currentMock = (studentProfile.examReadinessPercentage * 90 / 100).coerceIn(35, 90)
        val currentAccuracy = (if (studentProfile.overallAccuracy > 0) studentProfile.overallAccuracy else studentProfile.examReadinessPercentage).coerceIn(0, 100)
        val masteredChaptersCount = subjects.sumOf { it.completedChapters }.coerceAtLeast(0)
        val unlockedMilestonesCount = studentProfile.claimedCoinTaskIds.size.coerceAtLeast(if (studentProfile.currentXp > 0) 1 else 0)
        val fallbackSubjectMap = studentProfile.subjectMockScores
        val meEntry = LeaderboardStudent(
            rank = 1,
            name = ExamSaathiConfig.toLeaderboardFirstName(
                studentProfile.name.ifBlank { if (isBengali) "আপনি" else "You" }
            ),
            school = studentProfile.school.trim(),
            district = studentProfile.district.trim(),
            xp = studentProfile.currentXp,
            accuracy = currentAccuracy,
            streak = studentProfile.currentStreak,
            mockScore = currentMock,
            mockTotal = 90,
            mockPercentile = 95.0,
            bossVictories = masteredChaptersCount,
            badgesCount = unlockedMilestonesCount,
            isCurrentUser = true,
            badgeTitle = if (isBengali) "শিক্ষার্থী" else "Scholar",
            subjectMockScores = fallbackSubjectMap
        )

        val baseList = if (liveLeaderboard.isNotEmpty()) {
            liveLeaderboard.map { it.copy(name = ExamSaathiConfig.toLeaderboardFirstName(it.name)) }
        } else {
            listOf(meEntry)
        }

        val normalizedName = ExamSaathiConfig.toLeaderboardFirstName(studentProfile.name).trim().lowercase()
        var matchedCurrentUser = false
        val updated = baseList.map { student ->
            val firstName = ExamSaathiConfig.toLeaderboardFirstName(student.name)
            val isMatch = student.isCurrentUser ||
                (normalizedName.isNotBlank() && firstName.trim().lowercase() == normalizedName)
            if (isMatch && !matchedCurrentUser) {
                matchedCurrentUser = true
                student.copy(
                    name = meEntry.name,
                    school = meEntry.school,
                    district = meEntry.district,
                    xp = maxOf(student.xp, meEntry.xp),
                    accuracy = meEntry.accuracy,
                    streak = maxOf(student.streak, meEntry.streak),
                    mockScore = maxOf(student.mockScore, meEntry.mockScore),
                    bossVictories = maxOf(student.bossVictories, meEntry.bossVictories),
                    badgesCount = maxOf(student.badgesCount, meEntry.badgesCount),
                    isCurrentUser = true,
                    subjectMockScores = student.subjectMockScores + meEntry.subjectMockScores
                )
            } else {
                student.copy(name = firstName, isCurrentUser = false)
            }
        }
        if (matchedCurrentUser) updated else updated + meEntry
    }

    val currentSubject = subjects.find { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val districts = com.example.util.WestBengalData.districts
    val schools = remember(mergedLeaderboard, selectedDistrict) {
        val fromDistrict = selectedDistrict?.let { com.example.util.WestBengalData.getSchoolsForDistrict(it) } ?: emptyList()
        val fromBoard = mergedLeaderboard
            .filter { selectedDistrict == null || it.district == selectedDistrict }
            .map { it.school }
        (fromDistrict + fromBoard).filter { it.isNotBlank() }.distinct()
    }

    val timeframeFactor = when (selectedTimeframe) {
        LeaderboardTimeframe.WEEKLY -> 0.85f
        LeaderboardTimeframe.MONTHLY -> 0.93f
        LeaderboardTimeframe.ALL_TIME -> 1.0f
    }

    // Unified ranked list for the currently active tab + filters
    val baseRankedEntries = remember(
        mergedLeaderboard,
        selectedTab,
        selectedSubjectId,
        selectedDistrict,
        selectedSchool,
        timeframeFactor,
        isBengali
    ) {
        val filtered = mergedLeaderboard.filter { student ->
            (selectedDistrict == null || student.district == selectedDistrict) &&
                (selectedSchool == null || student.school == selectedSchool)
        }

        val scored = filtered.map { student ->
            val metricVal = when (selectedTab) {
                LeaderboardMainTab.OVERALL_XP -> (student.xp * timeframeFactor).roundToInt()
                LeaderboardMainTab.OVERALL_MOCK -> (student.mockScore * timeframeFactor).roundToInt().coerceIn(0, 90)
                LeaderboardMainTab.SUBJECT_MOCKS -> (resolveSubjectScore(student, selectedSubjectId) * timeframeFactor).roundToInt().coerceIn(0, 90)
                LeaderboardMainTab.BOSS_BATTLES -> (student.bossVictories * timeframeFactor).roundToInt().coerceAtLeast(0)
            }
            student to metricVal
        }.sortedByDescending { it.second }

        val total = scored.size.coerceAtLeast(1)
        scored.mapIndexed { idx, (student, metricVal) ->
            val rawPct = if (total == 1) 99.0 else 100.0 - ((idx.toDouble() / total.toDouble()) * 100.0)
            val roundedPct = (rawPct.coerceIn(1.0, 99.9) * 10.0).roundToInt() / 10.0
            val metricText = when (selectedTab) {
                LeaderboardMainTab.OVERALL_XP -> if (isBengali) {
                    formatLeaderboardPointsBn(metricVal)
                } else {
                    "${formatCompactNumber(metricVal)} XP"
                }
                LeaderboardMainTab.OVERALL_MOCK -> if (isBengali) "${metricVal.toBengaliDigits()}/৯০" else "$metricVal/90"
                LeaderboardMainTab.SUBJECT_MOCKS -> if (isBengali) "${metricVal.toBengaliDigits()}/৯০" else "$metricVal/90"
                LeaderboardMainTab.BOSS_BATTLES -> if (isBengali) "${metricVal.toBengaliDigits()} জয়" else "$metricVal Wins"
            }
            val secondary = when (selectedTab) {
                LeaderboardMainTab.OVERALL_XP -> if (isBengali) "${student.accuracy.toBengaliDigits()}% সঠিক" else "${student.accuracy}% acc"
                LeaderboardMainTab.OVERALL_MOCK -> if (isBengali) "${roundedPct.toString().toBengaliDigits()}%" else "${roundedPct}%"
                LeaderboardMainTab.SUBJECT_MOCKS -> if (isBengali) "${roundedPct.toString().toBengaliDigits()}%" else "${roundedPct}%"
                LeaderboardMainTab.BOSS_BATTLES -> if (isBengali) "বস লড়াই" else "Boss Wins"
            }
            RankedDisplayEntry(
                student = student.copy(rank = idx + 1),
                displayRank = idx + 1,
                primaryMetricValue = metricVal,
                primaryMetricText = metricText,
                secondaryLabel = secondary,
                percentile = roundedPct
            )
        }
    }

    val visibleEntries = remember(baseRankedEntries, selectedRankFilter) {
        when (selectedRankFilter) {
            LeaderboardRankFilter.ALL -> baseRankedEntries
            LeaderboardRankFilter.TOP_10 -> baseRankedEntries.take(10)
            LeaderboardRankFilter.NEAR_ME -> {
                val myIdx = baseRankedEntries.indexOfFirst { it.student.isCurrentUser }
                if (myIdx != -1) {
                    val start = maxOf(0, myIdx - 3)
                    val end = minOf(baseRankedEntries.size, myIdx + 4)
                    baseRankedEntries.subList(start, end)
                } else {
                    baseRankedEntries.take(10)
                }
            }
        }
    }

    val currentUserEntry = baseRankedEntries.find { it.student.isCurrentUser }
    val currentUserStudent = mergedLeaderboard.find { it.isCurrentUser }
    val studentAhead = currentUserEntry?.let { me ->
        if (me.displayRank > 1) baseRankedEntries.getOrNull(me.displayRank - 2) else null
    }
    val showPodium = selectedRankFilter == LeaderboardRankFilter.ALL && visibleEntries.isNotEmpty()
    val listEntries = if (showPodium && visibleEntries.size > 3) {
        visibleEntries.drop(3)
    } else if (showPodium) {
        emptyList()
    } else {
        visibleEntries
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("leaderboard_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(bottom = if (currentUserEntry != null) 112.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Sleek Indigo Hero with Integrated Top Bar, Segmented Tabs & Top-3 Podium
            item {
                LeaderboardHeroWithPodium(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    top1 = if (showPodium) visibleEntries.getOrNull(0) else null,
                    top2 = if (showPodium) visibleEntries.getOrNull(1) else null,
                    top3 = if (showPodium) visibleEntries.getOrNull(2) else null,
                    isBengali = isBengali,
                    onBack = { viewModel.goBack() },
                    onShareRank = { showShareCertificate = true },
                    onStartBattle = {
                        onStartAssessment(
                            AssessmentMode.FRIEND_CHALLENGE,
                            currentSubject?.id,
                            if (isBengali) "১ বনাম ১ লাইভ মেধা লড়াই" else "1v1 Live Quiz Battle"
                        )
                    },
                    onPodiumClick = { inspectedStudent = it.student }
                )
            }

            // 1.5 Quick 1-Tap Scope Switcher: Statewide | My District | My School
            item {
                val myDistrict = studentProfile.district.trim()
                val mySchool = studentProfile.school.trim()
                val activeScope = when {
                    selectedSchool != null && selectedSchool == mySchool -> 2
                    selectedDistrict != null && selectedSchool == null && selectedDistrict == myDistrict -> 1
                    selectedDistrict == null && selectedSchool == null -> 0
                    else -> -1
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val scopeItems = listOf(
                        Triple(0, if (isBengali) "পশ্চিমবঙ্গ" else "Statewide", Icons.Default.Public),
                        Triple(1, if (isBengali) "আমার জেলা" else "My District", Icons.Default.LocationCity),
                        Triple(2, if (isBengali) "আমার স্কুল" else "My School", Icons.Default.School)
                    )
                    scopeItems.forEach { (idx, label, icon) ->
                        val isSelected = activeScope == idx
                        Surface(
                            onClick = {
                                when (idx) {
                                    0 -> {
                                        selectedDistrict = null
                                        selectedSchool = null
                                    }
                                    1 -> {
                                        if (myDistrict.isNotBlank()) {
                                            selectedDistrict = myDistrict
                                            selectedSchool = null
                                        } else {
                                            showProfileLocationSetup = true
                                        }
                                    }
                                    2 -> {
                                        if (mySchool.isNotBlank()) {
                                            selectedDistrict = myDistrict.ifBlank { null }
                                            selectedSchool = mySchool
                                        } else {
                                            showProfileLocationSetup = true
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("leaderboard_scope_btn_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else PrimaryIndigo,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 2. Subject Picker Chips (only in SUBJECT_MOCKS tab)
            if (selectedTab == LeaderboardMainTab.SUBJECT_MOCKS && subjects.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(subjects) { subject ->
                            val isSelected = subject.id == selectedSubjectId
                            val subjColor = Color(subject.colorHex)
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedSubjectId = subject.id },
                                label = {
                                    Text(
                                        text = if (isBengali) subject.nameBengali else subject.nameEnglish,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Color.White else subjColor)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = subjColor,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = subjColor
                                ),
                                modifier = Modifier.testTag("chip_subject_${subject.id}")
                            )
                        }
                    }
                }
            }

            // 3. Compact Single-Row Filter Strip (Timeframe + Bracket + District/School Picker)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Location Filter Pill (opens bottom sheet)
                    item {
                        val hasLocation = selectedDistrict != null || selectedSchool != null
                        val locationLabel = when {
                            selectedSchool != null -> selectedSchool!!.take(16)
                            selectedDistrict != null -> selectedDistrict!!
                            else -> if (isBengali) "সব জেলা" else "All Districts"
                        }
                        FilterChip(
                            selected = hasLocation,
                            onClick = { showLocationSheet = true },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = locationLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                                selectedTrailingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("leaderboard_location_filter_btn")
                        )
                    }

                    // Timeframe Cycle Pill
                    item {
                        val tfLabel = when (selectedTimeframe) {
                            LeaderboardTimeframe.ALL_TIME -> if (isBengali) "সর্বকালীন" else "All Time"
                            LeaderboardTimeframe.MONTHLY -> if (isBengali) "চলতি মাস" else "This Month"
                            LeaderboardTimeframe.WEEKLY -> if (isBengali) "এই সপ্তাহ" else "This Week"
                        }
                        FilterChip(
                            selected = selectedTimeframe != LeaderboardTimeframe.ALL_TIME,
                            onClick = {
                                selectedTimeframe = when (selectedTimeframe) {
                                    LeaderboardTimeframe.ALL_TIME -> LeaderboardTimeframe.MONTHLY
                                    LeaderboardTimeframe.MONTHLY -> LeaderboardTimeframe.WEEKLY
                                    LeaderboardTimeframe.WEEKLY -> LeaderboardTimeframe.ALL_TIME
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tfLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo.copy(alpha = 0.14f),
                                selectedLabelColor = PrimaryIndigo,
                                selectedLeadingIconColor = PrimaryIndigo
                            )
                        )
                    }

                    // Rank Bracket Filter Chips
                    items(LeaderboardRankFilter.entries) { rf ->
                        val isSelected = selectedRankFilter == rf
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedRankFilter = rf },
                            label = {
                                Text(
                                    text = when (rf) {
                                        LeaderboardRankFilter.ALL -> if (isBengali) "সবাই" else "All"
                                        LeaderboardRankFilter.TOP_10 -> if (isBengali) "শীর্ষ ১০" else "Top 10"
                                        LeaderboardRankFilter.NEAR_ME -> if (isBengali) "আমার পাশে" else "Near Me"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // 3b. Just-in-Time District & School Setup Banner (shown only if student hasn't added them yet)
            val missingDistrictOrSchool = studentProfile.district.isBlank() || studentProfile.school.isBlank()
            if (missingDistrictOrSchool) {
                item(key = "leaderboard_location_setup_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showProfileLocationSetup = true }
                            .testTag("leaderboard_add_location_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddLocationAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "আপনার জেলা ও স্কুল যোগ করুন" else "Add Your District & School",
                                    style = AppDesign.Text.BodyBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isBengali) {
                                        "জেলা ও স্কুলভিত্তিক র‍্যাঙ্ক দেখতে ১ ট্যাপে সেট করুন"
                                    } else {
                                        "Set once to appear in District & School rankings"
                                    },
                                    style = AppDesign.Text.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = if (isBengali) "যোগ করুন" else "Add",
                                    style = AppDesign.Text.CaptionBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Compact Real-Data Subject Benchmark Card (only in SUBJECT_MOCKS tab)
            if (selectedTab == LeaderboardMainTab.SUBJECT_MOCKS && currentSubject != null && currentUserEntry != null) {
                item {
                    val topScore = baseRankedEntries.firstOrNull()?.primaryMetricValue ?: currentUserEntry.primaryMetricValue
                    val avgScore = if (baseRankedEntries.isNotEmpty()) {
                        baseRankedEntries.map { it.primaryMetricValue }.average().roundToInt()
                    } else 0
                    SubjectInsightCompactCard(
                        subject = currentSubject,
                        myEntry = currentUserEntry,
                        topScore = topScore,
                        avgScore = avgScore,
                        isDark = isDark,
                        isBengali = isBengali,
                        onCompareAll = { showAllSubjectsComparison = true },
                        onStartMock = {
                            onStartAssessment(
                                AssessmentMode.MOCK_TEST,
                                currentSubject.id,
                                if (isBengali) "${currentSubject.nameBengali} মক টেস্ট" else "${currentSubject.nameEnglish} Mock Test"
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // 5. Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBengali) "র‍্যাঙ্কিং তালিকা" else "Rankings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isBengali) {
                            "${visibleEntries.size.toBengaliDigits()} জন শিক্ষার্থী"
                        } else {
                            "${visibleEntries.size} Students"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. Empty State OR Ranked Student List
            if (visibleEntries.isEmpty()) {
                item {
                    LeaderboardEmptyState(
                        isBengali = isBengali,
                        onResetFilters = {
                            selectedDistrict = null
                            selectedSchool = null
                            selectedRankFilter = LeaderboardRankFilter.ALL
                            selectedTimeframe = LeaderboardTimeframe.ALL_TIME
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else if (listEntries.isEmpty() && showPodium) {
                // Everyone (<= 3 students) is already showcased on the top podium
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = ExamGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = if (isBengali) {
                                    "এই ফিল্টারে শীর্ষ ${visibleEntries.size.toBengaliDigits()} জন শিক্ষার্থী উপরে পডিয়ামে দেখানো হয়েছে। বিস্তারিত দেখতে যেকোনো প্রোফাইলে ট্যাপ করুন।"
                                } else {
                                    "All ${visibleEntries.size} students for this filter are highlighted on the podium above. Tap any profile to compare."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = listEntries,
                    key = { "${it.displayRank}_${it.student.name}_${it.student.school}" }
                ) { entry ->
                    LeaderboardStudentRowCard(
                        entry = entry,
                        accentColor = if (selectedTab == LeaderboardMainTab.SUBJECT_MOCKS && currentSubject != null) {
                            Color(currentSubject.colorHex)
                        } else PrimaryIndigo,
                        isDark = isDark,
                        isBengali = isBengali,
                        onClick = { inspectedStudent = entry.student },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        // 7. Sticky Floating "Your Standing" Bar at Bottom
        currentUserEntry?.let { me ->
            val gapText = if (studentAhead != null) {
                val gap = (studentAhead.primaryMetricValue - me.primaryMetricValue).coerceAtLeast(1)
                val targetRankBn = studentAhead.displayRank.toBengaliDigits()
                when (selectedTab) {
                    LeaderboardMainTab.OVERALL_XP -> if (isBengali) {
                        "#$targetRankBn হতে আর ${gap.toBengaliDigits()} পয়েন্ট প্রয়োজন"
                    } else "$gap XP to reach #${studentAhead.displayRank}"
                    LeaderboardMainTab.BOSS_BATTLES -> if (isBengali) {
                        "#$targetRankBn হতে আর ${gap.toBengaliDigits()}টি জয় প্রয়োজন"
                    } else "$gap wins to reach #${studentAhead.displayRank}"
                    else -> if (isBengali) {
                        "#$targetRankBn হতে আর ${gap.toBengaliDigits()} নম্বর প্রয়োজন"
                    } else "$gap marks to reach #${studentAhead.displayRank}"
                }
            } else {
                if (isBengali) "আপনিই এখন শীর্ষস্থানে!" else "You are currently #1!"
            }

            StickyStandingBar(
                entry = me,
                subtitle = gapText,
                ctaLabel = when (selectedTab) {
                    LeaderboardMainTab.OVERALL_XP -> if (isBengali) "কুইজ দিন" else "Play Quiz"
                    LeaderboardMainTab.BOSS_BATTLES -> if (isBengali) "বস লড়াই" else "Boss Fight"
                    else -> if (isBengali) "মক টেস্ট" else "Mock Test"
                },
                isDark = isDark,
                isBengali = isBengali,
                onAction = {
                    when (selectedTab) {
                        LeaderboardMainTab.OVERALL_XP -> onStartAssessment(
                            AssessmentMode.DAILY_10,
                            null,
                            if (isBengali) "দৈনিক ১০ স্পিড কুইজ" else "Daily 10 Speed Quiz"
                        )
                        LeaderboardMainTab.OVERALL_MOCK -> onStartAssessment(
                            AssessmentMode.MOCK_TEST,
                            null,
                            if (isBengali) "পূর্ণাঙ্গ গ্র্যান্ড মক টেস্ট" else "Full Grand Mock Test"
                        )
                        LeaderboardMainTab.SUBJECT_MOCKS -> onStartAssessment(
                            AssessmentMode.MOCK_TEST,
                            currentSubject?.id,
                            if (isBengali) "${currentSubject?.nameBengali ?: ""} মক টেস্ট" else "${currentSubject?.nameEnglish ?: ""} Mock Test"
                        )
                        LeaderboardMainTab.BOSS_BATTLES -> onStartAssessment(
                            AssessmentMode.BOSS_BATTLE,
                            currentSubject?.id,
                            if (isBengali) "অধ্যায় বস লড়াই" else "Chapter Boss Battle"
                        )
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // Bottom Sheet: District & School Filter
        if (showLocationSheet) {
            ModalBottomSheet(
                onDismissRequest = { showLocationSheet = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                DistrictSchoolFilterSheet(
                    districts = districts,
                    schools = schools,
                    selectedDistrict = selectedDistrict,
                    selectedSchool = selectedSchool,
                    isBengali = isBengali,
                    onSelectDistrict = { dist ->
                        selectedDistrict = dist
                        selectedSchool = null // Always reset school when district changes
                    },
                    onSelectSchool = { selectedSchool = it },
                    onReset = {
                        selectedDistrict = null
                        selectedSchool = null
                    },
                    onDismiss = { showLocationSheet = false }
                )
            }
        }

        // Bottom Sheet: Quick Student District & School Setup (Just-in-Time from Leaderboard)
        if (showProfileLocationSetup) {
            ModalBottomSheet(
                onDismissRequest = { showProfileLocationSetup = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                LeaderboardLocationSetupSheet(
                    initialDistrict = studentProfile.district,
                    initialSchool = studentProfile.school,
                    districts = districts,
                    isBengali = isBengali,
                    onSave = { pickedDistrict, pickedSchool ->
                        viewModel.saveStudentLocation(pickedDistrict, pickedSchool)
                        showProfileLocationSetup = false
                    },
                    onDismiss = { showProfileLocationSetup = false }
                )
            }
        }

        // Bottom Sheet: Student Profile & Comparison
        inspectedStudent?.let { student ->
            ModalBottomSheet(
                onDismissRequest = { inspectedStudent = null },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                StudentComparisonBottomSheet(
                    student = student,
                    currentUser = currentUserStudent,
                    subjects = subjects,
                    isBengali = isBengali,
                    onChallenge = {
                        inspectedStudent = null
                        onStartAssessment(
                            AssessmentMode.FRIEND_CHALLENGE,
                            currentSubject?.id,
                            if (isBengali) "${student.name}-এর সাথে ১ বনাম ১ চ্যালেঞ্জ" else "1v1 Challenge vs ${student.name}"
                        )
                    },
                    onClose = { inspectedStudent = null }
                )
            }
        }

        // Dialog: All Subjects Analysis
        if (showAllSubjectsComparison) {
            AllSubjectsComparisonDialog(
                subjects = subjects,
                currentUser = currentUserStudent,
                allStudents = mergedLeaderboard,
                isBengali = isBengali,
                onClose = { showAllSubjectsComparison = false }
            )
        }

        // Dialog: Share Practice Rank Card (works across ALL 4 tabs!)
        if (showShareCertificate) {
            val targetEntry = currentUserEntry ?: baseRankedEntries.firstOrNull()
            if (targetEntry != null) {
                val categoryName = when (selectedTab) {
                    LeaderboardMainTab.OVERALL_XP -> if (isBengali) "সামগ্রিক পয়েন্ট মেধা তালিকা" else "Overall XP"
                    LeaderboardMainTab.OVERALL_MOCK -> if (isBengali) "গ্র্যান্ড মক টেস্ট" else "Grand Mock Test"
                    LeaderboardMainTab.SUBJECT_MOCKS -> currentSubject?.let { if (isBengali) it.nameBengali else it.nameEnglish } ?: if (isBengali) "বিষয়ভিত্তিক" else "Subject"
                    LeaderboardMainTab.BOSS_BATTLES -> if (isBengali) "বস লড়াই" else "Boss Battles"
                }
                val metricLabel = when (selectedTab) {
                    LeaderboardMainTab.OVERALL_XP -> if (isBengali) "পয়েন্ট" else "XP"
                    LeaderboardMainTab.BOSS_BATTLES -> if (isBengali) "জয়" else "Wins"
                    else -> if (isBengali) "স্কোর" else "Score"
                }
                ShareRankCardDialog(
                    student = targetEntry.student,
                    rank = targetEntry.displayRank,
                    metricLabel = metricLabel,
                    metricValue = targetEntry.primaryMetricText,
                    percentile = targetEntry.percentile,
                    categoryTitle = categoryName,
                    isBengali = isBengali,
                    onClose = { showShareCertificate = false },
                    onShare = { shareText ->
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(
                            Intent.createChooser(
                                sendIntent,
                                if (isBengali) "র‍্যাঙ্ক কার্ড শেয়ার করুন" else "Share Rank Card"
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun LeaderboardHeroWithPodium(
    selectedTab: LeaderboardMainTab,
    onSelectTab: (LeaderboardMainTab) -> Unit,
    top1: RankedDisplayEntry?,
    top2: RankedDisplayEntry?,
    top3: RankedDisplayEntry?,
    isBengali: Boolean,
    onBack: () -> Unit,
    onShareRank: () -> Unit,
    onStartBattle: () -> Unit,
    onPodiumClick: (RankedDisplayEntry) -> Unit
) {
    val heroShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(heroShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFF312E81),
                        Color(0xFF1E1B4B)
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ExamGold.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.38f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.5f, size.height * 0.38f)
                )
            }
            .padding(bottom = if (top1 != null) 0.dp else 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("leaderboard_back_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "ফিরে যান" else "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                    Text(
                        text = if (isBengali) "মেধা তালিকা" else "Leaderboard",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = if (isBengali) "লাইভ প্র্যাকটিস ও মক টেস্ট র‍্যাঙ্কিং" else "Live Practice & Mock Rankings",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Quick Action Pills (Share Rank + 1v1)
                Surface(
                    onClick = onShareRank,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("leaderboard_share_rank_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = if (isBengali) "র‍্যাঙ্ক কার্ড" else "Rank Card",
                            tint = ExamGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onStartBattle,
                    shape = RoundedCornerShape(50),
                    color = ExamGold,
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("leaderboard_battle_cta")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsKabaddi,
                            contentDescription = null,
                            tint = Color(0xFF1E1B2E),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isBengali) "১ বনাম ১" else "1v1",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = Color(0xFF1E1B2E),
                            maxLines = 1
                        )
                    }
                }
            }

            // Spacious Scrollable Pill Tab Bar (Zero text clipping on any screen width!)
            val tabs: List<Triple<LeaderboardMainTab, String, ImageVector>> = listOf(
                Triple(LeaderboardMainTab.OVERALL_XP, if (isBengali) "সামগ্রিক পয়েন্ট" else "Overall XP", Icons.Default.MilitaryTech),
                Triple(LeaderboardMainTab.OVERALL_MOCK, if (isBengali) "গ্র্যান্ড মক" else "Grand Mock", Icons.Default.Quiz),
                Triple(LeaderboardMainTab.SUBJECT_MOCKS, if (isBengali) "বিষয়ভিত্তিক" else "Subjects", Icons.AutoMirrored.Filled.Subject),
                Triple(LeaderboardMainTab.BOSS_BATTLES, if (isBengali) "বস লড়াই" else "Boss", Icons.Default.Shield)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leaderboard_main_tabrow")
            ) {
                items(tabs) { (tab, label, icon) ->
                    val isSelected = selectedTab == tab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.14f),
                        border = if (isSelected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) PrimaryIndigo else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) PrimaryIndigo else Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Integrated Top-3 Podium (Visible immediately above the fold!)
            if (top1 != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .testTag("leaderboard_podium_card"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (top2 != null) {
                        HeroPodiumColumn(
                            entry = top2,
                            place = 2,
                            pillarHeight = 76.dp,
                            medalColor = Color(0xFFCBD5E1),
                            pillarBrush = Brush.verticalGradient(
                                listOf(Color(0xFF64748B), Color(0xFF334155))
                            ),
                            isBengali = isBengali,
                            onClick = { onPodiumClick(top2) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    HeroPodiumColumn(
                        entry = top1,
                        place = 1,
                        pillarHeight = 102.dp,
                        medalColor = ExamGold,
                        pillarBrush = Brush.verticalGradient(
                            listOf(Color(0xFFF59E0B), Color(0xFFB45309))
                        ),
                        isBengali = isBengali,
                        onClick = { onPodiumClick(top1) },
                        modifier = Modifier.weight(1.12f)
                    )

                    if (top3 != null) {
                        HeroPodiumColumn(
                            entry = top3,
                            place = 3,
                            pillarHeight = 60.dp,
                            medalColor = Color(0xFFF59E0B),
                            pillarBrush = Brush.verticalGradient(
                                listOf(Color(0xFF9A3412), Color(0xFF7C2D12))
                            ),
                            isBengali = isBengali,
                            onClick = { onPodiumClick(top3) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPodiumColumn(
    entry: RankedDisplayEntry,
    place: Int,
    pillarHeight: Dp,
    medalColor: Color,
    pillarBrush: Brush,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .clickable(onClick = onClick)
            .testTag("podium_place_$place")
    ) {
        if (place == 1) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = ExamGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Avatar Ring
        val firstNameOnly = ExamSaathiConfig.toLeaderboardFirstName(entry.student.name)
        Box(
            modifier = Modifier
                .size(if (place == 1) 56.dp else 46.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E1B4B))
                .border(2.5.dp, medalColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = firstNameOnly.trim().take(1).ifBlank { if (isBengali) "শ" else "S" },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = if (place == 1) 20.sp else 16.sp
                ),
                color = medalColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = firstNameOnly,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.16f)
        ) {
            Text(
                text = entry.primaryMetricText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                ),
                color = ExamGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Solid Gradient Pedestal Pillar with subtle top glass rim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pillarHeight)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(pillarBrush)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isBengali) "#${place.toBengaliDigits()}" else "#$place",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = Color.White
                )
                Text(
                    text = when (place) {
                        1 -> if (isBengali) "১ম" else "1st"
                        2 -> if (isBengali) "২য়" else "2nd"
                        else -> if (isBengali) "৩য়" else "3rd"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun SubjectInsightCompactCard(
    subject: SubjectItem,
    myEntry: RankedDisplayEntry,
    topScore: Int,
    avgScore: Int,
    isDark: Boolean,
    isBengali: Boolean,
    onCompareAll: () -> Unit,
    onStartMock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subjColor = Color(subject.colorHex)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, subjColor.copy(alpha = 0.3f)),
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBengali) subject.nameBengali else subject.nameEnglish,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBengali) {
                            "আপনার স্কোর ${myEntry.primaryMetricValue.toBengaliDigits()}/৯০ • শীর্ষ ${topScore.toBengaliDigits()} • গড় ${avgScore.toBengaliDigits()}"
                        } else {
                            "Your Score ${myEntry.primaryMetricValue}/90 • Top $topScore • Avg $avgScore"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = subjColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isBengali) "#${myEntry.displayRank.toBengaliDigits()}" else "#${myEntry.displayRank}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                        color = subjColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCompareAll,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("btn_compare_all_subjects")
                ) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBengali) "সব বিষয় তুলনা" else "Compare All",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                Button(
                    onClick = onStartMock,
                    colors = ButtonDefaults.buttonColors(containerColor = subjColor, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("btn_take_subject_mock")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBengali) "মক টেস্ট দিন" else "Take Mock",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardStudentRowCard(
    entry: RankedDisplayEntry,
    accentColor: Color,
    isDark: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMe = entry.student.isCurrentUser
    // Always 100% opaque surface colors so elevation never bleeds grey smudge
    val cardColor = when {
        isMe && isDark -> Color(0xFF251E4F)
        isMe && !isDark -> Color(0xFFF3F0FF)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderStroke = if (isMe) {
        BorderStroke(1.5.dp, PrimaryIndigo)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        border = borderStroke,
        shadowElevation = if (isDark) 0.dp else if (isMe) 2.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("leaderboard_student_row_${entry.displayRank}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Number
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isMe) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isBengali) entry.displayRank.toBengaliDigits() else "${entry.displayRank}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ExamSaathiConfig.toLeaderboardFirstName(entry.student.name),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isMe) FontWeight.ExtraBold else FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isMe) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PrimaryIndigo
                        ) {
                            Text(
                                text = if (isBengali) "আপনি" else "You",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                val locationLine = listOf(entry.student.school, entry.student.district)
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                    .ifBlank { if (isBengali) "পশ্চিমবঙ্গ" else "West Bengal" }
                Text(
                    text = locationLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = entry.primaryMetricText,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = accentColor
                )
                Text(
                    text = entry.secondaryLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StickyStandingBar(
    entry: RankedDisplayEntry,
    subtitle: String,
    ctaLabel: String,
    isDark: Boolean,
    isBengali: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) Color(0xFF1F1A3D) else Color.White,
        border = BorderStroke(1.5.dp, PrimaryIndigo.copy(alpha = 0.65f)),
        shadowElevation = if (isDark) 0.dp else 8.dp,
        modifier = modifier.testTag("sticky_user_rank_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryIndigo),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isBengali) "#${entry.displayRank.toBengaliDigits()}" else "#${entry.displayRank}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBengali) {
                        "আপনার স্থান: #${entry.displayRank.toBengaliDigits()} (${entry.primaryMetricText})"
                    } else {
                        "Your Rank: #${entry.displayRank} (${entry.primaryMetricText})"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("leaderboard_boost_rank_btn")
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LeaderboardEmptyState(
    isBengali: Boolean,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FilterAltOff,
                contentDescription = null,
                tint = PrimaryIndigo,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = if (isBengali) "এই ফিল্টারে কোনো শিক্ষার্থী পাওয়া যায়নি" else "No students match these filters",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isBengali) {
                    "অন্য জেলা বা স্কুল বেছে নিন অথবা ফিল্টার রিসেট করুন।"
                } else {
                    "Try selecting a different district or reset your filters."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onResetFilters,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isBengali) "ফিল্টার রিসেট করুন" else "Reset Filters",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

private fun formatLeaderboardPointsBn(value: Int): String {
    return when {
        value >= 100_000 -> "${String.format("%.1f", value / 100_000.0).toBengaliDigits()} লক্ষ পয়েন্ট"
        value >= 10_000 -> "${String.format("%.1f", value / 1_000.0).toBengaliDigits()} হা. পয়েন্ট"
        else -> "${value.toBengaliDigits()} পয়েন্ট"
    }
}
