package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TopicEntity
import com.example.data.model.AcademicClassProvider
import com.example.data.model.VideoLesson
import com.example.data.model.VideoLessonProvider
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.viewmodel.DeshExamViewModel
import com.google.gson.Gson
import java.util.Locale

private enum class VideoHubFilter { ALL, IN_PROGRESS, COMPLETED, SAVED }

@DrawableRes
internal fun subjectFallbackThumbnailRes(subjectId: String, title: String = ""): Int {
    val key = "$subjectId $title".lowercase(Locale.US)
    return when {
        key.contains("geo") || key.contains("ভূগোল") || key.contains("ভুগোল") -> R.drawable.img_subject_geography
        key.contains("life") || key.contains("bio") || key.contains("জীবন") || key.contains("পরিবেশ") -> R.drawable.img_subject_biology
        key.contains("phys") || key.contains("chem") || key.contains("ভৌত") || key.contains("বিজ্ঞান") -> R.drawable.img_subject_physics
        key.contains("math") || key.contains("গণিত") -> R.drawable.img_subject_math
        key.contains("hist") || key.contains("ইতিহাস") -> R.drawable.img_subject_history
        key.contains("gram") || key.contains("ব্যাকরণ") -> R.drawable.img_subject_grammar
        key.contains("eng") || key.contains("ইংরেজি") -> R.drawable.img_subject_english
        key.contains("beng") || key.contains("bangla") || key.contains("বাংলা") -> R.drawable.img_subject_bengali
        else -> R.drawable.img_subject_books
    }
}

private fun subjectChipIconAndTint(subjectId: String, name: String): Pair<ImageVector, Color> {
    val key = "$subjectId $name".lowercase(Locale.US)
    return when {
        key.contains("geo") || key.contains("ভূগোল") -> Icons.Filled.Public to Color(0xFF0284C7)
        key.contains("life") || key.contains("bio") || key.contains("জীবন") -> Icons.Filled.Spa to Color(0xFF16A34A)
        key.contains("phys") || key.contains("chem") || key.contains("ভৌত") || key.contains("বিজ্ঞান") -> Icons.Filled.Science to Color(0xFF0D9488)
        key.contains("math") || key.contains("গণিত") -> Icons.Filled.Calculate to Color(0xFF7C3AED)
        key.contains("hist") || key.contains("ইতিহাস") -> Icons.Filled.AccountBalance to Color(0xFFD97706)
        key.contains("gram") || key.contains("ব্যাকরণ") -> Icons.Filled.EditNote to Color(0xFF9333EA)
        key.contains("eng") || key.contains("ইংরেজি") -> Icons.Filled.Translate to Color(0xFF2563EB)
        else -> Icons.AutoMirrored.Filled.MenuBook to Color(0xFF4F46E5)
    }
}

internal fun resolveYoutubeThumbnailUrl(videoSource: String): String? {
    val trimmed = videoSource.trim()
    if (trimmed.isBlank() || VideoLesson.isDirectMediaUrl(trimmed)) return null
    val ytId = VideoLesson.extractYoutubeId(trimmed)
    if (ytId.length < 6 || ytId.contains(" ") || ytId.contains("/")) return null
    return "https://img.youtube.com/vi/$ytId/hqdefault.jpg"
}

