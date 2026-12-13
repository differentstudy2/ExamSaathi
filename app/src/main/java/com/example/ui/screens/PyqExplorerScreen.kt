package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AdMobBanner
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.serialization.Serializable

@Serializable
data class PyqQuestionItem(
    val id: String = "",
    val year: Int = 2026,
    val subject: String = "",
    val group: String = "", // Group A (MCQ), Group B (VSA), Group C (SA), Group D (LA)
    val question: String = "",
    val marks: Int = 1,
    val officialAnswerBengali: String = "",
    val keyTips: String = "",
    val chapterName: String = "",
    val options: List<String>? = null,
    val correctOptionIndex: Int = -1,
    val className: String? = null
)

private fun localizeGroupLabel(rawGroup: String, isBengali: Boolean): String {
    if (!isBengali) return rawGroup.ifBlank { "Question" }
    val normalized = rawGroup.uppercase()
    return when {
        normalized.contains("GROUP A") || normalized.contains("MCQ") -> "বিভাগ ক • বহুনির্বাচনী"
        normalized.contains("GROUP B") || normalized.contains("VSA") -> "বিভাগ খ • অতিসংক্ষিপ্ত"
        normalized.contains("GROUP C") || normalized.contains("SA") -> "বিভাগ গ • সংক্ষিপ্ত"
        normalized.contains("GROUP D") || normalized.contains("LA") -> "বিভাগ ঘ • রচনাধর্মী"
        rawGroup.isBlank() -> "মডেল প্রশ্ন"
        else -> rawGroup
    }
}

private fun groupCategoryKey(rawGroup: String): String {
    val normalized = rawGroup.uppercase()
    return when {
        normalized.contains("GROUP A") || normalized.contains("MCQ") -> "MCQ"
        normalized.contains("GROUP B") || normalized.contains("VSA") -> "VSA"
        normalized.contains("GROUP C") || normalized.contains("SA") -> "SA"
        normalized.contains("GROUP D") || normalized.contains("LA") -> "LA"
        else -> "OTHER"
    }
}

private fun cleanAnswerDisplayText(raw: String): String {
    return raw.trim()
        .removePrefix("সঠিক উত্তর:")
        .removePrefix("সঠিক উত্তর :")
        .removePrefix("উত্তর:")
        .removePrefix("উত্তর :")
        .trim()
}

