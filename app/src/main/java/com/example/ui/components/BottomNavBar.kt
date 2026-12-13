package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppFontFamily
import com.example.ui.viewmodel.AppScreen

val BottomNavBarOrbOverhang = 18.dp

sealed class NavItem(
    val screen: AppScreen,
    val titleBn: String,
    val titleEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    val title: String get() = titleBn

    object Home : NavItem(
        screen = AppScreen.HOME,
        titleBn = "হোম",
        titleEn = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    object Mock : NavItem(
        screen = AppScreen.MOCK,
        titleBn = "মক",
        titleEn = "Mock",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz
    )

    object Doubt : NavItem(
        screen = AppScreen.DOUBT_SOLVER,
        titleBn = "ডাউট",
        titleEn = "Doubt",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Filled.AutoAwesome
    )

    object Video : NavItem(
        screen = AppScreen.VIDEO_LESSON,
        titleBn = "ভিডিও",
        titleEn = "Videos",
        selectedIcon = Icons.Filled.SmartDisplay,
        unselectedIcon = Icons.Outlined.SmartDisplay
    )

    object Leaderboard : NavItem(
        screen = AppScreen.LEADERBOARD,
        titleBn = "লিডারবোর্ড",
        titleEn = "Ranks",
        selectedIcon = Icons.Filled.Leaderboard,
        unselectedIcon = Icons.Outlined.Leaderboard
    )
}

/**
 * Upgraded Modern Bottom Navigation Bar:
 * - 5 tabs with Center Floating AI Doubt Sparkle Orb ("হোম", "মক", "ডাউট", "ভিডিও", "লিডারবোর্ড")
 * - Soft pastel pill highlight + glowing active indicator dot under active tab
 * - Rounded elevated top surface supporting both Light and Dark themes
 */
@Composable
fun BottomNavBar(
    currentScreen: AppScreen,
    isBengali: Boolean,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val barContainerBg = if (isDark) Color(0xFF15161A) else Color(0xFFFFFFFF)
    val barTopBorder = if (isDark) Color(0xFF2A2C34) else Color(0xFFEBE8F7)
    val activeAccent = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
    val activePillBg = if (isDark) Color(0xFF4F46E5).copy(alpha = 0.24f) else Color(0xFFEDE9FE)
    val inactiveTint = if (isDark) Color(0xFF9CA3AF) else Color(0xFF5B6472)

    val activeNavScreen = when (currentScreen) {
        AppScreen.SUBJECT_DETAIL,
        AppScreen.CHAPTER_DETAIL,
        AppScreen.LEARN_TOPIC,
        AppScreen.ALL_SUBJECTS -> AppScreen.HOME
        else -> currentScreen
    }

    val barShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "doubt_orb_pulse")
    val orbScale by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Elevated Rounded Base Bar (shifted down by BottomNavBarOrbOverhang so center orb pops cleanly above)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = BottomNavBarOrbOverhang),
            shape = barShape,
            color = barContainerBg,
            border = BorderStroke(1.dp, barTopBorder),
            tonalElevation = 0.dp,
            shadowElevation = if (isDark) 10.dp else 12.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Subtle soft indigo ambient glow beneath center Doubt button
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(120.dp)
                        .height(54.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF6366F1).copy(alpha = if (isDark) 0.16f else 0.09f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavStandardItem(
                        item = NavItem.Home,
                        isSelected = activeNavScreen == NavItem.Home.screen,
                        isBengali = isBengali,
                        activeAccent = activeAccent,
                        activePillBg = activePillBg,
                        inactiveTint = inactiveTint,
                        onClick = { onNavigate(NavItem.Home.screen) },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavStandardItem(
                        item = NavItem.Mock,
                        isSelected = activeNavScreen == NavItem.Mock.screen,
                        isBengali = isBengali,
                        activeAccent = activeAccent,
                        activePillBg = activePillBg,
                        inactiveTint = inactiveTint,
                        onClick = { onNavigate(NavItem.Mock.screen) },
                        modifier = Modifier.weight(1f)
                    )

                    // Center spacer slot reserved for the raised floating AI Doubt orb + bottom label
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            text = if (isBengali) NavItem.Doubt.titleBn else NavItem.Doubt.titleEn,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = true)
                            ),
                            color = activeAccent,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    BottomNavStandardItem(
                        item = NavItem.Video,
                        isSelected = activeNavScreen == NavItem.Video.screen,
                        isBengali = isBengali,
                        activeAccent = activeAccent,
                        activePillBg = activePillBg,
                        inactiveTint = inactiveTint,
                        onClick = { onNavigate(NavItem.Video.screen) },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavStandardItem(
                        item = NavItem.Leaderboard,
                        isSelected = activeNavScreen == NavItem.Leaderboard.screen,
                        isBengali = isBengali,
                        activeAccent = activeAccent,
                        activePillBg = activePillBg,
                        inactiveTint = inactiveTint,
                        onClick = { onNavigate(NavItem.Leaderboard.screen) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Center Raised Floating AI Doubt Sparkle Orb (Unclipped, Full Touch Target)
        val doubtLabel = if (isBengali) NavItem.Doubt.titleBn else NavItem.Doubt.titleEn
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .size(62.dp)
                .scale(orbScale)
                .clip(CircleShape)
                .background(
                    Color(0xFF6366F1).copy(alpha = if (isDark) 0.24f else 0.14f)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = Color.White),
                    onClick = { onNavigate(NavItem.Doubt.screen) }
                )
                .testTag("nav_item_${NavItem.Doubt.screen.name.lowercase()}"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF4F46E5),
                        spotColor = Color(0xFF4F46E5)
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6366F1),
                                Color(0xFF4F46E5),
                                Color(0xFF6D28D9)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isDark) Color(0xFFA5B4FC).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.72f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = doubtLabel,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomNavStandardItem(
    item: NavItem,
    isSelected: Boolean,
    isBengali: Boolean,
    activeAccent: Color,
    activePillBg: Color,
    inactiveTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelText = if (isBengali) item.titleBn else item.titleEn

    val iconTint by animateColorAsState(
        targetValue = if (isSelected) activeAccent else inactiveTint,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "nav_icon_tint"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) activeAccent else inactiveTint,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "nav_text_tint"
    )

    val pillBg by animateColorAsState(
        targetValue = if (isSelected) activePillBg else Color.Transparent,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "nav_pill_bg"
    )

    val dotAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "nav_dot_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = AppDesign.Spacing.MinTouchTarget)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .testTag("nav_item_${item.screen.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(30.dp)
                .clip(CircleShape)
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = labelText,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = labelText,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = true)
            ),
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Subtle glowing active indicator dot beneath label
        Box(
            modifier = Modifier
                .size(4.dp)
                .alpha(dotAlpha)
                .clip(CircleShape)
                .background(activeAccent)
        )
    }
}
