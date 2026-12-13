package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademicClassProvider
import com.example.data.model.AssessmentMode
import com.example.data.model.PlaylistItem
import com.example.data.model.TopicItem
import com.example.data.model.VideoLesson
import com.example.data.model.VideoLessonProvider
import com.example.data.model.toBengaliDigits
import com.example.ui.components.VideoPlayer
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppItemState
import com.example.ui.theme.AppPrimaryButton
import com.example.ui.theme.AppSecondaryButton
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.launch
import java.util.Locale

internal fun Context.findActivity(): Activity? {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) return currentContext
        currentContext = currentContext.baseContext
    }
    return null
}

private fun formatPlayerMillis(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

internal fun extractBadgeDuration(raw: String?): String {
    val cleaned = raw.orEmpty()
        .replace("মিনিট", "")
        .replace("min", "", ignoreCase = true)
        .replace("mins", "", ignoreCase = true)
        .trim()
        .map { ch ->
            when (ch) {
                '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                else -> ch
            }
        }
        .joinToString("")
        .trim()
    val match = Regex("\\d{1,2}:\\d{2}").find(cleaned)
    return match?.value ?: cleaned.takeIf { it.isNotBlank() && it.length <= 8 } ?: "10:00"
}

private val ThumbnailNavy = Color(0xFF242B5E)
private val PlayerFrameDark = Color(0xFF0E1324)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoLessonScreen(
    lesson: VideoLesson,
    topic: TopicItem? = null,
    isBengali: Boolean = true,
    viewModel: DeshExamViewModel? = null,
    onBack: () -> Unit,
    onStartQuiz: ((mode: AssessmentMode, targetId: String, title: String) -> Unit)? = null,
    onOpenDoubtSolver: (() -> Unit)? = null,
    onFullscreenChanged: ((Boolean) -> Unit)? = null,
    onPlayerModeChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val playerListState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var isFullscreen by remember { mutableStateOf(false) }
    var shouldAutoPlayCurrent by remember(lesson.safeId) { mutableStateOf(true) }
    var showNotesSheet by remember { mutableStateOf(false) }
    var isLiked by remember(lesson.safeId) { mutableStateOf(false) }
    var isDisliked by remember(lesson.safeId) { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }
    var isDescriptionExpanded by remember(lesson.safeId) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onPlayerModeChanged?.invoke(true)
    }

    val subjects by (viewModel?.subjects?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) })
    val allSubjectTopics by (viewModel?.topics?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) })
    val videoProgressMap by (viewModel?.videoProgressMap?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyMap()) })
    val bookmarks by (viewModel?.bookmarks?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) })
    val profile by (viewModel?.studentProfile?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) })

    val isBookmarked = remember(bookmarks, lesson.safeId, topic?.id) {
        bookmarks.any { it.id == lesson.safeId || (topic?.id != null && it.id == topic.id) }
    }

    val topicTitle = remember(topic, isBengali, lesson) {
        if (topic != null) {
            if (isBengali) topic.titleBengali.ifBlank { topic.titleEnglish }
            else topic.titleEnglish.ifBlank { topic.titleBengali }
        } else {
            lesson.safeTitle.substringBefore(" - ").substringBefore(" — ").ifBlank { lesson.safeTitle }
        }
    }

    val matchedSubject = remember(subjects, topic, lesson) {
        val targetSubjectId = topic?.subjectId?.takeIf { it.isNotBlank() } ?: lesson.safeSubjectId
        subjects.firstOrNull { it.id == targetSubjectId }
    }

    val shortSubjectName = remember(matchedSubject, isBengali) {
        when {
            matchedSubject != null -> if (isBengali) matchedSubject.nameBengali else matchedSubject.nameEnglish
            else -> if (isBengali) "ভিডিও ক্লাস" else "Video Class"
        }
    }

    val shortClassLabel = remember(profile?.classId, isBengali) {
        val norm = AcademicClassProvider.normalizeToWbbseClassId(profile?.classId ?: "class_10_wbbse")
        val cls = AcademicClassProvider.getClassById(norm) ?: AcademicClassProvider.ALL_CLASSES.lastOrNull()
        if (isBengali) cls?.nameBengali ?: "১০ম শ্রেণী" else cls?.nameEnglish ?: "Class 10"
    }

    val topBarTitle = remember(shortSubjectName, shortClassLabel, matchedSubject, topicTitle) {
        if (matchedSubject != null) "$shortSubjectName ($shortClassLabel)" else topicTitle
    }

    val episodes = remember(lesson, topicTitle) {
        val list = lesson.safePlaylist
        if (list.isNotEmpty()) {
            list
        } else {
            val singleSrc = lesson.getEffectiveVideoSource()
            if (singleSrc.isNotBlank()) {
                val isDirect = VideoLesson.isDirectMediaUrl(singleSrc)
                listOf(
                    PlaylistItem(
                        id = lesson.safeId,
                        partNumber = 1,
                        title = lesson.safeTitle,
                        titleBengali = lesson.safeTitle,
                        duration = lesson.safeDuration,
                        youtubeVideoId = if (isDirect) "" else singleSrc,
                        videoUrl = if (isDirect) singleSrc else "",
                        instructorName = lesson.safeInstructorName,
                        description = lesson.safeSummary
                    )
                )
            } else {
                emptyList()
            }
        }
    }

    var activePlaylistItemIndex by remember(lesson.safeId) { mutableIntStateOf(0) }
    var failedEpisodeIndices by remember(lesson.safeId) { mutableStateOf<Set<Int>>(emptySet()) }
    val activeEpisode = episodes.getOrNull(activePlaylistItemIndex) ?: episodes.firstOrNull()

    var currentVideoSource by remember(lesson.safeId) {
        mutableStateOf(activeEpisode?.getEffectiveVideoSource().orEmpty())
    }
    var currentVideoTitle by remember(lesson.safeId) {
        mutableStateOf(activeEpisode?.safeTitle ?: topicTitle)
    }
    var currentInstructor by remember(lesson.safeId) {
        mutableStateOf(activeEpisode?.safeInstructorName ?: lesson.safeInstructorName)
    }
    var currentVideoId by remember(lesson.safeId) {
        mutableStateOf(activeEpisode?.safeId?.ifBlank { lesson.safeId } ?: lesson.safeId)
    }

    val openTopicNotesAction: () -> Unit = {
        if (viewModel != null && topic != null) {
            val contentText = topic.contentData?.takeIf { it.isNotBlank() } ?: buildString {
                append("# $topicTitle\n\n")
                val sum = if (isBengali) topic.summaryBengali else topic.summary
                if (sum.isNotBlank()) append("## সারসংক্ষেপ\n$sum\n\n")
                if (topic.keyPoints.isNotEmpty()) {
                    append("## মূল পয়েন্টসমূহ\n")
                    topic.keyPoints.forEach { append("* $it\n") }
                }
            }
            viewModel.openContentSolution(
                title = topicTitle,
                content = contentText,
                solution = topic.solutionData,
                initialTab = 0,
                topicId = topic.id
            )
        } else {
            showNotesSheet = true
        }
    }

    val openTopicQuizAction: () -> Unit = {
        val targetId = topic?.id ?: lesson.safeTopicId
        if (viewModel != null && targetId.isNotBlank()) {
            viewModel.openTopicQuizSets(
                targetId = targetId,
                title = topicTitle,
                questionCount = topic?.questionCount ?: 0,
                isChapter = false
            )
        } else if (onStartQuiz != null && targetId.isNotBlank()) {
            onStartQuiz(AssessmentMode.PRACTICE, targetId, topicTitle)
        }
    }

    val shareVideoAction: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, currentVideoTitle)
            putExtra(
                Intent.EXTRA_TEXT,
                if (isBengali) {
                    "ExamSaathi অ্যাপে ভিডিও ক্লাস দেখুন:\n\n$currentVideoTitle"
                } else {
                    "Watch this video class on ExamSaathi:\n\n$currentVideoTitle"
                }
            )
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                if (isBengali) "ভিডিও শেয়ার করুন" else "Share Video"
            )
        )
    }

    val toggleBookmarkAction: () -> Unit = {
        if (viewModel != null) {
            viewModel.toggleBookmark(
                id = lesson.safeId,
                title = currentVideoTitle,
                subtitle = shortSubjectName,
                type = "VIDEO"
            )
            Toast.makeText(
                context,
                if (!isBookmarked) {
                    if (isBengali) "ভিডিওটি সংরক্ষণ করা হয়েছে" else "Video saved"
                } else {
                    if (isBengali) "সংরক্ষণ থেকে সরানো হয়েছে" else "Removed from saved"
                },
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun setFullscreenState(enable: Boolean) {
        isFullscreen = enable
        onFullscreenChanged?.invoke(enable)
        val act = activity ?: return
        try {
            if (enable) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                act.window?.let { window ->
                    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                    insetsController.hide(WindowInsetsCompat.Type.systemBars())
                    insetsController.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                act.window?.let { window ->
                    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                    insetsController.show(WindowInsetsCompat.Type.systemBars())
                }
            }
        } catch (_: Exception) {
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onFullscreenChanged?.invoke(false)
            onPlayerModeChanged?.invoke(false)
            try {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                activity?.window?.let { window ->
                    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                    insetsController.show(WindowInsetsCompat.Type.systemBars())
                }
            } catch (_: Exception) {
            }
        }
    }

    BackHandler {
        if (isFullscreen) {
            setFullscreenState(false)
        } else {
            onBack()
        }
    }

    fun playEpisode(index: Int, autoPlay: Boolean = true) {
        val item = episodes.getOrNull(index) ?: return
        activePlaylistItemIndex = index
        currentVideoSource = item.getEffectiveVideoSource()
        currentVideoTitle = item.safeTitle
        currentInstructor = item.safeInstructorName
        currentVideoId = item.safeId.ifBlank { "part_${item.partNumber}_${lesson.safeTopicId}" }
        shouldAutoPlayCurrent = autoPlay
        coroutineScope.launch {
            playerListState.animateScrollToItem(0)
        }
    }

    fun playNextEpisode() {
        if (activePlaylistItemIndex + 1 < episodes.size) {
            playEpisode(activePlaylistItemIndex + 1, autoPlay = true)
        }
    }

    fun handleVideoPlaybackError() {
        val updatedFailed = failedEpisodeIndices + activePlaylistItemIndex
        failedEpisodeIndices = updatedFailed
        val nextBackupIndex = episodes.indices.firstOrNull { idx ->
            idx !in updatedFailed && episodes[idx].getEffectiveVideoSource().isNotBlank()
        }
        if (nextBackupIndex != null) {
            playEpisode(nextBackupIndex, autoPlay = true)
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    if (isBengali) "ব্যাকআপ ভিডিও চালু করা হচ্ছে..." else "Switching to backup video..."
                )
            }
        }
    }

    val allVideosFailed = episodes.isEmpty() || failedEpisodeIndices.size >= episodes.size

    val currentSavedProgress = videoProgressMap[currentVideoId]
        ?: if (activePlaylistItemIndex == 0) videoProgressMap[lesson.safeId] ?: videoProgressMap[lesson.safeTopicId] else null
    val initialPositionMs = currentSavedProgress?.lastPositionMs ?: 0L

    var livePositionMs by remember(currentVideoId) {
        mutableLongStateOf(currentSavedProgress?.lastPositionMs ?: 0L)
    }
    var liveDurationMs by remember(currentVideoId) {
        mutableLongStateOf(currentSavedProgress?.durationMs ?: 0L)
    }
    var manuallyMarkedDone by remember(currentVideoId) { mutableStateOf(false) }

    val isCurrentCompleted = manuallyMarkedDone ||
        currentSavedProgress?.isCompleted == true ||
        (currentSavedProgress?.percentage ?: 0f) >= 80f

    val realPlayerProgress = remember(livePositionMs, liveDurationMs, currentSavedProgress, manuallyMarkedDone) {
        when {
            manuallyMarkedDone -> 1f
            liveDurationMs > 0L -> (livePositionMs.toFloat() / liveDurationMs.toFloat()).coerceIn(0f, 1f)
            currentSavedProgress != null && currentSavedProgress.percentage > 0f ->
                (currentSavedProgress.percentage / 100f).coerceIn(0f, 1f)
            else -> 0f
        }
    }

    val currentDurationText = remember(liveDurationMs, activePlaylistItemIndex, episodes, lesson) {
        if (liveDurationMs > 0L) {
            formatPlayerMillis(liveDurationMs)
        } else {
            extractBadgeDuration(episodes.getOrNull(activePlaylistItemIndex)?.safeDuration ?: lesson.safeDuration)
        }
    }

    val hasNextEpisode = activePlaylistItemIndex + 1 < episodes.size

    fun markCurrentVideoCompleted() {
        manuallyMarkedDone = true
        val effectiveTopicId = topic?.id ?: lesson.safeTopicId
        val dur = liveDurationMs.takeIf { it > 0L } ?: 600_000L
        viewModel?.saveVideoPlaybackProgress(
            videoId = currentVideoId,
            topicId = effectiveTopicId,
            lessonTitle = currentVideoTitle,
            videoUrl = currentVideoSource,
            positionMs = dur,
            durationMs = dur,
            playbackSpeed = 1.0f,
            isCompleted = true
        )
        if (effectiveTopicId.isNotBlank()) {
            TopicLearningStepCache.markCompleted(effectiveTopicId, 2)
        }
        coroutineScope.launch {
            snackbarHostState.showSnackbar(
                if (isBengali) "ভিডিও ক্লাস সম্পন্ন হিসেবে সংরক্ষিত হয়েছে।"
                else "Video lesson marked as completed."
            )
        }
    }

    // 1. Landscape Fullscreen Video Player
    if (isFullscreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            VideoPlayer(
                videoUrl = currentVideoSource,
                title = currentVideoTitle,
                instructorName = currentInstructor,
                autoPlay = true,
                playerHeight = 0.dp,
                isFullscreen = true,
                showTopBar = false,
                showExternalButton = false,
                showSpeedControls = true,
                initialPositionMs = initialPositionMs,
                isCloudSynced = true,
                onProgressUpdate = { posMs, durMs, speed, isComp ->
                    livePositionMs = posMs
                    if (durMs > 0L) liveDurationMs = durMs
                    val effectiveTopicId = topic?.id ?: lesson.safeTopicId
                    viewModel?.saveVideoPlaybackProgress(
                        videoId = currentVideoId,
                        topicId = effectiveTopicId,
                        lessonTitle = currentVideoTitle,
                        videoUrl = currentVideoSource,
                        positionMs = posMs,
                        durationMs = durMs,
                        playbackSpeed = speed,
                        isCompleted = isComp
                    )
                    if (isComp && hasNextEpisode) {
                        playNextEpisode()
                    }
                },
                onFullScreenClick = { setFullscreenState(false) },
                onVideoSourceChanged = { newSrc -> currentVideoSource = newSrc },
                onPlaybackError = {
                    setFullscreenState(false)
                    handleVideoPlaybackError()
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    // 2. Upgraded Single Video Player Screen
    val upNextEpisodes = remember(episodes, activePlaylistItemIndex) {
        episodes.mapIndexedNotNull { idx, ep ->
            if (idx == activePlaylistItemIndex) null else idx to ep
        }
    }

    val relatedSubjectTopics = remember(allSubjectTopics, topic?.id, lesson.safeTopicId) {
        val currentTId = topic?.id ?: lesson.safeTopicId
        allSubjectTopics
            .filter { it.id != currentTId }
            .take(5)
    }

    val elapsedFormatted = if (isBengali) formatPlayerMillis(livePositionMs).toBengaliDigits()
    else formatPlayerMillis(livePositionMs)
    val totalFormatted = if (isBengali) currentDurationText.toBengaliDigits()
    else currentDurationText

    val summaryText = remember(lesson, topic, isBengali) {
        val rawSummary = lesson.safeSummary.ifBlank {
            if (isBengali) topic?.summaryBengali.orEmpty() else topic?.summary.orEmpty()
        }
        rawSummary.ifBlank {
            if (isBengali) {
                "$topicTitle — বোর্ড পরীক্ষার জন্য সহজ ভাষায় সম্পূর্ণ ব্যাখ্যা, গুরুত্বপূর্ণ প্রশ্নোত্তর ও মূল ধারণা।"
            } else {
                "$topicTitle — Complete clear explanation, key concepts, and board exam takeaways."
            }
        }
    }

    val keyPoints = remember(lesson, topic) {
        lesson.safeKeyTakeaways.ifEmpty { topic?.keyPoints ?: emptyList() }
    }

    val cleanTagSubject = shortSubjectName.replace(" ", "_")
    val cleanTagClass = shortClassLabel.replace(" ", "_")

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            state = playerListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // A. Clean Crisp Top Bar + Edge-to-Edge Video Player Frame
            item(key = "single_video_player_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.background)
                        .testTag("single_video_player_card")
                ) {
                    // Clean Top App Bar ABOVE player (zero overlay on player)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("single_video_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                tint = colorScheme.onBackground,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Text(
                            text = topBarTitle,
                            style = AppDesign.Text.Title.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        )

                        IconButton(
                            onClick = { markCurrentVideoCompleted() },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("single_video_complete_btn")
                        ) {
                            Icon(
                                imageVector = if (isCurrentCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = if (isBengali) "ভিডিও শেষ" else "Mark Complete",
                                tint = if (isCurrentCompleted) AppDesign.Colors.CompletedGreen else colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = toggleBookmarkAction,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("single_video_top_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBengali) "সংরক্ষণ" else "Save",
                                tint = if (isBookmarked) colorScheme.primary else colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = shareVideoAction,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("single_video_top_share_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = if (isBengali) "শেয়ার" else "Share",
                                tint = colorScheme.onBackground,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    if (allVideosFailed || currentVideoSource.isBlank()) {
                        VideoFallbackCard(
                            title = if (isBengali) "এই ভিডিওটি এখন লোড করা যাচ্ছে না" else "This video could not be loaded",
                            subtitle = if (isBengali) {
                                "এই টপিকের সব ভিডিও চালানো সম্ভব হয়নি। আপনি নোটস পড়তে বা কুইজ অনুশীলন করতে পারেন।"
                            } else {
                                "Unable to load videos for this topic right now. You can read the notes or practice the quiz."
                            },
                            isBengali = isBengali,
                            onOpenNotes = openTopicNotesAction,
                            onOpenQuiz = openTopicQuizAction,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        // Official Unobstructed VideoPlayer
                        VideoPlayer(
                            videoUrl = currentVideoSource,
                            title = currentVideoTitle,
                            instructorName = currentInstructor,
                            autoPlay = shouldAutoPlayCurrent,
                            playerHeight = 232.dp,
                            isFullscreen = false,
                            edgeToEdge = true,
                            showTopBar = false,
                            showExternalButton = false,
                            showSpeedControls = true,
                            initialPositionMs = initialPositionMs,
                            isCloudSynced = true,
                            onProgressUpdate = { posMs, durMs, speed, isComp ->
                                livePositionMs = posMs
                                if (durMs > 0L) liveDurationMs = durMs
                                val effectiveTopicId = topic?.id ?: lesson.safeTopicId
                                viewModel?.saveVideoPlaybackProgress(
                                    videoId = currentVideoId,
                                    topicId = effectiveTopicId,
                                    lessonTitle = currentVideoTitle,
                                    videoUrl = currentVideoSource,
                                    positionMs = posMs,
                                    durationMs = durMs,
                                    playbackSpeed = speed,
                                    isCompleted = isComp
                                )
                                if (isComp && hasNextEpisode) {
                                    playNextEpisode()
                                }
                            },
                            onFullScreenClick = { setFullscreenState(true) },
                            onVideoSourceChanged = { newSrc -> currentVideoSource = newSrc },
                            onPlaybackError = { handleVideoPlaybackError() },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Sleek Integrated Dark Control Strip beneath Player
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PlayerFrameDark)
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { realPlayerProgress },
                                color = Color(0xFFEF4444),
                                trackColor = Color.White.copy(alpha = 0.24f),
                                strokeCap = StrokeCap.Round,
                                gapSize = 0.dp,
                                drawStopIndicator = {},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.5.dp)
                                    .clip(CircleShape)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$elapsedFormatted / $totalFormatted",
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                                    color = Color.White.copy(alpha = 0.92f)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "HD",
                                        style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .clickable { setFullscreenState(true) }
                                            .testTag("single_video_fullscreen_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Fullscreen,
                                            contentDescription = if (isBengali) "ফুলস্ক্রিন" else "Fullscreen",
                                            tint = Color.White,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // B. Title + Hashtags + Instructor Channel Row + Horizontally Scrollable Pill Action Chips
            item(key = "single_video_meta_and_actions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    // Title & Hashtags
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = currentVideoTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                lineHeight = 25.sp
                            ),
                            color = colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        val metaAnnotated = buildAnnotatedString {
                            withStyle(SpanStyle(color = colorScheme.onSurfaceVariant)) {
                                append("$totalFormatted • $shortSubjectName • ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA),
                                    fontWeight = FontWeight.Medium
                                )
                            ) {
                                append("#$cleanTagSubject #$cleanTagClass #ExamSaathi")
                            }
                        }
                        Text(
                            text = metaAnnotated,
                            style = AppDesign.Text.Caption.copy(fontSize = 12.sp, lineHeight = 17.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Instructor / Channel Row + Gradient Follow Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDark) colorScheme.primary.copy(alpha = 0.22f) else Color(0xFFEEF2FF)
                                )
                                .border(
                                    1.dp,
                                    colorScheme.primary.copy(alpha = 0.25f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val channelName = remember(currentInstructor, isBengali) {
                                    if (currentInstructor.contains("ExamSaathi", ignoreCase = true) || currentInstructor.isBlank()) {
                                        if (isBengali) "ExamSaathi ক্লাসরুম" else "ExamSaathi Classroom"
                                    } else {
                                        "$currentInstructor • ExamSaathi"
                                    }
                                }
                                Text(
                                    text = channelName,
                                    style = AppDesign.Text.BodyBold.copy(fontSize = 15.sp),
                                    color = colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            Text(
                                text = "$shortSubjectName • $shortClassLabel",
                                style = AppDesign.Text.Caption.copy(fontSize = 12.sp),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val followBrush = remember {
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4338CA), Color(0xFF6D28D9))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .then(
                                    if (isFollowing) {
                                        Modifier
                                            .background(colorScheme.primaryContainer)
                                            .border(1.dp, colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                                    } else {
                                        Modifier.background(followBrush)
                                    }
                                )
                                .clickable {
                                    isFollowing = !isFollowing
                                    Toast.makeText(
                                        context,
                                        if (isFollowing) {
                                            if (isBengali) "ExamSaathi ক্লাসরুম ফলো করা হয়েছে" else "Following ExamSaathi Classroom"
                                        } else {
                                            if (isBengali) "ফলো বাতিল করা হয়েছে" else "Unfollowed"
                                        },
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("single_video_follow_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = if (isFollowing) colorScheme.primary else Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isFollowing) {
                                        if (isBengali) "ফলো করা হয়েছে" else "Following"
                                    } else {
                                        if (isBengali) "ফলো করুন" else "Follow"
                                    },
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 12.5.sp),
                                    color = if (isFollowing) colorScheme.primary else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Horizontally Scrollable Action Pill Chips Row (matches mockup)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val chipBg = if (isDark) colorScheme.surfaceContainerHigh else Color.White
                        val chipBorder = colorScheme.outlineVariant.copy(alpha = 0.7f)

                        // Combined Like / Dislike Pill
                        Surface(
                            shape = CircleShape,
                            color = chipBg,
                            border = BorderStroke(1.dp, chipBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(36.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clickable {
                                            isLiked = !isLiked
                                            if (isLiked) isDisliked = false
                                        }
                                        .padding(start = 12.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                                        .testTag("single_video_like_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                        contentDescription = if (isBengali) "পছন্দ" else "Like",
                                        tint = if (isLiked) colorScheme.primary else colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isBengali) "পছন্দ" else "Like",
                                        style = AppDesign.Text.CaptionBold.copy(fontSize = 12.5.sp),
                                        color = if (isLiked) colorScheme.primary else colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }

                                VerticalDivider(
                                    modifier = Modifier.height(18.dp),
                                    thickness = 1.dp,
                                    color = chipBorder
                                )

                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            isDisliked = !isDisliked
                                            if (isDisliked) isLiked = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDisliked) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                                        contentDescription = if (isBengali) "অপছন্দ" else "Dislike",
                                        tint = if (isDisliked) colorScheme.primary else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Lecture Notes Pill
                        PlayerActionPillChip(
                            icon = Icons.Outlined.Description,
                            label = if (isBengali) "লেকচার নোটস" else "Notes",
                            selected = showNotesSheet,
                            onClick = openTopicNotesAction,
                            modifier = Modifier.testTag("single_video_notes_btn")
                        )

                        // Quiz Pill
                        PlayerActionPillChip(
                            icon = Icons.Outlined.EditNote,
                            label = if (isBengali) "কুইজ" else "Quiz",
                            selected = false,
                            onClick = openTopicQuizAction,
                            modifier = Modifier.testTag("single_video_quiz_btn")
                        )

                        // AI Doubt Pill
                        if (onOpenDoubtSolver != null) {
                            PlayerActionPillChip(
                                icon = Icons.Filled.AutoAwesome,
                                label = if (isBengali) "AI ডাউট" else "AI Doubt",
                                selected = false,
                                onClick = onOpenDoubtSolver,
                                modifier = Modifier.testTag("single_video_ai_doubt_btn")
                            )
                        }

                        // Share Pill
                        PlayerActionPillChip(
                            icon = Icons.Outlined.Share,
                            label = if (isBengali) "শেয়ার" else "Share",
                            selected = false,
                            onClick = shareVideoAction,
                            modifier = Modifier.testTag("single_video_share_btn")
                        )

                        // Save / Bookmark Pill
                        PlayerActionPillChip(
                            icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            label = if (isBookmarked) {
                                if (isBengali) "সেভড" else "Saved"
                            } else {
                                if (isBengali) "সেভ" else "Save"
                            },
                            selected = isBookmarked,
                            onClick = toggleBookmarkAction,
                            modifier = Modifier.testTag("single_video_save_btn")
                        )
                    }
                }
            }

            // C. Expandable Description + Chapters / Key Points Card
            item(key = "single_video_description_chapters") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) colorScheme.surfaceContainerLow else Color(0xFFF3F4F9),
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDescriptionExpanded = !isDescriptionExpanded },
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = summaryText,
                                style = AppDesign.Text.Body.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
                                color = colorScheme.onSurface,
                                maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isDescriptionExpanded) {
                                    if (isBengali) "সংক্ষিপ্ত করুন" else "Show less"
                                } else {
                                    if (isBengali) "আরও দেখুন" else "Read more"
                                },
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 12.sp),
                                color = colorScheme.primary
                            )
                        }

                        if (episodes.size > 1 || keyPoints.isNotEmpty()) {
                            HorizontalDivider(
                                thickness = 0.8.dp,
                                color = colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            Text(
                                text = if (episodes.size > 1) {
                                    if (isBengali) "অধ্যায় সূচী (Chapters)" else "Chapters"
                                } else {
                                    if (isBengali) "মূল আলোচ্য বিষয় (Key Points)" else "Key Takeaways"
                                },
                                style = AppDesign.Text.CaptionBold.copy(fontSize = 12.5.sp),
                                color = colorScheme.onSurfaceVariant
                            )

                            if (episodes.size > 1) {
                                episodes.forEachIndexed { idx, ep ->
                                    val isCurrentEp = idx == activePlaylistItemIndex
                                    val badgeDur = extractBadgeDuration(ep.safeDuration).let {
                                        if (isBengali) it.toBengaliDigits() else it
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { playEpisode(idx, autoPlay = true) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isCurrentEp) colorScheme.primary else colorScheme.surfaceVariant
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (isCurrentEp) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                                Text(
                                                    text = badgeDur,
                                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                                    color = if (isCurrentEp) Color.White else colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        Text(
                                            text = ep.safeTitle,
                                            style = AppDesign.Text.Body.copy(
                                                fontSize = 13.sp,
                                                fontWeight = if (isCurrentEp) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isCurrentEp) colorScheme.primary else colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            } else {
                                keyPoints.take(4).forEachIndexed { idx, point ->
                                    val numLabel = String.format(Locale.US, "%02d", idx + 1).let {
                                        if (isBengali) it.toBengaliDigits() else it
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (idx == 0) colorScheme.primary else colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = numLabel,
                                                style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                                color = if (idx == 0) Color.White else colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = point,
                                            style = AppDesign.Text.Body.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                            color = colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // D. 'পরবর্তী লেকচার (Up Next)' Section (Remaining Episodes + Related Subject Videos)
            if (upNextEpisodes.isNotEmpty() || relatedSubjectTopics.isNotEmpty()) {
                item(key = "up_next_heading") {
                    Text(
                        text = if (isBengali) "পরবর্তী লেকচার (Up Next)" else "Up Next",
                        style = AppDesign.Text.Title.copy(
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // Remaining episodes in this lesson
                itemsIndexed(
                    items = upNextEpisodes,
                    key = { _, pair -> "up_next_ep_${pair.first}_${pair.second.safeId}" }
                ) { _, (epIndex, epItem) ->
                    val badgeDur = extractBadgeDuration(epItem.safeDuration)
                    val displayDur = if (isBengali) badgeDur.toBengaliDigits() else badgeDur
                    val epId = epItem.safeId.ifBlank { "part_${epItem.partNumber}_${lesson.safeTopicId}" }
                    val epProg = videoProgressMap[epId]
                    val epDone = epProg?.isCompleted == true || (epProg?.percentage ?: 0f) >= 80f

                    UpNextVideoRow(
                        videoSource = epItem.getEffectiveVideoSource(),
                        subjectId = lesson.safeSubjectId,
                        title = epItem.safeTitle,
                        subtitle = "$shortClassLabel • $shortSubjectName",
                        durationText = displayDur,
                        isCompleted = epDone,
                        isBengali = isBengali,
                        onClick = { playEpisode(epIndex, autoPlay = true) },
                        modifier = Modifier.testTag("up_next_episode_$epIndex")
                    )
                }

                // Related video classes from the same subject
                if (viewModel != null && relatedSubjectTopics.isNotEmpty()) {
                    itemsIndexed(
                        items = relatedSubjectTopics,
                        key = { _, relTopic -> "up_next_topic_${relTopic.id}" }
                    ) { _, relTopic ->
                        val relLesson = remember(relTopic.id, relTopic.videoUrl, relTopic.playlistJson) {
                            VideoLessonProvider.getVideoForTopic(
                                topicId = relTopic.id,
                                topicTitle = relTopic.title,
                                subjectId = relTopic.subjectId,
                                topicVideoUrl = relTopic.videoUrl,
                                topicPlaylistJson = relTopic.playlistJson
                            )
                        }
                        val relTitle = if (isBengali) relTopic.titleBengali else relTopic.titleEnglish
                        val relDur = extractBadgeDuration(
                            relLesson.safePlaylist.firstOrNull()?.safeDuration ?: relLesson.safeDuration
                        ).let { if (isBengali) it.toBengaliDigits() else it }
                        val relProg = videoProgressMap[relLesson.safeId] ?: videoProgressMap[relTopic.id]
                        val relDone = relProg?.isCompleted == true || (relProg?.percentage ?: 0f) >= 80f

                        UpNextVideoRow(
                            videoSource = relLesson.getEffectiveVideoSource(),
                            subjectId = relTopic.subjectId,
                            title = relTitle,
                            subtitle = "$shortClassLabel • $shortSubjectName",
                            durationText = relDur,
                            isCompleted = relDone,
                            isBengali = isBengali,
                            onClick = { viewModel.openVideoLessonForEntity(relLesson, relTopic) },
                            modifier = Modifier.testTag("up_next_related_${relTopic.id}")
                        )
                    }
                }
            }

            // E. Bottom Ask Doubt / Quick Study Help Card
            if (onOpenDoubtSolver != null) {
                item(key = "single_video_ask_doubt_card") {
                    Surface(
                        onClick = onOpenDoubtSolver,
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDark) colorScheme.surfaceContainerLow else Color(0xFFF3F4F9),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("single_video_bottom_doubt_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isBengali) "এই ক্লাস নিয়ে কোনো প্রশ্ন আছে?" else "Have a question about this class?",
                                style = AppDesign.Text.BodyBold.copy(fontSize = 14.sp),
                                color = colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (isBengali) "ExamSaathi AI-কে সরাসরি জিজ্ঞাসা করুন এবং তাৎক্ষণিক ব্যাখ্যা পান..."
                                    else "Ask ExamSaathi AI directly for instant step-by-step help...",
                                    style = AppDesign.Text.Caption.copy(fontSize = 12.5.sp),
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotesSheet) {
        VideoSmartNotesSheet(
            lesson = lesson,
            topic = topic,
            topicTitle = topicTitle,
            isBengali = isBengali,
            onStartQuiz = onStartQuiz,
            onDismiss = { showNotesSheet = false }
        )
    }
}

@Composable
private fun PlayerActionPillChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = when {
            selected -> colorScheme.primaryContainer
            isDark -> colorScheme.surfaceContainerHigh
            else -> Color.White
        },
        border = BorderStroke(
            1.dp,
            if (selected) colorScheme.primary.copy(alpha = 0.5f)
            else colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = modifier.height(36.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) colorScheme.primary else colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = AppDesign.Text.CaptionBold.copy(fontSize = 12.5.sp),
                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun UpNextVideoRow(
    videoSource: String,
    subjectId: String,
    title: String,
    subtitle: String,
    durationText: String,
    isCompleted: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VideoRichThumbnail(
            videoSource = videoSource,
            subjectId = subjectId,
            title = title,
            durationText = durationText,
            width = 124.dp,
            height = 74.dp,
            cornerRadius = 11.dp,
            durationAlignment = Alignment.BottomEnd,
            showPlayIcon = false
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = AppDesign.Text.BodyBold.copy(
                    fontSize = 14.5.sp,
                    lineHeight = 19.sp
                ),
                color = colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = AppDesign.Text.Caption.copy(fontSize = 12.sp),
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (isCompleted) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = AppDesign.Colors.CompletedGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isBengali) "দেখা হয়েছে" else "Watched",
                        style = AppDesign.Text.CaptionBold.copy(fontSize = 11.5.sp),
                        color = AppDesign.Colors.CompletedGreen
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoFallbackCard(
    title: String,
    subtitle: String,
    isBengali: Boolean,
    onOpenNotes: () -> Unit,
    onOpenQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        contentPadding = PaddingValues(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_fallback_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = AppDesign.Text.Title,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = AppDesign.Text.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            AppPrimaryButton(
                text = if (isBengali) "টপিক নোটস পড়ুন" else "Read Topic Notes",
                onClick = onOpenNotes,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_fallback_notes_btn")
            )
            AppSecondaryButton(
                text = if (isBengali) "কুইজ অনুশীলন করুন" else "Practice Quiz",
                onClick = onOpenQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_fallback_quiz_btn")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoSmartNotesSheet(
    lesson: VideoLesson,
    topic: TopicItem?,
    topicTitle: String,
    isBengali: Boolean,
    onStartQuiz: ((mode: AssessmentMode, targetId: String, title: String) -> Unit)?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isBengali) "স্মার্ট নোটস ও সারসংক্ষেপ" else "Smart Notes & Summary",
                style = AppDesign.Text.Title,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = lesson.safeSummary,
                style = AppDesign.Text.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val takeaways = lesson.safeKeyTakeaways.ifEmpty { topic?.keyPoints ?: emptyList() }
            if (takeaways.isNotEmpty()) {
                takeaways.forEach { point ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = point,
                            style = AppDesign.Text.Body,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            if (onStartQuiz != null) {
                Spacer(modifier = Modifier.height(4.dp))
                AppPrimaryButton(
                    text = if (isBengali) "টপিক কুইজ শুরু করো" else "Start Topic Quiz",
                    leadingIcon = Icons.Filled.PlayArrow,
                    onClick = {
                        onDismiss()
                        val targetId = topic?.id ?: lesson.safeTopicId
                        onStartQuiz(AssessmentMode.PRACTICE, targetId, topicTitle)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun VideoLessonEpisodeCard(
    title: String,
    badgeDuration: String,
    subtitleText: String,
    isCompleted: Boolean,
    isActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardState = when {
        isActive -> AppItemState.CURRENT
        else -> AppItemState.DEFAULT
    }

    AppCard(
        state = cardState,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            VideoBookThumbnail(
                durationText = badgeDuration,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = AppDesign.Text.BodyBold.copy(
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    ),
                    color = when {
                        isActive -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = subtitleText,
                        style = AppDesign.Text.Caption.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "দেখা হয়েছে",
                            tint = AppDesign.Colors.CompletedGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun VideoBookThumbnail(
    durationText: String,
    width: Dp = 96.dp,
    height: Dp = 84.dp,
    badgeAlignment: Alignment = Alignment.BottomStart,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(12.dp))
            .background(ThumbnailNavy),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(width = width * 0.66f, height = height * 0.56f)
                .padding(bottom = 2.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val strokePx = 1.7.dp.toPx()
            val thinStrokePx = 1.2.dp.toPx()
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val thinStroke = Stroke(width = thinStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

            val outerBook = Path().apply {
                moveTo(w * 0.05f, h * 0.22f)
                lineTo(w * 0.05f, h * 0.88f)
                quadraticTo(w * 0.28f, h * 0.78f, cx, h * 0.90f)
                quadraticTo(w * 0.72f, h * 0.78f, w * 0.95f, h * 0.88f)
                lineTo(w * 0.95f, h * 0.22f)
            }
            drawPath(outerBook, color = Color.White.copy(alpha = 0.85f), style = thinStroke)

            val openPages = Path().apply {
                moveTo(cx, h * 0.22f)
                quadraticTo(w * 0.30f, h * 0.08f, w * 0.11f, h * 0.15f)
                lineTo(w * 0.11f, h * 0.77f)
                quadraticTo(w * 0.30f, h * 0.70f, cx, h * 0.83f)
                quadraticTo(w * 0.70f, h * 0.70f, w * 0.89f, h * 0.77f)
                lineTo(w * 0.89f, h * 0.15f)
                quadraticTo(w * 0.70f, h * 0.08f, cx, h * 0.22f)
            }
            drawPath(openPages, color = Color.White, style = stroke)

            drawLine(
                color = Color.White.copy(alpha = 0.75f),
                start = Offset(cx, h * 0.22f),
                end = Offset(cx, h * 0.83f),
                strokeWidth = thinStrokePx
            )

            val circleCenter = Offset(cx, h * 0.50f)
            val radius = h * 0.26f
            drawCircle(
                color = ThumbnailNavy,
                radius = radius,
                center = circleCenter
            )
            drawCircle(
                color = Color.White,
                radius = radius,
                center = circleCenter,
                style = stroke
            )

            val triR = radius * 0.48f
            val playTriangle = Path().apply {
                moveTo(circleCenter.x - triR * 0.55f, circleCenter.y - triR * 0.88f)
                lineTo(circleCenter.x + triR * 0.95f, circleCenter.y)
                lineTo(circleCenter.x - triR * 0.55f, circleCenter.y + triR * 0.88f)
                close()
            }
            drawPath(playTriangle, color = Color.White)
        }

        if (durationText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(badgeAlignment)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xA6111827))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = durationText,
                    style = AppDesign.Text.CaptionBold.copy(
                        fontSize = 11.sp,
                        lineHeight = 13.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}
