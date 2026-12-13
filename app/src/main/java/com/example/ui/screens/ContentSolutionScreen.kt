package com.example.ui.screens

import android.widget.TextView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.ScrollAwareHeaderVisibility
import com.example.ui.theme.rememberScrollAwareHeaderState
import io.noties.markwon.Markwon

private data class ParsedReadingContent(
    val summary: String,
    val keyPoints: List<String>,
    val extraNotesMarkdown: String?
)

/**
 * Converts raw JSON/Markdown schema keys (especially in Class 10 notes & solutions such as
 * `## intro`, `## sections`, `**heading:**`, `**bullets:**`, `## keyPoints`, `## examFocus`,
 * `## commonMistakes`, `## quickRevision`, etc.) into clean, reader-friendly Bengali/English headings.
 */
fun sanitizeSchemaHeadingsMarkdown(markdown: String, isBengali: Boolean = true): String {
    if (markdown.isBlank()) return ""

    val headingMapBn = mapOf(
        "intro" to "ভূমিকা",
        "introduction" to "ভূমিকা",
        "overview" to "সংক্ষিপ্ত পরিচিতি",
        "summary" to "সারসংক্ষেপ",
        "keypoints" to "মূল পয়েন্টসমূহ",
        "key_points" to "মূল পয়েন্টসমূহ",
        "key points" to "মূল পয়েন্টসমূহ",
        "timeline" to "সময়রেখা",
        "examfocus" to "পরীক্ষার বিশেষ গুরুত্ব",
        "exam_focus" to "পরীক্ষার বিশেষ গুরুত্ব",
        "exam focus" to "পরীক্ষার বিশেষ গুরুত্ব",
        "examtips" to "পরীক্ষার টিপস",
        "keyformulasorfacts" to "মূল সূত্র ও তথ্য",
        "keyfacts" to "গুরুত্বপূর্ণ তথ্য",
        "formulas" to "প্রয়োজনীয় সূত্রাবলী",
        "commonmistakes" to "সাধারণ ভুল ও সতর্কতা",
        "quickrevision" to "দ্রুত রিভিশন",
        "diagramstodraw" to "গুরুত্বপূর্ণ চিত্র",
        "calculationreminders" to "হিসাবের সতর্কতা",
        "causeeffectchains" to "কারণ ও ফলাফল",
        "keydatespersons" to "গুরুত্বপূর্ণ সাল ও ব্যক্তিত্ব",
        "mapchronologyreminders" to "মানচিত্র ও কালানুক্রম",
        "processconditions" to "প্রক্রিয়া ও শর্তাবলী",
        "concepts" to "মূল ধারণা",
        "examples" to "উদাহরণ",
        "notes" to "নোটস",
        "conclusion" to "উপসংহার",
        "solution" to "সমাধান",
        "solutions" to "সমাধান",
        "answers" to "উত্তরমালা"
    )

    val headingMapEn = mapOf(
        "intro" to "Introduction",
        "introduction" to "Introduction",
        "overview" to "Overview",
        "summary" to "Summary",
        "keypoints" to "Key Points",
        "key_points" to "Key Points",
        "key points" to "Key Points",
        "timeline" to "Timeline",
        "examfocus" to "Exam Focus",
        "exam_focus" to "Exam Focus",
        "exam focus" to "Exam Focus",
        "examtips" to "Exam Tips",
        "keyformulasorfacts" to "Key Formulas & Facts",
        "keyfacts" to "Key Facts",
        "formulas" to "Important Formulas",
        "commonmistakes" to "Common Mistakes",
        "quickrevision" to "Quick Revision",
        "diagramstodraw" to "Important Diagrams",
        "calculationreminders" to "Calculation Reminders",
        "causeeffectchains" to "Cause & Effect",
        "keydatespersons" to "Key Dates & Personalities",
        "mapchronologyreminders" to "Map & Chronology Notes",
        "processconditions" to "Process & Conditions",
        "concepts" to "Core Concepts",
        "examples" to "Examples",
        "notes" to "Notes",
        "conclusion" to "Conclusion",
        "solution" to "Solution",
        "solutions" to "Solutions",
        "answers" to "Answers"
    )

    val out = mutableListOf<String>()
    val headingRegex = Regex("^\\*\\*heading\\s*:?\\*\\*\\s*(.*)$", RegexOption.IGNORE_CASE)
    val plainHeadingRegex = Regex("^heading\\s*:\\s*(.*)$", RegexOption.IGNORE_CASE)
    val bulletsWrapperRegex = Regex("^\\*\\*bullets\\s*:?\\*\\*\\s*:?$", RegexOption.IGNORE_CASE)
    val plainBulletsWrapperRegex = Regex("^bullets\\s*:$", RegexOption.IGNORE_CASE)
    val processRegex = Regex("^\\*\\*process\\s*:?\\*\\*\\s*(.*)$", RegexOption.IGNORE_CASE)
    val conditionsRegex = Regex("^\\*\\*conditions\\s*:?\\*\\*\\s*(.*)$", RegexOption.IGNORE_CASE)

    for (rawLine in markdown.lines()) {
        val trimmed = rawLine.trim()
        if (trimmed.isEmpty()) {
            if (out.isNotEmpty() && out.last().isNotEmpty()) {
                out.add("")
            }
            continue
        }

        // Strip wrapper-only `## sections` / `## section` headings
        if (trimmed.startsWith("## ")) {
            val rawHeading = trimmed.removePrefix("## ").trim()
            val normalizedKey = rawHeading.lowercase().replace(" ", "").replace("_", "").replace("-", "")
            if (normalizedKey == "sections" || normalizedKey == "section" || normalizedKey == "content") {
                continue
            }
            val mapped = if (isBengali) headingMapBn[normalizedKey] else headingMapEn[normalizedKey]
            if (mapped != null) {
                out.add("## $mapped")
            } else {
                out.add(rawLine)
            }
            continue
        }

        // Transform `**heading:** Title` -> `### Title`
        val headingMatch = headingRegex.find(trimmed) ?: plainHeadingRegex.find(trimmed)
        if (headingMatch != null) {
            val headingTitle = headingMatch.groupValues[1].trim().removePrefix(":").trim()
            if (headingTitle.isNotBlank()) {
                if (out.isNotEmpty() && out.last().isNotEmpty()) out.add("")
                out.add("### $headingTitle")
            }
            continue
        }

        // Strip standalone `**bullets:**` wrapper line
        if (bulletsWrapperRegex.matches(trimmed) || plainBulletsWrapperRegex.matches(trimmed)) {
            continue
        }

        // Localize `**process:**` and `**conditions:**` in Class 10 solution notes
        val procMatch = processRegex.find(trimmed)
        if (procMatch != null) {
            val label = if (isBengali) "প্রক্রিয়া:" else "Process:"
            out.add("**$label** ${procMatch.groupValues[1].trim()}")
            continue
        }
        val condMatch = conditionsRegex.find(trimmed)
        if (condMatch != null) {
            val label = if (isBengali) "শর্তাবলী:" else "Conditions:"
            out.add("**$label** ${condMatch.groupValues[1].trim()}")
            continue
        }

        out.add(rawLine)
    }

    return out.joinToString("\n").trim()
}

