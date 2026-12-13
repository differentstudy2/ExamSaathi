package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.WrongRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmrPracticeScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colorScheme = MaterialTheme.colorScheme
    var totalQuestions by remember { mutableIntStateOf(15) }
    // User selected bubbles: map of questionIndex (0..total-1) -> selectedOption (0..3)
    val userAnswers = remember { mutableStateMapOf<Int, Int>() }
    var isSubmitted by remember { mutableStateOf(false) }

    // Deterministic answer key for practice evaluation
    val answerKey = remember(totalQuestions) {
        List(totalQuestions) { index -> (index * 2 + 1) % 4 }
    }

    val correctCount = if (!isSubmitted) 0 else {
        userAnswers.count { (qIndex, selected) -> answerKey.getOrNull(qIndex) == selected }
    }
    val incorrectCount = if (!isSubmitted) 0 else {
        userAnswers.count { (qIndex, selected) ->
            answerKey.getOrNull(qIndex) != null && answerKey[qIndex] != selected
        }
    }
    val unattemptedCount = (totalQuestions - userAnswers.size).coerceAtLeast(0)
    val accuracyPercent = if (totalQuestions > 0) ((correctCount * 100) / totalQuestions) else 0

    fun num(value: Int): String = if (isBengali) value.toBengaliDigits() else value.toString()

    val optionLabels = remember(isBengali) {
        if (isBengali) listOf("ক", "খ", "গ", "ঘ") else listOf("A", "B", "C", "D")
    }
    val optionTagLetters = remember { listOf("A", "B", "C", "D") }

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            Column {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "ওএমআর অনুশীলন শীট" else "OMR Practice Sheet",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "ভরাটকৃত: ${num(userAnswers.size)} / ${num(totalQuestions)}"
                                } else {
                                    "Marked: ${userAnswers.size} / $totalQuestions"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("omr_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back",
                                tint = colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        if (isSubmitted) {
                            TextButton(
                                onClick = {
                                    userAnswers.clear()
                                    isSubmitted = false
                                },
                                modifier = Modifier.testTag("omr_reset_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBengali) "পুনরায়" else "Reset",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background)
                )
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        },
        bottomBar = {
            Surface(
                color = colorScheme.surface,
                border = BorderStroke(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isSubmitted) {
                        Button(
                            onClick = { isSubmitted = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .height(50.dp)
                                .testTag("omr_submit_scan_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DocumentScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBengali) {
                                    "উত্তরপত্র যাচাই করুন (${num(userAnswers.size)}/${num(totalQuestions)})"
                                } else {
                                    "Evaluate OMR Sheet (${userAnswers.size}/$totalQuestions)"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                userAnswers.clear()
                                isSubmitted = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBengali) "নতুন অনুশীলন শুরু করুন" else "Start New Practice",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            )
                        }
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Question count selector
                item(key = "omr_count_selector") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            15 to (if (isBengali) "১৫ প্রশ্ন (সংক্ষিপ্ত)" else "15 Qs (Mini)"),
                            30 to (if (isBengali) "৩০ প্রশ্ন (মাঝারি)" else "30 Qs (Standard)"),
                            90 to (if (isBengali) "৯০ প্রশ্ন (পূর্ণাঙ্গ)" else "90 Qs (Full)")
                        )
                        presets.forEach { (count, label) ->
                            val isSelected = totalQuestions == count
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) colorScheme.primary else colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isSubmitted) {
                                        totalQuestions = count
                                        userAnswers.clear()
                                    }
                                    .testTag("omr_count_$count")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Illustrated Practice Header Box
                item(key = "omr_header_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_tool_exam),
                                contentDescription = if (isBengali) "ওএমআর অনুশীলন" else "OMR Practice",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isBengali) "অনুশীলন ওএমআর উত্তরপত্র" else "Practice OMR Sheet",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        ),
                                        color = colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = if (isBengali) "সেট-ক" else "SET-A",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isBengali) {
                                        "নির্দেশিকা: প্রতিটি প্রশ্নের সঠিক বৃত্তে ট্যাপ করে ভরাট করুন এবং শেষে যাচাই করুন।"
                                    } else {
                                        "Tap a circle for each question to fill it, then tap Evaluate below."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Result Score Card (if submitted)
                if (isSubmitted) {
                    item(key = "omr_score_summary") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CorrectGreen.copy(alpha = 0.08f),
                            border = BorderStroke(1.2.dp, CorrectGreen.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("omr_score_summary_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isBengali) "মূল্যায়ন ফলাফল" else "Evaluation Result",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = CorrectGreen.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = if (isBengali) {
                                                "নির্ভুলতা ${num(accuracyPercent)}%"
                                            } else {
                                                "Accuracy $accuracyPercent%"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CorrectGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    OmrStatTile(
                                        value = num(correctCount),
                                        label = if (isBengali) "সঠিক" else "Correct",
                                        accent = CorrectGreen
                                    )
                                    OmrStatTile(
                                        value = num(incorrectCount),
                                        label = if (isBengali) "ভুল" else "Wrong",
                                        accent = WrongRed
                                    )
                                    OmrStatTile(
                                        value = num(unattemptedCount),
                                        label = if (isBengali) "উত্তরহীন" else "Skipped",
                                        accent = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // OMR Bubble Rows (4 options per question)
                items(totalQuestions, key = { it }) { index ->
                    val qNumber = index + 1
                    val selectedOption = userAnswers[index]
                    val correctOption = answerKey.getOrNull(index)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                !isSubmitted -> colorScheme.outlineVariant.copy(alpha = 0.65f)
                                selectedOption == correctOption -> CorrectGreen.copy(alpha = 0.65f)
                                selectedOption != null -> WrongRed.copy(alpha = 0.65f)
                                else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("omr_row_$qNumber")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Question Number Pill
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = num(qNumber),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                            }

                            // 4 Option Bubbles
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                optionLabels.forEachIndexed { optIndex, displayLabel ->
                                    val tagLetter = optionTagLetters[optIndex]
                                    val isSelected = selectedOption == optIndex
                                    val isCorrectOption = correctOption == optIndex

                                    val bubbleColor = when {
                                        !isSubmitted -> if (isSelected) colorScheme.primary else Color.Transparent
                                        isSelected && isCorrectOption -> CorrectGreen
                                        isSelected && !isCorrectOption -> WrongRed
                                        !isSelected && isCorrectOption -> CorrectGreen.copy(alpha = 0.16f)
                                        else -> Color.Transparent
                                    }

                                    val borderColor = when {
                                        !isSubmitted -> if (isSelected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.55f)
                                        isSelected && isCorrectOption -> CorrectGreen
                                        isSelected && !isCorrectOption -> WrongRed
                                        !isSelected && isCorrectOption -> CorrectGreen
                                        else -> colorScheme.outlineVariant
                                    }

                                    val textColor = when {
                                        !isSubmitted -> if (isSelected) colorScheme.onPrimary else colorScheme.onSurface
                                        isSelected -> Color.White
                                        isCorrectOption -> CorrectGreen
                                        else -> colorScheme.onSurfaceVariant
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = !isSubmitted) {
                                                userAnswers[index] = optIndex
                                            }
                                            .testTag("omr_bubble_${qNumber}_$tagLetter"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(bubbleColor)
                                                .border(
                                                    width = if (isSelected || (isSubmitted && isCorrectOption)) 1.8.dp else 1.2.dp,
                                                    color = borderColor,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = displayLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                ),
                                                color = textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun OmrStatTile(
    value: String,
    label: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            ),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
