package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.AiCreditPolicy
import com.example.data.ai.TutorResponseMode
import com.example.data.model.SubjectItem
import com.example.data.model.toBengaliDigits
import com.example.ui.components.AdRewardType
import com.example.ui.components.MarkdownKaTeXContent
import com.example.ui.components.RewardedAdDialog
import com.example.ui.components.formatInlineMarkdownAndMath
import com.example.ui.components.latexToReadableUnicode
import com.example.ui.theme.*
import com.example.ui.viewmodel.DoubtSolverViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

data class ResolvedDoubt(
    val id: String = UUID.randomUUID().toString(),
    val questionText: String,
    val subject: String,
    val stepByStepSolution: List<String>,
    val rawMarkdown: String = "",
    val finalAnswer: String,
    val keyConcept: String,
    val modeLabel: String = "",
    val timestamp: String = "এখনই",
    var isBookmarked: Boolean = false,
    val isError: Boolean = false
)

sealed class ChatMessage {
    data class UserMessage(
        val id: String = UUID.randomUUID().toString(),
        val text: String,
        val bitmap: Bitmap? = null,
        val subject: String,
        val timestamp: String = "এখনই"
    ) : ChatMessage()

    data class AiMessage(
        val id: String = UUID.randomUUID().toString(),
        val doubt: ResolvedDoubt,
        val timestamp: String = "এখনই"
    ) : ChatMessage()
}

private data class ModernAiChatPalette(
    val isDark: Boolean,
    val canvasBackground: Color,
    val userBubbleBg: Color,
    val userBubbleText: Color,
    val composerPillBg: Color,
    val composerPillBorder: Color,
    val starterCardBg: Color,
    val starterCardBorder: Color,
    val subtleDivider: Color,
    val calloutKeyBg: Color,
    val calloutAnswerBg: Color,
    val inlineCodeBg: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val sendActiveBg: Color,
    val sendActiveIcon: Color,
    val sendInactiveBg: Color,
    val sendInactiveIcon: Color,
    val creditsPillBg: Color,
    val creditsPillText: Color
)

@Composable
private fun rememberModernAiChatPalette(credits: Int): ModernAiChatPalette {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val hasCredits = credits > 0
    return remember(isDark, hasCredits) {
        if (isDark) {
            ModernAiChatPalette(
                isDark = true,
                canvasBackground = Color(0xFF0E0E0F),
                userBubbleBg = Color(0xFF26272B),
                userBubbleText = Color(0xFFE8EAED),
                composerPillBg = Color(0xFF1C1D1F),
                composerPillBorder = Color(0xFF2E2F33),
                starterCardBg = Color(0xFF171719),
                starterCardBorder = Color(0xFF2B2B2F),
                subtleDivider = Color(0xFF242529),
                calloutKeyBg = Color(0xFF1F2034),
                calloutAnswerBg = Color(0xFF0E2920),
                inlineCodeBg = Color(0xFF2B2D31),
                shimmerBase = Color(0xFF222327),
                shimmerHighlight = Color(0xFF33353B),
                sendActiveBg = Color(0xFFFFFFFF),
                sendActiveIcon = Color(0xFF0E0E0F),
                sendInactiveBg = Color(0xFFE5E7EB),
                sendInactiveIcon = Color(0xFF111827),
                creditsPillBg = if (hasCredits) Color(0xFF232238) else Color(0xFF3B1E1E),
                creditsPillText = if (hasCredits) Color(0xFFD8D4FE) else Color(0xFFFCA5A5)
            )
        } else {
            ModernAiChatPalette(
                isDark = false,
                canvasBackground = Color(0xFFFFFFFF),
                userBubbleBg = Color(0xFFF3F4F6),
                userBubbleText = Color(0xFF111827),
                composerPillBg = Color(0xFFF3F4F6),
                composerPillBorder = Color(0xFFE5E7EB),
                starterCardBg = Color(0xFFFFFFFF),
                starterCardBorder = Color(0xFFE6E8EE),
                subtleDivider = Color(0xFFECEEF3),
                calloutKeyBg = Color(0xFFF5F3FF),
                calloutAnswerBg = Color(0xFFECFDF5),
                inlineCodeBg = Color(0xFFEEF0F6),
                shimmerBase = Color(0xFFECEEF4),
                shimmerHighlight = Color(0xFFF7F8FC),
                sendActiveBg = Color(0xFF111827),
                sendActiveIcon = Color.White,
                sendInactiveBg = Color(0xFF1F2937),
                sendInactiveIcon = Color.White,
                creditsPillBg = if (hasCredits) Color(0xFFF3F0FF) else Color(0xFFFEF2F2),
                creditsPillText = if (hasCredits) PrimaryIndigo else WrongRed
            )
        }
    }
}

private val GeminiSparkleGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF4F46E5), Color(0xFF2563EB), Color(0xFF9333EA))
)

/**
 * Cleanly parses **bold** and `inline formula/code` markers so AI responses
 * never display raw markdown asterisks.
 */
private fun formatMarkdownLine(
    raw: String,
    inlineCodeBg: Color,
    accentColor: Color
): AnnotatedString {
    val cleaned = raw
        .replaceFirst(Regex("^#{1,4}\\s+"), "")
        .replaceFirst(Regex("^[-*]\\s+"), "")
        .trim()

    return buildAnnotatedString {
        var idx = 0
        while (idx < cleaned.length) {
            when {
                cleaned.startsWith("**", idx) -> {
                    val end = cleaned.indexOf("**", idx + 2)
                    if (end > idx + 2) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(cleaned.substring(idx + 2, end))
                        }
                        idx = end + 2
                    } else {
                        append(cleaned[idx])
                        idx++
                    }
                }
                cleaned[idx] == '`' -> {
                    val end = cleaned.indexOf('`', idx + 1)
                    if (end > idx + 1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor,
                                background = inlineCodeBg
                            )
                        ) {
                            append(" ")
                            append(cleaned.substring(idx + 1, end))
                            append(" ")
                        }
                        idx = end + 1
                    } else {
                        append(cleaned[idx])
                        idx++
                    }
                }
                else -> {
                    append(cleaned[idx])
                    idx++
                }
            }
        }
    }
}

