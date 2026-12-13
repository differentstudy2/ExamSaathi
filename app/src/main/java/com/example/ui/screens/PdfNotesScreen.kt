package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AdMobBanner
import com.example.ui.components.AdRewardType
import com.example.ui.components.InAppPdfViewer
import com.example.ui.components.RewardedAdDialog
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ExamGold
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.util.AdMobManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PdfNote(
    val id: String,
    val title: String,
    val subject: String,
    val size: String,
    val date: String,
    val className: String = "Class 10",
    val titleBengali: String = title,
    val subjectCode: String = subject,
    val subjectBengali: String = subject,
    val dateBengali: String = date,
    val keyTopicsBengali: List<String> = emptyList(),
    val keyTopicsEnglish: List<String> = emptyList()
)

private data class NoteSubjectVisual(
    val accent: Color,
    @DrawableRes val illustrationRes: Int
)

private fun noteVisualForSubject(subjectCode: String): NoteSubjectVisual {
    return when (subjectCode.uppercase().trim()) {
        "BENGALI", "BEN" -> NoteSubjectVisual(Color(0xFF4F46E5), R.drawable.img_subject_bengali)
        "ENGLISH", "ENG" -> NoteSubjectVisual(Color(0xFF2563EB), R.drawable.img_subject_english)
        "MATHEMATICS", "MATH" -> NoteSubjectVisual(Color(0xFF7C3AED), R.drawable.img_subject_math)
        "PHYSICAL_SCIENCE", "PHY_SCI", "PHY SCI", "SCIENCE" -> NoteSubjectVisual(Color(0xFF0D9488), R.drawable.img_subject_physics)
        "LIFE_SCIENCE", "LIFE SCI", "ENVIRONMENT" -> NoteSubjectVisual(Color(0xFF15803D), R.drawable.img_subject_biology)
        "HISTORY", "HIST" -> NoteSubjectVisual(Color(0xFFD97706), R.drawable.img_subject_history)
        "GEOGRAPHY", "GEOG" -> NoteSubjectVisual(Color(0xFF0284C7), R.drawable.img_subject_geography)
        else -> NoteSubjectVisual(PrimaryIndigo, R.drawable.img_subject_books)
    }
}

