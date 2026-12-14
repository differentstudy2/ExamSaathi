package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.RecentlyViewedEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.AcademicClassProvider
import com.example.data.model.AssessmentMode
import com.example.data.model.DailyQuest
import com.example.data.model.StudentProfile
import com.example.data.model.SubjectItem
import com.example.data.model.getTitle
import com.example.data.model.toBengaliDigits
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppProgressBar
import com.example.ui.theme.AppSectionTitle
import com.example.ui.theme.CorrectGreen
import com.example.ui.viewmodel.AppScreen
import java.util.Calendar
import java.util.Locale

private fun Int.toLocaleNumber(isBengali: Boolean): String =
    if (isBengali) this.toBengaliDigits() else this.toString()

private fun formatCompactCoins(coins: Int, isBengali: Boolean): String {
    val raw = when {
        coins >= 1_000_000 -> String.format(Locale.US, "%.1fM", coins / 1_000_000.0).replace(".0M", "M")
        coins >= 1_000 -> String.format(Locale.US, "%.1fK", coins / 1_000.0).replace(".0K", "K")
        else -> coins.toString()
    }
    return if (isBengali && !raw.endsWith("K") && !raw.endsWith("M")) raw.toBengaliDigits() else raw
}

@Composable
fun HomeScreen(
    profile: StudentProfile,
    subjects: List<SubjectItem>,
    dailyQuests: List<DailyQuest>,
    recentlyViewed: List<RecentlyViewedEntity>,
    bookmarks: List<BookmarkEntity>,
    activeStudentsCount: Int,
    isBengali: Boolean,
    isDark: Boolean = isSystemInDarkTheme(),
    onStartAssessment: (AssessmentMode, String?, String?) -> Unit,
    onSelectSubject: (String) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onSwitchClass: (String, String) -> Unit = { _, _ -> },
    onSwitchStream: (String) -> Unit = {},
    onRepairStreak: () -> Unit = {},
    onOpenSubjectDetail: ((SubjectEntity) -> Unit)? = null,
    onOpenDrawer: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
    googlePhotoUrl: String? = null,
    isUnder13: Boolean = false,
    modifier: Modifier = Modifier
) {
    var showClassDialog by remember { mutableStateOf(false) }
    val remoteConfig by com.example.util.RemoteConfigManager.config.collectAsState()
    var noticeDismissed by remember(remoteConfig.lastSyncedEpochMs) { mutableStateOf(false) }

    val openSubject: (SubjectItem) -> Unit = { subject ->
        val subjectEntity = SubjectEntity(
            id = subject.id,
            code = subject.code.id,
            nameBengali = subject.name,
            nameEnglish = subject.name,
            totalChapters = subject.totalChapters,
            completedChapters = subject.completedChapters,
            masteryPercentage = subject.masteryPercentage,
            colorHex = subject.colorHex
        )
        if (onOpenSubjectDetail != null) {
            onOpenSubjectDetail(subjectEntity)
        } else {
            onSelectSubject(subject.id)
            onNavigate(AppScreen.JOURNEY)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_column"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Unified Seamless Deep Indigo-Violet Top Hero Header
        item(key = "home_hero_header") {
            HomeIndigoHeroHeader(
                profile = profile,
                googlePhotoUrl = googlePhotoUrl,
                isBengali = isBengali,
                isDark = isDark,
                onOpenDrawer = onOpenDrawer,
                onOpenProfile = { onNavigate(AppScreen.PROFILE) },
                onOpenWallet = { onNavigate(AppScreen.WALLET) },
                onOpenPro = { onNavigate(AppScreen.PRO_UPGRADE) },
                onOpenBadges = { onNavigate(AppScreen.BADGES) },
                onSwitchClassClick = { showClassDialog = true },
                onToggleLanguage = onToggleLanguage,
                onToggleTheme = onToggleTheme
            )
        }

        // 2. Unified Daily Study Goal & Continue Learning Focus Card
        item(key = "home_study_focus_card") {
            val recentItem = recentlyViewed.firstOrNull()
            val focusTitle = recentItem?.title
                ?: subjects.firstOrNull()?.getTitle(isBengali)
                ?: if (isBengali) "আজকের পাঠ শুরু করো" else "Start Today's Lesson"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDesign.Spacing.ScreenHorizontal)
                    .padding(top = 14.dp)
            ) {
                StudyFocusCard(
                    completedMinutes = profile.todayStudyMinutes.coerceAtLeast(0),
                    targetMinutes = 20,
                    focusTitle = focusTitle,
                    hasRecent = recentItem != null,
                    isBengali = isBengali,
                    isDark = isDark,
                    onProgressClick = { onNavigate(AppScreen.PROGRESS_DASHBOARD) },
                    onResumeClick = {
                        val firstSub = subjects.firstOrNull()
                        if (firstSub != null) {
                            openSubject(firstSub)
                        } else {
                            onNavigate(AppScreen.ALL_SUBJECTS)
                        }
                    }
                )
            }
        }

        // 2.5 Circular Quick-Action Shortcuts Row (Live Class, Quiz, Mock Test, PYQ Bank, Routine)
        item(key = "home_quick_actions_row") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(top = 18.dp, bottom = 4.dp)
            ) {
                HomeQuickActionsRow(
                    isBengali = isBengali,
                    isDark = isDark,
                    onLiveClassClick = { onNavigate(AppScreen.VIDEO_LESSON) },
                    onQuizClick = { onStartAssessment(AssessmentMode.DAILY_10, null, null) },
                    onMockTestClick = { onNavigate(AppScreen.MOCK) },
                    onQuestionBankClick = { onNavigate(AppScreen.PYQ_EXPLORER) },
                    onRoutineClick = { onNavigate(AppScreen.STUDY_PLANNER) }
                )
            }
        }

        // 2.6 Dynamic Firebase Remote Config Notice / Exam Countdown Banner
        if (!noticeDismissed && remoteConfig.hasVisibleHomeNotice()) {
            item(key = "home_remote_notice") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppDesign.Spacing.ScreenHorizontal,
                            end = AppDesign.Spacing.ScreenHorizontal,
                            top = 12.dp
                        )
                ) {
                    com.example.ui.components.RemoteNoticeBanner(
                        config = remoteConfig,
                        isBengali = isBengali,
                        isDark = isDark,
                        dismissed = noticeDismissed,
                        onDismiss = { noticeDismissed = true }
                    )
                }
            }
        }

        // 3. My Subjects — Clean 2-Column Grid
        item(key = "home_subjects_section") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDesign.Spacing.ScreenHorizontal,
                        end = AppDesign.Spacing.ScreenHorizontal,
                        top = 18.dp
                    )
            ) {
                HomeSubjectsGridSection(
                    subjects = subjects,
                    isBengali = isBengali,
                    onSeeAllClick = { onNavigate(AppScreen.ALL_SUBJECTS) },
                    onSubjectClick = openSubject
                )
            }
        }

        // 4. Daily Quiz Challenge Spotlight Banner
        item(key = "home_daily_quiz") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDesign.Spacing.ScreenHorizontal,
                        end = AppDesign.Spacing.ScreenHorizontal,
                        top = 22.dp
                    )
            ) {
                DailyQuizSpotlightCard(
                    isBengali = isBengali,
                    onPlayQuiz = { onStartAssessment(AssessmentMode.DAILY_10, null, null) }
                )
            }
        }

        // 5. Categorized Study Tools (Clean 3-Tab Switcher instead of 25-box wall)
        item(key = "home_study_tools") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDesign.Spacing.ScreenHorizontal,
                        end = AppDesign.Spacing.ScreenHorizontal,
                        top = 24.dp
                    )
            ) {
                CategorizedStudyToolsSection(
                    isBengali = isBengali,
                    onNavigate = onNavigate
                )
            }
        }

        // 6. Mock Tests & Practice Carousel
        if (subjects.isNotEmpty()) {
            item(key = "home_mock_tests") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    HomeMockTestsCarousel(
                        subjects = subjects,
                        isBengali = isBengali,
                        onStartAssessment = onStartAssessment,
                        onOpenSubject = openSubject,
                        onSeeAllMocks = { onNavigate(AppScreen.MOCK) }
                    )
                }
            }
        }

        // 7. Compact Leaderboard Spotlight Row
        item(key = "home_leaderboard") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDesign.Spacing.ScreenHorizontal,
                        end = AppDesign.Spacing.ScreenHorizontal,
                        top = 22.dp
                    )
            ) {
                HomeLeaderboardBanner(
                    rank = profile.rankState.coerceAtLeast(0),
                    isBengali = isBengali,
                    onClick = { onNavigate(AppScreen.LEADERBOARD) }
                )
            }
        }

        // 8. Non-Government Policy Disclaimer Footer
        item(key = "home_disclaimer") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDesign.Spacing.ScreenHorizontal,
                        end = AppDesign.Spacing.ScreenHorizontal,
                        top = 20.dp
                    )
            ) {
                GovernmentDisclaimerCard(isBengali = isBengali)
            }
        }
    }

    if (showClassDialog) {
        ClassSwitchDialog(
            profile = profile,
            isBengali = isBengali,
            isUnder13 = isUnder13,
            onDismiss = { showClassDialog = false },
            onSwitchClass = { classId, stream ->
                onSwitchClass(classId, stream)
                showClassDialog = false
            }
        )
    }
}

