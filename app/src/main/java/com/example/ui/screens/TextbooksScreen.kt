package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.ChapterEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.AcademicClassProvider
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ScrollAwareHeaderVisibility
import com.example.ui.theme.rememberScrollAwareHeaderState
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private fun textbookSubjectDrawableRes(subjectId: String, subjectName: String): Int {
    val key = "${subjectId.lowercase()} ${subjectName.lowercase()}"
    return when {
        key.contains("grammar") || key.contains("ব্যাকরণ") -> R.drawable.img_subject_grammar
        key.contains("bengali") || key.contains("bangla") || key.contains("বাংলা") -> R.drawable.img_subject_bengali
        key.contains("english") || key.contains("ইংরেজি") -> R.drawable.img_subject_english
        key.contains("math") || key.contains("গণিত") -> R.drawable.img_subject_math
        key.contains("phys") || key.contains("ভৌত") || key.contains("science") || key.contains("বিজ্ঞান") -> R.drawable.img_subject_physics
        key.contains("bio") || key.contains("life") || key.contains("জীবন") -> R.drawable.img_subject_biology
        key.contains("hist") || key.contains("ইতিহাস") -> R.drawable.img_subject_history
        key.contains("geo") || key.contains("ভূগোল") -> R.drawable.img_subject_geography
        else -> R.drawable.img_subject_books
    }
}

private data class TextbookSubjectGroup(
    val subject: SubjectEntity,
    val chapters: List<ChapterEntity>,
    val topicCountByChapterId: Map<String, Int>
)

/**
 * Rebuilt Textbooks screen backed exclusively by real seeded Room subjects and chapters
 * for the user's currently selected class.
 * Tapping any chapter opens the existing ChapterDetailScreen directly with zero locks.
 */
