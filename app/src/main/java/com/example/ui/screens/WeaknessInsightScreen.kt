package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.R
import com.example.data.model.SubjectCode
import com.example.data.model.SubjectItem
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ResolvedWeakTopic(
    val topicId: String,
    val title: String,
    val subjectLabel: String,
    val mistakeCount: Int
)

private data class WeaknessSubjectVisual(
    val accent: Color,
    @DrawableRes val illustrationRes: Int
)

private fun visualForWeaknessSubject(subject: SubjectItem): WeaknessSubjectVisual {
    val raw = "${subject.id} ${subject.name} ${subject.code.name}".lowercase()
    return when {
        raw.contains("grammar") || raw.contains("ব্যাকরণ") -> WeaknessSubjectVisual(Color(0xFF7C3AED), R.drawable.img_subject_grammar)
        raw.contains("sahayak") || raw.contains("সহায়ক") || raw.contains("koni") -> WeaknessSubjectVisual(Color(0xFF8B5CF6), R.drawable.img_subject_books)
        subject.code == SubjectCode.BENGALI || raw.contains("bengali") || raw.contains("বাংলা") -> WeaknessSubjectVisual(Color(0xFF4F46E5), R.drawable.img_subject_bengali)
        subject.code == SubjectCode.ENGLISH || raw.contains("english") || raw.contains("ইংরেজি") -> WeaknessSubjectVisual(Color(0xFF2563EB), R.drawable.img_subject_english)
        subject.code == SubjectCode.MATHEMATICS || raw.contains("math") || raw.contains("গণিত") -> WeaknessSubjectVisual(Color(0xFF7C3AED), R.drawable.img_subject_math)
        subject.code == SubjectCode.PHYSICAL_SCIENCE || raw.contains("phys") || raw.contains("ভৌত") -> WeaknessSubjectVisual(Color(0xFF0D9488), R.drawable.img_subject_physics)
        subject.code == SubjectCode.LIFE_SCIENCE || raw.contains("life") || raw.contains("bio") || raw.contains("জীবন") -> WeaknessSubjectVisual(Color(0xFF15803D), R.drawable.img_subject_biology)
        subject.code == SubjectCode.HISTORY || raw.contains("hist") || raw.contains("ইতিহাস") -> WeaknessSubjectVisual(Color(0xFFD97706), R.drawable.img_subject_history)
        subject.code == SubjectCode.GEOGRAPHY || raw.contains("geo") || raw.contains("ভূগোল") -> WeaknessSubjectVisual(Color(0xFF0284C7), R.drawable.img_subject_geography)
        else -> WeaknessSubjectVisual(PrimaryIndigo, R.drawable.img_subject_books)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeaknessInsightScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onStartRevision: () -> Unit = {}
) {
    BackHandler { onBack() }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val weakTopics by viewModel.weakTopics.collectAsStateWithLifecycle()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    var resolvedWeakTopics by remember { mutableStateOf<List<ResolvedWeakTopic>>(emptyList()) }

    // Refresh weak topics whenever screen opens
    LaunchedEffect(Unit) {
        viewModel.loadWeakTopics()
    }

    // Resolve actual topic titles & subject labels from Room instead of showing raw DB IDs
    LaunchedEffect(weakTopics, subjects, isBengali) {
        if (weakTopics.isEmpty()) {
            resolvedWeakTopics = emptyList()
        } else {
            val subjectMap = subjects.associateBy { it.id }
            val resolved = withContext(Dispatchers.IO) {
                weakTopics.map { mistake ->
                    val entity = runCatching { viewModel.repository.getTopicByIdOnce(mistake.topicId) }.getOrNull()
                    val subItem = entity?.subjectId?.let { subjectMap[it] }
                    val subLabel = when {
                        subItem != null -> if (isBengali) subItem.nameBengali else subItem.nameEnglish
                        else -> if (isBengali) "নির্বাচিত অধ্যায়" else "Syllabus Topic"
                    }
                    val topicTitle = entity?.title?.takeIf { it.isNotBlank() }
                        ?: if (isBengali) "গুরুত্বপূর্ণ অনুশীলন অধ্যায়" else "Practice Topic"
                    ResolvedWeakTopic(
                        topicId = mistake.topicId,
                        title = topicTitle,
                        subjectLabel = subLabel,
                        mistakeCount = mistake.mistakeCount
                    )
                }
            }
            resolvedWeakTopics = resolved
        }
    }

    // Sort subjects by lowest mastery first so areas needing practice are prioritized
    val prioritizedSubjects = remember(subjects) {
        subjects.sortedWith(
            compareBy<SubjectItem> { it.masteryPercentage }
                .thenBy { it.completedChapters }
        )
    }

    val totalMistakes = remember(weakTopics) { weakTopics.sumOf { it.mistakeCount } }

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
                            modifier = Modifier.testTag("weakness_back_btn")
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
                                text = if (isBengali) "দুর্বলতা ও প্রস্তুতি বিশ্লেষণ" else "Weakness & Readiness",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) "স্মার্ট অনুশীলন ও নির্ভুলতা রিপোর্ট" else "Smart accuracy & topic mastery report",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.loadWeakTopics() },
                            modifier = Modifier.testTag("weakness_refresh_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (isBengali) "রিফ্রেশ করুন" else "Refresh",
                                tint = PrimaryIndigo
                            )
                        }
                    }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Editorial Summary Banner with Real Live KPIs
                item(key = "weakness_hero_summary") {
                    val hasWeakness = weakTopics.isNotEmpty()
                    val accent = if (hasWeakness) Color(0xFFDC2626) else PrimaryIndigo

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                        shadowElevation = if (isDark) 0.dp else 1.5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            accent.copy(alpha = if (isDark) 0.14f else 0.06f),
                                            MaterialTheme.colorScheme.surface
                                        )
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = accent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_tool_progress),
                                        contentDescription = if (isBengali) "প্রস্তুতি বিশ্লেষণ" else "Progress analysis",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = accent.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (isBengali) "স্মার্ট বিশ্লেষণ" else "Smart Analysis",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = when {
                                            hasWeakness -> if (isBengali) {
                                                "${toBengaliDigits(weakTopics.size)}টি অধ্যায়ে বিশেষ নজর দিন"
                                            } else {
                                                "${weakTopics.size} topics need extra focus"
                                            }
                                            profile.totalQuestionsAnswered > 0 -> if (isBengali) {
                                                "আপনার প্রস্তুতি দারুণ এগোচ্ছে"
                                            } else {
                                                "Your preparation is on track"
                                            }
                                            else -> if (isBengali) {
                                                "প্রথম মক টেস্ট দিয়ে রিপোর্ট চালু করুন"
                                            } else {
                                                "Take a mock test to unlock insights"
                                            }
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Real KPI Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InsightStatPill(
                                    label = if (isBengali) "নির্ভুলতা" else "Accuracy",
                                    value = if (isBengali) "${toBengaliDigits(profile.overallAccuracy)}%" else "${profile.overallAccuracy}%",
                                    accent = SecondaryEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                                InsightStatPill(
                                    label = if (isBengali) "মোট প্রশ্ন" else "Answered",
                                    value = if (isBengali) "${toBengaliDigits(profile.totalQuestionsAnswered)}টি" else "${profile.totalQuestionsAnswered}",
                                    accent = PrimaryIndigo,
                                    modifier = Modifier.weight(1f)
                                )
                                InsightStatPill(
                                    label = if (isBengali) "চিহ্নিত ভুল" else "Mistakes",
                                    value = if (isBengali) "${toBengaliDigits(totalMistakes)}টি" else "$totalMistakes",
                                    accent = if (totalMistakes > 0) WrongRed else SecondaryEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 2. Weak Topics List OR Actionable Clean Status Card
                if (resolvedWeakTopics.isEmpty()) {
                    item(key = "weakness_clean_status_card") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weakness_empty_state_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(SecondaryEmerald.copy(alpha = 0.13f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (profile.totalQuestionsAnswered > 0) Icons.Default.CheckCircle else Icons.Default.TrendingUp,
                                            contentDescription = null,
                                            tint = SecondaryEmerald,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (profile.totalQuestionsAnswered > 0) {
                                                if (isBengali) "এখনো কোনো দুর্বলতা ধরা পড়েনি" else "No weak topics detected yet"
                                            } else {
                                                if (isBengali) "দুর্বলতা বিশ্লেষণের জন্য প্রস্তুত" else "Ready to analyze your performance"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (profile.totalQuestionsAnswered > 0) {
                                                if (isBengali) {
                                                    "মক টেস্ট ও কুইজ চালিয়ে যান — কোথাও ভুল হলেই সেই অধ্যায় এখানে চলে আসবে।"
                                                } else {
                                                    "Keep taking mock tests — any topic with mistakes will be highlighted here."
                                                }
                                            } else {
                                                if (isBengali) {
                                                    "একটি মক টেস্ট বা অধ্যায় কুইজ দিলে আপনার দুর্বল অধ্যায় ও রিভিশন পরিকল্পনা এখানে দেখাবে।"
                                                } else {
                                                    "Complete a mock test or chapter quiz to detect weak topics and get a revision plan."
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Equal-height direct CTA buttons (no dead empty screen!)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        onClick = onStartRevision,
                                        shape = RoundedCornerShape(11.dp),
                                        color = PrimaryIndigo,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("weakness_start_mock_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (isBengali) "মক টেস্ট দিন" else "Take Mock Test",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = { viewModel.navigateTo(AppScreen.DOUBT_SOLVER) },
                                        shape = RoundedCornerShape(11.dp),
                                        color = SecondaryEmerald.copy(alpha = if (isDark) 0.18f else 0.10f),
                                        border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("weakness_ask_doubt_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = SecondaryEmerald,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (isBengali) "ডাউট সমাধান" else "Ask Doubt",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                ),
                                                color = SecondaryEmerald,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item(key = "weak_topics_header") {
                        WeaknessSectionHeader(
                            title = if (isBengali) "মনোযোগ দেওয়ার মতো অধ্যায়সমূহ" else "Topics Needing Attention",
                            countText = if (isBengali) "${toBengaliDigits(resolvedWeakTopics.size)}টি" else "${resolvedWeakTopics.size}",
                            badgeText = if (isBengali) "রিভিশন জরুরি" else "Priority",
                            accent = WrongRed
                        )
                    }

                    items(resolvedWeakTopics, key = { it.topicId }) { item ->
                        WeakTopicPriorityCard(
                            item = item,
                            isBengali = isBengali,
                            onPracticeClick = { viewModel.openTopicStudy(item.topicId) }
                        )
                    }

                    item(key = "weak_topics_revision_cta") {
                        Surface(
                            onClick = onStartRevision,
                            shape = RoundedCornerShape(13.dp),
                            color = PrimaryIndigo,
                            shadowElevation = if (isDark) 0.dp else 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("weakness_revision_test_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = if (isBengali) "দুর্বল অধ্যায়গুলোর রিভিশন টেস্ট শুরু করুন" else "Start Targeted Revision Test",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 3. Real Subject-by-Subject Readiness Breakdown (Zero mock data — real Room/profile mastery)
                if (prioritizedSubjects.isNotEmpty()) {
                    item(key = "subject_readiness_header") {
                        Spacer(modifier = Modifier.height(2.dp))
                        WeaknessSectionHeader(
                            title = if (isBengali) "বিষয়ভিত্তিক প্রস্তুতি ও দক্ষতা" else "Subject-wise Readiness",
                            countText = if (isBengali) "${toBengaliDigits(prioritizedSubjects.size)}টি" else "${prioritizedSubjects.size}",
                            badgeText = if (isBengali) "অগ্রগতি" else "Progress",
                            accent = PrimaryIndigo
                        )
                    }

                    items(prioritizedSubjects, key = { "readiness_${it.id}" }) { subject ->
                        SubjectReadinessRowCard(
                            subject = subject,
                            isBengali = isBengali,
                            onClick = { viewModel.openSubjectDetailById(subject.id) }
                        )
                    }
                }

                // 4. Quick Revision Shortcuts Row
                item(key = "weakness_quick_tools") {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickInsightToolCard(
                            icon = Icons.Default.Style,
                            title = if (isBengali) "ফ্ল্যাশকার্ড রিভিশন" else "Flashcards",
                            subtitle = if (isBengali) "দ্রুত সূত্র ও মূল পয়েন্ট" else "Quick recall deck",
                            accent = Color(0xFF7C3AED),
                            onClick = { viewModel.navigateTo(AppScreen.FLASHCARDS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weakness_quick_flashcards")
                        )
                        QuickInsightToolCard(
                            icon = Icons.Default.Psychology,
                            title = if (isBengali) "ডাউট সমাধান" else "Doubt Solver",
                            subtitle = if (isBengali) "কঠিন প্রশ্নের সহজ ব্যাখ্যা" else "Step-by-step help",
                            accent = Color(0xFF0D9488),
                            onClick = { viewModel.navigateTo(AppScreen.DOUBT_SOLVER) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weakness_quick_doubt")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                ),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeaknessSectionHeader(
    title: String,
    countText: String,
    badgeText: String,
    accent: Color
) {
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
                    .background(accent)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.11f)
            ) {
                Text(
                    text = countText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(7.dp),
            color = accent.copy(alpha = 0.10f)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = accent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            )
        }
    }
}

@Composable
private fun WeakTopicPriorityCard(
    item: ResolvedWeakTopic,
    isBengali: Boolean,
    onPracticeClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val severityColor = if (item.mistakeCount >= 3) WrongRed else Color(0xFFD97706)

    Surface(
        onClick = onPracticeClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, severityColor.copy(alpha = 0.30f)),
        shadowElevation = if (isDark) 0.dp else 1.2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weak_topic_card_${item.topicId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(severityColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = severityColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.subjectLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = severityColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (isBengali) "${toBengaliDigits(item.mistakeCount)}টি ভুল" else "${item.mistakeCount} errors",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = severityColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onPracticeClick,
                shape = RoundedCornerShape(10.dp),
                color = PrimaryIndigo.copy(alpha = if (isDark) 0.22f else 0.10f),
                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.28f)),
                modifier = Modifier.height(32.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isBengali) "পড়ুন" else "Revise",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = PrimaryIndigo
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectReadinessRowCard(
    subject: SubjectItem,
    isBengali: Boolean,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val visual = remember(subject.id, subject.code) { visualForWeaknessSubject(subject) }
    val mastery = subject.masteryPercentage.coerceIn(0, 100)
    val statusColor = when {
        mastery >= 75 -> CorrectGreen
        mastery >= 40 -> Color(0xFFD97706)
        else -> visual.accent
    }
    val statusText = when {
        mastery >= 75 -> if (isBengali) "চমৎকার" else "Strong"
        mastery >= 40 -> if (isBengali) "চলমান" else "In Progress"
        mastery > 0 -> if (isBengali) "নজর দিন" else "Focus"
        else -> if (isBengali) "শুরু করুন" else "Start"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .testTag("weakness_subject_${subject.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Full-height Editorial Subject Illustration matching the card height
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .fillMaxHeight()
                    .background(visual.accent.copy(alpha = 0.12f))
            ) {
                Image(
                    painter = painterResource(id = visual.illustrationRes),
                    contentDescription = if (isBengali) subject.nameBengali else subject.nameEnglish,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(visual.accent.copy(alpha = 0.18f))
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
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isBengali) subject.nameBengali else subject.nameEnglish,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.11f)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { mastery / 100f },
                            color = statusColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = if (isBengali) {
                                "${toBengaliDigits(subject.completedChapters)}/${toBengaliDigits(subject.totalChapters)} অধ্যায়"
                            } else {
                                "${subject.completedChapters}/${subject.totalChapters} ch"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickInsightToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f) else Color(0xFFE5E7EB)
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