@Composable
private fun HomeIndigoHeroHeader(
    profile: StudentProfile,
    googlePhotoUrl: String? = null,
    isBengali: Boolean,
    isDark: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenPro: () -> Unit = {},
    onOpenBadges: () -> Unit,
    onSwitchClassClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when (currentHour) {
        in 4..11 -> if (isBengali) "শুভ সকাল" else "Good Morning"
        in 12..16 -> if (isBengali) "শুভ দুপুর" else "Good Afternoon"
        in 17..21 -> if (isBengali) "শুভ সন্ধ্যা" else "Good Evening"
        else -> if (isBengali) "শুভ রাত্রি" else "Good Night"
    }

    val normalizedClassId = remember(profile.classId) {
        AcademicClassProvider.normalizeToWbbseClassId(profile.classId)
    }
    val currentCls = remember(normalizedClassId) {
        AcademicClassProvider.getClassById(normalizedClassId)
            ?: AcademicClassProvider.ALL_CLASSES.lastOrNull()
    }
    val shortClassLabel = remember(currentCls, isBengali) {
        val raw = if (isBengali) {
            currentCls?.nameBengali ?: "দশম শ্রেণি"
        } else {
            currentCls?.nameEnglish ?: "Class 10"
        }
        if (isBengali) raw.replace("শ্রেণি", "").trim() else raw
    }

    val firstName = remember(profile.name, isBengali) {
        val trimmed = profile.name.trim()
        val first = trimmed.split("\\s+".toRegex()).firstOrNull().orEmpty()
        first.ifBlank { if (isBengali) "শিক্ষার্থী" else "Student" }
    }

    val streakVal = profile.currentStreak.coerceAtLeast(0)
    val coinVal = profile.coins.coerceAtLeast(0)

    val headerHorizontalBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF1D1B5E),
                Color(0xFF282282),
                Color(0xFF3429A3)
            )
        )
    }
    val headerBottomGlowBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF4F46E5).copy(alpha = 0.22f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerHorizontalBrush)
            .background(headerBottomGlowBrush)
            .testTag("top_header_bar")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Row 1: Brand Title + Glowing Pro Pill + Translucent Coin Pill + Language + Theme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(AppDesign.Spacing.MinTouchTarget)
                            .testTag("header_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = if (isBengali) "মেনু খুলুন" else "Open menu",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }

                    Text(
                        text = "ExamSaathi",
                        style = AppDesign.Text.Title.copy(
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Glowing Golden Pro Pill
                    val proGoldBrush = remember(profile.isPro) {
                        if (profile.isPro) {
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFDE68A), Color(0xFFFACC15), Color(0xFFEAB308))
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = Color(0xFFFACC15),
                                spotColor = Color(0xFFFACC15)
                            )
                            .clip(CircleShape)
                            .background(proGoldBrush)
                            .border(
                                width = 1.dp,
                                color = Color(0xFFFEF08A),
                                shape = CircleShape
                            )
                            .clickable(onClick = onOpenPro)
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                            .testTag("home_pro_badge_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            ProCrownVectorIcon(
                                tint = Color(0xFF451A03),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (profile.isPro) {
                                    if (isBengali) "প্রো ✓" else "PRO ✓"
                                } else {
                                    if (isBengali) "প্রো" else "PRO"
                                },
                                style = AppDesign.Text.CaptionBold.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color(0xFF451A03),
                                maxLines = 1
                            )
                        }
                    }

                    // Translucent Warm Coin Balance Pill
                    Surface(
                        onClick = onOpenWallet,
                        shape = CircleShape,
                        color = Color(0xFF7C5131).copy(alpha = 0.56f),
                        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.58f)),
                        modifier = Modifier.testTag("wallet_header_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFBBF24)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$",
                                    style = AppDesign.Text.CaptionBold.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color(0xFF5C2D0C),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = formatCompactCoins(coinVal, isBengali),
                                style = AppDesign.Text.CaptionBold.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFFDE68A),
                                maxLines = 1
                            )
                        }
                    }

                    // Crisp Borderless Language Toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleLanguage)
                            .padding(horizontal = 5.dp, vertical = 8.dp)
                            .testTag("home_lang_toggle_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isBengali) "EN" else "বাং",
                            style = AppDesign.Text.CaptionBold.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    // Crisp Outlined Theme Toggle
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("home_theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isBengali) "থিম পরিবর্তন" else "Toggle theme",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Full-width subtle hairline divider
            HorizontalDivider(
                thickness = 0.8.dp,
                color = Color.White.copy(alpha = 0.14f)
            )

            // Row 2: Rounded-Square Avatar + Greeting + Class Dropdown Pill + Glowing Streak Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenProfile)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    StudentAvatar(
                        profileImageUri = profile.profileImageUri,
                        displayName = profile.name,
                        googlePhotoUrl = googlePhotoUrl,
                        size = 42.dp,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = "$greeting,",
                            style = AppDesign.Text.Caption.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFFC7D2FE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = firstName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                lineHeight = 22.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Glassmorphic Class Selector Pill
                    Surface(
                        onClick = onSwitchClassClick,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                        modifier = Modifier.testTag("home_class_switch_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = shortClassLabel,
                                style = AppDesign.Text.CaptionBold.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Glowing Orange-Bordered Streak Pill
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = Color(0xFFF59E0B),
                                spotColor = Color(0xFFF59E0B)
                            )
                            .clip(CircleShape)
                            .background(Color(0xFF9A3412).copy(alpha = 0.45f))
                            .border(
                                width = 1.2.dp,
                                color = Color(0xFFF59E0B),
                                shape = CircleShape
                            )
                            .clickable(onClick = onOpenBadges)
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                            .testTag("home_streak_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isBengali) "${streakVal.toBengaliDigits()} দিন" else "${streakVal}d",
                                style = AppDesign.Text.CaptionBold.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProCrownVectorIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val crownPath = Path().apply {
            moveTo(w * 0.12f, h * 0.76f)
            lineTo(w * 0.06f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.94f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.76f)
            close()
        }
        drawPath(path = crownPath, color = tint)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.82f),
            size = Size(w * 0.76f, h * 0.12f)
        )
    }
}