@Composable
internal fun VideoRichThumbnail(
    videoSource: String,
    subjectId: String,
    title: String,
    durationText: String,
    topTagText: String? = null,
    width: Dp = 122.dp,
    height: Dp = 90.dp,
    cornerRadius: Dp = 13.dp,
    durationAlignment: Alignment = Alignment.BottomStart,
    showPlayIcon: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ytThumbUrl = remember(videoSource) { resolveYoutubeThumbnailUrl(videoSource) }
    val fallbackRes = remember(subjectId, title) { subjectFallbackThumbnailRes(subjectId, title) }

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color(0xFF1E224A)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (ytThumbUrl != null) {
            AsyncImage(
                model = ytThumbUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle gradient scrim for crisp badge contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.08f),
                            Color.Black.copy(alpha = 0.42f)
                        )
                    )
                )
        )

        // Centered translucent circular Play button
        if (showPlayIcon) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.54f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Optional Top-Right Tag (HD / Instructor name)
        if (!topTagText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.64f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = topTagText,
                    style = AppDesign.Text.CaptionBold.copy(
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Duration Pill
        if (durationText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(durationAlignment)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xB80F172A))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = durationText,
                    style = AppDesign.Text.CaptionBold.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun VideoHubScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val selectedSubjectId by viewModel.selectedSubjectId.collectAsStateWithLifecycle()
    val dbTopics by viewModel.topics.collectAsStateWithLifecycle()
    val videoProgressMap by viewModel.videoProgressMap.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()

    val lazyListState = rememberLazyListState()
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(VideoHubFilter.ALL) }
    var showFilterBar by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    val bookmarkedIds = remember(bookmarks) {
        bookmarks.map { it.id }.toSet()
    }

    val fallbackLessons = remember(selectedSubjectId) {
        VideoLessonProvider.getLessonsForSubject(selectedSubjectId)
    }

    val topics = remember(dbTopics, fallbackLessons, profile.classId) {
        if (dbTopics.isNotEmpty()) {
            dbTopics
        } else {
            val gson = Gson()
            fallbackLessons.mapIndexed { idx, lesson ->
                TopicEntity(
                    id = lesson.safeTopicId,
                    chapterId = lesson.chapterId?.ifBlank { "${lesson.subjectId.orEmpty()}_ch1" }
                        ?: "${lesson.subjectId.orEmpty()}_ch1",
                    subjectId = lesson.subjectId.orEmpty(),
                    orderIndex = idx + 1,
                    title = lesson.title.orEmpty(),
                    summary = lesson.summary.orEmpty(),
                    keyPointsJson = "",
                    isUnlocked = true,
                    masteryPercentage = 0,
                    questionCount = lesson.safePlaylist.size,
                    videoUrl = lesson.getEffectiveVideoSource(),
                    playlistJson = gson.toJson(lesson.safePlaylist),
                    classId = profile.classId
                )
            }
        }
    }

    LaunchedEffect(subjects, selectedSubjectId) {
        if (subjects.isNotEmpty() && subjects.none { it.id == selectedSubjectId }) {
            viewModel.selectSubject(subjects.first().id)
        }
    }

    val activeSubject = remember(subjects, selectedSubjectId) {
        subjects.firstOrNull { it.id == selectedSubjectId }
    }
    val activeSubjectName = remember(activeSubject, isBengali) {
        when {
            activeSubject != null -> if (isBengali) activeSubject.nameBengali else activeSubject.nameEnglish
            else -> if (isBengali) "সকল বিষয়" else "All Subjects"
        }
    }

    val shortClassLabel = remember(profile.classId, isBengali) {
        val norm = AcademicClassProvider.normalizeToWbbseClassId(profile.classId)
        val cls = AcademicClassProvider.getClassById(norm) ?: AcademicClassProvider.ALL_CLASSES.lastOrNull()
        if (isBengali) cls?.nameBengali ?: "১০ম শ্রেণী" else cls?.nameEnglish ?: "Class 10"
    }

    // Precompute lessons + progress stats for hero progress bar
    val topicEntries = remember(topics, videoProgressMap, bookmarkedIds) {
        topics.mapIndexed { idx, topic ->
            val lesson = VideoLessonProvider.getVideoForTopic(
                topicId = topic.id,
                topicTitle = topic.title,
                subjectId = topic.subjectId,
                topicVideoUrl = topic.videoUrl,
                topicPlaylistJson = topic.playlistJson
            )
            val progress = videoProgressMap[lesson.safeId] ?: videoProgressMap[topic.id]
            val progressPct = when {
                progress?.isCompleted == true -> 100
                progress != null -> progress.percentage.toInt().coerceIn(0, 100)
                else -> 0
            }
            val isWatched = progressPct >= 80
            val isSaved = bookmarkedIds.contains(lesson.safeId) || bookmarkedIds.contains(topic.id)
            VideoHubTopicEntry(
                orderNumber = idx + 1,
                topic = topic,
                lesson = lesson,
                progressPercent = progressPct,
                isWatched = isWatched,
                isSaved = isSaved
            )
        }
    }

    val totalTopics = topicEntries.size
    val totalLectures = remember(topicEntries) {
        topicEntries.sumOf { it.lesson.safePlaylist.size.coerceAtLeast(1) }
    }
    val watchedTopics = remember(topicEntries) {
        topicEntries.count { it.isWatched }
    }
    val overallFraction = if (totalTopics > 0) watchedTopics.toFloat() / totalTopics.toFloat() else 0f
    val overallPercent = (overallFraction * 100).toInt().coerceIn(0, 100)
    val animatedOverallProgress by animateFloatAsState(
        targetValue = overallFraction.coerceIn(0.06f, 1f).takeIf { totalTopics > 0 } ?: 0f,
        animationSpec = tween(420),
        label = "video_hub_overall_progress"
    )

    val filteredEntries = remember(topicEntries, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        topicEntries.filter { entry ->
            val matchesQuery = q.isEmpty() ||
                entry.topic.titleBengali.lowercase(Locale.ROOT).contains(q) ||
                entry.topic.titleEnglish.lowercase(Locale.ROOT).contains(q) ||
                entry.topic.summary.lowercase(Locale.ROOT).contains(q)
            val matchesFilter = when (activeFilter) {
                VideoHubFilter.ALL -> true
                VideoHubFilter.IN_PROGRESS -> entry.progressPercent in 1..79
                VideoHubFilter.COMPLETED -> entry.isWatched
                VideoHubFilter.SAVED -> entry.isSaved
            }
            matchesQuery && matchesFilter
        }
    }

    val headerHorizontalBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF1D1B5E), Color(0xFF282282), Color(0xFF3429A3))
        )
    }

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                // 1. Rich Indigo-Violet Hero Header + Overlapping Floating Search Bar
                item(key = "video_hub_hero_and_search") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(headerHorizontalBrush)
                                .testTag("video_hub_indigo_header")
                        ) {
                            // Subtle concentric glow rings on top-right matching mockup
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val center = Offset(size.width * 0.90f, size.height * 0.16f)
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    radius = size.width * 0.24f,
                                    center = center,
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.04f),
                                    radius = size.width * 0.38f,
                                    center = center,
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.03f),
                                    radius = size.width * 0.52f,
                                    center = center,
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 38.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top navigation bar row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = onBack,
                                        modifier = Modifier
                                            .size(AppDesign.Spacing.MinTouchTarget)
                                            .testTag("video_hub_back_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                            tint = Color.White,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$activeSubjectName ($shortClassLabel)",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = AppFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 20.sp,
                                                lineHeight = 26.sp
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (isBengali) "ভিডিও ক্লাস • সহজ ও স্পষ্ট ব্যাখ্যা"
                                            else "Video Classes • Clear Step-by-Step Lessons",
                                            style = AppDesign.Text.Caption.copy(
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = Color(0xFFC7D2FE),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            activeFilter = if (activeFilter == VideoHubFilter.SAVED) {
                                                VideoHubFilter.ALL
                                            } else {
                                                VideoHubFilter.SAVED
                                            }
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("video_hub_saved_filter_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (activeFilter == VideoHubFilter.SAVED) {
                                                Icons.Filled.Bookmark
                                            } else {
                                                Icons.Outlined.BookmarkBorder
                                            },
                                            contentDescription = if (isBengali) "সংরক্ষিত ভিডিও" else "Saved videos",
                                            tint = if (activeFilter == VideoHubFilter.SAVED) Color(0xFFFDE047) else Color.White,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            try {
                                                searchFocusRequester.requestFocus()
                                            } catch (_: Exception) {
                                            }
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("video_hub_search_icon_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = if (isBengali) "খুঁজুন" else "Search",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Frosted Glass Stats Pills Row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.OndemandVideo,
                                                contentDescription = null,
                                                tint = Color(0xFF6EE7B7),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            val lecturesText = if (isBengali) {
                                                "${totalLectures.toBengaliDigits()}টি লেকচার • ${totalTopics.toBengaliDigits()} অধ্যায়"
                                            } else {
                                                "$totalLectures Lectures • $totalTopics Chapters"
                                            }
                                            Text(
                                                text = lecturesText,
                                                style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFACC15),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            val progressPillText = if (isBengali) {
                                                "${watchedTopics.toBengaliDigits()}/${totalTopics.toBengaliDigits()} সম্পন্ন"
                                            } else {
                                                "$watchedTopics/$totalTopics Done"
                                            }
                                            Text(
                                                text = progressPillText,
                                                style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Slim Centered Progress Bar + Progress Caption
                                LinearProgressIndicator(
                                    progress = { animatedOverallProgress },
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.24f),
                                    strokeCap = StrokeCap.Round,
                                    gapSize = 0.dp,
                                    drawStopIndicator = {},
                                    modifier = Modifier
                                        .fillMaxWidth(0.70f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                )

                                Spacer(modifier = Modifier.height(5.dp))

                                val progressSummaryText = if (isBengali) {
                                    "${watchedTopics.toBengaliDigits()}/${totalTopics.toBengaliDigits()}টি ক্লাস সম্পূর্ণ • ${overallPercent.toBengaliDigits()}% অগ্রগতি"
                                } else {
                                    "$watchedTopics/$totalTopics classes completed • $overallPercent% progress"
                                }
                                Text(
                                    text = progressSummaryText,
                                    style = AppDesign.Text.Caption.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color(0xFFE0E7FF),
                                    maxLines = 1
                                )
                            }
                        }

                        // Floating Search Bar overlapping the bottom edge of the Indigo Hero
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colorScheme.background)
                        ) {
                            // Top indigo strip behind upper half of search card for seamless overlap
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .background(headerHorizontalBrush)
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isDark) colorScheme.surfaceContainerHigh else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
                                ),
                                shadowElevation = if (isDark) 2.dp else 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppDesign.Spacing.ScreenHorizontal)
                                    .height(50.dp)
                                    .testTag("video_hub_search_bar")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 14.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = if (isBengali) "অধ্যায়, গল্প বা কবিতা খুঁজুন..."
                                                else "Search chapters or video classes...",
                                                style = AppDesign.Text.Body.copy(fontSize = 14.sp),
                                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = AppDesign.Text.Body.copy(
                                                fontSize = 14.sp,
                                                color = colorScheme.onSurface
                                            ),
                                            cursorBrush = SolidColor(colorScheme.primary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(searchFocusRequester)
                                        )
                                    }

                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { searchQuery = "" },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = if (isBengali) "মুছুন" else "Clear",
                                                tint = colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { showFilterBar = !showFilterBar },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("video_hub_filter_toggle_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Tune,
                                            contentDescription = if (isBengali) "ফিল্টার" else "Filter",
                                            tint = if (showFilterBar || activeFilter != VideoHubFilter.ALL) {
                                                colorScheme.primary
                                            } else {
                                                colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Expandable quick filter strip
                        AnimatedVisibility(
                            visible = showFilterBar || activeFilter != VideoHubFilter.ALL,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = AppDesign.Spacing.ScreenHorizontal, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val filters = listOf(
                                    VideoHubFilter.ALL to (if (isBengali) "সব ক্লাস" else "All"),
                                    VideoHubFilter.IN_PROGRESS to (if (isBengali) "চলমান" else "In Progress"),
                                    VideoHubFilter.COMPLETED to (if (isBengali) "সম্পন্ন" else "Completed"),
                                    VideoHubFilter.SAVED to (if (isBengali) "সংরক্ষিত" else "Saved")
                                )
                                filters.forEach { (filterKey, label) ->
                                    val selected = activeFilter == filterKey
                                    Surface(
                                        onClick = { activeFilter = filterKey },
                                        shape = CircleShape,
                                        color = if (selected) colorScheme.primaryContainer else colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colorScheme.primary.copy(alpha = 0.5f)
                                            else colorScheme.outlineVariant.copy(alpha = 0.7f)
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            style = AppDesign.Text.CaptionBold.copy(fontSize = 12.sp),
                                            color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Subject Filter Pills Row
                if (subjects.isNotEmpty()) {
                    item(key = "video_hub_subject_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(
                                    start = AppDesign.Spacing.ScreenHorizontal,
                                    end = AppDesign.Spacing.ScreenHorizontal,
                                    top = 12.dp,
                                    bottom = 14.dp
                                ),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            subjects.forEach { subject ->
                                val isSelected = subject.id == selectedSubjectId
                                val titleText = if (isBengali) subject.nameBengali else subject.nameEnglish
                                val (chipIcon, chipTint) = remember(subject.id, titleText) {
                                    subjectChipIconAndTint(subject.id, titleText)
                                }
                                val activeGradient = remember {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF3F3CD8), Color(0xFF6D28D9))
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .shadow(
                                            elevation = if (isSelected) 5.dp else 0.dp,
                                            shape = CircleShape,
                                            ambientColor = Color(0xFF4F46E5),
                                            spotColor = Color(0xFF4F46E5)
                                        )
                                        .clip(CircleShape)
                                        .then(
                                            if (isSelected) {
                                                Modifier.background(activeGradient)
                                            } else {
                                                Modifier
                                                    .background(if (isDark) colorScheme.surfaceContainerLow else Color.White)
                                                    .border(
                                                        1.dp,
                                                        colorScheme.outlineVariant.copy(alpha = 0.7f),
                                                        CircleShape
                                                    )
                                            }
                                        )
                                        .clickable {
                                            viewModel.selectSubject(subject.id)
                                            searchQuery = ""
                                        }
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                        .testTag("video_hub_subject_${subject.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = chipIcon,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else chipTint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = titleText,
                                            style = AppDesign.Text.CaptionBold.copy(
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                            ),
                                            color = if (isSelected) Color.White else colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Rich Horizontal Video Lecture Cards or Empty State
                if (filteredEntries.isEmpty()) {
                    item(key = "video_hub_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OndemandVideo,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() ->
                                        if (isBengali) "“$searchQuery” এর সাথে মিলে এমন কোনো ভিডিও ক্লাস পাওয়া যায়নি"
                                        else "No video classes matched \"$searchQuery\""
                                    activeFilter == VideoHubFilter.SAVED ->
                                        if (isBengali) "এখনো কোনো ভিডিও ক্লাস সংরক্ষণ করা হয়নি"
                                        else "No saved video classes yet"
                                    else ->
                                        if (isBengali) "এই বিষয়ের অধীনে কোনো ভিডিও ক্লাস পাওয়া যায়নি"
                                        else "No video classes found for this subject"
                                },
                                style = AppDesign.Text.Body,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredEntries,
                        key = { _, entry -> entry.topic.id }
                    ) { _, entry ->
                        val topic = entry.topic
                        val lesson = entry.lesson
                        val titleText = if (isBengali) topic.titleBengali else topic.titleEnglish
                        val firstDuration = lesson.safePlaylist.firstOrNull()?.safeDuration ?: lesson.safeDuration
                        val badgeDuration = extractBadgeDuration(firstDuration)
                        val displayDuration = if (isBengali) badgeDuration.toBengaliDigits() else badgeDuration
                        val episodeCount = lesson.safePlaylist.size.coerceAtLeast(1)
                        val instructorTag = remember(lesson) {
                            val raw = lesson.safePlaylist.firstOrNull()?.safeInstructorName
                                ?: lesson.safeInstructorName
                            if (raw.contains("ExamSaathi", ignoreCase = true) || raw.isBlank()) "HD" else raw
                        }
                        val orderFormatted = String.format(Locale.US, "%02d", entry.orderNumber).let {
                            if (isBengali) it.toBengaliDigits() else it
                        }
                        val chapterEyebrow = if (isBengali) {
                            "অধ্যায় $orderFormatted • $activeSubjectName"
                        } else {
                            "Chapter $orderFormatted • $activeSubjectName"
                        }

                        VideoHubLectureCard(
                            videoSource = lesson.getEffectiveVideoSource(),
                            subjectId = topic.subjectId,
                            chapterEyebrow = chapterEyebrow,
                            title = titleText,
                            durationText = displayDuration,
                            topTagText = instructorTag,
                            episodeCount = episodeCount,
                            progressPercent = entry.progressPercent,
                            isCompleted = entry.isWatched,
                            isBookmarked = entry.isSaved,
                            isBengali = isBengali,
                            isDark = isDark,
                            onBookmarkToggle = {
                                viewModel.toggleBookmark(
                                    id = lesson.safeId,
                                    title = titleText,
                                    subtitle = activeSubjectName,
                                    type = "VIDEO"
                                )
                            },
                            onClick = {
                                viewModel.openVideoLessonForEntity(lesson, topic)
                            },
                            modifier = Modifier
                                .padding(
                                    horizontal = AppDesign.Spacing.ScreenHorizontal,
                                    vertical = 6.dp
                                )
                                .testTag("video_hub_card_${topic.id}")
                        )
                    }
                }
            }
        }
    }
}

private data class VideoHubTopicEntry(
    val orderNumber: Int,
    val topic: TopicEntity,
    val lesson: VideoLesson,
    val progressPercent: Int,
    val isWatched: Boolean,
    val isSaved: Boolean
)

@Composable
private fun VideoHubLectureCard(
    videoSource: String,
    subjectId: String,
    chapterEyebrow: String,
    title: String,
    durationText: String,
    topTagText: String,
    episodeCount: Int,
    progressPercent: Int,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardBg = if (isDark) colorScheme.surfaceContainerLow else Color.White
    val borderColor = if (isDark) colorScheme.outlineVariant.copy(alpha = 0.45f) else Color(0xFFE6E8F0)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) 1.dp else 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Rich Thumbnail
            VideoRichThumbnail(
                videoSource = videoSource,
                subjectId = subjectId,
                title = title,
                durationText = durationText,
                topTagText = topTagText,
                width = 118.dp,
                height = 92.dp,
                cornerRadius = 13.dp,
                durationAlignment = Alignment.BottomStart
            )

            // Right Details Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Eyebrow + Bookmark icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = chapterEyebrow,
                        style = AppDesign.Text.CaptionBold.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBookmarkToggle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBengali) "সংরক্ষণ" else "Bookmark",
                            tint = if (isBookmarked) colorScheme.primary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Main Title
                Text(
                    text = title,
                    style = AppDesign.Text.Title.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 20.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Compact Metadata Row (Duration + Lecture count + Notes/Quiz)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.5.dp)
                    )
                    Text(
                        text = durationText,
                        style = AppDesign.Text.Caption.copy(fontSize = 11.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = "•",
                        style = AppDesign.Text.Caption.copy(fontSize = 11.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.5.dp)
                    )
                    val metaSuffix = if (isBengali) {
                        "${episodeCount.toBengaliDigits()}টি লেকচার • নোটস ও কুইজ"
                    } else {
                        "$episodeCount lessons • Notes & Quiz"
                    }
                    Text(
                        text = metaSuffix,
                        style = AppDesign.Text.Caption.copy(fontSize = 11.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Bottom Status / Progress / CTA Row
                when {
                    isCompleted -> {
                        Surface(
                            shape = CircleShape,
                            color = if (isDark) Color(0xFF10B981).copy(alpha = 0.18f) else Color(0xFFDCFCE7)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF6EE7B7) else Color(0xFF15803D),
                                    modifier = Modifier.size(13.5.dp)
                                )
                                Text(
                                    text = if (isBengali) "সম্পূর্ণ দেখা হয়েছে (১০০%)" else "Completed (100%)",
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                    color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF15803D),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    progressPercent > 0 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val pctText = if (isBengali) {
                                    "${progressPercent.toBengaliDigits()}% দেখা হয়েছে"
                                } else {
                                    "$progressPercent% watched"
                                }
                                Text(
                                    text = pctText,
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 11.sp),
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                LinearProgressIndicator(
                                    progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                                    color = colorScheme.primary,
                                    trackColor = colorScheme.primary.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round,
                                    gapSize = 0.dp,
                                    drawStopIndicator = {},
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "চালু করুন" else "Resume",
                                    style = AppDesign.Text.CaptionBold.copy(fontSize = 12.sp),
                                    color = colorScheme.primary,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        Surface(
                            shape = CircleShape,
                            color = if (isDark) colorScheme.primary.copy(alpha = 0.18f) else Color(0xFFEEF2FF)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "শুরু করুন" else "Start",
                                    style = AppDesign.Text.CaptionBold.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA),
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
