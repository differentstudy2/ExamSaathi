package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppDesign

/**
 * Dreamy multi-radial pastel backdrop (Light) / obsidian-indigo aurora (Dark) for AuthScreen.
 * Applied before statusBarsPadding/navigationBarsPadding for full edge-to-edge immersion.
 */
fun Modifier.authAtmosphericBackdrop(isDark: Boolean): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height

    if (isDark) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0D1021),
                    Color(0xFF12142B),
                    Color(0xFF16132B)
                )
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF6D28D9).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.14f),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(w * 0.85f, h * 0.14f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF3B82F6).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.62f),
                radius = w * 0.80f
            ),
            radius = w * 0.80f,
            center = Offset(w * 0.12f, h * 0.62f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9333EA).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.88f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.88f, h * 0.88f)
        )
    } else {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF6F7FF),
                    Color(0xFFF1F2FE),
                    Color(0xFFF6F2FA)
                )
            )
        )
        // Top-right soft violet-lavender glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFDCD2FF).copy(alpha = 0.58f), Color.Transparent),
                center = Offset(w * 0.86f, h * 0.14f),
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = Offset(w * 0.86f, h * 0.14f)
        )
        // Left-center airy sky-periwinkle glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD9E6FF).copy(alpha = 0.52f), Color.Transparent),
                center = Offset(w * 0.08f, h * 0.42f),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.08f, h * 0.42f)
        )
        // Bottom-left soft periwinkle wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD9DDFD).copy(alpha = 0.60f), Color.Transparent),
                center = Offset(w * 0.10f, h * 0.90f),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(w * 0.10f, h * 0.90f)
        )
        // Bottom-right warm peach-apricot glow matching mockup
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFDFCD).copy(alpha = 0.72f), Color.Transparent),
                center = Offset(w * 0.90f, h * 0.88f),
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = Offset(w * 0.90f, h * 0.88f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthHeroBrandSection(
    authMode: AuthMode,
    isBengali: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "auth_hero_float")
    val floatSlow by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_slow"
    )
    val floatReverse by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_reverse"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating Academic Illustration Cluster + Glowing App Icon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp),
            contentAlignment = Alignment.Center
        ) {
            // Decorative 4-point sparkles & glossy iridescent glass orbs
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Lavender 4-point sparkle bottom-left
                drawFourPointSparkle(
                    center = Offset(w * 0.12f, h * 0.78f + floatReverse * 0.8f),
                    radius = 14.dp.toPx(),
                    color = if (isDark) Color(0xFFC4B5FD).copy(alpha = 0.78f) else Color(0xFFA78BFA).copy(alpha = 0.72f),
                    highlight = Color.White.copy(alpha = 0.75f)
                )

                // Warm gold 4-point sparkle mid-right
                drawFourPointSparkle(
                    center = Offset(w * 0.88f, h * 0.52f + floatSlow * 0.7f),
                    radius = 8.5.dp.toPx(),
                    color = Color(0xFFF59E0B).copy(alpha = if (isDark) 0.85f else 0.80f),
                    highlight = Color(0xFFFEF3C7)
                )

                // Tiny glossy glass orb top-left
                drawGlassOrb(
                    center = Offset(w * 0.34f, h * 0.14f + floatSlow * 0.5f),
                    radius = 5.5.dp.toPx(),
                    isDark = isDark
                )

                // Medium glossy glass orb bottom-right
                drawGlassOrb(
                    center = Offset(w * 0.82f, h * 0.82f + floatReverse * 0.6f),
                    radius = 8.5.dp.toPx(),
                    isDark = isDark
                )
            }

            // Floating pastel graduation cap (top-left)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 34.dp, y = (16 + floatSlow).dp)
                    .rotate(-14f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF282B4D).copy(alpha = 0.80f) else Color.White.copy(alpha = 0.74f),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) Color(0xFF818CF8).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.95f)
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF6366F1).copy(alpha = 0.20f),
                                        Color(0xFFA855F7).copy(alpha = 0.16f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF6D5CE7),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Floating open book (top-right)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-30).dp, y = (8 + floatReverse).dp)
                    .rotate(14f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF2B2750).copy(alpha = 0.80f) else Color.White.copy(alpha = 0.78f),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) Color(0xFFA78BFA).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.95f)
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF8B5CF6).copy(alpha = 0.22f),
                                        Color(0xFF60A5FA).copy(alpha = 0.16f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFC4B5FD) else Color(0xFF7C3AED),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Center Glowing Royal Indigo-Violet App Icon
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .size(72.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color(0xFF6D28D9),
                        spotColor = Color(0xFF5B4CE6)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF4F6BFF),
                                Color(0xFF674CF6),
                                Color(0xFF8B43F7)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.65f),
                                Color.White.copy(alpha = 0.15f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "ExamSaathi",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bold Brand Headline (ExamSaathi in vibrant indigo-to-violet)
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF3C49D6),
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Exam")
                }
                withStyle(
                    SpanStyle(
                        color = if (isDark) Color(0xFFC4B5FD) else Color(0xFF7A3AED),
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Saathi")
                }
            },
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Inline Frosted Sparkle Pill + Mode Subtitle (wraps gracefully on narrow screens)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = if (isDark) Color(0xFF232746).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.90f),
                border = BorderStroke(
                    1.dp,
                    if (isDark) Color(0xFF818CF8).copy(alpha = 0.28f) else Color.White
                ),
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBengali) "স্মার্ট পরীক্ষার প্রস্তুতি" else "Smart Exam Prep",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFC4B5FD) else Color(0xFF4338CA),
                        maxLines = 1
                    )
                }
            }

            Text(
                text = when (authMode) {
                    AuthMode.SIGN_IN -> if (isBengali) "অ্যাকাউন্টে সাইন ইন করুন" else "Sign in to your account"
                    AuthMode.SIGN_UP -> if (isBengali) "নতুন অ্যাকাউন্ট তৈরি করুন" else "Create a new account"
                    AuthMode.FORGOT_PASSWORD -> if (isBengali) "পাসওয়ার্ড রিসেট করুন" else "Reset your password"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Friendly warm greeting line
        Text(
            text = when (authMode) {
                AuthMode.SIGN_IN -> if (isBengali) {
                    "স্বাগতম! আবার দেখা হয়ে ভালো লাগল 👋"
                } else {
                    "Welcome back! Great to see you 👋"
                }
                AuthMode.SIGN_UP -> if (isBengali) {
                    "চলুন একসাথে প্রস্তুতির যাত্রা শুরু করি ✨"
                } else {
                    "Let's begin your smart prep journey ✨"
                }
                AuthMode.FORGOT_PASSWORD -> if (isBengali) {
                    "ইমেইল দিন, রিসেট লিংক পাঠিয়ে দেব ✉️"
                } else {
                    "Enter your email and we'll send a reset link ✉️"
                }
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AuthModeSegmentedPill(
    authMode: AuthMode,
    isBengali: Boolean,
    isDark: Boolean,
    onSelectMode: (AuthMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSignIn = authMode == AuthMode.SIGN_IN
    val isSignUp = authMode == AuthMode.SIGN_UP

    val activeGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF3E40D6), Color(0xFF6B42EC), Color(0xFF7E3AED))
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(if (isDark) Color(0xFF1A1E36) else Color(0xFFE9ECF6))
            .border(
                BorderStroke(
                    1.dp,
                    if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFDCE1F0)
                ),
                CircleShape
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Sign In Pill Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .then(
                    if (isSignIn) {
                        Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                ambientColor = Color(0xFF6D28D9),
                                spotColor = Color(0xFF5B21B6)
                            )
                            .clip(CircleShape)
                            .background(activeGradient)
                    } else {
                        Modifier.clip(CircleShape)
                    }
                )
                .clickable { onSelectMode(AuthMode.SIGN_IN) }
                .testTag("tab_signin"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = null,
                    tint = if (isSignIn) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBengali) "সাইন ইন" else "Sign In",
                    fontSize = 14.sp,
                    fontWeight = if (isSignIn) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSignIn) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Sign Up Pill Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .then(
                    if (isSignUp) {
                        Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                ambientColor = Color(0xFF6D28D9),
                                spotColor = Color(0xFF5B21B6)
                            )
                            .clip(CircleShape)
                            .background(activeGradient)
                    } else {
                        Modifier.clip(CircleShape)
                    }
                )
                .clickable { onSelectMode(AuthMode.SIGN_UP) }
                .testTag("tab_signup"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = if (isSignUp) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBengali) "নতুন অ্যাকাউন্ট" else "Sign Up",
                    fontSize = 14.sp,
                    fontWeight = if (isSignUp) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSignUp) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AuthGradientPillButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF3E42D9),
            Color(0xFF6242EB),
            Color(0xFF8139EE)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .alpha(if (enabled || isLoading) 1f else 0.55f)
            .shadow(
                elevation = if (enabled) 12.dp else 2.dp,
                shape = CircleShape,
                ambientColor = Color(0xFF6D28D9),
                spotColor = Color(0xFF5B21B6)
            )
            .clip(CircleShape)
            .background(gradientBrush)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.Transparent
                    )
                ),
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.4.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AuthOrPillDivider(
    isBengali: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E6F3)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = dividerColor
        )
        Surface(
            shape = CircleShape,
            color = if (isDark) Color(0xFF232744) else Color.White,
            border = BorderStroke(1.dp, dividerColor),
            shadowElevation = 2.dp,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = if (isBengali) "অথবা" else "OR",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF64748B),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = dividerColor
        )
    }
}

