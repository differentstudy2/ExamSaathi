package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LeaderboardStudent
import com.example.data.model.SubjectItem
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppPrimaryButton
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.ExamCyan
import com.example.ui.theme.ExamGold
import com.example.ui.theme.PrimaryIndigo
import com.example.util.WestBengalData
import com.example.util.formatCompactNumber

@Composable
internal fun DistrictSchoolFilterSheet(
    districts: List<String>,
    schools: List<String>,
    selectedDistrict: String?,
    selectedSchool: String?,
    isBengali: Boolean,
    onSelectDistrict: (String?) -> Unit,
    onSelectSchool: (String?) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeSection by remember(selectedDistrict) {
        mutableIntStateOf(if (selectedDistrict != null && schools.isNotEmpty()) 1 else 0)
    }

    val filteredDistricts = remember(districts, searchQuery) {
        if (searchQuery.isBlank()) districts
        else districts.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
    }
    val filteredSchools = remember(schools, searchQuery) {
        if (searchQuery.isBlank()) schools
        else schools.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("leaderboard_location_filter_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBengali) "জেলা ও স্কুল ফিল্টার" else "District & School Filter",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (selectedDistrict != null || selectedSchool != null) {
                TextButton(
                    onClick = {
                        onReset()
                        onDismiss()
                    }
                ) {
                    Text(
                        text = if (isBengali) "সব রিসেট" else "Reset All",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Switch between District and School tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeSection == 0,
                onClick = {
                    activeSection = 0
                    searchQuery = ""
                },
                label = {
                    Text(
                        text = if (isBengali) "জেলা${selectedDistrict?.let { " ($it)" } ?: ""}" else "District${selectedDistrict?.let { " ($it)" } ?: ""}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = activeSection == 1,
                onClick = {
                    activeSection = 1
                    searchQuery = ""
                },
                enabled = schools.isNotEmpty(),
                label = {
                    Text(
                        text = if (isBengali) "স্কুল${selectedSchool?.let { " ✓" } ?: ""}" else "School${selectedSchool?.let { " ✓" } ?: ""}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = if (activeSection == 0) {
                        if (isBengali) "জেলার নাম খুঁজুন..." else "Search district..."
                    } else {
                        if (isBengali) "স্কুলের নাম খুঁজুন..." else "Search school..."
                    }
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (activeSection == 0) {
                item {
                    LocationOptionRow(
                        label = if (isBengali) "পশ্চিমবঙ্গের সমস্ত জেলা" else "All Districts",
                        isSelected = selectedDistrict == null,
                        onClick = {
                            onSelectDistrict(null)
                            onDismiss()
                        }
                    )
                }
                items(filteredDistricts) { dist ->
                    LocationOptionRow(
                        label = dist,
                        isSelected = selectedDistrict == dist,
                        onClick = {
                            onSelectDistrict(dist)
                            onDismiss()
                        }
                    )
                }
            } else {
                item {
                    LocationOptionRow(
                        label = if (isBengali) "সমস্ত স্কুল" else "All Schools",
                        isSelected = selectedSchool == null,
                        onClick = {
                            onSelectSchool(null)
                            onDismiss()
                        }
                    )
                }
                items(filteredSchools) { sch ->
                    LocationOptionRow(
                        label = sch,
                        isSelected = selectedSchool == sch,
                        onClick = {
                            onSelectSchool(sch)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) PrimaryIndigo.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = if (isSelected) BorderStroke(1.2.dp, PrimaryIndigo) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PrimaryIndigo,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun StudentComparisonBottomSheet(
    student: LeaderboardStudent,
    currentUser: LeaderboardStudent?,
    subjects: List<SubjectItem>,
    isBengali: Boolean,
    onChallenge: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("student_comparison_sheet"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                val firstNameOnly = com.example.util.ExamSaathiConfig.toLeaderboardFirstName(student.name)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PrimaryIndigo.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = firstNameOnly.trim().take(1).ifBlank { "S" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = PrimaryIndigo
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = firstNameOnly,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val studentLocationText = listOf(student.school, student.district)
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                        .ifBlank { if (isBengali) "পশ্চিমবঙ্গ" else "West Bengal" }
                    Text(
                        text = studentLocationText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = if (isBengali) "বন্ধ করুন" else "Close")
            }
        }

        // Compact Overview Stats Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniStatChip(
                label = "XP",
                value = formatCompactNumber(student.xp),
                tint = PrimaryIndigo,
                modifier = Modifier.weight(1f)
            )
            MiniStatChip(
                label = if (isBengali) "মক স্কোর" else "Mock",
                value = "${student.mockScore}/${student.mockTotal}",
                tint = CorrectGreen,
                modifier = Modifier.weight(1f)
            )
            MiniStatChip(
                label = if (isBengali) "সঠিকতা" else "Accuracy",
                value = "${student.accuracy}%",
                tint = Color(0xFFD97706),
                modifier = Modifier.weight(1f)
            )
            MiniStatChip(
                label = if (isBengali) "স্ট্রিক" else "Streak",
                value = if (isBengali) "${student.streak} দিন" else "${student.streak}d",
                tint = Color(0xFFEA580C),
                modifier = Modifier.weight(1f)
            )
        }

        if (subjects.isNotEmpty()) {
            Text(
                text = if (isBengali) "বিষয়ভিত্তিক স্কোর তুলনা:" else "Subject Score Comparison:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    subjects.take(7).forEach { subj ->
                        val opponentScore = resolveSubjectScore(student, subj.id)
                        val myScore = currentUser?.let { resolveSubjectScore(it, subj.id) } ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Color(subj.colorHex))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBengali) subj.nameBengali else subj.nameEnglish,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!student.isCurrentUser) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = PrimaryIndigo.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (isBengali) "আপনি: $myScore" else "You: $myScore",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PrimaryIndigo,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CorrectGreen.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "$opponentScore/90",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CorrectGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!student.isCurrentUser) {
            Button(
                onClick = onChallenge,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("challenge_opponent_btn")
            ) {
                Icon(Icons.Default.SportsKabaddi, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBengali) "১v১ লাইভ চ্যালেঞ্জ দিন" else "Challenge 1v1",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun AllSubjectsComparisonDialog(
    subjects: List<SubjectItem>,
    currentUser: LeaderboardStudent?,
    allStudents: List<LeaderboardStudent>,
    isBengali: Boolean,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isBengali) "বন্ধ করুন" else "Close",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Assessment,
                    contentDescription = null,
                    tint = PrimaryIndigo,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBengali) "সব বিষয়ের তুলনামূলক বিশ্লেষণ" else "All Subjects Analysis",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(subjects) { subj ->
                    val myScore = currentUser?.let { resolveSubjectScore(it, subj.id) } ?: 0
                    val scores = allStudents.map { resolveSubjectScore(it, subj.id) }
                    val topScore = scores.maxOrNull()?.coerceAtLeast(myScore) ?: 90
                    val avgScore = if (scores.isNotEmpty()) scores.average().toInt() else 65
                    val subjColor = Color(subj.colorHex)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, subjColor.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(subjColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBengali) subj.nameBengali else subj.nameEnglish,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isBengali) "আপনি: $myScore • শীর্ষ: $topScore" else "You: $myScore • Top: $topScore",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = subjColor
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (myScore / 90f).coerceIn(0f, 1f) },
                                color = subjColor,
                                trackColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (myScore >= 75) {
                                        if (isBengali) "শক্তিশালী প্রস্তুতি" else "Strong performance"
                                    } else {
                                        if (isBengali) "আরও অনুশীলনের সুযোগ" else "Room to grow"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (myScore >= 75) CorrectGreen else Color(0xFFD97706)
                                )
                                Text(
                                    text = if (isBengali) "গড়: $avgScore/৯০" else "Avg: $avgScore/90",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
internal fun ShareRankCardDialog(
    student: LeaderboardStudent,
    rank: Int,
    metricLabel: String,
    metricValue: String,
    percentile: Double,
    categoryTitle: String,
    isBengali: Boolean,
    onClose: () -> Unit,
    onShare: (String) -> Unit
) {
    val shareText = if (isBengali) {
        buildString {
            append("ExamSaathi প্র্যাকটিস মেধা তালিকায় আমার অবস্থান!\n")
            append("বিভাগ: $categoryTitle\n")
            append("র‍্যাঙ্ক: #${rank.toBengaliDigits()}\n")
            append("$metricLabel: $metricValue\n")
            append("স্কুল: ${student.school}, ${student.district}\n\n")
            append("তুমিও নিয়মিত মক টেস্ট দিয়ে প্রস্তুতি যাচাই করো ExamSaathi অ্যাপে!")
        }
    } else {
        buildString {
            append("My ExamSaathi Practice Leaderboard Rank!\n")
            append("Category: $categoryTitle\n")
            append("Rank: #$rank\n")
            append("$metricLabel: $metricValue\n")
            append("School: ${student.school}, ${student.district}\n\n")
            append("Practice daily mock tests on ExamSaathi!")
        }
    }

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            Button(
                onClick = {
                    onShare(shareText)
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamGold,
                    contentColor = Color(0xFF1E1B2E)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBengali) "শেয়ার করুন" else "Share",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text(if (isBengali) "বন্ধ করুন" else "Close")
            }
        },
        title = {
            Text(
                text = if (isBengali) "প্র্যাকটিস র‍্যাঙ্ক কার্ড" else "Practice Rank Card",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
                border = BorderStroke(1.5.dp, ExamGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF1E1B4B))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = ExamGold,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "EXAMSAATHI • PRACTICE RANK CARD",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = ExamGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = com.example.util.ExamSaathiConfig.toLeaderboardFirstName(student.name),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        val certLocation = listOf(student.school, student.district)
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { if (isBengali) "পশ্চিমবঙ্গ" else "West Bengal" }
                        Text(
                            text = certLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(
                            color = ExamGold.copy(alpha = 0.35f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RankCardStat(
                                label = if (isBengali) "র‍্যাঙ্ক" else "Rank",
                                value = "#$rank",
                                color = ExamGold
                            )
                            RankCardStat(
                                label = metricLabel,
                                value = metricValue,
                                color = Color.White
                            )
                            RankCardStat(
                                label = if (isBengali) "পার্সেন্টাইল" else "Percentile",
                                value = "${percentile}%",
                                color = ExamCyan
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun RankCardStat(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = color
        )
    }
}

internal fun resolveSubjectScore(student: LeaderboardStudent, subjectId: String): Int {
    val direct = student.subjectMockScores[subjectId]
    if (direct != null && direct > 0) return direct.coerceIn(0, 90)
    // Graceful fallback when Firestore student hasn't recorded per-subject breakdown yet
    return student.mockScore.coerceIn(0, 90)
}

/**
 * Compact just-in-time bottom sheet for setting the student's District & School
 * directly from the Leaderboard (without bloating initial onboarding).
 */
@Composable
internal fun LeaderboardLocationSetupSheet(
    initialDistrict: String,
    initialSchool: String,
    districts: List<String>,
    isBengali: Boolean,
    onSave: (district: String, school: String) -> Unit,
    onDismiss: () -> Unit
) {
    var districtQuery by remember { mutableStateOf("") }
    var selectedDistrict by remember(initialDistrict) { mutableStateOf(initialDistrict.trim()) }
    var schoolName by remember(initialSchool) { mutableStateOf(initialSchool.trim()) }

    val filteredDistricts = remember(districts, districtQuery) {
        val q = districtQuery.trim()
        if (q.isBlank()) districts
        else districts.filter { it.contains(q, ignoreCase = true) }
    }

    val suggestedSchools = remember(selectedDistrict) {
        if (selectedDistrict.isBlank()) emptyList()
        else WestBengalData.getSchoolsForDistrict(selectedDistrict)
    }

    val canSave = selectedDistrict.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBengali) "আপনার জেলা ও স্কুল" else "Your District & School",
                    style = AppDesign.Text.Title,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBengali) {
                        "জেলা ও স্কুলভিত্তিক লিডারবোর্ডে আপনার অবস্থান দেখুন"
                    } else {
                        "Join your District & School leaderboard rankings"
                    },
                    style = AppDesign.Text.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(AppDesign.Spacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = if (isBengali) "বন্ধ করুন" else "Close"
                )
            }
        }

        // District Search + Selectable Chips
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isBengali) "১. জেলা নির্বাচন করুন" else "1. Select District",
                style = AppDesign.Text.BodyBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = districtQuery,
                onValueChange = { districtQuery = it },
                placeholder = {
                    Text(
                        text = if (isBengali) "জেলার নাম খুঁজুন..." else "Search district...",
                        style = AppDesign.Text.Caption
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (districtQuery.isNotBlank()) {
                        IconButton(onClick = { districtQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isBengali) "মুছুন" else "Clear",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = AppDesign.Text.Body,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leaderboard_setup_district_search")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredDistricts, key = { it }) { dist ->
                    val isSelected = dist == selectedDistrict
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedDistrict = dist },
                        label = {
                            Text(
                                text = dist,
                                style = AppDesign.Text.CaptionBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("leaderboard_setup_district_$dist")
                    )
                }
            }
        }

        // School input + optional suggestions from selected district
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isBengali) "২. স্কুলের নাম (ঐচ্ছিক)" else "2. School Name (Optional)",
                style = AppDesign.Text.BodyBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = schoolName,
                onValueChange = { if (it.length <= 80) schoolName = it },
                placeholder = {
                    Text(
                        text = if (isBengali) "আপনার স্কুলের নাম লিখুন..." else "Enter your school name...",
                        style = AppDesign.Text.Caption
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = AppDesign.Text.Body,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leaderboard_setup_school_input")
            )

            if (suggestedSchools.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(suggestedSchools.take(10), key = { it }) { school ->
                        val isSelected = school == schoolName
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { schoolName = school }
                        ) {
                            Text(
                                text = school,
                                style = AppDesign.Text.Caption,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        AppPrimaryButton(
            text = if (isBengali) "সংরক্ষণ করুন" else "Save Location",
            enabled = canSave,
            onClick = { onSave(selectedDistrict, schoolName) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("leaderboard_setup_save_btn")
        )

        Spacer(modifier = Modifier.height(6.dp))
    }
}

