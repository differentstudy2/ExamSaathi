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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.InAppPdfManager
import com.example.util.UserAgeBand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ViewingPdfDoc(
    val file: File,
    val title: String,
    val subtitle: String
)

private data class PyqSubjectVisual(
    val accent: Color,
    @DrawableRes val illustrationRes: Int
)

private fun pyqVisualForSubject(subjectCode: String): PyqSubjectVisual {
    return when (subjectCode.uppercase().trim()) {
        "BENGALI", "BEN" -> PyqSubjectVisual(Color(0xFF4F46E5), R.drawable.img_subject_bengali)
        "ENGLISH", "ENG" -> PyqSubjectVisual(Color(0xFF2563EB), R.drawable.img_subject_english)
        "MATHEMATICS", "MATH" -> PyqSubjectVisual(Color(0xFF7C3AED), R.drawable.img_subject_math)
        "PHYSICAL_SCIENCE", "PHY_SCI" -> PyqSubjectVisual(Color(0xFF0D9488), R.drawable.img_subject_physics)
        "LIFE_SCIENCE", "LIFESCIENCE", "LIFE_SCI" -> PyqSubjectVisual(Color(0xFF15803D), R.drawable.img_subject_biology)
        "HISTORY", "HIST" -> PyqSubjectVisual(Color(0xFFD97706), R.drawable.img_subject_history)
        "GEOGRAPHY", "GEOG" -> PyqSubjectVisual(Color(0xFF0284C7), R.drawable.img_subject_geography)
        else -> PyqSubjectVisual(PrimaryIndigo, R.drawable.img_subject_books)
    }
}

private fun formatFileSizeLocalized(rawSize: String, isBengali: Boolean): String {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OriginalPyqPdfDownloadScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    onNavigateToSolved: () -> Unit = {},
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
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var activeViewingDoc by remember { mutableStateOf<ViewingPdfDoc?>(null) }

    // Sync already-cached local PDFs
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val dir = InAppPdfManager.getPyqDir(context)
            val files = dir.listFiles { _, name -> name.endsWith(".pdf") } ?: emptyArray()
            val validIds = files.filter { it.length() > 2048 }.map { it.nameWithoutExtension }
            withContext(Dispatchers.Main) {
                downloadedPdfIds.clear()
                downloadedPdfIds.addAll(validIds)
            }
        }
    }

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

    // Group papers by year descending for clean, scannable sections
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

    fun handlePdfClick(pdfItem: PyqPdfItem) {
        coroutineScope.launch {
            val existingFile = InAppPdfManager.getLocalPdfFile(context, pdfItem.id)
            if (existingFile != null) {
                activeViewingDoc = ViewingPdfDoc(
                    file = existingFile,
                    title = "${formatClassLabel(pdfItem.className, isBengali)} • ${if (isBengali) toBengaliDigits(pdfItem.year) else pdfItem.year} ${if (isBengali) pdfItem.subjectBengali else pdfItem.subjectEnglish}",
                    subtitle = if (isBengali) "বিগত বছরের প্রশ্নপত্র (পর্ষদ কাঠামো)" else "Previous Year Paper (Board Pattern)"
                )
                return@launch
            }

            downloadingPdfId = pdfItem.id
            downloadProgress = 0.05f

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

            val preparedFile = InAppPdfManager.downloadOrPrepareOriginalPdf(
                context = context,
                pdfItem = pdfItem,
                questions = subjectQuestions,
                onProgress = { progress ->
                    downloadProgress = progress
                }
            )

            downloadingPdfId = null

            if (preparedFile != null) {
                if (!downloadedPdfIds.contains(pdfItem.id)) {
                    downloadedPdfIds.add(pdfItem.id)
                }
                Toast.makeText(
                    context,
                    if (isBengali) "ডাউনলোড সম্পন্ন! অ্যাপের রিডারে খোলা হচ্ছে..." else "Downloaded! Opening in viewer...",
                    Toast.LENGTH_SHORT
                ).show()

                activeViewingDoc = ViewingPdfDoc(
                    file = preparedFile,
                    title = "${formatClassLabel(pdfItem.className, isBengali)} • ${if (isBengali) toBengaliDigits(pdfItem.year) else pdfItem.year} ${if (isBengali) pdfItem.subjectBengali else pdfItem.subjectEnglish}",
                    subtitle = if (isBengali) "বিগত বছরের প্রশ্নপত্র (পর্ষদ কাঠামো)" else "Previous Year Paper (Board Pattern)"
                )
            } else {
                Toast.makeText(
                    context,
                    if (isBengali) "প্রশ্নপত্র লোড করা যায়নি, আবার চেষ্টা করুন।" else "Failed to load PDF, please retry.",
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
                                text = if (isBengali) "বিগত বছরের প্রশ্নপত্র" else "Previous Year Papers",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "${toBengaliDigits(filteredPdfs.size)}টি প্রশ্নপত্র • অফলাইনে পড়ার সুবিধা"
                                } else {
                                    "${filteredPdfs.size} Papers • Offline reading ready"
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
                                .clickable(onClick = onNavigateToSolved)
                                .testTag("pyq_open_solutions_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isBengali) "সমাধান" else "Solved",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryIndigo
                                )
                            }
                        }
                    }
                )

                // Compact Pinned Filter Strip (Class & Year dropdowns + single Subject chip rail)
                CompactPyqFilterStrip(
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
                    item(key = "pyq_empty_state") {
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
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = if (isBengali) "এই ফিল্টারে কোনো প্রশ্নপত্র পাওয়া যায়নি" else "No question papers match this filter",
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
                                        color = PrimaryIndigo,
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
                        item(key = "year_header_$year") {
                            YearGroupSectionHeader(
                                year = year,
                                count = papersForYear.size,
                                isBengali = isBengali,
                                modifier = Modifier.padding(top = if (renderedCardCount == 0) 0.dp else 6.dp)
                            )
                        }

                        items(papersForYear, key = { it.id }) { pdfItem ->
                            val isDownloaded = downloadedPdfIds.contains(pdfItem.id)
                            val isDownloading = downloadingPdfId == pdfItem.id

                            OriginalPyqPdfCard(
                                pdfItem = pdfItem,
                                isBengali = isBengali,
                                isDownloaded = isDownloaded,
                                isDownloading = isDownloading,
                                downloadProgress = if (isDownloading) downloadProgress else 0f,
                                onDownloadClick = { handlePdfClick(pdfItem) }
                            )
                        }

                        renderedCardCount += papersForYear.size

                        // Single clean ad slot only once after the first year group (no top empty box!)
                        if (!bannerPlaced && renderedCardCount >= 5) {
                            bannerPlaced = true
                            item(key = "pyq_single_banner_ad") {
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
                item(key = "pyq_gov_disclaimer") {
                    Spacer(modifier = Modifier.height(6.dp))
                    GovernmentDisclaimerCard(isBengali = isBengali)
                }
            }
        }
    }
}