@Composable
fun TextbooksScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onNavigateToInternetArchiveSearch: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val userAgeBand by viewModel.userAgeBand.collectAsStateWithLifecycle()
    val isUnder13 = userAgeBand == com.example.util.UserAgeBand.UNDER_13
    val headerState = rememberScrollAwareHeaderState()

    val selectedClassId = remember(profile.classId, isUnder13) {
        AcademicClassProvider.normalizeClassIdForAgeBand(profile.classId, isUnder13)
    }
    val activeClassName = remember(selectedClassId, isBengali) {
        AcademicClassProvider.getClassName(selectedClassId, isBengali)
    }
    var selectedSubjectFilter by remember(selectedClassId) { mutableStateOf("ALL") }
    var subjectGroups by remember { mutableStateOf<List<TextbookSubjectGroup>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(selectedClassId) {
        isLoading = true
        val loaded = withContext(Dispatchers.IO) {
            val subjects = viewModel.repository.getSubjectsForClassOnce(selectedClassId)
            subjects.map { subject ->
                val chapters = viewModel.repository.getChaptersForSubjectFlow(subject.id).first().sortedBy { it.chapterNumber }
                val topics = viewModel.repository.getTopicsForSubjectFlow(subject.id).first()
                val topicCountMap = topics.groupingBy { it.chapterId }.eachCount()
                TextbookSubjectGroup(
                    subject = subject,
                    chapters = chapters,
                    topicCountByChapterId = topicCountMap
                )
            }
        }
        subjectGroups = loaded
        isLoading = false
    }

    val visibleGroups = remember(subjectGroups, selectedSubjectFilter) {
        if (selectedSubjectFilter == "ALL") subjectGroups
        else subjectGroups.filter { it.subject.id == selectedSubjectFilter }
    }

    val totalChaptersCount = remember(visibleGroups) {
        visibleGroups.sumOf { it.chapters.size }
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
                        .testTag("textbooks_header")
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(AppDesign.Spacing.MinTouchTarget)
                                    .testTag("textbooks_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(AppDesign.IconSize.Medium)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBengali) "পাঠ্যবই ও অধ্যায়" else "Textbooks & Chapters",
                                    style = AppDesign.Text.Title,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isBengali) {
                                        "$activeClassName • ${toBengaliDigits(visibleGroups.size)}টি বিষয় • ${toBengaliDigits(totalChaptersCount)}টি অধ্যায়"
                                    } else {
                                        "$activeClassName • ${visibleGroups.size} Subjects • $totalChaptersCount Chapters"
                                    },
                                    style = AppDesign.Text.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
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
                horizontal = AppDesign.Spacing.ScreenHorizontal,
                vertical = AppDesign.Spacing.ItemGap
            ),
            verticalArrangement = Arrangement.spacedBy(AppDesign.Spacing.ItemGap)
        ) {
            // Real Subject filter chips for the user's selected class
            if (subjectGroups.isNotEmpty()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item(key = "ALL") {
                            FilterChip(
                                selected = selectedSubjectFilter == "ALL",
                                onClick = { selectedSubjectFilter = "ALL" },
                                label = {
                                    Text(
                                        text = if (isBengali) "সব বিষয়" else "All Subjects",
                                        style = AppDesign.Text.CaptionBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                        items(subjectGroups, key = { it.subject.id }) { group ->
                            FilterChip(
                                selected = selectedSubjectFilter == group.subject.id,
                                onClick = { selectedSubjectFilter = group.subject.id },
                                label = {
                                    Text(
                                        text = group.subject.name,
                                        style = AppDesign.Text.Caption
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("textbooks_subject_chip_${group.subject.id}")
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isBengali) "পাঠ্যবইয়ের তালিকা লোড হচ্ছে..." else "Loading textbooks...",
                            style = AppDesign.Text.Body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    }
                }
            } else if (visibleGroups.isEmpty()) {
                item {
                    AppCard(
                        contentPadding = PaddingValues(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("textbooks_empty_state")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_subject_books),
                                contentDescription = if (isBengali) "পাঠ্যবই" else "Textbooks",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Text(
                                text = if (isBengali) "এই শ্রেণির পাঠ্যবই এখনো যোগ হয়নি" else "No textbooks found for this class",
                                style = AppDesign.Text.Title,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(visibleGroups, key = { it.subject.id }) { group ->
                    val subjectArt = remember(group.subject.id, group.subject.name) {
                        textbookSubjectDrawableRes(group.subject.id, group.subject.name)
                    }
                    AppCard(
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("textbook_subject_card_${group.subject.id}")
                    ) {
                        // Subject header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = subjectArt),
                                contentDescription = group.subject.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = group.subject.name,
                                    style = AppDesign.Text.Title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val bookLabel = group.subject.textbookName.trim().ifBlank {
                                    if (isBengali) "${toBengaliDigits(group.chapters.size)}টি অধ্যায়"
                                    else "${group.chapters.size} Chapters"
                                }
                                Text(
                                    text = bookLabel,
                                    style = AppDesign.Text.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (isBengali) "${toBengaliDigits(group.chapters.size)} অধ্যায়"
                                    else "${group.chapters.size} ch",
                                    style = AppDesign.Text.CaptionBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (group.chapters.isEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isBengali) "এই বিষয়ের অধ্যায় এখনো যোগ হয়নি।" else "No chapters added yet.",
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Spacer(modifier = Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                group.chapters.forEachIndexed { idx, chapter ->
                                    val realTopicCount = group.topicCountByChapterId[chapter.id] ?: chapter.totalTopics
                                    val isDone = realTopicCount > 0 && chapter.completedTopics >= realTopicCount

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = AppDesign.Spacing.MinTouchTarget)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                viewModel.openSubjectAndChapterDetail(group.subject, chapter)
                                            }
                                            .padding(horizontal = 6.dp, vertical = 8.dp)
                                            .testTag("textbook_chapter_row_${chapter.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isDone) CorrectGreen.copy(alpha = 0.14f)
                                                    else MaterialTheme.colorScheme.primaryContainer
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isBengali) toBengaliDigits(idx + 1) else "${idx + 1}",
                                                style = AppDesign.Text.CaptionBold,
                                                color = if (isDone) CorrectGreen else MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = chapter.title,
                                                style = AppDesign.Text.BodyBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isBengali) {
                                                    "${toBengaliDigits(realTopicCount)}টি টপিক"
                                                } else {
                                                    "$realTopicCount topics"
                                                },
                                                style = AppDesign.Text.Caption,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = if (isBengali) "অধ্যায় খুলুন" else "Open chapter",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(AppDesign.IconSize.Medium)
                                        )
                                    }

                                    if (idx < group.chapters.lastIndex) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
        }
    }
}