private fun decodeSampledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sampleSize = 1
        val maxOrig = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        if (maxOrig > maxDim) {
            while ((maxOrig / sampleSize) > maxDim) {
                sampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun DoubtSolverScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    classId: String = "class_10_wbbse",
    className: String = "",
    classSubjects: List<SubjectItem> = emptyList(),
    studentName: String = "",
    studentAvatarUri: String = "",
    studentGooglePhotoUrl: String? = null,
    credits: Int = 0,
    onConsumeCredit: (Int) -> Unit = {},
    onWatchAdForCredits: () -> Unit = {},
    onReportAiResponse: (question: String, answer: String, subject: String, reason: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
    doubtViewModel: DoubtSolverViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val palette = rememberModernAiChatPalette(credits = credits)

    val chatMessages by doubtViewModel.chatMessages.collectAsStateWithLifecycle()
    val isAnalyzing by doubtViewModel.isAnalyzing.collectAsStateWithLifecycle()
    val streamingMessageId by doubtViewModel.streamingMessageId.collectAsStateWithLifecycle()
    val activeSessionId by doubtViewModel.activeSessionId.collectAsStateWithLifecycle()
    val savedSessions by doubtViewModel.savedSessions.collectAsStateWithLifecycle()
    val bookmarkedDoubts by doubtViewModel.bookmarkedDoubts.collectAsStateWithLifecycle()
    val practicePackState by doubtViewModel.practicePackState.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val allSubjectsLabel = if (isBengali) "সব বিষয়" else "All Subjects"
    val resolvedClassName = remember(classId, className, isBengali) {
        className.ifBlank {
            com.example.data.model.AcademicClassProvider.getClassName(classId, isBengali)
        }
    }
    var textQuery by remember { mutableStateOf("") }
    var selectedSubject by remember(isBengali, classId) { mutableStateOf(allSubjectsLabel) }
    var responseMode by remember { mutableStateOf(TutorResponseMode.STEP_BY_STEP) }
    var autoReadAloud by remember { mutableStateOf(false) }
    var showCreditOptionsDialog by remember { mutableStateOf(false) }
    var requiredCreditsForSheet by remember { mutableStateOf(0) }
    var showAdForCreditsDialog by remember { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }
    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    var copiedMessageId by remember { mutableStateOf<String?>(null) }
    var showPlusMenu by remember { mutableStateOf(false) }
    var showSubjectPicker by remember { mutableStateOf(false) }
    var showModePicker by remember { mutableStateOf(false) }
    var reportingDoubt by remember { mutableStateOf<ResolvedDoubt?>(null) }

    val showHeaderDivider by remember {
        derivedStateOf { listState.canScrollBackward }
    }
    val showScrollToBottomBtn by remember {
        derivedStateOf { chatMessages.isNotEmpty() && listState.canScrollForward }
    }

    LaunchedEffect(copiedMessageId) {
        if (copiedMessageId != null) {
            delay(1800)
            copiedMessageId = null
        }
    }

    // TTS engine setup
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context, isBengali) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = if (isBengali) Locale("bn", "IN") else Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            isSpeaking = false
                            speakingMessageId = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            isSpeaking = false
                            speakingMessageId = null
                        }
                    }
                })
            }
        }
        ttsEngine = tts
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    // Hands-Free Voice Tutor: auto-speak completed answers when toggle is ON
    LaunchedEffect(ttsEngine) {
        doubtViewModel.autoSpeakEvents.collect { req ->
            ttsEngine?.stop()
            ttsEngine?.speak(req.textToSpeak, TextToSpeech.QUEUE_FLUSH, null, req.messageId)
            isSpeaking = true
            speakingMessageId = req.messageId
        }
    }

    // Auto-scroll smoothly when new messages arrive
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            try {
                listState.animateScrollToItem(chatMessages.size - 1)
            } catch (_: Exception) {}
        }
    }

    val subjectsList = remember(isBengali, classId, classSubjects, allSubjectsLabel) {
        val dynamicNames = classSubjects
            .map { subj -> (if (isBengali) subj.nameBengali else subj.nameEnglish).trim() }
            .filter { it.isNotBlank() }
            .distinct()
        if (dynamicNames.isNotEmpty()) {
            listOf(allSubjectsLabel) + dynamicNames
        } else {
            val lower = classId.lowercase()
            when {
                lower.contains("class_5") -> {
                    if (isBengali) listOf(allSubjectsLabel, "আমার গণিত", "আমাদের পরিবেশ", "বাংলা", "ইংরেজি")
                    else listOf(allSubjectsLabel, "Mathematics", "Our Environment", "Bengali", "English")
                }
                lower.contains("class_6") || lower.contains("class_7") || lower.contains("class_8") -> {
                    if (isBengali) listOf(allSubjectsLabel, "গণিত", "পরিবেশ ও বিজ্ঞান", "ইতিহাস", "ভূগোল", "বাংলা", "ইংরেজি")
                    else listOf(allSubjectsLabel, "Mathematics", "Science & Environment", "History", "Geography", "Bengali", "English")
                }
                else -> {
                    if (isBengali) listOf(allSubjectsLabel, "গণিত", "ভৌতবিজ্ঞান", "জীবনবিজ্ঞান", "ইতিহাস", "ভূগোল", "বাংলা", "ইংরেজি")
                    else listOf(allSubjectsLabel, "Mathematics", "Physical Science", "Life Science", "History", "Geography", "Bengali", "English")
                }
            }
        }
    }

    LaunchedEffect(subjectsList) {
        if (selectedSubject !in subjectsList) {
            selectedSubject = allSubjectsLabel
        }
    }

    val stopGeneration = {
        doubtViewModel.stopGeneration()
    }

    val processQuery = { query: String, bitmap: Bitmap?, overrideMode: TutorResponseMode? ->
        if (query.isNotBlank() || bitmap != null) {
            val effectiveMode = overrideMode ?: responseMode
            val cost = AiCreditPolicy.costForDoubt(hasPhoto = bitmap != null, mode = effectiveMode)
            if (credits < cost) {
                requiredCreditsForSheet = cost
                showCreditOptionsDialog = true
            } else {
                showPlusMenu = false
                showSubjectPicker = false
                showModePicker = false
                if (overrideMode != null) {
                    responseMode = overrideMode
                }
                textQuery = ""
                capturedBitmap = null
                doubtViewModel.submitQuery(
                    query = query,
                    bitmap = bitmap,
                    subject = selectedSubject,
                    studentClassId = classId,
                    studentClassName = resolvedClassName,
                    mode = effectiveMode,
                    isBengali = isBengali,
                    autoReadAloud = autoReadAloud,
                    creditCost = cost,
                    onConsumeCredit = onConsumeCredit
                )
            }
        }
    }

    // Speech-to-Text Recognizer Launcher (auto-sends when Voice Tutor auto-read is ON)
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                if (autoReadAloud) {
                    processQuery(spokenText, capturedBitmap, null)
                } else {
                    textQuery = if (textQuery.isBlank()) spokenText else "$textQuery $spokenText"
                    Toast.makeText(
                        context,
                        if (isBengali) "ভয়েস ইনপুট যুক্ত হয়েছে" else "Voice input added",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val startSpeechToText = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isBengali) "bn-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (isBengali) "আপনার প্রশ্নটি মুখে বলুন..." else "Speak your question...")
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                if (isBengali) "ভয়েস ইনপুট উপলব্ধ নয়" else "Voice input unavailable",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            val prompt = if (responseMode == TutorResponseMode.GRADE_SHEET) {
                if (isBengali) "ক্যামেরায় তোলা আমার হাতে লেখা উত্তরপত্রটি বোর্ড নিয়মে মূল্যায়ন করো"
                else "Grade my handwritten answer sheet captured from camera"
            } else {
                if (isBengali) "ক্যামেরায় তোলা প্রশ্নের ছবিটি সমাধান করো"
                else "Solve the question captured in this photo"
            }
            processQuery(prompt, bitmap, null)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    decodeSampledBitmapFromUri(context, uri)
                }
                if (decoded != null) {
                    capturedBitmap = decoded
                    val prompt = if (responseMode == TutorResponseMode.GRADE_SHEET) {
                        if (isBengali) "গ্যালারি থেকে নেওয়া আমার হাতে লেখা উত্তরপত্রটি মূল্যায়ন করো"
                        else "Grade my handwritten answer sheet from gallery"
                    } else {
                        if (isBengali) "গ্যালারি থেকে নেওয়া প্রশ্নের ছবিটি সমাধান করো"
                        else "Solve the question in this image from gallery"
                    }
                    processQuery(prompt, decoded, null)
                }
            }
        }
    }

    val triggerCamera = {
        showPlusMenu = false
        showSubjectPicker = false
        showModePicker = false
        if (credits > 0) cameraLauncher.launch(null) else showCreditOptionsDialog = true
    }

    val triggerGallery = {
        showPlusMenu = false
        showSubjectPicker = false
        showModePicker = false
        if (credits > 0) {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            showCreditOptionsDialog = true
        }
    }

    val triggerGradeSheetPhoto = {
        responseMode = TutorResponseMode.GRADE_SHEET
        showPlusMenu = false
        showSubjectPicker = false
        showModePicker = false
        if (credits > 0) {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            showCreditOptionsDialog = true
        }
    }

    val startFreshChat = {
        ttsEngine?.stop()
        isSpeaking = false
        speakingMessageId = null
        doubtViewModel.startNewChat()
        capturedBitmap = null
        textQuery = ""
        showPlusMenu = false
        showSubjectPicker = false
        showModePicker = false
    }

    val toggleAutoVoice = {
        autoReadAloud = !autoReadAloud
        if (!autoReadAloud) {
            ttsEngine?.stop()
            isSpeaking = false
            speakingMessageId = null
        }
        Toast.makeText(
            context,
            if (isBengali) {
                if (autoReadAloud) "ভয়েস টিউটর চালু — উত্তর নিজে থেকেই পড়ে শোনাবে"
                else "ভয়েস টিউটর বন্ধ করা হয়েছে"
            } else {
                if (autoReadAloud) "Voice Tutor ON — answers will be read aloud"
                else "Voice Tutor OFF"
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            DoubtHistorySideDrawer(
                sessions = savedSessions,
                bookmarks = bookmarkedDoubts,
                activeSessionId = activeSessionId,
                studentName = studentName,
                studentClassName = resolvedClassName,
                studentAvatarUri = studentAvatarUri,
                studentGooglePhotoUrl = studentGooglePhotoUrl,
                isBengali = isBengali,
                onNewChat = startFreshChat,
                onOpenSession = { session ->
                    ttsEngine?.stop()
                    isSpeaking = false
                    speakingMessageId = null
                    doubtViewModel.openSavedSession(session, isBengali)
                },
                onDeleteSession = { sessionId ->
                    doubtViewModel.deleteSavedSession(sessionId)
                },
                onCopyBookmark = { bm ->
                    val text = buildString {
                        append(bm.questionText)
                        append("\n\n")
                        append(bm.answerText)
                        if (bm.finalAnswer.isNotBlank()) {
                            append("\n\n")
                            append(bm.finalAnswer)
                        }
                    }
                    clipboardManager.setText(AnnotatedString(text))
                    Toast.makeText(
                        context,
                        if (isBengali) "কপি করা হয়েছে" else "Copied",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onRemoveBookmark = { bmId ->
                    doubtViewModel.removeBookmark(bmId)
                },
                onExitToHome = onBack,
                onCloseDrawer = {
                    scope.launch { drawerState.close() }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvasBackground)
                .testTag("doubt_solver_screen")
        ) {
            // 1. Exact ChatGPT-style Minimal Top Header (2-Line Sidebar, ExamSaathi AI ⌄, Credits, Headphones, Compose)
            ModernAiTopHeader(
                isBengali = isBengali,
                className = resolvedClassName,
                credits = credits,
                subjectsList = subjectsList,
                selectedSubject = selectedSubject,
                responseMode = responseMode,
                autoReadAloud = autoReadAloud,
                showDivider = showHeaderDivider,
                palette = palette,
                onSelectMode = { responseMode = it },
                onSelectSubject = { selectedSubject = it },
                onToggleAutoVoice = toggleAutoVoice,
                onOpenHistory = { scope.launch { drawerState.open() } },
                onNewChat = startFreshChat,
                onCreditsClick = {
                    requiredCreditsForSheet = 0
                    showCreditOptionsDialog = true
                }
            )

        // 2. Main Chat Area + Floating Scroll-to-Bottom Button
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (chatMessages.isEmpty() && !isAnalyzing) {
                GeminiWelcomeCanvas(
                    isBengali = isBengali,
                    classId = classId,
                    subjectsList = subjectsList,
                    allSubjectsLabel = allSubjectsLabel,
                    palette = palette,
                    onCameraPrompt = triggerCamera,
                    onGradeSheetPrompt = triggerGradeSheetPhoto,
                    onVoicePrompt = {
                        autoReadAloud = true
                        startSpeechToText()
                    },
                    onStarterPrompt = { subject, mode, prompt ->
                        selectedSubject = if (subject in subjectsList) subject else allSubjectsLabel
                        processQuery(prompt, null, mode)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp)
                ) {
                    val lastAiMessageId = chatMessages.lastOrNull { it is ChatMessage.AiMessage }?.let {
                        (it as ChatMessage.AiMessage).id
                    }

                    items(chatMessages, key = { msg ->
                        when (msg) {
                            is ChatMessage.UserMessage -> msg.id
                            is ChatMessage.AiMessage -> msg.id
                        }
                    }) { message ->
                        when (message) {
                            is ChatMessage.UserMessage -> {
                                ChatGptUserBubble(
                                    message = message,
                                    allSubjectsLabel = allSubjectsLabel,
                                    palette = palette
                                )
                            }
                            is ChatMessage.AiMessage -> {
                                val doubt = message.doubt
                                val isThisStreaming = streamingMessageId == message.id
                                val isThisMessageSpeaking = isSpeaking && speakingMessageId == message.id
                                val isThisMessageCopied = copiedMessageId == message.id

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GeminiBorderlessAiResponse(
                                        message = message,
                                        isBengali = isBengali,
                                        allSubjectsLabel = allSubjectsLabel,
                                        palette = palette,
                                        isStreaming = isThisStreaming,
                                        isSpeaking = isThisMessageSpeaking,
                                        isCopied = isThisMessageCopied,
                                        isBookmarked = doubt.isBookmarked,
                                        onGeneratePracticePack = {
                                            val packCost = AiCreditPolicy.PRACTICE_PACK_COST
                                            if (credits < packCost) {
                                                requiredCreditsForSheet = packCost
                                                showCreditOptionsDialog = true
                                            } else {
                                                doubtViewModel.generatePracticePack(
                                                    doubt = doubt,
                                                    studentClassId = classId,
                                                    studentClassName = resolvedClassName,
                                                    isBengali = isBengali,
                                                    onConsumeCredit = onConsumeCredit
                                                )
                                            }
                                        },
                                        onToggleTts = {
                                            if (isThisMessageSpeaking) {
                                                ttsEngine?.stop()
                                                isSpeaking = false
                                                speakingMessageId = null
                                            } else {
                                                ttsEngine?.stop()
                                                val fullText = buildString {
                                                    append(doubt.stepByStepSolution.joinToString(". "))
                                                    if (doubt.finalAnswer.isNotBlank()) {
                                                        append(". ")
                                                        append(doubt.finalAnswer)
                                                    }
                                                }
                                                    .replace("$$", " ")
                                                    .replace("$", " ")
                                                    .replace("**", "")
                                                    .replace("`", "")
                                                    .replace("###", "")
                                                    .replace("##", "")
                                                    .replace("#", "")
                                                    .let { latexToReadableUnicode(it) }
                                                ttsEngine?.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, message.id)
                                                isSpeaking = true
                                                speakingMessageId = message.id
                                            }
                                        },
                                        onCopy = {
                                            val copyText = buildString {
                                                append(doubt.rawMarkdown.ifBlank { doubt.stepByStepSolution.joinToString("\n") })
                                                if (doubt.finalAnswer.isNotBlank()) {
                                                    append("\n\n")
                                                    append(doubt.finalAnswer)
                                                }
                                            }
                                            clipboardManager.setText(AnnotatedString(copyText))
                                            copiedMessageId = message.id
                                            Toast.makeText(
                                                context,
                                                if (isBengali) "কপি করা হয়েছে" else "Copied",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onShare = {
                                            val shareBody = buildString {
                                                append(doubt.questionText)
                                                append("\n\n")
                                                append(doubt.rawMarkdown.ifBlank { doubt.stepByStepSolution.joinToString("\n") })
                                                if (doubt.finalAnswer.isNotBlank()) {
                                                    append("\n\n")
                                                    append(doubt.finalAnswer)
                                                }
                                                append("\n— ExamSaathi AI")
                                            }
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareBody)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(
                                                    shareIntent,
                                                    if (isBengali) "সমাধান শেয়ার করুন" else "Share solution"
                                                )
                                            )
                                        },
                                        onToggleBookmark = {
                                            val nextState = doubtViewModel.toggleBookmark(doubt)
                                            Toast.makeText(
                                                context,
                                                if (isBengali) {
                                                    if (nextState) "বুকমার্ক সেভ করা হয়েছে" else "বুকমার্ক সরানো হলো"
                                                } else {
                                                    if (nextState) "Saved to Bookmarks" else "Removed from saved"
                                                },
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onReport = { reportingDoubt = doubt }
                                    )

                                    if (message.id == lastAiMessageId && !isThisStreaming && !doubt.isError) {
                                        FollowUpSuggestionChips(
                                            isBengali = isBengali,
                                            enabled = !isAnalyzing,
                                            palette = palette,
                                            onChipClick = { promptText -> processQuery(promptText, null, null) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isAnalyzing && streamingMessageId == null) {
                        item(key = "ai_shimmer_thinking") {
                            GeminiShimmerThinkingBlock(
                                isBengali = isBengali,
                                responseMode = responseMode,
                                palette = palette
                            )
                        }
                    }
                }
            }

            // Floating Scroll-to-Bottom Pill (exact ChatGPT / Gemini detail)
            androidx.compose.animation.AnimatedVisibility(
                visible = showScrollToBottomBtn,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut() + scaleOut(targetScale = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            if (chatMessages.isNotEmpty()) {
                                listState.animateScrollToItem(chatMessages.size - 1)
                            }
                        }
                    },
                    shape = CircleShape,
                    color = palette.composerPillBg,
                    border = BorderStroke(1.dp, palette.composerPillBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("doubt_scroll_bottom_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (isBengali) "নিচে যান" else "Scroll to bottom",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 3. Signature ChatGPT / Gemini 2-Row Floating Pill Composer
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            ChatGptFloatingPillComposer(
                isBengali = isBengali,
                subjectsList = subjectsList,
                selectedSubject = selectedSubject,
                allSubjectsLabel = allSubjectsLabel,
                onSelectSubject = {
                    selectedSubject = it
                    showSubjectPicker = false
                },
                responseMode = responseMode,
                onSelectResponseMode = {
                    responseMode = it
                    showModePicker = false
                },
                textQuery = textQuery,
                onTextQueryChange = { textQuery = it },
                capturedBitmap = capturedBitmap,
                onClearBitmap = { capturedBitmap = null },
                isAnalyzing = isAnalyzing,
                showPlusMenu = showPlusMenu,
                onTogglePlusMenu = {
                    showPlusMenu = !showPlusMenu
                    if (showPlusMenu) {
                        showSubjectPicker = false
                        showModePicker = false
                    }
                },
                showSubjectPicker = showSubjectPicker,
                onToggleSubjectPicker = {
                    showSubjectPicker = !showSubjectPicker
                    if (showSubjectPicker) {
                        showPlusMenu = false
                        showModePicker = false
                    }
                },
                showModePicker = showModePicker,
                onToggleModePicker = {
                    showModePicker = !showModePicker
                    if (showModePicker) {
                        showPlusMenu = false
                        showSubjectPicker = false
                    }
                },
                palette = palette,
                onPickCamera = triggerCamera,
                onPickGallery = triggerGallery,
                onPickGradeSheet = triggerGradeSheetPhoto,
                onStartVoice = {
                    showPlusMenu = false
                    showSubjectPicker = false
                    showModePicker = false
                    startSpeechToText()
                },
                autoReadAloud = autoReadAloud,
                onToggleAutoVoice = toggleAutoVoice,
                onSend = { processQuery(textQuery, capturedBitmap, null) },
                onStop = stopGeneration,
                modifier = Modifier.widthIn(max = 680.dp)
            )
        }
        }
    }

    // Interactive Doubt-to-Quiz & Flip-Flashcards Modal Sheet
    DoubtPracticePackSheet(
        state = practicePackState,
        isBengali = isBengali,
        onRetry = { doubt ->
            val packCost = AiCreditPolicy.PRACTICE_PACK_COST
            if (credits < packCost) {
                doubtViewModel.dismissPracticePack()
                requiredCreditsForSheet = packCost
                showCreditOptionsDialog = true
            } else {
                doubtViewModel.generatePracticePack(
                    doubt = doubt,
                    studentClassId = classId,
                    studentClassName = resolvedClassName,
                    isBengali = isBengali,
                    onConsumeCredit = onConsumeCredit
                )
            }
        },
        onDismiss = { doubtViewModel.dismissPracticePack() }
    )

    // Zero-Credit / Earn Free Credits Modal Bottom Sheet
    if (showCreditOptionsDialog) {
        AiCreditsBottomSheet(
            credits = credits,
            requiredCredits = requiredCreditsForSheet,
            isBengali = isBengali,
            onWatchAd = {
                showCreditOptionsDialog = false
                showAdForCreditsDialog = true
            },
            onDismiss = {
                showCreditOptionsDialog = false
                requiredCreditsForSheet = 0
            }
        )
    }

    if (showAdForCreditsDialog) {
        RewardedAdDialog(
            rewardType = AdRewardType.AI_CREDITS,
            isBengali = isBengali,
            onRewardEarned = { onWatchAdForCredits() },
            onDismiss = { showAdForCreditsDialog = false }
        )
    }

    // AI-Generated Content Reporting Dialog
    reportingDoubt?.let { targetDoubt ->
        val reportReasons = if (isBengali) {
            listOf(
                "ভুল বা বিভ্রান্তিকর উত্তর",
                "অনুপযুক্ত বা ক্ষতিকর বিষয়বস্তু",
                "পাঠ্যক্রম বহির্ভূত উত্তর"
            )
        } else {
            listOf(
                "Inaccurate or misleading answer",
                "Inappropriate or harmful content",
                "Off-topic / outside syllabus"
            )
        }
        var selectedReason by remember(targetDoubt.id) { mutableStateOf(reportReasons.first()) }
        AlertDialog(
            onDismissRequest = { reportingDoubt = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = if (isBengali) "উত্তর রিপোর্ট করুন" else "Report AI Response",
                    style = AppDesign.Text.Title
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBengali) "সমস্যার কারণ নির্বাচন করুন:" else "Select the issue with this answer:",
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    reportReasons.forEach { reason ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedReason = reason }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason }
                            )
                            Text(
                                text = reason,
                                style = AppDesign.Text.Body,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportAiResponse(
                            targetDoubt.questionText,
                            targetDoubt.stepByStepSolution.joinToString("\n"),
                            targetDoubt.subject,
                            selectedReason
                        )
                        reportingDoubt = null
                        Toast.makeText(
                            context,
                            if (isBengali) "রিপোর্ট জমা হয়েছে। ধন্যবাদ!" else "Report submitted. Thank you!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isBengali) "রিপোর্ট পাঠান" else "Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { reportingDoubt = null }) {
                    Text(if (isBengali) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ModernAiTopHeader(
    isBengali: Boolean,
    className: String,
    credits: Int,
    subjectsList: List<String>,
    selectedSubject: String,
    responseMode: TutorResponseMode,
    autoReadAloud: Boolean,
    showDivider: Boolean,
    palette: ModernAiChatPalette,
    onSelectMode: (TutorResponseMode) -> Unit,
    onSelectSubject: (String) -> Unit,
    onToggleAutoVoice: () -> Unit,
    onOpenHistory: () -> Unit,
    onNewChat: () -> Unit,
    onCreditsClick: () -> Unit
) {
    var showModelMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.canvasBackground)
            .testTag("doubt_top_header_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Signature ChatGPT 2-Line Minimal Sidebar Drawer Icon
            val drawerButtonDesc = if (isBengali) "ডাউট হিস্ট্রি সাইডবার" else "Doubt History Sidebar"
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .semantics { contentDescription = drawerButtonDesc }
                    .testTag("doubt_history_drawer_btn")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .width(19.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(MaterialTheme.colorScheme.onBackground)
                    )
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(MaterialTheme.colorScheme.onBackground)
                    )
                }
            }

            // 2. Clean "ExamSaathi AI ⌄" Model & Mode Switcher (Exact ChatGPT Header Style)
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showModelMenu = true }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("doubt_model_dropdown_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "ExamSaathi AI",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (isBengali) "মোড পরিবর্তন করুন" else "Change tutor mode",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = showModelMenu,
                    onDismissRequest = { showModelMenu = false },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val safeCredits = credits.coerceAtLeast(0)
                    if (className.isNotBlank()) {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = SecondaryEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = "$className • WBBSE",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = { showModelMenu = false }
                        )
                    }
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = if (isBengali) "এআই ক্রেডিট: ${safeCredits.toBengaliDigits()}টি (+ ফ্রি)" else "AI Credits: $safeCredits (+ Free)",
                                fontWeight = FontWeight.Bold,
                                color = PrimaryIndigo
                            )
                        },
                        onClick = {
                            showModelMenu = false
                            onCreditsClick()
                        }
                    )
                    HorizontalDivider(thickness = 0.7.dp, color = palette.subtleDivider)
                    TutorResponseMode.entries.forEach { mode ->
                        val selected = mode == responseMode
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = mode.icon,
                                    contentDescription = null,
                                    tint = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = if (isBengali) mode.labelBn else mode.labelEn,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            trailingIcon = {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            },
                            onClick = {
                                onSelectMode(mode)
                                showModelMenu = false
                            }
                        )
                    }
                    HorizontalDivider(thickness = 0.7.dp, color = palette.subtleDivider)
                    subjectsList.forEach { subj ->
                        val selected = subj == selectedSubject
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = subj,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            onClick = {
                                onSelectSubject(subj)
                                showModelMenu = false
                            }
                        )
                    }
                }
            }

            // 3. Compact AI Credit Pill right before Headphones
            val safeHeaderCredits = credits.coerceAtLeast(0)
            val creditPillTint = when {
                safeHeaderCredits <= 0 -> Color(0xFFEF4444)
                palette.isDark -> Color(0xFFA5B4FC)
                else -> PrimaryIndigo
            }
            val creditPillBg = when {
                safeHeaderCredits <= 0 -> Color(0xFFEF4444).copy(alpha = if (palette.isDark) 0.20f else 0.10f)
                palette.isDark -> PrimaryIndigo.copy(alpha = 0.22f)
                else -> PrimaryIndigo.copy(alpha = 0.10f)
            }
            val creditPillBorder = when {
                safeHeaderCredits <= 0 -> Color(0xFFEF4444).copy(alpha = 0.35f)
                palette.isDark -> PrimaryIndigo.copy(alpha = 0.42f)
                else -> PrimaryIndigo.copy(alpha = 0.24f)
            }
            val creditsDesc = if (isBengali) {
                "এআই ক্রেডিট ${safeHeaderCredits.toBengaliDigits()}টি"
            } else {
                "AI Credits $safeHeaderCredits"
            }
            Surface(
                onClick = onCreditsClick,
                shape = RoundedCornerShape(999.dp),
                color = creditPillBg,
                border = BorderStroke(1.dp, creditPillBorder),
                modifier = Modifier
                    .semantics { contentDescription = creditsDesc }
                    .testTag("doubt_header_credits_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = creditPillTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isBengali) "${safeHeaderCredits.toBengaliDigits()} +" else "$safeHeaderCredits +",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = creditPillTint,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            // 4. Headphones (Voice Tutor Toggle)
            IconButton(
                onClick = onToggleAutoVoice,
                modifier = Modifier
                    .size(38.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("doubt_voice_tutor_toggle_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (autoReadAloud) PrimaryIndigo.copy(alpha = 0.16f) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Headphones,
                        contentDescription = if (isBengali) "ভয়েস টিউটর টগল" else "Toggle Voice Tutor",
                        tint = if (autoReadAloud) PrimaryIndigo else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            // 4. Square-with-Pencil New Chat Compose Icon (Exact ChatGPT Header)
            val newChatDesc = if (isBengali) "নতুন চ্যাট" else "New chat"
            IconButton(
                onClick = onNewChat,
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .semantics { contentDescription = newChatDesc }
                    .testTag("doubt_new_chat_btn")
            ) {
                ChatGptComposeIcon(
                    tint = MaterialTheme.colorScheme.onBackground,
                    size = 21.dp
                )
            }
        }

        if (showDivider) {
            HorizontalDivider(
                color = palette.subtleDivider,
                thickness = 0.8.dp
            )
        }
    }
}

@Composable
private fun GeminiWelcomeCanvas(
    isBengali: Boolean,
    classId: String,
    subjectsList: List<String>,
    allSubjectsLabel: String,
    palette: ModernAiChatPalette,
    onCameraPrompt: () -> Unit,
    onGradeSheetPrompt: () -> Unit,
    onVoicePrompt: () -> Unit,
    onStarterPrompt: (subject: String, mode: TutorResponseMode, prompt: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val breathe = rememberInfiniteTransition(label = "welcome_sparkle")
    val glowScale by breathe.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Soft Translucent Halo + Inner Indigo Sparkle Orb (Exact Match to Mockups)
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(
                    PrimaryIndigo.copy(alpha = if (palette.isDark) 0.16f else 0.13f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .scale(glowScale)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (isBengali) "হ্যালো! আজ কী শিখবে?" else "Hello! What shall we learn?",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                textAlign = TextAlign.Center
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isBengali) {
                "প্রশ্ন লিখুন, খাতার ছবি তুলে সমাধান বা মূল্যায়ন করুন, অথবা ভয়েস টিউটরে কথা বলুন"
            } else {
                "Solve textbook photos, grade handwritten answers, get hints, or talk with Voice Tutor"
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 3 Horizontal Quick Action Pills (Soft Pastel Light / Sleek Dark Bordered)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WelcomeQuickPill(
                icon = Icons.Filled.CameraAlt,
                tint = Color(0xFF4F46E5),
                lightBg = Color(0xFFF3F1FF),
                lightBorder = Color(0xFFE1DCFE),
                label = if (isBengali) "ছবি স্ক্যান" else "Scan Photo",
                palette = palette,
                onClick = onCameraPrompt
            )
            WelcomeQuickPill(
                icon = Icons.Filled.FactCheck,
                tint = Color(0xFFE28725),
                lightBg = Color(0xFFFFF8EB),
                lightBorder = Color(0xFFFDE6BF),
                label = if (isBengali) "খাতা মূল্যায়ন" else "Grade Sheet",
                palette = palette,
                onClick = onGradeSheetPrompt
            )
            WelcomeQuickPill(
                icon = Icons.Filled.RecordVoiceOver,
                tint = Color(0xFF1F9D68),
                lightBg = Color(0xFFECFDF5),
                lightBorder = Color(0xFFC6F1DC),
                label = if (isBengali) "ভয়েস টিউটর" else "Voice Tutor",
                palette = palette,
                onClick = onVoicePrompt
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2x2 Compact Horizontal Action Starter Cards Grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StarterPromptTile(
                    icon = Icons.Filled.FactCheck,
                    iconTint = Color(0xFFE28725),
                    title = if (isBengali) "হাতে লেখা খাতা যাচাই" else "Grade My Answer",
                    subtitle = if (isBengali) "ছবি তুলে নম্বর ও ভুল দেখো" else "Board marks & feedback",
                    palette = palette,
                    onClick = onGradeSheetPrompt,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("doubt_starter_grade")
                )
                val mathSubject = remember(subjectsList, allSubjectsLabel) {
                    subjectsList.firstOrNull { it.contains("গণিত") || it.contains("Math", ignoreCase = true) }
                        ?: allSubjectsLabel
                }
                val scienceSubject = remember(subjectsList, allSubjectsLabel) {
                    subjectsList.firstOrNull {
                        it.contains("জীবনবিজ্ঞান") || it.contains("বিজ্ঞান") || it.contains("পরিবেশ") ||
                            it.contains("Science", ignoreCase = true) || it.contains("Environment", ignoreCase = true)
                    } ?: allSubjectsLabel
                }
                val lowerClassId = classId.lowercase()
                val isPrimaryBand = lowerClassId.contains("class_5") || lowerClassId.contains("class_6")
                val isMiddleBand = lowerClassId.contains("class_7") || lowerClassId.contains("class_8")

                StarterPromptTile(
                    icon = Icons.Filled.Psychology,
                    iconTint = Color(0xFF8B5CF6),
                    title = if (isBengali) "হিন্ট মোডে গণিত শেখো" else "Socratic Hint Mode",
                    subtitle = if (isBengali) "ধাপে ধাপে ক্লু দিয়ে নিজে করো" else "Learn via guided clues",
                    palette = palette,
                    onClick = {
                        val mathPrompt = when {
                            isPrimaryBand -> if (isBengali) {
                                "ভগ্নাংশ 3/4 + 2/3 যোগ করার সহজ নিয়ম আমাকে সরাসরি উত্তর না দিয়ে প্রথম হিন্ট দাও"
                            } else {
                                "Give me the first Socratic hint to add fractions 3/4 + 2/3 step by step"
                            }
                            isMiddleBand -> if (isBengali) {
                                "সরল সমীকরণ 3x + 7 = 22 সমাধান করতে আমাকে সরাসরি উত্তর না দিয়ে প্রথম হিন্ট দাও"
                            } else {
                                "Help me solve 3x + 7 = 22 using Socratic hints without giving away the answer"
                            }
                            else -> if (isBengali) {
                                "দ্বিঘাত সমীকরণ x² - 5x + 6 = 0 সমাধান করতে আমাকে সরাসরি উত্তর না দিয়ে প্রথম হিন্ট দাও"
                            } else {
                                "Help me solve x² - 5x + 6 = 0 using Socratic hints step-by-step"
                            }
                        }
                        onStarterPrompt(mathSubject, TutorResponseMode.SOCRATIC_HINT, mathPrompt)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("doubt_starter_socratic")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StarterPromptTile(
                    icon = Icons.Filled.CameraAlt,
                    iconTint = Color(0xFF4F46E5),
                    title = if (isBengali) "ছবি তুলে সমাধান" else "Snap & Solve",
                    subtitle = if (isBengali) "অঙ্ক বা বিজ্ঞানের প্রশ্ন" else "Math & Science photo",
                    palette = palette,
                    onClick = onCameraPrompt,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("doubt_starter_camera")
                )
                val lowerClassForNote = classId.lowercase()
                val isPrimaryNote = lowerClassForNote.contains("class_5") || lowerClassForNote.contains("class_6")
                val isMiddleNote = lowerClassForNote.contains("class_7") || lowerClassForNote.contains("class_8")
                val noteSubject = remember(subjectsList, allSubjectsLabel) {
                    subjectsList.firstOrNull {
                        it.contains("জীবনবিজ্ঞান") || it.contains("বিজ্ঞান") || it.contains("পরিবেশ") ||
                            it.contains("Science", ignoreCase = true) || it.contains("Environment", ignoreCase = true)
                    } ?: allSubjectsLabel
                }
                StarterPromptTile(
                    icon = Icons.Filled.School,
                    iconTint = Color(0xFF1F9D68),
                    title = if (isBengali) {
                        if (isPrimaryNote || isMiddleNote) "পরীক্ষার আদর্শ নোট" else "বোর্ড স্টাইল নোট"
                    } else {
                        if (isPrimaryNote || isMiddleNote) "Exam Style Note" else "Board Exam Style"
                    },
                    subtitle = if (isBengali) {
                        when {
                            isPrimaryNote -> "খাদ্যশৃঙ্খল ও পরিবেশের পয়েন্ট"
                            isMiddleNote -> "সালোকসংশ্লেষের সহজ পয়েন্ট"
                            else -> "সালোকসংশ্লেষের পূর্ণ উত্তর"
                        }
                    } else {
                        when {
                            isPrimaryNote -> "Food chain & environment note"
                            isMiddleNote -> "Photosynthesis key points"
                            else -> "Full-marks science note"
                        }
                    },
                    palette = palette,
                    onClick = {
                        val notePrompt = when {
                            isPrimaryNote -> if (isBengali) {
                                "আমাদের পরিবেশে খাদ্যশৃঙ্খল কাকে বলে এবং পরিবেশ সুস্থ রাখার ৩টি উপায় সহজ পয়েন্টে লিখে দাও"
                            } else {
                                "Explain food chain and 3 simple ways to keep our environment clean in easy points"
                            }
                            isMiddleNote -> if (isBengali) {
                                "সালোকসংশ্লেষ প্রক্রিয়া কী এবং উদ্ভিদ ও প্রাণীর জীবনে এর গুরুত্ব সহজ পয়েন্ট করে বুঝিয়ে দাও"
                            } else {
                                "Explain photosynthesis and its importance for plants and animals in structured exam points"
                            }
                            else -> if (isBengali) {
                                "মাধ্যমিক জীবনবিজ্ঞানে সালোকসংশ্লেষের আলোক-নির্ভর দশা পূর্ণমানের মতো পয়েন্ট করে বুঝিয়ে দাও"
                            } else {
                                "Write a full-marks WBBSE board exam answer on the light reaction of photosynthesis"
                            }
                        }
                        onStarterPrompt(noteSubject, TutorResponseMode.BOARD_EXAM, notePrompt)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("doubt_starter_science")
                )
            }
        }
    }
}

@Composable
private fun WelcomeQuickPill(
    icon: ImageVector,
    tint: Color,
    lightBg: Color,
    lightBorder: Color,
    label: String,
    palette: ModernAiChatPalette,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (palette.isDark) Color(0xFF17171A) else lightBg,
        border = BorderStroke(1.dp, if (palette.isDark) Color(0xFF2D2E32) else lightBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun StarterPromptTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    palette: ModernAiChatPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.starterCardBg,
        border = BorderStroke(1.dp, palette.starterCardBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (palette.isDark) iconTint.copy(alpha = 0.22f) else iconTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (palette.isDark) iconTint else Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Filled.NorthEast,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.58f),
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ChatGptUserBubble(
    message: ChatMessage.UserMessage,
    allSubjectsLabel: String,
    palette: ModernAiChatPalette
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 22.dp,
                bottomStart = 22.dp,
                bottomEnd = 6.dp
            ),
            color = palette.userBubbleBg,
            modifier = Modifier.widthIn(max = 296.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (message.bitmap != null) {
                    Image(
                        bitmap = message.bitmap.asImageBitmap(),
                        contentDescription = "সংযুক্ত প্রশ্নের ছবি",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(158.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                if (message.subject.isNotBlank() && message.subject != allSubjectsLabel) {
                    Text(
                        text = message.subject,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = PrimaryIndigo
                    )
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    ),
                    color = palette.userBubbleText
                )
            }
        }
    }
}

@Composable
private fun GeminiBorderlessAiResponse(
    message: ChatMessage.AiMessage,
    isBengali: Boolean,
    allSubjectsLabel: String,
    palette: ModernAiChatPalette,
    isStreaming: Boolean,
    isSpeaking: Boolean,
    isCopied: Boolean,
    isBookmarked: Boolean,
    onGeneratePracticePack: () -> Unit,
    onToggleTts: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleBookmark: () -> Unit,
    onReport: () -> Unit
) {
    val doubt = message.doubt

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Minimal Assistant Identity Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (doubt.isError) SolidColor(WrongRed) else GeminiSparkleGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (doubt.isError) Icons.Filled.ErrorOutline else Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = "ExamSaathi AI",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (doubt.subject.isNotBlank() && doubt.subject != allSubjectsLabel) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PrimaryIndigo.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = doubt.subject,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = PrimaryIndigo,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            if (doubt.modeLabel.isNotBlank() && !doubt.isError) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SecondaryEmerald.copy(alpha = 0.11f)
                ) {
                    Text(
                        text = doubt.modeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = SecondaryEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Full GitHub-Flavored Markdown + KaTeX Math Editorial Answer Flow
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val fullMarkdownBody = remember(doubt.rawMarkdown, doubt.stepByStepSolution) {
                doubt.rawMarkdown.ifBlank { doubt.stepByStepSolution.joinToString("\n") }
            }
            MarkdownKaTeXContent(
                markdown = fullMarkdownBody,
                isStreaming = isStreaming,
                isBengali = isBengali
            )

            if (isStreaming) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = PrimaryIndigo,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isBengali) "উত্তর লেখা হচ্ছে..." else "Writing...",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryIndigo
                    )
                }
            }

            if (doubt.keyConcept.isNotBlank() && !isStreaming) {
                val formattedKey = remember(doubt.keyConcept, palette.isDark) {
                    formatInlineMarkdownAndMath(
                        raw = doubt.keyConcept,
                        inlineCodeBg = palette.inlineCodeBg,
                        accentColor = if (palette.isDark) Color(0xFFA5B4FC) else PrimaryIndigo
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.calloutKeyBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isBengali) "মনে রেখো" else "Key Takeaway",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryIndigo
                        )
                        Text(
                            text = formattedKey,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (doubt.finalAnswer.isNotBlank() && !isStreaming) {
                val formattedFinal = remember(doubt.finalAnswer, palette.isDark) {
                    formatInlineMarkdownAndMath(
                        raw = doubt.finalAnswer,
                        inlineCodeBg = palette.inlineCodeBg,
                        accentColor = if (palette.isDark) Color(0xFFA5B4FC) else PrimaryIndigo
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (doubt.isError) WrongRed.copy(alpha = 0.10f) else palette.calloutAnswerBg
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (doubt.isError) Icons.Filled.Info else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (doubt.isError) WrongRed else SecondaryEmerald,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = formattedFinal,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Instant Doubt-to-Quiz & Flashcards CTA Pill
        if (!isStreaming && !doubt.isError) {
            Surface(
                onClick = onGeneratePracticePack,
                shape = RoundedCornerShape(999.dp),
                color = PrimaryIndigo.copy(alpha = if (palette.isDark) 0.20f else 0.09f),
                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.28f)),
                modifier = Modifier.testTag("doubt_generate_quiz_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Quiz,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isBengali) "কুইজ ও ফ্ল্যাশকার্ড তৈরি করুন" else "Generate Quiz & Flashcards",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PrimaryIndigo
                    )
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        // Minimal ChatGPT / Gemini Icon Action Row
        if (!isStreaming) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                MinimalAiActionIcon(
                    icon = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isBengali) (if (isSpeaking) "পড়া বন্ধ করুন" else "শুনুন") else "Listen",
                    tint = if (isSpeaking) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onToggleTts,
                    testTag = "doubt_tts_btn"
                )
                MinimalAiActionIcon(
                    icon = if (isCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = if (isBengali) "কপি করুন" else "Copy",
                    tint = if (isCopied) SecondaryEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onCopy,
                    testTag = "doubt_copy_btn"
                )
                MinimalAiActionIcon(
                    icon = Icons.Filled.Share,
                    contentDescription = if (isBengali) "শেয়ার করুন" else "Share",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onShare,
                    testTag = "doubt_share_btn"
                )
                if (!doubt.isError) {
                    MinimalAiActionIcon(
                        icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBengali) "বুকমার্ক" else "Save",
                        tint = if (isBookmarked) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onToggleBookmark,
                        testTag = "doubt_bookmark_btn"
                    )
                    MinimalAiActionIcon(
                        icon = Icons.Filled.Flag,
                        contentDescription = if (isBengali) "রিপোর্ট করুন" else "Report",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onReport,
                        testTag = "doubt_report_btn"
                    )
                }
            }

            if (!doubt.isError) {
                Text(
                    text = if (isBengali) {
                        "AI-তৈরি উত্তর — চূড়ান্ত পরীক্ষার জন্য পাঠ্যবইয়ের সাথে যাচাই করুন।"
                    } else {
                        "AI-generated answer — verify important details with your textbook."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun MinimalAiActionIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FollowUpSuggestionChips(
    isBengali: Boolean,
    enabled: Boolean,
    palette: ModernAiChatPalette,
    onChipClick: (String) -> Unit
) {
    val chips = remember(isBengali) {
        if (isBengali) {
            listOf("সহজভাবে বোঝাও", "উদাহরণ দাও", "ধাপে ধাপে শেখাও", "অনুশীলন প্রশ্ন")
        } else {
            listOf("Explain simply", "Give example", "Step-by-step", "Practice quiz")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        chips.forEachIndexed { idx, label ->
            Surface(
                onClick = { if (enabled) onChipClick(label) },
                enabled = enabled,
                shape = RoundedCornerShape(999.dp),
                color = palette.starterCardBg,
                border = BorderStroke(1.dp, palette.starterCardBorder),
                modifier = Modifier.testTag("doubt_followup_chip_$idx")
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun GeminiShimmerThinkingBlock(
    isBengali: Boolean,
    responseMode: TutorResponseMode,
    palette: ModernAiChatPalette
) {
    val transition = rememberInfiniteTransition(label = "gemini_shimmer")
    val pulseScale by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val shimmerX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(palette.shimmerBase, palette.shimmerHighlight, palette.shimmerBase),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 260f, 0f)
    )

    val statusText = when (responseMode) {
        TutorResponseMode.GRADE_SHEET -> if (isBengali) "খাতা মূল্যায়ন ও নম্বর হিসাব হচ্ছে..." else "Grading answer sheet..."
        TutorResponseMode.SOCRATIC_HINT -> if (isBengali) "তোমার জন্য সহজ হিন্ট তৈরি হচ্ছে..." else "Preparing a helpful hint..."
        else -> if (isBengali) "ধাপে ধাপে উত্তর তৈরি হচ্ছে..." else "Thinking step-by-step..."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(GeminiSparkleGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Smooth Gemini-Style Gradient Shimmer Lines
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 34.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.52f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush)
            )
        }
    }
}

@Composable
private fun ChatGptFloatingPillComposer(
    isBengali: Boolean,
    subjectsList: List<String>,
    selectedSubject: String,
    allSubjectsLabel: String,
    onSelectSubject: (String) -> Unit,
    responseMode: TutorResponseMode,
    onSelectResponseMode: (TutorResponseMode) -> Unit,
    textQuery: String,
    onTextQueryChange: (String) -> Unit,
    capturedBitmap: Bitmap?,
    onClearBitmap: () -> Unit,
    isAnalyzing: Boolean,
    showPlusMenu: Boolean,
    onTogglePlusMenu: () -> Unit,
    showSubjectPicker: Boolean,
    onToggleSubjectPicker: () -> Unit,
    showModePicker: Boolean,
    onToggleModePicker: () -> Unit,
    palette: ModernAiChatPalette,
    onPickCamera: () -> Unit,
    onPickGallery: () -> Unit,
    onPickGradeSheet: () -> Unit,
    onStartVoice: () -> Unit,
    autoReadAloud: Boolean,
    onToggleAutoVoice: () -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canSend = (textQuery.isNotBlank() || capturedBitmap != null) && !isAnalyzing
    val plusRotation by animateFloatAsState(
        targetValue = if (showPlusMenu) 45f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "plus_rotation"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.canvasBackground)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Inline Expandable 4-Card Attachment Tray (Gallery / Subject / Mode / Grade Sheet)
        AnimatedVisibility(
            visible = showPlusMenu,
            enter = fadeIn(tween(150)) + expandVertically(tween(190)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doubt_attachment_tray"),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AttachmentActionCard(
                    icon = Icons.Filled.PhotoLibrary,
                    iconTint = SecondaryEmerald,
                    title = if (isBengali) "গ্যালারি" else "Gallery",
                    subtitle = if (isBengali) "ছবি বেছে নিন" else "Pick photo",
                    onClick = onPickGallery,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doubt_attach_gallery_btn")
                )
                AttachmentActionCard(
                    icon = Icons.Filled.FactCheck,
                    iconTint = Color(0xFFE28725),
                    title = if (isBengali) "খাতা যাচাই" else "Grade",
                    subtitle = if (isBengali) "নম্বর দেখুন" else "Check sheet",
                    onClick = onPickGradeSheet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doubt_attach_grade_btn")
                )
                AttachmentActionCard(
                    icon = Icons.Filled.MenuBook,
                    iconTint = PrimaryIndigo,
                    title = if (isBengali) "বিষয়" else "Subject",
                    subtitle = selectedSubject,
                    onClick = onToggleSubjectPicker,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doubt_tray_subject_btn")
                )
                AttachmentActionCard(
                    icon = responseMode.icon,
                    iconTint = Color(0xFF8B5CF6),
                    title = if (isBengali) "মোড" else "Mode",
                    subtitle = if (isBengali) responseMode.labelBn else responseMode.labelEn,
                    onClick = onToggleModePicker,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doubt_tray_mode_btn")
                )
            }
        }

        // Inline Expandable Subject Selector Strip
        AnimatedVisibility(
            visible = showSubjectPicker,
            enter = fadeIn(tween(150)) + expandVertically(tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(subjectsList) { subj ->
                    val isSelected = selectedSubject == subj
                    Surface(
                        onClick = { onSelectSubject(subj) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) PrimaryIndigo else palette.starterCardBg,
                        border = if (isSelected) null else BorderStroke(1.dp, palette.starterCardBorder)
                    ) {
                        Text(
                            text = subj,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Inline Expandable Answer Style Selector Strip
        AnimatedVisibility(
            visible = showModePicker,
            enter = fadeIn(tween(150)) + expandVertically(tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doubt_mode_strip")
            ) {
                items(TutorResponseMode.entries) { mode ->
                    val isSelected = responseMode == mode
                    Surface(
                        onClick = { onSelectResponseMode(mode) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) PrimaryIndigo else palette.starterCardBg,
                        border = if (isSelected) null else BorderStroke(1.dp, palette.starterCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = mode.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else PrimaryIndigo,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBengali) mode.labelBn else mode.labelEn,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Exact ChatGPT Floating 2-Row Rounded Pill Composer
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.composerPillBg,
            border = BorderStroke(
                width = 1.dp,
                color = if (textQuery.isNotBlank()) PrimaryIndigo.copy(alpha = 0.42f) else palette.composerPillBorder
            ),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 8.dp, top = 11.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (capturedBitmap != null) {
                    Box(modifier = Modifier.size(62.dp)) {
                        Image(
                            bitmap = capturedBitmap.asImageBitmap(),
                            contentDescription = if (isBengali) "নির্বাচিত ছবি" else "Selected image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, palette.composerPillBorder, RoundedCornerShape(14.dp))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF111827))
                                .clickable(onClick = onClearBitmap),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isBengali) "ছবি সরান" else "Remove image",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Row 1 inside pill: Clean input field
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (textQuery.isEmpty()) {
                        Text(
                            text = if (isBengali) "যেকোনো প্রশ্ন জিজ্ঞাসা করুন..." else "Ask ExamSaathi AI...",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = textQuery,
                        onValueChange = onTextQueryChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.5.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 4,
                        cursorBrush = SolidColor(PrimaryIndigo),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = { if (canSend) onSend() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("doubt_input_field")
                    )
                }

                // Row 2 inside pill: Compact [ + ] [ Camera ] [ Mic ] [ Subject ⌄ ] [ Mode ⌄ ] [ Headphones ] [ ↑ / ■ ]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Compact Circular [+] More / Attachment Toggle
                    Surface(
                        onClick = onTogglePlusMenu,
                        shape = CircleShape,
                        color = if (showPlusMenu) PrimaryIndigo.copy(alpha = 0.16f)
                        else if (palette.isDark) Color(0xFF2B2C30) else Color(0xFFE5E7EB),
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("doubt_plus_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = if (isBengali) "অপশন যোগ করুন" else "More options",
                                tint = if (showPlusMenu) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .size(16.dp)
                                    .rotate(plusRotation)
                            )
                        }
                    }

                    // Compact Camera Scan Icon
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPickCamera)
                            .testTag("doubt_attach_camera_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = if (isBengali) "ক্যামেরা" else "Camera",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Compact Voice Input Mic Icon
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onStartVoice)
                            .testTag("doubt_voice_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = if (isBengali) "ভয়েস ইনপুট" else "Voice input",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Quick-Access Compact Subject & Mode Pills
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ComposerToolbarPill(
                            label = selectedSubject,
                            icon = null,
                            active = showSubjectPicker || selectedSubject != allSubjectsLabel,
                            palette = palette,
                            onClick = onToggleSubjectPicker,
                            testTag = "doubt_subject_pill_btn"
                        )
                        ComposerToolbarPill(
                            label = if (isBengali) responseMode.labelBn else responseMode.labelEn,
                            icon = responseMode.icon,
                            active = showModePicker || responseMode != TutorResponseMode.STEP_BY_STEP,
                            palette = palette,
                            onClick = onToggleModePicker,
                            testTag = "doubt_mode_pill_btn"
                        )
                    }

                    // Compact Voice Tutor Headphones Icon
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (autoReadAloud) PrimaryIndigo.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable(onClick = onToggleAutoVoice)
                            .testTag("doubt_composer_headphones_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headphones,
                            contentDescription = if (isBengali) "ভয়েস টিউটর" else "Voice tutor",
                            tint = if (autoReadAloud) PrimaryIndigo else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Sleek Compact Circular Send (↑) or Stop (■) Button
                    Surface(
                        onClick = { if (isAnalyzing) onStop() else onSend() },
                        enabled = isAnalyzing || canSend,
                        shape = CircleShape,
                        color = if (isAnalyzing || canSend) palette.sendActiveBg else palette.sendInactiveBg,
                        modifier = Modifier
                            .size(32.dp)
                            .alpha(if (isAnalyzing || canSend) 1f else 0.88f)
                            .testTag("doubt_send_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isAnalyzing) Icons.Filled.Stop else Icons.Filled.ArrowUpward,
                                contentDescription = if (isAnalyzing) {
                                    if (isBengali) "থামান" else "Stop"
                                } else {
                                    if (isBengali) "পাঠান" else "Send"
                                },
                                tint = if (isAnalyzing || canSend) palette.sendActiveIcon else palette.sendInactiveIcon,
                                modifier = Modifier.size(if (isAnalyzing) 14.dp else 17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerToolbarPill(
    label: String,
    icon: ImageVector?,
    active: Boolean,
    palette: ModernAiChatPalette,
    onClick: () -> Unit,
    testTag: String
) {
    val pillBg = when {
        active && palette.isDark -> PrimaryIndigo.copy(alpha = 0.24f)
        active -> PrimaryIndigo.copy(alpha = 0.11f)
        palette.isDark -> Color(0xFF282A2E)
        else -> Color.White
    }
    val pillBorder = when {
        active && palette.isDark -> PrimaryIndigo.copy(alpha = 0.50f)
        active -> PrimaryIndigo.copy(alpha = 0.36f)
        else -> palette.composerPillBorder
    }
    val pillTint = when {
        active && palette.isDark -> Color(0xFFA5B4FC)
        active -> PrimaryIndigo
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = pillBg,
        border = BorderStroke(1.dp, pillBorder),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = pillTint,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = pillTint,
                maxLines = 1,
                softWrap = false
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = pillTint,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun AttachmentActionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = iconTint.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, iconTint.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
