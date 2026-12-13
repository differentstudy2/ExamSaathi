package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AssessmentMode
import com.example.data.model.toBengaliDigits
import com.example.ui.components.BossBattleCard
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DeshExamViewModel

@Composable
fun ChallengeArenaScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onStartChallenge: (AssessmentMode, String?, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.goBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val leaderboard = remember { viewModel.repository.getLeaderboard() }
    val friendChallenges = remember { viewModel.repository.getFriendChallenges() }
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("challenge_arena_screen")
    ) {
        ScreenHeaderBar(
            title = if (isBengali) "চ্যালেঞ্জ অ্যারেনা" else "Challenge Arena",
            subtitle = if (isBengali) "১ বনাম ১ লাইভ কুইজ ও বন্ধুদের সাথে চ্যালেঞ্জ" else "1v1 Live Quiz & Friend Challenges",
            isBengali = isBengali,
            showBackButton = true,
            onBack = { viewModel.goBack() }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Editorial Illustrated 1v1 Battle Hero Card
                item(key = "arena_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_tool_battle),
                                    contentDescription = if (isBengali) "লাইভ কুইজ যুদ্ধ" else "Live Quiz Battle",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = if (isBengali) "লাইভ ১ বনাম ১" else "Live 1v1",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isBengali) "৫টি প্রশ্ন • স্পিড রাউন্ড" else "5 Qs • Speed Round",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        text = if (isBengali) "বন্ধুদের সাথে সরাসরি অনুশীলন" else "Challenge Friends Directly",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colorScheme.onSurface
                                    )

                                    Text(
                                        text = if (isBengali) {
                                            "একই প্রশ্নে একসাথে উত্তর দিন — দ্রুত সঠিক উত্তরে অতিরিক্ত স্পিড বোনাস।"
                                        } else {
                                            "Answer the same questions together — faster accurate answers earn bonus points."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.MULTIPLAYER_BATTLE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorScheme.primary,
                                    contentColor = colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_1v1_battle_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SportsKabaddi,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBengali) "১ বনাম ১ চ্যালেঞ্জ শুরু করুন (+১৮০ পয়েন্ট)" else "Start 1v1 Challenge (+180 pts)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                // 2. Monochrome Segmented Tab Switcher
                item(key = "arena_tabs") {
                    val tabs = listOf(
                        Pair(Icons.Default.LocalFireDepartment, if (isBengali) "বস চ্যালেঞ্জ" else "Bosses"),
                        Pair(
                            Icons.Default.Groups,
                            if (isBengali) "বন্ধু (${friendChallenges.size.toBengaliDigits()})" else "Friends (${friendChallenges.size})"
                        ),
                        Pair(Icons.Default.EmojiEvents, if (isBengali) "র‍্যাংকিং" else "Rankings")
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tabs.forEachIndexed { index, (icon, label) ->
                                val isSelected = selectedTab == index
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) colorScheme.primary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedTab = index }
                                        .testTag("arena_tab_$index")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.5.sp
                                            ),
                                            color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Tab Content
                when (selectedTab) {
                    0 -> {
                        item(key = "boss_header") {
                            Text(
                                text = if (isBengali) "অধ্যায়ভিত্তিক বস চ্যালেঞ্জ" else "Chapter Boss Challenges",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurface
                            )
                        }

                        item(key = "boss_phy_1") {
                            BossBattleCard(
                                bossName = if (isBengali) "বায়ুমণ্ডল ও পরিবেশ চ্যালেঞ্জ (স্তর ৩)" else "Atmosphere Citadel (Tier 3)",
                                chapterTitle = if (isBengali) "ভৌত বিজ্ঞান • পরিবেশের জন্য ভাবনা" else "Physical Science • Concerns About Environment",
                                bossMaxHp = 1000,
                                bossCurrentHp = 1000,
                                playerMaxHp = 100,
                                playerCurrentHp = 100,
                                questionsCount = 8,
                                questionsCompleted = 0,
                                isBengali = isBengali,
                                isDefeated = false,
                                onStartBattle = {
                                    onStartChallenge(
                                        AssessmentMode.BOSS_BATTLE,
                                        "phy_ch1",
                                        if (isBengali) "অধ্যায় চ্যালেঞ্জ: পরিবেশের জন্য ভাবনা" else "Chapter Boss: Environment"
                                    )
                                }
                            )
                        }

                        item(key = "boss_phy_2") {
                            BossBattleCard(
                                bossName = if (isBengali) "রাসায়নিক গণনা চ্যালেঞ্জ (স্তর ৪)" else "Chemical Calculations Citadel (Tier 4)",
                                chapterTitle = if (isBengali) "ভৌত বিজ্ঞান • রাসায়নিক গণনা ও অম্ল" else "Physical Science • Chemical Calculations",
                                bossMaxHp = 1200,
                                bossCurrentHp = 1200,
                                playerMaxHp = 100,
                                playerCurrentHp = 100,
                                questionsCount = 10,
                                questionsCompleted = 0,
                                isBengali = isBengali,
                                isDefeated = false,
                                onStartBattle = {
                                    onStartChallenge(
                                        AssessmentMode.BOSS_BATTLE,
                                        "phy_ch2",
                                        if (isBengali) "অধ্যায় চ্যালেঞ্জ: রাসায়নিক গণনা" else "Chapter Boss: Chemical Calculations"
                                    )
                                }
                            )
                        }

                        item(key = "boss_bio_1") {
                            BossBattleCard(
                                bossName = if (isBengali) "জীবজগতের নিয়ন্ত্রণ চ্যালেঞ্জ" else "Control & Coordination Boss",
                                chapterTitle = if (isBengali) "জীবন বিজ্ঞান • জীবজগতের নিয়ন্ত্রণ" else "Life Science • Control & Coordination",
                                bossMaxHp = 1000,
                                bossCurrentHp = 0,
                                playerMaxHp = 100,
                                playerCurrentHp = 100,
                                questionsCount = 8,
                                questionsCompleted = 8,
                                isBengali = isBengali,
                                isDefeated = true,
                                onStartBattle = {
                                    onStartChallenge(
                                        AssessmentMode.BOSS_BATTLE,
                                        "bio_ch1",
                                        if (isBengali) "অধ্যায় চ্যালেঞ্জ: জীবজগতের নিয়ন্ত্রণ" else "Chapter Boss: Control & Coordination"
                                    )
                                }
                            )
                        }
                    }

                    1 -> {
                        items(friendChallenges) { challenge ->
                            val myScoreText = if (isBengali) challenge.myScore.toBengaliDigits() else challenge.myScore.toString()
                            val oppScoreText = if (isBengali) challenge.opponentScore.toBengaliDigits() else challenge.opponentScore.toString()

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colorScheme.surface,
                                border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                shadowElevation = 0.5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = challenge.opponentName.take(1),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = challenge.opponentName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${challenge.opponentSchool} • ${challenge.subjectName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = when (challenge.status) {
                                            "Won" -> CorrectGreen.copy(alpha = 0.14f)
                                            "Lost" -> WrongRed.copy(alpha = 0.14f)
                                            else -> ExamGold.copy(alpha = 0.16f)
                                        }
                                    ) {
                                        Text(
                                            text = when (challenge.status) {
                                                "Won" -> if (isBengali) "জয়ী $myScoreText–$oppScoreText" else "Won $myScoreText-$oppScoreText"
                                                "Lost" -> if (isBengali) "পরাজিত $myScoreText–$oppScoreText" else "Lost $myScoreText-$oppScoreText"
                                                else -> if (isBengali) "অপেক্ষমাণ" else "Pending"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = when (challenge.status) {
                                                "Won" -> CorrectGreen
                                                "Lost" -> WrongRed
                                                else -> Color(0xFFB45309)
                                            },
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        items(leaderboard) { student ->
                            val rankBg = when (student.rank) {
                                1 -> ExamGold
                                2 -> Color(0xFF94A3B8)
                                3 -> Color(0xFFB45309)
                                else -> colorScheme.surfaceVariant
                            }
                            val rankFg = when (student.rank) {
                                1 -> Color(0xFF1E1B2E)
                                2, 3 -> Color.White
                                else -> colorScheme.onSurfaceVariant
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (student.isCurrentUser) colorScheme.primaryContainer.copy(alpha = 0.45f) else colorScheme.surface,
                                border = BorderStroke(
                                    width = if (student.isCurrentUser) 1.5.dp else 1.dp,
                                    color = if (student.isCurrentUser) colorScheme.primary.copy(alpha = 0.55f)
                                    else colorScheme.outlineVariant.copy(alpha = 0.6f)
                                ),
                                shadowElevation = 0.5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(rankBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#${if (isBengali) student.rank.toBengaliDigits() else student.rank.toString()}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = rankFg
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = com.example.util.ExamSaathiConfig.toLeaderboardFirstName(student.name),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = if (student.isCurrentUser) FontWeight.ExtraBold else FontWeight.Bold
                                            ),
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = student.school,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (isBengali) "${student.xp.toBengaliDigits()} পয়েন্ট" else "${student.xp} pts",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colorScheme.primary
                                        )
                                        Text(
                                            text = if (isBengali) "${student.accuracy.toBengaliDigits()}% নির্ভুল" else "${student.accuracy}% accuracy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "arena_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
