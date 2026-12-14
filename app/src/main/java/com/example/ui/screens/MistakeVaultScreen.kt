package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.data.local.DeshExamDatabase
import com.example.data.local.QuestionEntity
import com.example.data.model.AssessmentMode
import com.example.data.model.toBengaliDigits
import com.example.ui.components.StudioAdaptiveContainer
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioListSkeleton
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.TertiaryAmber
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.concurrent.TimeUnit

private const val MISTAKE_SRS_PREFS = "mistake_srs_prefs"

/**
 * Spaced Repetition review state per wrong question:
 * stage 0 = New Mistake (Due Now)
 * stage 1 = Next review in 1 day
 * stage 2 = Next review in 3 days
 * stage 3 = Next review in 7 days
 * stage 4 = Mastered!
 */
private data class MistakeSrsRecord(
    val question: QuestionEntity,
    val options: List<String>,
    val stage: Int,
    val nextReviewAtMs: Long
) {
    val isMastered: Boolean get() = stage >= 4
    val isDueNow: Boolean get() = !isMastered && System.currentTimeMillis() >= nextReviewAtMs

    fun nextIntervalDays(): Int = when (stage) {
        0 -> 1
        1 -> 3
        2 -> 7
        else -> 14
    }
}

private enum class MistakeFilterTab {
    DUE_TODAY, ALL, MASTERED
}

private object MistakeSrsStore {
    fun getStage(context: Context, questionId: String): Int {
        val prefs = context.getSharedPreferences(MISTAKE_SRS_PREFS, Context.MODE_PRIVATE)
        return prefs.getInt("stage_$questionId", 0).coerceIn(0, 4)
    }

    fun getNextReviewAt(context: Context, questionId: String): Long {
        val prefs = context.getSharedPreferences(MISTAKE_SRS_PREFS, Context.MODE_PRIVATE)
        return prefs.getLong("next_$questionId", 0L)
    }

    fun advanceStage(context: Context, questionId: String): Pair<Int, Long> {
        val current = getStage(context, questionId)
        val nextStage = (current + 1).coerceAtMost(4)
        val daysDelay = when (nextStage) {
            1 -> 1L
            2 -> 3L
            3 -> 7L
            else -> 30L
        }
        val nextReviewMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysDelay)
        context.getSharedPreferences(MISTAKE_SRS_PREFS, Context.MODE_PRIVATE).edit {
            putInt("stage_$questionId", nextStage)
            putLong("next_$questionId", nextReviewMs)
        }
        return nextStage to nextReviewMs
    }

    fun resetStage(context: Context, questionId: String): Pair<Int, Long> {
        context.getSharedPreferences(MISTAKE_SRS_PREFS, Context.MODE_PRIVATE).edit {
            putInt("stage_$questionId", 0)
            putLong("next_$questionId", 0L)
        }
        return 0 to 0L
    }
}

