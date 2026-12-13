package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppPrimaryButton
import com.example.ui.theme.CorrectGreen
import com.example.util.UserAgeBand

/**
 * Neutral first-launch age-band selector compliant with Google Play Families Policy.
 * - No pre-selected adult default (Continue stays disabled until the user selects a band).
 * - Stored strictly locally on device; exact date of birth is never sent to any server.
 */
@Composable
fun AgeGateScreen(
    isBengali: Boolean = true,
    onAgeBandConfirmed: (UserAgeBand) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedBand by remember { mutableStateOf<UserAgeBand?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppDesign.Spacing.ScreenHorizontal, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(AppDesign.Spacing.SectionGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Brand emblem
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = if (isBengali) "ExamSaathi নিরাপত্তা" else "ExamSaathi Safety",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ExamSaathi",
                    style = AppDesign.Text.CaptionBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isBengali) "আপনার বয়সের ধাপ নির্বাচন করুন" else "Select Your Age Group",
                    style = AppDesign.Text.Title,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isBengali) {
                        "নিরাপদ ও উপযুক্ত শিক্ষার অভিজ্ঞতা নিশ্চিত করতে নিচের দুটি বিকল্পের মধ্যে একটি বেছে নিন।"
                    } else {
                        "Please select one of the options below so we can provide an age-appropriate learning experience."
                    },
                    style = AppDesign.Text.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Neutral Option 1: Under 13
            AgeBandOptionCard(
                title = if (isBengali) "১৩ বছরের কম" else "Under 13",
                subtitle = if (isBengali) {
                    "পঞ্চম থেকে সপ্তম শ্রেণির (৫ম–৭ম) পড়াশোনা গেস্ট মোডে সরাসরি শুরু হবে। কোনো অ্যাকাউন্ট লাগবে না এবং শিশু-নিরাপদ অভিজ্ঞতা চালু থাকবে।"
                } else {
                    "Access Classes 5–7 directly in Guest Mode with no account required and child-safe settings."
                },
                icon = Icons.Filled.ChildCare,
                selected = selectedBand == UserAgeBand.UNDER_13,
                isBengali = isBengali,
                onClick = { selectedBand = UserAgeBand.UNDER_13 },
                testTag = "age_gate_option_under_13"
            )

            // Neutral Option 2: 13 or older
            AgeBandOptionCard(
                title = if (isBengali) "১৩ বছর বা তার বেশি" else "13 or older",
                subtitle = if (isBengali) {
                    "পঞ্চম থেকে দশম শ্রেণির (৫ম–১০ম) সম্পূর্ণ সিলেবাস, লগইন বা গেস্ট মোডে পড়াশোনা ও অগ্রগতি সংরক্ষণের সুবিধা।"
                } else {
                    "Full access to Classes 5–10 with optional account sign-in and progress sync."
                },
                icon = Icons.Filled.School,
                selected = selectedBand == UserAgeBand.AGE_13_PLUS,
                isBengali = isBengali,
                onClick = { selectedBand = UserAgeBand.AGE_13_PLUS },
                testTag = "age_gate_option_13_plus"
            )

            // Local-only privacy reassurance
            AppCard(
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PrivacyTip,
                        contentDescription = null,
                        tint = CorrectGreen,
                        modifier = Modifier.size(AppDesign.IconSize.Medium)
                    )
                    Text(
                        text = if (isBengali) {
                            "এই তথ্য শুধুমাত্র আপনার ডিভাইসেই সংরক্ষিত থাকবে এবং কখনো সার্ভারে পাঠানো হবে না।"
                        } else {
                            "This choice is stored locally on your device only and is never sent to any server."
                        },
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            AppPrimaryButton(
                text = if (isBengali) "এগিয়ে যান" else "Continue",
                onClick = {
                    selectedBand?.let { onAgeBandConfirmed(it) }
                },
                enabled = selectedBand != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("age_gate_continue_btn")
            )
        }
    }
}

@Composable
private fun AgeBandOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AppDesign.Spacing.MinTouchTarget)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDesign.Spacing.CardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(AppDesign.IconSize.Medium)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = AppDesign.Text.BodyBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = AppDesign.Text.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (isBengali) {
                    if (selected) "নির্বাচিত" else "অনির্বাচিত"
                } else {
                    if (selected) "Selected" else "Not selected"
                },
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(AppDesign.IconSize.Medium)
            )
        }
    }
}
