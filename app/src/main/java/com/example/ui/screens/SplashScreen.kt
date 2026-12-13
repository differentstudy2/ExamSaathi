package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoDark
import com.example.ui.theme.PrimaryIndigoLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    isBengali: Boolean = true,
    modifier: Modifier = Modifier,
    onTimeout: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme

    // Staggered entrance animations
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val loaderProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. Logo spring pop-in
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        // 2. Title & badge reveal
        launch {
            delay(140)
            launch {
                textAlpha.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
            }
            launch {
                textOffsetY.animateTo(0f, animationSpec = tween(380, easing = FastOutSlowInEasing))
            }
        }
        // 3. Multi-stage smooth loading progress
        loaderProgress.animateTo(
            targetValue = 0.38f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
        loaderProgress.animateTo(
            targetValue = 0.78f,
            animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing)
        )
        loaderProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
        )
        delay(180)
        onTimeout?.invoke()
    }

    // Continuous orbital & shimmer animations
    val infiniteTransition = rememberInfiniteTransition(label = "splash_loader_infinite")

    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_rotation"
    )

    val rippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_progress"
    )

    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val currentProgress = loaderProgress.value.coerceIn(0f, 1f)
    val loadingStage = when {
        currentProgress < 0.40f -> 0
        currentProgress < 0.85f -> 1
        else -> 2
    }

    val statusText = when (loadingStage) {
        0 -> if (isBengali) "সিলেবাস ও পাঠ্যবই প্রস্তুত হচ্ছে..." else "Preparing syllabus & textbooks..."
        1 -> if (isBengali) "মক টেস্ট ও নোটস লোড হচ্ছে..." else "Loading mock tests & notes..."
        else -> if (isBengali) "সবকিছু প্রস্তুত! স্বাগতম" else "All set! Welcome"
    }

    val progressPercent = (currentProgress * 100).toInt().coerceIn(0, 100)
    val formattedPercent = if (isBengali) {
        "${toBengaliSplashDigits(progressPercent)}%"
    } else {
        "$progressPercent%"
    }

    val primaryColor = colorScheme.primary
    val primaryContainerColor = colorScheme.primaryContainer
    val trackColor = colorScheme.outlineVariant.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("splash_screen_root")
            .background(colorScheme.background)
            .drawBehind {
                // Subtle ambient indigo aura behind the centerpiece
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.11f),
                            primaryContainerColor.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = size.minDimension * 0.58f
                    ),
                    radius = size.minDimension * 0.58f,
                    center = Offset(size.width / 2f, size.height * 0.42f)
                )
            }
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        // Centerpiece: Orbital Loader Emblem + Brand Wordmark
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 64.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(164.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                // Custom Canvas: expanding ripple + hairline track + rotating orbital arcs + orbiting dot
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = size.minDimension * 0.38f

                    // 1. Subtle expanding ripple ring
                    val rippleRadius = baseRadius + (size.minDimension * 0.11f * rippleProgress)
                    val rippleAlpha = (1f - rippleProgress) * 0.28f
                    drawCircle(
                        color = primaryColor.copy(alpha = rippleAlpha),
                        radius = rippleRadius,
                        center = center,
                        style = Stroke(width = 1.75.dp.toPx())
                    )

                    // 2. Crisp hairline track ring
                    drawCircle(
                        color = trackColor,
                        radius = baseRadius,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // 3. Primary rotating orbital arc
                    val arcDiameter = baseRadius * 2f
                    val arcTopLeft = Offset(center.x - baseRadius, center.y - baseRadius)
                    val arcSize = Size(arcDiameter, arcDiameter)

                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.25f to PrimaryIndigoLight.copy(alpha = 0.45f),
                            0.65f to primaryColor,
                            1.0f to Color.Transparent,
                            center = center
                        ),
                        startAngle = orbitRotation,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 4. Secondary counter-balanced arc
                    drawArc(
                        color = primaryColor.copy(alpha = 0.35f),
                        startAngle = orbitRotation + 180f,
                        sweepAngle = 55f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 5. Orbiting spark dot at leading edge of main arc
                    val leadAngleRad = ((orbitRotation + 115f) * PI / 180.0)
                    val dotX = center.x + (baseRadius * cos(leadAngleRad)).toFloat()
                    val dotY = center.y + (baseRadius * sin(leadAngleRad)).toFloat()
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.22f),
                        radius = 7.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 3.5.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }

                // Core Brand Emblem
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 10.dp,
                    color = PrimaryIndigo,
                    modifier = Modifier.size(92.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PrimaryIndigoDark, PrimaryIndigo, PrimaryIndigoLight)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = if (isBengali) "ExamSaathi লোগো" else "ExamSaathi Logo",
                            tint = Color.White,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Brand Name & Tagline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            ) {
                Text(
                    text = "ExamSaathi",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        letterSpacing = (-0.6).sp
                    ),
                    color = colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = if (isBengali) "পশ্চিমবঙ্গ বোর্ড পরীক্ষার স্মার্ট প্রস্তুতি" else "Smart WBBSE Exam Preparation",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.1.sp
                        ),
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Bottom Docked Animated Loading Progress Panel
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .padding(bottom = 20.dp)
                .testTag("splash_loading_progress")
        ) {
            // Live wave dots + animated status text + percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // 3 staggered wave loading dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { index ->
                            val offset = sin(wavePhase - index * 0.85f)
                            val dotScale = 0.75f + (offset * 0.25f)
                            val dotAlpha = 0.45f + ((offset + 1f) * 0.275f)
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .graphicsLayer {
                                        scaleX = dotScale
                                        scaleY = dotScale
                                        translationY = -offset * 3.5f
                                        alpha = dotAlpha
                                    }
                                    .clip(CircleShape)
                                    .background(primaryColor)
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = statusText,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                                (fadeOut(tween(180)) + slideOutVertically { -it / 3 })
                        },
                        label = "splash_status_text"
                    ) { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = formattedPercent,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorScheme.primary
                )
            }

            // Sleek Shimmering Capsule Progress Track
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
            ) {
                val corner = CornerRadius(size.height / 2f, size.height / 2f)

                // Track background
                drawRoundRect(
                    color = trackColor,
                    size = size,
                    cornerRadius = corner
                )

                // Filled indigo gradient bar
                val fillWidth = (size.width * currentProgress).coerceAtLeast(size.height)
                if (currentProgress > 0.01f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(PrimaryIndigoDark, primaryColor, PrimaryIndigoLight),
                            startX = 0f,
                            endX = fillWidth
                        ),
                        size = Size(fillWidth, size.height),
                        cornerRadius = corner
                    )

                    // Smooth light shimmer passing along the active bar
                    val shimmerCenter = fillWidth * shimmerOffset
                    val shimmerWidth = size.width * 0.28f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.45f),
                                Color.Transparent
                            ),
                            startX = shimmerCenter - shimmerWidth,
                            endX = shimmerCenter + shimmerWidth
                        ),
                        size = Size(fillWidth, size.height),
                        cornerRadius = corner
                    )
                }
            }
        }
    }
}

private fun toBengaliSplashDigits(number: Int): String {
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return number.toString().map { ch ->
        if (ch in '0'..'9') bengaliDigits[ch - '0'] else ch
    }.joinToString("")
}