private fun parseReadingContent(
    contentData: String?,
    topicSummary: String?,
    topicKeyPoints: List<String>,
    topicAuthor: String?,
    isBengali: Boolean
): ParsedReadingContent {
    val sanitizedRaw = sanitizeSchemaHeadingsMarkdown(contentData.orEmpty(), isBengali)
    val lines = sanitizedRaw.lines()

    val extractedBullets = mutableListOf<String>()
    val summaryParagraphs = mutableListOf<String>()
    var inKeyPointsSection = false
    var inSummarySection = false

    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) continue
        if (trimmed.startsWith("# ") && !trimmed.startsWith("## ")) {
            continue
        }
        if (trimmed.startsWith("### ")) {
            continue
        }
        if (trimmed.startsWith("## ")) {
            val heading = trimmed.removePrefix("## ").trim()
            inKeyPointsSection = heading.contains("পয়েন্ট") ||
                heading.contains("পয়েন্ট") ||
                heading.contains("Key Points", ignoreCase = true) ||
                heading.contains("গুরুত্বপূর্ণ")
            inSummarySection = heading.contains("সারসংক্ষেপ") ||
                heading.contains("ভূমিকা") ||
                heading.contains("পরিচিতি") ||
                heading.contains("Summary", ignoreCase = true) ||
                heading.contains("Introduction", ignoreCase = true) ||
                heading.contains("Overview", ignoreCase = true)
            continue
        }
        val isBullet = trimmed.startsWith("* ") ||
            trimmed.startsWith("- ") ||
            trimmed.startsWith("• ")
        if (isBullet) {
            val cleanPoint = trimmed
                .removePrefix("* ")
                .removePrefix("- ")
                .removePrefix("• ")
                .replace("**", "")
                .trim()
            if (cleanPoint.isNotBlank()) {
                extractedBullets.add(cleanPoint)
            }
        } else if (!inKeyPointsSection) {
            val cleanLine = trimmed.replace("**", "").trim()
            if (cleanLine.isNotBlank() && (inSummarySection || summaryParagraphs.size < 2)) {
                summaryParagraphs.add(cleanLine)
            }
        }
    }

    val resolvedSummary = when {
        !topicSummary.isNullOrBlank() -> topicSummary.trim()
        summaryParagraphs.isNotEmpty() -> summaryParagraphs.joinToString("\n\n")
        sanitizedRaw.isNotBlank() && extractedBullets.isEmpty() ->
            sanitizedRaw.replace(Regex("^#+\\s*", RegexOption.MULTILINE), "").trim()
        else -> if (isBengali) "এই টপিকের সারসংক্ষেপ এখনো যোগ হয়নি।" else "Summary for this topic is not available yet."
    }

    val mergedPoints = buildList {
        val cleanAuthor = topicAuthor?.trim().orEmpty()
        val sourcePoints = if (topicKeyPoints.isNotEmpty()) topicKeyPoints else extractedBullets
        if (cleanAuthor.isNotBlank() && sourcePoints.none { it.contains(cleanAuthor, ignoreCase = true) }) {
            add(if (isBengali) "লেখক: $cleanAuthor" else "Author: $cleanAuthor")
        }
        sourcePoints.forEach { pt ->
            val cleaned = pt.trim()
            if (cleaned.isNotBlank() && none { it.equals(cleaned, ignoreCase = true) }) {
                add(cleaned)
            }
        }
    }

    // Show extra detailed markdown card when raw content has rich section structure or length beyond summary + points
    val hasRichExtraMarkdown = sanitizedRaw.contains("### ") ||
        sanitizedRaw.contains("## ") ||
        sanitizedRaw.length > (resolvedSummary.length + mergedPoints.sumOf { it.length } + 160)
    return ParsedReadingContent(
        summary = resolvedSummary,
        keyPoints = mergedPoints,
        extraNotesMarkdown = if (hasRichExtraMarkdown && sanitizedRaw.isNotBlank()) sanitizedRaw else null
    )
}