@Composable
private fun CompactPyqFilterStrip(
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
            .testTag("pyq_hero_banner"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Two crisp dropdown pills (Class + Year) + Offline count chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                CompactDropdownPill(
                    icon = Icons.Default.School,
                    label = selectedClassLabel,
                    isActive = selectedClass != "ALL",
                    onClick = { classMenuExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pyq_pdf_class_dropdown")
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
                                onSelectClass(clsKey)
                                classMenuExpanded = false
                            },
                            modifier = Modifier.testTag("pyq_pdf_class_$clsKey")
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                CompactDropdownPill(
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
                PyqFilterPill(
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
private fun CompactDropdownPill(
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
            PrimaryIndigo.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) {
                PrimaryIndigo.copy(alpha = 0.38f)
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
private fun YearGroupSectionHeader(
    year: Int,
    count: Int,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val yearLabel = if (isBengali) "${toBengaliDigits(year)} সালের প্রশ্নপত্র" else "$year Question Papers"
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
                    .background(PrimaryIndigo)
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
                color = PrimaryIndigo.copy(alpha = 0.10f)
            ) {
                Text(
                    text = countLabel,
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
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Text(
                text = if (isBengali) "পর্ষদ কাঠামো" else "Board Pattern",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            )
        }
    }
}

private fun formatClassLabel(classKey: String, isBengali: Boolean): String {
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

@Composable
private fun PyqFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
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
fun OriginalPyqPdfCard(
    pdfItem: PyqPdfItem,
    isBengali: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    downloadProgress: Float = 0f,
    onDownloadClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val visual = remember(pdfItem.subjectCode) { pyqVisualForSubject(pdfItem.subjectCode) }
    val subjectColor = visual.accent

    Surface(
        onClick = onDownloadClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDownloaded) {
                CorrectGreen.copy(alpha = 0.42f)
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
                                color = CorrectGreen.copy(alpha = 0.13f)
                            ) {
                                Text(
                                    text = if (isBengali) "অফলাইন" else "Saved",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    ),
                                    color = CorrectGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                    }

                    val classLabel = formatClassLabel(pdfItem.className, isBengali)
                    val sizeLabel = formatFileSizeLocalized(pdfItem.fileSize, isBengali)
                    Text(
                        text = "$classLabel • $sizeLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Light, refined action pill (instead of heavy repetitive solid blocks)
                if (isDownloading) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                        if (downloadProgress > 0f) {
                            CircularProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = subjectColor
                            )
                        } else {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = subjectColor
                            )
                        }
                    }
                } else if (isDownloaded) {
                    Surface(
                        onClick = onDownloadClick,
                        shape = RoundedCornerShape(10.dp),
                        color = CorrectGreen.copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.35f)),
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
                                tint = CorrectGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) "পড়ুন" else "Read",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = CorrectGreen
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = onDownloadClick,
                        shape = RoundedCornerShape(10.dp),
                        color = subjectColor.copy(alpha = if (isDark) 0.22f else 0.10f),
                        border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.28f)),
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
                                tint = subjectColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) "ডাউনলোড" else "Download",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = subjectColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdMobPolicyContainer(
    isBengali: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = if (isBengali) "বিজ্ঞাপন" else "Ad",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            content()
        }
    }
}
