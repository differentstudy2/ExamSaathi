package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.model.StudentProfile
import com.example.data.model.toBengaliDigits as toBengaliDigitsStr
import com.example.ui.components.AccountDeleteReauthDialog
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.ExamSaathiConfig
import com.example.util.UserAgeBand

@Composable
fun SettingsScreen(
    viewModel: DeshExamViewModel,
    profile: StudentProfile,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val proPassStatus by viewModel.proPassStatus.collectAsStateWithLifecycle()
    val userAgeBand by viewModel.userAgeBand.collectAsStateWithLifecycle()
    val isUnder13 = userAgeBand == UserAgeBand.UNDER_13
    val context = LocalContext.current
    val isAdmin = remember(profile.name) { viewModel.isCurrentUserAdmin() }

    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    // Reset Progress Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(WrongRed.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = WrongRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = if (isBengali) "প্রোগ্রেস রিসেট করবেন?" else "Reset Study Progress?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = if (isBengali) {
                        "আপনার বর্তমান লার্নিং স্ট্রিক ও দৈনিক প্র্যাকটিস ইতিহাস রিসেট হয়ে যাবে। আপনি কি নিশ্চিত?"
                    } else {
                        "Your current learning streak and daily practice history will be reset. Continue?"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetDailyPractice()
                        showResetDialog = false
                        snackbarMessage = if (isBengali) {
                            "স্ট্রিক ও প্র্যাকটিস রিসেট সম্পন্ন হয়েছে"
                        } else {
                            "Streak and daily practice reset"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("confirm_reset_btn")
                ) {
                    Text(
                        text = if (isBengali) "হ্যাঁ, রিসেট করুন" else "Reset",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_btn")
                ) {
                    Text(if (isBengali) "বাতিল" else "Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Permanent Account & Data Deletion Dialog (Google Play Account Deletion Policy)
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(WrongRed.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = WrongRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = if (isBengali) "অ্যাকাউন্ট স্থায়ীভাবে মুছবেন?" else "Delete Account Permanently?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBengali) {
                            "এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না। আপনার প্রোফাইল, পরীক্ষার স্কোর, অধ্যায় অগ্রগতি, লিডারবোর্ড র‍্যাঙ্ক এবং লগইন অ্যাকাউন্ট স্থায়ীভাবে মুছে ফেলা হবে।"
                        } else {
                            "This action cannot be undone. Your profile, exam scores, chapter progress, leaderboard entry, and sign-in account will be permanently deleted."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isDeletingAccount) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = if (isBengali) "অ্যাকাউন্ট মুছে ফেলা হচ্ছে..." else "Deleting account...",
                                style = MaterialTheme.typography.labelMedium,
                                color = PrimaryIndigo
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDeletingAccount,
                    onClick = {
                        isDeletingAccount = true
                        viewModel.deleteAccountPermanently(isBengali = isBengali) { _, msg ->
                            isDeletingAccount = false
                            showDeleteAccountDialog = false
                            snackbarMessage = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("confirm_delete_account_btn")
                ) {
                    Text(
                        text = if (isBengali) "স্থায়ীভাবে মুছুন" else "Delete Forever",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false },
                    modifier = Modifier.testTag("cancel_delete_account_btn")
                ) {
                    Text(if (isBengali) "বাতিল" else "Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    AccountDeleteReauthDialog(
        viewModel = viewModel,
        isBengali = isBengali,
        onCompleted = { _, msg ->
            snackbarMessage = msg
        }
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ScreenHeaderBar(
                title = if (isBengali) "অ্যাপ সেটিংস" else "Settings",
                subtitle = if (isBengali) "পছন্দ ও স্টাডি লক্ষ্য নিয়ন্ত্রণ" else "Preferences & Study Goals",
                isBengali = isBengali,
                showBackButton = true,
                isVisible = true,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { viewModel.updateThemeMode(!settings.isDarkMode) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("theme_toggle_header_btn")
                    ) {
                        Icon(
                            imageVector = if (settings.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (settings.isDarkMode) {
                                if (isBengali) "লাইট মোড চালু করুন" else "Enable Light Mode"
                            } else {
                                if (isBengali) "ডার্ক মোড চালু করুন" else "Enable Dark Mode"
                            },
                            tint = if (settings.isDarkMode) TertiaryAmber else PrimaryIndigo,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.testTag("settings_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .testTag("settings_screen_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 0. ExamSaathi Pro & Subscription Entry Card
                item(key = "settings_pro_card") {
                    val isProActive = profile.isPro || proPassStatus.isActive
                    val remainingDays = proPassStatus.remainingDays
                    Surface(
                        onClick = { viewModel.navigateTo(AppScreen.PRO_UPGRADE) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isProActive) CorrectGreen.copy(alpha = 0.08f) else PrimaryIndigo.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isProActive) CorrectGreen.copy(alpha = 0.35f) else PrimaryIndigo.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_pro_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isProActive) CorrectGreen.copy(alpha = 0.16f)
                                        else TertiaryAmber.copy(alpha = 0.18f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (isProActive) CorrectGreen else Color(0xFFD97706),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isProActive) {
                                        if (isBengali) "ExamSaathi প্রো সদস্যতা (সক্রিয়)" else "ExamSaathi Pro (Active)"
                                    } else {
                                        if (isBengali) "ExamSaathi প্রো ও সাবস্ক্রিপশন" else "ExamSaathi Pro & Subscription"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isProActive) {
                                        if (proPassStatus.source == com.example.util.ProSource.COIN_PASS && remainingDays > 0) {
                                            if (isBengali) "স্টাডি কয়েন পাস • বাকি ${toBengaliDigits(remainingDays)} দিন • প্ল্যান পরিচালনা করুন"
                                            else "Coin Pass • $remainingDays days left • Manage plan"
                                        } else {
                                            if (isBengali) "বিজ্ঞাপনমুক্ত অভিজ্ঞতা ও সব প্রিমিয়াম সুবিধা চালু আছে"
                                            else "Ad-free mode & all premium features active"
                                        }
                                    } else {
                                        if (isBengali) "বিজ্ঞাপনমুক্ত পড়া, সব PDF নোটস ও সাবস্ক্রিপশন পুনরুদ্ধার"
                                        else "Ad-free study, all PDF notes & restore purchases"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // 1. Study Goals & Preparation
                item(key = "settings_study_goals") {
                    PremiumSettingsCard(
                        title = if (isBengali) "পরীক্ষার লক্ষ্য ও প্রস্তুতি" else "Study Goals & Target",
                        icon = Icons.Default.School,
                        iconTint = PrimaryIndigo
                    ) {
                        // Target Board Year (shown for Class 8-10 / 13+ learners)
                        if (!isUnder13) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isBengali) "টার্গেট বোর্ড পরীক্ষা" else "Target Board Exam",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "মাধ্যমিক ২০২৬" to (if (isBengali) "মাধ্যমিক ২০২৬" else "Madhyamik 2026"),
                                        "মাধ্যমিক ২০২৭" to (if (isBengali) "মাধ্যমিক ২০২৭" else "Madhyamik 2027")
                                    ).forEach { (keyVal, displayLabel) ->
                                        val isSelected = settings.targetExam.startsWith(keyVal)
                                        SettingsSegmentedChip(
                                            label = displayLabel,
                                            selected = isSelected,
                                            onClick = { viewModel.updateTargetExam(keyVal) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("target_exam_${keyVal.takeLast(4)}")
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        }

                        // Daily Question Goal
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isBengali) "দৈনিক প্রশ্ন টার্গেট" else "Daily Question Goal",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBengali) {
                                        "${toBengaliDigits(settings.dailyGoalQuestions)}টি / দিন"
                                    } else {
                                        "${settings.dailyGoalQuestions} / day"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryIndigo
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(10, 15, 20, 30).forEach { count ->
                                    val isSelected = settings.dailyGoalQuestions == count
                                    val label = if (isBengali) "${toBengaliDigits(count)}টি" else "$count Q"
                                    SettingsSegmentedChip(
                                        label = label,
                                        selected = isSelected,
                                        onClick = { viewModel.updateDailyGoal(count) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("daily_goal_$count")
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Display & Readability
                item(key = "settings_display") {
                    PremiumSettingsCard(
                        title = if (isBengali) "ডিসপ্লে ও পাঠযোগ্যতা" else "Display & Readability",
                        icon = Icons.Default.Visibility,
                        iconTint = PrimaryIndigo
                    ) {
                        // Font Size Scale
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isBengali) "লেখার আকার (ফন্ট সাইজ)" else "Text Size",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val pct = (settings.fontSizeScale * 100).toInt()
                                Text(
                                    text = if (isBengali) "${toBengaliDigits(pct)}%" else "$pct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryIndigo
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple(0.85f, if (isBengali) "অ-" else "A-", "font_scale_small"),
                                    Triple(1.0f, if (isBengali) "অ" else "A", "font_scale_normal"),
                                    Triple(1.15f, if (isBengali) "অ+" else "A+", "font_scale_large"),
                                    Triple(1.30f, if (isBengali) "অ++" else "A++", "font_scale_xl")
                                ).forEach { (scale, label, tag) ->
                                    val isSelected = kotlin.math.abs(settings.fontSizeScale - scale) < 0.04f
                                    SettingsSegmentedChip(
                                        label = label,
                                        selected = isSelected,
                                        onClick = { viewModel.updateFontSizeScale(scale) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag(tag)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "ডার্ক মোড" else "Dark Mode",
                            subtitle = if (isBengali) "রাতের পড়াশোনার জন্য চোখের আরামদায়ক থিম" else "Comfortable low-light appearance",
                            checked = settings.isDarkMode,
                            onCheckedChange = { viewModel.updateThemeMode(it) },
                            testTag = "dark_mode_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "খাঁটি বাংলা সংখ্যা" else "Bengali Numerals",
                            subtitle = if (isBengali) "১, ২, ৩ ফরম্যাটে সংখ্যা প্রদর্শন" else "Display numbers in Bengali script",
                            checked = settings.useBengaliNumerals,
                            onCheckedChange = { viewModel.toggleBengaliNumerals(it) },
                            testTag = "bengali_numerals_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "উচ্চ কনট্রাস্ট মোড" else "High Contrast Text",
                            subtitle = if (isBengali) "স্পষ্ট পাঠের জন্য গাঢ় ও পরিষ্কার টেক্সট" else "Sharper contrast for easier reading",
                            checked = settings.highContrastText,
                            onCheckedChange = { viewModel.toggleHighContrast(it) },
                            testTag = "high_contrast_toggle"
                        )
                    }
                }

                // 3. Study Reminders & Alerts
                item(key = "settings_reminders") {
                    PremiumSettingsCard(
                        title = if (isBengali) "পড়ার রিমাইন্ডার" else "Study Reminders",
                        icon = Icons.Default.NotificationsActive,
                        iconTint = PrimaryIndigo
                    ) {
                        PremiumToggleRow(
                            title = if (isBengali) "দৈনিক পড়ার অ্যালার্ট" else "Daily Study Reminder",
                            subtitle = if (isBengali) "স্ট্রিক বজায় রাখতে নির্ধারিত সময়ে নোটিফিকেশন" else "Daily nudge to keep your streak alive",
                            checked = settings.studyReminderEnabled,
                            onCheckedChange = { viewModel.updateStudyReminder(it, settings.studyReminderTime) },
                            testTag = "reminder_toggle"
                        )

                        AnimatedVisibility(
                            visible = settings.studyReminderEnabled,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "রিমাইন্ডারের সময়" else "Reminder Time",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "19:00" to (if (isBengali) "সন্ধ্যা ৭টা" else "7 PM"),
                                        "20:00" to (if (isBengali) "রাত ৮টা" else "8 PM"),
                                        "21:00" to (if (isBengali) "রাত ৯টা" else "9 PM"),
                                        "22:00" to (if (isBengali) "রাত ১০টা" else "10 PM")
                                    ).forEach { (time, label) ->
                                        SettingsSegmentedChip(
                                            label = label,
                                            selected = settings.studyReminderTime == time,
                                            onClick = { viewModel.updateStudyReminder(true, time) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("reminder_time_$time")
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "মক টেস্ট সতর্কতা" else "Mock Test Alerts",
                            subtitle = if (isBengali) "সাপ্তাহিক ও লাইভ মক টেস্টের আপডেট" else "Weekly and live mock test alerts",
                            checked = settings.mockTestAlertsEnabled,
                            onCheckedChange = { viewModel.updateMockTestAlerts(it) },
                            testTag = "mock_alert_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "স্ট্রিক রক্ষা সতর্কতা" else "Streak Saver Alerts",
                            subtitle = if (isBengali) "স্ট্রিক ভেঙে যাওয়ার আগেই সান্ধ্যকালীন অ্যালার্ট" else "Evening reminder to protect your streak",
                            checked = settings.streakSaverAlertsEnabled,
                            onCheckedChange = { viewModel.updateStreakSaverAlerts(it) },
                            testTag = "streak_alert_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "পরীক্ষার টিপস ও পর্ষদ নোটিশ" else "Exam Tips & Board Notices",
                            subtitle = if (isBengali) "গুরুত্বপূর্ণ সাজেশন, রুটিন ও সিলেবাস আপডেট" else "Important suggestions, routine & syllabus updates",
                            checked = settings.examTipsAlertsEnabled,
                            onCheckedChange = { viewModel.updateExamTipsAlerts(it) },
                            testTag = "exam_tips_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        val activeClassTopic by com.example.notification.FcmTopicManager.activeClassTopicFlow.collectAsStateWithLifecycle()
                        SettingsActionRow(
                            icon = Icons.Default.Notifications,
                            iconTint = if (settings.isFcmConnected) CorrectGreen else PrimaryIndigo,
                            title = if (isBengali) {
                                if (settings.isFcmConnected) "পুশ নোটিফিকেশন সক্রিয় (FCM)" else "পুশ নোটিফিকেশন সংযুক্ত হচ্ছে..."
                            } else {
                                if (settings.isFcmConnected) "Push Notifications Active (FCM)" else "Connecting Push Service..."
                            },
                            subtitle = if (activeClassTopic.isNotBlank()) {
                                if (isBengali) "সাবস্ক্রাইবড টপিক: $activeClassTopic" else "Subscribed topic: $activeClassTopic"
                            } else {
                                if (isBengali) "টেস্ট নোটিফিকেশন পাঠিয়ে যাচাই করুন" else "Send a test notification to verify"
                            },
                            actionLabel = if (isBengali) "টেস্ট" else "Test",
                            actionColor = PrimaryIndigo,
                            onClick = {
                                viewModel.refreshFcmRegistration()
                                viewModel.sendTestStudyReminder()
                                snackbarMessage = if (isBengali) {
                                    "টেস্ট নোটিফিকেশন পাঠানো হয়েছে!"
                                } else {
                                    "Test notification sent!"
                                }
                            },
                            modifier = Modifier.testTag("test_notification_btn")
                        )
                    }
                }

                // 4. Practice Experience
                item(key = "settings_practice") {
                    PremiumSettingsCard(
                        title = if (isBengali) "অনুশীলন অভিজ্ঞতা" else "Practice Experience",
                        icon = Icons.Default.Tune,
                        iconTint = PrimaryIndigo
                    ) {
                        PremiumToggleRow(
                            title = if (isBengali) "সাউন্ড ও অডিও ফিডব্যাক" else "Sound Effects",
                            subtitle = if (isBengali) "সঠিক ও ভুল উত্তরে অডিও প্রতিক্রিয়া" else "Audio cues for correct and wrong answers",
                            checked = settings.soundEffectsEnabled,
                            onCheckedChange = { viewModel.toggleSoundEffects(it) },
                            testTag = "sound_effects_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "হ্যাপটিক ভাইব্রেশন" else "Haptic Feedback",
                            subtitle = if (isBengali) "টাচ ও বাটনে মৃদু কম্পন প্রতিক্রিয়া" else "Subtle tactile response on interactions",
                            checked = settings.vibrationEnabled,
                            onCheckedChange = { viewModel.toggleVibration(it) },
                            testTag = "vibration_toggle"
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        PremiumToggleRow(
                            title = if (isBengali) "স্বয়ংক্রিয় পরবর্তী প্রশ্ন" else "Auto-Advance Questions",
                            subtitle = if (isBengali) "উত্তর দেওয়ার পর নিজে থেকে পরের প্রশ্নে যাওয়া" else "Move to the next question automatically",
                            checked = settings.autoAdvanceQuestions,
                            onCheckedChange = { viewModel.toggleAutoAdvance(it) },
                            testTag = "auto_advance_toggle"
                        )
                    }
                }

                // 5. Data, Privacy & Account Control
                item(key = "settings_data_privacy") {
                    PremiumSettingsCard(
                        title = if (isBengali) "ডেটা, গোপনীয়তা ও অ্যাকাউন্ট" else "Data, Privacy & Account",
                        icon = Icons.Default.Shield,
                        iconTint = PrimaryIndigo
                    ) {
                        SettingsActionRow(
                            icon = Icons.Default.Sync,
                            iconTint = PrimaryIndigo,
                            title = if (isBengali) "অফলাইন কনটেন্ট রিফ্রেশ" else "Refresh Offline Content",
                            subtitle = if (isBengali) "নতুন প্রশ্ন ও সিলেবাস ক্যাশ আপডেট করুন" else "Reload bundled curriculum & question bank",
                            actionLabel = if (isBengali) "রিফ্রেশ" else "Sync",
                            actionColor = PrimaryIndigo,
                            onClick = {
                                viewModel.reloadAllDataFromAssets {
                                    snackbarMessage = if (isBengali) {
                                        "সিলেবাস ও অফলাইন ডাটাবেস সফলভাবে রিলোড হয়েছে"
                                    } else {
                                        "Offline database reloaded successfully"
                                    }
                                }
                            },
                            modifier = Modifier.testTag("refresh_cache_btn")
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        val crashReportingEnabled by viewModel.crashReportingEnabled.collectAsStateWithLifecycle()
                        PremiumToggleRow(
                            title = if (isBengali) "ক্র্যাশ ও ত্রুটি রিপোর্টিং (Crashlytics)" else "Crash & Error Reporting",
                            subtitle = if (isBengali) {
                                "অ্যাপের স্থায়িত্ব বাড়াতে বেনামী ক্র্যাশ লগ পাঠান (কোনো ব্যক্তিগত তথ্য ছাড়া)"
                            } else {
                                "Send anonymous crash diagnostics to improve app stability"
                            },
                            checked = crashReportingEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.setCrashReportingEnabled(enabled)
                            },
                            testTag = "crashlytics_toggle"
                        )

                        if (isAdmin && crashReportingEnabled) {
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )

                            SettingsActionRow(
                                icon = Icons.Default.BugReport,
                                iconTint = PrimaryIndigo,
                                title = if (isBengali) "Crashlytics ডায়াগনস্টিক টেস্ট" else "Crashlytics Diagnostic Test",
                                subtitle = if (isBengali) "অ্যাপ ক্র্যাশ না করে নন-ফ্যাটাল টেস্ট রিপোর্ট পাঠান" else "Send a non-fatal test event to Firebase Console",
                                actionLabel = if (isBengali) "পাঠান" else "Send",
                                actionColor = PrimaryIndigo,
                                onClick = {
                                    val sent = viewModel.sendTestCrashlyticsReport()
                                    snackbarMessage = if (sent) {
                                        if (isBengali) "Crashlytics টেস্ট রিপোর্ট পাঠানো হয়েছে" else "Crashlytics diagnostic event sent"
                                    } else {
                                        if (isBengali) "Crashlytics এই মুহূর্তে সক্রিয় নয়" else "Crashlytics is currently unavailable"
                                    }
                                },
                                modifier = Modifier.testTag("crashlytics_diagnostic_btn")
                            )
                        }

                        if (!isUnder13) {
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )

                            val analyticsEnabled by viewModel.analyticsEnabled.collectAsStateWithLifecycle()
                            PremiumToggleRow(
                                title = if (isBengali) "ব্যবহার অ্যানালিটিক্স (Analytics)" else "Usage Analytics",
                                subtitle = if (isBengali) {
                                    "কুইজ ও ফিচার উন্নত করতে বেনামী ব্যবহারের পরিসংখ্যান শেয়ার করুন"
                                } else {
                                    "Share anonymous usage stats to help improve quizzes & features"
                                },
                                checked = analyticsEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.setAnalyticsEnabled(enabled)
                                },
                                testTag = "analytics_toggle"
                            )
                        }

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        SettingsActionRow(
                            icon = Icons.Default.PrivacyTip,
                            iconTint = PrimaryIndigo,
                            title = if (isBengali) "গোপনীয়তা নীতি ও ডেটা সুরক্ষা" else "Privacy Policy",
                            subtitle = if (isBengali) "ব্রাউজারে ডেটা সুরক্ষা ও নীতিমালা পড়ুন" else "Review our privacy & data safety policy",
                            trailingIcon = Icons.Default.OpenInNew,
                            onClick = { ExamSaathiConfig.openPrivacyPolicy(context, isBengali) },
                            modifier = Modifier.testTag("privacy_policy_btn")
                        )

                        if (isAdmin) {
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            SettingsActionRow(
                                icon = Icons.Default.AdminPanelSettings,
                                iconTint = PrimaryIndigo,
                                title = if (isBengali) "অ্যাডমিন প্যানেল" else "Admin Dashboard",
                                subtitle = if (isBengali) "সিলেবাস, প্রশ্ন ও অ্যানালিটিক্স নিয়ন্ত্রণ" else "Manage curriculum & analytics",
                                onClick = { viewModel.navigateTo(AppScreen.ADMIN_PANEL) },
                                modifier = Modifier.testTag("open_admin_dashboard_btn")
                            )
                        }

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        SettingsActionRow(
                            icon = Icons.Default.DeleteOutline,
                            iconTint = WrongRed,
                            title = if (isBengali) "লার্নিং প্রোগ্রেস রিসেট" else "Reset Learning Progress",
                            subtitle = if (isBengali) "স্ট্রিক ও দৈনিক প্র্যাকটিস হিস্ট্রি মুছে ফেলুন" else "Clear streak & daily practice history",
                            actionLabel = if (isBengali) "রিসেট" else "Reset",
                            actionColor = WrongRed,
                            onClick = { showResetDialog = true },
                            modifier = Modifier.testTag("reset_progress_btn")
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        SettingsActionRow(
                            icon = Icons.Default.DeleteForever,
                            iconTint = WrongRed,
                            title = if (isBengali) "অ্যাকাউন্ট স্থায়ীভাবে মুছুন" else "Delete Account Permanently",
                            titleColor = WrongRed,
                            subtitle = if (isBengali) "অ্যাকাউন্ট ও সমস্ত ক্লাউড তথ্য চিরতরে মুছে ফেলুন" else "Permanently remove account & cloud data",
                            actionLabel = if (isBengali) "মুছুন" else "Delete",
                            actionColor = WrongRed,
                            onClick = { showDeleteAccountDialog = true },
                            modifier = Modifier.testTag("delete_account_btn")
                        )
                    }
                }

                // 6. Government Non-Affiliation Disclaimer & Official Sources (Google Play Compliance)
                item(key = "settings_gov_disclaimer") {
                    GovernmentDisclaimerCard(isBengali = isBengali)
                }

                // 7. Branded Version Footer
                item(key = "settings_footer") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val rangeText = if (isUnder13) {
                            if (isBengali) "৫ম – ৭ম শ্রেণি" else "Classes 5–7"
                        } else {
                            if (isBengali) "৫ম – ১০ম শ্রেণি" else "Classes 5–10"
                        }
                        Text(
                            text = if (isBengali) "এক্সামসাথী • পশ্চিমবঙ্গ পর্ষদ ($rangeText)" else "ExamSaathi • WBBSE ($rangeText)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isBengali) {
                                "সংস্করণ ${BuildConfig.VERSION_NAME.toBengaliDigitsStr()} • অফলাইন সাপোর্টেড"
                            } else {
                                "Version ${BuildConfig.VERSION_NAME} • Offline Ready"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSegmentedChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    actionLabel: String? = null,
    actionColor: Color = PrimaryIndigo,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconTint.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!actionLabel.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = actionColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, actionColor.copy(alpha = 0.28f))
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = actionColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        } else {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Clean SaaS container card for grouping settings with an icon and title.
 */
@Composable
fun PremiumSettingsCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            content()
        }
    }
}

/**
 * Clean, accessible switch row with Indigo brand styling.
 */
@Composable
fun PremiumToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryIndigo,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

/**
 * Clean, calm Government Non-Affiliation Disclaimer & Official Information Source Card
 * for Google Play Console Misleading Claims Policy Compliance.
 */
@Composable
fun GovernmentDisclaimerCard(
    isBengali: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("government_disclaimer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Policy,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = if (isBengali) "তথ্যের উৎস ও ঘোষণা" else "Disclaimer & Official Sources",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colorScheme.primary.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = if (isBengali) "বেসরকারি অ্যাপ" else "Independent",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }

            Text(
                text = if (isBengali) {
                    "ExamSaathi একটি স্বাধীন বেসরকারি শিক্ষামূলক অ্যাপ। এটি পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ বা সরকারের কোনো দপ্তরের সাথে যুক্ত নয়। সরকারি পাঠ্যক্রম ও বিজ্ঞপ্তির জন্য নিচের পোর্টাল দেখুন:"
                } else {
                    "ExamSaathi is an independent private educational app and is not affiliated with WBBSE or any government body. For official syllabus and board notices, visit:"
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                ),
                color = colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wbbse.wb.gov.in"))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("gov_link_wbbse_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "wbbse.wb.gov.in",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            tint = colorScheme.primary.copy(alpha = 0.8f),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Surface(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wb.gov.in"))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("gov_link_wbgov_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "wb.gov.in",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            tint = colorScheme.primary.copy(alpha = 0.8f),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}
