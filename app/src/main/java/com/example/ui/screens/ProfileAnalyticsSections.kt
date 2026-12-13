package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AcademicClass
import com.example.data.model.AcademicClassProvider
import com.example.data.model.AssessmentMode
import com.example.data.model.BadgeCategory
import com.example.data.model.BadgeItem
import com.example.data.model.StudentProfile
import com.example.data.model.SubjectCode
import com.example.data.model.SubjectItem
import com.example.data.model.getTitle
import com.example.data.model.toBengaliDigits as toBengaliDigitsStr
import com.example.ui.components.AchievementBadgeCard
import com.example.ui.components.ProgressVisualizationCard
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.StreamHelper
import com.example.util.formatCompactNumber
import java.util.Calendar

@DrawableRes
private fun profileSubjectDrawableRes(code: SubjectCode): Int = when (code) {
    SubjectCode.BENGALI -> R.drawable.img_subject_bengali
    SubjectCode.ENGLISH -> R.drawable.img_subject_english
    SubjectCode.MATHEMATICS -> R.drawable.img_subject_math
    SubjectCode.PHYSICAL_SCIENCE -> R.drawable.img_subject_physics
    SubjectCode.LIFE_SCIENCE -> R.drawable.img_subject_biology
    SubjectCode.HISTORY -> R.drawable.img_subject_history
    SubjectCode.GEOGRAPHY -> R.drawable.img_subject_geography
    else -> R.drawable.img_subject_books
}

/**
 * Shared SaaS Card container for Profile sub-sections.
 * Uses crisp hairline border and Material 3 surface tokens for both Light and Dark themes.
 */
@Composable
internal fun SaaSProfileCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.5.dp,
        modifier = cardModifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