@Composable
fun AuthFloatingGuestPill(
    authMode: AuthMode,
    isBengali: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isDark) Color(0xFF222642).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.92f),
        border = BorderStroke(
            1.2.dp,
            if (isDark) Color.White.copy(alpha = 0.14f) else Color.White
        ),
        shadowElevation = 6.dp,
        modifier = modifier
            .heightIn(min = AppDesign.Spacing.MinTouchTarget)
            .testTag(
                if (authMode == AuthMode.SIGN_UP) "go_to_signin_btn" else "continue_as_guest_btn"
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (authMode == AuthMode.SIGN_UP) {
                Text(
                    text = buildAnnotatedString {
                        append(if (isBengali) "আগেই অ্যাকাউন্ট আছে? " else "Already have an account? ")
                        withStyle(
                            SpanStyle(
                                color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA),
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(if (isBengali) "সাইন ইন করুন" else "Sign In")
                        }
                    },
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Warm golden-amber compass accent badge matching mockup
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
                            )
                        )
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isBengali) "গেস্ট হিসেবে ঘুরে দেখুন" else "Continue as Guest",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
    highlight: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + radius * 0.18f, center.y - radius * 0.18f, center.x + radius, center.y)
        quadraticTo(center.x + radius * 0.18f, center.y + radius * 0.18f, center.x, center.y + radius)
        quadraticTo(center.x - radius * 0.18f, center.y + radius * 0.18f, center.x - radius, center.y)
        quadraticTo(center.x - radius * 0.18f, center.y - radius * 0.18f, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
    drawCircle(
        color = highlight,
        radius = radius * 0.22f,
        center = center
    )
}

private fun DrawScope.drawGlassOrb(
    center: Offset,
    radius: Float,
    isDark: Boolean
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = if (isDark) {
                listOf(
                    Color(0xFFC4B5FD).copy(alpha = 0.45f),
                    Color(0xFF6366F1).copy(alpha = 0.22f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFC7D2FE).copy(alpha = 0.65f)
                )
            },
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = if (isDark) 0.35f else 0.85f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
    // Glossy specular dot
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.24f,
        center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f)
    )
}
