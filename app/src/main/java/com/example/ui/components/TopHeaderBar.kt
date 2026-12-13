package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppDesign
import com.example.ui.theme.ExamGold
import com.example.ui.theme.PrimaryIndigo
import java.util.Locale

private fun formatCoinCount(coins: Int): String {
    return when {
        coins >= 1_000_000 -> String.format(Locale.US, "%.1fM", coins / 1_000_000.0).replace(".0M", "M")
        coins >= 1_000 -> String.format(Locale.US, "%.1fK", coins / 1_000.0).replace(".0K", "K")
        else -> coins.toString()
    }
}

/**
 * Shared TopHeaderBar (Home / Brand mode).
 * - Matches screen background colour (MaterialTheme.colorScheme.background)
 * - Uses strict 3-size typography (Title 18sp / Body 15sp / Caption 12sp)
 * - Respects phone status bar insets when rendered at window top
 */
@Composable
fun TopHeaderBar(
    title: String? = null,
    isBengali: Boolean,
    isDarkMode: Boolean = false,
    coinCount: Int = 0,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    applyStatusBarsPadding: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = AppDesign.Elevation.None,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("top_header_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Side: Back/Menu Button (48.dp touch target) + Brand/Title
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("header_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(AppDesign.IconSize.Medium)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("header_menu_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Menu",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(AppDesign.IconSize.Medium)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(start = 2.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        val annotatedTitle = if (title == null || title.equals("ExamSaathi", ignoreCase = true)) {
                            buildAnnotatedString {
                                val firstColor = MaterialTheme.colorScheme.primary
                                val secondColor = MaterialTheme.colorScheme.onBackground
                                append("Exam")
                                addStyle(SpanStyle(color = firstColor, fontWeight = FontWeight.Bold), 0, 4)
                                append("Saathi")
                                addStyle(SpanStyle(color = secondColor, fontWeight = FontWeight.Bold), 4, 10)
                            }
                        } else {
                            buildAnnotatedString {
                                append(title)
                                addStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    0,
                                    title.length
                                )
                            }
                        }

                        Text(
                            text = annotatedTitle,
                            style = AppDesign.Text.Title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (isBengali) "স্মার্ট এক্সাম প্রিপারেশন" else "Smart Exam Prep",
                            style = AppDesign.Text.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right Side: Coin Counter + Language + Theme & Settings
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Coin Balance Pill (accessible 48dp touch height via minimumInteractiveComponentSize)
                    Surface(
                        shape = RoundedCornerShape(AppDesign.Radius.Button),
                        color = ExamGold,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(AppDesign.Radius.Button))
                            .clickable { onOpenWallet() }
                            .testTag("wallet_header_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldCoinIcon()
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${formatCoinCount(coinCount.coerceAtLeast(0))} কয়েন",
                                style = AppDesign.Text.CaptionBold,
                                color = Color(0xFF261400),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Language Toggle
                    Surface(
                        shape = RoundedCornerShape(AppDesign.Radius.Button),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, AppDesign.Colors.cardBorder()),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(AppDesign.Radius.Button))
                            .clickable { onToggleLanguage() }
                            .testTag("language_toggle_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = "Language",
                                modifier = Modifier.size(AppDesign.IconSize.Small),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "বাং",
                                style = AppDesign.Text.CaptionBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Theme & Settings compact stacked action pill
                    Surface(
                        shape = RoundedCornerShape(AppDesign.Radius.Button),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, AppDesign.Colors.cardBorder())
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(topStart = AppDesign.Radius.Button, bottomStart = AppDesign.Radius.Button))
                                    .clickable { onToggleTheme() }
                                    .testTag("theme_toggle_header_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Night Mode",
                                    modifier = Modifier.size(AppDesign.IconSize.Small),
                                    tint = if (isDarkMode) ExamGold else PrimaryIndigo
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(20.dp)
                                    .background(AppDesign.Colors.cardBorder())
                            )

                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(topEnd = AppDesign.Radius.Button, bottomEnd = AppDesign.Radius.Button))
                                    .clickable { onOpenSettings() }
                                    .testTag("settings_header_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    modifier = Modifier.size(AppDesign.IconSize.Small),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    }
}

/**
 * Shared TopHeaderBar (Sub-screen mode).
 * Used across all secondary screens via ScreenHeaderBar or directly.
 * - Background matches screen background (MaterialTheme.colorScheme.background) by default
 * - Scroll-aware via ScrollAwareHeaderVisibility(visible = isVisible)
 * - Minimum 48.dp touch target for back navigation
 */
@Composable
fun TopHeaderBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    showBackButton: Boolean = true,
    isVisible: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    applyStatusBarsPadding: Boolean = false,
    actions: @Composable (RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bg = containerColor ?: MaterialTheme.colorScheme.background
    val fg = contentColor ?: MaterialTheme.colorScheme.onBackground

    com.example.ui.theme.ScrollAwareHeaderVisibility(
        visible = isVisible,
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            color = bg,
            tonalElevation = AppDesign.Elevation.None,
            shadowElevation = AppDesign.Elevation.None,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("top_header_bar")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("screen_header_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "পেছনে যান",
                                tint = fg,
                                modifier = Modifier.size(AppDesign.IconSize.Medium)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    } else {
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = title,
                            style = AppDesign.Text.Title,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = AppDesign.Text.Caption,
                                color = if (contentColor != null) fg.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (actions != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            content = actions
                        )
                    }
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    thickness = 0.75.dp
                )
            }
        }
    }
}

@Composable
fun GoldCoinIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(16.dp)
            .background(Color(0xFFF59E0B), CircleShape)
            .border(1.dp, Color(0xFFD97706), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "★",
            color = Color.White,
            style = AppDesign.Text.CaptionBold,
            modifier = Modifier.offset(y = (-1).dp)
        )
    }
}
