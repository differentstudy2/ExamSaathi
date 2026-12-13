package com.example.ui.screens

import android.widget.Toast
import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AcademicClassProvider
import com.example.data.repository.PyqPdfItem
import com.example.data.repository.PyqPdfRepository
import com.example.ui.components.AdMobBanner
import com.example.ui.components.InAppPdfViewer
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.PyqPdfGenerator
import com.example.util.UserAgeBand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SolvedAccent = Color(0xFF059669)

private data class SolvedSubjectVisual(
    val accent: Color,
    @DrawableRes val illustrationRes: Int
)

private fun solvedVisualForSubject(subjectCode: String): SolvedSubjectVisual {
    return when (subjectCode.uppercase().trim()) {
        "BENGALI", "BEN" -> SolvedSubjectVisual(Color(0xFF4F46E5), R.drawable.img_subject_bengali)
        "ENGLISH", "ENG" -> SolvedSubjectVisual(Color(0xFF2563EB), R.drawable.img_subject_english)
        "MATHEMATICS", "MATH" -> SolvedSubjectVisual(Color(0xFF7C3AED), R.drawable.img_subject_math)
        "PHYSICAL_SCIENCE", "PHY_SCI" -> SolvedSubjectVisual(Color(0xFF0D9488), R.drawable.img_subject_physics)
        "LIFE_SCIENCE", "LIFESCIENCE", "LIFE_SCI" -> SolvedSubjectVisual(Color(0xFF15803D), R.drawable.img_subject_biology)
        "HISTORY", "HIST" -> SolvedSubjectVisual(Color(0xFFD97706), R.drawable.img_subject_history)
        "GEOGRAPHY", "GEOG" -> SolvedSubjectVisual(Color(0xFF0284C7), R.drawable.img_subject_geography)
        else -> SolvedSubjectVisual(SolvedAccent, R.drawable.img_subject_books)
    }
}

private fun formatSolvedFileSizeLocalized(rawSize: String, isBengali: Boolean): String {
    if (!isBengali) return rawSize
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val converted = rawSize.map { ch ->
        if (ch in '0'..'9') bengaliDigits[ch - '0'] else ch
    }.joinToString("")
    return converted
        .replace("MB", "এমবি", ignoreCase = true)
        .replace("KB", "কেবি", ignoreCase = true)
        .replace("GB", "জিবি", ignoreCase = true)
}

