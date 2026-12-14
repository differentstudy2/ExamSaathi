package com.example.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

/**
 * Single source of truth for all ExamSaathi visual design tokens and reusable components.
 *
 * Standards:
 * - Primary: Indigo #3A0FCE (white text on indigo)
 * - Background: Light warm off-white #F7F7FA (dark #0F172A); Cards: Pure White #FFFFFF (dark #1E293B)
 * - Typography: ONE font family (TiroBanglaFontFamily), EXACTLY 3 sizes:
 *     Title = 18.sp bold, Body = 15.sp medium, Small/Caption = 12.sp
 * - Cards: 16.dp corner radius, 2.dp soft shadow, 16.dp inner padding
 * - Buttons: 2 styles (Filled Primary indigo / Outlined Secondary), 48.dp height, 12.dp radius
 * - Icons: Small 18.dp, Medium 24.dp, Large 28.dp
 * - States: Completed = green check circle (#16A34A), Current = indigo highlight (#EDE9FE + #3A0FCE border),
 *     Upcoming = grey (#9CA3AF), Progress = thin 6.dp indigo bar
 */
object AppDesign {
    object Colors {
        val Primary = PrimaryIndigo
        val OnPrimary = Color.White
        val CurrentHighlightLight = PrimaryContainerLight
        val CompletedGreen = CorrectGreen
        val Locked = LockedGrey
        val InactiveLight = InactiveGreyLight
        val InactiveDark = InactiveGreyDark

        @Composable
        fun screenBackground(): Color = MaterialTheme.colorScheme.background

        @Composable
        fun cardSurface(): Color = MaterialTheme.colorScheme.surface

        @Composable
        fun cardBorder(): Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)

        @Composable
        fun currentHighlightContainer(): Color = MaterialTheme.colorScheme.primaryContainer

        @Composable
        fun progressTrack(): Color = MaterialTheme.colorScheme.outlineVariant
    }

    object Radius {
        val Card: Dp = 16.dp
        val Button: Dp = 12.dp
        val Progress: Dp = 3.dp
        val CardShape = RoundedCornerShape(Card)
        val ButtonShape = RoundedCornerShape(Button)
    }

    object Elevation {
        val Card: Dp = 2.dp
        val None: Dp = 0.dp
    }

    object Spacing {
        val ScreenHorizontal: Dp = 16.dp
        val CardPadding: Dp = 16.dp
        val ItemGap: Dp = 12.dp
        val SectionGap: Dp = 20.dp
        val MinTouchTarget: Dp = 48.dp
    }

    object IconSize {
        val Small: Dp = 18.dp
        val Medium: Dp = 24.dp
        val Large: Dp = 28.dp
    }

    object Button {
        val Height: Dp = 48.dp
        val CornerRadius: Dp = 12.dp
        val BorderWidth: Dp = 1.5.dp
    }

    object Progress {
        val Height: Dp = 6.dp
    }

    object Text {
        val TitleSize = AppTitleTextSize       // 18.sp
        val BodySize = AppBodyTextSize         // 15.sp
        val CaptionSize = AppCaptionTextSize   // 12.sp

        val Title: TextStyle
            @Composable get() = MaterialTheme.typography.titleLarge.copy(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = TitleSize,
                lineHeight = TitleSize * 1.38f
            )

        val Body: TextStyle
            @Composable get() = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = BodySize,
                lineHeight = BodySize * 1.45f
            )

        val BodyBold: TextStyle
            @Composable get() = MaterialTheme.typography.titleSmall.copy(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = BodySize,
                lineHeight = BodySize * 1.45f
            )

        val Caption: TextStyle
            @Composable get() = MaterialTheme.typography.bodySmall.copy(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = CaptionSize,
                lineHeight = CaptionSize * 1.4f
            )

        val CaptionBold: TextStyle
            @Composable get() = MaterialTheme.typography.labelMedium.copy(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = CaptionSize,
                lineHeight = CaptionSize * 1.4f
            )
    }
}

enum class AppItemState {
    DEFAULT,
    CURRENT,
    COMPLETED
}