@Composable
fun ContentSolutionScreen(
    title: String,
    contentData: String?,
    solutionData: String?,
    initialTab: Int = 0,
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    topicSummary: String? = null,
    topicKeyPoints: List<String> = emptyList(),
    topicAuthor: String? = null
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val headerState = rememberScrollAwareHeaderState()
    val scrollState = rememberScrollState()
    val isSolutionMode = initialTab == 1

    val parsedReading = remember(contentData, topicSummary, topicKeyPoints, topicAuthor, isBengali) {
        parseReadingContent(
            contentData = contentData,
            topicSummary = topicSummary,
            topicKeyPoints = topicKeyPoints,
            topicAuthor = topicAuthor,
            isBengali = isBengali
        )
    }

    val formattedSolution = remember(solutionData, isBengali) {
        val text = solutionData?.takeIf { it.isNotBlank() }
            ?: if (isBengali) "এই টপিকের সমাধান এখনো যোগ হয়নি।" else "No solution available for this topic yet."
        formatSolutionMarkdown(text, isBengali)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScrollAwareHeaderVisibility(
                visible = headerState.isVisible,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = AppDesign.Elevation.None,
                    shadowElevation = AppDesign.Elevation.None,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reading_header")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(AppDesign.Spacing.MinTouchTarget)
                                .testTag("reading_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "পেছনে যান" else "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(AppDesign.IconSize.Medium)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = title,
                                style = AppDesign.Text.Title,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isSolutionMode) {
                                    if (isBengali) "সমাধান" else "Solutions"
                                } else {
                                    if (isBengali) "পড়া" else "Read"
                                },
                                style = AppDesign.Text.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Keep "✓ পড়া শেষ" / "✓ সম্পন্ন" pill in its exact top-right position
                        Surface(
                            onClick = {
                                val msg = if (isSolutionMode) {
                                    if (isBengali) "সমাধান দেখা সম্পন্ন হয়েছে!" else "Solutions reviewed!"
                                } else {
                                    if (isBengali) "পড়া সম্পন্ন হয়েছে!" else "Reading completed!"
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                onBack()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reading_complete_pill_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(AppDesign.IconSize.Small)
                                )
                                Text(
                                    text = if (isSolutionMode) {
                                        if (isBengali) "সম্পন্ন" else "Done"
                                    } else {
                                        if (isBengali) "পড়া শেষ" else "Finished"
                                    },
                                    style = AppDesign.Text.CaptionBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(headerState.nestedScrollConnection)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(scrollState)
                    .padding(
                        horizontal = AppDesign.Spacing.ScreenHorizontal,
                        vertical = AppDesign.Spacing.SectionGap
                    ),
                verticalArrangement = Arrangement.spacedBy(AppDesign.Spacing.SectionGap)
            ) {
            if (!isSolutionMode) {
                // Step 1 ("পড়া") shows reading notes ONLY — solutions appear solely in Step 6 ("সমাধান")
                AppCard(
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.testTag("reading_summary_card")
                ) {
                    Text(
                        text = if (isBengali) "সারসংক্ষেপ" else "Summary",
                        style = AppDesign.Text.Title,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = parsedReading.summary,
                        style = AppDesign.Text.Body,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (parsedReading.keyPoints.isNotEmpty()) {
                    AppCard(
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.testTag("reading_keypoints_card")
                    ) {
                        Text(
                            text = if (isBengali) "গুরুত্বপূর্ণ পয়েন্ট" else "Key Points",
                            style = AppDesign.Text.Title,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            parsedReading.keyPoints.forEach { point ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 8.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = point,
                                        style = AppDesign.Text.Body,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                if (!parsedReading.extraNotesMarkdown.isNullOrBlank()) {
                    AppCard(
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.testTag("reading_detailed_notes_card")
                    ) {
                        Text(
                            text = if (isBengali) "বিস্তারিত আলোচনা" else "Detailed Notes",
                            style = AppDesign.Text.Title,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        MarkdownText(
                            markdown = parsedReading.extraNotesMarkdown,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                // Step 6 ("সমাধান") — Solutions view
                AppCard(
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.testTag("solution_content_card")
                ) {
                    Text(
                        text = if (isBengali) "উত্তর ও ব্যাখ্যা" else "Answers & Explanations",
                        style = AppDesign.Text.Title,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MarkdownText(
                        markdown = formattedSolution,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val markwon = remember(context) { Markwon.create(context) }
    val textColor = MaterialTheme.colorScheme.onSurface

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextView(ctx).apply {
                textSize = 15f
                setLineSpacing(8f, 1.25f)
                movementMethod = android.text.method.LinkMovementMethod.getInstance()
            }
        },
        update = { tv ->
            tv.setTextColor(
                android.graphics.Color.argb(
                    (textColor.alpha * 255).toInt(),
                    (textColor.red * 255).toInt(),
                    (textColor.green * 255).toInt(),
                    (textColor.blue * 255).toInt()
                )
            )
            markwon.setMarkdown(tv, markdown)
        }
    )
}

fun formatSolutionMarkdown(markdown: String, isBengali: Boolean = true): String {
    val sanitized = sanitizeSchemaHeadingsMarkdown(markdown, isBengali)
    val trimmedMd = sanitized.trim()
    if (trimmedMd.isEmpty()) return ""
    if (trimmedMd.contains("## ") || trimmedMd.contains("### ") || trimmedMd.contains("`[") || trimmedMd.contains("✅") || trimmedMd.contains("---")) {
        return sanitized
    }

    val lines = sanitized.lines()
    val processedLines = mutableListOf<String>()

    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            processedLines.add("")
            continue
        }

        if ((trimmed.contains("উত্তর:") || trimmed.contains("**উত্তর:**")) &&
            (trimmed.matches(Regex("^.*[0-9১-৯]+([\\.\\)].*)+.*")) || trimmed.contains("___") || trimmed.contains("("))
        ) {
            val splitKeyword = if (trimmed.contains("**উত্তর:**")) "**উত্তর:**" else "উত্তর:"
            val parts = trimmed.split(splitKeyword, limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank()) {
                val questionPart = parts[0].trim().removeSuffix("।").removeSuffix(".").trim()
                val answerPart = parts[1].trim()

                val boldQuestion = if (questionPart.startsWith("**") && questionPart.endsWith("**")) {
                    questionPart
                } else {
                    "**$questionPart**"
                }

                processedLines.add("")
                processedLines.add(boldQuestion)
                processedLines.add("")
                processedLines.add("**উত্তর:** $answerPart")
                processedLines.add("")
                continue
            }
        }

        if (trimmed.matches(Regex("^[0-9১-৯]+(\\.[0-9১-৯]+)?\\..*")) && !trimmed.startsWith("**")) {
            processedLines.add("")
            processedLines.add("**$trimmed**")
        } else {
            processedLines.add(line)
        }
    }

    return processedLines.joinToString("\n")
}
