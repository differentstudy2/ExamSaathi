package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.BreakIterator
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.model.Difficulty
import com.example.data.model.QuestionItem
import com.example.ui.components.AdMobBanner
import com.example.ui.components.RealtimeCountdownTimer
import com.example.ui.theme.AppDesign
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoLight
import com.example.ui.theme.TertiaryAmber
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.AssessmentUiState

@Composable
fun MockTestScreen(
    state: AssessmentUiState,
    isBengali: Boolean,
    onSelectOption: (Int) -> Unit,
    onNavigateToQuestion: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onToggleMarkForReview: (Int?) -> Unit,
    onClearResponse: () -> Unit,
    onSubmitTest: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = state.session ?: return
    val questions = session.questions
    val totalQ = questions.size
    val currentIndex = state.currentQuestionIndex.coerceIn(0, (totalQ - 1).coerceAtLeast(0))
    val currentQ = questions.getOrNull(currentIndex) ?: return

    val haptic = LocalHapticFeedback.current

    var showExitConfirmation by remember { mutableStateOf(false) }
    var showSubmitConfirmation by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }

    val answeredCount = state.selectedAnswersMap.size
    val markedCount = state.markedForReviewIndices.size
    val unansweredCount = (totalQ - answeredCount).coerceAtLeast(0)
    val isMarkedForReview = state.markedForReviewIndices.contains(currentIndex)
    val selectedOptionIndex = state.selectedAnswersMap[currentIndex] ?: -1

    BackHandler {
        showExitConfirmation = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .testTag("mock_test_screen"),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            MockTestTopBar(
                title = session.title,
                answeredCount = answeredCount,
                totalQuestions = totalQ,
                totalSeconds = session.timeLimitSeconds,
                remainingSeconds = state.timeRemainingSeconds,
                isBengali = isBengali,
                onExitClick = { showExitConfirmation = true },
                onPaletteClick = { showPaletteSheet = true }
            )
        },
        bottomBar = {
            MockTestBottomBar(
                currentIndex = currentIndex,
                totalQuestions = totalQ,
                isMarkedForReview = isMarkedForReview,
                isBengali = isBengali,
                onPrevious = onPreviousQuestion,
                onToggleMarkForReview = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleMarkForReview(currentIndex)
                },
                onNext = onNextQuestion,
                onSubmit = { showSubmitConfirmation = true }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Live Auto-Scrolling Question Number Strip
            QuestionNavigatorStrip(
                totalQuestions = totalQ,
                currentIndex = currentIndex,
                selectedAnswersMap = state.selectedAnswersMap,
                markedForReviewIndices = state.markedForReviewIndices,
                isBengali = isBengali,
                onNavigateToQuestion = onNavigateToQuestion
            )

            // 2. Smooth Animated Question + Options Container
            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    val direction = if (targetState >= initialState) 1 else -1
                    (slideInHorizontally(tween(220)) { width -> direction * (width / 6) } + fadeIn(tween(200)))
                        .togetherWith(
                            slideOutHorizontally(tween(180)) { width -> -direction * (width / 6) } + fadeOut(tween(150))
                        )
                },
                label = "mock_question_transition"
            ) { targetIndex ->
                val displayQ = questions.getOrNull(targetIndex) ?: currentQ
                val displaySelected = state.selectedAnswersMap[targetIndex] ?: -1
                val displayMarked = state.markedForReviewIndices.contains(targetIndex)
                val questionAnimKey = "${displayQ.id}_$targetIndex"
                var isQuestionTypingDone by remember(questionAnimKey) { mutableStateOf(false) }
                val optionsHeaderAlpha by animateFloatAsState(
                    targetValue = if (isQuestionTypingDone) 1f else 0f,
                    animationSpec = tween(durationMillis = 160),
                    label = "options_header_alpha"
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Editorial Question Card
                    MockQuestionCard(
                        question = displayQ,
                        questionIndex = targetIndex,
                        totalQuestions = totalQ,
                        isMarkedForReview = displayMarked,
                        hasSelectedAnswer = displaySelected != -1,
                        isBengali = isBengali,
                        onClearResponse = onClearResponse,
                        onToggleMarkForReview = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleMarkForReview(targetIndex)
                        },
                        onTypingFinished = { isQuestionTypingDone = true }
                    )

                    // Options Section with Micro-Status Header
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val optionLabels = if (isBengali) {
                            listOf("ক", "খ", "গ", "ঘ", "ঙ", "চ")
                        } else {
                            listOf("A", "B", "C", "D", "E", "F")
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .graphicsLayer { alpha = optionsHeaderAlpha },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) "সঠিক উত্তরটি নির্বাচন করুন" else "Select the correct answer",
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (displaySelected != -1) {
                                val chosenLabel = optionLabels.getOrElse(displaySelected) { ('A' + displaySelected).toString() }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = PrimaryIndigo.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isBengali) "নির্বাচিত: $chosenLabel" else "Selected: $chosenLabel",
                                        style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                        color = PrimaryIndigo,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        displayQ.options.forEachIndexed { idx, optionText ->
                            MockOptionCard(
                                index = idx,
                                questionKey = questionAnimKey,
                                revealOptions = isQuestionTypingDone,
                                label = optionLabels.getOrElse(idx) { ('A' + idx).toString() },
                                text = optionText,
                                isSelected = displaySelected == idx,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectOption(idx)
                                }
                            )
                        }
                    }
                }
            }

            // 3. Policy-Compliant Banner Ad Slot (Below all options, clearly separated, mounted once so it doesn't reload per question)
            AdMobBanner(
                isBengali = isBengali,
                showAdLabel = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            )
        }
        }
    }

    if (showPaletteSheet) {
        MockQuestionPaletteSheet(
            totalQuestions = totalQ,
            currentIndex = currentIndex,
            selectedAnswersMap = state.selectedAnswersMap,
            markedForReviewIndices = state.markedForReviewIndices,
            isBengali = isBengali,
            onNavigateToQuestion = onNavigateToQuestion,
            onRequestSubmit = { showSubmitConfirmation = true },
            onDismiss = { showPaletteSheet = false }
        )
    }

    if (showSubmitConfirmation) {
        MockSubmitConfirmationDialog(
            totalQuestions = totalQ,
            answeredCount = answeredCount,
            markedCount = markedCount,
            unansweredCount = unansweredCount,
            isBengali = isBengali,
            onConfirmSubmit = {
                showSubmitConfirmation = false
                onSubmitTest()
            },
            onDismiss = { showSubmitConfirmation = false }
        )
    }

    if (showExitConfirmation) {
        MockExitConfirmationDialog(
            totalQuestions = totalQ,
            answeredCount = answeredCount,
            isBengali = isBengali,
            onContinue = { showExitConfirmation = false },
            onConfirmExit = {
                showExitConfirmation = false
                onExit()
            }
        )
    }
}

