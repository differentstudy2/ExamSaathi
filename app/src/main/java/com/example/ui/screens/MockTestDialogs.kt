package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AppDesign
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ExamGold
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.TertiaryAmber
import com.example.ui.theme.WrongRed

internal val ReviewPurple = Color(0xFF9333EA)

internal fun Int.toMockDigits(isBengali: Boolean): String {
    if (!isBengali) return this.toString()
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return this.toString().map { if (it in '0'..'9') bengaliDigits[it - '0'] else it }.joinToString("")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MockQuestionPaletteSheet(
    totalQuestions: Int,
    currentIndex: Int,
    selectedAnswersMap: Map<Int, Int>,
    markedForReviewIndices: Set<Int>,
    isBengali: Boolean,
    onNavigateToQuestion: (Int) -> Unit,
    onRequestSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val answeredCount = selectedAnswersMap.size
    val markedCount = markedForReviewIndices.size
    val unansweredCount = (totalQuestions - answeredCount).coerceAtLeast(0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isBengali) "প্রশ্ন তালিকা" else "Question Palette",
                        style = AppDesign.Text.Title,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBengali) {
                            "যেকোনো প্রশ্নে সরাসরি যেতে নম্বরে ট্যাপ করুন"
                        } else {
                            "Tap any number to jump directly"
                        },
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${answeredCount.toMockDigits(isBengali)}/${totalQuestions.toMockDigits(isBengali)}",
                        style = AppDesign.Text.CaptionBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 3 Visual Stat Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaletteStatTile(
                    label = if (isBengali) "উত্তর দেওয়া" else "Answered",
                    count = answeredCount.toMockDigits(isBengali),
                    accent = CorrectGreen,
                    modifier = Modifier.weight(1f)
                )
                PaletteStatTile(
                    label = if (isBengali) "রিভিউ" else "Review",
                    count = markedCount.toMockDigits(isBengali),
                    accent = ReviewPurple,
                    modifier = Modifier.weight(1f)
                )
                PaletteStatTile(
                    label = if (isBengali) "বাকি" else "Remaining",
                    count = unansweredCount.toMockDigits(isBengali),
                    accent = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
            ) {
                itemsIndexed((0 until totalQuestions).toList()) { _, index ->
                    val isCurrent = index == currentIndex
                    val isAnswered = selectedAnswersMap.containsKey(index)
                    val isMarked = markedForReviewIndices.contains(index)

                    val bgColor = when {
                        isCurrent -> PrimaryIndigo
                        isMarked -> ReviewPurple.copy(alpha = 0.16f)
                        isAnswered -> CorrectGreen.copy(alpha = 0.16f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        isCurrent -> ExamGold
                        isMarked -> ReviewPurple.copy(alpha = 0.65f)
                        isAnswered -> CorrectGreen.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    }
                    val textColor = when {
                        isCurrent -> Color.White
                        isMarked -> ReviewPurple
                        isAnswered -> CorrectGreen
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onNavigateToQuestion(index)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (index + 1).toMockDigits(isBengali),
                            style = AppDesign.Text.CaptionBold,
                            color = textColor
                        )
                        if (isMarked && isAnswered && !isCurrent) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(CorrectGreen)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onRequestSubmit()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CorrectGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBengali) "পরীক্ষা জমা দিন" else "Submit Mock Test",
                    style = AppDesign.Text.BodyBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun PaletteStatTile(
    label: String,
    count: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count,
                style = AppDesign.Text.Title,
                color = accent
            )
            Text(
                text = label,
                style = AppDesign.Text.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun MockSubmitConfirmationDialog(
    totalQuestions: Int,
    answeredCount: Int,
    markedCount: Int,
    unansweredCount: Int,
    isBengali: Boolean,
    onConfirmSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val progress = if (totalQuestions > 0) answeredCount.toFloat() / totalQuestions else 0f

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CheckCircleOutline,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = if (isBengali) "মক টেস্ট জমা দিতে চান?" else "Submit Mock Test?",
                style = AppDesign.Text.Title,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Visual Progress Strip
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isBengali) "সম্পন্ন হয়েছে" else "Completed",
                            style = AppDesign.Text.CaptionBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${answeredCount.toMockDigits(isBengali)} / ${totalQuestions.toMockDigits(isBengali)}",
                            style = AppDesign.Text.CaptionBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        color = CorrectGreen,
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                // 3 Stat Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaletteStatTile(
                        label = if (isBengali) "উত্তর" else "Answered",
                        count = answeredCount.toMockDigits(isBengali),
                        accent = CorrectGreen,
                        modifier = Modifier.weight(1f)
                    )
                    PaletteStatTile(
                        label = if (isBengali) "রিভিউ" else "Review",
                        count = markedCount.toMockDigits(isBengali),
                        accent = ReviewPurple,
                        modifier = Modifier.weight(1f)
                    )
                    PaletteStatTile(
                        label = if (isBengali) "বাকি" else "Left",
                        count = unansweredCount.toMockDigits(isBengali),
                        accent = if (unansweredCount > 0) WrongRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (unansweredCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TertiaryAmber.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, TertiaryAmber.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = TertiaryAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isBengali) {
                                    "এখনও ${unansweredCount.toMockDigits(true)}টি প্রশ্নের উত্তর বাকি আছে।"
                                } else {
                                    "You still have $unansweredCount unanswered questions."
                                },
                                style = AppDesign.Text.CaptionBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("confirm_mock_submit_btn")
            ) {
                Text(
                    text = if (isBengali) "চূড়ান্ত জমা দিন" else "Submit Now",
                    style = AppDesign.Text.CaptionBold,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("cancel_mock_submit_btn")
            ) {
                Text(
                    text = if (isBengali) "পরীক্ষায় ফিরুন" else "Return",
                    style = AppDesign.Text.CaptionBold
                )
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
internal fun MockExitConfirmationDialog(
    totalQuestions: Int,
    answeredCount: Int,
    isBengali: Boolean,
    onContinue: () -> Unit,
    onConfirmExit: () -> Unit
) {
    Dialog(
        onDismissRequest = onContinue,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "warning_exit_mock_animation")
        val iconScale by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "icon_scale"
        )
        val ringScale by infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_scale"
        )
        val ringAlpha by infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_alpha"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 440.dp)
                    .padding(top = 36.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = if (isBengali) "মক টেস্ট বাতিল করতে চান?" else "Leave Mock Test?",
                        style = AppDesign.Text.Title,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = if (isBengali) {
                            "এখন বেরিয়ে গেলে আপনার দেওয়া উত্তর ও স্কোর সংরক্ষিত হবে না। আপনি কি নিশ্চিত বের হতে চান?"
                        } else {
                            "If you leave now, your answers and test score will not be saved."
                        },
                        style = AppDesign.Text.Body,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) "বর্তমান অগ্রগতি" else "Current progress",
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isBengali) {
                                    "${answeredCount.toMockDigits(true)} / ${totalQuestions.toMockDigits(true)}টি উত্তর"
                                } else {
                                    "$answeredCount / $totalQuestions answered"
                                },
                                style = AppDesign.Text.CaptionBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onContinue,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cancel_exit_mock_btn"),
                            border = BorderStroke(1.5.dp, PrimaryIndigo)
                        ) {
                            Text(
                                text = if (isBengali) "চালিয়ে যান" else "Continue",
                                style = AppDesign.Text.CaptionBold,
                                color = PrimaryIndigo
                            )
                        }

                        Button(
                            onClick = onConfirmExit,
                            colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("confirm_exit_mock_btn")
                        ) {
                            Text(
                                text = if (isBengali) "বের হন" else "Exit",
                                style = AppDesign.Text.CaptionBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                            alpha = ringAlpha
                        }
                        .clip(CircleShape)
                        .background(WrongRed.copy(alpha = 0.35f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(3.dp, WrongRed.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = "সতর্কতা",
                        tint = WrongRed,
                        modifier = Modifier
                            .size(38.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                }
            }
        }
    }
}