private fun optionLetterFor(index: Int, isBengali: Boolean): String {
    val bnLetters = listOf("ক", "খ", "গ", "ঘ", "ঙ", "চ")
    val enLetters = listOf("A", "B", "C", "D", "E", "F")
    return if (isBengali) {
        bnLetters.getOrElse(index) { toBengaliDigits(index + 1) }
    } else {
        enLetters.getOrElse(index) { "${index + 1}" }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PyqExplorerScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    onStartTest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val pyqQuestions by viewModel.allPyqQuestions.collectAsStateWithLifecycle()

    var selectedYear by remember { mutableIntStateOf(2026) }
    var selectedSubject by remember { mutableStateOf("ALL") }
    var selectedGroup by remember { mutableStateOf("ALL") }
    var expandedQuestionId by remember { mutableStateOf<String?>(null) }
    var selectedOptions by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val years = remember { listOf(2026, 2025, 2024, 2023, 2022, 2020, 2019, 2018, 2017, 2016, 2015) }

    val groupOptions = remember(isBengali) {
        if (isBengali) {
            listOf(
                "ALL" to "সকল বিভাগ",
                "MCQ" to "বহুনির্বাচনী",
                "VSA" to "অতিসংক্ষিপ্ত",
                "SA" to "সংক্ষিপ্ত",
                "LA" to "রচনাধর্মী"
            )
        } else {
            listOf(
                "ALL" to "All Groups",
                "MCQ" to "Group A (MCQ)",
                "VSA" to "Group B (VSA)",
                "SA" to "Group C (SA)",
                "LA" to "Group D (LA)"
            )
        }
    }

    val subjectFilters = remember(subjects, isBengali) {
        val list = mutableListOf("ALL" to (if (isBengali) "সকল বিষয়" else "All Subjects"))
        val seenCodes = mutableSetOf<String>()
        subjects.forEach { subj ->
            val key = subj.code.name
            if (seenCodes.add(key)) {
                list.add(key to (if (isBengali) subj.nameBengali else subj.nameEnglish))
            }
        }
        list
    }

    val filteredQuestions = remember(selectedYear, selectedSubject, selectedGroup, pyqQuestions) {
        pyqQuestions.filter { q ->
            if (q.year != selectedYear) return@filter false

            val matchesSubject = if (selectedSubject == "ALL") {
                true
            } else {
                val qSub = q.subject.trim().uppercase().replace(" ", "_")
                val selSub = selectedSubject.trim().uppercase().replace(" ", "_")
                qSub == selSub ||
                    (selSub == "MATHEMATICS" && (qSub == "MATH" || qSub == "MATHEMATICS")) ||
                    (selSub == "LIFE_SCIENCE" && (qSub == "LIFE_SCIENCE" || qSub == "LIFESCIENCE" || qSub == "LIFE_SCI")) ||
                    (selSub == "PHYSICAL_SCIENCE" && (qSub == "PHYSICAL_SCIENCE" || qSub == "PHYSICALSCIENCE" || qSub == "PHY_SCI")) ||
                    (selSub == "HISTORY" && (qSub == "HISTORY" || qSub == "HIST")) ||
                    (selSub == "GEOGRAPHY" && (qSub == "GEOGRAPHY" || qSub == "GEOG")) ||
                    (selSub == "BENGALI" && (qSub == "BENGALI" || qSub == "BEN")) ||
                    (selSub == "ENGLISH" && (qSub == "ENGLISH" || qSub == "ENG"))
            }

            val matchesGroup = selectedGroup == "ALL" || groupCategoryKey(q.group) == selectedGroup
            matchesSubject && matchesGroup
        }
    }

    val selectedYearDisplay = remember(selectedYear, isBengali) {
        if (isBengali) "${toBengaliDigits(selectedYear)} সাল" else "$selectedYear"
    }
    val selectedGroupDisplay = remember(selectedGroup, groupOptions) {
        groupOptions.firstOrNull { it.first == selectedGroup }?.second
            ?: if (isBengali) "সকল বিভাগ" else "All Groups"
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("header_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "বিগত ১০ বছরের প্রশ্নপত্র" else "10 Years PYQ Bank",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "২০১৫ – ২০২৬ • ${toBengaliDigits(filteredQuestions.size)}টি প্রশ্ন ও সমাধান"
                                } else {
                                    "2015 – 2026 • ${filteredQuestions.size} questions & solutions"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        Surface(
                            onClick = { onStartTest("mock_pyq_${selectedYear}_all") },
                            shape = RoundedCornerShape(10.dp),
                            color = SecondaryEmerald,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .height(34.dp)
                                .testTag("pyq_exam_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isBengali) "${toBengaliDigits(selectedYear)} মক" else "$selectedYear Mock",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                )

                // Compact Pinned Filter Strip (Year + Group Dropdowns + Subject Chip Rail — Never Clips!)
                CompactExplorerFilterStrip(
                    years = years,
                    selectedYear = selectedYear,
                    selectedYearLabel = selectedYearDisplay,
                    onSelectYear = {
                        selectedYear = it
                        expandedQuestionId = null
                    },
                    groupOptions = groupOptions,
                    selectedGroup = selectedGroup,
                    selectedGroupLabel = selectedGroupDisplay,
                    onSelectGroup = {
                        selectedGroup = it
                        expandedQuestionId = null
                    },
                    subjectFilters = subjectFilters,
                    selectedSubject = selectedSubject,
                    onSelectSubject = {
                        selectedSubject = it
                        expandedQuestionId = null
                    },
                    isBengali = isBengali
                )

                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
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
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Clean Year Summary Strip
                item(key = "explorer_section_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryIndigo)
                            )
                            Text(
                                text = if (isBengali) {
                                    "${toBengaliDigits(selectedYear)} সালের প্রশ্নমালা"
                                } else {
                                    "$selectedYear Question Bank"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = PrimaryIndigo.copy(alpha = 0.10f)
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "${toBengaliDigits(filteredQuestions.size)}টি"
                                    } else {
                                        "${filteredQuestions.size}"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = PrimaryIndigo,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = SecondaryEmerald.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = if (isBengali) "মডেল উত্তরসহ" else "With Solutions",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                color = SecondaryEmerald,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }

                if (filteredQuestions.isEmpty()) {
                    item(key = "explorer_empty_state") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = if (isBengali) {
                                        "${toBengaliDigits(selectedYear)} সালের এই ফিল্টারে কোনো প্রশ্ন পাওয়া যায়নি"
                                    } else {
                                        "No questions found for $selectedYear with this filter"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = {
                                        selectedSubject = "ALL"
                                        selectedGroup = "ALL"
                                    }
                                ) {
                                    Text(
                                        text = if (isBengali) "ফিল্টার রিসেট করুন" else "Reset Filters",
                                        color = PrimaryIndigo,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    filteredQuestions.forEachIndexed { idx, q ->
                        item(key = q.id) {
                            val isExpanded = expandedQuestionId == q.id
                            val pickedIndex = selectedOptions[q.id] ?: -1

                            ExplorerQuestionCard(
                                indexNumber = idx + 1,
                                question = q,
                                selectedOptionIndex = pickedIndex,
                                isExpanded = isExpanded,
                                isBengali = isBengali,
                                onSelectOption = { optIdx ->
                                    selectedOptions = selectedOptions.toMutableMap().apply { put(q.id, optIdx) }
                                },
                                onToggleAnswer = {
                                    expandedQuestionId = if (isExpanded) null else q.id
                                }
                            )
                        }

                        // Single clean policy-compliant ad after the 3rd question
                        if (idx == 2 && filteredQuestions.size >= 4) {
                            item(key = "explorer_single_banner_ad") {
                                AdMobPolicyContainer(
                                    isBengali = isBengali,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                ) {
                                    AdMobBanner(
                                        modifier = Modifier.fillMaxWidth(),
                                        isBengali = isBengali
                                    )
                                }
                            }
                        }
                    }
                }

                // Government Disclaimer Card cleanly placed at bottom (Play Policy Compliant)
                item(key = "explorer_gov_disclaimer") {
                    Spacer(modifier = Modifier.height(6.dp))
                    GovernmentDisclaimerCard(isBengali = isBengali)
                }
            }
        }
    }
}

@Composable
private fun CompactExplorerFilterStrip(
    years: List<Int>,
    selectedYear: Int,
    selectedYearLabel: String,
    onSelectYear: (Int) -> Unit,
    groupOptions: List<Pair<String, String>>,
    selectedGroup: String,
    selectedGroupLabel: String,
    onSelectGroup: (String) -> Unit,
    subjectFilters: List<Pair<String, String>>,
    selectedSubject: String,
    onSelectSubject: (String) -> Unit,
    isBengali: Boolean
) {
    var yearExpanded by remember { mutableStateOf(false) }
    var groupExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Year & Question Group Dropdown Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(0.46f)) {
                ExplorerDropdownPill(
                    icon = Icons.Default.CalendarMonth,
                    label = selectedYearLabel,
                    isActive = true,
                    onClick = { yearExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pyq_year_dropdown")
                )
                DropdownMenu(
                    expanded = yearExpanded,
                    onDismissRequest = { yearExpanded = false }
                ) {
                    years.forEach { yr ->
                        val isSelected = selectedYear == yr
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isBengali) "${toBengaliDigits(yr)} সাল" else "$yr",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectYear(yr)
                                yearExpanded = false
                            },
                            modifier = Modifier.testTag("pyq_year_$yr")
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(0.54f)) {
                ExplorerDropdownPill(
                    icon = Icons.Default.FilterList,
                    label = selectedGroupLabel,
                    isActive = selectedGroup != "ALL",
                    onClick = { groupExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pyq_group_dropdown")
                )
                DropdownMenu(
                    expanded = groupExpanded,
                    onDismissRequest = { groupExpanded = false }
                ) {
                    groupOptions.forEach { (key, label) ->
                        val isSelected = selectedGroup == key
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectGroup(key)
                                groupExpanded = false
                            },
                            modifier = Modifier.testTag("pyq_group_$key")
                        )
                    }
                }
            }
        }

        // Row 2: Single sleek Subject Filter Rail
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(subjectFilters) { (key, label) ->
                val selected = selectedSubject == key
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSelectSubject(key) }
                        .testTag("pyq_filter_$key")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplorerDropdownPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) PrimaryIndigo.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) PrimaryIndigo.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = modifier.height(36.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun ExplorerQuestionCard(
    indexNumber: Int,
    question: PyqQuestionItem,
    selectedOptionIndex: Int,
    isExpanded: Boolean,
    isBengali: Boolean,
    onSelectOption: (Int) -> Unit,
    onToggleAnswer: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val amberAccent = Color(0xFFD97706)
    val revealAnswers = selectedOptionIndex != -1 || isExpanded

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isExpanded) {
                SecondaryEmerald.copy(alpha = 0.42f)
            } else if (isDark) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            } else {
                Color(0xFFE5E7EB)
            }
        ),
        shadowElevation = if (isDark) 0.dp else 1.2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pyq_item_${question.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Meta Row: Number + Localized Group + Chapter + Marks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(PrimaryIndigo),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isBengali) toBengaliDigits(indexNumber) else "$indexNumber",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PrimaryIndigo.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = localizeGroupLabel(question.group, isBengali),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = PrimaryIndigo,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        )
                    }
                    if (question.chapterName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = question.chapterName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = amberAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isBengali) "${toBengaliDigits(question.marks)} নম্বর" else "${question.marks} Mark",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = amberAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                    )
                }
            }

            // Question Text
            Text(
                text = question.question,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Interactive MCQ Options (Not pre-spoiled — tap to self-test!)
            if (!question.options.isNullOrEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    question.options.forEachIndexed { index, optionText ->
                        val isCorrectOption = index == question.correctOptionIndex
                        val isUserSelected = selectedOptionIndex == index

                        val optionBg = when {
                            revealAnswers && isCorrectOption -> CorrectGreen.copy(alpha = if (isDark) 0.18f else 0.10f)
                            revealAnswers && isUserSelected && !isCorrectOption -> WrongRed.copy(alpha = if (isDark) 0.18f else 0.09f)
                            else -> MaterialTheme.colorScheme.background
                        }
                        val optionBorder = when {
                            revealAnswers && isCorrectOption -> CorrectGreen.copy(alpha = 0.55f)
                            revealAnswers && isUserSelected && !isCorrectOption -> WrongRed.copy(alpha = 0.50f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                        val badgeBg = when {
                            revealAnswers && isCorrectOption -> CorrectGreen
                            revealAnswers && isUserSelected && !isCorrectOption -> WrongRed
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val badgeTextColor = when {
                            revealAnswers && (isCorrectOption || isUserSelected) -> Color.White
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val textColor = when {
                            revealAnswers && isCorrectOption -> CorrectGreen
                            revealAnswers && isUserSelected && !isCorrectOption -> WrongRed
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Surface(
                            onClick = { onSelectOption(index) },
                            shape = RoundedCornerShape(10.dp),
                            color = optionBg,
                            border = BorderStroke(1.dp, optionBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = optionLetterFor(index, isBengali),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp
                                        ),
                                        color = badgeTextColor
                                    )
                                }

                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (revealAnswers && (isCorrectOption || isUserSelected)) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )

                                if (revealAnswers && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = if (isBengali) "সঠিক" else "Correct",
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else if (revealAnswers && isUserSelected && !isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isBengali) "ভুল" else "Wrong",
                                        tint = WrongRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sleek Answer Accordion Button (Play Policy compliant — no "অফিশিয়াল")
            Surface(
                onClick = onToggleAnswer,
                shape = RoundedCornerShape(10.dp),
                color = if (isExpanded) {
                    SecondaryEmerald.copy(alpha = if (isDark) 0.18f else 0.09f)
                } else {
                    PrimaryIndigo.copy(alpha = if (isDark) 0.16f else 0.07f)
                },
                border = BorderStroke(
                    width = 0.85.dp,
                    color = if (isExpanded) SecondaryEmerald.copy(alpha = 0.35f) else PrimaryIndigo.copy(alpha = 0.22f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpanded) {
                            if (isBengali) "মডেল উত্তর লুকান" else "Hide Model Answer"
                        } else {
                            if (isBengali) "মডেল উত্তর দেখুন" else "Show Model Answer"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = if (isExpanded) SecondaryEmerald else PrimaryIndigo
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = if (isExpanded) SecondaryEmerald else PrimaryIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Refined Expanded Model Answer & Soft Amber Tip Box
            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SecondaryEmerald.copy(alpha = if (isDark) 0.12f else 0.06f),
                    border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.32f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SecondaryEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isBengali) "মডেল উত্তর" else "Model Answer",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = SecondaryEmerald
                            )
                        }

                        Text(
                            text = cleanAnswerDisplayText(question.officialAnswerBengali),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (question.keyTips.isNotBlank()) {
                            val tipTextColor = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = amberAccent.copy(alpha = if (isDark) 0.16f else 0.11f),
                                border = BorderStroke(0.75.dp, amberAccent.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = amberAccent,
                                        modifier = Modifier
                                            .padding(top = 1.dp)
                                            .size(15.dp)
                                    )
                                    Text(
                                        text = if (isBengali) "টিপস: ${question.keyTips}" else "Tip: ${question.keyTips}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.5.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = tipTextColor,
                                        modifier = Modifier.weight(1f)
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
