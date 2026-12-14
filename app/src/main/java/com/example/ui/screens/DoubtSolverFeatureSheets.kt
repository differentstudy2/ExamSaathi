package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.DoubtFlashcard
import com.example.data.ai.DoubtPracticeMcq
import com.example.data.ai.DoubtPracticePack
import com.example.data.ai.TutorResponseMode
import com.example.data.local.BookmarkedDoubtRecord
import com.example.data.local.SavedDoubtSession
import com.example.data.model.toBengaliDigits
import com.example.ui.components.MarkdownKaTeXContent
import com.example.ui.components.StudentAvatar
import com.example.ui.components.formatInlineMarkdownAndMath
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.PracticePackUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SheetAccentGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF4F46E5), Color(0xFF2563EB), Color(0xFF9333EA))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtPracticePackSheet(
    state: PracticePackUiState,
    isBengali: Boolean,
    onRetry: (ResolvedDoubt) -> Unit,
    onDismiss: () -> Unit
) {
    if (state is PracticePackUiState.Idle) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("doubt_practice_pack_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SheetAccentGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Quiz,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isBengali) "তাৎক্ষণিক কুইজ ও ফ্ল্যাশকার্ড" else "Instant Quiz & Flashcards",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val subtitle = when (state) {
                            is PracticePackUiState.Success -> state.pack.topicTitle
                            is PracticePackUiState.Loading -> state.topicLabel
                            else -> if (isBengali) "এআই অনুশীলন প্যাক" else "AI Practice Pack"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("practice_pack_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isBengali) "বন্ধ করুন" else "Close"
                    )
                }
            }

            when (state) {
                is PracticePackUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = PrimaryIndigo,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (isBengali) {
                                "আপনার ডাউট থেকে বোর্ড-স্টাইল MCQ এবং রিভিশন ফ্ল্যাশকার্ড তৈরি হচ্ছে..."
                            } else {
                                "Generating board-style MCQs and revision flashcards from your doubt..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is PracticePackUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = WrongRed,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { onRetry(state.sourceDoubt) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("practice_pack_retry_btn")
                        ) {
                            Text(if (isBengali) "আবার চেষ্টা করুন" else "Try Again")
                        }
                    }
                }

                is PracticePackUiState.Success -> {
                    PracticePackLoadedContent(
                        pack = state.pack,
                        isBengali = isBengali
                    )
                }

                PracticePackUiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun PracticePackLoadedContent(
    pack: DoubtPracticePack,
    isBengali: Boolean
) {
    var selectedTab by remember(pack) { mutableIntStateOf(0) }
    val selectedAnswers = remember(pack) { mutableStateMapOf<Int, Int>() }

    // 2-Tab Pill Switcher (Quiz / Flashcards)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val quizCount = if (isBengali) pack.mcqs.size.toBengaliDigits() else pack.mcqs.size.toString()
        val cardCount = if (isBengali) pack.flashcards.size.toBengaliDigits() else pack.flashcards.size.toString()

        SheetSegmentTab(
            label = if (isBengali) "কুইজ ($quizCount)" else "Quiz ($quizCount)",
            icon = Icons.Filled.CheckCircle,
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            modifier = Modifier
                .weight(1f)
                .testTag("practice_tab_quiz")
        )
        SheetSegmentTab(
            label = if (isBengali) "ফ্ল্যাশকার্ড ($cardCount)" else "Flashcards ($cardCount)",
            icon = Icons.Filled.Style,
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            modifier = Modifier
                .weight(1f)
                .testTag("practice_tab_flashcards")
        )
    }

    if (selectedTab == 0) {
        val answeredCount = selectedAnswers.size
        val correctCount = selectedAnswers.entries.count { (qIdx, optIdx) ->
            pack.mcqs.getOrNull(qIdx)?.correctIndex == optIdx
        }

        if (answeredCount > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SecondaryEmerald.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBengali) "আপনার স্কোর" else "Your Score",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SecondaryEmerald
                    )
                    val scoreLabel = if (isBengali) {
                        "${correctCount.toBengaliDigits()} / ${pack.mcqs.size.toBengaliDigits()}"
                    } else {
                        "$correctCount / ${pack.mcqs.size}"
                    }
                    Text(
                        text = scoreLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SecondaryEmerald
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 430.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(pack.mcqs) { qIdx, mcq ->
                PracticeMcqCard(
                    index = qIdx,
                    mcq = mcq,
                    selectedOption = selectedAnswers[qIdx],
                    isBengali = isBengali,
                    onSelectOption = { optIdx ->
                        if (selectedAnswers[qIdx] == null) {
                            selectedAnswers[qIdx] = optIdx
                        }
                    }
                )
            }
        }
    } else {
        PracticeFlashcardDeck(
            flashcards = pack.flashcards,
            isBengali = isBengali
        )
    }
}

