package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.TopicEntity
import com.example.data.model.AcademicClassProvider
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.FlashcardReviewRecord
import com.example.util.FlashcardReviewStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class TopicFlashcard(
    val cardKey: String,
    val index: Int,
    val front: String,
    val back: String
)

/**
 * Parses real flashcards from a topic's `keyPointsJson` field.
 * Format: "front:: back" (or "front :: back") items joined by " | ".
 * Never synthesizes sample or placeholder flashcards.
 */
fun parseFlashcardsFromKeyPoints(topicId: String, keyPointsJson: String?): List<TopicFlashcard> {
    val raw = keyPointsJson?.trim().orEmpty()
    if (raw.isBlank()) return emptyList()

    val entries = raw
        .split(" | ")
        .flatMap { segment ->
            if (segment.contains("|") && !segment.contains("::")) {
                segment.split("|")
            } else {
                listOf(segment)
            }
        }
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val cards = mutableListOf<TopicFlashcard>()
    entries.forEachIndexed { idx, entry ->
        val sepIdx = entry.indexOf("::")
        if (sepIdx > 0) {
            val front = entry.substring(0, sepIdx).trim()
            val back = entry.substring(sepIdx + 2).trim()
            if (front.isNotBlank() && back.isNotBlank()) {
                cards.add(
                    TopicFlashcard(
                        cardKey = "${topicId}_fc_${idx}_${front.hashCode()}",
                        index = idx,
                        front = front,
                        back = back
                    )
                )
            }
        } else {
            val colonIdx = entry.indexOf(":")
            if (colonIdx in 2 until (entry.length - 2)) {
                val front = entry.substring(0, colonIdx).trim()
                val back = entry.substring(colonIdx + 1).trim()
                if (front.isNotBlank() && back.isNotBlank()) {
                    cards.add(
                        TopicFlashcard(
                            cardKey = "${topicId}_fc_${idx}_${front.hashCode()}",
                            index = idx,
                            front = front,
                            back = back
                        )
                    )
                }
            }
        }
    }
    return cards
}