@Composable
private fun MockTestTopBar(
    title: String,
    answeredCount: Int,
    totalQuestions: Int,
    totalSeconds: Int,
    remainingSeconds: Int,
    isBengali: Boolean,
    onExitClick: () -> Unit,
    onPaletteClick: () -> Unit
) {
    val progress = if (totalQuestions > 0) answeredCount.toFloat() / totalQuestions else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(260),
        label = "mock_progress"
    )

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onExitClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mock_exit_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, AppDesign.Colors.cardBorder(), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isBengali) "পরীক্ষা ত্যাগ করুন" else "Exit test",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = title,
                            style = AppDesign.Text.BodyBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) {
                                "উত্তর ${answeredCount.toMockDigits(true)}/${totalQuestions.toMockDigits(true)}"
                            } else {
                                "Answered $answeredCount/$totalQuestions"
                            },
                            style = AppDesign.Text.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    RealtimeCountdownTimer(
                        totalSeconds = totalSeconds,
                        remainingSeconds = remainingSeconds,
                        isBengali = isBengali,
                        isCompact = true,
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("mock_timer_badge")
                    )

                    IconButton(
                        onClick = onPaletteClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_mock_palette_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(1.dp, PrimaryIndigo.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = if (isBengali) "প্রশ্ন তালিকা" else "Question palette",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
    }
}

