package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.WrongRed

data class StudyTask(
    val id: Int,
    val title: String,
    val subject: String,
    var isDone: Boolean
)

private fun plannerSubjectTagList(isBengali: Boolean): List<String> = if (isBengali) {
    listOf("সাধারণ", "গণিত", "ভৌতবিজ্ঞান", "জীবনবিজ্ঞান", "বাংলা", "ইংরেজি", "ইতিহাস", "ভূগোল")
} else {
    listOf("General", "Math", "Physics", "Biology", "Bengali", "English", "History", "Geography")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colorScheme = MaterialTheme.colorScheme
    val subjectTags = remember(isBengali) { plannerSubjectTagList(isBengali) }
    var selectedSubjectTag by remember(isBengali) { mutableStateOf(subjectTags.first()) }

    var nextTaskId by remember { mutableIntStateOf(6) }
    var tasks by remember(isBengali) {
        mutableStateOf(
            if (isBengali) {
                listOf(
                    StudyTask(1, "বীজগণিত ও উপপাদ্য ২ ঘণ্টা অনুশীলন", "গণিত", false),
                    StudyTask(2, "আলো ও চলতড়িৎ অধ্যায় পুনরালোচনা", "ভৌতবিজ্ঞান", true),
                    StudyTask(3, "কোনি উপন্যাস ও প্রবন্ধ রচনা অনুশীলন", "বাংলা", false),
                    StudyTask(4, "অপঠিত অনুচ্ছেদ ও ব্যাকরণ সমাধান", "ইংরেজি", false),
                    StudyTask(5, "১৮৫৭ মহাবিদ্রোহ ও মানচিত্র চিহ্নিতকরণ", "ইতিহাস", false)
                )
            } else {
                listOf(
                    StudyTask(1, "Algebra & Theorem 2-hour practice", "Math", false),
                    StudyTask(2, "Light & Current Electricity revision", "Physics", true),
                    StudyTask(3, "Essay writing & comprehension practice", "Bengali", false),
                    StudyTask(4, "Unseen passage & grammar solving", "English", false),
                    StudyTask(5, "1857 Revolt & map pointing practice", "History", false)
                )
            }
        )
    }

    var newTaskText by remember { mutableStateOf("") }

    val completedCount = tasks.count { it.isDone }
    val totalCount = tasks.size
    val rawProgress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "planner_progress"
    )
    val percent = (rawProgress * 100).toInt().coerceIn(0, 100)

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "পড়াশোনার পরিকল্পনা" else "Study Planner",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "দৈনিক লক্ষ্য ও রুটিন ব্যবস্থাপনা"
                                } else {
                                    "Daily goals and routine tracker"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("study_planner_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back",
                                tint = colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.background
                    )
                )
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Illustrated Progress Hero Card
                item(key = "planner_progress_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_tool_planner),
                                    contentDescription = if (isBengali) "পড়াশোনার পরিকল্পনা" else "Study Planner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isBengali) "আজকের অগ্রগতি" else "Today's Progress",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp
                                        ),
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBengali) {
                                            if (totalCount > 0 && completedCount == totalCount) {
                                                "দারুণ! আজকের সব লক্ষ্য সম্পন্ন হয়েছে"
                                            } else {
                                                "${completedCount.toBengaliDigits()} / ${totalCount.toBengaliDigits()}টি লক্ষ্য সম্পন্ন"
                                            }
                                        } else {
                                            if (totalCount > 0 && completedCount == totalCount) {
                                                "Great! All daily goals completed"
                                            } else {
                                                "$completedCount / $totalCount tasks completed"
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (percent == 100) CorrectGreen.copy(alpha = 0.14f)
                                    else colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (isBengali) "${percent.toBengaliDigits()}%" else "$percent%",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = if (percent == 100) CorrectGreen else colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            // Clean capsule progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(animatedProgress)
                                        .clip(CircleShape)
                                        .background(if (percent == 100) CorrectGreen else colorScheme.primary)
                                )
                            }
                        }
                    }
                }

                // Add New Goal Composer Card
                item(key = "planner_composer") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newTaskText,
                                    onValueChange = { newTaskText = it },
                                    placeholder = {
                                        Text(
                                            text = if (isBengali) "নতুন পড়ার লক্ষ্য লিখুন..." else "Add a new study goal...",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colorScheme.primary,
                                        unfocusedBorderColor = colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("new_task_input"),
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        val trimmed = newTaskText.trim()
                                        if (trimmed.isNotEmpty()) {
                                            tasks = listOf(
                                                StudyTask(
                                                    id = nextTaskId++,
                                                    title = trimmed,
                                                    subject = selectedSubjectTag,
                                                    isDone = false
                                                )
                                            ) + tasks
                                            newTaskText = ""
                                        }
                                    },
                                    enabled = newTaskText.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colorScheme.primary,
                                        contentColor = colorScheme.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("add_task_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = if (isBengali) "যোগ করুন" else "Add",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Subject Tag Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                subjectTags.forEach { tag ->
                                    val selected = selectedSubjectTag == tag
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = if (selected) BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.45f)) else null,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { selectedSubjectTag = tag }
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.5.sp
                                            ),
                                            color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Title
                item(key = "planner_list_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBengali) "আজকের পড়ার তালিকা" else "Today's Study List",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = if (isBengali) {
                                "মোট ${totalCount.toBengaliDigits()}টি"
                            } else {
                                "$totalCount total"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (tasks.isEmpty()) {
                    item(key = "planner_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "এখনো কোনো লক্ষ্য যোগ করা হয়নি" else "No study goals yet",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBengali) {
                                        "উপরে নতুন পড়ার লক্ষ্য লিখে আপনার দৈনিক রুটিন সাজান।"
                                    } else {
                                        "Add a study goal above to plan your day."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(tasks, key = { it.id }) { task ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (task.isDone) {
                                CorrectGreen.copy(alpha = 0.06f)
                            } else {
                                colorScheme.surface
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (task.isDone) {
                                    CorrectGreen.copy(alpha = 0.45f)
                                } else {
                                    colorScheme.outlineVariant.copy(alpha = 0.65f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    tasks = tasks.map {
                                        if (it.id == task.id) it.copy(isDone = !it.isDone) else it
                                    }
                                }
                                .testTag("task_item_${task.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Clean custom circular check toggle
                                Surface(
                                    shape = CircleShape,
                                    color = if (task.isDone) CorrectGreen else Color.Transparent,
                                    border = BorderStroke(
                                        width = 1.8.dp,
                                        color = if (task.isDone) CorrectGreen else colorScheme.outline
                                    ),
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    if (task.isDone) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.5.sp,
                                            textDecoration = if (task.isDone) TextDecoration.LineThrough else null
                                        ),
                                        color = if (task.isDone) colorScheme.onSurfaceVariant else colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (task.isDone) {
                                            CorrectGreen.copy(alpha = 0.12f)
                                        } else {
                                            colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        }
                                    ) {
                                        Text(
                                            text = task.subject,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = if (task.isDone) CorrectGreen else colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { tasks = tasks.filter { it.id != task.id } },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = if (isBengali) "মুছে ফেলুন" else "Delete",
                                        tint = WrongRed.copy(alpha = 0.78f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
