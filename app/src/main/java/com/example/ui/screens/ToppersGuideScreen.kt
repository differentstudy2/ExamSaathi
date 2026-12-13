package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.*

data class TopperTipItem(
    val id: String,
    val title: String,
    val tag: String,
    val summary: String,
    val detailedGuidance: List<String>,
    val icon: ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToppersGuideScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var expandedId by remember { mutableStateOf<String?>("tip_1") }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    val colorScheme = MaterialTheme.colorScheme

    val guides = remember {
        listOf(
            TopperTipItem(
                id = "tip_1",
                title = "৩ ঘণ্টা ১৫ মিনিটের সময় বণ্টন কৌশল",
                tag = "সময় ব্যবস্থাপনা",
                summary = "মাধ্যমিক পরীক্ষার প্রতিটি মিনিট কীভাবে ব্যবহার করবেন যাতে পরীক্ষার ১৫ মিনিট আগেই সব লেখা শেষ হয়।",
                detailedGuidance = listOf(
                    "প্রথম ১৫ মিনিট (প্রশ্নপত্র পড়ার সময়): কোনো উত্তর লিখবেন না। কেবল প্রশ্ন পড়ে সহজ ও কমন প্রশ্নগুলো চিহ্নিত করুন এবং বড় প্রশ্নের বিকল্প নির্বাচন করে ফেলুন।",
                    "পরবর্তী ৫০ মিনিট (বিভাগ 'ক' ও 'খ'): বহুনির্বাচনী ও অতি সংক্ষিপ্ত প্রশ্নগুলো দ্রুত এবং পরিষ্কার হস্তাক্ষরে শেষ করুন।",
                    "পরবর্তী ১ ঘণ্টা ১৫ মিনিট (বিভাগ 'গ' ও 'ঘ'): সংক্ষিপ্ত ও রচনাধর্মী প্রশ্নের পয়েন্টভিত্তিক উত্তর ও গাণিতিক সমস্যা সমাধান করুন।",
                    "পরবর্তী ২০ মিনিট: কঠিন বা যে প্রশ্নগুলো পরে ভাববেন বলে রেখেছিলেন সেগুলি সম্পূর্ণ করুন।",
                    "শেষ ১০ মিনিট (আবশ্যক রিভিশন): দাগ নম্বর ঠিক আছে কিনা, খাতার পেজ নম্বর ও অতিরিক্ত পাতা বাঁধা হয়েছে কিনা এবং কোনো প্রশ্ন বাদ গেছে কিনা তা মিলিয়ে নিন।"
                ),
                icon = Icons.Default.Timer,
                color = ExamGold
            ),
            TopperTipItem(
                id = "tip_2",
                title = "চিত্র অঙ্কন ও খাতার মার্জিনের গোল্ডেন রুলস",
                tag = "খাতা উপস্থাপনা",
                summary = "জীবনবিজ্ঞান, ভৌতবিজ্ঞান ও ভূগোলে পূর্ণাঙ্গ নম্বর পাওয়ার জন্য ছবির সঠিক বিন্যাস।",
                detailedGuidance = listOf(
                    "সবসময় স্কেল দিয়ে খাতার উপরে ১ ইঞ্চি ও বামে ১.৫ ইঞ্চি মার্জিন টানবেন।",
                    "জীবনবিজ্ঞান ও ভূগোলের সমস্ত ছবি শুধুমাত্র শার্প পেন্সিল দিয়ে আঁকবেন।",
                    "চিত্রের লেবেলিং সবসময় ছবির ডানদিকে স্কেল দিয়ে সমান্তরাল দাগ টেনে স্পষ্ট হরফে লিখবেন।",
                    "ছবির নিচে বক্স করে চিত্রের নাম (যেমন: চিত্র-১: প্রতিবর্ত চাপের গঠন) লিখে দেবেন।",
                    "গুরুত্বপূর্ণ পরিভাষা বা ফর্মুলা নীল কালির নিচে কালো কালির সরু আন্ডারলাইন দিয়ে চিহ্নিত করুন।"
                ),
                icon = Icons.Default.Draw,
                color = CorrectGreen
            ),
            TopperTipItem(
                id = "tip_3",
                title = "ভৌতবিজ্ঞান ও গণিতে ১০০/১০০ পাওয়ার কৌশল",
                tag = "বিজ্ঞান ও গণিত",
                summary = "গাণিতিক সমস্যা সমাধানের ধাপে ধাপে নিয়ম ও একক লেখার গুরুত্ব।",
                detailedGuidance = listOf(
                    "গাণিতিক প্রশ্নে প্রথমে কী কী প্রদত্ত তথ্য রয়েছে তা একক সহ লিখে নিন।",
                    "এরপর মূল সূত্রটি পরিষ্কারভাবে লিখুন (যেমন: V = IR বা PV = nRT)।",
                    "প্রতিটি উত্তরের সাথে অবশ্যই সঠিক একক (SI বা CGS) লিখবেন — একক না লিখলে নম্বর কাটা যায়।",
                    "গণিতের খাতার ডানদিকে স্পষ্ট রাফ জায়গা রাখুন এবং কাটাকাটি হলে একটামাত্র সরু দাগ দিয়ে কাটবেন।"
                ),
                icon = Icons.Default.Calculate,
                color = PrimaryIndigo
            ),
            TopperTipItem(
                id = "tip_4",
                title = "ইতিহাস ও ভূগোলের বড় প্রশ্নের পয়েন্ট ফরম্যাট",
                tag = "সমাজবিজ্ঞান",
                summary = "দীর্ঘ অনুচ্ছেদের বদলে সুস্পষ্ট উপ-শিরোনাম ও তথ্যবহুল পয়েন্টের ব্যবহার।",
                detailedGuidance = listOf(
                    "৪ বা ৮ নম্বরের প্রশ্নে সবসময় ভূমিকা ও উপসংহার সহ কমপক্ষে ৫–৮টি স্পষ্ট পয়েন্ট তৈরি করবেন।",
                    "ইতিহাসের ক্ষেত্রে গুরুত্বপূর্ণ সাল, ঐতিহাসিক দলিল, ব্যক্তির নাম ও গ্রন্থ আন্ডারলাইন করুন।",
                    "ভূগোলের আঞ্চলিক আলোচনায় প্রয়োজনীয় রৈখিক মানচিত্র বা চিত্র যুক্ত করলে পূর্ণ নম্বর মেলে।",
                    "পার্থক্যের প্রশ্নে সবসময় ৩টি স্তম্ভ করবেন: 'ভিত্তি', 'প্রথম বিষয়', 'দ্বিতীয় বিষয়'।"
                ),
                icon = Icons.AutoMirrored.Filled.MenuBook,
                color = Color(0xFFDB2777)
            ),
            TopperTipItem(
                id = "tip_5",
                title = "বোর্ড পরীক্ষকদের সতর্কতা ও যেসব ভুল এড়াবেন",
                tag = "সতর্কবার্তা",
                summary = "যেসব ভুলে পরীক্ষার্থীরা সহজে নম্বর হারায় এবং সেগুলি থেকে বাঁচার উপায়।",
                detailedGuidance = listOf(
                    "দাগ নম্বর ভুল লেখা: প্রশ্নের বিভাগ ও সঠিক দাগ নম্বর না লিখলে পুরো উত্তর বাতিল হতে পারে।",
                    "অতিরিক্ত কাটাকাটি: ওভাররাইট না করে একটানে কেটে পাশে পরিষ্কার করে লিখুন।",
                    "বিকল্প প্রশ্ন খেয়াল না করা: 'যেকোনো ৪টি' বলা থাকলে ৬টি লিখে সময় নষ্ট করবেন না।",
                    "হাতের লেখা অতি ঘন না করে দুটি শব্দের মাঝে স্পষ্ট ফাঁক রাখুন।"
                ),
                icon = Icons.Default.Warning,
                color = WrongRed
            )
        )
    }

    val allTags = remember(guides) { guides.map { it.tag }.distinct() }
    val visibleGuides = remember(guides, selectedTag) {
        if (selectedTag == null) guides else guides.filter { it.tag == selectedTag }
    }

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
                                text = if (isBengali) "টপার্স উত্তর লেখার গাইড" else "Toppers Writing Guide",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) "বোর্ড পরীক্ষায় ৯০+ নম্বরের প্রামাণ্য কৌশল" else "Proven blueprint for 90+ board scores",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("toppers_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "পিছনে যান" else "Back"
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Editorial Illustrated Hero Card
                item(key = "toppers_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_tool_trophy),
                                contentDescription = if (isBengali) "টপার্স গাইড" else "Toppers Guide",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = ExamGold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (isBengali) "${guides.size.toBengaliDigits()}টি প্রামাণ্য কৌশল" else "${guides.size} Proven Strategies",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp
                                        ),
                                        color = Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = if (isBengali) "টপারদের পরীক্ষার কৌশল" else "Board Toppers Strategy",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBengali) {
                                        "পড়ার পাশাপাশি খাতায় উপস্থাপনা ও সময় নিয়ন্ত্রণই নির্ধারণ করে ৯৫%+ নম্বরের সাফল্য।"
                                    } else {
                                        "Smart presentation and time management turn thorough study into 95%+ scores."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Category Filter Pills
                item(key = "toppers_filter_row") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            val isAll = selectedTag == null
                            Surface(
                                onClick = { selectedTag = null },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isAll) colorScheme.primary else colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isAll) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.7f)
                                )
                            ) {
                                Text(
                                    text = if (isBengali) "সব কৌশল" else "All",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isAll) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        items(allTags) { tag ->
                            val selected = selectedTag == tag
                            Surface(
                                onClick = { selectedTag = if (selected) null else tag },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) colorScheme.primary else colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.7f)
                                )
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Accordion Guide Cards
                items(visibleGuides, key = { it.id }) { tip ->
                    val isExpanded = expandedId == tip.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isExpanded) tip.color.copy(alpha = 0.65f) else colorScheme.outlineVariant.copy(alpha = 0.65f)
                        ),
                        shadowElevation = if (isExpanded) 1.dp else 0.5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { expandedId = if (isExpanded) null else tip.id }
                            .testTag("topper_tip_${tip.id}")
                    ) {
                        Column(modifier = Modifier.padding(15.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tip.color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tip.icon,
                                        contentDescription = null,
                                        tint = tip.color,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = tip.color.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = tip.tag,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = tip.color,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = tip.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colorScheme.onSurface
                                    )
                                }

                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) {
                                        if (isBengali) "সংকুচিত করুন" else "Collapse"
                                    } else {
                                        if (isBengali) "বিস্তারিত দেখুন" else "Expand"
                                    },
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = tip.summary,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = colorScheme.onSurfaceVariant
                            )

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .padding(top = 12.dp)
                                        .fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    tip.detailedGuidance.forEachIndexed { idx, point ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(tip.color.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = (idx + 1).toBengaliDigits(),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = tip.color
                                                    )
                                                }
                                                Text(
                                                    text = point,
                                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                                    color = colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "toppers_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
