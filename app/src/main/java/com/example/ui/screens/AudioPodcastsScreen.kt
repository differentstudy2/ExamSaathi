package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.components.PodcastMiniPlayer
import com.example.ui.components.cleanPodcastSubject
import com.example.ui.components.cleanPodcastTitle
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppPrimaryButton
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ScrollAwareHeaderVisibility
import com.example.ui.theme.rememberScrollAwareHeaderState
import com.example.util.AudioPodcastManager

data class AudioPodcast(
    val title: String,
    val subject: String,
    val duration: String,
    val narrator: String,
    val className: String = "Class 10",
    val audioUrl: String = "",
    val boardId: String = "WBBSE"
)

private fun isVerifiedRealAudioUrl(url: String?): Boolean {
    val trimmed = url?.trim().orEmpty()
    if (trimmed.isBlank()) return false
    val lower = trimmed.lowercase()
    if (!lower.startsWith("https://")) return false
    // Reject placeholder/sample audio domains
    if (lower.contains("soundhelix.com") || lower.contains("example.com")) return false
    return true
}

/**
 * Audio Podcasts screen:
 * - Never loads loose sample `podcasts.json` entries or hardcoded SoundHelix fallback URLs.
 * - Plays only real verified podcasts (e.g. published via Firestore or real question audio URLs) with zero locks.
 * - Shows a clean Bengali empty state when no verified podcasts exist for the selected class.
 */