private fun formatNoteSizeLocalized(rawSize: String, isBengali: Boolean): String {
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

private fun formatNoteClassFull(classKey: String, isBengali: Boolean): String {
    if (!isBengali) return if (classKey == "ALL") "All Classes" else classKey
    return when (classKey) {
        "ALL" -> "সকল শ্রেণি"
        "Class 10" -> "দশম শ্রেণি"
        "Class 9" -> "নবম শ্রেণি"
        "Class 8" -> "অষ্টম শ্রেণি"
        "Class 7" -> "সপ্তম শ্রেণি"
        "Class 6" -> "ষষ্ঠ শ্রেণি"
        "Class 5" -> "পঞ্চম শ্রেণি"
        else -> classKey
    }
}

private fun getNotesCacheDir(context: Context): File {
    val dir = File(context.filesDir, "study_notes")
    if (!dir.exists()) dir.mkdirs()
    return dir
}

private fun prepareStudyNotePdf(
    context: Context,
    note: PdfNote,
    isBengali: Boolean
): File? {
    return try {
        val dir = getNotesCacheDir(context)
        val langTag = if (isBengali) "bn" else "en"
        val outFile = File(dir, "note_${note.id}_$langTag.pdf")
        if (outFile.exists() && outFile.length() > 1500) {
            return outFile
        }

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply {
            color = android.graphics.Color.parseColor("#EEF2FF")
            style = Paint.Style.FILL
        }
        val brandPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#4F46E5")
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#111827")
            textSize = 16f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val metaPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#4B5563")
            textSize = 10.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#059669")
            textSize = 12.5f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#1F2937")
            textSize = 11f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#D1D5DB")
            strokeWidth = 1f
        }

        // Top Banner Box
        canvas.drawRect(30f, 30f, (pageWidth - 30).toFloat(), 118f, headerBg)
        val brandHeader = if (isBengali) {
            "ExamSaathi • সাজেশন ও স্টাডি নোটস (${formatNoteClassFull(note.className, true)})"
        } else {
            "ExamSaathi • Study & Suggestion Notes (${note.className})"
        }
        canvas.drawText(brandHeader, 46f, 54f, brandPaint)

        val noteTitle = if (isBengali) note.titleBengali else note.title
        canvas.drawText(noteTitle.take(58), 46f, 78f, titlePaint)

        val subMeta = if (isBengali) {
            "${note.subjectBengali} • ${formatNoteSizeLocalized(note.size, true)} • ${note.dateBengali}"
        } else {
            "${note.subject} • ${note.size} • ${note.date}"
        }
        canvas.drawText(subMeta, 46f, 102f, metaPaint)

        var y = 148f
        val sectionHeading = if (isBengali) "গুরুত্বপূর্ণ অধ্যায় ও সাজেশন পয়েন্টস" else "Key Chapter Concepts & Exam Suggestions"
        canvas.drawText(sectionHeading, 36f, y, sectionPaint)
        y += 10f
        canvas.drawLine(36f, y, (pageWidth - 36).toFloat(), y, dividerPaint)
        y += 26f

        val topics = if (isBengali) note.keyTopicsBengali else note.keyTopicsEnglish
        topics.forEachIndexed { idx, point ->
            val bullet = if (isBengali) "${toBengaliDigits(idx + 1)}." else "${idx + 1}."
            val line = "$bullet $point"
            // Simple line wrapping for long points
            val maxChars = 64
            if (line.length <= maxChars) {
                canvas.drawText(line, 40f, y, bodyPaint)
                y += 24f
            } else {
                val words = line.split(" ")
                var current = ""
                for (w in words) {
                    if ((current + " " + w).trim().length > maxChars) {
                        canvas.drawText(current.trim(), 40f, y, bodyPaint)
                        y += 18f
                        current = "    $w"
                    } else {
                        current = if (current.isEmpty()) w else "$current $w"
                    }
                }
                if (current.isNotBlank()) {
                    canvas.drawText(current.trim(), 40f, y, bodyPaint)
                    y += 24f
                }
            }
        }

        y += 16f
        val tipsHeading = if (isBengali) "পরীক্ষায় বেশি নম্বর পাওয়ার কৌশল" else "High-Scoring Exam Writing Tips"
        canvas.drawText(tipsHeading, 36f, y, sectionPaint)
        y += 10f
        canvas.drawLine(36f, y, (pageWidth - 36).toFloat(), y, dividerPaint)
        y += 24f

        val tips = if (isBengali) {
            listOf(
                "• প্রতিটি দীর্ঘ উত্তরে প্রাসঙ্গিক সংজ্ঞা, সূত্র ও পরিচ্ছন্ন চিত্র যুক্ত করুন।",
                "• বিগত ৫ বছরের প্রশ্নপত্র ও মডেল উত্তর বারবার অনুশীলন করুন।",
                "• গুরুত্বপূর্ণ শব্দ ও একক (Unit) উত্তরের নিচে পরিষ্কারভাবে দাগ দিন।"
            )
        } else {
            listOf(
                "• Include concise definitions, formulas, and neat labelled diagrams.",
                "• Revise the last 5 years' board pattern questions regularly.",
                "• Highlight key terms, dates, and SI units clearly in answers."
            )
        }
        tips.forEach { tip ->
            canvas.drawText(tip, 40f, y, bodyPaint)
            y += 22f
        }

        // Footer
        canvas.drawLine(36f, (pageHeight - 54).toFloat(), (pageWidth - 36).toFloat(), (pageHeight - 54).toFloat(), dividerPaint)
        val footerText = if (isBengali) {
            "ExamSaathi — স্বাধীন শিক্ষামূলক স্টাডি নোটস (অফলাইন পাঠের জন্য)"
        } else {
            "ExamSaathi — Independent Educational Study Notes (Offline Reading Copy)"
        }
        canvas.drawText(footerText, 36f, (pageHeight - 34).toFloat(), metaPaint)

        pdfDocument.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()
        outFile
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfNotesScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    classId: String = "class_10_wbbse",
    isPro: Boolean = false,
    unlockedNotes: Set<String> = setOf("1"),
    onUnlockNote: (noteId: String) -> Unit = {},
    onNavigateToPyqPdf: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }

    val activeClass = remember(classId) {
        when {
            classId.contains("class_5") -> "Class 5"
            classId.contains("class_6") -> "Class 6"
            classId.contains("class_7") -> "Class 7"
            classId.contains("class_8") -> "Class 8"
            classId.contains("class_9") -> "Class 9"
            else -> "Class 10"
        }
    }

    var selectedSubjectFilter by remember { mutableStateOf("ALL") }

    val localUnlockedNotes = remember(unlockedNotes) {
        mutableStateListOf<String>().apply { addAll(unlockedNotes) }
    }
    val downloadedNoteIds = remember { mutableStateListOf<String>() }
    var preparingNoteId by remember { mutableStateOf<String?>(null) }
    var activeViewingDoc by remember { mutableStateOf<ViewingPdfDoc?>(null) }
    var pendingDownloadNote by remember { mutableStateOf<PdfNote?>(null) }
    var showRewardedAdDialog by remember { mutableStateOf(false) }

    // Sync already-cached offline notes
    LaunchedEffect(isBengali) {
        withContext(Dispatchers.IO) {
            val dir = getNotesCacheDir(context)
            val langTag = if (isBengali) "bn" else "en"
            val suffix = "_$langTag.pdf"
            val cachedIds = dir.listFiles { _, name -> name.startsWith("note_") && name.endsWith(suffix) }
                ?.filter { it.length() > 1500 }
                ?.map { it.name.removePrefix("note_").removeSuffix(suffix) }
                .orEmpty()
            withContext(Dispatchers.Main) {
                downloadedNoteIds.clear()
                downloadedNoteIds.addAll(cachedIds)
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

    val notes = remember {
        listOf(
            // Class 10
            PdfNote(
                id = "1",
                title = "Physical Science - Environment & Gases",
                subject = "Physical Science",
                size = "2.4 MB",
                date = "20 Sep 2026",
                className = "Class 10",
                titleBengali = "পরিবেশের জন্য ভাবনা ও গ্যাসের আচরণ",
                subjectCode = "PHYSICAL_SCIENCE",
                subjectBengali = "ভৌতবিজ্ঞান",
                dateBengali = "২০ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "বায়ুমণ্ডলের বিভিন্ন স্তর (ট্রপোস্ফিয়ার, স্ট্র্যাটোস্ফিয়ার) ও ওজোন স্তর ক্ষয়ের কারণ।",
                    "গ্রিনহাউস প্রভাব, বিশ্ব উষ্ণায়ন এবং জীবাশ্ম জ্বালানির বিকল্প শক্তি।",
                    "বয়েলের সূত্র (PV = ধ্রুবক) ও চার্লসের সূত্রের গাণিতিক রূপ এবং লেখচিত্র।",
                    "আদর্শ গ্যাস সমীকরণ (PV = nRT) ও সর্বজনীন গ্যাস ধ্রুবক R-এর মান ও একক।"
                ),
                keyTopicsEnglish = listOf(
                    "Layers of atmosphere (Troposphere, Stratosphere) and ozone depletion.",
                    "Greenhouse effect, global warming, and renewable energy sources.",
                    "Boyle's Law, Charles's Law mathematical forms and graphical curves.",
                    "Ideal gas equation (PV = nRT) and universal gas constant R units."
                )
            ),
            PdfNote(
                id = "2",
                title = "Life Science - Genetics & Heredity",
                subject = "Life Science",
                size = "1.8 MB",
                date = "18 Sep 2026",
                className = "Class 10",
                titleBengali = "বংশগতি, জিনতত্ত্ব ও অভিব্যক্তি",
                subjectCode = "LIFE_SCIENCE",
                subjectBengali = "জীবনবিজ্ঞান",
                dateBengali = "১৮ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "মেন্ডেলের একসংকর ও দ্বিসংকর জনন পরীক্ষা এবং ফিনোটাইপ ও জিনোটাইপ অনুপাত।",
                    "পৃথকীভবন সূত্র ও স্বাধীন বিন্যাস সূত্রের ব্যাখ্যা ও উদাহরণ।",
                    "থ্যালাসেমিয়া, হিমোফিলিয়া ও বর্ণান্ধতা — বংশগত রোগ ও জেনেটিক কাউন্সেলিং।",
                    "ল্যামার্কবাদ ও ডারউইনের প্রাকৃতিক নির্বাচনবাদের মূল প্রতিপাদ্য।"
                ),
                keyTopicsEnglish = listOf(
                    "Mendel's monohybrid & dihybrid crosses with phenotypic and genotypic ratios.",
                    "Law of Segregation and Law of Independent Assortment.",
                    "Thalassemia, Hemophilia, and Color Blindness — inheritance patterns.",
                    "Lamarckism vs Darwin's theory of Natural Selection."
                )
            ),
            PdfNote(
                id = "3",
                title = "History - Indian Independence Movement",
                subject = "History",
                size = "3.2 MB",
                date = "15 Sep 2026",
                className = "Class 10",
                titleBengali = "ভারতের স্বাধীনতা সংগ্রাম ও বিপ্লবী আন্দোলন",
                subjectCode = "HISTORY",
                subjectBengali = "ইতিহাস",
                dateBengali = "১৫ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "১৮৫৭ সালের মহাবিদ্রোহের প্রকৃতি, কারণ ও বাংলায় এর প্রভাব।",
                    "বঙ্গভঙ্গ বিরোধী স্বদেশি আন্দোলন ও জাতীয় শিক্ষা পরিষদের ভূমিকা।",
                    "গান্ধিজির অসহযোগ, আইন অমান্য ও ভারত ছাড়ো আন্দোলনের গুরুত্বপূর্ণ ঘটনাপঞ্জি।",
                    "নেতাজি সুভাষচন্দ্র বসু ও আজাদ হিন্দ ফৌজের ঐতিহাসিক অবদান।"
                ),
                keyTopicsEnglish = listOf(
                    "Nature, causes, and impact of the Revolt of 1857.",
                    "Anti-Partition Swadeshi movement and National Council of Education.",
                    "Non-Cooperation, Civil Disobedience, and Quit India Movements.",
                    "Netaji Subhas Chandra Bose and the Indian National Army (INA)."
                )
            ),
            PdfNote(
                id = "4",
                title = "Geography - Map Pointing & Rivers",
                subject = "Geography",
                size = "5.1 MB",
                date = "10 Sep 2026",
                className = "Class 10",
                titleBengali = "মানচিত্র চিহ্নিতকরণ, নদনদী ও জলবায়ু",
                subjectCode = "GEOGRAPHY",
                subjectBengali = "ভূগোল",
                dateBengali = "১০ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "ভারতের প্রধান পর্বতশ্রেণি (হিমালয়, বিন্ধ্য, পশ্চিমঘাট) ও মালভূমি অঞ্চল।",
                    "উত্তর ও দক্ষিণ ভারতের নদনদীর তুলনামূলক আলোচনা (গঙ্গা, গোদাবরী, কাবেরী)।",
                    "ভারতীয় জলবায়ুতে মৌসুমি বায়ুর প্রভাব ও করমণ্ডল উপকূলের শীতকালীন বৃষ্টি।",
                    "মাধ্যমিক মানচিত্র চিহ্নিতকরণের বাছাই করা ২৫টি গুরুত্বপূর্ণ স্থান।"
                ),
                keyTopicsEnglish = listOf(
                    "Major Indian mountain ranges (Himalayas, Vindhya, Western Ghats) & plateaus.",
                    "North vs South Indian river systems (Ganga, Godavari, Kaveri).",
                    "Monsoon mechanism and winter rainfall along the Coromandel coast.",
                    "Top 25 high-frequency Madhyamik map pointing locations."
                )
            ),
            PdfNote(
                id = "5",
                title = "Mathematics - Quadratic Equations & Trigonometry",
                subject = "Mathematics",
                size = "1.5 MB",
                date = "05 Sep 2026",
                className = "Class 10",
                titleBengali = "দ্বিঘাত সমীকরণ ও ত্রিকোণমিতি সূত্রাবলি",
                subjectCode = "MATHEMATICS",
                subjectBengali = "গণিত",
                dateBengali = "০৫ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "একচলবিশিষ্ট দ্বিঘাত সমীকরণ ও শ্রীধর আচার্যের সূত্রের প্রয়োগ।",
                    "বীজদ্বয়ের সমষ্টি ও গুণফল নির্ণয় এবং নিরূপকের প্রকৃতি বিশ্লেষণ।",
                    "ত্রিকোণমিতিক অনুপাত, পূরক কোণ এবং উচ্চতা ও দূরত্ব বিষয়ক অঙ্ক।",
                    "বৃত্তস্থ কোণ সম্পর্কিত উপপাদ্য ও সম্পাদ্য অঙ্কনের ধাপসমূহ।"
                ),
                keyTopicsEnglish = listOf(
                    "Quadratic equations in one variable and Sridhar Acharya's formula.",
                    "Sum & product of roots and discriminant nature analysis.",
                    "Trigonometric ratios, complementary angles, and heights & distances.",
                    "Circle theorems and key geometric constructions."
                )
            ),
            PdfNote(
                id = "6",
                title = "Bengali - Koni & Sahitya Sanchayan",
                subject = "Bengali",
                size = "2.1 MB",
                date = "01 Sep 2026",
                className = "Class 10",
                titleBengali = "কোনি ও সাহিত্য সঞ্চয়ন — সম্পূর্ণ সাজেশন",
                subjectCode = "BENGALI",
                subjectBengali = "বাংলা",
                dateBengali = "০১ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "জ্ঞানচক্ষু, বহুরূপী ও পথের দাবী — ৩ ও ৫ নম্বরের গুরুত্বপূর্ণ প্রশ্নোত্তর।",
                    "অসুখী একজন, আয় আরো বেঁধে বেঁধে থাকি ও আফ্রিকা কবিতার মূলভাব।",
                    "কোনি উপন্যাসে ক্ষিতীশ সিংহের চরিত্র ও 'ফাইট কোনি ফাইট' প্রসঙ্গ।",
                    "কারক-অকারক, সমাস, বাক্য ও বাচ্য পরিবর্তনের বাছাই করা অনুশীলনী।"
                ),
                keyTopicsEnglish = listOf(
                    "Gyanchakshu, Bohurupi & Pother Dabi — 3 & 5 mark key Q&A.",
                    "Central themes of Asukhi Ekjon, Aay Aro Bendhe Bendhe Thaki & Africa.",
                    "Character sketch of Khitish Sinha & key episodes from Koni.",
                    "Essential Bengali grammar: Karok, Samas, Bakya & Bachya."
                )
            ),
            PdfNote(
                id = "7",
                title = "English - Grammar, Writing & Texts",
                subject = "English",
                size = "2.0 MB",
                date = "28 Aug 2026",
                className = "Class 10",
                titleBengali = "ইংরেজি — ব্যাকরণ, রচনা ও পাঠ্যাংশ নোটস",
                subjectCode = "ENGLISH",
                subjectBengali = "ইংরেজি",
                dateBengali = "২৮ আগ ২০২৬",
                keyTopicsBengali = listOf(
                    "Father's Help, Fable ও Our Runaway Kite — প্রধান প্রশ্নোত্তর ও সারাংশ।",
                    "Voice Change, Narration Change, Phrasal Verbs ও Joining-এর নিয়মাবলি।",
                    "Notice Writing, Newspaper Report ও Biography লেখার আদর্শ কাঠামো।",
                    "Unseen Passage দ্রুত সমাধান ও সঠিক শব্দার্থ খুঁজে নেওয়ার কৌশল।"
                ),
                keyTopicsEnglish = listOf(
                    "Father's Help, Fable & Our Runaway Kite — key Q&A and summaries.",
                    "Voice, Narration, Phrasal Verbs, and Joining quick rules.",
                    "Templates for Notice, Report, Letter, and Biography writing.",
                    "Unseen passage comprehension & vocabulary matching strategy."
                )
            ),
            // Class 9
            PdfNote(
                id = "9_1",
                title = "Physical Science - Force, Motion & Energy",
                subject = "Physical Science",
                size = "2.2 MB",
                date = "15 Sep 2026",
                className = "Class 9",
                titleBengali = "বল, গতি ও কার্য-ক্ষমতা-শক্তি",
                subjectCode = "PHYSICAL_SCIENCE",
                subjectBengali = "ভৌতবিজ্ঞান",
                dateBengali = "১৫ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "নিউটনের তিনটি গতিসূত্র ও ভরবেগের সংরক্ষণ সূত্র।",
                    "কার্য, ক্ষমতা ও যান্ত্রিক শক্তির (গতিশক্তি ও স্থিতিশক্তি) সংরক্ষণ।",
                    "পরমাণুর গঠন, রাদারফোর্ড ও বোরের পরমাণু মডেল।"
                ),
                keyTopicsEnglish = listOf(
                    "Newton's three laws of motion & conservation of momentum.",
                    "Work, power, kinetic & potential energy conservation.",
                    "Atomic structure: Rutherford and Bohr atomic models."
                )
            ),
            PdfNote(
                id = "9_2",
                title = "Life Science - Cells & Tissues",
                subject = "Life Science",
                size = "1.9 MB",
                date = "14 Sep 2026",
                className = "Class 9",
                titleBengali = "কোষ, কলা ও জৈবনিক প্রক্রিয়া",
                subjectCode = "LIFE_SCIENCE",
                subjectBengali = "জীবনবিজ্ঞান",
                dateBengali = "১৪ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "উদ্ভিদ ও প্রাণী কোষের অঙ্গাণুসমূহের গঠন ও কাজ।",
                    "সালোকসংশ্লেষের আলোক ও অন্ধকার দশার তুলনামূলক আলোচনা।",
                    "শ্বসন, পুষ্টি ও সংবহনতন্ত্রের গুরুত্বপূর্ণ সংক্ষিপ্ত নোটস।"
                ),
                keyTopicsEnglish = listOf(
                    "Structure and functions of plant & animal cell organelles.",
                    "Light and dark phases of photosynthesis.",
                    "Respiration, nutrition, and circulatory system revision notes."
                )
            ),
            PdfNote(
                id = "9_3",
                title = "Mathematics - Polynomials & Coordinate Geometry",
                subject = "Mathematics",
                size = "2.0 MB",
                date = "12 Sep 2026",
                className = "Class 9",
                titleBengali = "বহুপদী সংখ্যামালা ও স্থানাঙ্ক জ্যামিতি",
                subjectCode = "MATHEMATICS",
                subjectBengali = "গণিত",
                dateBengali = "১২ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "ভাগশেষ উপপাদ্য ও গুণনীয়ক উপপাদ্যের প্রয়োগ।",
                    "দুটি বিন্দুর মধ্যবর্তী দূরত্ব ও ত্রিভুজের ক্ষেত্রফল নির্ণয়।",
                    "লাভ-ক্ষতি, সূচকের নিয়মাবলি ও লগারিদমের সূত্রাবলি।"
                ),
                keyTopicsEnglish = listOf(
                    "Remainder theorem and factor theorem applications.",
                    "Distance formula & area of triangle in coordinate geometry.",
                    "Profit & loss, laws of indices, and logarithm formulas."
                )
            ),
            // Class 8
            PdfNote(
                id = "8_1",
                title = "Science - Force, Pressure & Microorganisms",
                subject = "Science",
                size = "1.8 MB",
                date = "10 Sep 2026",
                className = "Class 8",
                titleBengali = "বল, চাপ ও অণুজীবের জগৎ",
                subjectCode = "PHYSICAL_SCIENCE",
                subjectBengali = "বিজ্ঞান",
                dateBengali = "১০ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "বল, চাপ, প্লবতা ও আর্কিমিডিসের নীতি।",
                    "তাপ ও আলোর প্রতিফলন-প্রতিসরণের প্রাথমিক ধারণা।",
                    "উপকারী ও অপকারী অণুজীব এবং রোগ প্রতিরোধ।"
                ),
                keyTopicsEnglish = listOf(
                    "Force, pressure, buoyancy, and Archimedes' principle.",
                    "Basics of heat, reflection, and refraction of light.",
                    "Useful and harmful microorganisms & disease prevention."
                )
            ),
            PdfNote(
                id = "8_2",
                title = "Mathematics - Rational Numbers & Algebra",
                subject = "Mathematics",
                size = "1.7 MB",
                date = "08 Sep 2026",
                className = "Class 8",
                titleBengali = "মূলদ সংখ্যা ও বীজগাণিতিক সমীকরণ",
                subjectCode = "MATHEMATICS",
                subjectBengali = "গণিত",
                dateBengali = "০৮ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "মূলদ সংখ্যার ধর্ম ও সংখ্যারেখায় স্থাপন।",
                    "ঘনফল নির্ণয় ও বীজগাণিতিক উৎপাদকে বিশ্লেষণ।",
                    "ত্রৈরাশিক পদ্ধতি ও শতকরা হিসাবের অঙ্ক।"
                ),
                keyTopicsEnglish = listOf(
                    "Properties of rational numbers and number line representation.",
                    "Cubes, algebraic identities, and factorization.",
                    "Rule of three and percentage word problems."
                )
            ),
            // Class 7
            PdfNote(
                id = "7_1",
                title = "Science - Heat, Light & Chemical Reactions",
                subject = "Science",
                size = "1.6 MB",
                date = "05 Sep 2026",
                className = "Class 7",
                titleBengali = "তাপ, আলো ও রাসায়নিক বিক্রিয়া",
                subjectCode = "PHYSICAL_SCIENCE",
                subjectBengali = "বিজ্ঞান",
                dateBengali = "০৫ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "তাপের সঞ্চালন (পরিবহন, পরিচলন, বিকিরণ) ও থার্মোমিটার।",
                    "আলোর বিচ্ছুরণ ও বর্ণালি গঠনের সহজ ব্যাখ্যা।",
                    "অ্যাসিড, ক্ষার ও লবণ চেনার সহজ উপায়।"
                ),
                keyTopicsEnglish = listOf(
                    "Conduction, convection, radiation, and thermometers.",
                    "Dispersion of light and spectrum formation.",
                    "Identifying acids, bases, and salts."
                )
            ),
            PdfNote(
                id = "7_2",
                title = "Mathematics - Ratio & Fraction Operations",
                subject = "Mathematics",
                size = "1.5 MB",
                date = "04 Sep 2026",
                className = "Class 7",
                titleBengali = "অনুপাত, সমানুপাত ও ভগ্নাংশের প্রয়োগ",
                subjectCode = "MATHEMATICS",
                subjectBengali = "গণিত",
                dateBengali = "০৪ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "অনুপাত ও সমানুপাতের বাস্তবভিত্তিক সমস্যা সমাধান।",
                    "দশমিক ও সামান্য ভগ্নাংশের বর্গমূল নির্ণয়।",
                    "ত্রিভুজ অঙ্কন ও সর্বসমতার শর্তসমূহ।"
                ),
                keyTopicsEnglish = listOf(
                    "Ratio and proportion real-life problems.",
                    "Square roots of fractions and decimals.",
                    "Triangle construction and congruence rules."
                )
            ),
            // Class 6
            PdfNote(
                id = "6_1",
                title = "Science - Living World & Materials",
                subject = "Science",
                size = "1.4 MB",
                date = "02 Sep 2026",
                className = "Class 6",
                titleBengali = "জীবজগৎ, পরিবেশ ও পদার্থের ধর্ম",
                subjectCode = "LIFE_SCIENCE",
                subjectBengali = "বিজ্ঞান",
                dateBengali = "০২ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "মৌলিক, যৌগিক ও মিশ্র পদার্থের পার্থক্য।",
                    "উদ্ভিদ ও প্রাণীর পরস্পরের ওপর নির্ভরশীলতা।",
                    "পরিমাপের একক ও সাধারণ যন্ত্রপাতির ব্যবহার।"
                ),
                keyTopicsEnglish = listOf(
                    "Differences between elements, compounds, and mixtures.",
                    "Interdependence of plants and animals.",
                    "Standard units of measurement and simple machines."
                )
            ),
            PdfNote(
                id = "6_2",
                title = "Mathematics - Number System & Geometry",
                subject = "Mathematics",
                size = "1.4 MB",
                date = "01 Sep 2026",
                className = "Class 6",
                titleBengali = "সংখ্যা পদ্ধতি ও মৌলিক জ্যামিতি",
                subjectCode = "MATHEMATICS",
                subjectBengali = "গণিত",
                dateBengali = "০১ সেপ্টে ২০২৬",
                keyTopicsBengali = listOf(
                    "গ.সা.গু ও ল.সা.গু নির্ণয়ের সহজ পদ্ধতি।",
                    "ভগ্নাংশের যোগ, বিয়োগ, গুণ ও ভাগ।",
                    "সরলরেখা, কোণ ও জ্যামিতিক আকারের পরিচয়।"
                ),
                keyTopicsEnglish = listOf(
                    "HCF and LCM problem solving methods.",
                    "Operations with fractions and decimals.",
                    "Lines, angles, and basic geometric shapes."
                )
            ),
            // Class 5
            PdfNote(
                id = "5_1",
                title = "Our Environment - Nature, Water & Soil",
                subject = "Environment",
                size = "1.2 MB",
                date = "30 Aug 2026",
                className = "Class 5",
                titleBengali = "আমাদের পরিবেশ — প্রকৃতি, জল ও মাটি",
                subjectCode = "LIFE_SCIENCE",
                subjectBengali = "পরিবেশ",
                dateBengali = "৩০ আগ ২০২৬",
                keyTopicsBengali = listOf(
                    "মানবদেহের অঙ্গপ্রত্যঙ্গ ও সুস্থ থাকার অভ্যাস।",
                    "জলের উৎস, জল সংরক্ষণ ও মাটির গুণাগুণ।",
                    "পশ্চিমবঙ্গের সাধারণ ভূগোল ও প্রাকৃতিক সম্পদ।"
                ),
                keyTopicsEnglish = listOf(
                    "Human body organs and healthy daily habits.",
                    "Sources of water, conservation, and soil types.",
                    "Basics of West Bengal geography and natural resources."
                )
            ),
            PdfNote(
                id = "5_2",
                title = "Amar Gonit - Unitary Method & Arithmetic",
                subject = "Mathematics",
                size = "1.3 MB",
                date = "28 Aug 2026",
                className = "Class 5",
                titleBengali = "আমার গণিত — ঐকিক নিয়ম ও পাটিগণিত",
                subjectCode = "MATHEMATICS",
                subjectBengali = "গণিত",
                dateBengali = "২৮ আগ ২০২৬",
                keyTopicsBengali = listOf(
                    "বড় সংখ্যার স্থানীয় মান ও চার নিয়মের অঙ্ক।",
                    "ঐকিক নিয়মের সহজ ধাপ ও দৈনন্দিন হিসাব।",
                    "পরিসীমা ও ক্ষেত্রফল নির্ণয়ের প্রাথমিক ধারণা।"
                ),
                keyTopicsEnglish = listOf(
                    "Place value of large numbers and four operations.",
                    "Step-by-step unitary method word problems.",
                    "Introduction to perimeter and area."
                )
            )
        )
    }

    // Dynamic subject chips available strictly for the student's selected class
    val subjectOptions = remember(notes, activeClass, isBengali) {
        val classNotes = notes.filter { it.className == activeClass }
        val uniqueSubjects = classNotes
            .distinctBy { it.subjectCode }
            .map { it.subjectCode to (if (isBengali) it.subjectBengali else it.subject) }
        listOf("ALL" to (if (isBengali) "সকল বিষয়" else "All Subjects")) + uniqueSubjects
    }

    LaunchedEffect(activeClass) {
        selectedSubjectFilter = "ALL"
    }

    val filteredNotes = remember(notes, activeClass, selectedSubjectFilter, searchQuery) {
        val query = searchQuery.trim()
        notes.filter { note ->
            val matchesClass = note.className == activeClass
            val matchesSubject = selectedSubjectFilter == "ALL" || note.subjectCode == selectedSubjectFilter
            val matchesSearch = query.isEmpty() ||
                note.title.contains(query, ignoreCase = true) ||
                note.titleBengali.contains(query, ignoreCase = true) ||
                note.subject.contains(query, ignoreCase = true) ||
                note.subjectBengali.contains(query, ignoreCase = true)
            matchesClass && matchesSubject && matchesSearch
        }
    }

    fun openNotePdf(note: PdfNote) {
        if (preparingNoteId != null) return
        preparingNoteId = note.id
        coroutineScope.launch {
            val file = withContext(Dispatchers.IO) {
                prepareStudyNotePdf(context, note, isBengali)
            }
            preparingNoteId = null
            if (file != null) {
                if (!downloadedNoteIds.contains(note.id)) {
                    downloadedNoteIds.add(note.id)
                }
                val titleText = if (isBengali) note.titleBengali else note.title
                val subText = if (isBengali) {
                    "${formatNoteClassFull(note.className, true)} • ${note.subjectBengali}"
                } else {
                    "${note.className} • ${note.subject}"
                }
                activeViewingDoc = ViewingPdfDoc(
                    file = file,
                    title = titleText,
                    subtitle = subText
                )
            } else {
                Toast.makeText(
                    context,
                    if (isBengali) "নোটস খুলতে সমস্যা হয়েছে, আবার চেষ্টা করুন।" else "Failed to open study note. Please retry.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val activeClassDisplay = remember(activeClass, isBengali) {
        formatNoteClassFull(activeClass, isBengali)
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
                                text = if (isBengali) "স্টাডি ও সাজেশন নোটস" else "Study & Suggestion Notes",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "$activeClassDisplay • ${toBengaliDigits(filteredNotes.size)}টি নোটস"
                                } else {
                                    "$activeClassDisplay • ${filteredNotes.size} Notes"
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
                            modifier = Modifier.testTag("pdf_notes_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back"
                            )
                        }
                    },
                    actions = {
                        if (downloadedNoteIds.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CorrectGreen.copy(alpha = 0.12f),
                                modifier = Modifier.padding(end = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (isBengali) toBengaliDigits(downloadedNoteIds.size) else "${downloadedNoteIds.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = CorrectGreen
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                isSearchExpanded = !isSearchExpanded
                                if (!isSearchExpanded) searchQuery = ""
                            },
                            modifier = Modifier.testTag("pdf_notes_search_toggle")
                        ) {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (isBengali) "নোটস খুঁজুন" else "Search notes",
                                tint = if (isSearchExpanded) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )

                // Collapsible compact inline search bar
                AnimatedVisibility(visible = isSearchExpanded) {
                    CompactNotesSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        isBengali = isBengali,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                    )
                }

                // Single sleek Subject Chip Rail (automatically scoped to user's selected class)
                CompactNotesSubjectRail(
                    selectedSubject = selectedSubjectFilter,
                    subjectOptions = subjectOptions,
                    onSelectSubject = { selectedSubjectFilter = it }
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
                // Sleek Editorial PYQ Quick-Link Banner (Full-height illustration, pure Bengali)
                item(key = "pyq_quick_link_banner") {
                    PyqQuickAccessBanner(
                        isBengali = isBengali,
                        onClick = onNavigateToPyqPdf
                    )
                }

                // Section Header
                item(key = "notes_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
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
                                text = if (isBengali) "টপার্স সাজেশন ও স্টাডি নোটস" else "Toppers' Study Notes",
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
                                    text = if (isBengali) "${toBengaliDigits(filteredNotes.size)}টি" else "${filteredNotes.size}",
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
                                text = if (isBengali) "অধ্যায়ভিত্তিক" else "Chapter-wise",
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

                if (filteredNotes.isEmpty()) {
                    item(key = "notes_empty_state") {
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
                                    text = if (isBengali) "এই ফিল্টারে কোনো নোটস পাওয়া যায়নি" else "No study notes match this filter",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = {
                                        searchQuery = ""
                                        selectedSubjectFilter = "ALL"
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
                    filteredNotes.forEachIndexed { index, note ->
                        item(key = note.id) {
                            val isUnlocked = true
                            val isSaved = downloadedNoteIds.contains(note.id)
                            val isPreparing = preparingNoteId == note.id

                            PdfNoteItem(
                                note = note,
                                isUnlocked = isUnlocked,
                                isBengali = isBengali,
                                isSaved = isSaved,
                                isPreparing = isPreparing,
                                onDownloadClick = {
                                    if (isUnlocked) {
                                        openNotePdf(note)
                                    } else {
                                        pendingDownloadNote = note
                                        val activity = context as? Activity
                                        if (activity != null) {
                                            val shown = AdMobManager.showAnyRewardedAd(
                                                activity = activity,
                                                onRewardEarned = { _, _ ->
                                                    localUnlockedNotes.add(note.id)
                                                    onUnlockNote(note.id)
                                                    openNotePdf(note)
                                                    pendingDownloadNote = null
                                                },
                                                onAdDismissed = {
                                                    pendingDownloadNote = null
                                                }
                                            )
                                            if (!shown) {
                                                showRewardedAdDialog = true
                                            }
                                        } else {
                                            showRewardedAdDialog = true
                                        }
                                    }
                                }
                            )
                        }

                        // Single clean policy-compliant banner ad once after the 4th card
                        if (index == 3 && filteredNotes.size >= 5) {
                            item(key = "notes_single_banner_ad") {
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

                // Government Disclaimer Card cleanly at bottom
                item(key = "notes_gov_disclaimer") {
                    Spacer(modifier = Modifier.height(6.dp))
                    GovernmentDisclaimerCard(isBengali = isBengali)
                }
            }
        }
    }

    if (showRewardedAdDialog && pendingDownloadNote != null) {
        RewardedAdDialog(
            rewardType = AdRewardType.PDF_UNLOCK,
            isBengali = isBengali,
            onRewardEarned = {
                pendingDownloadNote?.let { note ->
                    localUnlockedNotes.add(note.id)
                    onUnlockNote(note.id)
                    openNotePdf(note)
                }
                showRewardedAdDialog = false
                pendingDownloadNote = null
            },
            onDismiss = {
                showRewardedAdDialog = false
                pendingDownloadNote = null
            }
        )
    }
}

@Composable
private fun CompactNotesSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
        modifier = modifier.height(42.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = PrimaryIndigo,
                modifier = Modifier.size(18.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = if (isBengali) "অধ্যায় বা বিষয় খুঁজুন..." else "Search notes or subjects...",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(PrimaryIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pdf_notes_search_input")
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = if (isBengali) "মুছে ফেলুন" else "Clear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun CompactNotesSubjectRail(
    selectedSubject: String,
    subjectOptions: List<Pair<String, String>>,
    onSelectSubject: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    ) {
        items(subjectOptions) { (key, label) ->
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
                    .testTag("pdf_notes_subject_$key")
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

@Composable
private fun PyqQuickAccessBanner(
    isBengali: Boolean,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) PrimaryIndigo.copy(alpha = 0.16f) else PrimaryIndigo.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .testTag("pyq_pdf_download_banner_card")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .fillMaxHeight()
                    .background(PrimaryIndigo.copy(alpha = 0.14f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tool_exam),
                    contentDescription = if (isBengali) "বিগত বছরের প্রশ্নপত্র" else "Previous year papers",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(PrimaryIndigo.copy(alpha = 0.2f))
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = PrimaryIndigo
                        ) {
                            Text(
                                text = if (isBengali) "নতুন" else "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = if (isBengali) "বিগত বছরের প্রশ্নপত্র ও সমাধান" else "Previous Year Papers & Keys",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (isBengali) {
                            "২০১৫ – ২০২৬ সকল বিষয়ের প্রশ্ন ও মডেল উত্তর"
                        } else {
                            "2015 – 2026 subject-wise papers & solutions"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = PrimaryIndigo,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PdfNoteItem(
    note: PdfNote,
    isUnlocked: Boolean,
    isBengali: Boolean,
    isSaved: Boolean = false,
    isPreparing: Boolean = false,
    onDownloadClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val visual = remember(note.subjectCode) { noteVisualForSubject(note.subjectCode) }
    val subjectColor = visual.accent

    Surface(
        onClick = onDownloadClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSaved) {
                SecondaryEmerald.copy(alpha = 0.45f)
            } else if (!isUnlocked) {
                ExamGold.copy(alpha = 0.45f)
            } else if (isDark) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            } else {
                Color(0xFFE5E7EB)
            }
        ),
        shadowElevation = if (isDark) 0.dp else 1.2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .testTag("pdf_note_item_${note.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Full-height Editorial Subject Illustration matching the card height
            Box(
                modifier = Modifier
                    .width(68.dp)
                    .fillMaxHeight()
                    .background(subjectColor.copy(alpha = 0.12f))
            ) {
                Image(
                    painter = painterResource(id = visual.illustrationRes),
                    contentDescription = if (isBengali) note.subjectBengali else note.subject,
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
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (isBengali) note.titleBengali else note.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                lineHeight = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val subLabel = if (isBengali) note.subjectBengali else note.subject
                        val sizeLabel = formatNoteSizeLocalized(note.size, isBengali)
                        val dateLabel = if (isBengali) note.dateBengali else note.date
                        Text(
                            text = "$subLabel • $sizeLabel • $dateLabel",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSaved) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryEmerald.copy(alpha = 0.13f)
                            ) {
                                Text(
                                    text = if (isBengali) "অফলাইন" else "Saved",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    color = SecondaryEmerald,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                // Refined tinted pill action button
                if (isPreparing) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.4.dp,
                            color = subjectColor
                        )
                    }
                } else if (!isUnlocked) {
                    Surface(
                        onClick = onDownloadClick,
                        shape = RoundedCornerShape(10.dp),
                        color = ExamGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ExamGold.copy(alpha = 0.35f)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = ExamGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isBengali) "আনলক" else "Unlock",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = ExamGold
                            )
                        }
                    }
                } else if (isSaved) {
                    Surface(
                        onClick = onDownloadClick,
                        shape = RoundedCornerShape(10.dp),
                        color = SecondaryEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.36f)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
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
                        color = subjectColor.copy(alpha = if (isDark) 0.22f else 0.10f),
                        border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.28f)),
                        modifier = Modifier.height(34.dp)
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
                                text = if (isBengali) "নোটস" else "Notes",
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