private fun formatNextIntervalLabel(days: Int, isBengali: Boolean): String {
    return when {
        days <= 0 -> if (isBengali) "এখনই পড়ার সময়" else "Due now"
        days == 1 -> if (isBengali) "১ দিন পর রিভিশন" else "Review in 1 day"
        days == 3 -> if (isBengali) "৩ দিন পর রিভিশন" else "Review in 3 days"
        else -> if (isBengali) "৭ দিন পর রিভিশন" else "Review in 7 days"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val reviewStore = remember(context) { FlashcardReviewStore(context) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val activeTopic by viewModel.activeTopicStudy.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()

    // Track which real topic is currently loaded (defaults to activeTopicStudy if opened from LearnTopic)
    var selectedSubjectId by remember(activeTopic?.subjectId, subjects) {
        mutableStateOf(
            activeTopic?.subjectId?.takeIf { it.isNotBlank() }
                ?: subjects.firstOrNull()?.id.orEmpty()
        )
    }
    var subjectTopics by remember { mutableStateOf<List<TopicEntity>>(emptyList()) }
    var currentTopicId by remember(activeTopic?.id) { mutableStateOf(activeTopic?.id.orEmpty()) }
    var currentTopicTitle by remember(activeTopic?.title) { mutableStateOf(activeTopic?.title.orEmpty()) }
    var currentKeyPointsJson by remember(activeTopic?.id) { mutableStateOf<String?>(null) }
    var isLoadingTopic by remember { mutableStateOf(true) }

    // Load real topic entity from Room whenever activeTopic or selectedSubjectId changes
    LaunchedEffect(activeTopic?.id, selectedSubjectId) {
        isLoadingTopic = true
        withContext(Dispatchers.IO) {
            val active = activeTopic
            if (active != null && (currentTopicId == active.id || currentTopicId.isBlank())) {
                val entity = viewModel.repository.getTopicByIdOnce(active.id)
                if (entity != null) {
                    currentTopicId = entity.id
                    currentTopicTitle = entity.title
                    currentKeyPointsJson = entity.keyPointsJson
                    if (selectedSubjectId.isBlank()) {
                        selectedSubjectId = entity.subjectId
                    }
                } else {
                    currentTopicId = active.id
                    currentTopicTitle = active.title
                    currentKeyPointsJson = active.keyPoints.joinToString(" | ")
                }
            }

            if (selectedSubjectId.isNotBlank()) {
                val loadedTopics = viewModel.repository.getTopicsForSubjectFlow(selectedSubjectId).first()
                subjectTopics = loadedTopics
                if (currentTopicId.isBlank() && loadedTopics.isNotEmpty()) {
                    val preferred = loadedTopics.firstOrNull { !it.keyPointsJson.isBlank() } ?: loadedTopics.first()
                    currentTopicId = preferred.id
                    currentTopicTitle = preferred.title
                    currentKeyPointsJson = preferred.keyPointsJson
                }
            } else {
                val classId = AcademicClassProvider.normalizeToWbbseClassId(profile.classId)
                val classSubjects = viewModel.repository.getSubjectsForClassOnce(classId)
                val firstSub = classSubjects.firstOrNull()
                if (firstSub != null) {
                    selectedSubjectId = firstSub.id
                    val loadedTopics = viewModel.repository.getTopicsForSubjectFlow(firstSub.id).first()
                    subjectTopics = loadedTopics
                    if (currentTopicId.isBlank() && loadedTopics.isNotEmpty()) {
                        val preferred = loadedTopics.firstOrNull { !it.keyPointsJson.isBlank() } ?: loadedTopics.first()
                        currentTopicId = preferred.id
                        currentTopicTitle = preferred.title
                        currentKeyPointsJson = preferred.keyPointsJson
                    }
                }
            }
        }
        isLoadingTopic = false
    }

    var reviewVersion by remember { mutableIntStateOf(0) }
    var currentCardIdx by remember(currentTopicId) { mutableIntStateOf(0) }
    var isFlipped by remember(currentTopicId) { mutableStateOf(false) }
    var sessionKnownCount by remember(currentTopicId) { mutableIntStateOf(0) }
    var sessionUnknownCount by remember(currentTopicId) { mutableIntStateOf(0) }
    var lastScheduleFeedback by remember(currentTopicId) { mutableStateOf<String?>(null) }

    val parsedCards = remember(currentTopicId, currentKeyPointsJson) {
        parseFlashcardsFromKeyPoints(currentTopicId, currentKeyPointsJson)
    }

    // Order due cards first according to persisted 1/3/7-day spaced repetition records
    val orderedCardsWithRecords: List<Pair<TopicFlashcard, FlashcardReviewRecord>> = remember(parsedCards, reviewVersion) {
        val now = System.currentTimeMillis()
        parsedCards
            .map { card -> card to reviewStore.getRecord(card.cardKey) }
            .sortedWith(
                compareByDescending<Pair<TopicFlashcard, FlashcardReviewRecord>> { it.second.isDue(now) }
                    .thenBy { it.second.nextReviewAtMillis }
                    .thenBy { it.first.index }
            )
    }

    val dueCount = remember(orderedCardsWithRecords, reviewVersion) {
        val now = System.currentTimeMillis()
        orderedCardsWithRecords.count { it.second.isDue(now) }
    }

    val safeIndex = if (orderedCardsWithRecords.isNotEmpty()) {
        currentCardIdx.coerceIn(0, orderedCardsWithRecords.lastIndex)
    } else 0

    val activePair = orderedCardsWithRecords.getOrNull(safeIndex)

    val flipRotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "flashcard_flip"
    )

    val selectedSubjectLabel = remember(subjects, selectedSubjectId, isBengali) {
        val sub = subjects.firstOrNull { it.id == selectedSubjectId }
        if (sub != null) {
            if (isBengali) sub.nameBengali else sub.nameEnglish
        } else {
            if (isBengali) "বিষয়" else "Subject"
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("flashcards_header")
            ) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("flashcards_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "ফ্ল্যাশকার্ড" else "Flashcards",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentTopicTitle.isNotBlank()) {
                                Text(
                                    text = currentTopicTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        if (orderedCardsWithRecords.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = PrimaryIndigo.copy(alpha = 0.10f),
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "বাকি ${toBengaliDigits(dueCount)}/${toBengaliDigits(orderedCardsWithRecords.size)}"
                                    } else {
                                        "Due $dueCount/${orderedCardsWithRecords.size}"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = PrimaryIndigo,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                )

                // Compact Single-Row Subject & Chapter Dropdown Strip (replaces 2 bulky chip rows)
                if (subjects.isNotEmpty() && activeTopic == null) {
                    val subjectOptions = remember(subjects, isBengali) {
                        subjects.map { sub -> sub.id to (if (isBengali) sub.nameBengali else sub.nameEnglish) }
                    }
                    CompactFlashcardSelectorStrip(
                        subjectOptions = subjectOptions,
                        selectedSubjectId = selectedSubjectId,
                        selectedSubjectLabel = selectedSubjectLabel,
                        onSelectSubject = { subId ->
                            selectedSubjectId = subId
                            currentTopicId = ""
                            currentTopicTitle = ""
                            currentKeyPointsJson = null
                        },
                        topics = subjectTopics,
                        currentTopicId = currentTopicId,
                        currentTopicTitle = currentTopicTitle.ifBlank { if (isBengali) "অধ্যায় বাছুন" else "Select Topic" },
                        onSelectTopic = { topic ->
                            currentTopicId = topic.id
                            currentTopicTitle = topic.title
                            currentKeyPointsJson = topic.keyPointsJson
                            currentCardIdx = 0
                            isFlipped = false
                        },
                        isBengali = isBengali
                    )
                }

                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        },
        modifier = modifier.fillMaxSize()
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
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoadingTopic) {
                    item(key = "fc_loading") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isBengali) "ফ্ল্যাশকার্ড লোড হচ্ছে..." else "Loading flashcards...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp)
                            )
                        }
                    }
                } else if (orderedCardsWithRecords.isEmpty()) {
                    item(key = "fc_empty") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("flashcards_empty_state")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryIndigo.copy(alpha = 0.10f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Style,
                                        contentDescription = null,
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = if (isBengali) "এই অধ্যায়ের ফ্ল্যাশকার্ড এখনো যোগ হয়নি" else "No flashcards for this topic yet",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBengali) {
                                        "উপর থেকে অন্য অধ্যায় বেছে নিন অথবা পাঠ ও কুইজ অংশ থেকে অনুশীলন করুন।"
                                    } else {
                                        "Choose another topic above or practice from lessons and quizzes."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else if (activePair != null) {
                    val (card, record) = activePair
                    val isDueNow = record.isDue()

                    // 1. Sleek Compact Progress Strip
                    item(key = "fc_progress") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isBengali) {
                                            "কার্ড ${toBengaliDigits(safeIndex + 1)} / ${toBengaliDigits(orderedCardsWithRecords.size)}"
                                        } else {
                                            "Card ${safeIndex + 1} / ${orderedCardsWithRecords.size}"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = CorrectGreen.copy(alpha = 0.11f)
                                        ) {
                                            Text(
                                                text = if (isBengali) "মনে আছে ${toBengaliDigits(sessionKnownCount)}" else "Known $sessionKnownCount",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = CorrectGreen,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = WrongRed.copy(alpha = 0.10f)
                                        ) {
                                            Text(
                                                text = if (isBengali) "আবার ${toBengaliDigits(sessionUnknownCount)}" else "Again $sessionUnknownCount",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = WrongRed,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                                            )
                                        }
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { (safeIndex + 1f) / orderedCardsWithRecords.size.coerceAtLeast(1) },
                                    color = PrimaryIndigo,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = if (isDueNow) PrimaryIndigo else CorrectGreen,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isDueNow) {
                                                if (isBengali) "আজ রিভিশনের জন্য নির্ধারিত" else "Due for review now"
                                            } else {
                                                formatNextIntervalLabel(record.intervalDays, isBengali)
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = if (isDueNow) PrimaryIndigo else CorrectGreen
                                        )
                                    }
                                    Text(
                                        text = if (isBengali) "১ / ৩ / ৭ দিন রিভিশন" else "1 / 3 / 7d SRS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // 2. Tactile Stacked 3D Flip Flashcard
                    item(key = "fc_card") {
                        val showingBack = flipRotation > 90f
                        val cardAccent = if (showingBack) CorrectGreen else PrimaryIndigo

                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Subtle stacked deck card edge peeking at the bottom
                            if (orderedCardsWithRecords.size > 1) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardAccent.copy(alpha = if (isDark) 0.14f else 0.08f),
                                    border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.18f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                        .height(24.dp)
                                        .align(Alignment.BottomCenter)
                                ) {}
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.4.dp,
                                    color = cardAccent.copy(alpha = if (showingBack) 0.50f else 0.28f)
                                ),
                                shadowElevation = if (isDark) 0.dp else 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = if (orderedCardsWithRecords.size > 1) 7.dp else 0.dp)
                                    .heightIn(min = 240.dp)
                                    .graphicsLayer {
                                        rotationY = flipRotation
                                        cameraDistance = 12f * density
                                    }
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { isFlipped = !isFlipped }
                                    .testTag("flashcard_flip_surface")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 240.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    cardAccent.copy(alpha = if (isDark) 0.12f else 0.06f),
                                                    MaterialTheme.colorScheme.surface
                                                )
                                            )
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 240.dp)
                                            .padding(horizontal = 18.dp, vertical = 16.dp)
                                            .graphicsLayer {
                                                if (showingBack) rotationY = 180f
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Top row inside card: Front/Back badge + quick prev/next steppers
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = cardAccent.copy(alpha = 0.13f)
                                            ) {
                                                Text(
                                                    text = if (showingBack) {
                                                        if (isBengali) "সঠিক উত্তর ও ব্যাখ্যা" else "Answer"
                                                    } else {
                                                        if (isBengali) "প্রশ্ন / মূল ধারণা" else "Question"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = cardAccent,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                                )
                                            }

                                            if (orderedCardsWithRecords.size > 1) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        onClick = {
                                                            isFlipped = false
                                                            currentCardIdx = if (safeIndex > 0) safeIndex - 1 else orderedCardsWithRecords.lastIndex
                                                        },
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                                contentDescription = if (isBengali) "আগের কার্ড" else "Previous card",
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    Surface(
                                                        onClick = {
                                                            isFlipped = false
                                                            currentCardIdx = (safeIndex + 1) % orderedCardsWithRecords.size
                                                        },
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                                contentDescription = if (isBengali) "পরের কার্ড" else "Next card",
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Main Question / Answer content
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 22.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (showingBack) card.back else card.front,
                                                style = if (showingBack) {
                                                    MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 15.5.sp,
                                                        lineHeight = 23.sp
                                                    )
                                                } else {
                                                    MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 17.5.sp,
                                                        lineHeight = 25.sp
                                                    )
                                                },
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        // Bottom flip cue pill
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.TouchApp,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (showingBack) {
                                                        if (isBengali) "প্রশ্ন দেখতে ট্যাপ করুন" else "Tap to see question"
                                                    } else {
                                                        if (isBengali) "উত্তর দেখতে ট্যাপ করুন" else "Tap to reveal answer"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Spaced-repetition feedback pill (compact & unobtrusive)
                    lastScheduleFeedback?.let { feedback ->
                        item(key = "fc_feedback") {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PrimaryIndigo.copy(alpha = 0.09f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = feedback,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = PrimaryIndigo,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // 4. Perfectly Equal-Height SRS Action Buttons (Guaranteed single-line, zero wrapping!)
                    item(key = "fc_actions") {
                        val nextKnownInterval = when {
                            record.intervalDays <= 0 -> 1
                            record.intervalDays == 1 -> 3
                            else -> 7
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    reviewStore.markUnknown(card.cardKey)
                                    sessionUnknownCount += 1
                                    lastScheduleFeedback = if (isBengali) {
                                        "আবার দেখার জন্য রাখা হয়েছে (১ দিনের ধাপ)"
                                    } else {
                                        "Marked for immediate review (1-day step)"
                                    }
                                    isFlipped = false
                                    reviewVersion += 1
                                    currentCardIdx = if (orderedCardsWithRecords.size > 1) {
                                        (safeIndex + 1) % orderedCardsWithRecords.size
                                    } else 0
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = WrongRed.copy(alpha = if (isDark) 0.16f else 0.07f),
                                border = BorderStroke(1.2.dp, WrongRed.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("flashcard_unknown_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        tint = WrongRed,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBengali) "আবার দেখবো" else "Again",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = WrongRed,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val updated = reviewStore.markKnown(card.cardKey)
                                    sessionKnownCount += 1
                                    lastScheduleFeedback = if (isBengali) {
                                        "সংরক্ষিত! পরবর্তী রিভিশন ${toBengaliDigits(updated.intervalDays)} দিন পর।"
                                    } else {
                                        "Saved! Next review in ${updated.intervalDays} days."
                                    }
                                    isFlipped = false
                                    reviewVersion += 1
                                    currentCardIdx = 0
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = CorrectGreen,
                                shadowElevation = if (isDark) 0.dp else 1.5.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("flashcard_known_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isBengali) "মনে আছে" else "Known",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = if (isBengali) {
                                                "${toBengaliDigits(nextKnownInterval)} দিন"
                                            } else {
                                                "${nextKnownInterval}d"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Clean, Scannable Deck Overview List
                    item(key = "fc_deck_list") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f) else Color(0xFFE5E7EB)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryIndigo)
                                        )
                                        Text(
                                            text = if (isBengali) "সব ফ্ল্যাশকার্ড তালিকা" else "All Cards in Topic",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = PrimaryIndigo.copy(alpha = 0.10f)
                                    ) {
                                        Text(
                                            text = if (isBengali) {
                                                "${toBengaliDigits(orderedCardsWithRecords.size)}টি"
                                            } else {
                                                "${orderedCardsWithRecords.size}"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = PrimaryIndigo,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                orderedCardsWithRecords.forEachIndexed { idx, (deckCard, deckRecord) ->
                                    val selected = idx == safeIndex
                                    val cardDue = deckRecord.isDue()
                                    Surface(
                                        onClick = {
                                            currentCardIdx = idx
                                            isFlipped = false
                                        },
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (selected) {
                                            PrimaryIndigo.copy(alpha = if (isDark) 0.18f else 0.08f)
                                        } else {
                                            MaterialTheme.colorScheme.background
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 1.dp else 0.5.dp,
                                            color = if (selected) {
                                                PrimaryIndigo.copy(alpha = 0.35f)
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                            }
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (selected) PrimaryIndigo
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isBengali) toBengaliDigits(idx + 1) else "${idx + 1}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp
                                                    ),
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Text(
                                                text = deckCard.front,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 13.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )

                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (cardDue) {
                                                    PrimaryIndigo.copy(alpha = 0.10f)
                                                } else {
                                                    CorrectGreen.copy(alpha = 0.12f)
                                                }
                                            ) {
                                                Text(
                                                    text = if (cardDue) {
                                                        if (isBengali) "বাকি" else "Due"
                                                    } else {
                                                        if (isBengali) "${toBengaliDigits(deckRecord.intervalDays)} দিন" else "${deckRecord.intervalDays}d"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = if (cardDue) PrimaryIndigo else CorrectGreen,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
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

@Composable
private fun CompactFlashcardSelectorStrip(
    subjectOptions: List<Pair<String, String>>,
    selectedSubjectId: String,
    selectedSubjectLabel: String,
    onSelectSubject: (String) -> Unit,
    topics: List<TopicEntity>,
    currentTopicId: String,
    currentTopicTitle: String,
    onSelectTopic: (TopicEntity) -> Unit,
    isBengali: Boolean
) {
    var subjectExpanded by remember { mutableStateOf(false) }
    var topicExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Subject Dropdown Pill
        Box(modifier = Modifier.weight(0.44f)) {
            FlashcardDropdownPill(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                label = selectedSubjectLabel,
                isActive = true,
                onClick = { subjectExpanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flashcard_subject_dropdown")
            )
            DropdownMenu(
                expanded = subjectExpanded,
                onDismissRequest = { subjectExpanded = false }
            ) {
                subjectOptions.forEach { (subId, subLabel) ->
                    val isSelected = subId == selectedSubjectId
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = subLabel,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            onSelectSubject(subId)
                            subjectExpanded = false
                        },
                        modifier = Modifier.testTag("flashcard_subject_chip_$subId")
                    )
                }
            }
        }

        // Chapter / Topic Dropdown Pill
        if (topics.isNotEmpty()) {
            Box(modifier = Modifier.weight(0.56f)) {
                FlashcardDropdownPill(
                    icon = Icons.Filled.Style,
                    label = currentTopicTitle,
                    isActive = currentTopicId.isNotBlank(),
                    onClick = { topicExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_topic_dropdown")
                )
                DropdownMenu(
                    expanded = topicExpanded,
                    onDismissRequest = { topicExpanded = false }
                ) {
                    topics.forEach { topic ->
                        val isSelected = topic.id == currentTopicId
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = topic.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectTopic(topic)
                                topicExpanded = false
                            },
                            modifier = Modifier.testTag("flashcard_topic_chip_${topic.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardDropdownPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) PrimaryIndigo.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) PrimaryIndigo.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = modifier.height(36.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
