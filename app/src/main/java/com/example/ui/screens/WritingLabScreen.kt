package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.DoubtAiService
import com.example.data.ai.TutorResponseMode
import com.example.data.model.AcademicClassProvider
import com.example.ui.components.StudioAdaptiveContainer
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryEmerald
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.DeshExamViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class WritingCategory(
    val labelBn: String,
    val labelEn: String,
    val maxMarks: Int,
    val samplePromptsBn: List<String>,
    val samplePromptsEn: List<String>
) {
    ESSAY(
        labelBn = "প্রবন্ধ রচনা",
        labelEn = "Essay",
        maxMarks = 10,
        samplePromptsBn = listOf(
            "দৈনন্দিন জীবনে বিজ্ঞান ও কুসংস্কার দূরীকরণ",
            "পরিবেশ রক্ষায় ছাত্রছাত্রীদের ভূমিকা",
            "বাংলার উৎসব ও সম্প্রীতি"
        ),
        samplePromptsEn = listOf(
            "Role of Science in Daily Life",
            "Students' Duty in Protecting the Environment",
            "Importance of Reading Newspaper"
        )
    ),
    REPORT(
        labelBn = "প্রতিবেদন",
        labelEn = "Report",
        maxMarks = 5,
        samplePromptsBn = listOf(
            "'নিরাপদ ড্রাইভ সেভ লাইফ' — সচেতনতা শিবির নিয়ে সংবাদপত্রের প্রতিবেদন",
            "বিদ্যালয়ে বৃক্ষরোপণ উৎসব উদ্‌যাপন নিয়ে প্রতিবেদন"
        ),
        samplePromptsEn = listOf(
            "Newspaper report on Safe Drive Save Life campaign",
            "Report on Tree Plantation Day held at your school"
        )
    ),
    LETTER(
        labelBn = "চিঠি / আবেদন",
        labelEn = "Letter",
        maxMarks = 10,
        samplePromptsBn = listOf(
            "প্লাস্টিক বর্জনের প্রয়োজনীয়তা জানিয়ে সংবাদপত্রের সম্পাদকের কাছে চিঠি",
            "পরীক্ষার প্রস্তুতি জানিয়ে বন্ধুকে চিঠি"
        ),
        samplePromptsEn = listOf(
            "Letter to the Editor regarding reckless driving in your locality",
            "Letter to your friend describing your Madhyamik preparation"
        )
    ),
    TRANSLATION(
        labelBn = "বঙ্গানুবাদ",
        labelEn = "Translation",
        maxMarks = 4,
        samplePromptsBn = listOf(
            "Honesty is the best policy. An honest man is respected by all. Truthfulness brings peace of mind."
        ),
        samplePromptsEn = listOf(
            "Translate: Honesty is the best policy. An honest man is respected by all."
        )
    ),
    NOTICE_STORY(
        labelBn = "Notice / Story",
        labelEn = "Notice & Story",
        maxMarks = 10,
        samplePromptsBn = listOf(
            "Notice: Inter-School Quiz Competition at your school",
            "Story: A thirsty crow finds a pitcher with very little water..."
        ),
        samplePromptsEn = listOf(
            "Write a Notice for an Inter-School Science Exhibition",
            "Write a Story based on 'Unity is Strength'"
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingLabScreen(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val aiService = remember { DoubtAiService() }

    var selectedCategory by remember { mutableStateOf(WritingCategory.ESSAY) }
    var topicInput by remember(selectedCategory, isBengali) {
        mutableStateOf(
            if (isBengali) selectedCategory.samplePromptsBn.first()
            else selectedCategory.samplePromptsEn.first()
        )
    }
    var draftText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var aiEvaluation by remember { mutableStateOf("") }
    var isEvaluating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var rewardedThisDraft by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val raw = BitmapFactory.decodeStream(stream)
                        if (raw != null && maxOf(raw.width, raw.height) > 1280) {
                            val ratio = 1280f / maxOf(raw.width, raw.height).toFloat()
                            Bitmap.createScaledBitmap(
                                raw,
                                (raw.width * ratio).toInt().coerceAtLeast(1),
                                (raw.height * ratio).toInt().coerceAtLeast(1),
                                true
                            )
                        } else raw
                    }
                }.getOrNull()
                withContext(Dispatchers.Main) {
                    attachedBitmap = bmp
                }
            }
        }
    }

    val className = remember(profile.classId, isBengali) {
        val cls = AcademicClassProvider.getClassById(AcademicClassProvider.normalizeToWbbseClassId(profile.classId))
        if (isBengali) cls?.nameBengali ?: "দশম শ্রেণি" else cls?.nameEnglish ?: "Class 10"
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("writing_lab_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBengali) "রচনা ও রাইটিং স্কিল AI ল্যাব" else "Writing Skill AI Lab",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali) "বোর্ড-স্টাইল মূল্যায়ন, বানান সংশোধন ও আদর্শ উত্তর" else "Board-Style Grading, Grammar & Model Drafts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("writing_lab_back_btn")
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0F766E), Color(0xFF0284C7))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBengali) "খাতা লিখে বা ছবি তুলে AI পরীক্ষককে দেখান" else "Type or Scan Handwritten Answer for AI Grading",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = if (isBengali) "প্রতিবেদন, রচনা, চিঠি, Notice ও বঙ্গানুবাদে পূর্ণ নম্বর পাওয়ার কৌশল শিখুন।"
                                    else "Get WBBSE examiner scores, spelling fixes, and full-marks rewrites.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }

                // Category Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WritingCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = cat
                                    aiEvaluation = ""
                                    errorMessage = null
                                    rewardedThisDraft = false
                                },
                                label = { Text(if (isBengali) cat.labelBn else cat.labelEn) },
                                modifier = Modifier.testTag("writing_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                // Sample Prompts for Selected Category
                item {
                    val prompts = if (isBengali) selectedCategory.samplePromptsBn else selectedCategory.samplePromptsEn
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isBengali) "জনপ্রিয় বোর্ড টপিক (বেছে নিন অথবা নিজে লিখুন):" else "Board Prompts (Tap to select or write your own):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(prompts) { sample ->
                                AssistChip(
                                    onClick = { topicInput = sample },
                                    label = {
                                        Text(
                                            text = sample,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.widthIn(max = 260.dp)
                                )
                            }
                        }
                    }
                }

                // Topic Input
                item {
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text(if (isBengali) "বিষয় / শিরোনাম" else "Topic / Prompt") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("writing_topic_input")
                    )
                }

                // Student Writing Input + Photo Picker
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = draftText,
                            onValueChange = {
                                draftText = it
                                rewardedThisDraft = false
                            },
                            label = {
                                Text(
                                    if (isBengali) "এখানে আপনার লেখা টাইপ করুন (অথবা নিচে খাতার ছবি যোগ করুন)"
                                    else "Type your answer here (or attach a handwritten notebook photo below)"
                                )
                            },
                            minLines = 5,
                            maxLines = 10,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("writing_draft_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("writing_attach_photo_btn")
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (attachedBitmap != null) {
                                        if (isBengali) "ছবি বদলান" else "Change Photo"
                                    } else {
                                        if (isBengali) "খাতার ছবি দিন" else "Add Photo"
                                    },
                                    maxLines = 1
                                )
                            }

                            Button(
                                enabled = !isEvaluating && (draftText.isNotBlank() || attachedBitmap != null),
                                onClick = {
                                    isEvaluating = true
                                    errorMessage = null
                                    aiEvaluation = ""
                                    val promptToSend = buildString {
                                        appendLine("WBBSE Writing Skill Evaluation (${selectedCategory.labelEn} / ${selectedCategory.labelBn}, Full Marks: ${selectedCategory.maxMarks}).")
                                        appendLine("Topic: $topicInput")
                                        if (draftText.isNotBlank()) {
                                            appendLine("Student's Written Draft:")
                                            appendLine(draftText)
                                        } else {
                                            appendLine("Please read the attached handwritten answer sheet image carefully.")
                                        }
                                        appendLine()
                                        appendLine("Provide structured WBBSE board examiner feedback:")
                                        appendLine("1) Estimated Marks out of ${selectedCategory.maxMarks}")
                                        appendLine("2) What is strong (structure, format, ideas)")
                                        appendLine("3) Exact spelling/grammar/format corrections")
                                        appendLine("4) Improved full-marks board model answer")
                                    }
                                    scope.launch {
                                        try {
                                            val finalText = aiService.streamDoubtSolution(
                                                prompt = promptToSend,
                                                bitmap = attachedBitmap,
                                                subject = if (selectedCategory == WritingCategory.NOTICE_STORY) "English Writing" else "Bengali / English Writing",
                                                studentClassId = profile.classId,
                                                studentClassName = className,
                                                mode = TutorResponseMode.GRADE_SHEET,
                                                isBengali = isBengali,
                                                history = emptyList(),
                                                onFirstChunkOrUpdate = { streamed ->
                                                    aiEvaluation = streamed
                                                }
                                            )
                                            aiEvaluation = finalText
                                            if (!rewardedThisDraft && finalText.isNotBlank()) {
                                                rewardedThisDraft = true
                                                viewModel.addRewardBonus(xp = 20, coins = 5)
                                            }
                                        } catch (e: Throwable) {
                                            errorMessage = e.localizedMessage
                                                ?: if (isBengali) "AI মূল্যায়ন করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                                                else "Unable to evaluate right now. Please check your connection and retry."
                                        } finally {
                                            isEvaluating = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("writing_evaluate_btn")
                            ) {
                                if (isEvaluating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = if (isEvaluating) {
                                        if (isBengali) "যাচাই হচ্ছে..." else "Grading..."
                                    } else {
                                        if (isBengali) "AI মূল্যায়ন" else "Grade with AI"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (attachedBitmap != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                Image(
                                    bitmap = attachedBitmap!!.asImageBitmap(),
                                    contentDescription = if (isBengali) "সংযুক্ত খাতার ছবি" else "Attached handwritten sheet",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                FilledIconButton(
                                    onClick = { attachedBitmap = null },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isBengali) "ছবি সরান" else "Remove image"
                                    )
                                }
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WrongRed.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = WrongRed,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                if (aiEvaluation.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("writing_evaluation_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.FactCheck, contentDescription = null, tint = SecondaryEmerald)
                                    Text(
                                        text = if (isBengali) "AI বোর্ড পরীক্ষকের মূল্যায়ন (+২০ XP)" else "AI Examiner Evaluation (+20 XP)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SecondaryEmerald
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(
                                    text = aiEvaluation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