internal fun SaaSSectionHeader(
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    badgeColor: Color = PrimaryIndigo
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// =========================================================================
// TAB 1: OVERVIEW (Executive Readiness, Class Switcher, Weekly Habit, Quick Hub)
// =========================================================================
internal fun LazyListScope.profileOverviewItems(
    viewModel: DeshExamViewModel,
    profile: StudentProfile,
    subjects: List<SubjectItem>,
    availableClasses: List<AcademicClass>,
    normalizedClassId: String,
    isUnder13: Boolean,
    isBengali: Boolean,
    onSelectTab: (ProfileSubTab) -> Unit
) {
    // 1. Exam Readiness & Core Metrics Bento Card
    item(key = "overview_readiness") {
        val readiness = profile.examReadinessPercentage.coerceIn(0, 100)
        val statusColor = when {
            readiness >= 80 -> CorrectGreen
            readiness >= 55 -> PrimaryIndigo
            else -> TertiaryAmber
        }
        val statusText = when {
            readiness >= 80 -> if (isBengali) "উচ্চ প্রস্তুতি" else "High Readiness"
            readiness >= 55 -> if (isBengali) "সঠিক পথে" else "On Track"
            else -> if (isBengali) "শুরু হচ্ছে" else "Building Up"
        }

        SaaSProfileCard {
            SaaSSectionHeader(
                title = if (isBengali) "সার্বিক প্রস্তুতি বিশ্লেষণ" else "Preparation Analytics",
                subtitle = if (isBengali) "কুইজ, মক টেস্ট ও নির্ভুলতার সমন্বিত সূচক" else "Combined score from quizzes & mock tests",
                badgeText = statusText,
                badgeColor = statusColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        strokeWidth = 6.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    CircularProgressIndicator(
                        progress = { (readiness / 100f).coerceIn(0.04f, 1f) },
                        color = statusColor,
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isBengali) "${toBengaliDigits(readiness)}%" else "$readiness%",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isBengali) "প্রস্তুতি" else "Ready",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when {
                            readiness >= 80 -> if (isBengali) "আপনার প্রস্তুতি দারুণ! নিয়মিত মক টেস্ট দিয়ে ধারাবাহিকতা ধরে রাখুন।" else "Strong preparation! Keep taking mock tests to stay sharp."
                            readiness >= 55 -> if (isBengali) "ভালো অগ্রগতি হচ্ছে। দুর্বল অধ্যায়গুলোতে আরও একটু মনোযোগ দিন।" else "Solid progress. Focus on weaker topics to boost your score."
                            else -> if (isBengali) "প্রতিদিন অন্তত একটি কুইজ ও রিভিশন সেট সম্পূর্ণ করলে দ্রুত উন্নতি হবে।" else "Complete a daily quiz and revision set to accelerate readiness."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectTab(ProfileSubTab.SCORE_TRACKER) }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isBengali) "বিস্তারিত স্কোর রিপোর্ট দেখুন" else "View detailed score report",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryIndigo
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = PrimaryIndigo,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 2x2 Clean SaaS Metric Grid
            val studyHours = ((profile.totalQuestionsAnswered * 1.8) / 60.0).toInt().coerceAtLeast(
                (profile.todayStudyMinutes / 60).coerceAtLeast(0)
            )
            val mockTestsCount = profile.subjectMockScores.size

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val solvedVal = formatCompactNumber(profile.totalQuestionsAnswered)
                    SaaSMetricTile(
                        label = if (isBengali) "সমাধানকৃত প্রশ্ন" else "Questions Solved",
                        value = if (isBengali) solvedVal.toBengaliDigitsStr() else solvedVal,
                        icon = Icons.Default.Quiz,
                        accent = PrimaryIndigo,
                        modifier = Modifier.weight(1f)
                    )
                    SaaSMetricTile(
                        label = if (isBengali) "সার্বিক নির্ভুলতা" else "Overall Accuracy",
                        value = if (isBengali) "${toBengaliDigits(profile.overallAccuracy)}%" else "${profile.overallAccuracy}%",
                        icon = Icons.Default.CheckCircle,
                        accent = CorrectGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SaaSMetricTile(
                        label = if (isBengali) "অধ্যয়ন সময়" else "Study Time",
                        value = if (isBengali) "${toBengaliDigits(studyHours)} ঘণ্টা" else "${studyHours}h",
                        icon = Icons.Default.Schedule,
                        accent = ExamCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SaaSMetricTile(
                        label = if (isBengali) "মক টেস্ট" else "Mock Tests",
                        value = if (isBengali) "${toBengaliDigits(mockTestsCount)} টি" else "$mockTestsCount",
                        icon = Icons.Default.AssignmentTurnedIn,
                        accent = TertiaryAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // 2. Active Class Workspace Switcher (strictly respects Under-13 Classes 5-7 policy)
    item(key = "overview_class_switcher") {
        SaaSProfileCard {
            SaaSSectionHeader(
                title = if (isBengali) "আপনার সক্রিয় শ্রেণি" else "Active Academic Class",
                subtitle = if (isUnder13) {
                    if (isBengali) "১৩ বছরের কম শিক্ষার্থীদের জন্য ৫ম–৭ম শ্রেণি" else "Classes 5–7 available for under-13 learners"
                } else {
                    if (isBengali) "পশ্চিমবঙ্গ পর্ষদ পাঠ্যক্রম অনুযায়ী শ্রেণি পরিবর্তন করুন" else "Switch WBBSE class workspace anytime"
                },
                badgeText = if (isBengali) "পর্ষদ" else "WBBSE",
                badgeColor = PrimaryIndigo
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableClasses.forEach { cls ->
                    val isSelected = cls.id == normalizedClassId
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (!isSelected) {
                                    viewModel.switchActiveExamClass(cls.id)
                                }
                            }
                            .testTag("profile_class_chip_${cls.classNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = AcademicClassProvider.getBengaliClassShortBadge(cls.classNumber),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. Weekly Study Consistency & Streak Shield Card
    item(key = "overview_weekly_habit") {
        val calendar = Calendar.getInstance()
        val currentDayIdx = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        val completedBeforeToday = if (profile.todayStreakGoalMet) {
            (profile.currentStreak - 1).coerceAtLeast(0)
        } else {
            profile.currentStreak
        }
        val dayLabels = if (isBengali) {
            listOf("সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি", "রবি")
        } else {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        }
        val days = dayLabels.mapIndexed { idx, label ->
            val isToday = idx == currentDayIdx
            val isDone = when {
                isToday -> profile.todayStreakGoalMet
                idx < currentDayIdx -> (currentDayIdx - idx) <= completedBeforeToday
                else -> false
            }
            Triple(label, isToday, isDone)
        }
        val completedCount = days.count { it.third }

        SaaSProfileCard {
            SaaSSectionHeader(
                title = if (isBengali) "সাপ্তাহিক অধ্যয়ন ধারাবাহিকতা" else "Weekly Consistency",
                subtitle = if (isBengali) {
                    "এই সপ্তাহে ${toBengaliDigits(completedCount)}/৭ দিন সম্পন্ন • সেরা স্ট্রিক ${toBengaliDigits(profile.bestStreak)} দিন"
                } else {
                    "$completedCount/7 days completed • Best streak ${profile.bestStreak}d"
                },
                badgeText = if (isBengali) "${toBengaliDigits(profile.currentStreak)} দিন স্ট্রিক" else "${profile.currentStreak}d Streak",
                badgeColor = ExamFlame
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEach { (label, isToday, isDone) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (isToday) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isDone -> PrimaryIndigo
                                        isToday -> PrimaryIndigo.copy(alpha = 0.12f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = if (isToday) 1.5.dp else 0.dp,
                                    color = if (isToday) PrimaryIndigo else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isDone -> Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                isToday -> Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = ExamFlame,
                                    modifier = Modifier.size(18.dp)
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = PrimaryIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBengali) "স্ট্রিক শিল্ড: ${toBengaliDigits(profile.streakShields)} টি" else "Streak Shields: ${profile.streakShields}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (isBengali) "${profile.streakMultiplier.toString().toBengaliDigitsStr()}x পয়েন্ট" else "${profile.streakMultiplier}x XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CorrectGreen
                    )
                }
            }
        }
    }

    // 4. Compact Quick Shortcuts (Bookmarks & Weakness Insight — no duplicates with KPI strip)
    item(key = "overview_quick_hub") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SaaSQuickHubTile(
                title = if (isBengali) "সংরক্ষিত বুকমার্ক" else "Bookmarks",
                subtitle = if (isBengali) "গুরুত্বপূর্ণ প্রশ্ন" else "Saved questions",
                icon = Icons.Default.Bookmarks,
                accent = PrimaryIndigo,
                onClick = { viewModel.navigateTo(AppScreen.BOOKMARK_HUB) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_hub_bookmarks")
            )
            SaaSQuickHubTile(
                title = if (isBengali) "দুর্বলতা বিশ্লেষণ" else "Weakness Insight",
                subtitle = if (isBengali) "স্মার্ট রিভিশন" else "Smart revision",
                icon = Icons.Default.Insights,
                accent = WrongRed,
                onClick = { viewModel.navigateTo(AppScreen.WEAKNESS_INSIGHT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_hub_weakness")
            )
        }
    }
}

// =========================================================================
// TAB 2: SCORE TRACKER
// =========================================================================
internal fun LazyListScope.profileScoreTrackerItems(
    viewModel: DeshExamViewModel,
    profile: StudentProfile,
    subjects: List<SubjectItem>,
    classLabel: String,
    isBengali: Boolean
) {
    item(key = "score_trend_card") {
        ProgressVisualizationCard(
            isBengali = isBengali,
            subjects = subjects,
            activeClassName = classLabel
        )
    }

    // Dynamic Priority Focus Areas from user's actual active-class subjects
    item(key = "score_weak_areas") {
        val prioritySubjects = remember(subjects) {
            subjects.sortedBy { it.masteryPercentage }.take(3)
        }

        SaaSProfileCard {
            SaaSSectionHeader(
                title = if (isBengali) "অগ্রাধিকার রিভিশন ক্ষেত্র" else "Priority Focus Areas",
                subtitle = if (isBengali) "আপনার বর্তমান শ্রেণির বিষয়ভিত্তিক দক্ষতা অনুযায়ী" else "Based on your current class performance",
                badgeText = if (isBengali) "${toBengaliDigits(prioritySubjects.size)} টি বিষয়" else "${prioritySubjects.size} Subjects",
                badgeColor = WrongRed
            )

            if (prioritySubjects.isEmpty()) {
                Text(
                    text = if (isBengali) "বিষয়ভিত্তিক বিশ্লেষণ দেখতে একটি কুইজ বা মক টেস্ট দিন।" else "Take a quiz or mock test to unlock subject analytics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                prioritySubjects.forEach { subject ->
                    val subjectTitle = subject.getTitle(isBengali).ifBlank { subject.name }
                    val mastery = subject.masteryPercentage.coerceIn(0, 100)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = subjectTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isBengali) {
                                        "দক্ষতা: ${toBengaliDigits(mastery)}% • ${toBengaliDigits(subject.completedChapters)}/${toBengaliDigits(subject.totalChapters)} অধ্যায়"
                                    } else {
                                        "Mastery: $mastery% • ${subject.completedChapters}/${subject.totalChapters} chapters"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            OutlinedButton(
                                onClick = { viewModel.openSubjectDetailById(subject.id) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 38.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "রিভিশন" else "Revise",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryIndigo
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.startAssessment(
                        AssessmentMode.WEAK_AREA,
                        null,
                        if (isBengali) "দুর্বল বিষয় রিভিশন" else "Weak Area Revision"
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_weak_area_practice_btn")
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBengali) "দুর্বল ক্ষেত্র প্র্যাকটিস শুরু করুন" else "Start Weak Area Practice",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    // Speed & Precision Diagnostic
    item(key = "score_precision_card") {
        SaaSProfileCard {
            SaaSSectionHeader(
                title = if (isBengali) "গতি ও নির্ভুলতা সংক্ষিপ্তসার" else "Speed & Precision Summary"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SaaSMetricTile(
                    label = if (isBengali) "সার্বিক নির্ভুলতা" else "Accuracy",
                    value = if (isBengali) "${toBengaliDigits(profile.overallAccuracy)}%" else "${profile.overallAccuracy}%",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accent = CorrectGreen,
                    modifier = Modifier.weight(1f)
                )
                SaaSMetricTile(
                    label = if (isBengali) "আজকের অধ্যয়ন" else "Today's Study",
                    value = if (isBengali) "${toBengaliDigits(profile.todayStudyMinutes)} মি." else "${profile.todayStudyMinutes}m",
                    icon = Icons.Default.Timer,
                    accent = PrimaryIndigo,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// =========================================================================
// TAB 3: SUBJECT MASTERY
// =========================================================================
internal fun LazyListScope.profileSubjectMasteryItems(
    viewModel: DeshExamViewModel,
    profile: StudentProfile,
    subjects: List<SubjectItem>,
    boardLabel: String,
    classLabel: String,
    isBengali: Boolean
) {
    item(key = "subject_mastery_card") {
        SaaSProfileCard {
            SaaSSectionHeader(
                title = if (isBengali) "$classLabel — বিষয়ভিত্তিক দক্ষতা" else "$classLabel — Subject Mastery",
                subtitle = if (isBengali) "প্রতিটি বিষয়ে ট্যাপ করে অধ্যায়ভিত্তিক অগ্রগতি দেখুন" else "Tap any subject to inspect chapter progress",
                badgeText = boardLabel,
                badgeColor = PrimaryIndigo
            )

            if (subjects.isEmpty()) {
                Text(
                    text = if (isBengali) "এই শ্রেণির কোনো বিষয় পাওয়া যায়নি।" else "No subjects loaded for this class.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                subjects.forEach { subject ->
                    val subjectTitle = subject.getTitle(isBengali).ifBlank {
                        subject.name.ifBlank {
                            if (isBengali) subject.code.subjectNameBengali else subject.code.subjectNameEnglish
                        }
                    }
                    val subjectColor = if (subject.colorHex != 0L) Color(subject.colorHex) else Color(subject.code.colorHex)
                    val displayMastery = when {
                        subject.masteryPercentage > 0 -> subject.masteryPercentage
                        subject.completedChapters > 0 && subject.totalChapters > 0 ->
                            ((subject.completedChapters.toFloat() / subject.totalChapters) * 100).toInt()
                        else -> 0
                    }

                    var isExpanded by remember(subject.id) { mutableStateOf(false) }

                    val statusBadge = when {
                        displayMastery >= 85 -> if (isBengali) "মাস্টার" else "Master"
                        displayMastery >= 70 -> if (isBengali) "উন্নত" else "Strong"
                        displayMastery >= 45 -> if (isBengali) "মধ্যম" else "Steady"
                        else -> if (isBengali) "শুরু" else "Start"
                    }
                    val badgeColor = when {
                        displayMastery >= 85 -> CorrectGreen
                        displayMastery >= 70 -> PrimaryIndigo
                        displayMastery >= 45 -> TertiaryAmber
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isExpanded) subjectColor.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (isExpanded) subjectColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { isExpanded = !isExpanded }
                            .testTag("subject_mastery_card_${subject.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = profileSubjectDrawableRes(subject.code)),
                                        contentDescription = subjectTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Column {
                                        Text(
                                            text = subjectTitle,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (subject.stream.isNotBlank() && subject.stream != "all") {
                                            Text(
                                                text = StreamHelper.getFormattedStreamLabel(subject.stream, isBengali),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = subjectColor
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = badgeColor.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = statusBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isBengali) "${toBengaliDigits(displayMastery)}%" else "$displayMastery%",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { (displayMastery / 100f).coerceIn(0.02f, 1f) },
                                color = subjectColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = if (isBengali) "অধ্যায় সম্পন্ন" else "Chapters",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (isBengali) {
                                                    "${toBengaliDigits(subject.completedChapters)} / ${toBengaliDigits(subject.totalChapters)}"
                                                } else {
                                                    "${subject.completedChapters} / ${subject.totalChapters}"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = if (isBengali) "দক্ষতার হার" else "Mastery Rate",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (isBengali) "${toBengaliDigits(displayMastery)}%" else "$displayMastery%",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = subjectColor
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.openSubjectDetailById(subject.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                    ) {
                                        Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isBengali) "অধ্যায় ও অনুশীলন খুলুন" else "Open Subject & Chapters",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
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

// =========================================================================
// TAB 4: BADGES & TROPHY CABINET
// =========================================================================
internal fun LazyListScope.profileBadgesItems(
    viewModel: DeshExamViewModel,
    badges: List<BadgeItem>,
    badgeFilter: String,
    onBadgeFilterChange: (String) -> Unit,
    selectedCategoryFilter: BadgeCategory,
    onCategoryFilterChange: (BadgeCategory) -> Unit,
    isBengali: Boolean,
    onSelectBadge: (BadgeItem) -> Unit
) {
    val unlockedCount = badges.count { it.isUnlocked }
    val totalXpFromBadges = badges.filter { it.isUnlocked }.sumOf { it.xpReward }

    item(key = "badges_header") {
        SaaSProfileCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isBengali) "অর্জিত মেডেল ও ট্রফি" else "Achievements & Badges",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBengali) {
                            "${toBengaliDigits(unlockedCount)} / ${toBengaliDigits(badges.size)} আনলক • +${formatCompactNumber(totalXpFromBadges)} XP"
                        } else {
                            "$unlockedCount / ${badges.size} unlocked • +${formatCompactNumber(totalXpFromBadges)} XP"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                CircularProgressIndicator(
                    progress = { if (badges.isNotEmpty()) unlockedCount.toFloat() / badges.size else 0f },
                    color = TertiaryAmber,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.size(38.dp),
                    strokeWidth = 4.dp
                )
            }

            OutlinedButton(
                onClick = { viewModel.navigateTo(AppScreen.BADGES) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GridView,
                    contentDescription = null,
                    tint = PrimaryIndigo,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBengali) "পূর্ণাঙ্গ মেডেল গ্যালারি দেখুন" else "View Full Trophy Gallery",
                    color = PrimaryIndigo,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Status filter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to (if (isBengali) "সব (${toBengaliDigits(badges.size)})" else "All (${badges.size})"),
                    "EARNED" to (if (isBengali) "অর্জিত (${toBengaliDigits(unlockedCount)})" else "Earned ($unlockedCount)"),
                    "LOCKED" to (if (isBengali) "বাকি (${toBengaliDigits(badges.size - unlockedCount)})" else "Locked (${badges.size - unlockedCount})")
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = badgeFilter == key,
                        onClick = { onBadgeFilterChange(key) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Category filter row (horizontally scrollable so labels never squash)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    BadgeCategory.ALL to (if (isBengali) "সকল" else "All"),
                    BadgeCategory.ACCURACY to (if (isBengali) "নির্ভুলতা" else "Accuracy"),
                    BadgeCategory.CONSISTENCY to (if (isBengali) "ধারাবাহিকতা" else "Streak"),
                    BadgeCategory.TIME to (if (isBengali) "সময় সাধনা" else "Time"),
                    BadgeCategory.MASTERY to (if (isBengali) "মাস্টারি" else "Mastery"),
                    BadgeCategory.EXAM to (if (isBengali) "পরীক্ষা" else "Exam")
                ).forEach { (cat, label) ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat,
                        onClick = { onCategoryFilterChange(cat) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }

    val filteredBadges = badges.filter { badge ->
        val matchesStatus = when (badgeFilter) {
            "EARNED" -> badge.isUnlocked
            "LOCKED" -> !badge.isUnlocked
            else -> true
        }
        val matchesCategory = selectedCategoryFilter == BadgeCategory.ALL || badge.category == selectedCategoryFilter
        matchesStatus && matchesCategory
    }

    if (filteredBadges.isEmpty()) {
        item(key = "badges_empty") {
            SaaSProfileCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = if (isBengali) "এই ফিল্টারে কোনো ব্যাজ পাওয়া যায়নি" else "No badges match this filter",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        items(filteredBadges, key = { it.id }) { badge ->
            AchievementBadgeCard(
                badge = badge,
                isBengali = isBengali,
                onClick = { onSelectBadge(badge) }
            )
        }
    }
}

// =========================================================================
// SHARED MINI BENTO TILES
// =========================================================================
@Composable
private fun SaaSMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SaaSQuickHubTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
