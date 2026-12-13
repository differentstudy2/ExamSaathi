package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SubjectEntity
import com.example.data.model.SubjectItem
import com.example.data.model.toBengaliDigits
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.AppDesign
import com.example.ui.theme.rememberScrollAwareHeaderState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllSubjectsScreen(
    subjects: List<SubjectItem>,
    isBengali: Boolean,
    onBack: () -> Unit,
    onOpenSubjectDetail: (SubjectEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val headerState = rememberScrollAwareHeaderState()
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }

    BackHandler {
        if (isSearchOpen) {
            searchQuery = ""
            isSearchOpen = false
        } else {
            onBack()
        }
    }

    LaunchedEffect(isSearchOpen) {
        if (isSearchOpen) {
            searchFocusRequester.requestFocus()
        }
    }

    val totalChaptersCount = remember(subjects) {
        subjects.sumOf { it.totalChapters.coerceAtLeast(0) }
    }

    val filteredSubjects = remember(subjects, searchQuery) {
        if (searchQuery.isBlank()) {
            subjects
        } else {
            val q = searchQuery.trim().lowercase()
            subjects.filter {
                it.displayName.lowercase().contains(q) ||
                    it.nameEnglish.lowercase().contains(q) ||
                    it.nameBengali.lowercase().contains(q) ||
                    it.textbookName.lowercase().contains(q) ||
                    it.code.id.lowercase().contains(q) ||
                    it.code.name.lowercase().contains(q)
            }
        }
    }

    val headerSubtitle = remember(subjects.size, totalChaptersCount, isBengali) {
        if (isBengali) {
            "${subjects.size.toBengaliDigits()}টি বিষয় • ${totalChaptersCount.toBengaliDigits()}টি অধ্যায়"
        } else {
            "${subjects.size} Subjects • $totalChaptersCount Chapters"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(headerState.nestedScrollConnection)
    ) {
        ScreenHeaderBar(
            title = if (isBengali) "সকল বিষয় ও পাঠ্যক্রম" else "All Subjects & Syllabus",
            subtitle = headerSubtitle,
            isBengali = isBengali,
            showBackButton = true,
            isVisible = headerState.isVisible || isSearchOpen,
            onBack = {
                if (isSearchOpen) {
                    searchQuery = ""
                    isSearchOpen = false
                } else {
                    onBack()
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        if (isSearchOpen) {
                            searchQuery = ""
                            isSearchOpen = false
                        } else {
                            isSearchOpen = true
                        }
                    },
                    modifier = Modifier.testTag("all_subjects_search_toggle")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSearchOpen) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSearchOpen) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (isSearchOpen) {
                                    if (isBengali) "খোঁজা বন্ধ করুন" else "Close search"
                                } else {
                                    if (isBengali) "বিষয় খুঁজুন" else "Search subjects"
                                },
                                tint = if (isSearchOpen) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        )

        AnimatedVisibility(
            visible = isSearchOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CompactSubjectSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = "" },
                    isBengali = isBengali,
                    focusRequester = searchFocusRequester,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        if (filteredSubjects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (isBengali) "কোনো বিষয় পাওয়া যায়নি" else "No subjects found",
                        style = AppDesign.Text.BodyBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (searchQuery.isNotBlank()) {
                        TextButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("all_subjects_clear_search_button")
                        ) {
                            Text(
                                text = if (isBengali) "সব বিষয় দেখুন" else "Show all subjects",
                                style = AppDesign.Text.CaptionBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .testTag("all_subjects_grid"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 8.dp,
                        bottom = 24.dp
                    )
                ) {
                    items(
                        count = filteredSubjects.size,
                        key = { index -> filteredSubjects[index].id }
                    ) { index ->
                        val subject = filteredSubjects[index]
                        PremiumSubjectCard(
                            subject = subject,
                            accent = subjectAccentFor(subject, index),
                            isBengali = isBengali,
                            onClick = {
                                val subjectEntity = SubjectEntity(
                                    id = subject.id,
                                    code = subject.code.id,
                                    nameBengali = subject.nameBengali,
                                    nameEnglish = subject.nameEnglish,
                                    totalChapters = subject.totalChapters,
                                    completedChapters = subject.completedChapters,
                                    masteryPercentage = subject.masteryPercentage,
                                    colorHex = subject.colorHex
                                )
                                onOpenSubjectDetail(subjectEntity)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(172.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSubjectSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    isBengali: Boolean,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = if (isBengali) "বিষয় বা বইয়ের নাম লিখুন..." else "Search subject or textbook...",
                        style = AppDesign.Text.Body.copy(fontSize = 13.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = AppDesign.Text.Body.copy(
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("all_subjects_search_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBengali) "মুছুন" else "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
