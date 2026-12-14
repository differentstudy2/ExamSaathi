package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.data.model.FormulaSheetItem
import com.example.data.model.MapAndFormulaRepository
import com.example.data.model.MapPointingItem
import com.example.data.model.toBengaliDigits
import com.example.ui.components.StudioAdaptiveContainer
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.TertiaryAmber
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.DeshExamViewModel
import kotlin.math.hypot

private const val FORMULA_PREFS = "formula_vault_prefs"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapFormulaVaultScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // 0 = Map Pointing, 1 = Formula Vault
    var activeMainTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("map_formula_vault_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBengali) "ম্যাপ পয়েন্টিং ও ফর্মুলা ভল্ট" else "Map Pointing & Formulas",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) "WBBSE মাধ্যমিক স্পেশাল প্র্যাকটিস" else "WBBSE Board Exam Essentials",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("map_formula_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "পিছনে যান" else "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        StudioAdaptiveContainer(
            modifier = Modifier
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Segmented Tab Bar
                TabRow(
                    selectedTabIndex = activeMainTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = activeMainTab == 0,
                        onClick = { activeMainTab = 0 },
                        modifier = Modifier.testTag("tab_map_pointing"),
                        text = {
                            Text(
                                text = if (isBengali) "ম্যাপ পয়েন্টিং (১০ নম্বর)" else "Map Pointing",
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        icon = { Icon(Icons.Default.Public, contentDescription = null) }
                    )
                    Tab(
                        selected = activeMainTab == 1,
                        onClick = { activeMainTab = 1 },
                        modifier = Modifier.testTag("tab_formula_vault"),
                        text = {
                            Text(
                                text = if (isBengali) "ফর্মুলা চিট-শিট" else "Formula Vault",
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        icon = { Icon(Icons.Default.Functions, contentDescription = null) }
                    )
                }

                if (activeMainTab == 0) {
                    InteractiveMapPointingTab(
                        isBengali = isBengali,
                        onPracticeCompleted = { score ->
                            val xp = (score * 8).coerceAtLeast(10)
                            val coins = (score * 2).coerceAtLeast(3)
                            viewModel.addRewardBonus(xp = xp, coins = coins)
                        }
                    )
                } else {
                    FormulaCheatSheetTab(
                        context = context,
                        isBengali = isBengali
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveMapPointingTab(
    isBengali: Boolean,
    onPracticeCompleted: (Int) -> Unit
) {
    var subjectFilter by remember { mutableStateOf("geography") } // "geography" or "history"
    var isPracticeMode by remember { mutableStateOf(false) }

    val subjectPoints = remember(subjectFilter) {
        MapAndFormulaRepository.mapPoints.filter { it.subject == subjectFilter }
    }

    var selectedLearnPoint by remember(subjectFilter) { mutableStateOf(subjectPoints.first()) }

    // Practice drill state (5-question pin accuracy drill)
    var drillQueue by remember(subjectFilter) { mutableStateOf(subjectPoints.shuffled().take(5)) }
    var drillIndex by remember(subjectFilter) { mutableIntStateOf(0) }
    var userTapNorm by remember { mutableStateOf<Offset?>(null) }
    var drillScore by remember(subjectFilter) { mutableIntStateOf(0) }
    var lastAccuracyLabel by remember { mutableStateOf<String?>(null) }
    var drillFinished by remember(subjectFilter) { mutableStateOf(false) }

    val currentTarget = if (isPracticeMode) {
        drillQueue.getOrNull(drillIndex) ?: subjectPoints.first()
    } else {
        selectedLearnPoint
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Subject + Mode Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = subjectFilter == "geography",
                        onClick = {
                            subjectFilter = "geography"
                            userTapNorm = null
                            lastAccuracyLabel = null
                        },
                        label = { Text(if (isBengali) "ভূগোল" else "Geography") },
                        modifier = Modifier.testTag("map_filter_geo")
                    )
                    FilterChip(
                        selected = subjectFilter == "history",
                        onClick = {
                            subjectFilter = "history"
                            userTapNorm = null
                            lastAccuracyLabel = null
                        },
                        label = { Text(if (isBengali) "ইতিহাস" else "History") },
                        modifier = Modifier.testTag("map_filter_hist")
                    )
                }

                FilledTonalButton(
                    onClick = {
                        isPracticeMode = !isPracticeMode
                        userTapNorm = null
                        lastAccuracyLabel = null
                        if (isPracticeMode) {
                            drillQueue = subjectPoints.shuffled().take(5)
                            drillIndex = 0
                            drillScore = 0
                            drillFinished = false
                        }
                    },
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("map_toggle_practice_btn")
                ) {
                    Icon(
                        imageVector = if (isPracticeMode) Icons.Default.Visibility else Icons.Default.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPracticeMode) {
                            if (isBengali) "শিখুন" else "Learn"
                        } else {
                            if (isBengali) "প্র্যাকটিস" else "Practice"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Prompt / Info Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isPracticeMode) PrimaryIndigo.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, if (isPracticeMode) PrimaryIndigo.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isPracticeMode && drillFinished) {
                        Text(
                            text = if (isBengali) {
                                "অভিনন্দন! ম্যাপ প্র্যাকটিস সম্পূর্ণ: ${drillScore.toBengaliDigits()}/${drillQueue.size.toBengaliDigits()} সঠিক (+XP বোনাস)"
                            } else {
                                "Drill Complete! Score: $drillScore/${drillQueue.size} (+XP Bonus awarded)"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CorrectGreen
                        )
                        Button(
                            onClick = {
                                drillQueue = subjectPoints.shuffled().take(5)
                                drillIndex = 0
                                drillScore = 0
                                userTapNorm = null
                                lastAccuracyLabel = null
                                drillFinished = false
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (isBengali) "আবার প্র্যাকটিস করুন" else "Play Another Round")
                        }
                    } else if (isPracticeMode) {
                        Text(
                            text = if (isBengali) {
                                "প্রশ্ন ${(drillIndex + 1).toBengaliDigits()}/${drillQueue.size.toBengaliDigits()} • মানচিত্রে চিহ্নিত করুন:"
                            } else {
                                "Pin ${drillIndex + 1}/${drillQueue.size} • Tap on the map to locate:"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryIndigo
                        )
                        Text(
                            text = if (isBengali) currentTarget.nameBn else currentTarget.nameEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!lastAccuracyLabel.isNullOrBlank()) {
                            Text(
                                text = lastAccuracyLabel!!,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SecondaryEmerald
                            )
                            Button(
                                onClick = {
                                    userTapNorm = null
                                    lastAccuracyLabel = null
                                    if (drillIndex + 1 < drillQueue.size) {
                                        drillIndex++
                                    } else {
                                        drillFinished = true
                                        onPracticeCompleted(drillScore)
                                    }
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("map_next_pin_btn")
                            ) {
                                Text(
                                    if (drillIndex + 1 < drillQueue.size) {
                                        if (isBengali) "পরবর্তী স্থান →" else "Next Location →"
                                    } else {
                                        if (isBengali) "ফলাফল দেখুন" else "Finish & Claim XP"
                                    }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = if (isBengali) currentTarget.nameBn else currentTarget.nameEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryIndigo
                        )
                        Text(
                            text = if (isBengali) currentTarget.hintBn else currentTarget.hintEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Interactive India Vector Canvas Map
        item {
            IndiaInteractiveMapCanvas(
                allPoints = subjectPoints,
                activePoint = currentTarget,
                isPracticeMode = isPracticeMode,
                userTapNorm = userTapNorm,
                onMapTap = { normOffset ->
                    if (isPracticeMode && !drillFinished && userTapNorm == null) {
                        userTapNorm = normOffset
                        val dist = hypot(
                            (normOffset.x - currentTarget.normX).toDouble(),
                            (normOffset.y - currentTarget.normY).toDouble()
                        )
                        if (dist <= 0.13) {
                            drillScore++
                            lastAccuracyLabel = if (isBengali) {
                                "একদম নিখুঁত! (+১ নম্বর) — ${currentTarget.hintBn}"
                            } else {
                                "Bullseye! (+1 point) — ${currentTarget.hintEn}"
                            }
                        } else if (dist <= 0.22) {
                            drillScore++
                            lastAccuracyLabel = if (isBengali) {
                                "খুব কাছাকাছি! (+১ নম্বর) — সবুজ পিনটি আসল অবস্থান।"
                            } else {
                                "Very close! (+1 point) — Green pin shows exact spot."
                            }
                        } else {
                            lastAccuracyLabel = if (isBengali) {
                                "একটু দূরে পড়েছে — সবুজ পিনে সঠিক অবস্থানটি দেখে নাও।"
                            } else {
                                "Slightly off — check the green pin for the exact location."
                            }
                        }
                    } else if (!isPracticeMode) {
                        // Select nearest point in Learn mode
                        val nearest = subjectPoints.minByOrNull { pt ->
                            hypot((normOffset.x - pt.normX).toDouble(), (normOffset.y - pt.normY).toDouble())
                        }
                        if (nearest != null) {
                            selectedLearnPoint = nearest
                        }
                    }
                }
            )
        }

        // Location Chips List (Learn Mode)
        if (!isPracticeMode) {
            item {
                Text(
                    text = if (isBengali) "বোর্ড পরীক্ষার গুরুত্বপূর্ণ স্থানসমূহ (ট্যাপ করে দেখুন)" else "High-Yield Board Locations (Tap to highlight)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            items(subjectPoints, key = { it.id }) { point ->
                val isSelected = point.id == selectedLearnPoint.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) PrimaryIndigo.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedLearnPoint = point }
                        .testTag("map_point_item_${point.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else PrimaryIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBengali) point.nameBn else point.nameEn,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (isBengali) point.categoryBn else point.categoryEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndiaInteractiveMapCanvas(
    allPoints: List<MapPointingItem>,
    activePoint: MapPointingItem,
    isPracticeMode: Boolean,
    userTapNorm: Offset?,
    onMapTap: (Offset) -> Unit
) {
    val oceanBg = Color(0xFFE0F2FE)
    val landFill = Color(0xFFFEF3C7)
    val landStroke = Color(0xFFD97706)
    val gridColor = Color(0xFF94A3B8).copy(alpha = 0.25f)

    // Stylized silhouette polygon of India in normalized (0..1, 0..1) coordinates
    val indiaOutline = remember {
        listOf(
            Offset(0.32f, 0.06f), // Ladakh / J&K north
            Offset(0.45f, 0.08f),
            Offset(0.49f, 0.17f), // Himachal / Uttarakhand
            Offset(0.54f, 0.27f), // Nepal border west
            Offset(0.66f, 0.34f), // Sikkim
            Offset(0.75f, 0.33f), // Bhutan / Arunachal
            Offset(0.92f, 0.31f), // Arunachal east
            Offset(0.87f, 0.44f), // Manipur / Mizoram
            Offset(0.81f, 0.50f), // Tripura
            Offset(0.73f, 0.43f), // Bangladesh north
            Offset(0.71f, 0.53f), // Sundarbans / WB coast
            Offset(0.61f, 0.60f), // Odisha / Chilika
            Offset(0.51f, 0.70f), // Andhra coast
            Offset(0.47f, 0.84f), // Tamil Nadu / Coromandel
            Offset(0.39f, 0.94f), // Kanyakumari
            Offset(0.33f, 0.85f), // Kerala / Malabar
            Offset(0.28f, 0.72f), // Karnataka / Goa
            Offset(0.24f, 0.58f), // Maharashtra / Dandi
            Offset(0.14f, 0.54f), // Saurashtra / Junagadh
            Offset(0.12f, 0.46f), // Kutch
            Offset(0.19f, 0.38f), // Rajasthan / Thar
            Offset(0.27f, 0.24f), // Punjab
            Offset(0.25f, 0.14f)  // Kashmir west
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .testTag("india_map_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(oceanBg, Color(0xFFBAE6FD))
                    )
                )
                .pointerInput(isPracticeMode, activePoint.id, userTapNorm) {
                    detectTapGestures { offset ->
                        val normX = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val normY = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                        onMapTap(Offset(normX, normY))
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // Subtle latitude/longitude grid lines
            for (i in 1..4) {
                val gx = w * (i / 5f)
                val gy = h * (i / 5f)
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            }

            // Draw India outline polygon
            val path = Path().apply {
                val first = indiaOutline.first()
                moveTo(first.x * w, first.y * h)
                indiaOutline.drop(1).forEach { pt ->
                    lineTo(pt.x * w, pt.y * h)
                }
                close()
            }
            drawPath(path = path, color = landFill)
            drawPath(
                path = path,
                color = landStroke,
                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw Tropic of Cancer dashed line (~23.5°N -> y ~ 0.49)
            drawLine(
                color = PrimaryIndigo.copy(alpha = 0.35f),
                start = Offset(w * 0.10f, h * 0.49f),
                end = Offset(w * 0.88f, h * 0.49f),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
            )

            if (!isPracticeMode) {
                // Draw all subject pins
                allPoints.forEach { pt ->
                    val center = Offset(pt.normX * w, pt.normY * h)
                    val isSelected = pt.id == activePoint.id
                    if (isSelected) {
                        drawCircle(
                            color = PrimaryIndigo.copy(alpha = 0.25f),
                            radius = 28f,
                            center = center
                        )
                        drawCircle(color = PrimaryIndigo, radius = 12f, center = center)
                        drawCircle(color = Color.White, radius = 5f, center = center)
                    } else {
                        drawCircle(color = Color(0xFF475569).copy(alpha = 0.7f), radius = 7f, center = center)
                    }
                }
            } else if (userTapNorm != null) {
                val tapCenter = Offset(userTapNorm.x * w, userTapNorm.y * h)
                val targetCenter = Offset(activePoint.normX * w, activePoint.normY * h)
                // Connecting line between user tap and exact location
                drawLine(
                    color = WrongRed.copy(alpha = 0.7f),
                    start = tapCenter,
                    end = targetCenter,
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
                // User's tapped pin (Amber/Red)
                drawCircle(color = TertiaryAmber, radius = 11f, center = tapCenter)
                drawCircle(color = Color.White, radius = 4f, center = tapCenter)
                // Correct target pin (Emerald Green)
                drawCircle(color = CorrectGreen.copy(alpha = 0.28f), radius = 26f, center = targetCenter)
                drawCircle(color = CorrectGreen, radius = 12f, center = targetCenter)
                drawCircle(color = Color.White, radius = 5f, center = targetCenter)
            }
        }
    }
}

@Composable
private fun FormulaCheatSheetTab(
    context: Context,
    isBengali: Boolean
) {
    val prefs = remember { context.getSharedPreferences(FORMULA_PREFS, Context.MODE_PRIVATE) }
    var bookmarkedIds by remember {
        mutableStateOf(prefs.getStringSet("saved_formulas", emptySet())?.toSet() ?: emptySet())
    }
    var selectedSubject by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(selectedSubject, searchQuery, bookmarkedIds) {
        MapAndFormulaRepository.formulas.filter { item ->
            val matchesSubject = when (selectedSubject) {
                "all" -> true
                "saved" -> item.id in bookmarkedIds
                else -> item.subjectKey == selectedSubject
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                item.titleBn.lowercase().contains(q) ||
                item.titleEn.lowercase().contains(q) ||
                item.chapterBn.lowercase().contains(q) ||
                item.chapterEn.lowercase().contains(q) ||
                item.formula.lowercase().contains(q)
            matchesSubject && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(if (isBengali) "সূত্র বা অধ্যায় খুঁজুন (যেমন ওহম, ত্রিকোণমিতি)..." else "Search formulas or chapters...")
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("formula_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf(
                    "all" to if (isBengali) "সব সূত্র" else "All",
                    "math" to if (isBengali) "গণিত" else "Math",
                    "physics" to if (isBengali) "ভৌতবিজ্ঞান" else "Physical Sci",
                    "biology" to if (isBengali) "জীবনবিজ্ঞান" else "Life Sci",
                    "saved" to if (isBengali) "সংরক্ষিত (${bookmarkedIds.size.toBengaliDigits()})" else "Saved (${bookmarkedIds.size})"
                )
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = selectedSubject == key,
                        onClick = { selectedSubject = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("formula_chip_$key")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val isSaved = item.id in bookmarkedIds
            FormulaCard(
                item = item,
                isSaved = isSaved,
                isBengali = isBengali,
                onToggleSave = {
                    val updated = if (isSaved) bookmarkedIds - item.id else bookmarkedIds + item.id
                    bookmarkedIds = updated
                    prefs.edit { putStringSet("saved_formulas", updated) }
                }
            )
        }
    }
}

@Composable
private fun FormulaCard(
    item: FormulaSheetItem,
    isSaved: Boolean,
    isBengali: Boolean,
    onToggleSave: () -> Unit
) {
    val accent = when (item.subjectKey) {
        "math" -> PrimaryIndigo
        "physics" -> Color(0xFF0284C7)
        else -> SecondaryEmerald
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("formula_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isBengali) item.chapterBn else item.chapterEn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("formula_bookmark_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isBengali) "সংরক্ষণ করুন" else "Bookmark formula",
                        tint = if (isSaved) TertiaryAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = if (isBengali) item.titleBn else item.titleEn,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.formula,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = accent,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = if (isBengali) item.noteBn else item.noteEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
