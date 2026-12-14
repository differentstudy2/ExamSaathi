package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.auth.AuthUserState
import com.example.data.model.AcademicClassProvider
import com.example.data.model.StudentProfile
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppDesign
import com.example.ui.theme.ExamFlame
import com.example.ui.theme.ExamGold
import com.example.ui.theme.ExamRose
import com.example.ui.viewmodel.AppScreen
import java.util.Locale

private fun formatDrawerCount(count: Int, isBengali: Boolean): String {
    val raw = when {
        count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0).replace(".0M", "M")
        count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0).replace(".0K", "K")
        else -> count.toString()
    }
    return if (isBengali && !raw.endsWith("K") && !raw.endsWith("M")) raw.toBengaliDigits() else raw
}

private fun drawerLabel(isBengali: Boolean, bengali: String, english: String): String =
    if (isBengali) bengali else english

private data class DrawerNavEntry(
    val icon: ImageVector,
    val labelBn: String,
    val labelEn: String,
    val screen: AppScreen,
    val badgeBn: String? = null,
    val badgeEn: String? = null,
    val isLiveBadge: Boolean = false
)

@Composable
fun AppNavigationDrawerSheet(
    currentScreen: AppScreen,
    profile: StudentProfile,
    isBengali: Boolean,
    onNavigate: (AppScreen) -> Unit,
    onCloseDrawer: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
    authUserState: AuthUserState? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    var showSignOutConfirmation by remember { mutableStateOf(false) }
    var showMoreTools by remember { mutableStateOf(false) }

    val navigateAndClose: (AppScreen) -> Unit = { screen ->
        onNavigate(screen)
        onCloseDrawer()
    }

    val mainEntries = remember {
        listOf(
            DrawerNavEntry(Icons.Filled.Home, "হোম", "Home", AppScreen.HOME),
            DrawerNavEntry(Icons.Filled.Map, "রোডম্যাপ", "Roadmap", AppScreen.JOURNEY),
            DrawerNavEntry(Icons.Filled.Assessment, "মক টেস্ট", "Mock Tests", AppScreen.MOCK),
            DrawerNavEntry(Icons.Filled.PlayCircle, "ভিডিও ক্লাস", "Video Lessons", AppScreen.VIDEO_LESSON),
            DrawerNavEntry(Icons.Filled.Leaderboard, "লিডারবোর্ড", "Leaderboard", AppScreen.LEADERBOARD)
        )
    }

    val coreStudyEntries = remember {
        listOf(
            DrawerNavEntry(Icons.Filled.HistoryEdu, "PYQ পেপার", "PYQ Papers", AppScreen.ORIGINAL_PYQ_PDF_DOWNLOAD),
            DrawerNavEntry(Icons.Filled.Download, "PYQ সমাধান", "PYQ Solutions", AppScreen.PYQ_PDF_DOWNLOAD),
            DrawerNavEntry(Icons.Filled.Description, "PDF নোটস", "PDF Notes", AppScreen.PDF_NOTES),
            DrawerNavEntry(Icons.Filled.Style, "ফ্ল্যাশকার্ড", "Flashcards", AppScreen.FLASHCARDS),
            DrawerNavEntry(Icons.Filled.Schedule, "স্টাডি প্ল্যানার", "Study Planner", AppScreen.STUDY_PLANNER),
            DrawerNavEntry(Icons.Filled.AutoGraph, "দুর্বল অধ্যায়", "Weak Chapters", AppScreen.WEAKNESS_INSIGHT),
            DrawerNavEntry(Icons.Filled.Psychology, "ভুল প্রশ্ন ভল্ট", "Mistake Vault", AppScreen.MISTAKE_VAULT, "SRS", "SRS"),
            DrawerNavEntry(Icons.Filled.Public, "ম্যাপ ও ফর্মুলা", "Maps & Formulas", AppScreen.MAP_FORMULA_VAULT),
            DrawerNavEntry(Icons.Filled.EditNote, "রাইটিং AI ল্যাব", "Writing AI Lab", AppScreen.WRITING_LAB, "AI", "AI"),
            DrawerNavEntry(Icons.Filled.Timer, "ফোকাস টাইমার", "Focus Room", AppScreen.FOCUS_TIMER)
        )
    }

    val extraToolEntries = remember {
        listOf(
            DrawerNavEntry(Icons.Filled.Assessment, "অভিভাবক রিপোর্ট", "Parent Report", AppScreen.PARENT_REPORT, "PDF", "PDF"),
            DrawerNavEntry(Icons.Filled.Search, "PYQ এক্সপ্লোরার", "PYQ Explorer", AppScreen.PYQ_EXPLORER),
            DrawerNavEntry(Icons.Filled.AssignmentTurnedIn, "OMR প্র্যাকটিস", "OMR Practice", AppScreen.OMR_PRACTICE),
            DrawerNavEntry(Icons.AutoMirrored.Filled.MenuBook, "টপার গাইড", "Topper Guide", AppScreen.TOPPERS_GUIDE),
            DrawerNavEntry(Icons.Filled.Audiotrack, "অডিও পডকাস্ট", "Podcasts", AppScreen.AUDIO_PODCASTS),
            DrawerNavEntry(Icons.AutoMirrored.Filled.TrendingUp, "অগ্রগতি রিপোর্ট", "Progress Report", AppScreen.PROGRESS_DASHBOARD),
            DrawerNavEntry(Icons.Filled.EmojiEvents, "মেডেল ও ব্যাজ", "Medals & Badges", AppScreen.BADGES),
            DrawerNavEntry(Icons.Filled.CardMembership, "সার্টিফিকেট", "Certificates", AppScreen.CERTIFICATE),
            DrawerNavEntry(Icons.Filled.LiveTv, "লাইভ কুইজ", "Live Quiz", AppScreen.LIVE_QUIZ, "LIVE", "LIVE", isLiveBadge = true),
            DrawerNavEntry(Icons.Filled.Alarm, "লাইভ মক টেস্ট", "Live Mock", AppScreen.LIVE_MOCK_TEST),
            DrawerNavEntry(Icons.Filled.People, "ব্যাটল কুইজ", "Battle Quiz", AppScreen.MULTIPLAYER_BATTLE),
            DrawerNavEntry(Icons.Filled.SportsEsports, "চ্যালেঞ্জ এরিনা", "Challenge Arena", AppScreen.BATTLE),
            DrawerNavEntry(Icons.Filled.Groups, "স্টাডি গ্রুপ", "Study Groups", AppScreen.STUDY_SQUADS)
        )
    }

    val accountEntries = remember(isAdmin) {
        buildList {
            add(DrawerNavEntry(Icons.Filled.Person, "প্রোফাইল", "Profile", AppScreen.PROFILE))
            add(DrawerNavEntry(Icons.Filled.Settings, "সেটিংস", "Settings", AppScreen.SETTINGS))
            if (isAdmin) {
                add(DrawerNavEntry(Icons.Filled.AdminPanelSettings, "অ্যাডমিন প্যানেল", "Admin Panel", AppScreen.ADMIN_PANEL, "ADMIN", "ADMIN"))
            }
        }
    }

    ModalDrawerSheet(
        modifier = modifier
            .widthIn(max = 300.dp)
            .testTag("app_navigation_drawer_sheet"),
        drawerContainerColor = colorScheme.surface,
        drawerContentColor = colorScheme.onSurface,
        windowInsets = WindowInsets(0)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Compact Executive SaaS Profile Header (Pinned at top)
            DrawerCompactSaaSHeader(
                profile = profile,
                authUserState = authUserState,
                isBengali = isBengali,
                isAdmin = isAdmin,
                onOpenProfile = { navigateAndClose(AppScreen.PROFILE) },
                onOpenWallet = { navigateAndClose(AppScreen.WALLET) },
                onOpenProgress = { navigateAndClose(AppScreen.PROGRESS_DASHBOARD) },
                onOpenBadges = { navigateAndClose(AppScreen.BADGES) },
                onCloseDrawer = onCloseDrawer
            )

            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.55f)
            )

            // 2. Scrollable Compact Navigation Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Quick 4-Action Monochrome Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrawerCompactQuickTile(
                        icon = Icons.Filled.LibraryBooks,
                        label = drawerLabel(isBengali, "পাঠ্যবই", "Books"),
                        isSelected = currentScreen == AppScreen.TEXTBOOKS,
                        onClick = { navigateAndClose(AppScreen.TEXTBOOKS) },
                        modifier = Modifier.weight(1f)
                    )
                    DrawerCompactQuickTile(
                        icon = Icons.Filled.Bookmarks,
                        label = drawerLabel(isBengali, "বুকমার্ক", "Saved"),
                        isSelected = currentScreen == AppScreen.BOOKMARK_HUB,
                        onClick = { navigateAndClose(AppScreen.BOOKMARK_HUB) },
                        modifier = Modifier.weight(1f)
                    )
                    DrawerCompactQuickTile(
                        icon = Icons.Filled.HelpOutline,
                        label = drawerLabel(isBengali, "ডাউট AI", "Doubt"),
                        isSelected = currentScreen == AppScreen.DOUBT_SOLVER,
                        onClick = { navigateAndClose(AppScreen.DOUBT_SOLVER) },
                        modifier = Modifier.weight(1f)
                    )
                    DrawerCompactQuickTile(
                        icon = Icons.Filled.AccountBalanceWallet,
                        label = drawerLabel(isBengali, "ওয়ালেট", "Wallet"),
                        isSelected = currentScreen == AppScreen.WALLET,
                        onClick = { navigateAndClose(AppScreen.WALLET) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Compact Pro Upgrade Banner
                Surface(
                    onClick = { navigateAndClose(AppScreen.PRO_UPGRADE) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (profile.isPro) {
                        Color(0xFF15803D).copy(alpha = 0.10f)
                    } else {
                        Color(0xFFF59E0B).copy(alpha = 0.14f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (profile.isPro) Color(0xFF15803D).copy(alpha = 0.35f) else Color(0xFFF59E0B).copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp)
                        .testTag("drawer_pro_upgrade_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = if (profile.isPro) Color(0xFF15803D) else Color(0xFFB45309),
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile.isPro) {
                                    drawerLabel(isBengali, "ExamSaathi প্রো চালু আছে", "ExamSaathi Pro Active")
                                } else {
                                    drawerLabel(isBengali, "ExamSaathi প্রো আনলক করুন", "Upgrade to Pro")
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (profile.isPro) {
                                    drawerLabel(isBengali, "বিজ্ঞাপনমুক্ত • সব PDF আনলকড", "Ad-free • All PDFs unlocked")
                                } else {
                                    drawerLabel(isBengali, "বিজ্ঞাপনমুক্ত পড়া • Play বা কয়েন পাস", "Ad-free • Play or Coin Pass")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Main Menu Section
                DrawerSectionLabel(drawerLabel(isBengali, "মূল মেনু", "MAIN"))
                mainEntries.forEach { entry ->
                    DrawerCompactNavItem(
                        entry = entry,
                        isSelected = currentScreen == entry.screen,
                        isBengali = isBengali,
                        onClick = { navigateAndClose(entry.screen) }
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    thickness = 0.75.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.45f)
                )

                // Study & Practice Section
                DrawerSectionLabel(drawerLabel(isBengali, "পড়াশোনা ও প্রস্তুতি", "STUDY & TOOLS"))
                coreStudyEntries.forEach { entry ->
                    DrawerCompactNavItem(
                        entry = entry,
                        isSelected = currentScreen == entry.screen,
                        isBengali = isBengali,
                        onClick = { navigateAndClose(entry.screen) }
                    )
                }

                // Compact Expand/Collapse More Tools Row
                val arrowRotation by animateFloatAsState(
                    targetValue = if (showMoreTools) 180f else 0f,
                    animationSpec = tween(200),
                    label = "drawer_more_tools_arrow"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button) { showMoreTools = !showMoreTools }
                        .heightIn(min = 40.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("drawer_more_tools_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier
                                .size(19.dp)
                                .rotate(arrowRotation)
                        )
                        Text(
                            text = if (showMoreTools) {
                                drawerLabel(isBengali, "কম টুলস দেখুন", "Show less")
                            } else {
                                drawerLabel(
                                    isBengali,
                                    "আরও ${extraToolEntries.size.toBengaliDigits()}টি টুলস",
                                    "More tools (${extraToolEntries.size})"
                                )
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colorScheme.primaryContainer.copy(alpha = 0.75f)
                    ) {
                        Text(
                            text = if (showMoreTools) {
                                drawerLabel(isBengali, "লুকান", "Hide")
                            } else {
                                drawerLabel(isBengali, "সব", "All")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showMoreTools,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        extraToolEntries.forEach { entry ->
                            DrawerCompactNavItem(
                                entry = entry,
                                isSelected = currentScreen == entry.screen,
                                isBengali = isBengali,
                                onClick = { navigateAndClose(entry.screen) }
                            )
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    thickness = 0.75.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.45f)
                )

                // Account Section
                DrawerSectionLabel(drawerLabel(isBengali, "অ্যাকাউন্ট", "ACCOUNT"))
                accountEntries.forEach { entry ->
                    DrawerCompactNavItem(
                        entry = entry,
                        isSelected = currentScreen == entry.screen,
                        isBengali = isBengali,
                        onClick = { navigateAndClose(entry.screen) }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // 3. Minimalist Sticky Footer
            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.55f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorScheme.surface)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(role = Role.Button) { showSignOutConfirmation = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("drawer_sign_out_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = drawerLabel(isBengali, "লগ আউট", "Sign out"),
                        tint = colorScheme.error,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = drawerLabel(isBengali, "লগ আউট", "Sign Out"),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colorScheme.error
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = "ExamSaathi",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        ),
                        color = colorScheme.primary
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.outline
                    )
                    Text(
                        text = drawerLabel(isBengali, "স্মার্ট প্রস্তুতি", "Smart Prep"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showSignOutConfirmation) {
                AlertDialog(
                    onDismissRequest = { showSignOutConfirmation = false },
                    title = {
                        Text(
                            text = drawerLabel(isBengali, "লগ আউট করবেন?", "Sign out?"),
                            style = AppDesign.Text.Title
                        )
                    },
                    text = {
                        Text(
                            text = drawerLabel(
                                isBengali,
                                "আপনি কি নিশ্চিতভাবে অ্যাকাউন্ট থেকে লগ আউট করতে চান?",
                                "Are you sure you want to sign out of your account?"
                            ),
                            style = AppDesign.Text.Body
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showSignOutConfirmation = false
                                onSignOut()
                                onCloseDrawer()
                            }
                        ) {
                            Text(
                                text = drawerLabel(isBengali, "লগ আউট", "Sign out"),
                                style = AppDesign.Text.BodyBold,
                                color = colorScheme.error
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showSignOutConfirmation = false }) {
                            Text(
                                text = drawerLabel(isBengali, "বাতিল", "Cancel"),
                                style = AppDesign.Text.Body
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DrawerCompactSaaSHeader(
    profile: StudentProfile,
    authUserState: AuthUserState?,
    isBengali: Boolean,
    isAdmin: Boolean,
    onOpenProfile: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenBadges: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    val realName = remember(profile.name, authUserState, isBengali) {
        when {
            profile.name.isNotBlank() && profile.name != "Sourav Das" -> profile.name
            authUserState?.displayName?.isNotBlank() == true -> authUserState.displayName
            authUserState?.email?.isNotBlank() == true -> authUserState.email.substringBefore("@")
            else -> drawerLabel(isBengali, "শিক্ষার্থী", "Student")
        }
    }

    val initials = remember(realName) {
        realName.trim().split("\\s+".toRegex())
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "S" }
    }

    val avatarModel = remember(profile.profileImageUri, authUserState?.photoUrl) {
        profile.profileImageUri.takeIf { it.isNotBlank() } ?: authUserState?.photoUrl
    }

    val classShort = remember(profile.classId, isBengali) {
        AcademicClassProvider.getClassName(profile.classId, isBengali)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .statusBarsPadding()
            .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Compact Avatar + Name & Class + Close button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        onClickLabel = drawerLabel(isBengali, "প্রোফাইল খুলুন", "Open profile"),
                        role = Role.Button,
                        onClick = onOpenProfile
                    )
                    .padding(vertical = 2.dp)
                    .testTag("drawer_profile_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primary,
                    border = BorderStroke(1.5.dp, colorScheme.primaryContainer),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!avatarModel.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = avatarModel,
                                contentDescription = drawerLabel(isBengali, "প্রোফাইল ছবি", "Profile picture"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = colorScheme.onPrimary
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = realName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isAdmin) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ExamGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    color = ExamGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "WBBSE • $classShort",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onCloseDrawer,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("drawer_close_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = drawerLabel(isBengali, "বন্ধ করুন", "Close"),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Row 2: Single-line Inline Compact Stat Strip (Coins • XP • Streak)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DrawerInlineMetric(
                    icon = Icons.Filled.MonetizationOn,
                    iconTint = ExamGold,
                    text = formatDrawerCount(profile.coins.coerceAtLeast(0), isBengali),
                    onClick = onOpenWallet,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(14.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
                DrawerInlineMetric(
                    icon = Icons.Filled.Bolt,
                    iconTint = colorScheme.primary,
                    text = "${formatDrawerCount(profile.currentXp.coerceAtLeast(0), isBengali)} XP",
                    onClick = onOpenProgress,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(14.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
                DrawerInlineMetric(
                    icon = Icons.Filled.LocalFireDepartment,
                    iconTint = ExamFlame,
                    text = if (isBengali) "${profile.currentStreak.coerceAtLeast(0).toBengaliDigits()} দিন"
                    else "${profile.currentStreak.coerceAtLeast(0)}d",
                    onClick = onOpenBadges,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DrawerInlineMetric(
    icon: ImageVector,
    iconTint: Color,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun DrawerCompactQuickTile(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) colorScheme.primary.copy(alpha = 0.4f) else colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = modifier.heightIn(min = 52.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) colorScheme.primary else colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DrawerSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.4.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
    )
}

@Composable
private fun DrawerCompactNavItem(
    entry: DrawerNavEntry,
    isSelected: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val label = drawerLabel(isBengali, entry.labelBn, entry.labelEn)
    val badge = if (isBengali) entry.badgeBn else entry.badgeEn

    val containerColor = if (isSelected) {
        colorScheme.primaryContainer.copy(alpha = 0.72f)
    } else {
        Color.Transparent
    }
    val contentColor = if (isSelected) colorScheme.primary else colorScheme.onSurface
    val iconColor = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 42.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = entry.icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(19.dp)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (!badge.isNullOrBlank()) {
            val badgeTint = if (entry.isLiveBadge) ExamRose else ExamGold
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = badgeTint.copy(alpha = 0.14f)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = badgeTint,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        } else if (isSelected) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary)
            )
        }
    }
}
