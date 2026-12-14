package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DeshExamDatabase
import com.example.data.model.toBengaliDigits
import com.example.ui.components.StudioAdaptiveContainer
import com.example.ui.theme.AppProgressBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.TertiaryAmber
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentReportScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    var weeklyStudyMinutes by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        weeklyStudyMinutes = withContext(Dispatchers.IO) {
            val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
            val quizSecs = runCatching {
                DeshExamDatabase.getDatabase(context, scope)
                    .deshExamDao()
                    .getTimeSpentSecondsSinceOnce(sevenDaysAgo)
            }.getOrDefault(0L)
            val focusPrefs = context.getSharedPreferences("focus_timer_prefs", Context.MODE_PRIVATE)
            val focusMins = focusPrefs.all.entries
                .filter { it.key.startsWith("mins_") }
                .sumOf { (it.value as? Int) ?: 0 }
            ((quizSecs / 60L).toInt() + focusMins).coerceAtLeast(0)
        }
    }

    val strongestSubject = remember(subjects, isBengali) {
        val top = subjects.maxByOrNull { it.masteryPercentage }
        if (top != null) {
            if (isBengali) top.nameBengali else top.nameEnglish
        } else {
            if (isBengali) "এখনো নির্ধারিত নয়" else "Not enough data"
        }
    }

    val weakestSubject = remember(subjects, isBengali) {
        val low = subjects.minByOrNull { it.masteryPercentage }
        if (low != null) {
            if (isBengali) low.nameBengali else low.nameEnglish
        } else {
            if (isBengali) "নিয়মিত অনুশীলন করুন" else "Keep practicing"
        }
    }

    val studyTimeLabel = remember(weeklyStudyMinutes, isBengali) {
        val h = weeklyStudyMinutes / 60
        val m = weeklyStudyMinutes % 60
        if (isBengali) {
            if (h > 0) "${h.toBengaliDigits()} ঘ. ${m.toBengaliDigits()} মি."
            else "${m.toBengaliDigits()} মি."
        } else {
            if (h > 0) "${h}h ${m}m" else "${m}m"
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("parent_report_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBengali) "অভিভাবক রিপোর্ট কার্ড" else "Parent Weekly Report",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) "সাপ্তাহিক অগ্রগতি ও PDF শেয়ার" else "Weekly progress summary & PDF share",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("parent_report_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "পিছনে যান" else "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        StudioAdaptiveContainer(
            modifier = Modifier
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Report Header Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF3730A3))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBengali) "সাপ্তাহিক অভিভাবক রিপোর্ট" else "Weekly Guardian Summary",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFA5B4FC)
                                    )
                                    Text(
                                        text = profile.name.ifBlank { if (isBengali) "শিক্ষার্থী" else "Student" },
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${profile.targetExam} • ${profile.school.ifBlank { profile.district.ifBlank { "WBBSE" } }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Assessment,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ParentKpiBadge(
                                    label = if (isBengali) "সাপ্তাহিক পড়া" else "Weekly Time",
                                    value = studyTimeLabel,
                                    modifier = Modifier.weight(1f)
                                )
                                ParentKpiBadge(
                                    label = if (isBengali) "সঠিকতা" else "Accuracy",
                                    value = if (isBengali) "${profile.overallAccuracy.toBengaliDigits()}%" else "${profile.overallAccuracy}%",
                                    modifier = Modifier.weight(1f)
                                )
                                ParentKpiBadge(
                                    label = if (isBengali) "স্ট্রিক" else "Streak",
                                    value = if (isBengali) "${profile.currentStreak.toBengaliDigits()} দিন" else "${profile.currentStreak}d",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Action Share Buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val file = PdfReportGenerator.generateWeeklyParentReportPdf(
                                    context = context,
                                    profile = profile,
                                    subjects = subjects,
                                    weeklyStudyMinutes = weeklyStudyMinutes,
                                    strongestSubjectName = strongestSubject,
                                    weakestSubjectName = weakestSubject,
                                    isBengali = isBengali
                                )
                                if (file != null) {
                                    PdfReportGenerator.sharePdf(context, file, isBengali)
                                } else {
                                    Toast.makeText(
                                        context,
                                        if (isBengali) "PDF তৈরি করা যায়নি" else "Could not generate PDF",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("parent_share_pdf_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBengali) "PDF শেয়ার" else "Share PDF", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                PdfReportGenerator.shareWeeklyTextSummary(
                                    context = context,
                                    profile = profile,
                                    weeklyStudyMinutes = weeklyStudyMinutes,
                                    strongestSubject = strongestSubject,
                                    weakestSubject = weakestSubject,
                                    isBengali = isBengali
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("parent_share_whatsapp_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBengali) "WhatsApp শেয়ার" else "Share Summary", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Strengths & Focus Area Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isBengali) "সাপ্তাহিক মূল্যায়ন ও পরামর্শ" else "Strengths & Action Guidance",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = CorrectGreen)
                                Column {
                                    Text(
                                        text = if (isBengali) "সবচেয়ে শক্তিশালী বিষয়" else "Strongest Subject",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = strongestSubject,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = CorrectGreen
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = TertiaryAmber)
                                Column {
                                    Text(
                                        text = if (isBengali) "যে বিষয়ে বেশি সময় দেওয়া প্রয়োজন" else "Needs Extra Revision Focus",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = weakestSubject,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = TertiaryAmber
                                    )
                                }
                            }
                        }
                    }
                }

                // Subject Breakdown
                item {
                    Text(
                        text = if (isBengali) "বিষয়ভিত্তিক অগ্রগতি" else "Subject-Wise Mastery",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                items(subjects, key = { it.id }) { subject ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isBengali) subject.nameBengali else subject.nameEnglish,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = if (isBengali) "${subject.masteryPercentage.toBengaliDigits()}%" else "${subject.masteryPercentage}%",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SecondaryEmerald
                                )
                            }
                            AppProgressBar(
                                progress = (subject.masteryPercentage / 100f).coerceIn(0f, 1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentKpiBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1
            )
        }
    }
}