@Composable
private fun PracticeMcqCard(
    index: Int,
    mcq: DoubtPracticeMcq,
    selectedOption: Int?,
    isBengali: Boolean,
    onSelectOption: (Int) -> Unit
) {
    val isAnswered = selectedOption != null
    val qNumber = if (isBengali) "${(index + 1).toBengaliDigits()}." else "${index + 1}."
    val codeBg = MaterialTheme.colorScheme.surfaceVariant
    val formattedQuestion = remember(mcq.question) {
        formatInlineMarkdownAndMath("$qNumber ${mcq.question}", codeBg, PrimaryIndigo)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = formattedQuestion,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            mcq.options.forEachIndexed { optIdx, optionText ->
                val isSelected = selectedOption == optIdx
                val isCorrectOpt = optIdx == mcq.correctIndex
                val formattedOpt = remember(optionText) {
                    formatInlineMarkdownAndMath(optionText, codeBg, PrimaryIndigo)
                }

                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOpt -> SecondaryEmerald.copy(alpha = 0.14f)
                    isSelected && !isCorrectOpt -> WrongRed.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOpt -> SecondaryEmerald
                    isSelected && !isCorrectOpt -> WrongRed
                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                }

                Surface(
                    onClick = { onSelectOption(optIdx) },
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_mcq_${index}_opt_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val letter = ('A' + optIdx).toString()
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isAnswered && isCorrectOpt -> SecondaryEmerald
                                        isAnswered && isSelected -> WrongRed
                                        else -> PrimaryIndigo.copy(alpha = 0.12f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isAnswered && (isCorrectOpt || isSelected)) Color.White else PrimaryIndigo
                            )
                        }
                        Text(
                            text = formattedOpt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrectOpt) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = SecondaryEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (isAnswered && isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = WrongRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (isAnswered && mcq.explanation.isNotBlank()) {
                val formattedExp = remember(mcq.explanation) {
                    formatInlineMarkdownAndMath(mcq.explanation, codeBg, PrimaryIndigo)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PrimaryIndigo.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formattedExp,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeFlashcardDeck(
    flashcards: List<DoubtFlashcard>,
    isBengali: Boolean
) {
    if (flashcards.isEmpty()) {
        Text(
            text = if (isBengali) "কোনো ফ্ল্যাশকার্ড পাওয়া যায়নি।" else "No flashcards available.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 24.dp)
        )
        return
    }

    var currentIndex by remember(flashcards) { mutableIntStateOf(0) }
    var isFlipped by remember(flashcards, currentIndex) { mutableStateOf(false) }
    val card = flashcards[currentIndex]

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val progressLabel = if (isBengali) {
            "কার্ড ${(currentIndex + 1).toBengaliDigits()} / ${flashcards.size.toBengaliDigits()}"
        } else {
            "Card ${currentIndex + 1} of ${flashcards.size}"
        }
        Text(
            text = progressLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            onClick = { isFlipped = !isFlipped },
            shape = RoundedCornerShape(24.dp),
            color = if (isFlipped) SecondaryEmerald.copy(alpha = 0.10f) else PrimaryIndigo.copy(alpha = 0.08f),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isFlipped) SecondaryEmerald.copy(alpha = 0.45f) else PrimaryIndigo.copy(alpha = 0.35f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp)
                .testTag("practice_flashcard_surface")
        ) {
            AnimatedContent(
                targetState = isFlipped,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "flashcard_flip"
            ) { showingBack ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (showingBack) SecondaryEmerald else PrimaryIndigo
                    ) {
                        Text(
                            text = if (showingBack) {
                                if (isBengali) "উত্তর / সূত্র" else "ANSWER"
                            } else {
                                if (isBengali) "প্রশ্ন / ধারণা" else "QUESTION"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    val cardCodeBg = MaterialTheme.colorScheme.surfaceVariant
                    val formattedCardText = remember(card.front, card.back, showingBack) {
                        formatInlineMarkdownAndMath(
                            raw = if (showingBack) card.back else card.front,
                            inlineCodeBg = cardCodeBg,
                            accentColor = if (showingBack) SecondaryEmerald else PrimaryIndigo
                        )
                    }
                    Text(
                        text = formattedCardText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 25.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = if (isBengali) "উল্টাতে কার্ডে ট্যাপ করুন" else "Tap card to flip",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (currentIndex > 0) {
                        currentIndex--
                        isFlipped = false
                    }
                },
                enabled = currentIndex > 0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("flashcard_prev_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isBengali) "পূর্ববর্তী" else "Previous")
            }

            Button(
                onClick = {
                    if (currentIndex < flashcards.lastIndex) {
                        currentIndex++
                        isFlipped = false
                    } else {
                        currentIndex = 0
                        isFlipped = false
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("flashcard_next_btn")
            ) {
                Text(
                    if (currentIndex < flashcards.lastIndex) {
                        if (isBengali) "পরবর্তী" else "Next"
                    } else {
                        if (isBengali) "শুরু থেকে" else "Restart"
                    }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

private enum class HistoryDateBucket {
    TODAY,
    YESTERDAY,
    LAST_7_DAYS,
    OLDER
}

private fun classifySessionDateBucket(updatedAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): HistoryDateBucket {
    if (updatedAtMillis <= 0L) return HistoryDateBucket.OLDER
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOfToday = cal.timeInMillis
    val startOfYesterday = startOfToday - 24L * 60L * 60L * 1000L
    val startOfLast7Days = startOfToday - 7L * 24L * 60L * 60L * 1000L

    return when {
        updatedAtMillis >= startOfToday -> HistoryDateBucket.TODAY
        updatedAtMillis >= startOfYesterday -> HistoryDateBucket.YESTERDAY
        updatedAtMillis >= startOfLast7Days -> HistoryDateBucket.LAST_7_DAYS
        else -> HistoryDateBucket.OLDER
    }
}

private fun HistoryDateBucket.label(isBengali: Boolean): String = when (this) {
    HistoryDateBucket.TODAY -> if (isBengali) "আজ" else "Today"
    HistoryDateBucket.YESTERDAY -> if (isBengali) "গতকাল" else "Yesterday"
    HistoryDateBucket.LAST_7_DAYS -> if (isBengali) "গত ৭ দিন" else "Previous 7 Days"
    HistoryDateBucket.OLDER -> if (isBengali) "পুরোনো চ্যাট" else "Older"
}

/**
 * Crisp ChatGPT-style square-with-pencil compose icon shared by Top Bar and Side Drawer.
 */
@Composable
fun ChatGptComposeIcon(
    tint: Color,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = w * 0.09f
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Open-top-right rounded square
        val boxPath = Path().apply {
            moveTo(w * 0.54f, h * 0.16f)
            lineTo(w * 0.24f, h * 0.16f)
            quadraticTo(w * 0.12f, h * 0.16f, w * 0.12f, h * 0.28f)
            lineTo(w * 0.12f, h * 0.76f)
            quadraticTo(w * 0.12f, h * 0.88f, w * 0.24f, h * 0.88f)
            lineTo(w * 0.72f, h * 0.88f)
            quadraticTo(w * 0.84f, h * 0.88f, w * 0.84f, h * 0.76f)
            lineTo(w * 0.84f, h * 0.46f)
        }
        drawPath(path = boxPath, color = tint, style = stroke)

        // Diagonal pencil shaft
        drawLine(
            color = tint,
            start = Offset(w * 0.45f, h * 0.55f),
            end = Offset(w * 0.86f, h * 0.14f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Exact ChatGPT-style slide-in Side Drawer for ExamSaathi AI:
 * - Top Search pill + Square Compose New Chat button
 * - Quick Mode shortcuts (ExamSaathi AI, Grade Sheet, Hint Mode, Board Notes)
 * - Clean date-grouped chat history list (Today / Yesterday / Previous 7 Days / Older)
 * - Pinned bottom profile row with credits, bookmarks switcher, and exit to ExamSaathi Home
 */
@Composable
fun DoubtHistorySideDrawer(
    sessions: List<SavedDoubtSession>,
    bookmarks: List<BookmarkedDoubtRecord>,
    activeSessionId: String,
    studentName: String,
    studentClassName: String,
    studentAvatarUri: String,
    studentGooglePhotoUrl: String? = null,
    isBengali: Boolean,
    onNewChat: () -> Unit,
    onOpenSession: (SavedDoubtSession) -> Unit,
    onDeleteSession: (String) -> Unit,
    onCopyBookmark: (BookmarkedDoubtRecord) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onExitToHome: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val drawerBg = if (isDark) Color(0xFF141416) else Color(0xFFFFFFFF)
    val searchBg = if (isDark) Color(0xFF202124) else Color(0xFFF3F4F6)
    val dividerColor = if (isDark) Color(0xFF27282C) else Color(0xFFECEEF2)
    val activeRowBg = if (isDark) Color(0xFF232429) else Color(0xFFF3F4F7)

    var showingBookmarks by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSessions = remember(sessions, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) sessions
        else sessions.filter {
            it.title.lowercase().contains(q) || it.subject.lowercase().contains(q)
        }
    }

    val groupedSessions = remember(filteredSessions) {
        val now = System.currentTimeMillis()
        HistoryDateBucket.entries.mapNotNull { bucket ->
            val itemsInBucket = filteredSessions.filter {
                classifySessionDateBucket(it.updatedAtMillis, now) == bucket
            }
            if (itemsInBucket.isEmpty()) null else bucket to itemsInBucket
        }
    }

    val filteredBookmarks = remember(bookmarks, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) bookmarks
        else bookmarks.filter {
            it.questionText.lowercase().contains(q) ||
                it.subject.lowercase().contains(q) ||
                it.answerText.lowercase().contains(q)
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = drawerBg,
        drawerShape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp),
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .widthIn(min = 286.dp, max = 314.dp)
            .fillMaxHeight()
            .testTag("doubt_history_side_drawer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // 1. Top Search Pill + Square Compose New Chat Button (Flush with Header, Zero Extra Top Gap)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = searchBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (isBengali) "খুঁজুন" else "Search",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(PrimaryIndigo),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("drawer_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Filled.Cancel,
                                contentDescription = if (isBengali) "পরিষ্কার করুন" else "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { searchQuery = "" }
                            )
                        }
                    }
                }

                // Square Compose New Chat Button
                Surface(
                    onClick = {
                        showingBookmarks = false
                        onNewChat()
                        onCloseDrawer()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, dividerColor),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("drawer_new_chat_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ChatGptComposeIcon(
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 20.dp
                        )
                    }
                }
            }

            // 2. Clean 2-Tab Segmented Switcher (Chat History vs Bookmarks)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = searchBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SheetSegmentTab(
                        label = if (isBengali) "চ্যাট হিস্ট্রি" else "Chats",
                        icon = Icons.Filled.History,
                        selected = !showingBookmarks,
                        onClick = { showingBookmarks = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("drawer_tab_history")
                    )
                    SheetSegmentTab(
                        label = if (isBengali) "বুকমার্ক (${bookmarks.size.toBengaliDigits()})" else "Saved (${bookmarks.size})",
                        icon = Icons.Filled.Bookmark,
                        selected = showingBookmarks,
                        onClick = { showingBookmarks = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("drawer_tab_bookmarks")
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.7.dp,
                color = dividerColor,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )

            // 3. Scrollable Minimalist Date-Grouped Chat History (or Bookmarks when selected)
            if (!showingBookmarks) {
                if (groupedSessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyHistoryPlaceholder(
                            icon = if (searchQuery.isNotBlank()) Icons.Filled.SearchOff else Icons.Filled.ChatBubbleOutline,
                            text = if (searchQuery.isNotBlank()) {
                                if (isBengali) "এই নামে কোনো চ্যাট পাওয়া যায়নি।" else "No matching chats found."
                            } else {
                                if (isBengali) "এখনো কোনো চ্যাট হিস্ট্রি নেই। প্রশ্ন করলে এখানে স্বয়ংক্রিয়ভাবে সেভ হবে।"
                                else "No saved chats yet. Your solved doubts will appear here."
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        contentPadding = PaddingValues(bottom = 14.dp)
                    ) {
                        groupedSessions.forEach { (bucket, bucketSessions) ->
                            item(key = "header_${bucket.name}") {
                                Text(
                                    text = bucket.label(isBengali),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(start = 10.dp, top = 12.dp, bottom = 6.dp)
                                )
                            }
                            items(bucketSessions, key = { it.sessionId }) { session ->
                                val isActive = session.sessionId == activeSessionId
                                Surface(
                                    onClick = {
                                        onOpenSession(session)
                                        onCloseDrawer()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isActive) activeRowBg else Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("saved_session_item_${session.sessionId}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 10.dp, end = 4.dp, top = 9.dp, bottom = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = session.title,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                                fontSize = 15.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onDeleteSession(session.sessionId) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = if (isBengali) "মুছে ফেলুন" else "Delete",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Saved Bookmarks View inside Drawer
                if (filteredBookmarks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyHistoryPlaceholder(
                            icon = Icons.Filled.BookmarkBorder,
                            text = if (isBengali) "গুরুত্বপূর্ণ সমাধানের নিচে বুকমার্ক আইকনে ট্যাপ করলে এখানে জমা থাকবে।"
                            else "Tap the bookmark icon under any AI solution to save it here."
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 14.dp)
                    ) {
                        items(filteredBookmarks, key = { it.id }) { bm ->
                            var expanded by remember(bm.id) { mutableStateOf(false) }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = searchBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = !expanded }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bm.subject,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = PrimaryIndigo
                                            )
                                            Text(
                                                text = bm.questionText,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = if (expanded) 4 else 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { onCopyBookmark(bm) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = if (isBengali) "কপি করুন" else "Copy",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onRemoveBookmark(bm.id) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.BookmarkRemove,
                                                    contentDescription = if (isBengali) "সরান" else "Remove",
                                                    tint = WrongRed,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (expanded) {
                                        MarkdownKaTeXContent(
                                            markdown = bm.answerText,
                                            isStreaming = false,
                                            isBengali = isBengali
                                        )
                                    } else {
                                        val previewCodeBg = MaterialTheme.colorScheme.surfaceVariant
                                        val previewText = remember(bm.answerText) {
                                            formatInlineMarkdownAndMath(
                                                raw = bm.answerText.replace("$$", " ").replace("#", ""),
                                                inlineCodeBg = previewCodeBg,
                                                accentColor = PrimaryIndigo
                                            )
                                        }
                                        Text(
                                            text = previewText,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Clean Pinned Bottom Profile Footer with Real Student Avatar + Home Button
            val resolvedName = studentName.trim().ifBlank {
                if (isBengali) "শিক্ষার্থী" else "Student"
            }
            HorizontalDivider(thickness = 0.7.dp, color = dividerColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("drawer_profile_footer"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudentAvatar(
                    profileImageUri = studentAvatarUri,
                    displayName = resolvedName,
                    size = 36.dp,
                    googlePhotoUrl = studentGooglePhotoUrl
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = resolvedName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (studentClassName.isNotBlank()) {
                        Text(
                            text = "$studentClassName • WBBSE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = {
                        onCloseDrawer()
                        onExitToHome()
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = searchBg,
                    border = BorderStroke(1.dp, dividerColor),
                    modifier = Modifier.testTag("drawer_exit_home_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = if (isBengali) "হোমে ফিরুন" else "Back to Home",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isBengali) "হোম" else "Home",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetSegmentTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun EmptyHistoryPlaceholder(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCreditsBottomSheet(
    credits: Int,
    requiredCredits: Int = 0,
    isBengali: Boolean,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val sheetBg = if (isDark) Color(0xFF1A1B1E) else Color.White
    val handleColor = if (isDark) Color(0xFF52555E) else Color(0xFFD1D5DB)
    val closeIconTint = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val titleColor = if (isDark) Color(0xFFF9FAFB) else Color(0xFF111827)
    val subtitleColor = if (isDark) Color(0xFFB4B7C0) else Color(0xFF4B5563)
    val dismissTextColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val rulesCardBg = if (isDark) Color(0xFF23252A) else Color(0xFFF8FAFC)
    val rulesCardBorder = if (isDark) Color(0xFF32353D) else Color(0xFFE5E7EB)

    val safeCredits = credits.coerceAtLeast(0)
    val isInsufficientForAction = requiredCredits > 0 && safeCredits < requiredCredits
    val isZeroCredits = safeCredits <= 0 || isInsufficientForAction

    val badgeBg = when {
        isZeroCredits && isDark -> Color(0xFF331B1F)
        isZeroCredits -> Color(0xFFFEF2F2)
        isDark -> Color(0xFF23263A)
        else -> Color(0xFFF5F7FF)
    }
    val badgeBorder = when {
        isZeroCredits && isDark -> Color(0xFFEF4444).copy(alpha = 0.50f)
        isZeroCredits -> Color(0xFFFECACA)
        isDark -> Color(0xFF6366F1).copy(alpha = 0.45f)
        else -> Color(0xFFC7D2FE)
    }
    val badgeTextColor = when {
        isZeroCredits && isDark -> Color(0xFFFCA5A5)
        isZeroCredits -> Color(0xFFDC2626)
        isDark -> Color(0xFFC7D2FE)
        else -> Color(0xFF4338CA)
    }
    val badgeIconColor = when {
        isZeroCredits -> Color(0xFFEF4444)
        isDark -> Color(0xFF818CF8)
        else -> PrimaryIndigo
    }

    val ctaBg = if (isDark) Color.White else Color(0xFF111214)
    val ctaContent = if (isDark) Color(0xFF111214) else Color.White

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.42f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 12.dp, bottom = 20.dp)
                .testTag("doubt_credits_bottom_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Centered drag pill + Top-Right close X
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(handleColor)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(34.dp)
                        .testTag("doubt_credits_sheet_x_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isBengali) "বন্ধ করুন" else "Close",
                        tint = closeIconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Glowing Sparkle Orb (Matches Dark & Light Mockups)
            Box(
                modifier = Modifier.size(if (isDark) 76.dp else 62.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isDark) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF6366F1).copy(alpha = 0.42f),
                                        Color(0xFF3B82F6).copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            brush = if (isDark) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF38BDF8),
                                        Color(0xFF6366F1),
                                        Color(0xFF8B5CF6)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFE0F2FE),
                                        Color(0xFFEDE9FE)
                                    )
                                )
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (isDark) Color.White else PrimaryIndigo,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Headline
            Text(
                text = when {
                    isInsufficientForAction && requiredCredits > 1 -> {
                        if (isBengali) "${requiredCredits.toBengaliDigits()}টি ক্রেডিট প্রয়োজন"
                        else "$requiredCredits Credits Needed"
                    }
                    safeCredits <= 0 -> {
                        if (isBengali) "এআই ক্রেডিট শেষ হয়ে গেছে" else "Out of AI Credits"
                    }
                    else -> {
                        if (isBengali) "ফ্রি এআই ক্রেডিট সংগ্রহ করুন" else "Get Free AI Credits"
                    }
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = titleColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Current Credit Status Pill Badge
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = badgeBg,
                border = BorderStroke(1.dp, badgeBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = badgeIconColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isBengali) {
                            "বর্তমান ক্রেডিট: ${safeCredits.toBengaliDigits()}টি"
                        } else {
                            "Current Credits: $safeCredits"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = badgeTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtitle Description
            Text(
                text = if (isInsufficientForAction && requiredCredits > 1) {
                    if (isBengali) {
                        "ছবি স্ক্যান বা খাতা মূল্যায়নের জন্য ${requiredCredits.toBengaliDigits()}টি ক্রেডিট লাগে। ছোট বিজ্ঞাপন দেখে তাৎক্ষণিক +৩টি ফ্রি ক্রেডিট নিন।"
                    } else {
                        "Photo scan & answer grading use $requiredCredits credits. Watch a short ad to get +3 free credits."
                    }
                } else {
                    if (isBengali) {
                        "একটি ছোট বিজ্ঞাপন দেখে তাৎক্ষণিক +৩টি ফ্রি ক্রেডিট সংগ্রহ করুন।"
                    } else {
                        "Watch a short ad to earn +3 free AI credits instantly."
                    }
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                color = subtitleColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Compact Transparent Credit Rules Guide
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = rulesCardBg,
                border = BorderStroke(1.dp, rulesCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val dailyFree = com.example.data.ai.AiCreditPolicy.currentDailyFreeCredits()
                    CreditRuleRow(
                        label = if (isBengali) "দৈনিক ফ্রি ক্রেডিট (প্রতিদিন রিসেট)" else "Daily Free Refresh",
                        value = if (isBengali) "${dailyFree.toBengaliDigits()}টি ফ্রি" else "$dailyFree Free",
                        valueColor = SecondaryEmerald,
                        labelColor = subtitleColor
                    )
                    CreditRuleRow(
                        label = if (isBengali) "টেক্সট / ভয়েস প্রশ্ন বা কুইজ প্যাক" else "Text / Voice Doubt or Quiz Pack",
                        value = if (isBengali) "১ ক্রেডিট" else "1 Credit",
                        valueColor = titleColor,
                        labelColor = subtitleColor
                    )
                    CreditRuleRow(
                        label = if (isBengali) "ছবি স্ক্যান বা খাতা মূল্যায়ন" else "Photo Scan or Answer Grading",
                        value = if (isBengali) "২ ক্রেডিট" else "2 Credits",
                        valueColor = titleColor,
                        labelColor = subtitleColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Full-Width High-Contrast Pill CTA Button
            Button(
                onClick = onWatchAd,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ctaBg,
                    contentColor = ctaContent
                ),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("doubt_watch_ad_credits_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = ctaContent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBengali) "বিজ্ঞাপন দেখুন (+৩ ফ্রি)" else "Watch Ad (+3 Free)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = ctaContent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtle Dismiss Action
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("doubt_close_credits_btn")
            ) {
                Text(
                    text = if (isBengali) "বন্ধ করুন" else "Close",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    color = dismissTextColor
                )
            }
        }
    }
}

@Composable
private fun CreditRuleRow(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = labelColor
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            ),
            color = valueColor
        )
    }
}