/**
 * Shared scroll-aware header state:
 * - Hides completely when scrolling up (swiping down the content)
 * - Shows completely when scrolling down (swiping back toward top)
 * - Strictly binary boolean so the header is never stuck halfway
 */
@Stable
class ScrollAwareHeaderState(initialVisible: Boolean = true) {
    var isVisible by mutableStateOf(initialVisible)
        private set

    fun show() {
        isVisible = true
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        private var accumulatedDelta = 0f
        private val thresholdPx = 24f

        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val dy = available.y
            if (dy == 0f) return Offset.Zero
            accumulatedDelta = if ((accumulatedDelta >= 0f && dy > 0f) || (accumulatedDelta <= 0f && dy < 0f)) {
                accumulatedDelta + dy
            } else {
                dy
            }
            if (accumulatedDelta <= -thresholdPx) {
                isVisible = false
                accumulatedDelta = 0f
            } else if (accumulatedDelta >= thresholdPx) {
                isVisible = true
                accumulatedDelta = 0f
            }
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            val totalVy = consumed.y + available.y
            if (totalVy < -350f) {
                isVisible = false
            } else if (totalVy > 350f) {
                isVisible = true
            }
            accumulatedDelta = 0f
            return super.onPostFling(consumed, available)
        }
    }
}

@Composable
fun rememberScrollAwareHeaderState(initialVisible: Boolean = true): ScrollAwareHeaderState {
    return remember { ScrollAwareHeaderState(initialVisible) }
}

/**
 * Animated wrapper that smoothly expands/collapses a header between fully shown and fully hidden.
 */
@Composable
fun ScrollAwareHeaderVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
        exit = shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing)
        ) + fadeOut(animationSpec = tween(durationMillis = 150))
    ) {
        content()
    }
}

/**
 * Standardized surface card: 16.dp radius, 2.dp soft shadow, 16.dp inner padding.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    state: AppItemState = AppItemState.DEFAULT,
    contentPadding: PaddingValues = PaddingValues(AppDesign.Spacing.CardPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val containerColor = when (state) {
        AppItemState.CURRENT -> AppDesign.Colors.currentHighlightContainer()
        else -> AppDesign.Colors.cardSurface()
    }
    val border = when (state) {
        AppItemState.CURRENT -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, AppDesign.Colors.cardBorder())
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "app_card_press_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(AppDesign.Radius.CardShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        shape = AppDesign.Radius.CardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = AppDesign.Elevation.Card)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Button Style 1: Filled Primary Button (Indigo #3A0FCE, White text, 48.dp height, 12.dp radius).
 */
@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = AppDesign.Radius.ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.outlineVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = modifier.heightIn(min = AppDesign.Button.Height)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(AppDesign.IconSize.Small)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = AppDesign.Text.BodyBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Button Style 2: Outlined Secondary Button (Indigo border & text, 48.dp height, 12.dp radius).
 */
@Composable
fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = AppDesign.Radius.ButtonShape,
        border = BorderStroke(
            AppDesign.Button.BorderWidth,
            if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = modifier.heightIn(min = AppDesign.Button.Height)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(AppDesign.IconSize.Small)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = AppDesign.Text.BodyBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Thin indigo progress bar matching the design system.
 */
@Composable
fun AppProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "app_progress_bar"
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        color = MaterialTheme.colorScheme.primary,
        trackColor = AppDesign.Colors.progressTrack(),
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier
            .fillMaxWidth()
            .height(AppDesign.Progress.Height)
            .clip(RoundedCornerShape(AppDesign.Radius.Progress))
    )
}

/**
 * Standardized trailing state icon (Completed = green check circle).
 */
@Composable
fun AppStateIndicator(
    state: AppItemState,
    modifier: Modifier = Modifier
) {
    when (state) {
        AppItemState.COMPLETED -> {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "সম্পূর্ণ",
                tint = AppDesign.Colors.CompletedGreen,
                modifier = modifier.size(AppDesign.IconSize.Medium)
            )
        }
        else -> Unit
    }
}

/**
 * Consistent section/group heading style (18.sp Bold).
 */
@Composable
fun AppSectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = AppDesign.Text.Title,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
