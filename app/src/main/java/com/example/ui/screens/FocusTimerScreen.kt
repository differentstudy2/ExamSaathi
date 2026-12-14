package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.toBengaliDigits
import com.example.ui.components.StudioAdaptiveContainer
import com.example.ui.theme.NumericDisplayFontFamily
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.TertiaryAmber
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FOCUS_PREFS = "focus_timer_prefs"

private enum class FocusPreset(
    val labelBn: String,
    val labelEn: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val xpReward: Int,
    val coinReward: Int
) {
    QUICK("১৫ মি. দ্রুত", "15m Quick", 15, 3, 15, 5),
    POMODORO("২৫ মি. পোমোডোরো", "25m Pomodoro", 25, 5, 25, 10),
    DEEP("৪৫ মি. গভীর পড়া", "45m Deep Study", 45, 10, 45, 18)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTimerScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val prefs = remember { context.getSharedPreferences(FOCUS_PREFS, Context.MODE_PRIVATE) }

    var todayMinutes by remember { mutableIntStateOf(prefs.getInt("mins_$todayKey", 0)) }
    var todaySessions by remember { mutableIntStateOf(prefs.getInt("sessions_$todayKey", 0)) }

    var selectedPreset by remember { mutableStateOf(FocusPreset.POMODORO) }
    var isBreakPhase by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(selectedPreset.focusMinutes * 60) }
    var selectedSubjectName by remember { mutableStateOf("") }
    var completionBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(subjects, isBengali) {
        if (selectedSubjectName.isBlank() && subjects.isNotEmpty()) {
            selectedSubjectName = if (isBengali) subjects.first().nameBengali else subjects.first().nameEnglish
        }
    }

    val totalDurationSeconds = remember(selectedPreset, isBreakPhase) {
        (if (isBreakPhase) selectedPreset.breakMinutes else selectedPreset.focusMinutes) * 60
    }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (isRunning && remainingSeconds == 0) {
            isRunning = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!isBreakPhase) {
                val addedMins = selectedPreset.focusMinutes
                todayMinutes += addedMins
                todaySessions += 1
                prefs.edit {
                    putInt("mins_$todayKey", todayMinutes)
                    putInt("sessions_$todayKey", todaySessions)
                }
                viewModel.addRewardBonus(selectedPreset.xpReward, selectedPreset.coinReward)
                completionBanner = if (isBengali) {
                    "সেশন সম্পূর্ণ! +${selectedPreset.xpReward.toBengaliDigits()} XP এবং +${selectedPreset.coinReward.toBengaliDigits()} কয়েন অর্জিত হয়েছে। এখন ${selectedPreset.breakMinutes.toBengaliDigits()} মিনিট বিশ্রাম নিন।"
                } else {
                    "Focus block complete! +${selectedPreset.xpReward} XP & +${selectedPreset.coinReward} Coins earned. Take a ${selectedPreset.breakMinutes}m break."
                }
                isBreakPhase = true
                remainingSeconds = selectedPreset.breakMinutes * 60
            } else {
                completionBanner = if (isBengali) {
                    "বিরতি শেষ! পরের ফোকাস সেশনের জন্য প্রস্তুত হোন।"
                } else {
                    "Break finished! Ready for your next focus session."
                }
                isBreakPhase = false
                remainingSeconds = selectedPreset.focusMinutes * 60
            }
        }
    }

    val progress = remember(remainingSeconds, totalDurationSeconds) {
        if (totalDurationSeconds <= 0) 0f
        else (1f - (remainingSeconds.toFloat() / totalDurationSeconds.toFloat())).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 350),
        label = "focusRingProgress"
    )

    val minsStr = (remainingSeconds / 60).toString().padStart(2, '0')
    val secsStr = (remainingSeconds % 60).toString().padStart(2, '0')
    val formattedClock = if (isBengali) "$minsStr:$secsStr".toBengaliDigits() else "$minsStr:$secsStr"
    val ringColor = if (isBreakPhase) SecondaryEmerald else PrimaryIndigo

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("focus_timer_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBengali) "পোমোডোরো ফোকাস রুম" else "Study Focus Room",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) "মনোযোগী পড়াশোনায় বোনাস XP ও কয়েন" else "Distraction-free timer with XP rewards",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("focus_timer_back_btn")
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Today Stats Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FocusStatCard(
                            icon = Icons.Default.Timer,
                            tint = PrimaryIndigo,
                            value = if (isBengali) "${todayMinutes.toBengaliDigits()} মি." else "${todayMinutes}m",
                            label = if (isBengali) "আজকের ফোকাস" else "Focused Today",
                            modifier = Modifier.weight(1f)
                        )
                        FocusStatCard(
                            icon = Icons.Default.LocalFireDepartment,
                            tint = TertiaryAmber,
                            value = if (isBengali) "${todaySessions.toBengaliDigits()}টি" else "$todaySessions",
                            label = if (isBengali) "সম্পূর্ণ সেশন" else "Sessions Done",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Preset Selector
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(FocusPreset.entries) { preset ->
                            FilterChip(
                                selected = selectedPreset == preset,
                                enabled = !isRunning,
                                onClick = {
                                    selectedPreset = preset
                                    isBreakPhase = false
                                    remainingSeconds = preset.focusMinutes * 60
                                    completionBanner = null
                                },
                                label = { Text(if (isBengali) preset.labelBn else preset.labelEn) },
                                modifier = Modifier.testTag("focus_preset_${preset.name.lowercase()}")
                            )
                        }
                    }
                }

                // Subject Tag Picker
                if (subjects.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBengali) "কোন বিষয় পড়ছেন?" else "Studying Subject:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(subjects) { subj ->
                                    val label = if (isBengali) subj.nameBengali else subj.nameEnglish
                                    FilterChip(
                                        selected = selectedSubjectName == label,
                                        onClick = { selectedSubjectName = label },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Circular Countdown Ring
                item {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ringColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (isBreakPhase) {
                                        if (isBengali) "বিশ্রামের সময় (Break)" else "Short Break"
                                    } else {
                                        if (isBengali) "মনোযোগী পড়াশোনা • $selectedSubjectName" else "Deep Focus • $selectedSubjectName"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ringColor,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(230.dp)
                            ) {
                                val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 18.dp.toPx()
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = formattedClock,
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = NumericDisplayFontFamily,
                                            fontSize = 46.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("focus_clock_text")
                                    )
                                    Text(
                                        text = if (isRunning) {
                                            if (isBengali) "চলছে..." else "In Progress"
                                        } else {
                                            if (isBengali) "প্রস্তুত" else "Ready"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Controls Row
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedIconButton(
                                    onClick = {
                                        isRunning = false
                                        remainingSeconds = (if (isBreakPhase) selectedPreset.breakMinutes else selectedPreset.focusMinutes) * 60
                                    },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("focus_reset_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = if (isBengali) "রিসেট করুন" else "Reset timer"
                                    )
                                }

                                Button(
                                    onClick = {
                                        completionBanner = null
                                        isRunning = !isRunning
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ringColor),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .height(56.dp)
                                        .widthIn(min = 160.dp)
                                        .testTag("focus_start_pause_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isRunning) {
                                            if (isBengali) "থামান" else "Pause"
                                        } else {
                                            if (isBengali) "শুরু করুন" else "Start Focus"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                OutlinedIconButton(
                                    onClick = {
                                        isRunning = false
                                        isBreakPhase = !isBreakPhase
                                        remainingSeconds = (if (isBreakPhase) selectedPreset.breakMinutes else selectedPreset.focusMinutes) * 60
                                    },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("focus_switch_phase_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isBreakPhase) Icons.Default.MenuBook else Icons.Default.Coffee,
                                        contentDescription = if (isBengali) "বিরতি/পড়া বদলান" else "Switch focus/break"
                                    )
                                }
                            }
                        }
                    }
                }

                if (!completionBanner.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SecondaryEmerald.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SecondaryEmerald)
                                Text(
                                    text = completionBanner!!,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusStatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(tint.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