@Composable
fun AudioPodcastsScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    onOpenDrawer: (() -> Unit)? = null,
    classId: String = "class_10_wbbse",
    unlockedPodcasts: Set<String> = emptySet(),
    onUnlockPodcast: (title: String) -> Unit = {},
    viewModel: com.example.ui.viewmodel.DeshExamViewModel? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val headerState = rememberScrollAwareHeaderState()

    val initialClassFilter = remember(classId) {
        when {
            classId.contains("class_5") -> "Class 5"
            classId.contains("class_6") -> "Class 6"
            classId.contains("class_7") -> "Class 7"
            classId.contains("class_8") -> "Class 8"
            classId.contains("class_9") -> "Class 9"
            else -> "Class 10"
        }
    }
    val initialBoardFilter = "WBBSE"

    val customPodcastsList by if (viewModel != null) {
        viewModel.customPodcasts.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf(emptyList()) }
    }

    LaunchedEffect(initialClassFilter, initialBoardFilter, viewModel) {
        viewModel?.fetchCustomPodcasts(initialClassFilter, initialBoardFilter)
    }

    val verifiedCustomPodcasts = remember(customPodcastsList, initialClassFilter, initialBoardFilter) {
        customPodcastsList
            .filter { p ->
                val matchesClass = p.className.isBlank() ||
                    p.className == "ALL" ||
                    p.className.equals(initialClassFilter, ignoreCase = true) ||
                    p.className.replace(" ", "").equals(initialClassFilter.replace(" ", ""), ignoreCase = true)
                val matchesBoard = p.boardId.isBlank() ||
                    p.boardId == "ALL" ||
                    p.boardId.equals(initialBoardFilter, ignoreCase = true)
                matchesClass && matchesBoard && isVerifiedRealAudioUrl(p.audioUrl)
            }
            .map { p ->
                AudioPodcast(
                    title = p.title,
                    subject = p.subject,
                    duration = p.duration.ifBlank { "৫ মিনিট" },
                    narrator = p.narrator.ifBlank { "বিষয়ভিত্তিক শিক্ষক" },
                    className = p.className,
                    audioUrl = p.audioUrl,
                    boardId = "WBBSE"
                )
            }
    }

    var questionPodcasts by remember { mutableStateOf<List<AudioPodcast>>(emptyList()) }
    LaunchedEffect(initialClassFilter) {
        try {
            val db = com.example.data.local.DeshExamDatabase.getDatabase(context, this)
            val dao = db.deshExamDao()
            val classIdPattern = when (initialClassFilter) {
                "Class 5" -> "class_5"
                "Class 6" -> "class_6"
                "Class 7" -> "class_7"
                "Class 8" -> "class_8"
                "Class 9" -> "class_9"
                else -> "class_10"
            }

            val dbQuestions = dao.getAllQuestions()
            val filteredQs = dbQuestions.filter { q ->
                q.classId.contains(classIdPattern) && isVerifiedRealAudioUrl(q.podcastUrl)
            }

            val subjects = dao.getAllSubjectsOnce()
            val subjectIdToName = subjects.associate { it.id to it.name }

            questionPodcasts = filteredQs.map { q ->
                val subName = subjectIdToName[q.subjectId] ?: q.subjectId
                AudioPodcast(
                    title = q.podcastTitle.ifBlank { q.question },
                    subject = subName,
                    duration = "৩ মিনিট",
                    narrator = if (isBengali) "বিষয়ভিত্তিক শিক্ষক" else "Subject Teacher",
                    className = initialClassFilter,
                    audioUrl = q.podcastUrl,
                    boardId = initialBoardFilter
                )
            }
        } catch (_: Exception) {
            questionPodcasts = emptyList()
        }
    }

    val combinedPodcasts = remember(questionPodcasts, verifiedCustomPodcasts) {
        (verifiedCustomPodcasts + questionPodcasts).map { p ->
            val cleanedSub = p.subject.replace(Regex("\\s*\\([A-Za-z\\s&]+\\)\\s*"), "").trim()
            if (cleanedSub != p.subject) p.copy(subject = cleanedSub) else p
        }
    }

    val subjectOptions = remember(combinedPodcasts) {
        listOf("ALL") + combinedPodcasts.map { it.subject }.distinct()
    }
    var selectedSubjectFilter by remember(initialClassFilter) { mutableStateOf("ALL") }

    val filteredPodcasts = remember(combinedPodcasts, selectedSubjectFilter) {
        if (selectedSubjectFilter == "ALL") combinedPodcasts
        else combinedPodcasts.filter { it.subject == selectedSubjectFilter }
    }

    val currentlyPlaying = AudioPodcastManager.currentlyPlaying
    val isPlaying = AudioPodcastManager.isPlaying

    val playPodcastInService = remember {
        { podcast: AudioPodcast ->
            val intent = Intent(context, com.example.notification.AudioPodcastService::class.java).apply {
                action = com.example.notification.AudioPodcastService.ACTION_PLAY
                putExtra(com.example.notification.AudioPodcastService.EXTRA_TITLE, podcast.title)
                putExtra(com.example.notification.AudioPodcastService.EXTRA_SUBJECT, podcast.subject)
                putExtra(com.example.notification.AudioPodcastService.EXTRA_NARRATOR, podcast.narrator)
                putExtra(com.example.notification.AudioPodcastService.EXTRA_DURATION, podcast.duration)
                putExtra(com.example.notification.AudioPodcastService.EXTRA_CLASS, podcast.className)
                putExtra(com.example.notification.AudioPodcastService.EXTRA_URL, podcast.audioUrl)
                putExtra(com.example.notification.AudioPodcastService.EXTRA_BOARD_ID, podcast.boardId)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    val currentTrackIndex = remember(filteredPodcasts, currentlyPlaying) {
        if (currentlyPlaying == null) -1
        else filteredPodcasts.indexOfFirst { it.title == currentlyPlaying.title }
    }

    val classLabelBn = when (initialClassFilter) {
        "Class 5" -> "৫ম শ্রেণি"
        "Class 6" -> "৬ষ্ঠ শ্রেণি"
        "Class 7" -> "৭ম শ্রেণি"
        "Class 8" -> "৮ম শ্রেণি"
        "Class 9" -> "৯ম শ্রেণি"
        else -> "১০ম শ্রেণি"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScrollAwareHeaderVisibility(
                visible = headerState.isVisible,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = AppDesign.Elevation.None,
                    shadowElevation = AppDesign.Elevation.None,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audio_podcasts_header")
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onOpenDrawer?.invoke() ?: onBack() },
                                modifier = Modifier
                                    .size(AppDesign.Spacing.MinTouchTarget)
                                    .testTag("header_menu_btn")
                            ) {
                                Icon(
                                    imageVector = if (onOpenDrawer != null) Icons.Filled.Menu else Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (onOpenDrawer != null) {
                                        if (isBengali) "মেনু খুলুন" else "Open menu"
                                    } else {
                                        if (isBengali) "পেছনে যান" else "Back"
                                    },
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(AppDesign.IconSize.Medium)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBengali) "অডিও পডকাস্ট" else "Audio Podcasts",
                                    style = AppDesign.Text.Title,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isBengali) "$classLabelBn • রিভিশন অডিও" else "$initialClassFilter • Revision Audio",
                                    style = AppDesign.Text.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            if (filteredPodcasts.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (isBengali) "${filteredPodcasts.size.toBengaliDigits()}টি" else "${filteredPodcasts.size}",
                                        style = AppDesign.Text.CaptionBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(headerState.nestedScrollConnection)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = AppDesign.Spacing.ScreenHorizontal,
                    end = AppDesign.Spacing.ScreenHorizontal,
                    top = AppDesign.Spacing.ItemGap,
                    bottom = if (currentlyPlaying != null) 96.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(AppDesign.Spacing.ItemGap)
            ) {
                if (filteredPodcasts.isEmpty()) {
                    item {
                        AppCard(
                            contentPadding = PaddingValues(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("podcasts_empty_state")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_tool_podcast),
                                    contentDescription = if (isBengali) "অডিও পডকাস্ট" else "Audio Podcasts",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                )
                                Text(
                                    text = if (isBengali) {
                                        "এই শ্রেণির অডিও পডকাস্ট এখনো যোগ হয়নি"
                                    } else {
                                        "No audio podcasts available yet"
                                    },
                                    style = AppDesign.Text.Title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBengali) {
                                        "$classLabelBn-এর পাঠ্যক্রমভিত্তিক অডিও লেসন প্রস্তুত হলে এখানে যুক্ত করা হবে। ততক্ষণ পাঠ্যবইয়ের নোট, ভিডিও ও কুইজ থেকে অনুশীলন করুন।"
                                    } else {
                                        "Verified syllabus audio lessons for $initialClassFilter will appear here once published."
                                    },
                                    style = AppDesign.Text.Body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                AppPrimaryButton(
                                    text = if (isBengali) "পড়াশোনায় ফিরে যান" else "Back to Study",
                                    onClick = onBack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("podcasts_empty_back_btn")
                                )
                            }
                        }
                    }
                } else {
                    if (subjectOptions.size > 2) {
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(subjectOptions) { sub ->
                                    val labelText = if (sub == "ALL") {
                                        if (isBengali) "সব বিষয়" else "All Subjects"
                                    } else sub
                                    FilterChip(
                                        selected = selectedSubjectFilter == sub,
                                        onClick = { selectedSubjectFilter = sub },
                                        label = {
                                            Text(text = labelText, style = AppDesign.Text.CaptionBold)
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    items(filteredPodcasts) { podcast ->
                        val isSelected = currentlyPlaying?.title == podcast.title
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = AppDesign.Spacing.MinTouchTarget)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (isSelected) {
                                        AudioPodcastManager.togglePlayPause(context)
                                    } else {
                                        playPodcastInService(podcast)
                                    }
                                }
                                .testTag("podcast_item_${podcast.subject}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected && isPlaying) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected && AudioPodcastManager.isBuffering) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = if (isPlaying) Color.White else MaterialTheme.colorScheme.primary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isSelected && isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = if (isSelected && isPlaying) {
                                                if (isBengali) "বিরতি" else "Pause"
                                            } else {
                                                if (isBengali) "চালান" else "Play"
                                            },
                                            tint = if (isSelected && isPlaying) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cleanPodcastSubject(podcast.subject),
                                            style = AppDesign.Text.CaptionBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "• ${if (isBengali) podcast.duration.toBengaliDigits() else podcast.duration}",
                                            style = AppDesign.Text.Caption,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isSelected && isPlaying) {
                                            Text(
                                                text = if (isBengali) "• চলছে" else "• Playing",
                                                style = AppDesign.Text.CaptionBold,
                                                color = CorrectGreen
                                            )
                                        }
                                    }
                                    Text(
                                        text = cleanPodcastTitle(podcast.title),
                                        style = AppDesign.Text.BodyBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = podcast.narrator,
                                        style = AppDesign.Text.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Persistent Mini-Player when an audio track is playing
            PodcastMiniPlayer(
                podcast = currentlyPlaying,
                isPlaying = isPlaying,
                progress = AudioPodcastManager.currentProgress,
                currentPositionMs = AudioPodcastManager.currentPositionMs,
                durationMs = AudioPodcastManager.durationMs,
                playbackSpeed = AudioPodcastManager.playbackSpeed,
                isBengali = isBengali,
                hasPreviousTrack = currentTrackIndex > 0,
                hasNextTrack = currentTrackIndex in 0 until (filteredPodcasts.size - 1),
                onPlayPause = { AudioPodcastManager.togglePlayPause(context) },
                onRewind10 = { AudioPodcastManager.seekRelative(-10000L) },
                onForward10 = { AudioPodcastManager.seekRelative(10000L) },
                onPreviousTrack = {
                    if (currentTrackIndex > 0) playPodcastInService(filteredPodcasts[currentTrackIndex - 1])
                },
                onNextTrack = {
                    if (currentTrackIndex in 0 until (filteredPodcasts.size - 1)) {
                        playPodcastInService(filteredPodcasts[currentTrackIndex + 1])
                    }
                },
                onSeek = { fraction ->
                    val targetMs = (fraction * AudioPodcastManager.durationMs).toLong()
                    AudioPodcastManager.seekTo(targetMs)
                },
                onSpeedChange = { speed -> AudioPodcastManager.setSpeed(speed) },
                onClose = { AudioPodcastManager.stop() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 680.dp)
                    .padding(bottom = 2.dp)
            )
        }
    }
}
