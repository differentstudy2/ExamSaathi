package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppDesign
import com.example.util.AppRemoteConfig

/**
 * Displays a dynamic Remote Config notice and/or exam countdown banner on HomeScreen.
 * Collapses completely with zero height when disabled or dismissed.
 */
@Composable
fun RemoteNoticeBanner(
    config: AppRemoteConfig,
    isBengali: Boolean,
    isDark: Boolean,
    dismissed: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = !dismissed && config.hasVisibleHomeNotice()
    AnimatedVisibility(visible = visible, modifier = modifier) {
        val daysLeft = config.getDaysUntilExam()
        val countdownLabel = config.getCountdownLabel(isBengali)
        val noticeTitle = config.getNoticeTitle(isBengali)
        val noticeBody = config.getNoticeBody(isBengali)

        val containerColor = if (isDark) Color(0xFF1F2347) else Color(0xFFF3F1FF)
        val borderColor = if (isDark) Color(0xFF6366F1).copy(alpha = 0.40f) else Color(0xFFC7D2FE)
        val accentColor = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA)

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = if (isDark) 0.dp else 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_remote_notice_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (daysLeft != null && noticeTitle.isBlank()) {
                            Icons.Filled.Event
                        } else {
                            Icons.Filled.Campaign
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (daysLeft != null && countdownLabel.isNotBlank()) {
                        val daysText = if (isBengali) {
                            "$countdownLabel • বাকি ${daysLeft.toBengaliDigits()} দিন"
                        } else {
                            "$countdownLabel • $daysLeft days left"
                        }
                        Text(
                            text = daysText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (noticeTitle.isNotBlank()) {
                        Text(
                            text = noticeTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (noticeBody.isNotBlank()) {
                        Text(
                            text = noticeBody,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(AppDesign.Spacing.MinTouchTarget)
                        .testTag("dismiss_remote_notice_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isBengali) "বিজ্ঞপ্তি বন্ধ করুন" else "Dismiss notice",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
