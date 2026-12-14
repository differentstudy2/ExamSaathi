package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.util.AudioPodcastManager
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SubjectEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.notification.MadhyamikNotificationManager
import com.example.ui.components.AppNavigationDrawerSheet
import com.example.ui.components.BottomNavBar
import com.example.ui.components.TopHeaderBar
import com.example.ui.screens.*
import com.example.ui.theme.DeshExamTheme
import com.example.ui.theme.ScrollAwareHeaderVisibility
import com.example.ui.theme.rememberScrollAwareHeaderState
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import android.app.Activity
import android.widget.Toast
import com.example.util.AdMobManager
import com.example.util.AgeGatePreferences
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private data class NotificationNavigationEvent(
        val route: String,
        val targetId: String? = null,
        val timestamp: Long = System.currentTimeMillis()
    )

    private var pendingNotificationEvent by mutableStateOf<NotificationNavigationEvent?>(null)

    companion object {
        var lastAppOpenAdTime: Long = 0L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.util.configureAppCheck(this, intent)
        enableEdgeToEdge()

        // Handle notification deep link on cold start
        extractNotificationExtras(intent)

        setContent {
            val event = pendingNotificationEvent
            DeshExamApp(
                initialNavigateTo = event?.route,
                initialTargetTestId = event?.targetId,
                notificationEventKey = event?.timestamp ?: 0L,
                onNotificationHandled = { pendingNotificationEvent = null }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        // The app is foregrounded, so bounded ad-load retries may run.
        AdMobManager.setAppInForeground(true)
    }

    override fun onStop() {
        super.onStop()
        // Backgrounded: no ad-load retries run while the app is in the background.
        AdMobManager.setAppInForeground(false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationExtras(intent)
    }

    private fun extractNotificationExtras(intent: Intent?) {
        intent?.let {
            val route = it.getStringExtra(MadhyamikNotificationManager.EXTRA_NAVIGATE_TO)
                ?: it.getStringExtra("target_screen")
                ?: it.getStringExtra("screen")
            val targetId = it.getStringExtra(MadhyamikNotificationManager.EXTRA_TARGET_TEST_ID)
                ?: it.getStringExtra("target_id")
                ?: it.getStringExtra("test_id")
            if (!route.isNullOrBlank()) {
                pendingNotificationEvent = NotificationNavigationEvent(
                    route = route,
                    targetId = targetId
                )
            }
        }
    }
}

@Composable
fun DeshExamApp(
    viewModel: DeshExamViewModel = viewModel(),
    initialNavigateTo: String? = null,
    initialTargetTestId: String? = null,
    notificationEventKey: Long = 0L,
    onNotificationHandled: () -> Unit = {}
) {
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isBengali by viewModel.isBengali.collectAsStateWithLifecycle()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val proPassStatus by viewModel.proPassStatus.collectAsStateWithLifecycle()
    val userAgeBand by viewModel.userAgeBand.collectAsStateWithLifecycle()
    val isUnder13 = userAgeBand == com.example.util.UserAgeBand.UNDER_13
    val authUserState by viewModel.authUserState.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val recentlyViewed by viewModel.recentlyViewed.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val dailyQuests by viewModel.dailyQuests.collectAsStateWithLifecycle()
    val activeStudentsCount by viewModel.activeStudentsCount.collectAsStateWithLifecycle()
    val activeSubjectStudents by viewModel.activeSubjectStudents.collectAsStateWithLifecycle()
    val liveLeaderboard by viewModel.liveLeaderboard.collectAsStateWithLifecycle()
    val assessmentState by viewModel.assessmentState.collectAsStateWithLifecycle()
    val latestResult by viewModel.latestResult.collectAsStateWithLifecycle()
    val activeTopicStudy by viewModel.activeTopicStudy.collectAsStateWithLifecycle()
    val selectedSubjectEntity by viewModel.selectedSubjectEntity.collectAsStateWithLifecycle()
    val selectedChapterEntity by viewModel.selectedChapterEntity.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isAdmin = viewModel.isCurrentUserAdmin()

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
            viewModel.clearToastMessage()
        }
    }

    // Request notification permission for Android 13+ (API 33+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            com.example.notification.FcmTopicManager.requestTokenIfEligible(context)
        }
    }

    LaunchedEffect(Unit) {
        val activity = context as? Activity
        val now = System.currentTimeMillis()
        // Never load or show App Open ads before age selection or for users under 13
        val canShowAppOpen = AgeGatePreferences.hasSelectedAgeBand(context) &&
            !AgeGatePreferences.isUnder13(context) &&
            !AdMobManager.isChildDirected() &&
            !AdMobManager.adsSuppressed.value &&
            !profile.isPro &&
            !proPassStatus.isActive
        if (canShowAppOpen && activity != null && (now - MainActivity.lastAppOpenAdTime > 45_000L)) {
            var attempts = 0
            while (attempts < 6 && !AdMobManager.hasAppOpenAd()) {
                delay(300L)
                attempts++
            }
            if (AdMobManager.hasAppOpenAd()) {
                AdMobManager.showAppOpenAd(activity) {
                    MainActivity.lastAppOpenAdTime = System.currentTimeMillis()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (!hasPermission) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } catch (_: Throwable) {
            // Gracefully ignore permission launch issues
        }
    }

    // Handle notification deep-link routing on both cold start and warm onNewIntent launches
    LaunchedEffect(notificationEventKey, initialNavigateTo) {
        if (!initialNavigateTo.isNullOrBlank()) {
            viewModel.handleNotificationRoute(initialNavigateTo, initialTargetTestId)
            onNotificationHandled()
        }
    }

    // Keep Android Home-Screen Widget synced with latest streak, daily goal & exam countdown
    val remoteConfig by com.example.util.RemoteConfigManager.config.collectAsStateWithLifecycle()
    LaunchedEffect(profile.currentStreak, profile.totalQuestionsAnswered, settings.dailyGoalQuestions, remoteConfig, isBengali) {
        val daysLeft = remoteConfig.getDaysUntilExam()
        val countdownLabel = if (daysLeft != null) {
            if (isBengali) "${daysLeft} দিন বাকি" else "${daysLeft}d left"
        } else {
            profile.targetExam.take(18)
        }
        com.example.widget.ExamSaathiWidgetProvider.syncWidgetData(
            context = context,
            streakDays = profile.currentStreak,
            answeredToday = profile.totalQuestionsAnswered % settings.dailyGoalQuestions.coerceAtLeast(1),
            dailyGoal = settings.dailyGoalQuestions,
            countdownText = countdownLabel,
            isBengali = isBengali
        )
    }

    var isVideoPlayerFullscreen by remember { mutableStateOf(false) }
    var isSingleVideoPlayerOpen by remember { mutableStateOf(false) }

    val hasIndigoStatusBar = (currentScreen == AppScreen.HOME ||
        (currentScreen == AppScreen.VIDEO_LESSON && !isSingleVideoPlayerOpen) ||
        currentScreen == AppScreen.SUBJECT_DETAIL ||
        currentScreen == AppScreen.CHAPTER_DETAIL ||
        currentScreen == AppScreen.TOPIC_QUIZ_SETS ||
        currentScreen == AppScreen.WALLET ||
        currentScreen == AppScreen.PRO_UPGRADE ||
        currentScreen == AppScreen.RESULT) &&
        !isVideoPlayerFullscreen

    DeshExamTheme(
        darkTheme = settings.isDarkMode,
        fontSizeScale = settings.fontSizeScale,
        hasPrimaryStatusBar = hasIndigoStatusBar
    ) {
        // Handle system back button smoothly
        BackHandler(
            enabled = currentScreen != AppScreen.HOME &&
                currentScreen != AppScreen.AUTH &&
                currentScreen != AppScreen.SPLASH &&
                currentScreen != AppScreen.AGE_GATE
        ) {
            viewModel.goBack()
        }

        val isFullScreenMode = (currentScreen == AppScreen.SPLASH) ||
                (currentScreen == AppScreen.AGE_GATE) ||
                (currentScreen == AppScreen.ASSESSMENT) ||
                (currentScreen == AppScreen.RESULT) ||
                isVideoPlayerFullscreen ||
                (currentScreen == AppScreen.AUTH) ||
                (currentScreen == AppScreen.ONBOARDING) ||
                (currentScreen == AppScreen.MULTIPLAYER_BATTLE) ||
                (currentScreen == AppScreen.LIVE_QUIZ) ||
                (currentScreen == AppScreen.LIVE_MOCK_TEST) ||
                (currentScreen == AppScreen.ORIGINAL_PYQ_PDF_DOWNLOAD) ||
                (currentScreen == AppScreen.PYQ_PDF_DOWNLOAD) ||
                (currentScreen == AppScreen.TEXTBOOKS) ||
                (currentScreen == AppScreen.INTERNET_ARCHIVE_SEARCH) ||
                (currentScreen == AppScreen.ADMIN_PANEL) ||
                (currentScreen == AppScreen.PRO_UPGRADE)

        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val coroutineScope = rememberCoroutineScope()

        val showTopHeader = false
        val showBottomBar = !isFullScreenMode &&
                currentScreen != AppScreen.EDIT_PROFILE &&
                currentScreen != AppScreen.ADMIN_PANEL &&
                currentScreen != AppScreen.TOPIC_TEST_ZONE &&
                currentScreen != AppScreen.DOUBT_SOLVER &&
                currentScreen != AppScreen.MISTAKE_VAULT &&
                currentScreen != AppScreen.MAP_FORMULA_VAULT &&
                currentScreen != AppScreen.WRITING_LAB &&
                currentScreen != AppScreen.FOCUS_TIMER &&
                currentScreen != AppScreen.PARENT_REPORT

        val headerState = rememberScrollAwareHeaderState()

        LaunchedEffect(currentScreen) {
            headerState.show()
            isVideoPlayerFullscreen = false
            isSingleVideoPlayerOpen = false
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isFullScreenMode,
            drawerContent = {
                AppNavigationDrawerSheet(
                    currentScreen = currentScreen,
                    profile = profile,
                    isBengali = isBengali,
                    onNavigate = { screen ->
                        if (screen == AppScreen.VIDEO_LESSON) {
                            viewModel.closeVideoLesson()
                        }
                        viewModel.navigateTo(screen)
                    },
                    onCloseDrawer = { coroutineScope.launch { drawerState.close() } },
                    onSignOut = { viewModel.signOut() },
                    isAdmin = isAdmin,
                    authUserState = authUserState
                )
            }
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    if (showTopHeader) {
                        ScrollAwareHeaderVisibility(visible = headerState.isVisible) {
                            TopHeaderBar(
                                title = null,
                                isBengali = isBengali,
                                isDarkMode = settings.isDarkMode,
                                coinCount = profile.coins,
                                showBackButton = false,
                                onBack = { },
                                onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleTheme = { viewModel.toggleDarkMode() },
                                onOpenWallet = { viewModel.navigateTo(AppScreen.WALLET) },
                                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                applyStatusBarsPadding = true
                            )
                        }
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        BottomNavBar(
                            currentScreen = currentScreen,
                            isBengali = isBengali,
                            onNavigate = { screen ->
                                if (screen == AppScreen.VIDEO_LESSON) {
                                    viewModel.closeVideoLesson()
                                }
                                viewModel.navigateTo(screen)
                            }
                        )
                    }
                },
                contentWindowInsets = WindowInsets.statusBars,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (showTopHeader) Modifier.nestedScroll(headerState.nestedScrollConnection)
                        else Modifier
                    )
            ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (hasIndigoStatusBar) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val statusBarBrush = if (currentScreen == AppScreen.HOME || currentScreen == AppScreen.VIDEO_LESSON) {
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color(0xFF1D1B5E),
                                androidx.compose.ui.graphics.Color(0xFF282282),
                                androidx.compose.ui.graphics.Color(0xFF3429A3)
                            )
                        )
                    } else {
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(primaryColor, primaryColor)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(innerPadding.calculateTopPadding() + 2.dp)
                            .background(statusBarBrush)
                            .align(Alignment.TopCenter)
                    )
                }
            Box(
                modifier = Modifier
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = if (showBottomBar) {
                            (innerPadding.calculateBottomPadding() - com.example.ui.components.BottomNavBarOrbOverhang)
                                .coerceAtLeast(0.dp)
                        } else {
                            0.dp
                        }
                    )
                    .fillMaxSize()
            ) {
                val screenModifier = Modifier.fillMaxSize()
                val primaryTabs = remember {
                    setOf(
                        AppScreen.HOME,
                        AppScreen.MOCK,
                        AppScreen.DOUBT_SOLVER,
                        AppScreen.VIDEO_LESSON,
                        AppScreen.LEADERBOARD
                    )
                }

                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        val isTabSwitch = initialState in primaryTabs && targetState in primaryTabs
                        val isStartupTransition = initialState == AppScreen.SPLASH || targetState == AppScreen.SPLASH
                        if (isTabSwitch || isStartupTransition) {
                            (fadeIn(animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.988f, animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)))
                                .togetherWith(fadeOut(animationSpec = tween(durationMillis = 140)))
                        } else {
                            (fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                                slideInVertically(
                                    initialOffsetY = { it / 28 },
                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                ))
                                .togetherWith(fadeOut(animationSpec = tween(durationMillis = 150)))
                        }
                    },
                    label = "screen_transition"
                ) { targetScreen ->
                when (targetScreen) {
                AppScreen.SPLASH -> {
                    SplashScreen(
                        isBengali = isBengali,
                        modifier = Modifier.fillMaxSize(),
                        onTimeout = { viewModel.forceExitSplash() }
                    )
                }
                AppScreen.AGE_GATE -> {
                    AgeGateScreen(
                        isBengali = isBengali,
                        onAgeBandConfirmed = { band -> viewModel.confirmAgeBand(band) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.AUTH -> {
                    val isAuthLoading by viewModel.isAuthLoading.collectAsState()
                    val authError by viewModel.authErrorMessage.collectAsState()
                    val authSuccess by viewModel.authSuccessMessage.collectAsState()
                    val districts by viewModel.districts.collectAsState()
                    val districtSchoolsMap by viewModel.districtSchoolsMap.collectAsState()
                    val isLoadingDistricts by viewModel.isLoadingDistricts.collectAsState()

                    AuthScreen(
                        isBengali = isBengali,
                        isLoading = isAuthLoading,
                        errorMessage = authError,
                        successMessage = authSuccess,
                        districts = districts,
                        districtSchoolsMap = districtSchoolsMap,
                        isLoadingDistricts = isLoadingDistricts,
                        onSignIn = { email, pass -> viewModel.signIn(email, pass) },
                        onSignUp = { name, school, district, targetExam, email, pass ->
                            viewModel.signUp(name, school, district, targetExam, email, pass)
                        },
                        onForgotPassword = { email -> viewModel.sendPasswordReset(email) },
                        onContinueAsGuest = { viewModel.continueAsGuest() },
                        onClearError = { viewModel.clearAuthMessages() },
                        onGoogleSignIn = { idToken, name, email ->
                            viewModel.signInWithGoogle(idToken, name, email)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.ONBOARDING -> {
                    val districts by viewModel.districts.collectAsState()
                    val districtSchoolsMap by viewModel.districtSchoolsMap.collectAsState()
                    val isLoadingDistricts by viewModel.isLoadingDistricts.collectAsState()

                    OnboardingScreen(
                        profile = profile,
                        isBengali = isBengali,
                        districts = districts,
                        districtSchoolsMap = districtSchoolsMap,
                        isLoadingDistricts = isLoadingDistricts,
                        onCompleteOnboarding = { name, classLevel, district, school, targetExam, stream, studyGoals, phone, gender, dob ->
                            viewModel.completeOnboarding(name, classLevel, district, school, targetExam, stream, studyGoals, phone, gender, dob)
                        },
                        onNavigateToAuth = { viewModel.navigateTo(AppScreen.AUTH) },
                        modifier = Modifier.fillMaxSize(),
                        authUserState = authUserState,
                        isUnder13 = isUnder13
                    )
                }
                AppScreen.HOME -> {
                    HomeScreen(
                        profile = profile,
                        subjects = subjects,
                        dailyQuests = dailyQuests,
                        recentlyViewed = recentlyViewed,
                        bookmarks = bookmarks,
                        activeStudentsCount = activeStudentsCount,
                        isBengali = isBengali,
                        isDark = settings.isDarkMode,
                        onStartAssessment = { mode, targetId, title ->
                            viewModel.startAssessment(mode, targetId, title)
                        },
                        onSelectSubject = { subjectId ->
                            viewModel.selectSubject(subjectId)
                        },
                        onNavigate = { screen -> viewModel.navigateTo(screen) },
                        onSwitchClass = { classId, stream ->
                            viewModel.switchActiveExamClass(classId, stream)
                        },
                        onSwitchStream = { stream ->
                            viewModel.switchStream(stream)
                        },
                        onRepairStreak = {
                            viewModel.repairDailyStreakFromAd()
                        },
                        onOpenSubjectDetail = { subject ->
                            viewModel.openSubjectDetail(subject)
                        },
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onToggleTheme = { viewModel.toggleDarkMode() },
                        googlePhotoUrl = authUserState?.photoUrl,
                        isUnder13 = isUnder13,
                        modifier = screenModifier
                    )
                }
                AppScreen.JOURNEY -> {
                    JourneyMapScreen(
                        viewModel = viewModel,
                        activeSubjectStudents = activeSubjectStudents,
                        isBengali = isBengali,
                        onOpenTopicStudy = { topicId -> viewModel.openTopicStudy(topicId) },
                        onStartAssessment = { mode, targetId, title ->
                            viewModel.startAssessment(mode, targetId, title)
                        },
                        modifier = screenModifier
                    )
                }
                AppScreen.MOCK -> {
                    MockTestHubScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onStartMockTest = { mode, targetId, title ->
                            viewModel.startAssessment(mode, targetId, title)
                        },
                        onOpenSubjectDetail = { subjectId ->
                            viewModel.openSubjectDetailById(subjectId)
                        },
                        modifier = screenModifier
                    )
                }
                AppScreen.LEADERBOARD -> {
                    LeaderboardScreen(
                        viewModel = viewModel,
                        liveLeaderboard = liveLeaderboard,
                        isBengali = isBengali,
                        onStartAssessment = { mode, targetId, title ->
                            viewModel.startAssessment(mode, targetId, title)
                        },
                        modifier = screenModifier
                    )
                }
                AppScreen.BATTLE -> {
                    ChallengeArenaScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onStartChallenge = { mode, targetId, title ->
                            viewModel.startAssessment(mode, targetId, title)
                        },
                        modifier = screenModifier
                    )
                }
                AppScreen.PROFILE -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        profile = profile,
                        isBengali = isBengali,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        modifier = screenModifier
                    )
                }
                AppScreen.SETTINGS -> {
                    SettingsScreen(
                        viewModel = viewModel,
                        profile = profile,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = screenModifier
                    )
                }
                AppScreen.FLASHCARDS -> {
                    FlashcardsScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.PYQ_EXPLORER -> {
                    PyqExplorerScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onStartTest = { targetId ->
                            viewModel.startAssessment(com.example.data.model.AssessmentMode.MOCK_TEST, targetId, if (isBengali) "PYQ মক পরীক্ষা" else "PYQ Mock Exam")
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.OMR_PRACTICE -> {
                    OmrPracticeScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.TOPPERS_GUIDE -> {
                    ToppersGuideScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.CERTIFICATE -> {
                    CertificateScreen(
                        profile = profile,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.DOUBT_SOLVER -> {
                    val aiCredits by viewModel.aiDoubtCredits.collectAsState()
                    val classSubjects by viewModel.subjects.collectAsState()
                    val normalizedClassId = com.example.data.model.AcademicClassProvider.normalizeToWbbseClassId(profile.classId)
                    val resolvedClassName = com.example.data.model.AcademicClassProvider.getClassName(normalizedClassId, isBengali)
                    LaunchedEffect(Unit) {
                        viewModel.refreshDailyAiCreditsIfNeeded()
                    }
                    DoubtSolverScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        classId = normalizedClassId,
                        className = resolvedClassName,
                        classSubjects = classSubjects,
                        studentName = profile.name,
                        studentAvatarUri = profile.profileImageUri,
                        studentGooglePhotoUrl = authUserState?.photoUrl,
                        credits = aiCredits,
                        onConsumeCredit = { cost -> viewModel.consumeAiCredit(cost) },
                        onWatchAdForCredits = {
                            viewModel.addAiCreditsFromAd(com.example.data.ai.AiCreditPolicy.currentAdRewardCredits())
                        },
                        onReportAiResponse = { question, answer, subject, reason ->
                            viewModel.reportAiResponse(question, answer, subject, reason)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.MULTIPLAYER_BATTLE -> {
                    MultiplayerBattleScreen(
                        isBengali = isBengali,
                        viewModel = viewModel,
                        onBack = { viewModel.goBack() },
                        onRewardEarned = { xp, coins -> viewModel.addRewardBonus(xp, coins) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.AUDIO_PODCASTS -> {
                    AudioPodcastsScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        classId = profile.classId,
                        unlockedPodcasts = profile.unlockedPodcasts,
                        onUnlockPodcast = { title -> viewModel.unlockAudioPodcast(title) },
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.STUDY_PLANNER -> {
                    StudyPlannerScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.BOOKMARK_HUB -> {
                    BookmarkHubScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.STUDY_SQUADS -> {
                    StudySquadsScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.PROGRESS_DASHBOARD -> {
                    ProgressDashboardScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.BADGES -> {
                    com.example.ui.screens.BadgesScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.PDF_NOTES -> {
                    PdfNotesScreen(
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        classId = profile.classId,
                        isPro = profile.isPro || proPassStatus.isActive,
                        unlockedNotes = profile.unlockedNotes,
                        onUnlockNote = { noteId -> viewModel.unlockPdfNote(noteId) },
                        onNavigateToPyqPdf = { viewModel.navigateTo(AppScreen.PYQ_PDF_DOWNLOAD) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.PYQ_PDF_DOWNLOAD -> {
                    SolvedPyqPdfDownloadScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onNavigateToOriginal = { viewModel.navigateTo(AppScreen.ORIGINAL_PYQ_PDF_DOWNLOAD) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.ORIGINAL_PYQ_PDF_DOWNLOAD -> {
                    OriginalPyqPdfDownloadScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onNavigateToSolved = { viewModel.navigateTo(AppScreen.PYQ_PDF_DOWNLOAD) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.TEXTBOOKS -> {
                    TextbooksScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onNavigateToInternetArchiveSearch = { query ->
                            viewModel.navigateToInternetArchiveSearch(query)
                        },
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.LIVE_QUIZ -> {
                    LiveQuizScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.LIVE_MOCK_TEST -> {
                    LiveMockTestScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.INTERNET_ARCHIVE_SEARCH -> {
                    val searchQuery by viewModel.internetArchiveSearchQuery.collectAsState()
                    InternetArchiveSearchScreen(
                        initialQuery = searchQuery,
                        isBengali = isBengali,
                        onNavigate = { route ->
                            try {
                                val screen = AppScreen.valueOf(route)
                                viewModel.navigateTo(screen)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.ADMIN_PANEL -> {
                    AdminPanelScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = screenModifier
                    )
                }
                AppScreen.WEAKNESS_INSIGHT -> {
                    WeaknessInsightScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onStartRevision = { viewModel.navigateTo(AppScreen.MOCK) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.ALL_SUBJECTS -> {
                    val subjectsList by viewModel.subjects.collectAsState()
                    AllSubjectsScreen(
                        subjects = subjectsList,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onOpenSubjectDetail = { sub ->
                            viewModel.openSubjectDetail(sub)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.WALLET -> {
                    WalletScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.PRO_UPGRADE -> {
                    ProUpgradeScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onOpenWallet = { viewModel.navigateTo(AppScreen.WALLET) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.SUBJECT_DETAIL -> {
                    val selectedSubjectEntity by viewModel.selectedSubjectEntity.collectAsState()
                    val chaptersList by viewModel.chapters.collectAsState()
                    val topicsList by viewModel.topics.collectAsState()
                    val questionsList by viewModel.questions.collectAsState()

                    if (selectedSubjectEntity != null) {
                        val sub = selectedSubjectEntity!!
                        SubjectDetailScreen(
                            subject = sub,
                            chapters = chaptersList.filter { it.subjectId == sub.id },
                            topics = topicsList,
                            questions = questionsList,
                            isBengali = isBengali,
                            onBack = { viewModel.goBack() },
                            onOpenChapterDetail = { chapter ->
                                viewModel.openChapterDetail(chapter)
                            },
                            onStartAssessment = { mode, targetId, title ->
                                viewModel.startAssessment(mode, targetId, title)
                            },
                            onLearnTopic = { chapterId, topicId ->
                                viewModel.openTopicStudy(topicId)
                            },
                            getTestScore = { testId -> viewModel.getSubjectTestScore(testId) },
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            viewModel.recoverSubjectEntityOrHome()
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                AppScreen.CHAPTER_DETAIL -> {
                    val selectedChapterEntity by viewModel.selectedChapterEntity.collectAsState()
                    val selectedSubjectEntity by viewModel.selectedSubjectEntity.collectAsState()
                    val topicsList by viewModel.topics.collectAsState()

                    if (selectedChapterEntity != null) {
                        val ch = selectedChapterEntity!!
                        val chTopics = topicsList.filter { it.chapterId == ch.id }
                        ChapterDetailScreen(
                            chapter = ch,
                            topics = chTopics,
                            subjectColorLong = selectedSubjectEntity?.colorHex ?: 0xFF2563EBL,
                            isBengali = isBengali,
                            onBack = { viewModel.goBack() },
                            onSelectTopic = { topicId ->
                                viewModel.openTopicStudy(topicId)
                            },
                            onStartAssessment = { mode, targetId, title ->
                                viewModel.startAssessment(mode, targetId, title)
                            },
                            onViewContent = { title, content, solution ->
                                viewModel.openContentSolution(title, content, solution, initialTab = 0, chapterId = ch.id)
                            },
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            viewModel.recoverChapterEntityOrHome()
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                AppScreen.LEARN_TOPIC -> {
                    if (activeTopicStudy != null) {
                        val topic = activeTopicStudy!!
                        LearnTopicScreen(
                            topic = topic,
                            isBengali = isBengali,
                            viewModel = viewModel,
                            onBack = { viewModel.goBack() },
                            onStartPractice = { mode, targetId, title, setNumber ->
                                viewModel.startAssessment(mode, targetId, title, setNumber)
                            },
                            getQuestionCount = { topicId -> viewModel.getTopicQuestionCount(topicId) },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            viewModel.recoverTopicEntityOrHome()
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                AppScreen.VIDEO_LESSON -> {
                    val activeLesson by viewModel.activeVideoLesson.collectAsState()
                    val activeTopic by viewModel.activeVideoTopic.collectAsState()
                    if (activeLesson != null) {
                        VideoLessonScreen(
                            lesson = activeLesson!!,
                            topic = activeTopic,
                            isBengali = isBengali,
                            viewModel = viewModel,
                            onBack = { viewModel.closeVideoLesson() },
                            onStartQuiz = { mode, targetId, title ->
                                viewModel.startAssessment(mode, targetId, title)
                            },
                            onOpenDoubtSolver = { viewModel.navigateTo(AppScreen.DOUBT_SOLVER) },
                            onFullscreenChanged = { isVideoPlayerFullscreen = it },
                            onPlayerModeChanged = { isSingleVideoPlayerOpen = it },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        com.example.ui.screens.VideoHubScreen(
                            viewModel = viewModel,
                            isBengali = isBengali,
                            onBack = { viewModel.goBack() },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                AppScreen.TOPIC_QUIZ_SETS -> {
                    TopicQuizSetsScreen(
                        targetId = viewModel.topicQuizTargetId.ifBlank { activeTopicStudy?.id.orEmpty() },
                        title = viewModel.topicQuizTitle.ifBlank {
                            activeTopicStudy?.let { if (isBengali) it.titleBengali else it.titleEnglish }.orEmpty()
                        },
                        initialQuestionCount = viewModel.topicQuizQuestionCount,
                        isChapter = viewModel.topicQuizIsChapter,
                        isBengali = isBengali,
                        viewModel = viewModel,
                        onBack = { viewModel.goBack() },
                        onStartPractice = { mode, targetId, title, setNumber ->
                            viewModel.startAssessment(mode, targetId, title, setNumber)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.TOPIC_TEST_ZONE -> {
                    TopicTestZoneScreen(
                        targetId = viewModel.topicTestZoneTargetId.ifBlank { activeTopicStudy?.id.orEmpty() },
                        title = viewModel.topicTestZoneTitle.ifBlank {
                            activeTopicStudy?.let { if (isBengali) it.titleBengali else it.titleEnglish }.orEmpty()
                        },
                        initialQuestionCount = viewModel.topicTestZoneQuestionCount,
                        initialTab = viewModel.topicTestZoneInitialTab,
                        isBengali = isBengali,
                        viewModel = viewModel,
                        onBack = { viewModel.goBack() },
                        onStartAssessment = { mode, targetId, title, setNumber ->
                            viewModel.startAssessment(mode, targetId, title, setNumber)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.CONTENT_SOLUTION -> {
                    val matchingTopic = activeTopicStudy?.takeIf {
                        it.titleBengali == viewModel.contentSolutionTitle ||
                            it.titleEnglish == viewModel.contentSolutionTitle
                    }
                    com.example.ui.screens.ContentSolutionScreen(
                        title = viewModel.contentSolutionTitle,
                        contentData = viewModel.contentSolutionContent,
                        solutionData = viewModel.contentSolutionSolution,
                        initialTab = viewModel.contentSolutionInitialTab,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        topicSummary = matchingTopic?.let { if (isBengali) it.summaryBengali else it.summary },
                        topicKeyPoints = matchingTopic?.keyPoints ?: emptyList(),
                        topicAuthor = matchingTopic?.author
                    )
                }
                AppScreen.ASSESSMENT -> {
                    AssessmentScreen(
                        state = assessmentState,
                        isBengali = isBengali,
                        onSelectOption = { idx -> viewModel.selectOption(idx) },
                        onCheckOrSubmit = { viewModel.checkOrSubmitCurrentAnswer() },
                        onAdvanceNext = { viewModel.advanceToNextQuestion() },
                        onExit = { viewModel.exitAssessment() },
                        onNavigateToQuestion = { targetIdx -> viewModel.navigateToQuestion(targetIdx) },
                        onNextMockQuestion = { viewModel.nextMockQuestion() },
                        onPreviousMockQuestion = { viewModel.previousMockQuestion() },
                        onToggleMarkForReview = { qIdx -> viewModel.toggleMarkForReview(qIdx) },
                        onClearResponse = { viewModel.clearCurrentResponse() },
                        onSubmitMockTest = { viewModel.submitMockTest() },
                        onUseFiftyFifty = { viewModel.applyFiftyFiftyLifeline() },
                        onUseSkip = { viewModel.advanceToNextQuestion() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.RESULT -> {
                    latestResult?.let { result ->
                        ResultAnalysisScreen(
                            result = result,
                            isBengali = isBengali,
                            onRetryWeakArea = {
                                viewModel.startAssessment(
                                    com.example.data.model.AssessmentMode.WEAK_AREA,
                                    null,
                                    if (isBengali) "ভুল প্রশ্ন সংশোধন" else "Retry Mistakes"
                                )
                            },
                            onReturnHome = { viewModel.dismissResult() },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                AppScreen.EDIT_PROFILE -> {
                    val districts by viewModel.districts.collectAsState()
                    val districtSchoolsMap by viewModel.districtSchoolsMap.collectAsState()
                    val isLoadingDistricts by viewModel.isLoadingDistricts.collectAsState()
                    EditProfileScreen(
                        viewModel = viewModel,
                        profile = profile,
                        isBengali = isBengali,
                        districts = districts,
                        districtSchoolsMap = districtSchoolsMap,
                        isLoadingDistricts = isLoadingDistricts,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.MISTAKE_VAULT -> {
                    MistakeVaultScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        onStartMistakeQuiz = { mode, subjectId, title ->
                            viewModel.startAssessment(mode, subjectId, title)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.MAP_FORMULA_VAULT -> {
                    MapFormulaVaultScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.WRITING_LAB -> {
                    WritingLabScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.FOCUS_TIMER -> {
                    FocusTimerScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                AppScreen.PARENT_REPORT -> {
                    ParentReportScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onBack = { viewModel.goBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            }

            // Global persistent mini-player across the app when podcast is active
            if (currentScreen != AppScreen.AUDIO_PODCASTS && AudioPodcastManager.currentlyPlaying != null) {
                com.example.ui.components.PodcastMiniPlayer(
                    podcast = AudioPodcastManager.currentlyPlaying,
                    isPlaying = AudioPodcastManager.isPlaying,
                    progress = AudioPodcastManager.currentProgress,
                    currentPositionMs = AudioPodcastManager.currentPositionMs,
                    durationMs = AudioPodcastManager.durationMs,
                    playbackSpeed = AudioPodcastManager.playbackSpeed,
                    isBengali = isBengali,
                    hasPreviousTrack = false,
                    hasNextTrack = false,
                    onPlayPause = { AudioPodcastManager.togglePlayPause(context) },
                    onRewind10 = { AudioPodcastManager.seekRelative(-10000L, context) },
                    onForward10 = { AudioPodcastManager.seekRelative(10000L, context) },
                    onPreviousTrack = null,
                    onNextTrack = null,
                    onSeek = { fraction ->
                        val targetMs = (fraction * AudioPodcastManager.durationMs).toLong()
                        AudioPodcastManager.seekTo(targetMs, context)
                    },
                    onSpeedChange = { speed ->
                        AudioPodcastManager.setSpeed(speed, context)
                    },
                    onClose = {
                        AudioPodcastManager.stop(context)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .then(
                            if (showBottomBar) Modifier.padding(bottom = 2.dp)
                            else Modifier.navigationBarsPadding().padding(bottom = 2.dp)
                        )
                )
            }
        }
        }
    }
}
}
}