@Composable
private fun QuestionNavigatorStrip(
    totalQuestions: Int,
    currentIndex: Int,
    selectedAnswersMap: Map<Int, Int>,
    markedForReviewIndices: Set<Int>,
    isBengali: Boolean,
    onNavigateToQuestion: (Int) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        val target = (currentIndex - 2).coerceAtLeast(0)
        listState.animateScrollToItem(target)
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed((0 until totalQuestions).toList()) { _, index ->
            val isCurrent = index == currentIndex
            val isAnswered = selectedAnswersMap.containsKey(index)
            val isMarked = markedForReviewIndices.contains(index)

            val bgColor by animateColorAsState(
                targetValue = when {
                    isCurrent -> PrimaryIndigo
                    isMarked -> ReviewPurple.copy(alpha = 0.16f)
                    isAnswered -> CorrectGreen.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface
                },
                animationSpec = tween(180),
                label = "nav_pill_bg"
            )
            val borderColor by animateColorAsState(
                targetValue = when {
                    isCurrent -> PrimaryIndigo
                    isMarked -> ReviewPurple.copy(alpha = 0.55f)
                    isAnswered -> CorrectGreen.copy(alpha = 0.55f)
                    else -> AppDesign.Colors.cardBorder()
                },
                animationSpec = tween(180),
                label = "nav_pill_border"
            )
            val textColor = when {
                isCurrent -> Color.White
                isMarked -> ReviewPurple
                isAnswered -> CorrectGreen
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Box(
                modifier = Modifier
                    .size(31.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bgColor)
                    .border(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(9.dp)
                    )
                    .clickable { onNavigateToQuestion(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (index + 1).toMockDigits(isBengali),
                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                    color = textColor
                )
                if (isMarked && isAnswered && !isCurrent) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(CorrectGreen)
                    )
                }
            }
        }
    }
}

@Composable
private fun MockQuestionCard(
    question: QuestionItem,
    questionIndex: Int,
    totalQuestions: Int,
    isMarkedForReview: Boolean,
    hasSelectedAnswer: Boolean,
    isBengali: Boolean,
    onClearResponse: () -> Unit,
    onToggleMarkForReview: () -> Unit,
    onTypingFinished: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accentPrimary by animateColorAsState(
        targetValue = if (isMarkedForReview) ReviewPurple else PrimaryIndigo,
        animationSpec = tween(220),
        label = "q_card_accent"
    )
    val accentSecondary = if (isMarkedForReview) Color(0xFFC084FC) else PrimaryIndigoLight

    val surfaceTop = MaterialTheme.colorScheme.surface
    val surfaceBottom = if (isDark) {
        lerp(MaterialTheme.colorScheme.surface, accentPrimary, 0.10f)
    } else {
        lerp(Color.White, accentPrimary, 0.045f)
    }

    val diffLabel = when (question.difficulty) {
        Difficulty.EASY -> if (isBengali) "সহজ" else "Easy"
        Difficulty.MEDIUM -> if (isBengali) "মাঝারি" else "Medium"
        Difficulty.HARD -> if (isBengali) "কঠিন" else "Hard"
    }
    val diffColor = when (question.difficulty) {
        Difficulty.EASY -> CorrectGreen
        Difficulty.MEDIUM -> TertiaryAmber
        Difficulty.HARD -> WrongRed
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isMarkedForReview) 1.5.dp else 1.dp,
            color = if (isMarkedForReview) ReviewPurple.copy(alpha = 0.45f) else accentPrimary.copy(alpha = if (isDark) 0.30f else 0.16f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mock_question_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(surfaceTop, surfaceBottom)))
                .drawBehind {
                    // Soft corner editorial glow + delicate orbital ring
                    val center = Offset(size.width * 0.94f, size.height * 0.16f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentPrimary.copy(alpha = if (isDark) 0.16f else 0.08f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.65f
                        ),
                        radius = size.minDimension * 0.65f,
                        center = center
                    )
                    drawCircle(
                        color = accentPrimary.copy(alpha = if (isDark) 0.14f else 0.07f),
                        radius = size.minDimension * 0.38f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Signature Top Gradient Accent Ribbon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(accentPrimary, accentSecondary, accentPrimary.copy(alpha = 0.25f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Metadata Pill Row + Quick Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Gradient Question Counter Pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(accentPrimary, accentSecondary))
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.5.dp)
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "প্রশ্ন ${(questionIndex + 1).toMockDigits(true)} / ${totalQuestions.toMockDigits(true)}"
                                    } else {
                                        "Q ${questionIndex + 1} / $totalQuestions"
                                    },
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                    color = Color.White
                                )
                            }

                            // Marks Pill
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = CorrectGreen.copy(alpha = if (isDark) 0.20f else 0.11f),
                                border = BorderStroke(0.75.dp, CorrectGreen.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "+${question.marks.toMockDigits(true)} নম্বর"
                                    } else {
                                        "+${question.marks} mark"
                                    },
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                    color = if (isDark) Color(0xFF4ADE80) else CorrectGreen,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }

                            // Subtle Difficulty Pill
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = diffColor.copy(alpha = if (isDark) 0.18f else 0.10f)
                            ) {
                                Text(
                                    text = diffLabel,
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                    color = if (isDark) lerp(diffColor, Color.White, 0.35f) else diffColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasSelectedAnswer) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = WrongRed.copy(alpha = if (isDark) 0.20f else 0.10f),
                                    border = BorderStroke(0.75.dp, WrongRed.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onClearResponse)
                                        .testTag("mock_clear_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = if (isBengali) "উত্তর মুছুন" else "Clear answer",
                                            tint = WrongRed,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isMarkedForReview) {
                                    ReviewPurple.copy(alpha = if (isDark) 0.28f else 0.15f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                },
                                border = BorderStroke(
                                    width = 0.75.dp,
                                    color = if (isMarkedForReview) ReviewPurple.copy(alpha = 0.45f) else Color.Transparent
                                ),
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onToggleMarkForReview)
                                    .testTag("mock_mark_review_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isMarkedForReview) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (isBengali) "রিভিউয়ের জন্য চিহ্নিত করুন" else "Mark for review",
                                        tint = if (isMarkedForReview) ReviewPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Editorial Question Typography with Subtle Watermark
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = (questionIndex + 1).toMockDigits(isBengali).padStart(2, if (isBengali) '০' else '0'),
                            style = AppDesign.Text.Title.copy(
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 40.sp
                            ),
                            color = accentPrimary.copy(alpha = if (isDark) 0.08f else 0.055f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 2.dp)
                        )

                        KineticTypewriterQuestionText(
                            text = question.question,
                            animationKey = "${question.id}_$questionIndex",
                            accentColor = accentPrimary,
                            onTypingFinished = onTypingFinished,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                                .testTag("mock_question_text")
                        )
                    }
                }
            }
        }
    }
}

