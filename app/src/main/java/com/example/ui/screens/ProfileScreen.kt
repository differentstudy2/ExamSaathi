package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademicClassProvider
import com.example.data.model.BadgeCategory
import com.example.data.model.BadgeItem
import com.example.data.model.StudentProfile
import com.example.data.model.toBengaliDigits as toBengaliDigitsStr
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.PdfReportGenerator
import com.example.util.UserAgeBand
import com.example.util.formatCompactNumber

enum class ProfileSubTab {
    OVERVIEW,
    SCORE_TRACKER,
    SUBJECT_MASTERY,
    BADGES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: DeshExamViewModel,
    profile: StudentProfile,
    isBengali: Boolean,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(ProfileSubTab.OVERVIEW) }
    BackHandler(enabled = selectedTab != ProfileSubTab.OVERVIEW) {
        selectedTab = ProfileSubTab.OVERVIEW
    }

    val badges by viewModel.badges.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val authUser by viewModel.authUserState.collectAsStateWithLifecycle()
    val isGuest by viewModel.isGuestUser.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authErrorMessage.collectAsStateWithLifecycle()
    val authSuccess by viewModel.authSuccessMessage.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val celebratingBadge by viewModel.celebratingBadge.collectAsStateWithLifecycle()
    val userAgeBand by viewModel.userAgeBand.collectAsStateWithLifecycle()
    val proPassStatus by viewModel.proPassStatus.collectAsStateWithLifecycle()
    val rawClasses by AcademicClassProvider.ALL_CLASSES_FLOW.collectAsStateWithLifecycle()

    val isUnder13 = userAgeBand == UserAgeBand.UNDER_13
    val availableClasses = remember(rawClasses, isUnder13) {
        AcademicClassProvider.getClassesForAgeBand(isUnder13, rawClasses)
    }

    var selectedBadgeForDetail by remember { mutableStateOf<BadgeItem?>(null) }
    var showLogoutConfirmationDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var badgeFilter by remember { mutableStateOf("ALL") }
    var selectedCategoryFilter by remember { mutableStateOf(BadgeCategory.ALL) }

    val profileContext = LocalContext.current

    // Show auth feedback toasts cleanly when password/account actions complete
    LaunchedEffect(authError) {
        if (!authError.isNullOrBlank()) {
            Toast.makeText(profileContext, authError, Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(authSuccess) {
        if (!authSuccess.isNullOrBlank()) {
            Toast.makeText(profileContext, authSuccess, Toast.LENGTH_SHORT).show()
        }
    }

    val displayName = remember(authUser?.displayName, profile.name) {
        when {
            !authUser?.displayName.isNullOrBlank() -> authUser?.displayName ?: profile.name
            profile.name.isNotBlank() -> profile.name
            else -> if (isBengali) "শিক্ষার্থী" else "Student"
        }
    }

    val normalizedClassId = remember(profile.classId, isUnder13) {
        AcademicClassProvider.normalizeClassIdForAgeBand(profile.classId, isUnder13)
    }
    val currentClass = remember(normalizedClassId, availableClasses) {
        availableClasses.find { it.id == normalizedClassId }
            ?: AcademicClassProvider.ALL_CLASSES.find { it.id == normalizedClassId }
    }
    val boardLabel = if (isBengali) "পশ্চিমবঙ্গ পর্ষদ" else "WBBSE"
    val classLabel = currentClass?.nameBengali ?: (if (isBengali) "দশম শ্রেণি" else "Class 10")
    val isSignedIn = authUser != null && !isGuest

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen")
    ) {
        // Pinned crisp top header
        ScreenHeaderBar(
            title = if (isBengali) "প্রোফাইল" else "Profile",
            subtitle = "$boardLabel • $classLabel",
            isBengali = isBengali,
            showBackButton = true,
            isVisible = true,
            onBack = { viewModel.goBack() },
            actions = {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_header_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = if (isBengali) "সেটিংস" else "Settings",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Executive SaaS Identity Card (Adaptive Light & Dark)
                item(key = "executive_identity_card") {
                    ExecutiveStudentIdentityCard(
                        profile = profile,
                        displayName = displayName,
                        googlePhotoUrl = authUser?.photoUrl,
                        boardLabel = boardLabel,
                        classLabel = classLabel,
                        isSignedIn = isSignedIn,
                        isUnder13 = isUnder13,
                        isBengali = isBengali,
                        onEditProfile = { viewModel.navigateTo(AppScreen.EDIT_PROFILE) },
                        onSharePdf = {
                            val pdfFile = PdfReportGenerator.generateProgressPdf(
                                profileContext,
                                profile,
                                subjects,
                                isBengali
                            )
                            if (pdfFile != null) {
                                PdfReportGenerator.sharePdf(profileContext, pdfFile, isBengali)
                            } else {
                                Toast.makeText(
                                    profileContext,
                                    if (isBengali) "PDF তৈরি করতে সমস্যা হয়েছে" else "Could not generate PDF report",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }

                // 1.5 ExamSaathi Pro Upgrade / Active Pass Card
                item(key = "profile_pro_upgrade_card") {
                    val isProActive = profile.isPro || proPassStatus.isActive
                    val remainingDays = proPassStatus.remainingDays
                    Surface(
                        onClick = { viewModel.navigateTo(AppScreen.PRO_UPGRADE) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isProActive) {
                            CorrectGreen.copy(alpha = 0.08f)
                        } else {
                            PrimaryIndigo.copy(alpha = 0.08f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isProActive) CorrectGreen.copy(alpha = 0.35f) else PrimaryIndigo.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_pro_upgrade_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        if (isBengali) "ExamSaathi প্রো সক্রিয় আছে" else "ExamSaathi Pro Active"
                                    } else {
                                        if (isBengali) "ExamSaathi প্রো আনলক করুন" else "Upgrade to ExamSaathi Pro"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isProActive) {
                                        if (proPassStatus.source == com.example.util.ProSource.COIN_PASS && remainingDays > 0) {
                                            if (isBengali) "স্টাডি কয়েন পাস • বাকি ${toBengaliDigits(remainingDays)} দিন • ১০০% বিজ্ঞাপনমুক্ত"
                                            else "Coin Pass • $remainingDays days left • 100% Ad-free"
                                        } else {
                                            if (isBengali) "১০০% বিজ্ঞাপনমুক্ত ও সব PDF নোটস আনলকড"
                                            else "100% Ad-free & All PDF Notes unlocked"
                                        }
                                    } else {
                                        if (isBengali) "বিজ্ঞাপনমুক্ত পড়া, সব PDF নোটস — Play প্ল্যান বা স্টাডি কয়েন দিয়ে"
                                        else "Ad-free study & all PDFs — Play plan or Study Coins"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isProActive) CorrectGreen else PrimaryIndigo
                            ) {
                                Text(
                                    text = if (isProActive) {
                                        if (isBengali) "বিস্তারিত" else "Manage"
                                    } else {
                                        if (isBengali) "আপগ্রেড" else "Upgrade"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // 2. 4-Tile SaaS Bento KPI Strip
                item(key = "kpi_bento_strip") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SaaSKpiPillCard(
                            icon = Icons.Default.LocalFireDepartment,
                            value = if (isBengali) "${toBengaliDigits(profile.currentStreak)} দিন" else "${profile.currentStreak}d",
                            label = if (isBengali) "স্ট্রিক" else "Streak",
                            accent = ExamFlame,
                            modifier = Modifier.weight(1f)
                        )
                        val xpVal = formatCompactNumber(profile.currentXp)
                        SaaSKpiPillCard(
                            icon = Icons.Default.Bolt,
                            value = if (isBengali) xpVal.toBengaliDigitsStr() else xpVal,
                            label = if (isBengali) "পয়েন্ট" else "XP",
                            accent = PrimaryIndigo,
                            modifier = Modifier.weight(1f)
                        )
                        val coinVal = formatCompactNumber(profile.coins)
                        SaaSKpiPillCard(
                            icon = Icons.Default.MonetizationOn,
                            value = if (isBengali) coinVal.toBengaliDigitsStr() else coinVal,
                            label = if (isBengali) "কয়েন" else "Coins",
                            accent = TertiaryAmber,
                            onClick = { viewModel.navigateTo(AppScreen.WALLET) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_kpi_coins")
                        )
                        SaaSKpiPillCard(
                            icon = Icons.Default.Leaderboard,
                            value = if (profile.rankState > 0) {
                                "#${if (isBengali) toBengaliDigits(profile.rankState) else profile.rankState.toString()}"
                            } else "—",
                            label = if (isBengali) "র‍্যাঙ্ক" else "Rank",
                            accent = CorrectGreen,
                            onClick = { viewModel.navigateTo(AppScreen.LEADERBOARD) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_kpi_rank")
                        )
                    }
                }

                // 3. Monochrome SaaS Segmented Control
                item(key = "saas_segmented_tabs") {
                    SaaSSegmentedTabBar(
                        selectedTab = selectedTab,
                        isBengali = isBengali,
                        onSelectTab = { selectedTab = it }
                    )
                }

                // 4. Active Tab Content
                when (selectedTab) {
                    ProfileSubTab.OVERVIEW -> {
                        profileOverviewItems(
                            viewModel = viewModel,
                            profile = profile,
                            subjects = subjects,
                            availableClasses = availableClasses,
                            normalizedClassId = normalizedClassId,
                            isUnder13 = isUnder13,
                            isBengali = isBengali,
                            onSelectTab = { selectedTab = it }
                        )
                        profileAccountAndSettingsItems(
                            viewModel = viewModel,
                            authUser = authUser,
                            isGuest = isGuest,
                            isUnder13 = isUnder13,
                            isAuthLoading = isAuthLoading,
                            appSettings = appSettings,
                            isBengali = isBengali,
                            context = profileContext,
                            onToggleLanguage = onToggleLanguage,
                            onOpenSettings = onOpenSettings,
                            onRequestSignOut = { showLogoutConfirmationDialog = true },
                            onRequestDeleteAccount = { showDeleteAccountDialog = true }
                        )
                    }

                    ProfileSubTab.SCORE_TRACKER -> {
                        profileScoreTrackerItems(
                            viewModel = viewModel,
                            profile = profile,
                            subjects = subjects,
                            classLabel = classLabel,
                            isBengali = isBengali
                        )
                    }

                    ProfileSubTab.SUBJECT_MASTERY -> {
                        profileSubjectMasteryItems(
                            viewModel = viewModel,
                            profile = profile,
                            subjects = subjects,
                            boardLabel = boardLabel,
                            classLabel = classLabel,
                            isBengali = isBengali
                        )
                    }

                    ProfileSubTab.BADGES -> {
                        profileBadgesItems(
                            viewModel = viewModel,
                            badges = badges,
                            badgeFilter = badgeFilter,
                            onBadgeFilterChange = { badgeFilter = it },
                            selectedCategoryFilter = selectedCategoryFilter,
                            onCategoryFilterChange = { selectedCategoryFilter = it },
                            isBengali = isBengali,
                            onSelectBadge = { selectedBadgeForDetail = it }
                        )
                    }
                }
            }
        }
    }

    // =========================================================================
    // DIALOGS (Badge Detail, Badge Celebration, Sign Out, Permanent Deletion)
    // =========================================================================
    selectedBadgeForDetail?.let { badge ->
        AchievementBadgeDetailDialog(
            badge = badge,
            isBengali = isBengali,
            onDismiss = { selectedBadgeForDetail = null },
            onStartPractice = { mode ->
                selectedBadgeForDetail = null
                viewModel.startAssessment(mode)
            }
        )
    }

    celebratingBadge?.let { badge ->
        AchievementUnlockedCelebrationDialog(
            badge = badge,
            isBengali = isBengali,
            onDismiss = { viewModel.dismissBadgeCelebration() }
        )
    }

    if (showLogoutConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmationDialog = false },
            title = {
                Text(
                    text = if (isBengali) "লগআউট নিশ্চিত করুন" else "Confirm Sign Out",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (isBengali) {
                        "আপনি কি নিশ্চিতভাবে লগআউট করতে চান? আপনার প্রগতি ক্লাউডে সুরক্ষিত রয়েছে।"
                    } else {
                        "Are you sure you want to sign out? Your progress remains safely stored in the cloud."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmationDialog = false
                        viewModel.signOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(text = if (isBengali) "হ্যাঁ, লগআউট" else "Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmationDialog = false }) {
                    Text(text = if (isBengali) "বাতিল" else "Cancel")
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = WrongRed,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = if (isBengali) "অ্যাকাউন্ট মুছুন" else "Delete Account",
                    style = AppDesign.Text.Title,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBengali) {
                            "আপনার অ্যাকাউন্ট এবং সমস্ত প্রগতি স্থায়ীভাবে মুছে ফেলা হবে। এই কাজটি আর ফিরিয়ে আনা যাবে না।"
                        } else {
                            "Your account and all saved progress will be permanently deleted. This action cannot be undone."
                        },
                        style = AppDesign.Text.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isDeletingAccount) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = if (isBengali) "অ্যাকাউন্ট মুছে ফেলা হচ্ছে..." else "Deleting account...",
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.primary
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
                            Toast.makeText(profileContext, msg, Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                    modifier = Modifier.testTag("profile_confirm_delete_account_btn")
                ) {
                    Text(
                        text = if (isBengali) "স্থায়ীভাবে মুছুন" else "Delete Forever",
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false }
                ) {
                    Text(text = if (isBengali) "বাতিল" else "Cancel")
                }
            }
        )
    }

    AccountDeleteReauthDialog(
        viewModel = viewModel,
        isBengali = isBengali,
        onCompleted = { _, msg ->
            Toast.makeText(profileContext, msg, Toast.LENGTH_LONG).show()
        }
    )
}

@Composable
private fun ExecutiveStudentIdentityCard(
    profile: StudentProfile,
    displayName: String,
    googlePhotoUrl: String?,
    boardLabel: String,
    classLabel: String,
    isSignedIn: Boolean,
    isUnder13: Boolean,
    isBengali: Boolean,
    onEditProfile: () -> Unit,
    onSharePdf: () -> Unit
) {
    val safeXpTarget = profile.xpToNextLevel.coerceAtLeast(1)
    val levelProgress = (profile.currentXp.toFloat() / safeXpTarget.toFloat()).coerceIn(0f, 1f)
    val remainingXp = (safeXpTarget - profile.currentXp).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PrimaryIndigo.copy(alpha = 0.07f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Identity Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Avatar + Level pill
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clickable(onClick = onEditProfile),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .border(2.dp, PrimaryIndigo.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            StudentAvatar(
                                profileImageUri = profile.profileImageUri,
                                displayName = displayName,
                                size = 64.dp,
                                googlePhotoUrl = googlePhotoUrl
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryIndigo,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 2.dp, y = 2.dp)
                        ) {
                            Text(
                                text = if (isBengali) {
                                    "স্তর ${toBengaliDigits(profile.level.coerceAtLeast(1))}"
                                } else {
                                    "Lv ${profile.level.coerceAtLeast(1)}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Name, Status Pill, Academic Info
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isSignedIn) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = if (isBengali) "ভেরিফাইড অ্যাকাউন্ট" else "Verified Account",
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        val districtPart = profile.district.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                        Text(
                            text = "$boardLabel • $classLabel$districtPart",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryIndigo,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = profile.school.ifBlank {
                                    if (isBengali) "বিদ্যালয়ের নাম যোগ করুন" else "Add your school"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Subtle status pill
                        if (isUnder13) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CorrectGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (isBengali) "নিরাপদ লার্নিং মোড (৫ম–৭ম)" else "Child-Safe Mode (Classes 5–7)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = CorrectGreen,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Embedded Sleek XP Level Progress Bar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) "স্তর ${toBengaliDigits(profile.level.coerceAtLeast(1))} অগ্রগতি" else "Level ${profile.level.coerceAtLeast(1)} Progress",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val curXpFmt = formatCompactNumber(profile.currentXp)
                            val targetXpFmt = formatCompactNumber(safeXpTarget)
                            Text(
                                text = if (isBengali) {
                                    "${curXpFmt.toBengaliDigitsStr()} / ${targetXpFmt.toBengaliDigitsStr()} পয়েন্ট"
                                } else {
                                    "$curXpFmt / $targetXpFmt XP"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryIndigo
                            )
                        }

                        LinearProgressIndicator(
                            progress = { levelProgress.coerceAtLeast(0.03f) },
                            color = PrimaryIndigo,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        val remXpFmt = formatCompactNumber(remainingXp)
                        Text(
                            text = if (remainingXp > 0) {
                                if (isBengali) "পরবর্তী স্তরে আর ${remXpFmt.toBengaliDigitsStr()} পয়েন্ট বাকি" else "$remXpFmt XP to next level"
                            } else {
                                if (isBengali) "সর্বোচ্চ স্তর অর্জিত!" else "Max level reached!"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Dual Executive Action Bar (Edit Profile + Export PDF Report)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onEditProfile,
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("profile_edit_cta_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBengali) "সম্পাদনা" else "Edit Profile",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onSharePdf,
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("overview_share_pdf_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = PrimaryIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBengali) "রিপোর্ট শেয়ার" else "PDF Report",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SaaSKpiPillCard(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val surfaceMod = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = 0.5.dp,
        modifier = surfaceMod
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SaaSSegmentedTabBar(
    selectedTab: ProfileSubTab,
    isBengali: Boolean,
    onSelectTab: (ProfileSubTab) -> Unit
) {
    val tabs = remember(isBengali) {
        listOf(
            Triple(ProfileSubTab.OVERVIEW, if (isBengali) "সার্বিক" else "Overview", Icons.Default.Dashboard),
            Triple(ProfileSubTab.SCORE_TRACKER, if (isBengali) "স্কোর" else "Scores", Icons.AutoMirrored.Filled.TrendingUp),
            Triple(ProfileSubTab.SUBJECT_MASTERY, if (isBengali) "বিষয়" else "Subjects", Icons.Default.MenuBook),
            Triple(ProfileSubTab.BADGES, if (isBengali) "মেডেল" else "Badges", Icons.Default.MilitaryTech)
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (tab, label, icon) ->
                val isSelected = selectedTab == tab
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) PrimaryIndigo else Color.Transparent,
                    shadowElevation = if (isSelected) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("profile_tab_${tab.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
