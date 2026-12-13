package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.QuestionItem
import com.example.data.model.QuestionType
import com.example.data.model.StudentProfile
import com.example.data.model.toBengaliDigits
import com.example.ui.components.AdMobBanner
import com.example.ui.components.AdRewardType
import com.example.ui.components.RewardedAdDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiplayerBattleScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    viewModel: DeshExamViewModel? = null,
    onRewardEarned: (xp: Int, coins: Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val battlePrefs = remember(context) {
        context.getSharedPreferences("battle_arena_stats", Context.MODE_PRIVATE)
    }
    var battleWins by remember { mutableIntStateOf(battlePrefs.getInt("wins", 0)) }
    var battleWinStreak by remember { mutableIntStateOf(battlePrefs.getInt("win_streak", 0)) }

    val studentProfile by (viewModel?.studentProfile?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(StudentProfile()) })
    val subjectsList by (viewModel?.subjects?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val chaptersList by (viewModel?.chapters?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val topicsList by (viewModel?.topics?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val currentClassId = studentProfile.classId.ifBlank { "class_10_wbbse" }

    // Screen Sub-State: 0 = Setup/Configuration, 1 = Searching / Live Battle Arena, 2 = Result
    var battleStage by remember { mutableIntStateOf(0) }

    // Configuration states chosen by the user
    var selectedSubjectId by remember { mutableStateOf<String?>("all") }
    var selectedChapterId by remember { mutableStateOf<String?>("all") }
    var selectedTopicId by remember { mutableStateOf<String?>("all") }
    var selectedQuestionCount by remember { mutableIntStateOf(5) }
    var selectedTimerSeconds by remember { mutableIntStateOf(15) }
    var selectedDifficulty by remember { mutableStateOf("mixed") } // mixed, easy, medium, hard
    var selectedArenaTier by remember { mutableIntStateOf(0) } // 0 = Free, 50 = 50-Coin Tier (+100 win bonus), 100 = 100-Coin Tier (+200 win bonus)
    var matchMode by remember { mutableStateOf("online_peer") }
    var roomSubMode by remember { mutableStateOf("create") } // create, join
    var generatedRoomCode by remember { mutableStateOf("ES-${(1000..9999).random()}") }
    var joinRoomCodeInput by remember { mutableStateOf("") }

    // Active Battle states
    var isSearching by remember { mutableStateOf(false) }
    var matchFoundAnim by remember { mutableStateOf(false) }
    var opponentName by remember { mutableStateOf("") }
    var opponentSchool by remember { mutableStateOf("") }
    var opponentDistrict by remember { mutableStateOf("") }

    var battleQuestions by remember { mutableStateOf<List<QuestionItem>>(emptyList()) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isTimedOut by remember { mutableStateOf(false) }

    var myScore by remember { mutableIntStateOf(0) }
    var opponentScore by remember { mutableIntStateOf(0) }
    var is2XBonusClaimed by remember { mutableStateOf(false) }
    var bonusXpAwarded by remember { mutableIntStateOf(0) }
    var bonusCoinsAwarded by remember { mutableIntStateOf(0) }
    var matchArenaBonusCoins by remember { mutableIntStateOf(0) }
    var matchEarnedXp by remember { mutableIntStateOf(0) }
    var matchEarnedCoins by remember { mutableIntStateOf(0) }
    var showDoubleXpAdDialog by remember { mutableStateOf(false) }

    // Per-match performance & review tracking
    var questionResults by remember { mutableStateOf<List<Boolean?>>(emptyList()) }
    var userSelectedOptions by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var correctCount by remember { mutableIntStateOf(0) }
    var currentCombo by remember { mutableIntStateOf(0) }
    var lastEarnedPoints by remember { mutableIntStateOf(0) }
    var showReviewAnswers by remember { mutableStateOf(false) }

    val maxSpeedPoints = when (selectedDifficulty) {
        "hard" -> 20
        "easy" -> 12
        else -> 15
    }
    val baseCorrectPoints = when (selectedDifficulty) {
        "hard" -> 15
        else -> 10
    }

    // Live Question Timer
    var secondsRemaining by remember { mutableIntStateOf(selectedTimerSeconds) }

    BackHandler(enabled = battleStage > 0) {
        isSearching = false
        battleStage = 0
    }

    val className = remember(currentClassId, isBengali) {
        if (isBengali) {
            when {
                currentClassId.contains("class_5") -> "পঞ্চম শ্রেণি"
                currentClassId.contains("class_6") -> "ষষ্ঠ শ্রেণি"
                currentClassId.contains("class_7") -> "সপ্তম শ্রেণি"
                currentClassId.contains("class_8") -> "অষ্টম শ্রেণি"
                currentClassId.contains("class_9") -> "নবম শ্রেণি"
                currentClassId.contains("class_11") -> "একাদশ শ্রেণি"
                currentClassId.contains("class_12") -> "দ্বাদশ শ্রেণি"
                else -> "দশম শ্রেণি (মাধ্যমিক)"
            }
        } else {
            when {
                currentClassId.contains("class_5") -> "Class 5"
                currentClassId.contains("class_6") -> "Class 6"
                currentClassId.contains("class_7") -> "Class 7"
                currentClassId.contains("class_8") -> "Class 8"
                currentClassId.contains("class_9") -> "Class 9"
                currentClassId.contains("class_11") -> "Class 11"
                currentClassId.contains("class_12") -> "Class 12"
                else -> "Class 10 (Madhyamik)"
            }
        }
    }

    val availableChapters = remember(selectedSubjectId, chaptersList) {
        if (selectedSubjectId == null || selectedSubjectId == "all") emptyList()
        else chaptersList.filter { it.subjectId == selectedSubjectId }
    }

    val availableTopics = remember(selectedChapterId, topicsList) {
        if (selectedChapterId == null || selectedChapterId == "all") emptyList()
        else topicsList.filter { it.chapterId == selectedChapterId }
    }

    fun advanceToNextQuestion() {
        if (currentQuestionIndex < battleQuestions.size - 1) {
            currentQuestionIndex++
            selectedOptionIndex = null
            isTimedOut = false
            secondsRemaining = selectedTimerSeconds
        } else {
            battleStage = 2
            val won = myScore > opponentScore
            if (won) {
                battleWins += 1
                battleWinStreak += 1
            } else if (myScore < opponentScore) {
                battleWinStreak = 0
            }
            battlePrefs.edit()
                .putInt("wins", battleWins)
                .putInt("win_streak", battleWinStreak)
                .apply()

            val arenaWinBonus = if (won && selectedArenaTier > 0) selectedArenaTier * 2 else 0
            matchArenaBonusCoins = arenaWinBonus
            val finalMatchXp = if (myScore > 0) myScore else 10
            val finalMatchCoins = (myScore / 2).coerceAtLeast(10) + arenaWinBonus
            matchEarnedXp = finalMatchXp
            matchEarnedCoins = finalMatchCoins
            onRewardEarned(finalMatchXp, finalMatchCoins)
        }
    }

    fun launchChallenge() {
        if (matchMode == "create_room" && roomSubMode == "join") {
            val cleanedCode = joinRoomCodeInput.trim()
            if (cleanedCode.length < 4) {
                Toast.makeText(
                    context,
                    if (isBengali) "সঠিক রুম কোড লিখুন (যেমন: ES-1234)" else "Enter a valid room code (e.g. ES-1234)",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }
        if (selectedArenaTier > 0 && studentProfile.coins < selectedArenaTier) {
            Toast.makeText(
                context,
                if (isBengali) {
                    "এই অ্যারেনার জন্য কমপক্ষে ${selectedArenaTier.toBengaliDigits()} স্টাডি কয়েন প্রয়োজন"
                } else {
                    "Requires at least $selectedArenaTier study coins for this arena"
                },
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        battleStage = 1
        isSearching = true
        matchFoundAnim = false
        currentQuestionIndex = 0
        selectedOptionIndex = null
        isTimedOut = false
        myScore = 0
        opponentScore = 0
        is2XBonusClaimed = false
        bonusXpAwarded = 0
        bonusCoinsAwarded = 0
        matchArenaBonusCoins = 0
        matchEarnedXp = 0
        matchEarnedCoins = 0
        correctCount = 0
        currentCombo = 0
        lastEarnedPoints = 0
        userSelectedOptions = emptyMap()
        questionResults = emptyList()
        showReviewAnswers = false

        scope.launch {
            val fetchCount = if (selectedDifficulty == "mixed") selectedQuestionCount else (selectedQuestionCount * 3).coerceAtMost(60)
            val qs = if (viewModel != null) {
                viewModel.getRandomBattleQuestions(
                    subjectId = if (selectedSubjectId == "all") null else selectedSubjectId,
                    chapterId = if (selectedChapterId == "all") null else selectedChapterId,
                    topicId = if (selectedTopicId == "all") null else selectedTopicId,
                    count = fetchCount
                )
            } else {
                emptyList()
            }

            val targetDiff = when (selectedDifficulty) {
                "easy" -> Difficulty.EASY
                "medium" -> Difficulty.MEDIUM
                "hard" -> Difficulty.HARD
                else -> null
            }
            val prioritized = if (targetDiff != null && qs.isNotEmpty()) {
                val matching = qs.filter { it.difficulty == targetDiff }
                val others = qs.filter { it.difficulty != targetDiff }
                (matching + others).take(selectedQuestionCount)
            } else {
                qs.take(selectedQuestionCount)
            }

            battleQuestions = if (prioritized.isNotEmpty()) prioritized else listOf(
                QuestionItem(
                    id = "b1",
                    topicId = "t1",
                    chapterId = "ch1",
                    subjectId = "s1",
                    type = QuestionType.MCQ,
                    difficulty = targetDiff ?: Difficulty.MEDIUM,
                    question = if (isBengali) "দূরত্বের আন্তর্জাতিক একক কোনটি?" else "Which is the SI unit of distance?",
                    options = if (isBengali) listOf("মিটার", "গ্রাম-ভার", "পাউন্ডাল", "ডাইন") else listOf("Meter", "Gram-force", "Poundal", "Dyne"),
                    correctOptionIndex = 0,
                    correctAnswerText = if (isBengali) "মিটার" else "Meter",
                    explanation = if (isBengali) "মিটার হলো দূরত্বের আন্তর্জাতিক একক।" else "Meter is the SI unit of distance."
                )
            )
            questionResults = List(battleQuestions.size) { null }

            val searchDelay = if (matchMode == "online_peer") 1800L else 2000L
            delay(searchDelay)

            val opponents = when {
                currentClassId.contains("class_5") -> listOf(
                    Triple("সৌম্যদীপ রায়", "বাঁকুড়া মডেল প্রাইমারি", "বাঁকুড়া"),
                    Triple("অঙ্কিতা মণ্ডল", "মেদিনীপুর টাউন জুনিয়র স্কুল", "পশ্চিম মেদিনীপুর"),
                    Triple("দেবজ্যোতি সাহা", "হাওড়া আদর্শ বিদ্যালয়", "হাওড়া")
                )
                currentClassId.contains("class_6") || currentClassId.contains("class_7") || currentClassId.contains("class_8") -> listOf(
                    Triple("সায়ন মুখার্জী", "বর্ধমান বিদ্যার্থী ভবন", "পূর্ব বর্ধমান"),
                    Triple("শ্রেয়া সেনগুপ্ত", "কৃষ্ণনগর হাই স্কুল", "নদীয়া"),
                    Triple("তানিশা খাতুন", "মুর্শিদাবাদ জুনিয়র অ্যাকাডেমি", "মুর্শিদাবাদ")
                )
                currentClassId.contains("class_11") || currentClassId.contains("class_12") -> listOf(
                    Triple("রাহুল চক্রবর্তী", "বেথুন কলেজিয়েট", "কলকাতা"),
                    Triple("আকাশ ব্যানার্জি", "যাদবপুর উচ্চ বিদ্যালয়", "কলকাতা"),
                    Triple("শুভজিৎ বিশ্বাস", "বারাসাত মহাত্মা গান্ধী স্কুল", "উত্তর ২৪ পরগনা")
                )
                else -> listOf(
                    Triple("রোহিত শর্মা", "হিন্দু স্কুল", "কলকাতা"),
                    Triple("অনন্যা মুখোপাধ্যায়", "যাদবপুর বিদ্যাপীঠ", "কলকাতা"),
                    Triple("অয়ন পাল", "মালদা জিলা স্কুল", "মালদা"),
                    Triple("দেবস্মিতা ঘোষ", "শিলিগুড়ি হাই স্কুল", "দার্জিলিং")
                )
            }
            val randomOpponent = opponents.random()
            val activeRoomCode = if (roomSubMode == "join") joinRoomCodeInput.trim().uppercase() else generatedRoomCode
            opponentName = if (matchMode == "create_room") {
                if (isBengali) "সহপাঠী বন্ধু" else "Classmate Friend"
            } else randomOpponent.first
            opponentSchool = if (matchMode == "create_room") {
                if (isBengali) "রুম কোড: ${activeRoomCode.toBengaliDigits()}" else "Room: $activeRoomCode"
            } else randomOpponent.second
            opponentDistrict = if (matchMode == "create_room") {
                if (isBengali) "পশ্চিমবঙ্গ" else "West Bengal"
            } else randomOpponent.third

            matchFoundAnim = true
            delay(1100)

            isSearching = false
            secondsRemaining = selectedTimerSeconds
        }
    }

    // Live Countdown Timer loop
    LaunchedEffect(isSearching, currentQuestionIndex, battleStage) {
        if (battleStage == 1 && !isSearching && currentQuestionIndex < battleQuestions.size) {
            secondsRemaining = selectedTimerSeconds
            isTimedOut = false

            while (secondsRemaining > 0 && selectedOptionIndex == null) {
                delay(1000)
                if (selectedOptionIndex != null) break
                secondsRemaining--
            }

            if (secondsRemaining <= 0 && selectedOptionIndex == null) {
                isTimedOut = true
                currentCombo = 0
                lastEarnedPoints = 0
                if (currentQuestionIndex in questionResults.indices) {
                    questionResults = questionResults.toMutableList().also { it[currentQuestionIndex] = false }
                }
                delay(1100)
                advanceToNextQuestion()
            }
        }
    }

    // Live Opponent response simulation (scaled by selected difficulty)
    LaunchedEffect(isSearching, currentQuestionIndex, battleStage) {
        if (battleStage == 1 && !isSearching) {
            val opponentAnswerDelay = ((selectedTimerSeconds * 250L)..(selectedTimerSeconds * 650L)).random()
            delay(opponentAnswerDelay)
            val accuracyThreshold = when (selectedDifficulty) {
                "easy" -> 5
                "hard" -> 2
                else -> 3
            }
            if ((0..10).random() >= accuracyThreshold) {
                val speedBonus = if (opponentAnswerDelay < (selectedTimerSeconds * 400L)) maxSpeedPoints else baseCorrectPoints
                opponentScore += speedBonus
            }
        }
    }

    val activeQuestion = battleQuestions.getOrNull(currentQuestionIndex)

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = when (battleStage) {
                                0 -> if (isBengali) "১ বনাম ১ কুইজ লড়াই" else "1v1 Quiz Battle Setup"
                                1 -> if (isBengali) "লাইভ ১ বনাম ১ লড়াই" else "Live 1v1 Battle"
                                else -> if (isBengali) "লড়াইয়ের ফলাফল" else "Battle Result"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) "$className • দ্রুতগতির মেধা লড়াই" else "$className • Real-time Quiz Arena",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (battleStage > 0) {
                                isSearching = false
                                battleStage = 0
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("battle_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "ফিরে যান" else "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (battleStage == 0) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            val diffLabel = when (selectedDifficulty) {
                                "easy" -> if (isBengali) "সহজ" else "Easy"
                                "medium" -> if (isBengali) "মাঝারি" else "Medium"
                                "hard" -> if (isBengali) "কঠিন" else "Hard"
                                else -> if (isBengali) "মিশ্র" else "Mixed"
                            }
                            val arenaSuffix = if (selectedArenaTier > 0) {
                                if (isBengali) " • জয়ে +${(selectedArenaTier * 2).toBengaliDigits()} কয়েন" else " • Win +${selectedArenaTier * 2} coins"
                            } else {
                                if (isBengali) " • +${maxSpeedPoints.toBengaliDigits()} পয়েন্ট" else " • +$maxSpeedPoints pts"
                            }
                            Text(
                                text = if (isBengali) {
                                    "${selectedQuestionCount.toBengaliDigits()}টি প্রশ্ন • ${selectedTimerSeconds.toBengaliDigits()} সে. • $diffLabel$arenaSuffix"
                                } else {
                                    "$selectedQuestionCount Qs • ${selectedTimerSeconds}s • $diffLabel$arenaSuffix"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { launchChallenge() },
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_1v1_custom_challenge_btn"),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(PrimaryIndigo, Color(0xFF6D28D9))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FlashOn,
                                        contentDescription = null,
                                        tint = ExamGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = when {
                                            matchMode == "create_room" && roomSubMode == "join" ->
                                                if (isBengali) "রুমে যুক্ত হয়ে লড়াই শুরু করুন" else "Join Room & Start Battle"
                                            else ->
                                                if (isBengali) "১ বনাম ১ লড়াই শুরু করুন" else "Start 1v1 Battle"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (battleStage == 1 && !isSearching) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AdMobBanner(
                            isBengali = isBengali,
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (battleStage) {
                // ==========================================
                // 0. CUSTOM CHALLENGE CONFIGURATION SCREEN
                // ==========================================
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Compact Illustrated Hero Strip + Personal Battle Record Strip
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_tool_battle),
                                            contentDescription = if (isBengali) "১ বনাম ১ কুইজ লড়াই" else "1v1 Quiz Battle",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isBengali) "সহপাঠীদের সাথে ১ বনাম ১ লড়াই" else "Live 1v1 Peer Challenge",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isBengali) {
                                                    "বিষয়, মান ও সময় বেছে দ্রুত সঠিক উত্তরে পয়েন্ট জিতুন"
                                                } else {
                                                    "Pick subject, difficulty & timer to challenge peers live"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )

                                    // Ultra-slim Personal Battle Stats Strip
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        BattleMiniStatItem(
                                            icon = Icons.Default.EmojiEvents,
                                            iconTint = SecondaryEmerald,
                                            label = if (isBengali) "মোট জয়" else "Wins",
                                            value = if (isBengali) battleWins.toBengaliDigits() else battleWins.toString(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(18.dp)
                                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                        )
                                        BattleMiniStatItem(
                                            icon = Icons.Default.LocalFireDepartment,
                                            iconTint = Color(0xFFD97706),
                                            label = if (isBengali) "জয়ের ধারা" else "Streak",
                                            value = if (isBengali) battleWinStreak.toBengaliDigits() else battleWinStreak.toString(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(18.dp)
                                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                        )
                                        BattleMiniStatItem(
                                            icon = Icons.Default.MonetizationOn,
                                            iconTint = PrimaryIndigo,
                                            label = if (isBengali) "স্টাডি কয়েন" else "Coins",
                                            value = if (isBengali) studentProfile.coins.toBengaliDigits() else studentProfile.coins.toString(),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // 1-TAP QUICK PRESETS ROW
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("battle_presets_row"),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val isBlitz = selectedQuestionCount == 5 && selectedTimerSeconds == 10
                                val isStandard = selectedQuestionCount == 10 && selectedTimerSeconds == 15
                                val isMarathon = selectedQuestionCount == 20 && selectedTimerSeconds == 20

                                BattlePresetChip(
                                    icon = Icons.Default.FlashOn,
                                    title = if (isBengali) "ব্লিৎজ" else "Blitz",
                                    subtitle = if (isBengali) "৫ প্রশ্ন • ১০ সে." else "5 Q • 10s",
                                    isSelected = isBlitz,
                                    accent = Color(0xFFD97706),
                                    onClick = {
                                        selectedQuestionCount = 5
                                        selectedTimerSeconds = 10
                                        selectedDifficulty = "mixed"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("preset_blitz_btn")
                                )
                                BattlePresetChip(
                                    icon = Icons.Default.Verified,
                                    title = if (isBengali) "স্ট্যান্ডার্ড" else "Standard",
                                    subtitle = if (isBengali) "১০ প্রশ্ন • ১৫ সে." else "10 Q • 15s",
                                    isSelected = isStandard,
                                    accent = PrimaryIndigo,
                                    onClick = {
                                        selectedQuestionCount = 10
                                        selectedTimerSeconds = 15
                                        selectedDifficulty = "medium"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("preset_standard_btn")
                                )
                                BattlePresetChip(
                                    icon = Icons.Default.WorkspacePremium,
                                    title = if (isBengali) "ম্যারাথন" else "Marathon",
                                    subtitle = if (isBengali) "২০ প্রশ্ন • ২০ সে." else "20 Q • 20s",
                                    isSelected = isMarathon,
                                    accent = SecondaryEmerald,
                                    onClick = {
                                        selectedQuestionCount = 20
                                        selectedTimerSeconds = 20
                                        selectedDifficulty = "hard"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("preset_marathon_btn")
                                )
                            }
                        }

                        // UNIFIED SYLLABUS CARD (Subject + dynamic Chapter + Topic)
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    // Subject Row
                                    BattleSectionHeader(
                                        icon = Icons.AutoMirrored.Filled.MenuBook,
                                        iconTint = PrimaryIndigo,
                                        title = if (isBengali) "বিষয় বেছে নিন" else "Select Subject"
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        item {
                                            val isAll = selectedSubjectId == "all" || selectedSubjectId == null
                                            BattleCompactChip(
                                                label = if (isBengali) "সকল বিষয়" else "All Subjects",
                                                isSelected = isAll,
                                                selectedColor = PrimaryIndigo,
                                                onClick = {
                                                    selectedSubjectId = "all"
                                                    selectedChapterId = "all"
                                                    selectedTopicId = "all"
                                                }
                                            )
                                        }
                                        items(subjectsList) { sub ->
                                            val isSelected = selectedSubjectId == sub.id
                                            BattleCompactChip(
                                                label = if (isBengali) sub.nameBengali else sub.nameEnglish,
                                                isSelected = isSelected,
                                                selectedColor = PrimaryIndigo,
                                                onClick = {
                                                    selectedSubjectId = sub.id
                                                    selectedChapterId = "all"
                                                    selectedTopicId = "all"
                                                }
                                            )
                                        }
                                    }

                                    // Dynamic Chapter Row
                                    if (selectedSubjectId != null && selectedSubjectId != "all" && availableChapters.isNotEmpty()) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        )
                                        BattleSectionHeader(
                                            icon = Icons.Default.Bookmark,
                                            iconTint = SecondaryEmerald,
                                            title = if (isBengali) "অধ্যায় বেছে নিন" else "Select Chapter"
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            item {
                                                val isAll = selectedChapterId == "all" || selectedChapterId == null
                                                BattleCompactChip(
                                                    label = if (isBengali) "সকল অধ্যায়" else "All Chapters",
                                                    isSelected = isAll,
                                                    selectedColor = SecondaryEmerald,
                                                    onClick = {
                                                        selectedChapterId = "all"
                                                        selectedTopicId = "all"
                                                    }
                                                )
                                            }
                                            items(availableChapters) { ch ->
                                                val isSelected = selectedChapterId == ch.id
                                                BattleCompactChip(
                                                    label = ch.title,
                                                    isSelected = isSelected,
                                                    selectedColor = SecondaryEmerald,
                                                    onClick = {
                                                        selectedChapterId = ch.id
                                                        selectedTopicId = "all"
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Dynamic Topic Row
                                    if (selectedChapterId != null && selectedChapterId != "all" && availableTopics.isNotEmpty()) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        )
                                        BattleSectionHeader(
                                            icon = Icons.Default.Lightbulb,
                                            iconTint = Color(0xFFD97706),
                                            title = if (isBengali) "টপিক বেছে নিন" else "Select Topic"
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            item {
                                                val isAll = selectedTopicId == "all" || selectedTopicId == null
                                                BattleCompactChip(
                                                    label = if (isBengali) "সকল টপিক" else "All Topics",
                                                    isSelected = isAll,
                                                    selectedColor = Color(0xFFD97706),
                                                    onClick = { selectedTopicId = "all" }
                                                )
                                            }
                                            items(availableTopics) { top ->
                                                val isSelected = selectedTopicId == top.id
                                                BattleCompactChip(
                                                    label = top.title,
                                                    isSelected = isSelected,
                                                    selectedColor = Color(0xFFD97706),
                                                    onClick = { selectedTopicId = top.id }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // UNIFIED MATCH SETTINGS CARD (Question Count + Timer + Difficulty + Arena Tier + Mode)
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Question Count
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        BattleSectionHeader(
                                            icon = Icons.Default.FormatListNumbered,
                                            iconTint = PrimaryIndigo,
                                            title = if (isBengali) "প্রশ্ন সংখ্যা" else "Questions"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(5, 10, 15, 20).forEach { qCount ->
                                                val isSelected = selectedQuestionCount == qCount
                                                val label = if (isBengali) "${qCount.toBengaliDigits()}টি" else "$qCount Qs"
                                                BattleOptionPill(
                                                    label = label,
                                                    isSelected = isSelected,
                                                    onClick = { selectedQuestionCount = qCount },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )

                                    // Timer Per Question
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        BattleSectionHeader(
                                            icon = Icons.Default.Timer,
                                            iconTint = Color(0xFFD97706),
                                            title = if (isBengali) "প্রতি প্রশ্নের সময়" else "Time per Question"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(10, 15, 20, 30).forEach { sec ->
                                                val isSelected = selectedTimerSeconds == sec
                                                val label = if (isBengali) "${sec.toBengaliDigits()} সে." else "${sec}s"
                                                BattleOptionPill(
                                                    label = label,
                                                    isSelected = isSelected,
                                                    onClick = { selectedTimerSeconds = sec },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )

                                    // Difficulty Level
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            BattleSectionHeader(
                                                icon = Icons.Default.Tune,
                                                iconTint = SecondaryEmerald,
                                                title = if (isBengali) "প্রশ্নের মান" else "Difficulty"
                                            )
                                            Text(
                                                text = if (isBengali) {
                                                    "দ্রুত উত্তরে +${maxSpeedPoints.toBengaliDigits()} পয়েন্ট"
                                                } else {
                                                    "Speed +$maxSpeedPoints pts"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = SecondaryEmerald
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val diffOptions = listOf(
                                                "mixed" to (if (isBengali) "মিশ্র" else "Mixed"),
                                                "easy" to (if (isBengali) "সহজ" else "Easy"),
                                                "medium" to (if (isBengali) "মাঝারি" else "Medium"),
                                                "hard" to (if (isBengali) "কঠিন" else "Hard")
                                            )
                                            diffOptions.forEach { (key, label) ->
                                                BattleOptionPill(
                                                    label = label,
                                                    isSelected = selectedDifficulty == key,
                                                    onClick = { selectedDifficulty = key },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("battle_diff_$key")
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )

                                    // Study Coin Arena Bonus Tier
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            BattleSectionHeader(
                                                icon = Icons.Default.WorkspacePremium,
                                                iconTint = Color(0xFFD97706),
                                                title = if (isBengali) "স্টাডি কয়েন পুরস্কার স্তর" else "Study Coin Reward Tier"
                                            )
                                            Text(
                                                text = if (isBengali) {
                                                    "আপনার: ${studentProfile.coins.toBengaliDigits()} কয়েন"
                                                } else {
                                                    "Yours: ${studentProfile.coins}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val tiers = listOf(
                                                Triple(0, if (isBengali) "ফ্রি" else "Free", if (isBengali) "সাধারণ বোনাস" else "Standard"),
                                                Triple(50, if (isBengali) "৫০ কয়েন" else "50 Coins", if (isBengali) "জয়ে +১০০" else "Win +100"),
                                                Triple(100, if (isBengali) "১০০ কয়েন" else "100 Coins", if (isBengali) "জয়ে +২০০" else "Win +200")
                                            )
                                            tiers.forEach { (tierCoins, titleText, bonusText) ->
                                                val isSelected = selectedArenaTier == tierCoins
                                                val isLocked = tierCoins > 0 && studentProfile.coins < tierCoins
                                                Surface(
                                                    onClick = {
                                                        if (isLocked) {
                                                            Toast.makeText(
                                                                context,
                                                                if (isBengali) {
                                                                    "আনলক করতে ${tierCoins.toBengaliDigits()} স্টাডি কয়েন প্রয়োজন"
                                                                } else {
                                                                    "Need $tierCoins study coins to unlock"
                                                                },
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        } else {
                                                            selectedArenaTier = tierCoins
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = when {
                                                        isSelected -> Color(0xFFD97706)
                                                        isLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                    },
                                                    border = BorderStroke(
                                                        width = 1.dp,
                                                        color = if (isSelected) Color(0xFFD97706) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("battle_arena_tier_$tierCoins")
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            if (isLocked) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Lock,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(11.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = titleText,
                                                                style = MaterialTheme.typography.labelMedium.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 12.sp
                                                                ),
                                                                color = when {
                                                                    isSelected -> Color.White
                                                                    isLocked -> MaterialTheme.colorScheme.onSurfaceVariant
                                                                    else -> MaterialTheme.colorScheme.onSurface
                                                                },
                                                                maxLines = 1
                                                            )
                                                        }
                                                        Text(
                                                            text = bonusText,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                            color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )

                                    // Matchmaking Mode
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        BattleSectionHeader(
                                            icon = Icons.Default.Group,
                                            iconTint = Color(0xFF7C3AED),
                                            title = if (isBengali) "খেলার ধরন" else "Match Mode"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val isOnline = matchMode == "online_peer"
                                            Surface(
                                                onClick = { matchMode = "online_peer" },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isOnline) SecondaryEmerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (isOnline) SecondaryEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                                    .testTag("battle_mode_online")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Public,
                                                        contentDescription = null,
                                                        tint = if (isOnline) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isBengali) "অনলাইন ম্যাচ" else "Online Match",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = if (isOnline) FontWeight.Bold else FontWeight.SemiBold,
                                                            fontSize = 12.5.sp
                                                        ),
                                                        color = if (isOnline) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            val isFriend = matchMode == "create_room"
                                            Surface(
                                                onClick = { matchMode = "create_room" },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isFriend) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (isFriend) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                                    .testTag("battle_mode_room")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.MeetingRoom,
                                                        contentDescription = null,
                                                        tint = if (isFriend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isBengali) "রুম কোড" else "Room Code",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = if (isFriend) FontWeight.Bold else FontWeight.SemiBold,
                                                            fontSize = 12.5.sp
                                                        ),
                                                        color = if (isFriend) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        if (matchMode == "create_room") {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.28f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    // Create vs Join compact toggle
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        val isCreate = roomSubMode == "create"
                                                        BattleOptionPill(
                                                            label = if (isBengali) "রুম তৈরি করুন" else "Create Room",
                                                            isSelected = isCreate,
                                                            onClick = { roomSubMode = "create" },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("room_submode_create")
                                                        )
                                                        BattleOptionPill(
                                                            label = if (isBengali) "রুমে যুক্ত হন" else "Join Room",
                                                            isSelected = !isCreate,
                                                            onClick = { roomSubMode = "join" },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("room_submode_join")
                                                        )
                                                    }

                                                    if (roomSubMode == "create") {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = if (isBengali) {
                                                                        "কোড: ${generatedRoomCode.toBengaliDigits()}"
                                                                    } else {
                                                                        "Code: $generatedRoomCode"
                                                                    },
                                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                                    color = MaterialTheme.colorScheme.primary
                                                                )
                                                                Text(
                                                                    text = if (isBengali) {
                                                                        "সহপাঠীকে পাঠিয়ে একই ম্যাচে যুক্ত হন"
                                                                    } else {
                                                                        "Share with a friend to battle together"
                                                                    },
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                            FilledTonalIconButton(
                                                                onClick = {
                                                                    clipboardManager.setText(AnnotatedString(generatedRoomCode))
                                                                    Toast.makeText(
                                                                        context,
                                                                        if (isBengali) "রুম কোড কপি হয়েছে!" else "Room code copied!",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                },
                                                                modifier = Modifier
                                                                    .size(36.dp)
                                                                    .testTag("room_code_copy_btn")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.ContentCopy,
                                                                    contentDescription = if (isBengali) "কোড কপি করুন" else "Copy Code",
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                            FilledTonalIconButton(
                                                                onClick = {
                                                                    val shareBody = if (isBengali) {
                                                                        "আমার সাথে ExamSaathi-তে ১ বনাম ১ কুইজ লড়াইয়ে যুক্ত হও! রুম কোড: $generatedRoomCode ($className)"
                                                                    } else {
                                                                        "Join my 1v1 Quiz Battle on ExamSaathi! Room Code: $generatedRoomCode ($className)"
                                                                    }
                                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                                        type = "text/plain"
                                                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                                                    }
                                                                    context.startActivity(
                                                                        Intent.createChooser(
                                                                            sendIntent,
                                                                            if (isBengali) "রুম কোড শেয়ার করুন" else "Share Room Code"
                                                                        )
                                                                    )
                                                                },
                                                                modifier = Modifier
                                                                    .size(36.dp)
                                                                    .testTag("room_code_share_btn")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Share,
                                                                    contentDescription = if (isBengali) "কোড শেয়ার করুন" else "Share Code",
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        OutlinedTextField(
                                                            value = joinRoomCodeInput,
                                                            onValueChange = { if (it.length <= 10) joinRoomCodeInput = it.uppercase() },
                                                            placeholder = {
                                                                Text(
                                                                    text = if (isBengali) "বন্ধুর রুম কোড লিখুন (যেমন: ES-1234)" else "Enter friend's code (e.g. ES-1234)",
                                                                    style = MaterialTheme.typography.bodySmall
                                                                )
                                                            },
                                                            singleLine = true,
                                                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .testTag("join_room_code_input")
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // 1. LIVE BATTLE ARENA & MATCHMAKING SCREEN
                // ==========================================
                1 -> {
                    if (isSearching) {
                        val infiniteTransition = rememberInfiniteTransition(label = "radar")
                        val radarPulse by infiniteTransition.animateFloat(
                            initialValue = 0.85f,
                            targetValue = 1.28f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1100, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulse"
                        )
                        val radarAlpha by infiniteTransition.animateFloat(
                            initialValue = 0.25f,
                            targetValue = 0.7f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1100, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "alpha"
                        )

                        Column(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top Match Info Pill
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.25f))
                            ) {
                                val subLabel = if (selectedSubjectId == "all" || selectedSubjectId == null) {
                                    if (isBengali) "সকল বিষয়" else "All Subjects"
                                } else {
                                    subjectsList.find { it.id == selectedSubjectId }
                                        ?.let { if (isBengali) it.nameBengali else it.nameEnglish } ?: ""
                                }
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SportsKabaddi,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isBengali) {
                                            "$className • $subLabel (${selectedQuestionCount.toBengaliDigits()}টি প্রশ্ন)"
                                        } else {
                                            "$className • $subLabel ($selectedQuestionCount Qs)"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Center Radar & Avatar Matchup
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // You (Player)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(PrimaryIndigo, Color(0xFF7C3AED))
                                                    )
                                                )
                                                .border(2.5.dp, ExamGold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = studentProfile.name.trim().take(1).ifBlank { if (isBengali) "আ" else "Y" },
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (isBengali) "আপনি" else "You",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = studentProfile.name.ifBlank { if (isBengali) "শিক্ষার্থী" else "Student" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Center VS Badge with Pulsing Ring
                                    Box(
                                        modifier = Modifier.size(76.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(70.dp)
                                                .scale(radarPulse)
                                                .clip(CircleShape)
                                                .background(PrimaryIndigo.copy(alpha = radarAlpha * 0.25f))
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = if (matchFoundAnim) SecondaryEmerald else PrimaryIndigo,
                                            border = BorderStroke(2.dp, ExamGold),
                                            modifier = Modifier.size(54.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (matchFoundAnim) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(26.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = if (isBengali) "বনাম" else "VS",
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = FontWeight.Black,
                                                            color = Color.White
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Opponent (Scanning / Found)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (matchFoundAnim) {
                                                        Brush.linearGradient(colors = listOf(Color(0xFFEF4444), Color(0xFFF97316)))
                                                    } else {
                                                        Brush.linearGradient(
                                                            colors = listOf(
                                                                MaterialTheme.colorScheme.surfaceVariant,
                                                                MaterialTheme.colorScheme.outlineVariant
                                                            )
                                                        )
                                                    }
                                                )
                                                .border(
                                                    2.5.dp,
                                                    if (matchFoundAnim) SecondaryEmerald else PrimaryIndigo.copy(alpha = 0.4f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (matchFoundAnim) {
                                                Text(
                                                    text = opponentName.trim().take(1).ifBlank { if (isBengali) "প" else "P" },
                                                    style = MaterialTheme.typography.headlineMedium.copy(
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White
                                                    )
                                                )
                                            } else {
                                                CircularProgressIndicator(
                                                    color = PrimaryIndigo,
                                                    strokeWidth = 3.dp,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (matchFoundAnim) opponentName else {
                                                if (isBengali) "প্রতিপক্ষ খোঁজা হচ্ছে..." else "Finding peer..."
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (matchFoundAnim) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (matchFoundAnim) opponentSchool else {
                                                if (isBengali) "লাইভ সহপাঠী" else "Live Classmate"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                // Status Card
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (matchFoundAnim) {
                                        SecondaryEmerald.copy(alpha = 0.12f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (matchFoundAnim) SecondaryEmerald.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (matchFoundAnim) {
                                                if (isBengali) "প্রতিপক্ষ পাওয়া গেছে! লড়াই শুরু হচ্ছে..." else "Opponent Found! Starting Battle..."
                                            } else {
                                                if (isBengali) "পশ্চিমবঙ্গের সহপাঠী খোঁজা হচ্ছে..." else "Searching for an online classmate..."
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (matchFoundAnim) SecondaryEmerald else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (matchFoundAnim) {
                                                if (isBengali) "$opponentName ($opponentDistrict) • প্রস্তুত থাকুন" else "$opponentName ($opponentDistrict) • Get ready"
                                            } else {
                                                if (isBengali) "প্রশ্নপত্র ও টাইমার প্রস্তুত করা হচ্ছে..." else "Syncing questions and timer..."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // Cancel Button
                            OutlinedButton(
                                onClick = {
                                    isSearching = false
                                    battleStage = 0
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBengali) "অনুসন্ধান বাতিল করুন" else "Cancel Search",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (activeQuestion != null) {
                        // LIVE BATTLE ARENA
                        val optionLetters = if (isBengali) listOf("ক", "খ", "গ", "ঘ") else listOf("A", "B", "C", "D")
                        val badgeAccents = listOf(
                            PrimaryIndigo,
                            SecondaryEmerald,
                            Color(0xFFD97706),
                            Color(0xFF7C3AED)
                        )
                        val playerInitial = studentProfile.name.trim().take(1).ifBlank { if (isBengali) "আ" else "Y" }
                        val opponentInitial = opponentName.trim().take(1).ifBlank { if (isBengali) "প" else "O" }
                        val totalPoints = (myScore + opponentScore).coerceAtLeast(1)
                        val targetMyShare = if (myScore == 0 && opponentScore == 0) 0.5f else (myScore.toFloat() / totalPoints.toFloat()).coerceIn(0.12f, 0.88f)
                        val animatedMyShare by animateFloatAsState(
                            targetValue = targetMyShare,
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                            label = "score_share"
                        )
                        val targetTimerFrac = (secondsRemaining.toFloat() / selectedTimerSeconds.toFloat()).coerceIn(0f, 1f)
                        val animatedTimerFrac by animateFloatAsState(
                            targetValue = targetTimerFrac,
                            animationSpec = tween(durationMillis = 280, easing = LinearEasing),
                            label = "timer_bar"
                        )
                        val timerColor = when {
                            isTimedOut || secondsRemaining <= 4 -> WrongRed
                            secondsRemaining <= 8 -> Color(0xFFD97706)
                            else -> SecondaryEmerald
                        }
                        val revealed = selectedOptionIndex != null || isTimedOut

                        Column(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 1. Upgraded Live Scoreboard with Avatars, Tug-of-War Bar & Question Progress Dots
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // You (Player)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(listOf(PrimaryIndigo, Color(0xFF7C3AED)))
                                                    )
                                                    .border(
                                                        width = if (myScore > opponentScore) 2.dp else 1.dp,
                                                        color = if (myScore > opponentScore) ExamGold else Color.White.copy(alpha = 0.4f),
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = playerInitial,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                    color = Color.White
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = if (isBengali) "আপনি" else "You",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = if (isBengali) "${myScore.toBengaliDigits()} পয়েন্ট" else "$myScore pts",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                                    color = PrimaryIndigo,
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        // Center VS / Lead Badge
                                        Surface(
                                            shape = CircleShape,
                                            color = PrimaryIndigo.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.25f))
                                        ) {
                                            Text(
                                                text = if (isBengali) "বনাম" else "VS",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                color = PrimaryIndigo,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }

                                        // Opponent
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = opponentName,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (isBengali) "${opponentScore.toBengaliDigits()} পয়েন্ট" else "$opponentScore pts",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                                    color = WrongRed,
                                                    maxLines = 1
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(listOf(WrongRed, Color(0xFFF97316)))
                                                    )
                                                    .border(
                                                        width = if (opponentScore > myScore) 2.dp else 1.dp,
                                                        color = if (opponentScore > myScore) ExamGold else Color.White.copy(alpha = 0.4f),
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = opponentInitial,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }

                                    // Live Tug-of-War Score Dominance Bar
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(animatedMyShare)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(PrimaryIndigo)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight((1f - animatedMyShare).coerceAtLeast(0.12f))
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(WrongRed.copy(alpha = 0.85f))
                                        )
                                    }

                                    // Compact Per-Question Progress Dots
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val totalDots = battleQuestions.size.coerceAtMost(12)
                                        val startIdx = if (battleQuestions.size > 12) {
                                            (currentQuestionIndex - 5).coerceIn(0, battleQuestions.size - 12)
                                        } else 0
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            for (idx in startIdx until (startIdx + totalDots).coerceAtMost(battleQuestions.size)) {
                                                val status = questionResults.getOrNull(idx)
                                                val isCurrent = idx == currentQuestionIndex
                                                val dotColor = when {
                                                    status == true -> SecondaryEmerald
                                                    status == false -> WrongRed
                                                    isCurrent -> PrimaryIndigo
                                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .height(6.dp)
                                                        .width(if (isCurrent) 20.dp else 7.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Unified Question & Smooth Custom Countdown Card
                            val qDiffLabel = when (activeQuestion.difficulty) {
                                Difficulty.EASY -> if (isBengali) "সহজ" else "Easy"
                                Difficulty.HARD -> if (isBengali) "কঠিন" else "Hard"
                                else -> if (isBengali) "মাঝারি" else "Medium"
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.22f)),
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Timer,
                                                    contentDescription = null,
                                                    tint = timerColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (isTimedOut) {
                                                        if (isBengali) "সময় শেষ! পরবর্তী প্রশ্ন..." else "Time's up! Next..."
                                                    } else {
                                                        if (isBengali) "সময় বাকি: ${secondsRemaining.toBengaliDigits()} সেকেন্ড"
                                                        else "Time left: ${secondsRemaining}s"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = timerColor
                                                )
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(7.dp),
                                                    color = MaterialTheme.colorScheme.surface
                                                ) {
                                                    Text(
                                                        text = qDiffLabel,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(7.dp),
                                                    color = PrimaryIndigo.copy(alpha = 0.12f)
                                                ) {
                                                    Text(
                                                        text = if (isBengali) {
                                                            "প্রশ্ন ${(currentQuestionIndex + 1).toBengaliDigits()}/${battleQuestions.size.toBengaliDigits()}"
                                                        } else {
                                                            "Q ${currentQuestionIndex + 1}/${battleQuestions.size}"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = PrimaryIndigo,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Clean Seamless Countdown Track (No awkward M3 stop-dot)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(animatedTimerFrac)
                                                    .fillMaxHeight()
                                                    .clip(CircleShape)
                                                    .background(timerColor)
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        thickness = 1.dp
                                    )

                                    Text(
                                        text = activeQuestion.question,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.5.sp,
                                            lineHeight = 25.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                    )
                                }
                            }

                            // 3. Crisp Theme-Aware Option Cards
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                activeQuestion.options.forEachIndexed { optIndex, optionText ->
                                    val isSelected = selectedOptionIndex == optIndex
                                    val isCorrect = optIndex == activeQuestion.correctOptionIndex
                                    val accent = badgeAccents[optIndex % badgeAccents.size]

                                    val containerColor = when {
                                        !revealed -> MaterialTheme.colorScheme.surface
                                        isSelected && isCorrect -> SecondaryEmerald
                                        isSelected && !isCorrect -> WrongRed
                                        isCorrect -> SecondaryEmerald.copy(alpha = 0.14f)
                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                                    }

                                    val borderColor = when {
                                        !revealed -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                        isSelected && isCorrect -> SecondaryEmerald
                                        isSelected && !isCorrect -> WrongRed
                                        isCorrect -> SecondaryEmerald
                                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                    }

                                    val textColor = when {
                                        !revealed -> MaterialTheme.colorScheme.onSurface
                                        isSelected -> Color.White
                                        isCorrect -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }

                                    val badgeBg = when {
                                        !revealed -> accent.copy(alpha = 0.14f)
                                        isSelected -> Color.White.copy(alpha = 0.24f)
                                        isCorrect -> SecondaryEmerald
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }

                                    val badgeText = when {
                                        !revealed -> accent
                                        isSelected || isCorrect -> Color.White
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = containerColor,
                                        border = BorderStroke(if (isSelected || (revealed && isCorrect)) 1.5.dp else 1.dp, borderColor),
                                        shadowElevation = if (!revealed) 1.dp else 0.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !revealed) {
                                                selectedOptionIndex = optIndex
                                                userSelectedOptions = userSelectedOptions + (currentQuestionIndex to optIndex)
                                                if (isCorrect) {
                                                    val speedBonus = if (secondsRemaining >= (selectedTimerSeconds / 2)) maxSpeedPoints else baseCorrectPoints
                                                    myScore += speedBonus
                                                    correctCount += 1
                                                    currentCombo += 1
                                                    lastEarnedPoints = speedBonus
                                                } else {
                                                    currentCombo = 0
                                                    lastEarnedPoints = 0
                                                }
                                                if (currentQuestionIndex in questionResults.indices) {
                                                    questionResults = questionResults.toMutableList().also { it[currentQuestionIndex] = isCorrect }
                                                }
                                                scope.launch {
                                                    delay(1200)
                                                    advanceToNextQuestion()
                                                }
                                            }
                                            .testTag("battle_option_$optIndex")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(badgeBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = optionLetters.getOrElse(optIndex) { (optIndex + 1).toString() },
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = badgeText
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(12.dp))

                                            Text(
                                                text = optionText,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    lineHeight = 20.sp
                                                ),
                                                color = textColor,
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (revealed && (isSelected || isCorrect)) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                    contentDescription = null,
                                                    tint = if (isSelected) Color.White else SecondaryEmerald,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Live Status / Instant Feedback & Combo Strip (fills lower space cleanly with purpose)
                            val wasCorrect = selectedOptionIndex == activeQuestion.correctOptionIndex
                            if (revealed) {
                                val feedbackColor = if (wasCorrect) SecondaryEmerald else WrongRed
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = feedbackColor.copy(alpha = 0.11f),
                                    border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (wasCorrect) Icons.Default.Bolt else Icons.Default.Info,
                                            contentDescription = null,
                                            tint = feedbackColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    wasCorrect && lastEarnedPoints >= maxSpeedPoints ->
                                                        if (isBengali) "দুর্দান্ত! দ্রুত সঠিক উত্তরে +${lastEarnedPoints.toBengaliDigits()} পয়েন্ট"
                                                        else "Lightning Fast! +$lastEarnedPoints pts"
                                                    wasCorrect ->
                                                        if (isBengali) "সঠিক উত্তর! +${lastEarnedPoints.toBengaliDigits()} পয়েন্ট অর্জিত"
                                                        else "Correct! +$lastEarnedPoints pts earned"
                                                    isTimedOut ->
                                                        if (isBengali) "সময় শেষ! সঠিক উত্তর: ${activeQuestion.options.getOrElse(activeQuestion.correctOptionIndex) { activeQuestion.correctAnswerText }}"
                                                        else "Time's up! Correct: ${activeQuestion.options.getOrElse(activeQuestion.correctOptionIndex) { activeQuestion.correctAnswerText }}"
                                                    else ->
                                                        if (isBengali) "ভুল উত্তর • সঠিক উত্তর: ${activeQuestion.options.getOrElse(activeQuestion.correctOptionIndex) { activeQuestion.correctAnswerText }}"
                                                        else "Incorrect • Correct: ${activeQuestion.options.getOrElse(activeQuestion.correctOptionIndex) { activeQuestion.correctAnswerText }}"
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = feedbackColor
                                            )
                                            if (activeQuestion.explanation.isNotBlank()) {
                                                Text(
                                                    text = activeQuestion.explanation,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FlashOn,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            val fastWindow = (selectedTimerSeconds / 2).coerceAtLeast(1)
                                            Text(
                                                text = if (isBengali) {
                                                    "প্রথম ${fastWindow.toBengaliDigits()} সে.-এর মধ্যে সঠিক উত্তরে +${maxSpeedPoints.toBengaliDigits()} স্পিড বোনাস"
                                                } else {
                                                    "Answer within ${fastWindow}s for +$maxSpeedPoints speed bonus"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (currentCombo >= 2) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFD97706).copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = if (isBengali) "টানা ${currentCombo.toBengaliDigits()} সঠিক" else "${currentCombo}x Streak",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color(0xFFD97706),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // 2. BATTLE RESULT & REWARDS SCREEN
                // ==========================================
                2 -> {
                    val isWinner = myScore > opponentScore
                    val isDraw = myScore == opponentScore
                    val headlineColor = when {
                        isWinner -> SecondaryEmerald
                        isDraw -> Color(0xFFD97706)
                        else -> PrimaryIndigo
                    }
                    val totalQs = battleQuestions.size.coerceAtLeast(1)
                    val accuracyPercent = ((correctCount * 100) / totalQs).coerceIn(0, 100)
                    val playerInitial = studentProfile.name.trim().take(1).ifBlank { if (isBengali) "আ" else "Y" }
                    val opponentInitial = opponentName.trim().take(1).ifBlank { if (isBengali) "প" else "O" }
                    val optionLetters = if (isBengali) listOf("ক", "খ", "গ", "ঘ") else listOf("A", "B", "C", "D")

                    Column(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Rich Editorial Result Hero & Matchup Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, headlineColor.copy(alpha = 0.3f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Subtle Gradient Header Band
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    headlineColor.copy(alpha = 0.14f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                        .padding(horizontal = 18.dp, vertical = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.5.dp, headlineColor.copy(alpha = 0.35f)),
                                        shadowElevation = 2.dp,
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(
                                                id = if (isWinner || isDraw) R.drawable.img_tool_trophy else R.drawable.img_tool_battle
                                            ),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Text(
                                        text = when {
                                            isWinner -> if (isBengali) "অভিনন্দন! আপনি জয়ী হয়েছেন" else "Victory! You Won the Battle"
                                            isDraw -> if (isBengali) "সমান তালে ড্র হয়েছে!" else "Close Match! It's a Draw"
                                            else -> if (isBengali) "দুর্দান্ত লড়াই করেছেন!" else "Great Effort! Keep Practicing"
                                        },
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = headlineColor,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        text = when {
                                            isWinner -> if (isBengali) "$opponentName-কে পরাজিত করে দারুণ দক্ষতা দেখিয়েছেন" else "You outscored $opponentName with sharp accuracy"
                                            isDraw -> if (isBengali) "$opponentName-এর সাথে সমান পয়েন্টে লড়াই শেষ হয়েছে" else "You tied with $opponentName in a close duel"
                                            else -> if (isBengali) "ভুলগুলো ঝালিয়ে নিয়ে $opponentName-এর সাথে রিম্যাচ খেলুন" else "Review your answers and challenge $opponentName again"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Player vs Opponent Matchup Comparison
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Your Card
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = PrimaryIndigo.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            width = if (isWinner) 1.5.dp else 1.dp,
                                            color = if (isWinner) SecondaryEmerald else PrimaryIndigo.copy(alpha = 0.25f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.linearGradient(listOf(PrimaryIndigo, Color(0xFF7C3AED)))),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = playerInitial,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                text = if (isBengali) "আপনার স্কোর" else "Your Score",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (isBengali) "${myScore.toBengaliDigits()} পয়েন্ট" else "$myScore pts",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                                color = PrimaryIndigo
                                            )
                                            if (isWinner) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = SecondaryEmerald.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = if (isBengali) "বিজয়ী" else "Winner",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                        color = SecondaryEmerald,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Opponent Card
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = BorderStroke(
                                            width = if (!isWinner && !isDraw) 1.5.dp else 1.dp,
                                            color = if (!isWinner && !isDraw) Color(0xFFD97706) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.linearGradient(listOf(WrongRed, Color(0xFFF97316)))),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = opponentInitial,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                text = opponentName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isBengali) "${opponentScore.toBengaliDigits()} পয়েন্ট" else "$opponentScore pts",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (!isWinner && !isDraw) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFD97706).copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = if (isBengali) "বিজয়ী" else "Winner",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                        color = Color(0xFFD97706),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 3-Column Match Performance Breakdown Strip
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(vertical = 9.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (isBengali) "${correctCount.toBengaliDigits()}/${totalQs.toBengaliDigits()}" else "$correctCount/$totalQs",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = SecondaryEmerald
                                        )
                                        Text(
                                            text = if (isBengali) "সঠিক উত্তর" else "Correct",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(26.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (isBengali) "${accuracyPercent.toBengaliDigits()}%" else "$accuracyPercent%",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = PrimaryIndigo
                                        )
                                        Text(
                                            text = if (isBengali) "সঠিকতার হার" else "Accuracy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(26.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val totalCoinsWon = matchEarnedCoins + bonusCoinsAwarded
                                        Text(
                                            text = if (isBengali) "+${totalCoinsWon.toBengaliDigits()} কয়েন" else "+$totalCoinsWon",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFFD97706)
                                        )
                                        Text(
                                            text = if (isBengali) "অর্জিত পুরস্কার" else "Coins Earned",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (matchArenaBonusCoins > 0) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SecondaryEmerald.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MonetizationOn,
                                                contentDescription = null,
                                                tint = SecondaryEmerald,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isBengali) {
                                                    "অ্যারেনা বিজয়ী বোনাস: +${matchArenaBonusCoins.toBengaliDigits()} স্টাডি কয়েন যুক্ত হয়েছে!"
                                                } else {
                                                    "Arena Victory Bonus: +$matchArenaBonusCoins Study Coins added!"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = SecondaryEmerald
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // 2X Bonus Card
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (is2XBonusClaimed) {
                                        SecondaryEmerald.copy(alpha = 0.12f)
                                    } else {
                                        ExamGold.copy(alpha = 0.14f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (is2XBonusClaimed) SecondaryEmerald.copy(alpha = 0.45f) else Color(0xFFD97706).copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                        .testTag("battle_2x_reward_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (is2XBonusClaimed) Icons.Default.CheckCircle else Icons.Default.Stars,
                                            contentDescription = null,
                                            tint = if (is2XBonusClaimed) SecondaryEmerald else Color(0xFFD97706),
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (is2XBonusClaimed) {
                                                    if (isBengali) "দ্বিগুণ বোনাস যোগ হয়েছে!" else "2X Bonus Claimed!"
                                                } else {
                                                    if (isBengali) "বোনাস পয়েন্ট দ্বিগুণ করুন" else "Double Your Battle Rewards"
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (is2XBonusClaimed) {
                                                    if (isBengali) {
                                                        "+${bonusXpAwarded.toBengaliDigits()} পয়েন্ট ও +${bonusCoinsAwarded.toBengaliDigits()} কয়েন যুক্ত হয়েছে"
                                                    } else {
                                                        "+$bonusXpAwarded XP & +$bonusCoinsAwarded coins added"
                                                    }
                                                } else {
                                                    if (isBengali) {
                                                        "ছোট বিজ্ঞাপন দেখে ন্যূনতম +৫০ পয়েন্ট জিতুন"
                                                    } else {
                                                        "Watch a short ad for at least +50 bonus XP"
                                                    }
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (!is2XBonusClaimed) {
                                            Button(
                                                onClick = { showDoubleXpAdDialog = true },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFD97706),
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Text(
                                                    text = if (isBengali) "দ্বিগুণ করুন" else "Claim 2X",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Action Buttons Row + Share Result Button
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { battleStage = 0 },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                    ) {
                                        Text(
                                            text = if (isBengali) "নতুন সেটআপ" else "New Setup",
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }

                                    Button(
                                        onClick = { launchChallenge() },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                    ) {
                                        Text(
                                            text = if (isBengali) "আবার খেলুন" else "Rematch",
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }

                                    FilledTonalIconButton(
                                        onClick = {
                                            val shareResult = if (isBengali) {
                                                "ExamSaathi ১ বনাম ১ কুইজ লড়াইয়ে আমার স্কোর ${myScore.toBengaliDigits()} পয়েন্ট (সঠিকতা ${accuracyPercent.toBengaliDigits()}%)! তুমিও চ্যালেঞ্জ নাও!"
                                            } else {
                                                "I scored $myScore pts ($accuracyPercent% accuracy) in ExamSaathi 1v1 Quiz Battle! Dare to challenge me?"
                                            }
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareResult)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(
                                                    intent,
                                                    if (isBengali) "ফলাফল শেয়ার করুন" else "Share Result"
                                                )
                                            )
                                        },
                                        modifier = Modifier
                                            .size(46.dp)
                                            .testTag("battle_share_result_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = if (isBengali) "ফলাফল শেয়ার করুন" else "Share Result",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }

                        // 2. Expandable Question & Answer Review Card
                        if (battleQuestions.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showReviewAnswers = !showReviewAnswers }
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                            .testTag("battle_toggle_review_btn"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FactCheck,
                                                contentDescription = null,
                                                tint = PrimaryIndigo,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = if (isBengali) "প্রশ্ন ও সঠিক উত্তর পর্যালোচনা" else "Review Questions & Answers",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (isBengali) {
                                                        "${totalQs.toBengaliDigits()}টি প্রশ্নের সঠিক উত্তর ও ব্যাখ্যা দেখুন"
                                                    } else {
                                                        "See correct answers & explanations for all $totalQs questions"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (showReviewAnswers) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (showReviewAnswers) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            battleQuestions.forEachIndexed { idx, qItem ->
                                                val chosenIdx = userSelectedOptions[idx]
                                                val isRight = chosenIdx == qItem.correctOptionIndex
                                                val correctLabel = qItem.options.getOrElse(qItem.correctOptionIndex) { qItem.correctAnswerText }
                                                val chosenLabel = chosenIdx?.let { qItem.options.getOrNull(it) }

                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        (if (isRight) SecondaryEmerald else WrongRed).copy(alpha = 0.3f)
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.Top,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = if (isRight) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                                contentDescription = null,
                                                                tint = if (isRight) SecondaryEmerald else WrongRed,
                                                                modifier = Modifier
                                                                    .padding(top = 2.dp)
                                                                    .size(16.dp)
                                                            )
                                                            Text(
                                                                text = if (isBengali) {
                                                                    "${(idx + 1).toBengaliDigits()}. ${qItem.question}"
                                                                } else {
                                                                    "${idx + 1}. ${qItem.question}"
                                                                },
                                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (!isRight) {
                                                            val yourText = chosenLabel?.let {
                                                                val letter = optionLetters.getOrElse(chosenIdx) { "" }
                                                                if (isBengali) "আপনার উত্তর: ($letter) $it" else "Your answer: ($letter) $it"
                                                            } ?: if (isBengali) "আপনার উত্তর: সময় শেষ / উত্তর দেওয়া হয়নি" else "Your answer: Timed out"
                                                            Text(
                                                                text = yourText,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = WrongRed
                                                            )
                                                        }
                                                        val rightLetter = optionLetters.getOrElse(qItem.correctOptionIndex) { "" }
                                                        Text(
                                                            text = if (isBengali) "সঠিক উত্তর: ($rightLetter) $correctLabel" else "Correct: ($rightLetter) $correctLabel",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = SecondaryEmerald
                                                        )
                                                        if (qItem.explanation.isNotBlank()) {
                                                            Text(
                                                                text = qItem.explanation,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDoubleXpAdDialog) {
            RewardedAdDialog(
                rewardType = AdRewardType.DOUBLE_XP,
                isBengali = isBengali,
                onRewardEarned = {
                    val addedXp = if (myScore > 0) myScore else 50
                    val addedCoins = if (myScore > 0) (myScore / 2).coerceAtLeast(50) else 50
                    bonusXpAwarded = addedXp
                    bonusCoinsAwarded = addedCoins
                    myScore += addedXp
                    is2XBonusClaimed = true
                    onRewardEarned(addedXp, addedCoins)
                    showDoubleXpAdDialog = false
                },
                onDismiss = { showDoubleXpAdDialog = false }
            )
        }
    }
}

@Composable
private fun BattleSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BattleCompactChip(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) selectedColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) selectedColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier.height(34.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.5.sp
                ),
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BattleMiniStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun BattlePresetChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else accent,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BattleOptionPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = modifier.height(34.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