private fun splitBengaliSafeGraphemes(text: String): List<String> {
    if (text.isEmpty()) return emptyList()
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(text)
    val raw = mutableListOf<String>()
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        raw.add(text.substring(start, end))
        start = end
        end = iterator.next()
    }
    val merged = mutableListOf<String>()
    var i = 0
    while (i < raw.size) {
        val sb = StringBuilder(raw[i])
        while (i + 1 < raw.size && (sb.endsWith('\u09CD') || sb.endsWith('\u200D'))) {
            i++
            sb.append(raw[i])
        }
        merged.add(sb.toString())
        i++
    }
    return merged
}

@Composable
private fun KineticTypewriterQuestionText(
    text: String,
    animationKey: String,
    accentColor: Color,
    onTypingFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clusters = remember(text) { splitBengaliSafeGraphemes(text) }
    val cumulativeEndOffsets = remember(clusters) {
        IntArray(clusters.size + 1).also { offsets ->
            var acc = 0
            for (i in clusters.indices) {
                acc += clusters[i].length
                offsets[i + 1] = acc
            }
        }
    }

    var revealedCount by remember(animationKey) { mutableIntStateOf(0) }
    var textLayoutResult by remember(animationKey) { mutableStateOf<TextLayoutResult?>(null) }
    val liftY = remember(animationKey) { Animatable(8f) }
    val isTypingFinished = revealedCount >= clusters.size

    LaunchedEffect(animationKey, isTypingFinished) {
        if (isTypingFinished) {
            onTypingFinished()
        }
    }

    LaunchedEffect(animationKey) {
        revealedCount = 0
        liftY.snapTo(8f)
        coroutineScope {
            launch {
                liftY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 460f
                    )
                )
            }
            launch {
                if (clusters.isEmpty()) return@launch
                val totalDurationMs = (clusters.size * 16L).coerceIn(240L, 580L)
                val stepDelayMs = (totalDurationMs / clusters.size.coerceAtLeast(1)).coerceAtLeast(8L)
                for (i in 1..clusters.size) {
                    if (revealedCount >= clusters.size) break
                    revealedCount = i
                    delay(stepDelayMs)
                }
            }
        }
    }

    val caretAlpha by animateFloatAsState(
        targetValue = if (!isTypingFinished && revealedCount > 0) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "kinetic_caret_alpha"
    )

    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val leadingAccent = remember(accentColor, onSurfaceColor) {
        lerp(accentColor, onSurfaceColor, 0.22f)
    }

    val revealedCharEnd = cumulativeEndOffsets.getOrElse(revealedCount.coerceIn(0, clusters.size)) { text.length }
    val leadingStartChar = if (!isTypingFinished && revealedCount > 0) {
        cumulativeEndOffsets.getOrElse((revealedCount - 2).coerceAtLeast(0)) { 0 }
    } else {
        revealedCharEnd
    }

    val annotatedText = remember(text, revealedCharEnd, leadingStartChar, isTypingFinished, onSurfaceColor, leadingAccent) {
        buildAnnotatedString {
            if (isTypingFinished) {
                withStyle(SpanStyle(color = onSurfaceColor)) {
                    append(text)
                }
            } else {
                if (leadingStartChar > 0) {
                    withStyle(SpanStyle(color = onSurfaceColor)) {
                        append(text.substring(0, leadingStartChar))
                    }
                }
                if (revealedCharEnd > leadingStartChar) {
                    withStyle(SpanStyle(color = leadingAccent)) {
                        append(text.substring(leadingStartChar, revealedCharEnd))
                    }
                }
                if (revealedCharEnd < text.length) {
                    withStyle(SpanStyle(color = Color.Transparent)) {
                        append(text.substring(revealedCharEnd))
                    }
                }
            }
        }
    }

    Text(
        text = annotatedText,
        style = AppDesign.Text.Title.copy(
            fontSize = 19.5.sp,
            lineHeight = 27.sp
        ),
        onTextLayout = { textLayoutResult = it },
        modifier = modifier
            .graphicsLayer {
                translationY = liftY.value
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !isTypingFinished,
                onClick = { revealedCount = clusters.size }
            )
            .drawWithContent {
                drawContent()
                val layout = textLayoutResult
                if (caretAlpha > 0.01f && layout != null && layout.layoutInput.text.text == text) {
                    val safeOffset = revealedCharEnd.coerceIn(0, layout.layoutInput.text.length)
                    val cursorRect = layout.getCursorRect(safeOffset)
                    val barWidth = 2.6.dp.toPx()
                    val barHeight = (cursorRect.height * 0.78f).coerceAtLeast(12.dp.toPx())
                    val barLeft = (cursorRect.left + 1.5.dp.toPx()).coerceAtMost(size.width - barWidth)
                    val barTop = cursorRect.top + (cursorRect.height - barHeight) * 0.5f
                    // Soft glow halo behind the kinetic cursor
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.24f * caretAlpha),
                        topLeft = Offset(barLeft - 2.dp.toPx(), barTop - 1.dp.toPx()),
                        size = Size(barWidth + 4.dp.toPx(), barHeight + 2.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Crisp kinetic caret bar
                    drawRoundRect(
                        color = accentColor.copy(alpha = caretAlpha),
                        topLeft = Offset(barLeft, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
    )
}

@Composable
private fun MockOptionCard(
    index: Int,
    questionKey: String,
    revealOptions: Boolean,
    label: String,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Staggered Remotion-style spring pop triggered after question typewriter completes
    val enterScale = remember(questionKey) { Animatable(0.84f) }
    val enterAlpha = remember(questionKey) { Animatable(0f) }
    val enterOffsetY = remember(questionKey) { Animatable(22f) }

    LaunchedEffect(questionKey, revealOptions) {
        if (!revealOptions) {
            enterScale.snapTo(0.84f)
            enterAlpha.snapTo(0f)
            enterOffsetY.snapTo(22f)
        } else {
            delay(index * 65L)
            coroutineScope {
                launch { enterAlpha.animateTo(1f, tween(durationMillis = 150)) }
                launch {
                    enterScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.56f,
                            stiffness = 430f
                        )
                    )
                }
                launch {
                    enterOffsetY.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.68f,
                            stiffness = 460f
                        )
                    )
                }
            }
        }
    }

    // Tactile spring pop when this option is selected
    val selectPopScale = remember(questionKey) { Animatable(1f) }
    val badgePopScale = remember(questionKey) { Animatable(1f) }
    var wasSelected by remember(questionKey) { mutableStateOf(isSelected) }

    LaunchedEffect(isSelected) {
        if (isSelected && !wasSelected) {
            coroutineScope {
                launch {
                    selectPopScale.snapTo(0.95f)
                    selectPopScale.animateTo(
                        targetValue = 1.032f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 720f)
                    )
                    selectPopScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f)
                    )
                }
                launch {
                    badgePopScale.snapTo(0.82f)
                    badgePopScale.animateTo(
                        targetValue = 1.14f,
                        animationSpec = spring(dampingRatio = 0.42f, stiffness = 680f)
                    )
                    badgePopScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f)
                    )
                }
            }
        }
        wasSelected = isSelected
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "option_scale"
    )
    val checkPopScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "option_check_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            PrimaryIndigo
        } else {
            PrimaryIndigo.copy(alpha = if (isDark) 0.24f else 0.16f)
        },
        animationSpec = tween(200),
        label = "option_border"
    )

    val cardStartBg = if (isSelected) {
        if (isDark) lerp(MaterialTheme.colorScheme.surface, PrimaryIndigo, 0.30f)
        else lerp(Color.White, PrimaryIndigo, 0.10f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val cardEndBg = if (isSelected) {
        if (isDark) lerp(MaterialTheme.colorScheme.surface, PrimaryIndigoLight, 0.16f)
        else lerp(Color.White, PrimaryIndigoLight, 0.04f)
    } else {
        if (isDark) MaterialTheme.colorScheme.surface else lerp(Color.White, PrimaryIndigo, 0.02f)
    }

    val combinedScale = enterScale.value * pressScale * selectPopScale.value

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isSelected) 1.75.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = combinedScale
                scaleY = combinedScale
                alpha = enterAlpha.value
                translationY = enterOffsetY.value
            }
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                enabled = revealOptions,
                onClick = onClick
            )
            .testTag("mock_option_$index")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(cardStartBg, cardEndBg)))
        ) {
            // Left Selection Indicator Ribbon
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 3.5.dp)
                        .width(3.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.verticalGradient(listOf(PrimaryIndigo, PrimaryIndigoLight))
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(
                        start = if (isSelected) 12.dp else 10.dp,
                        end = 12.dp,
                        top = 7.dp,
                        bottom = 7.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact Modern Squircle Option Badge (ক / খ / গ / ঘ)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer {
                            scaleX = badgePopScale.value
                            scaleY = badgePopScale.value
                        }
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(PrimaryIndigo, PrimaryIndigoLight))
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    )
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) {
                                Color.White.copy(alpha = 0.28f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            },
                            shape = RoundedCornerShape(7.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = AppDesign.Text.CaptionBold.copy(fontSize = 14.5.sp),
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = text,
                    style = (if (isSelected) AppDesign.Text.BodyBold else AppDesign.Text.Body).copy(
                        fontSize = 16.5.sp,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                // Animated Check / Radio Indicator
                Box(
                    modifier = Modifier.size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Surface(
                            shape = CircleShape,
                            color = CorrectGreen,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = checkPopScale
                                    scaleY = checkPopScale
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "নির্বাচিত",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockTestBottomBar(
    currentIndex: Int,
    totalQuestions: Int,
    isMarkedForReview: Boolean,
    isBengali: Boolean,
    onPrevious: () -> Unit,
    onToggleMarkForReview: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous Outlined Button
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (currentIndex > 0) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("mock_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isBengali) "পূর্ববর্তী" else "Prev",
                        style = AppDesign.Text.CaptionBold.copy(fontSize = 14.sp),
                        maxLines = 1
                    )
                }

                // Compact Mark-for-Review Toggle Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isMarkedForReview) ReviewPurple else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isMarkedForReview) ReviewPurple else AppDesign.Colors.cardBorder()
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleMarkForReview)
                        .testTag("mock_mark_review_bottom_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isMarkedForReview) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBengali) "রিভিউয়ের জন্য রাখুন" else "Mark for review",
                            tint = if (isMarkedForReview) Color.White else ReviewPurple,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Primary Next or Submit Button
                if (currentIndex >= totalQuestions - 1) {
                    Button(
                        onClick = onSubmit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CorrectGreen,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(44.dp)
                            .testTag("mock_final_submit_btn")
                    ) {
                        Text(
                            text = if (isBengali) "জমা দিন" else "Submit",
                            style = AppDesign.Text.CaptionBold.copy(fontSize = 14.sp),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(44.dp)
                            .testTag("mock_next_btn")
                    ) {
                        Text(
                            text = if (isBengali) "পরবর্তী" else "Next",
                            style = AppDesign.Text.CaptionBold.copy(fontSize = 14.sp),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            }
        }
    }
}
