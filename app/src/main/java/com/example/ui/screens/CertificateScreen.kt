package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StudentProfile
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.ExamGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateScreen(
    profile: StudentProfile,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var isShared by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        containerColor = colorScheme.background,
        topBar = {
            Column(modifier = Modifier.background(colorScheme.surface)) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "কৃতিত্বের সনদ" else "Practice Certificate",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = if (isBengali) "নিয়মিত অনুশীলনের স্বীকৃতিপত্র" else "Recognition for consistent study",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("certificate_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.surface,
                        titleContentColor = colorScheme.onSurface,
                        navigationIconContentColor = colorScheme.onSurface
                    )
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Practice Achievement Certificate Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFFFBEB),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.5.dp, ExamGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("certificate_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFFFDF4), Color(0xFFFEF3C7))
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, ExamGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 18.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (isBengali) "এক্সামসাথী • প্র্যাকটিস স্বীকৃতি" else "ExamSaathi • Practice Award",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = Color(0xFF78350F),
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.Default.MilitaryTech,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Image(
                                painter = painterResource(id = R.drawable.img_tool_trophy),
                                contentDescription = if (isBengali) "কৃতিত্বের স্মারক" else "Achievement Trophy",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.5.dp, ExamGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "প্র্যাকটিস কৃতিত্বের সনদ" else "Certificate of Practice",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF92400E)
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBengali) "নিয়মিত অধ্যয়ন ও অনুশীলনের জন্য প্রদান করা হলো" else "Awarded for practice dedication to",
                                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                    color = Color(0xFFB45309),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = profile.name.ifBlank { if (isBengali) "শিক্ষার্থী" else "Student" },
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1E1B2E)
                                    ),
                                    textAlign = TextAlign.Center
                                )

                                if (profile.school.isNotBlank()) {
                                    Text(
                                        text = profile.school,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF78350F),
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = if (isBengali) {
                                        "নিয়মিত মক টেস্ট, অনুশীলন এবং ধারাবাহিক প্রস্তুতিতে অসাধারণ প্রচেষ্টার স্বীকৃতি হিসেবে এই সনদপত্র প্রদান করা হলো।"
                                    } else {
                                        "For outstanding dedication in mock tests, chapter practice, and consistent exam preparation."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textAlign = TextAlign.Center,
                                        lineHeight = 19.sp
                                    ),
                                    color = Color(0xFF451A03)
                                )
                            }

                            // Compact Milestone Summary Pill
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF92400E).copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, ExamGold.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "স্তর ${profile.level.coerceAtLeast(1).toBengaliDigits()} • নির্ভুলতা ${profile.overallAccuracy.toBengaliDigits()}%"
                                    } else {
                                        "Level ${profile.level.coerceAtLeast(1)} • Accuracy ${profile.overallAccuracy}%"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF78350F),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(110.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = Color(0xFFB45309).copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = if (isBengali) "প্র্যাকটিস মেন্টর" else "Practice Mentor",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF78350F)
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(110.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = Color(0xFFB45309).copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = if (isBengali) "এক্সামসাথী" else "ExamSaathi",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF78350F)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val shareText = if (isBengali) {
                            "আমি ExamSaathi অ্যাপে নিয়মিত মক টেস্ট ও অনুশীলন করে প্র্যাকটিস কৃতিত্বের সনদ অর্জন করেছি! (${profile.name})"
                        } else {
                            "I earned a Practice Achievement Certificate on ExamSaathi! (${profile.name})"
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                if (isBengali) "সনদপত্র শেয়ার করুন" else "Share Certificate"
                            )
                        )
                        isShared = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("download_certificate_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isShared) {
                            if (isBengali) "সনদপত্র শেয়ার সম্পন্ন হয়েছে" else "Certificate Shared!"
                        } else {
                            if (isBengali) "সনদপত্র শেয়ার করুন" else "Share Certificate"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