private fun formatSolvedClassLabel(classKey: String, isBengali: Boolean): String {
    if (!isBengali) return if (classKey == "ALL") "All Classes" else classKey
    return when (classKey) {
        "ALL" -> "সকল শ্রেণি"
        "Class 12" -> "দ্বাদশ শ্রেণি"
        "Class 11" -> "একাদশ শ্রেণি"
        "Class 10" -> "দশম শ্রেণি"
        "Class 9" -> "নবম শ্রেণি"
        "Class 8" -> "অষ্টম শ্রেণি"
        "Class 7" -> "সপ্তম শ্রেণি"
        "Class 6" -> "ষষ্ঠ শ্রেণি"
        "Class 5" -> "পঞ্চম শ্রেণি"
        else -> classKey
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolvedPyqPdfDownloadScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    onNavigateToOriginal: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val allQuestions by viewModel.allPyqQuestions.collectAsStateWithLifecycle()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val userAgeBand by viewModel.userAgeBand.collectAsStateWithLifecycle()
    val isUnder13 = userAgeBand == UserAgeBand.UNDER_13

    val defaultStudentClass = remember(profile.classId, isUnder13) {
        val normalizedId = AcademicClassProvider.normalizeClassIdForAgeBand(profile.classId, isUnder13)
        val foundClass = AcademicClassProvider.ALL_CLASSES.find { it.id == normalizedId }
        if (foundClass != null) "Class ${foundClass.classNumber}" else if (isUnder13) "Class 5" else "Class 10"
    }

    var selectedYear by remember { mutableIntStateOf(0) } // 0 = All Years
    var selectedSubjectFilter by remember { mutableStateOf("ALL") }
    var selectedClass by remember(defaultStudentClass) { mutableStateOf(defaultStudentClass) }

    LaunchedEffect(defaultStudentClass) {
        selectedClass = defaultStudentClass
    }

    val downloadedPdfIds = remember { mutableStateListOf<String>() }
    var downloadingPdfId by remember { mutableStateOf<String?>(null) }
    var activeViewingDoc by remember { mutableStateOf<ViewingPdfDoc?>(null) }

    // Intercept back button if currently viewing a solved PDF inside the app
    if (activeViewingDoc != null) {
        InAppPdfViewer(
            file = activeViewingDoc!!.file,
            title = activeViewingDoc!!.title,
            subtitle = activeViewingDoc!!.subtitle,
            isBengali = isBengali,
            onBack = { activeViewingDoc = null },
            modifier = modifier
        )
        return
    }

    val allowedClassKeys = remember(isUnder13) {
        if (isUnder13) setOf("Class 5", "Class 6", "Class 7")
        else setOf("Class 5", "Class 6", "Class 7", "Class 8", "Class 9", "Class 10")
    }

    val allYearPdfs = remember(selectedYear) {
        if (selectedYear == 0) PyqPdfRepository.getAllPdfs()
        else PyqPdfRepository.getPdfsForYear(selectedYear)
    }

    val filteredPdfs = remember(allYearPdfs, selectedSubjectFilter, selectedClass, allowedClassKeys) {
        allYearPdfs.filter { pdf ->
            val normalizedPdfClass = if (pdf.className.isBlank()) "Class 10" else pdf.className.trim()
            val isAllowedForAge = allowedClassKeys.any { it.equals(normalizedPdfClass, ignoreCase = true) }
            val matchesClass = selectedClass == "ALL" || normalizedPdfClass.equals(selectedClass, ignoreCase = true)
            val matchesSubject = selectedSubjectFilter == "ALL" || pdf.subjectCode.equals(selectedSubjectFilter, ignoreCase = true)
            isAllowedForAge && matchesClass && matchesSubject
        }
    }

    // Group solved papers by year descending for clean, scannable sections
    val groupedByYear = remember(filteredPdfs) {
        filteredPdfs
            .sortedByDescending { it.year }
            .groupBy { it.year }
            .entries
            .sortedByDescending { it.key }
    }

    val classOptions = remember(isBengali, isUnder13) {
        if (isUnder13) {
            listOf(
                "ALL" to (if (isBengali) "সকল শ্রেণি" else "All Classes"),
                "Class 5" to (if (isBengali) "৫ম শ্রেণি" else "Class 5"),
                "Class 6" to (if (isBengali) "৬ষ্ঠ শ্রেণি" else "Class 6"),
                "Class 7" to (if (isBengali) "৭ম শ্রেণি" else "Class 7")
            )
        } else {
            listOf(
                "ALL" to (if (isBengali) "সকল শ্রেণি" else "All Classes"),
                "Class 10" to (if (isBengali) "১০ম শ্রেণি" else "Class 10"),
                "Class 9" to (if (isBengali) "৯ম শ্রেণি" else "Class 9"),
                "Class 8" to (if (isBengali) "৮ম শ্রেণি" else "Class 8"),
                "Class 7" to (if (isBengali) "৭ম শ্রেণি" else "Class 7"),
                "Class 6" to (if (isBengali) "৬ষ্ঠ শ্রেণি" else "Class 6"),
                "Class 5" to (if (isBengali) "৫ম শ্রেণি" else "Class 5")
            )
        }
    }

    val yearOptions = remember(isBengali) {
        listOf(0 to (if (isBengali) "সকল বছর" else "All Years")) +
            PyqPdfRepository.supportedYears.map { year ->
                year to (if (isBengali) "${toBengaliDigits(year)} সাল" else year.toString())
            }
    }

    val subjectOptions = remember(isBengali) {
        if (isBengali) {
            listOf(
                "ALL" to "সকল বিষয়",
                "BENGALI" to "বাংলা",
                "ENGLISH" to "ইংরেজি",
                "MATHEMATICS" to "গণিত",
                "PHYSICAL_SCIENCE" to "ভৌতবিজ্ঞান",
                "LIFE_SCIENCE" to "জীবনবিজ্ঞান",
                "HISTORY" to "ইতিহাস",
                "GEOGRAPHY" to "ভূগোল"
            )
        } else {
            listOf(
                "ALL" to "All Subjects",
                "BENGALI" to "Bengali",
                "ENGLISH" to "English",
                "MATHEMATICS" to "Math",
                "PHYSICAL_SCIENCE" to "Physical Sci.",
                "LIFE_SCIENCE" to "Life Sci.",
                "HISTORY" to "History",
                "GEOGRAPHY" to "Geography"
            )
        }
    }

    val selectedClassLabel = remember(selectedClass, classOptions) {
        classOptions.firstOrNull { it.first == selectedClass }?.second ?: selectedClass
    }
    val selectedYearLabel = remember(selectedYear, yearOptions) {
        yearOptions.firstOrNull { it.first == selectedYear }?.second
            ?: if (isBengali) "সকল বছর" else "All Years"
    }

    fun handleSolvedPdfClick(pdfItem: PyqPdfItem) {
        if (downloadingPdfId != null) return
        downloadingPdfId = pdfItem.id
        coroutineScope.launch {
            val subjectQuestions = withContext(Dispatchers.Default) {
                allQuestions.filter { q ->
                    val qSub = q.subject.trim().uppercase().replace(" ", "_")
                    val pSub = pdfItem.subjectCode.uppercase().replace(" ", "_")
                    (q.year == pdfItem.year) && (qSub == pSub ||
                        (pSub == "MATHEMATICS" && (qSub == "MATH" || qSub == "MATHEMATICS")) ||
                        (pSub == "LIFE_SCIENCE" && (qSub == "LIFE_SCIENCE" || qSub == "LIFESCIENCE" || qSub == "LIFE_SCI")) ||
                        (pSub == "PHYSICAL_SCIENCE" && (qSub == "PHYSICAL_SCIENCE" || qSub == "PHY_SCI")) ||
                        (pSub == "HISTORY" && (qSub == "HISTORY" || qSub == "HIST")) ||
                        (pSub == "GEOGRAPHY" && (qSub == "GEOGRAPHY" || qSub == "GEOG")) ||
                        (pSub == "BENGALI" && (qSub == "BENGALI" || qSub == "BEN")) ||
                        (pSub == "ENGLISH" && (qSub == "ENGLISH" || qSub == "ENG")))
                }
            }

            val generatedFile = withContext(Dispatchers.IO) {
                PyqPdfGenerator.generatePyqPdf(
                    context = context,
                    year = pdfItem.year,
                    subjectCode = pdfItem.subjectCode,
                    subjectNameBengali = pdfItem.subjectBengali,
                    subjectNameEnglish = pdfItem.subjectEnglish,
                    questions = subjectQuestions
                )
            }

            downloadingPdfId = null

            if (generatedFile != null) {
                if (!downloadedPdfIds.contains(pdfItem.id)) {
                    downloadedPdfIds.add(pdfItem.id)
                }
                val yearDisplay = if (isBengali) toBengaliDigits(pdfItem.year) else pdfItem.year.toString()
                val subjectDisplay = if (isBengali) pdfItem.subjectBengali else pdfItem.subjectEnglish
                Toast.makeText(
                    context,
                    if (isBengali) {
                        "$subjectDisplay ($yearDisplay) সমাধান প্রস্তুত! খোলা হচ্ছে..."
                    } else {
                        "$subjectDisplay ($yearDisplay) solution ready! Opening..."
                    },
                    Toast.LENGTH_SHORT
                ).show()

                activeViewingDoc = ViewingPdfDoc(
                    file = generatedFile,
                    title = "${formatSolvedClassLabel(pdfItem.className, isBengali)} • $yearDisplay $subjectDisplay",
                    subtitle = if (isBengali) "প্রশ্নপত্র ও মডেল উত্তরপত্র" else "Solved Paper & Model Answers"
                )
            } else {
                Toast.makeText(
                    context,
                    if (isBengali) "সমাধানপত্র তৈরিতে সমস্যা হয়েছে। আবার চেষ্টা করুন।" else "Could not prepare solution file. Please retry.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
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
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "সমাধানসহ প্রশ্নপত্র" else "Solved Question Papers",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "${toBengaliDigits(filteredPdfs.size)}টি সমাধান • ধাপসহ মডেল উত্তর"
                                } else {
                                    "${filteredPdfs.size} Solutions • Step-by-step answers"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("pyq_pdf_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back"
                            )
                        }
                    },
                    actions = {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryIndigo.copy(alpha = 0.1f),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onNavigateToOriginal)
                                .testTag("solved_open_original_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isBengali) "মূল প্রশ্ন" else "Original",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryIndigo
                                )
                            }
                        }
                    }
                )

                // Compact Pinned Filter Strip (Class & Year dropdowns + single Subject chip rail)
                CompactSolvedFilterStrip(
                    selectedClass = selectedClass,
                    selectedClassLabel = selectedClassLabel,
                    classOptions = classOptions,
                    onSelectClass = { selectedClass = it },
                    selectedYear = selectedYear,
                    selectedYearLabel = selectedYearLabel,
                    yearOptions = yearOptions,
                    onSelectYear = { selectedYear = it },
                    selectedSubject = selectedSubjectFilter,
                    subjectOptions = subjectOptions,
                    onSelectSubject = { selectedSubjectFilter = it },
                    savedCount = downloadedPdfIds.size,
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredPdfs.isEmpty()) {
                    item(key = "solved_pyq_empty_state") {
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
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = if (isBengali) "এই ফিল্টারে কোনো সমাধান পাওয়া যায়নি" else "No solved papers match this filter",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = {
                                        selectedYear = 0
                                        selectedSubjectFilter = "ALL"
                                        selectedClass = "ALL"
                                    }
                                ) {
                                    Text(
                                        text = if (isBengali) "সব ফিল্টার রিসেট করুন" else "Reset Filters",
                                        color = SolvedAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    var renderedCardCount = 0
                    var bannerPlaced = false

                    groupedByYear.forEach { (year, papersForYear) ->
                        item(key = "solved_year_header_$year") {
                            SolvedYearGroupSectionHeader(
                                year = year,
                                count = papersForYear.size,
                                isBengali = isBengali,
                                modifier = Modifier.padding(top = if (renderedCardCount == 0) 0.dp else 6.dp)
                            )
                        }

                        items(papersForYear, key = { it.id }) { pdfItem ->
                            val isDownloaded = downloadedPdfIds.contains(pdfItem.id)
                            val isDownloading = downloadingPdfId == pdfItem.id

                            PyqPdfCard(
                                pdfItem = pdfItem,
                                isBengali = isBengali,
                                isDownloaded = isDownloaded,
                                isDownloading = isDownloading,
                                onDownloadClick = { handleSolvedPdfClick(pdfItem) }
                            )
                        }

                        renderedCardCount += papersForYear.size

                        // Single clean policy-compliant banner ad once after the first year group
                        if (!bannerPlaced && renderedCardCount >= 5) {
                            bannerPlaced = true
                            item(key = "solved_pyq_single_banner_ad") {
                                AdMobPolicyContainer(
                                    isBengali = isBengali,
                                    modifier = Modifier.padding(vertical = 4.dp)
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
                item(key = "solved_pyq_gov_disclaimer") {
                    Spacer(modifier = Modifier.height(6.dp))
                    GovernmentDisclaimerCard(isBengali = isBengali)
                }
            }
        }
    }
}

@Composable
private fun CompactSolvedFilterStrip(
    selectedClass: String,
    selectedClassLabel: String,
    classOptions: List<Pair<String, String>>,
    onSelectClass: (String) -> Unit,
    selectedYear: Int,
    selectedYearLabel: String,
    yearOptions: List<Pair<Int, String>>,
    onSelectYear: (Int) -> Unit,
    selectedSubject: String,
    subjectOptions: List<Pair<String, String>>,
    onSelectSubject: (String) -> Unit,
    savedCount: Int,
    isBengali: Boolean
) {
    var classMenuExpanded by remember { mutableStateOf(false) }
    var yearMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .testTag("solved_pyq_hero_banner"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Two crisp dropdown pills (Class + Year) + Offline saved badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SolvedDropdownPill(
                    icon = Icons.Default.School,
                    label = selectedClassLabel,
                    isActive = selectedClass != "ALL",
                    onClick = { classMenuExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("solved_pdf_class_dropdown")
                )
                DropdownMenu(
                    expanded = classMenuExpanded,
                    onDismissRequest = { classMenuExpanded = false }
                ) {
                    classOptions.forEach { (clsKey, label) ->
                        val isSelected = selectedClass == clsKey
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) SolvedAccent else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = SolvedAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectClass(clsKey)
                                classMenuExpanded = false
                            },
                            modifier = Modifier.testTag("solved_pdf_class_$clsKey")
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                SolvedDropdownPill(
                    icon = Icons.Default.CalendarMonth,
                    label = selectedYearLabel,
                    isActive = selectedYear != 0,
                    onClick = { yearMenuExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pyq_pdf_year_dropdown")
                )
                DropdownMenu(
                    expanded = yearMenuExpanded,
                    onDismissRequest = { yearMenuExpanded = false }
                ) {
                    yearOptions.forEach { (year, label) ->
                        val isSelected = selectedYear == year
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) SolvedAccent else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = SolvedAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectYear(year)
                                yearMenuExpanded = false
                            },
                            modifier = Modifier.testTag("pyq_pdf_year_$year")
                        )
                    }
                }
            }

            if (savedCount > 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CorrectGreen.copy(alpha = 0.12f),
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = CorrectGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isBengali) toBengaliDigits(savedCount) else "$savedCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = CorrectGreen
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
            items(subjectOptions) { (key, label) ->
                SolvedFilterPill(
                    label = label,
                    selected = selectedSubject == key,
                    onClick = { onSelectSubject(key) },
                    modifier = Modifier.testTag("pyq_pdf_chip_$key")
                )
            }
        }
    }
}