@Composable
private fun StudyFocusCard(
    completedMinutes: Int,
    targetMinutes: Int,
    focusTitle: String,
    hasRecent: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    onProgressClick: () -> Unit,
    onResumeClick: () -> Unit
) {
    val safeTarget = targetMinutes.coerceAtLeast(1)
    val rawFraction = (completedMinutes.toFloat() / safeTarget).coerceIn(0f, 1f)
    val visualFraction = if (rawFraction <= 0f) 0.14f else rawFraction.coerceAtLeast(0.14f)
    val animatedArc by animateFloatAsState(
        targetValue = visualFraction,
        animationSpec = tween(durationMillis = 420),
        label = "home_daily_goal_progress"
    )
    val percentInt = (rawFraction * 100).toInt().coerceIn(0, 100)
    val colorScheme = MaterialTheme.colorScheme

    val cardBg = if (isDark) colorScheme.surfaceContainerLow else Color.White
    val ringTrack = if (isDark) colorScheme.primary.copy(alpha = 0.20f) else Color(0xFFE0E7FF)
    val ringColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val ringTextColor = if (isDark) colorScheme.onSurface else Color(0xFF312E81)
    val pillBg = if (isDark) colorScheme.primary.copy(alpha = 0.18f) else Color(0xFFEEF2FF)
    val pillText = if (isDark) Color(0xFFC7D2FE) else Color(0xFF4338CA)
    val ctaBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF3B43E6), Color(0xFF6D28D9))
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) colorScheme.outlineVariant.copy(alpha = 0.45f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 2.dp else 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_exam_readiness_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Circular Goal Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onProgressClick)
            ) {
                CircularProgressIndicator(
                    progress = { animatedArc },
                    strokeWidth = 4.5.dp,
                    color = ringColor,
                    trackColor = ringTrack,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "${completedMinutes.toLocaleNumber(isBengali)}/${targetMinutes.toLocaleNumber(isBengali)}",
                    style = AppDesign.Text.CaptionBold.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ringTextColor,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Middle Lavender Goal Tag + Subject Name & Inline Progress
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onProgressClick)
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = pillBg
                ) {
                    Text(
                        text = if (hasRecent) {
                            if (isBengali) "পড়া চালিয়ে যাও • দৈনিক লক্ষ্য" else "Continue • Daily Goal"
                        } else {
                            if (isBengali) "আজকের লক্ষ্য • দৈনিক পড়া" else "Today's Goal • Daily Study"
                        },
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = pillText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = focusTitle,
                        style = AppDesign.Text.Title.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 20.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "• ${percentInt.toLocaleNumber(isBengali)}% ${if (isBengali) "অগ্রগতি" else "done"}",
                        style = AppDesign.Text.Caption.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Vibrant Royal Indigo-Violet Gradient Pill CTA
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF5B21B6),
                        spotColor = Color(0xFF5B21B6)
                    )
                    .clip(CircleShape)
                    .background(ctaBrush)
                    .clickable(onClick = onResumeClick)
                    .height(40.dp)
                    .padding(horizontal = 14.dp)
                    .testTag("home_continue_learning_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (isBengali) "শুরু করো" else "Start",
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private data class HomeQuickShortcutItem(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val icon: ImageVector,
    val lightBg: Color,
    val lightTint: Color,
    val darkBg: Color,
    val darkTint: Color,
    val onClick: () -> Unit
)

@Composable
private fun HomeQuickActionsRow(
    isBengali: Boolean,
    isDark: Boolean,
    onLiveClassClick: () -> Unit,
    onQuizClick: () -> Unit,
    onMockTestClick: () -> Unit,
    onQuestionBankClick: () -> Unit,
    onRoutineClick: () -> Unit
) {
    val items = listOf(
        HomeQuickShortcutItem(
            id = "live_class",
            labelBn = "লাইভ ক্লাস",
            labelEn = "Live Class",
            icon = Icons.Outlined.Videocam,
            lightBg = Color(0xFFFEE2E2),
            lightTint = Color(0xFFDC2626),
            darkBg = Color(0xFFEF4444).copy(alpha = 0.18f),
            darkTint = Color(0xFFFCA5A5),
            onClick = onLiveClassClick
        ),
        HomeQuickShortcutItem(
            id = "quiz",
            labelBn = "কুইজ",
            labelEn = "Quiz",
            icon = Icons.Outlined.HelpOutline,
            lightBg = Color(0xFFDBEAFE),
            lightTint = Color(0xFF2563EB),
            darkBg = Color(0xFF3B82F6).copy(alpha = 0.18f),
            darkTint = Color(0xFF93C5FD),
            onClick = onQuizClick
        ),
        HomeQuickShortcutItem(
            id = "mock_test",
            labelBn = "মক টেস্ট",
            labelEn = "Mock Test",
            icon = Icons.Outlined.Description,
            lightBg = Color(0xFFFEF3C7),
            lightTint = Color(0xFFB45309),
            darkBg = Color(0xFFF59E0B).copy(alpha = 0.18f),
            darkTint = Color(0xFFFCD34D),
            onClick = onMockTestClick
        ),
        HomeQuickShortcutItem(
            id = "question_bank",
            labelBn = "প্রশ্নব্যাংক",
            labelEn = "PYQ Bank",
            icon = Icons.Outlined.Book,
            lightBg = Color(0xFFCCFBF1),
            lightTint = Color(0xFF0F766E),
            darkBg = Color(0xFF14B8A6).copy(alpha = 0.18f),
            darkTint = Color(0xFF5EEAD4),
            onClick = onQuestionBankClick
        ),
        HomeQuickShortcutItem(
            id = "routine",
            labelBn = "রুটিন",
            labelEn = "Routine",
            icon = Icons.Outlined.CalendarToday,
            lightBg = Color(0xFFF3E8FF),
            lightTint = Color(0xFF7E22CE),
            darkBg = Color(0xFFA855F7).copy(alpha = 0.18f),
            darkTint = Color(0xFFD8B4FE),
            onClick = onRoutineClick
        )
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_quick_actions_row"),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top
    ) {
        items.forEach { item ->
            val circleBg = if (isDark) item.darkBg else item.lightBg
            val iconTint = if (isDark) item.darkTint else item.lightTint
            val label = if (isBengali) item.labelBn else item.labelEn

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = item.onClick)
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .testTag("home_quick_action_${item.id}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(circleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = label,
                    style = AppDesign.Text.CaptionBold.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

internal data class SubjectStyleAccent(
    val icon: ImageVector,
    val tint: Color,
    val secondaryTint: Color,
    @DrawableRes val illustrationRes: Int
)

@Composable
internal fun subjectAccentFor(subject: SubjectItem, index: Int): SubjectStyleAccent {
    val key = "${subject.id} ${subject.code.id} ${subject.name}".lowercase(Locale.US)
    return when {
        // Health & Physical Education (Class 5)
        key.contains("health") || key.contains("স্বাস্থ্য") || key.contains("শারীরশিক্ষা") ->
            SubjectStyleAccent(
                Icons.Filled.Favorite,
                Color(0xFFE11D48),
                Color(0xFFFB7185),
                R.drawable.img_subject_biology
            )
        // Check Geography BEFORE Physical Science ("geography" contains "phy")
        key.contains("geo") || key.contains("ভূগোল") || key.contains("ভুগোল") ->
            SubjectStyleAccent(
                Icons.Filled.Public,
                Color(0xFF0284C7),
                Color(0xFF38BDF8),
                R.drawable.img_subject_geography
            )
        // Environmental Science
        key.contains("env") || key.contains("পরিবেশ") ->
            SubjectStyleAccent(
                Icons.Filled.Park,
                Color(0xFF16A34A),
                Color(0xFF4ADE80),
                R.drawable.img_subject_biology
            )
        // Check Life Science / Biology BEFORE generic Science
        key.contains("life") || key.contains("bio") || key.contains("জীবন") || key.contains("জীববিদ্যা") ->
            SubjectStyleAccent(
                Icons.Filled.Spa,
                Color(0xFF16A34A),
                Color(0xFF34D399),
                R.drawable.img_subject_biology
            )
        key.contains("chem") || key.contains("রসায়ন") ->
            SubjectStyleAccent(
                Icons.Filled.Science,
                Color(0xFF0D9488),
                Color(0xFF2DD4BF),
                R.drawable.img_subject_physics
            )
        key.contains("physics") || key.contains("physical") || key.contains("phy_") ||
            key.contains("ভৌত") || key.contains("পদার্থ") || key.contains("science") || key.contains("বিজ্ঞান") ->
            SubjectStyleAccent(
                Icons.Filled.Science,
                Color(0xFF0D9488),
                Color(0xFF2DD4BF),
                R.drawable.img_subject_physics
            )
        key.contains("math") || key.contains("গণিত") ->
            SubjectStyleAccent(
                Icons.Filled.Calculate,
                Color(0xFF5B21B6),
                Color(0xFF7C3AED),
                R.drawable.img_subject_math
            )
        key.contains("hist") || key.contains("ইতিহাস") ->
            SubjectStyleAccent(
                Icons.Filled.AccountBalance,
                Color(0xFFE58E00),
                Color(0xFFF59E0B),
                R.drawable.img_subject_history
            )
        key.contains("rapid") || key.contains("সহায়ক") || key.contains("সহায়ক") || key.contains("দ্রুত") ||
            key.contains("supplementary") || key.contains("koni") || key.contains("কোনি") ||
            key.contains("মাকু") || key.contains("শঙ্কু") ->
            SubjectStyleAccent(
                Icons.Filled.AutoStories,
                Color(0xFF9333EA),
                Color(0xFFC084FC),
                R.drawable.img_subject_books
            )
        (key.contains("ব্যাকরণ") || key.contains("grammar")) &&
            (key.contains("beng") || key.contains("bangla") || key.contains("বাংলা")) ->
            SubjectStyleAccent(
                Icons.Filled.EditNote,
                Color(0xFF7C3AED),
                Color(0xFFA855F7),
                R.drawable.img_subject_grammar
            )
        (key.contains("ব্যাকরণ") || key.contains("grammar")) ->
            SubjectStyleAccent(
                Icons.Filled.EditNote,
                Color(0xFF6D28D9),
                Color(0xFF8B5CF6),
                R.drawable.img_subject_grammar
            )
        key.contains("beng") || key.contains("bangla") || key.contains("বাংলা") ->
            SubjectStyleAccent(
                Icons.AutoMirrored.Filled.MenuBook,
                Color(0xFF4F46E5),
                Color(0xFF818CF8),
                R.drawable.img_subject_bengali
            )
        key.contains("eng") || key.contains("ইংরেজি") ->
            SubjectStyleAccent(
                Icons.Filled.Translate,
                Color(0xFF2563EB),
                Color(0xFF38BDF8),
                R.drawable.img_subject_english
            )
        key.contains("sanskrit") || key.contains("সংস্কৃত") || key.contains("hindi") || key.contains("হিন্দি") ->
            SubjectStyleAccent(
                Icons.Filled.Translate,
                Color(0xFFC2410C),
                Color(0xFFF97316),
                R.drawable.img_subject_bengali
            )
        else -> {
            val fallbacks = listOf(
                SubjectStyleAccent(Icons.AutoMirrored.Filled.MenuBook, Color(0xFF6D28D9), Color(0xFF8B5CF6), R.drawable.img_subject_books),
                SubjectStyleAccent(Icons.Filled.Science, Color(0xFF0D9488), Color(0xFF2DD4BF), R.drawable.img_subject_physics),
                SubjectStyleAccent(Icons.Filled.Calculate, Color(0xFF5B21B6), Color(0xFF7C3AED), R.drawable.img_subject_math),
                SubjectStyleAccent(Icons.Filled.Translate, Color(0xFF2563EB), Color(0xFF38BDF8), R.drawable.img_subject_english)
            )
            fallbacks[index % fallbacks.size]
        }
    }
}

private sealed interface HomeSubjectGridCell {
    data class SubjectCell(val subject: SubjectItem, val index: Int) : HomeSubjectGridCell
    data class SeeAllCell(val totalCount: Int) : HomeSubjectGridCell
}

@Composable
private fun HomeSubjectsGridSection(
    subjects: List<SubjectItem>,
    isBengali: Boolean,
    onSeeAllClick: () -> Unit,
    onSubjectClick: (SubjectItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppSectionTitle(
                    title = if (isBengali) "আমার বিষয়সমূহ" else "My Subjects"
                )
                if (subjects.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = if (isBengali) "${subjects.size.toBengaliDigits()}টি" else "${subjects.size}",
                            style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            TextButton(
                onClick = onSeeAllClick,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier
                    .heightIn(min = AppDesign.Spacing.MinTouchTarget)
                    .testTag("see_all_subjects_link")
            ) {
                Text(
                    text = if (isBengali) "সব দেখুন" else "See All",
                    style = AppDesign.Text.CaptionBold.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        if (subjects.isEmpty()) {
            AppCard(onClick = onSeeAllClick) {
                Text(
                    text = if (isBengali) "বিষয় তালিকা দেখতে এখানে ট্যাপ করুন" else "Tap to browse subjects",
                    style = AppDesign.Text.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val cells: List<HomeSubjectGridCell> = remember(subjects) {
                if (subjects.size > 8) {
                    subjects.take(8).mapIndexed { idx, sub -> HomeSubjectGridCell.SubjectCell(sub, idx) } +
                        HomeSubjectGridCell.SeeAllCell(subjects.size)
                } else {
                    subjects.mapIndexed { idx, sub -> HomeSubjectGridCell.SubjectCell(sub, idx) }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cells.chunked(3).forEach { rowCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowCells.forEach { cell ->
                            when (cell) {
                                is HomeSubjectGridCell.SubjectCell -> {
                                    PremiumSubjectCard(
                                        subject = cell.subject,
                                        accent = subjectAccentFor(cell.subject, cell.index),
                                        isBengali = isBengali,
                                        onClick = { onSubjectClick(cell.subject) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(172.dp)
                                    )
                                }
                                is HomeSubjectGridCell.SeeAllCell -> {
                                    MoreSubjectsGridCard(
                                        totalSubjectsCount = cell.totalCount,
                                        isBengali = isBengali,
                                        onClick = onSeeAllClick,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(172.dp)
                                    )
                                }
                            }
                        }
                        repeat(3 - rowCells.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PremiumSubjectCard(
    subject: SubjectItem,
    accent: SubjectStyleAccent,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "subject_card_press_${subject.id}"
    )

    val progress = if (subject.totalChapters > 0) {
        (subject.completedChapters.toFloat() / subject.totalChapters).coerceIn(0f, 1f)
    } else {
        (subject.masteryPercentage.coerceIn(0, 100) / 100f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 450),
        label = "subject_card_progress_${subject.id}"
    )
    val percentInt = (progress * 100f).toInt().coerceIn(0, 100)
    val isMastered = percentInt >= 100
    val hasStarted = percentInt > 0

    val subjectTitle = subject.getTitle(isBengali)
    val textbookLabel = remember(subject.textbookName, subjectTitle, isBengali) {
        val raw = subject.textbookName.trim()
        when {
            raw.isNotBlank() && !raw.equals(subjectTitle, ignoreCase = true) -> raw
            else -> if (isBengali) "পাঠ্যবই" else "Textbook"
        }
    }

    val totalText = subject.totalChapters.coerceAtLeast(0).toLocaleNumber(isBengali)
    val activeAccent = if (isMastered) AppDesign.Colors.CompletedGreen else accent.tint
    val cardShape = RoundedCornerShape(15.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = cardShape,
        color = colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 2.5.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("subject_card_${subject.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Full-Bleed Subject Illustration + Floating Chapter Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .background(activeAccent.copy(alpha = 0.10f))
            ) {
                Image(
                    painter = painterResource(id = accent.illustrationRes),
                    contentDescription = subjectTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Frosted Chapter Pill (Top-Right)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        if (isMastered) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = AppDesign.Colors.CompletedGreen,
                                modifier = Modifier.size(10.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(activeAccent)
                            )
                        }
                        Text(
                            text = if (isBengali) "$totalText অধ্যায়" else "$totalText Ch",
                            style = AppDesign.Text.CaptionBold.copy(
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp
                            ),
                            color = activeAccent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Subtle bottom progress hairline if user has started this subject
                if (hasStarted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.Black.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceAtLeast(0.06f))
                                .fillMaxHeight()
                                .background(activeAccent)
                        )
                    }
                }
            }

            // 2. Clean White/Surface Text Section (Title + Textbook Subtitle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = subjectTitle,
                    style = AppDesign.Text.BodyBold.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 16.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = textbookLabel,
                    style = AppDesign.Text.Caption.copy(
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    ),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Bottom Full-Bleed Solid Colored CTA Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(activeAccent)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isBengali) "পড়া শুরু করুন" else "Start",
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreSubjectsGridCard(
    totalSubjectsCount: Int,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val colorScheme = MaterialTheme.colorScheme
    val ctaNavy = Color(0xFF1E40AF)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 2.5.dp,
        modifier = modifier.testTag("more_subjects_grid_card")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .background(ctaNavy.copy(alpha = 0.08f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_subject_books),
                    contentDescription = if (isBengali) "অন্যান্য বিষয়" else "More Subjects",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(ctaNavy)
                        )
                        Text(
                            text = if (isBengali) "${totalSubjectsCount.toBengaliDigits()}টি বিষয়" else "$totalSubjectsCount Sub",
                            style = AppDesign.Text.CaptionBold.copy(
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp
                            ),
                            color = ctaNavy,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isBengali) "অন্যান্য বিষয়" else "More Subjects",
                    style = AppDesign.Text.BodyBold.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 16.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = if (isBengali) "সমস্ত পাঠ্যক্রম" else "Full syllabus",
                    style = AppDesign.Text.Caption.copy(
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    ),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(ctaNavy)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isBengali) "সব দেখুন" else "See All",
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyQuizSpotlightCard(
    isBengali: Boolean,
    onPlayQuiz: () -> Unit
) {
    Card(
        onClick = onPlayQuiz,
        shape = AppDesign.Radius.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("start_daily_assessment_btn")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isBengali) "দৈনিক কুইজ চ্যালেঞ্জ" else "Daily Quiz Challenge",
                    style = AppDesign.Text.BodyBold.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBengali) "১০টি প্রশ্নে অংশ নিয়ে ৫০ XP জিতো" else "Answer 10 questions & win 50 XP",
                    style = AppDesign.Text.Caption.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onPlayQuiz,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = if (isBengali) "খেলো" else "Play",
                    style = AppDesign.Text.CaptionBold.copy(fontSize = 13.5.sp),
                    maxLines = 1
                )
            }
        }
    }
}

private data class StudyToolItem(
    val labelBn: String,
    val labelEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val tint: Color,
    val secondaryTint: Color,
    val illustrationRes: Int,
    val screen: AppScreen,
    val badgeBn: String,
    val badgeEn: String,
    val ctaBn: String = "শুরু করুন",
    val ctaEn: String = "Open"
)

@Composable
private fun CategorizedStudyToolsSection(
    isBengali: Boolean,
    onNavigate: (AppScreen) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var selectedCategory by remember { mutableIntStateOf(0) }

    val categories = remember(isBengali) {
        if (isBengali) {
            listOf(
                Pair("পড়াশোনা", Icons.AutoMirrored.Filled.MenuBook),
                Pair("প্রস্তুতি", Icons.Filled.Quiz),
                Pair("সহপাঠী", Icons.Filled.Group)
            )
        } else {
            listOf(
                Pair("Study", Icons.AutoMirrored.Filled.MenuBook),
                Pair("Practice", Icons.Filled.Quiz),
                Pair("Community", Icons.Filled.Group)
            )
        }
    }

    val studyTools = remember {
        listOf(
            StudyToolItem(
                labelBn = "পাঠ্যবই", labelEn = "Textbooks",
                subtitleBn = "বোর্ড বই ও সূচি", subtitleEn = "Board books & syllabus",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                tint = Color(0xFF4F46E5), secondaryTint = Color(0xFF818CF8),
                illustrationRes = R.drawable.img_subject_books,
                screen = AppScreen.TEXTBOOKS,
                badgeBn = "বোর্ড বই", badgeEn = "Books",
                ctaBn = "পড়া শুরু করুন", ctaEn = "Read"
            ),
            StudyToolItem(
                labelBn = "বিগত প্রশ্ন", labelEn = "PYQ Papers",
                subtitleBn = "পূর্বের পরীক্ষার প্রশ্ন", subtitleEn = "Past exam papers",
                icon = Icons.Filled.Assignment,
                tint = Color(0xFF2563EB), secondaryTint = Color(0xFF38BDF8),
                illustrationRes = R.drawable.img_tool_exam,
                screen = AppScreen.ORIGINAL_PYQ_PDF_DOWNLOAD,
                badgeBn = "প্রশ্নপত্র", badgeEn = "Papers",
                ctaBn = "দেখুন", ctaEn = "View"
            ),
            StudyToolItem(
                labelBn = "প্রশ্নোত্তর", labelEn = "PYQ Solutions",
                subtitleBn = "ব্যাখ্যাসহ সমাধান", subtitleEn = "Solved with steps",
                icon = Icons.Filled.CheckCircle,
                tint = Color(0xFF15803D), secondaryTint = Color(0xFF22C55E),
                illustrationRes = R.drawable.img_tool_doubt,
                screen = AppScreen.PYQ_PDF_DOWNLOAD,
                badgeBn = "সমাধান", badgeEn = "Solved",
                ctaBn = "পড়া শুরু করুন", ctaEn = "Explore"
            ),
            StudyToolItem(
                labelBn = "ফ্ল্যাশকার্ড", labelEn = "Flashcards",
                subtitleBn = "দ্রুত রিভিশন", subtitleEn = "Quick active recall",
                icon = Icons.Filled.Style,
                tint = Color(0xFF7E22CE), secondaryTint = Color(0xFFC084FC),
                illustrationRes = R.drawable.img_tool_flashcards,
                screen = AppScreen.FLASHCARDS,
                badgeBn = "রিভিশন", badgeEn = "Recall",
                ctaBn = "অনুশীলন", ctaEn = "Practice"
            ),
            StudyToolItem(
                labelBn = "অধ্যায় নোট", labelEn = "PDF Notes",
                subtitleBn = "সংক্ষিপ্ত পাঠ্যনোট", subtitleEn = "Chapter study notes",
                icon = Icons.Filled.NoteAlt,
                tint = Color(0xFFD97706), secondaryTint = Color(0xFFFBBF24),
                illustrationRes = R.drawable.img_subject_grammar,
                screen = AppScreen.PDF_NOTES,
                badgeBn = "নোটস", badgeEn = "Notes",
                ctaBn = "পড়ুন", ctaEn = "Open"
            ),
            StudyToolItem(
                labelBn = "ম্যাপ ও ফর্মুলা", labelEn = "Maps & Formulas",
                subtitleBn = "ম্যাপ পয়েন্টিং ও সূত্র ভল্ট", subtitleEn = "Map pointing & cheat sheets",
                icon = Icons.Filled.Public,
                tint = Color(0xFF0284C7), secondaryTint = Color(0xFF38BDF8),
                illustrationRes = R.drawable.img_subject_geography,
                screen = AppScreen.MAP_FORMULA_VAULT,
                badgeBn = "১০ নম্বর", badgeEn = "Board",
                ctaBn = "প্র্যাকটিস", ctaEn = "Practice"
            ),
            StudyToolItem(
                labelBn = "রাইটিং AI ল্যাব", labelEn = "Writing AI Lab",
                subtitleBn = "রচনা, প্রতিবেদন ও চিঠি যাচাই", subtitleEn = "AI essay & report grading",
                icon = Icons.Filled.EditNote,
                tint = Color(0xFF0F766E), secondaryTint = Color(0xFF2DD4BF),
                illustrationRes = R.drawable.img_subject_bengali,
                screen = AppScreen.WRITING_LAB,
                badgeBn = "AI পরীক্ষক", badgeEn = "AI Lab",
                ctaBn = "লিখুন", ctaEn = "Write"
            )
        )
    }

    val practiceTools = remember {
        listOf(
            StudyToolItem(
                labelBn = "মক টেস্ট", labelEn = "Mock Tests",
                subtitleBn = "পূর্ণাঙ্গ মডেল পরীক্ষা", subtitleEn = "Timed exam practice",
                icon = Icons.Filled.Quiz,
                tint = Color(0xFF4F46E5), secondaryTint = Color(0xFF818CF8),
                illustrationRes = R.drawable.img_tool_exam,
                screen = AppScreen.MOCK,
                badgeBn = "জনপ্রিয়", badgeEn = "Top",
                ctaBn = "শুরু করুন", ctaEn = "Start"
            ),
            StudyToolItem(
                labelBn = "দুর্বল অধ্যায়", labelEn = "Weak Areas",
                subtitleBn = "ভুল বিশ্লেষণ ও উন্নতি", subtitleEn = "Fix tricky topics",
                icon = Icons.Filled.WarningAmber,
                tint = Color(0xFFDC2626), secondaryTint = Color(0xFFF87171),
                illustrationRes = R.drawable.img_tool_doubt,
                screen = AppScreen.WEAKNESS_INSIGHT,
                badgeBn = "বিশ্লেষণ", badgeEn = "Focus",
                ctaBn = "উন্নতি করুন", ctaEn = "Improve"
            ),
            StudyToolItem(
                labelBn = "প্রস্তুতি পথ", labelEn = "Roadmap",
                subtitleBn = "ধাপে ধাপে লক্ষ্য", subtitleEn = "Guided study path",
                icon = Icons.Filled.Map,
                tint = Color(0xFF2563EB), secondaryTint = Color(0xFF60A5FA),
                illustrationRes = R.drawable.img_subject_geography,
                screen = AppScreen.JOURNEY,
                badgeBn = "পথনকশা", badgeEn = "Path",
                ctaBn = "দেখুন", ctaEn = "View"
            ),
            StudyToolItem(
                labelBn = "দৈনিক রুটিন", labelEn = "Planner",
                subtitleBn = "পড়ার সময়সূচি", subtitleEn = "Daily goal schedule",
                icon = Icons.Filled.CalendarMonth,
                tint = Color(0xFF0D9488), secondaryTint = Color(0xFF2DD4BF),
                illustrationRes = R.drawable.img_tool_planner,
                screen = AppScreen.STUDY_PLANNER,
                badgeBn = "সময়সূচি", badgeEn = "Daily",
                ctaBn = "সাজান", ctaEn = "Plan"
            ),
            StudyToolItem(
                labelBn = "অগ্রগতি", labelEn = "Progress",
                subtitleBn = "ফলাফল ও বিশ্লেষণ", subtitleEn = "Analytics & streaks",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                tint = Color(0xFF15803D), secondaryTint = Color(0xFF4ADE80),
                illustrationRes = R.drawable.img_tool_progress,
                screen = AppScreen.PROGRESS_DASHBOARD,
                badgeBn = "প্রতিবেদন", badgeEn = "Stats",
                ctaBn = "দেখুন", ctaEn = "Check"
            ),
            StudyToolItem(
                labelBn = "শংসাপত্র", labelEn = "Certificates",
                subtitleBn = "অর্জন ও সম্মাননা", subtitleEn = "Earned awards",
                icon = Icons.Filled.WorkspacePremium,
                tint = Color(0xFFD97706), secondaryTint = Color(0xFFFBBF24),
                illustrationRes = R.drawable.img_tool_trophy,
                screen = AppScreen.CERTIFICATE,
                badgeBn = "পুরস্কার", badgeEn = "Awards",
                ctaBn = "দেখুন", ctaEn = "View"
            ),
            StudyToolItem(
                labelBn = "ভুল প্রশ্ন ভল্ট", labelEn = "Mistake Vault",
                subtitleBn = "স্পেসড রিপিটিশন রিভিশন", subtitleEn = "Smart SRS revision",
                icon = Icons.Filled.Psychology,
                tint = Color(0xFF7C3AED), secondaryTint = Color(0xFFA78BFA),
                illustrationRes = R.drawable.img_tool_doubt,
                screen = AppScreen.MISTAKE_VAULT,
                badgeBn = "রিভিশন", badgeEn = "SRS",
                ctaBn = "সংশোধন", ctaEn = "Review"
            ),
            StudyToolItem(
                labelBn = "ফোকাস টাইমার", labelEn = "Focus Room",
                subtitleBn = "পোমোডোরো পড়াশোনা ও XP", subtitleEn = "Pomodoro timer & XP",
                icon = Icons.Filled.Timer,
                tint = Color(0xFF4338CA), secondaryTint = Color(0xFF818CF8),
                illustrationRes = R.drawable.img_tool_planner,
                screen = AppScreen.FOCUS_TIMER,
                badgeBn = "ফোকাস", badgeEn = "25m",
                ctaBn = "শুরু করুন", ctaEn = "Start"
            ),
            StudyToolItem(
                labelBn = "অভিভাবক রিপোর্ট", labelEn = "Parent Report",
                subtitleBn = "সাপ্তাহিক PDF ও শেয়ার", subtitleEn = "Weekly PDF card",
                icon = Icons.Filled.Assessment,
                tint = Color(0xFF059669), secondaryTint = Color(0xFF34D399),
                illustrationRes = R.drawable.img_tool_progress,
                screen = AppScreen.PARENT_REPORT,
                badgeBn = "রিপোর্ট", badgeEn = "PDF",
                ctaBn = "দেখুন", ctaEn = "View"
            )
        )
    }

    val communityTools = remember {
        listOf(
            StudyToolItem(
                labelBn = "সরাসরি কুইজ", labelEn = "Live Quiz",
                subtitleBn = "তাৎক্ষণিক প্রতিযোগিতা", subtitleEn = "Real-time contest",
                icon = Icons.Filled.LiveTv,
                tint = Color(0xFFDC2626), secondaryTint = Color(0xFFFB7185),
                illustrationRes = R.drawable.img_tool_trophy,
                screen = AppScreen.LIVE_QUIZ,
                badgeBn = "সরাসরি", badgeEn = "Live",
                ctaBn = "অংশ নিন", ctaEn = "Join"
            ),
            StudyToolItem(
                labelBn = "রাজ্য মক টেস্ট", labelEn = "Live Mock",
                subtitleBn = "সবার সাথে পরীক্ষা", subtitleEn = "Statewide mock test",
                icon = Icons.Filled.Timer,
                tint = Color(0xFF4F46E5), secondaryTint = Color(0xFF818CF8),
                illustrationRes = R.drawable.img_tool_exam,
                screen = AppScreen.LIVE_MOCK_TEST,
                badgeBn = "সময়বদ্ধ", badgeEn = "Timed",
                ctaBn = "শুরু করুন", ctaEn = "Start"
            ),
            StudyToolItem(
                labelBn = "কুইজ লড়াই", labelEn = "Battle Quiz",
                subtitleBn = "বন্ধুদের সাথে চ্যালেঞ্জ", subtitleEn = "1v1 quiz duel",
                icon = Icons.Filled.SportsEsports,
                tint = Color(0xFF7E22CE), secondaryTint = Color(0xFFD946EF),
                illustrationRes = R.drawable.img_tool_battle,
                screen = AppScreen.MULTIPLAYER_BATTLE,
                badgeBn = "দ্বৈরথ", badgeEn = "1v1",
                ctaBn = "খেলুন", ctaEn = "Play"
            ),
            StudyToolItem(
                labelBn = "প্রশ্ন সমাধান", labelEn = "Doubt AI",
                subtitleBn = "তাৎক্ষণিক উত্তর সহায়তা", subtitleEn = "Instant Q&A help",
                icon = Icons.Filled.HelpOutline,
                tint = Color(0xFF2563EB), secondaryTint = Color(0xFF38BDF8),
                illustrationRes = R.drawable.img_tool_doubt,
                screen = AppScreen.DOUBT_SOLVER,
                badgeBn = "সহায়ক", badgeEn = "AI",
                ctaBn = "জিজ্ঞাসা", ctaEn = "Ask"
            ),
            StudyToolItem(
                labelBn = "পড়ার দল", labelEn = "Study Squad",
                subtitleBn = "একসাথে পড়াশোনা", subtitleEn = "Learn with peers",
                icon = Icons.Filled.Group,
                tint = Color(0xFF0D9488), secondaryTint = Color(0xFF2DD4BF),
                illustrationRes = R.drawable.img_tool_group,
                screen = AppScreen.STUDY_SQUADS,
                badgeBn = "দলগত", badgeEn = "Squad",
                ctaBn = "যুক্ত হোন", ctaEn = "Join"
            ),
            StudyToolItem(
                labelBn = "অডিও পাঠ", labelEn = "Podcasts",
                subtitleBn = "শুনে শুনে রিভিশন", subtitleEn = "Audio revision lessons",
                icon = Icons.Filled.Podcasts,
                tint = Color(0xFFD97706), secondaryTint = Color(0xFFFBBF24),
                illustrationRes = R.drawable.img_tool_podcast,
                screen = AppScreen.AUDIO_PODCASTS,
                badgeBn = "অডিও", badgeEn = "Audio",
                ctaBn = "শুনুন", ctaEn = "Listen"
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AppSectionTitle(
                title = if (isBengali) "পড়াশোনার সরঞ্জাম" else "Study Tools"
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            ) {
                Text(
                    text = if (isBengali) "স্মার্ট কেন্দ্র" else "Smart Hub",
                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        // Recessed Segmented Category Switcher
        Surface(
            shape = RoundedCornerShape(15.dp),
            color = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AppDesign.Colors.cardBorder()),
            shadowElevation = if (isDark) 0.dp else 1.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.forEachIndexed { idx, (label, tabIcon) ->
                    val selected = selectedCategory == idx
                    Surface(
                        onClick = { selectedCategory = idx },
                        shape = RoundedCornerShape(11.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .then(
                                if (selected) {
                                    Modifier.background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                Color(0xFF6D28D9)
                                            )
                                        )
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("home_tools_tab_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tabIcon,
                                contentDescription = null,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = label,
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 13.sp),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Smoothly Animated 3-Column Illustrated Study Tool Grid (matches Subject Cards)
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = {
                fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(140))
            },
            label = "study_tools_category_transition"
        ) { categoryIdx ->
            val activeTools = when (categoryIdx) {
                1 -> practiceTools
                2 -> communityTools
                else -> studyTools
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                activeTools.chunked(3).forEach { rowTools ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTools.forEach { tool ->
                            PremiumStudyToolCard(
                                tool = tool,
                                isBengali = isBengali,
                                isDark = isDark,
                                onClick = { onNavigate(tool.screen) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(172.dp)
                            )
                        }
                        repeat(3 - rowTools.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumStudyToolCard(
    tool: StudyToolItem,
    isBengali: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tool_card_press_${tool.screen.name}"
    )

    val label = if (isBengali) tool.labelBn else tool.labelEn
    val subtitle = if (isBengali) tool.subtitleBn else tool.subtitleEn
    val badge = if (isBengali) tool.badgeBn else tool.badgeEn
    val ctaText = if (isBengali) tool.ctaBn else tool.ctaEn
    val cardShape = RoundedCornerShape(15.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = cardShape,
        color = colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 2.5.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("feature_card_${tool.screen.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Full-Bleed Editorial Tool Illustration + Floating Frosted Badge Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .background(tool.tint.copy(alpha = 0.10f))
            ) {
                Image(
                    painter = painterResource(id = tool.illustrationRes),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(tool.tint)
                        )
                        Text(
                            text = badge,
                            style = AppDesign.Text.CaptionBold.copy(
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp
                            ),
                            color = tool.tint,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // 2. Clean White/Surface Title & Subtitle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    style = AppDesign.Text.BodyBold.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 16.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = AppDesign.Text.Caption.copy(
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    ),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Bottom Full-Bleed Solid Colored CTA Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(tool.tint)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = ctaText,
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeMockTestsCarousel(
    subjects: List<SubjectItem>,
    isBengali: Boolean,
    onStartAssessment: (AssessmentMode, String?, String?) -> Unit,
    onOpenSubject: (SubjectItem) -> Unit,
    onSeeAllMocks: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDesign.Spacing.ScreenHorizontal),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                AppSectionTitle(
                    title = if (isBengali) "মক টেস্ট ও অনুশীলন" else "Mock Tests & Practice"
                )
                if (subjects.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = if (isBengali) "${subjects.size.toBengaliDigits()}টি" else "${subjects.size}",
                            style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            TextButton(
                onClick = onSeeAllMocks,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.heightIn(min = AppDesign.Spacing.MinTouchTarget)
            ) {
                Text(
                    text = if (isBengali) "সব দেখুন" else "See All",
                    style = AppDesign.Text.CaptionBold.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = AppDesign.Spacing.ScreenHorizontal)
        ) {
            itemsIndexed(subjects, key = { _, item -> "mock_${item.id}" }) { index, subject ->
                val accent = subjectAccentFor(subject, index)
                val totalSets = subject.totalChapters.coerceAtLeast(0)
                val completedSets = subject.completedChapters.coerceIn(0, totalSets)
                val progress = if (totalSets > 0) {
                    (completedSets.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f)
                } else {
                    (subject.masteryPercentage.coerceIn(0, 100) / 100f)
                }
                val percentInt = (progress * 100f).toInt().coerceIn(0, 100)
                val isMastered = percentInt >= 100
                val activeAccent = if (isMastered) AppDesign.Colors.CompletedGreen else accent.tint

                HomeMockTestEditorialCard(
                    subject = subject,
                    accent = accent,
                    activeAccent = activeAccent,
                    totalSets = totalSets,
                    completedSets = completedSets,
                    progress = progress,
                    percentInt = percentInt,
                    isBengali = isBengali,
                    isDark = isDark,
                    onOpenSubject = { onOpenSubject(subject) },
                    onStartMock = { onStartAssessment(AssessmentMode.MOCK_TEST, subject.id, null) }
                )
            }
        }
    }
}

@Composable
private fun HomeMockTestEditorialCard(
    subject: SubjectItem,
    accent: SubjectStyleAccent,
    activeAccent: Color,
    totalSets: Int,
    completedSets: Int,
    progress: Float,
    percentInt: Int,
    isBengali: Boolean,
    isDark: Boolean,
    onOpenSubject: () -> Unit,
    onStartMock: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mock_card_press_${subject.id}"
    )

    val title = subject.getTitle(isBengali)
    val cardShape = RoundedCornerShape(15.dp)

    Surface(
        onClick = onStartMock,
        interactionSource = interactionSource,
        shape = cardShape,
        color = colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
        ),
        shadowElevation = if (isDark) 0.dp else 2.5.dp,
        modifier = Modifier
            .width(164.dp)
            .height(178.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("home_mock_card_${subject.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Full-Bleed Subject Illustration + Floating Set Pill + Real Progress Hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .background(activeAccent.copy(alpha = 0.10f))
            ) {
                Image(
                    painter = painterResource(id = accent.illustrationRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Frosted Set Count Pill (Top-Right)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(activeAccent)
                        )
                        Text(
                            text = if (isBengali) "${totalSets.toBengaliDigits()} সেট" else "$totalSets Sets",
                            style = AppDesign.Text.CaptionBold.copy(
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp
                            ),
                            color = activeAccent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Bottom Progress Track Hairline
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Color.Black.copy(alpha = 0.16f))
                ) {
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceAtLeast(0.06f))
                                .fillMaxHeight()
                                .background(activeAccent)
                        )
                    }
                }
            }

            // 2. Clean Middle Content (Subject Title + Real Completion Status)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = AppDesign.Text.BodyBold.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 16.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBengali) {
                            "সম্পন্ন: ${completedSets.toBengaliDigits()}/${totalSets.toBengaliDigits()}"
                        } else {
                            "Done: $completedSets/$totalSets"
                        },
                        style = AppDesign.Text.Caption.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${percentInt.toLocaleNumber(isBengali)}%",
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp
                        ),
                        color = activeAccent,
                        maxLines = 1
                    )
                }
            }

            // 3. Bottom Full-Bleed Solid Colored Mock Action Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(activeAccent)
                    .clickable(onClick = onStartMock)
                    .padding(horizontal = 8.dp)
                    .testTag("home_mock_start_${subject.id}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isBengali) "মক শুরু করুন" else "Start Mock",
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLeaderboardBanner(
    rank: Int,
    isBengali: Boolean,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val colorScheme = MaterialTheme.colorScheme
    val amberAccent = Color(0xFFD97706)
    val bannerShape = RoundedCornerShape(16.dp)

    Surface(
        onClick = onClick,
        shape = bannerShape,
        color = colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) amberAccent.copy(alpha = 0.35f) else amberAccent.copy(alpha = 0.24f)
        ),
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_leaderboard_spotlight_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            amberAccent.copy(alpha = if (isDark) 0.14f else 0.08f),
                            colorScheme.primary.copy(alpha = if (isDark) 0.10f else 0.04f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Editorial Trophy Illustration Thumbnail
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, amberAccent.copy(alpha = 0.35f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.size(54.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tool_trophy),
                        contentDescription = if (isBengali) "মেধা তালিকা" else "Leaderboard",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isBengali) "মেধা তালিকা" else "Leaderboard",
                            style = AppDesign.Text.BodyBold.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = amberAccent.copy(alpha = if (isDark) 0.24f else 0.14f)
                        ) {
                            Text(
                                text = if (rank > 0) {
                                    if (isBengali) "স্থান #${rank.toBengaliDigits()}" else "Rank #$rank"
                                } else {
                                    if (isBengali) "রাজ্য তালিকা" else "Statewide"
                                },
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 10.sp),
                                color = if (isDark) Color(0xFFFBBF24) else amberAccent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Text(
                        text = if (rank > 0) {
                            if (isBengali) "তুমি এখন ${rank.toBengaliDigits()} নম্বরে আছো • এগিয়ে যাও"
                            else "Currently ranked #$rank • Keep climbing"
                        } else {
                            if (isBengali) "শীর্ষ শিক্ষার্থীদের তালিকায় নিজের স্থান দেখুন"
                            else "See where you stand among top learners"
                        },
                        style = AppDesign.Text.Caption.copy(fontSize = 11.5.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Compact Indigo Action Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorScheme.primary,
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isBengali) "দেখুন" else "View",
                            style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClassSwitchDialog(
    profile: StudentProfile,
    isBengali: Boolean,
    isUnder13: Boolean = false,
    onDismiss: () -> Unit,
    onSwitchClass: (String, String) -> Unit
) {
    val activeClassId = remember(profile.classId, isUnder13) {
        AcademicClassProvider.normalizeClassIdForAgeBand(profile.classId, isUnder13)
    }
    val allowedClasses = remember(isUnder13) {
        AcademicClassProvider.getClassesForAgeBand(isUnder13)
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val primaryColor = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                .testTag("home_class_switch_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sleek SaaS Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor.copy(alpha = 0.11f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isBengali) "তোমার শ্রেণি নির্বাচন করো" else "Select Your Class",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isUnder13) {
                            if (isBengali) "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ • ৫ম – ৭ম শ্রেণি"
                            else "WBBSE Board • Classes 5 to 7"
                        } else {
                            if (isBengali) "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ • ৫ম – ১০ম শ্রেণি"
                            else "WBBSE Board • Classes 5 to 10"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .testTag("home_class_switch_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isBengali) "বন্ধ করুন" else "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )

            // Class Option List (scrollable for 6 classes on compact screens)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                allowedClasses.forEach { academicClass ->
                    val isSelected = academicClass.id == activeClassId
                    val classNumLabel = academicClass.classNumber.toLocaleNumber(isBengali)
                    val subtitleText = when {
                        academicClass.classNumber == 10 ->
                            if (isBengali) "মাধ্যমিক বোর্ড প্রস্তুতি • WBBSE" else "Madhyamik Board Prep • WBBSE"
                        else ->
                            if (isBengali) "WBBSE পাঠ্যবই, কুইজ ও মক টেস্ট" else "WBBSE Textbooks, Quizzes & Mock Tests"
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            primaryColor.copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                primaryColor
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSwitchClass(academicClass.id, "all") }
                            .testTag("home_class_option_${academicClass.classNumber}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Crisp Class Number Monogram Badge
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (isSelected) primaryColor
                                        else primaryColor.copy(alpha = 0.10f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = classNumLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    ),
                                    color = if (isSelected) Color.White else primaryColor
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isBengali) academicClass.nameBengali else academicClass.nameEnglish,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isSelected) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CorrectGreen.copy(alpha = 0.14f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = CorrectGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isBengali) "নির্বাচিত" else "Active",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = CorrectGreen
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.size(20.dp)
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
fun RecentlyViewedCard(item: RecentlyViewedEntity, isBengali: Boolean) {
    AppCard(modifier = Modifier.width(168.dp)) {
        Text(
            text = item.title,
            style = AppDesign.Text.BodyBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.subtitle,
            style = AppDesign.Text.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}