private fun parseOptionsJson(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { idx -> arr.optString(idx, "") }.filter { it.isNotBlank() }
    } catch (_: Throwable) {
        emptyList()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistakeVaultScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    onStartMistakeQuiz: (AssessmentMode, String?, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var records by remember { mutableStateOf<List<MistakeSrsRecord>>(emptyList()) }
    var selectedTab by remember { mutableStateOf(MistakeFilterTab.DUE_TODAY) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val dao = DeshExamDatabase.getDatabase(context, scope).deshExamDao()
                val wrongIds = dao.getWrongAttemptedQuestionIds()
                if (wrongIds.isEmpty()) {
                    emptyList()
                } else {
                    dao.getQuestionsByIds(wrongIds).map { q ->
                        MistakeSrsRecord(
                            question = q,
                            options = parseOptionsJson(q.optionsJson),
                            stage = MistakeSrsStore.getStage(context, q.id),
                            nextReviewAtMs = MistakeSrsStore.getNextReviewAt(context, q.id)
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
        records = loaded
        isLoading = false
    }

    val dueCount = remember(records) { records.count { it.isDueNow } }
    val masteredCount = remember(records) { records.count { it.isMastered } }
    val filteredRecords = remember(records, selectedTab) {
        when (selectedTab) {
            MistakeFilterTab.DUE_TODAY -> records.filter { it.isDueNow }
            MistakeFilterTab.ALL -> records
            MistakeFilterTab.MASTERED -> records.filter { it.isMastered }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("mistake_vault_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBengali) "ভুল প্রশ্নের স্মার্ট ভল্ট" else "Smart Mistake Vault",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) "স্পেসড রিপিটিশন রিভিশন (১→৩→৭ দিন)" else "Spaced Repetition Revision (1→3→7d)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mistake_vault_back_btn")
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Summary Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF4338CA), Color(0xFF6D28D9))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBengali) "আজকের রিভিশন টার্গেট" else "Today's SRS Review",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isBengali) {
                                            "${dueCount.toBengaliDigits()}টি প্রশ্ন রিভিশনের জন্য তৈরি"
                                        } else {
                                            "$dueCount questions due for review"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .size(26.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MistakeKpiPill(
                                    label = if (isBengali) "মোট ভুল" else "Saved",
                                    value = if (isBengali) records.size.toBengaliDigits() else records.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                MistakeKpiPill(
                                    label = if (isBengali) "আজ বাকি" else "Due",
                                    value = if (isBengali) dueCount.toBengaliDigits() else dueCount.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                MistakeKpiPill(
                                    label = if (isBengali) "আয়ত্তে" else "Mastered",
                                    value = if (isBengali) masteredCount.toBengaliDigits() else masteredCount.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = {
                                    onStartMistakeQuiz(
                                        AssessmentMode.WEAK_AREA,
                                        null,
                                        if (isBengali) "ভুল প্রশ্নের স্মার্ট রিভিশন" else "Mistake Vault Revision Quiz"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = PrimaryIndigo
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("mistake_vault_start_quiz_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isBengali) "ভুল প্রশ্নগুলো দিয়ে কুইজ খেলুন" else "Launch Mistake Revision Quiz",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                if (!statusBanner.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SecondaryEmerald.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SecondaryEmerald)
                                Text(
                                    text = statusBanner!!,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Filter Chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            MistakeFilterTab.DUE_TODAY to if (isBengali) "আজকের ($dueCount)" else "Due ($dueCount)",
                            MistakeFilterTab.ALL to if (isBengali) "সব (${records.size})" else "All (${records.size})",
                            MistakeFilterTab.MASTERED to if (isBengali) "আয়ত্তে ($masteredCount)" else "Mastered ($masteredCount)"
                        )
                        tabs.forEach { (tab, label) ->
                            FilterChip(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                label = {
                                    Text(
                                        text = if (isBengali) label.toBengaliDigits() else label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("mistake_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                if (isLoading) {
                    item { StudioListSkeleton(itemCount = 4) }
                } else if (filteredRecords.isEmpty()) {
                    item {
                        StudioEmptyState(
                            icon = if (records.isEmpty()) Icons.Default.EmojiEvents else Icons.Default.TaskAlt,
                            title = if (records.isEmpty()) {
                                if (isBengali) "এখনো কোনো ভুল প্রশ্ন জমা হয়নি!" else "No Mistakes Logged Yet!"
                            } else {
                                if (isBengali) "এই তালিকায় কোনো প্রশ্ন বাকি নেই" else "All Caught Up Here!"
                            },
                            subtitle = if (records.isEmpty()) {
                                if (isBengali) "কুইজ বা মক টেস্টে কোনো প্রশ্ন ভুল হলে তা স্বয়ংক্রিয়ভাবে এখানে স্পেসড রিপিটিশনের জন্য জমা হবে।"
                                else "Any question missed during quizzes or mock tests will automatically appear here for spaced repetition."
                            } else {
                                if (isBengali) "দারুণ কাজ! আপনার নির্ধারিত রিভিশন সম্পূর্ণ হয়েছে।"
                                else "Great job! You have cleared all reviews in this bucket."
                            },
                            actionLabel = if (records.isEmpty()) {
                                if (isBengali) "অনুশীলন শুরু করুন" else "Start Practice"
                            } else null,
                            onActionClick = if (records.isEmpty()) {
                                {
                                    onStartMistakeQuiz(
                                        AssessmentMode.DAILY_10,
                                        null,
                                        if (isBengali) "দৈনিক অনুশীলন" else "Daily Practice"
                                    )
                                }
                            } else null
                        )
                    }
                } else {
                    items(filteredRecords, key = { it.question.id }) { item ->
                        val isExpanded = expandedId == item.question.id
                        MistakeCard(
                            record = item,
                            isExpanded = isExpanded,
                            isBengali = isBengali,
                            onToggleExpand = {
                                expandedId = if (isExpanded) null else item.question.id
                            },
                            onRemembered = {
                                val (newStage, newNext) = MistakeSrsStore.advanceStage(context, item.question.id)
                                records = records.map {
                                    if (it.question.id == item.question.id) {
                                        it.copy(stage = newStage, nextReviewAtMs = newNext)
                                    } else it
                                }
                                if (newStage >= 4) {
                                    viewModel.addRewardBonus(xp = 15, coins = 5)
                                    statusBanner = if (isBengali) {
                                        "প্রশ্নটি সম্পূর্ণ আয়ত্তে এসেছে! +১৫ XP এবং +৫ কয়েন বোনাস।"
                                    } else {
                                        "Question mastered! +15 XP & +5 Coins awarded."
                                    }
                                } else {
                                    val days = when (newStage) {
                                        1 -> 1
                                        2 -> 3
                                        else -> 7
                                    }
                                    statusBanner = if (isBengali) {
                                        "দারুণ! পরের রিভিশন ${days.toBengaliDigits()} দিন পর নির্ধারিত হলো।"
                                    } else {
                                        "Great! Next review scheduled in $days days."
                                    }
                                }
                            },
                            onReviewAgain = {
                                val (newStage, newNext) = MistakeSrsStore.resetStage(context, item.question.id)
                                records = records.map {
                                    if (it.question.id == item.question.id) {
                                        it.copy(stage = newStage, nextReviewAtMs = newNext)
                                    } else it
                                }
                                statusBanner = if (isBengali) {
                                    "আবার আজকের রিভিশন তালিকায় রাখা হলো।"
                                } else {
                                    "Kept in today's review queue for extra practice."
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeKpiPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun MistakeCard(
    record: MistakeSrsRecord,
    isExpanded: Boolean,
    isBengali: Boolean,
    onToggleExpand: () -> Unit,
    onRemembered: () -> Unit,
    onReviewAgain: () -> Unit
) {
    val stageColor = when {
        record.isMastered -> CorrectGreen
        record.stage >= 2 -> PrimaryIndigo
        record.stage == 1 -> TertiaryAmber
        else -> WrongRed
    }
    val stageLabel = when {
        record.isMastered -> if (isBengali) "আয়ত্তে" else "Mastered"
        record.stage == 3 -> if (isBengali) "ধাপ ৩ (৭ দিন)" else "Stage 3 (7d)"
        record.stage == 2 -> if (isBengali) "ধাপ ২ (৩ দিন)" else "Stage 2 (3d)"
        record.stage == 1 -> if (isBengali) "ধাপ ১ (১ দিন)" else "Stage 1 (1d)"
        else -> if (isBengali) "নতুন ভুল" else "Due Now"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .testTag("mistake_card_${record.question.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = stageColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stageLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = stageColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isBengali) "উত্তর দেখুন" else "Toggle answer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = record.question.question,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val correctText = record.options.getOrNull(record.question.correctOptionIndex)
                        ?: record.question.correctAnswerText
                    if (correctText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CorrectGreen.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CorrectGreen)
                                Text(
                                    text = (if (isBengali) "সঠিক উত্তর: " else "Correct Answer: ") + correctText,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (record.question.explanation.isNotBlank()) {
                        Text(
                            text = record.question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReviewAgain,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mistake_again_btn_${record.question.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isBengali) "আবার পড়ব" else "Review Again",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Button(
                            onClick = onRemembered,
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryEmerald),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mistake_remembered_btn_${record.question.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (record.stage >= 3) {
                                    if (isBengali) "আয়ত্তে (+XP)" else "Master (+XP)"
                                } else {
                                    if (isBengali) "মনে আছে (${record.nextIntervalDays().toBengaliDigits()} দিন)" else "Got It (${record.nextIntervalDays()}d)"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