@Composable
private fun SolvedDropdownPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) {
            SolvedAccent.copy(alpha = 0.09f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) {
                SolvedAccent.copy(alpha = 0.38f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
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
                    tint = if (isActive) SolvedAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = if (isActive) SolvedAccent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) SolvedAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun SolvedFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) SolvedAccent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) SolvedAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        ),
        modifier = modifier
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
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

@Composable
private fun SolvedYearGroupSectionHeader(
    year: Int,
    count: Int,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val yearLabel = if (isBengali) "${toBengaliDigits(year)} সালের সমাধান" else "$year Solved Papers"
    val countLabel = if (isBengali) "${toBengaliDigits(count)}টি" else "$count"

    Row(
        modifier = modifier.fillMaxWidth(),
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
                    .background(SolvedAccent)
            )
            Text(
                text = yearLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SolvedAccent.copy(alpha = 0.11f)
            ) {
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp
                    ),
                    color = SolvedAccent,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(7.dp),
            color = SolvedAccent.copy(alpha = 0.10f)
        ) {
            Text(
                text = if (isBengali) "মডেল উত্তরপত্র" else "Model Answers",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = SolvedAccent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            )
        }
    }
}

@Composable
fun PyqPdfCard(
    pdfItem: PyqPdfItem,
    isBengali: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    onDownloadClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val visual = remember(pdfItem.subjectCode) { solvedVisualForSubject(pdfItem.subjectCode) }
    val subjectColor = visual.accent

    Surface(
        onClick = onDownloadClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDownloaded) {
                SecondaryEmerald.copy(alpha = 0.45f)
            } else if (isDark) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            } else {
                Color(0xFFE5E7EB)
            }
        ),
        shadowElevation = if (isDark) 0.dp else 1.2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .testTag("pyq_pdf_item_${pdfItem.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Full-height Editorial Subject Illustration matching the card height
            Box(
                modifier = Modifier
                    .width(66.dp)
                    .fillMaxHeight()
                    .background(subjectColor.copy(alpha = 0.12f))
            ) {
                Image(
                    painter = painterResource(id = visual.illustrationRes),
                    contentDescription = if (isBengali) pdfItem.subjectBengali else pdfItem.subjectEnglish,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(subjectColor.copy(alpha = 0.18f))
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isBengali) pdfItem.subjectBengali else pdfItem.subjectEnglish,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isDownloaded) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryEmerald.copy(alpha = 0.13f)
                            ) {
                                Text(
                                    text = if (isBengali) "অফলাইন" else "Saved",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    ),
                                    color = SecondaryEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                    }

                    val classLabel = formatSolvedClassLabel(pdfItem.className, isBengali)
                    val sizeLabel = formatSolvedFileSizeLocalized(pdfItem.fileSize, isBengali)
                    val detailSuffix = if (isBengali) "মডেল উত্তর" else "Model Key"
                    Text(
                        text = "$classLabel • $sizeLabel • $detailSuffix",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Refined tinted pill action button
                if (isDownloading) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = SolvedAccent
                        )
                    }
                } else if (isDownloaded) {
                    Surface(
                        onClick = onDownloadClick,
                        shape = RoundedCornerShape(10.dp),
                        color = SecondaryEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.36f)),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("open_pdf_btn_${pdfItem.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = SecondaryEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) "পড়ুন" else "Read",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = SecondaryEmerald
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = onDownloadClick,
                        shape = RoundedCornerShape(10.dp),
                        color = SolvedAccent.copy(alpha = if (isDark) 0.22f else 0.10f),
                        border = BorderStroke(1.dp, SolvedAccent.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("download_pdf_btn_${pdfItem.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = SolvedAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) "সমাধান" else "Solve",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = SolvedAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
