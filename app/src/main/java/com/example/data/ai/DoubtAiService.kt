package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "DoubtAiService"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class TutorResponseMode(
    val labelBn: String,
    val labelEn: String,
    val promptHintBn: String,
    val promptHintEn: String,
    val icon: ImageVector
) {
    STEP_BY_STEP(
        labelBn = "ধাপে ধাপে",
        labelEn = "Step-by-Step",
        promptHintBn = "ধাপে ধাপে স্পষ্টভাবে সমাধান করো এবং প্রতিটি ধাপ যুক্তিসহ বোঝাও।",
        promptHintEn = "Solve step-by-step clearly and explain each step.",
        icon = Icons.Filled.FormatListNumbered
    ),
    GRADE_SHEET(
        labelBn = "খাতা মূল্যায়ন",
        labelEn = "Grade Answer",
        promptHintBn = "শিক্ষার্থীর লেখা উত্তর/খাতার ছবি WBBSE মাধ্যমিক বোর্ডের পরীক্ষকের মতো মূল্যায়ন করো। অবশ্যই দাও: ১) আনুমানিক নম্বর (যেমন ৪/৫ বা ৮/১০), ২) কী ভালো লিখেছে, ৩) কোথায় ভুল বা ঘাটতি আছে, ৪) পূর্ণ নম্বর পাওয়ার জন্য উন্নত আদর্শ উত্তর।",
        promptHintEn = "Grade the student's written answer or notebook photo like a WBBSE board examiner. Include: 1) Estimated Marks (e.g., 4/5), 2) Strengths, 3) Mistakes or missing points, 4) Improved full-marks model answer.",
        icon = Icons.Filled.FactCheck
    ),
    SOCRATIC_HINT(
        labelBn = "হিন্ট মোড",
        labelEn = "Socratic Hint",
        promptHintBn = "সোক্রেটিক টিউটর হিসেবে সরাসরি সম্পূর্ণ চূড়ান্ত উত্তর বলে দিও না। বরং শিক্ষার্থী যাতে নিজে ভাবতে পারে, তার জন্য প্রথমে ১টি সহজ সূত্র বা ক্লু (Hint) দাও এবং শেষে একটি ছোট পথনির্দেশক প্রশ্ন করো। শিক্ষার্থী উত্তর দিলে পরের ধাপে নিয়ে যাও।",
        promptHintEn = "Act as a Socratic tutor. Do NOT reveal the complete final answer right away. Instead, give one helpful clue or starting formula and ask one short guiding question so the student can solve the next step themselves.",
        icon = Icons.Filled.Psychology
    ),
    BOARD_EXAM(
        labelBn = "বোর্ড স্টাইল",
        labelEn = "Board Style",
        promptHintBn = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদের (WBBSE) বোর্ড পরীক্ষার পূর্ণমানের উপযোগী পয়েন্ট, উপ-শিরোনাম ও সূত্রসহ আদর্শ উত্তর লেখো।",
        promptHintEn = "Format like a full-marks WBBSE board exam answer with headings, bullet points, and formulas.",
        icon = Icons.Filled.School
    ),
    SIMPLE_EXPLAIN(
        labelBn = "সহজ ব্যাখ্যা",
        labelEn = "Simple",
        promptHintBn = "দৈনন্দিন জীবনের সহজ উদাহরণ দিয়ে একদম সহজ ভাষায় বোঝাও যাতে দুর্বল শিক্ষার্থীও সহজে বুঝতে পারে।",
        promptHintEn = "Explain in very simple language with a relatable daily-life example.",
        icon = Icons.Filled.Lightbulb
    ),
    SHORT_NOTE(
        labelBn = "সংক্ষেপে",
        labelEn = "Short Note",
        promptHintBn = "রিভিশনের জন্য সংক্ষেপে মূল পয়েন্ট ও সূত্রগুলোতে উত্তর দাও।",
        promptHintEn = "Give a crisp bullet-point summary for quick exam revision.",
        icon = Icons.Filled.Bolt
    )
}

object AiCreditPolicy {
    const val DAILY_FREE_CREDITS = 15
    const val AD_REWARD_CREDITS = 3
    const val TEXT_OR_VOICE_COST = 1
    const val PHOTO_SOLVE_COST = 2
    const val GRADE_SHEET_COST = 2
    const val PRACTICE_PACK_COST = 1

    fun currentDailyFreeCredits(): Int =
        com.example.util.RemoteConfigManager.config.value.dailyFreeAiCredits.coerceIn(1, 500)

    fun currentAdRewardCredits(): Int =
        com.example.util.RemoteConfigManager.config.value.adRewardAiCredits.coerceIn(1, 50)

    fun costForDoubt(hasPhoto: Boolean, mode: TutorResponseMode): Int {
        return when {
            mode == TutorResponseMode.GRADE_SHEET -> GRADE_SHEET_COST
            hasPhoto -> PHOTO_SOLVE_COST
            else -> TEXT_OR_VOICE_COST
        }
    }
}

data class DoubtHistoryTurn(
    val isUser: Boolean,
    val text: String
)

data class DoubtPracticeMcq(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class DoubtFlashcard(
    val front: String,
    val back: String
)

data class DoubtPracticePack(
    val topicTitle: String,
    val mcqs: List<DoubtPracticeMcq>,
    val flashcards: List<DoubtFlashcard>
)

class DoubtAiService {

    private val tutorSystemInstruction: Content by lazy {
        content {
            text(
                """
                You are ExamSaathi AI, an expert, warm, and encouraging tutor for West Bengal Board (WBBSE) students (Class 5 to 10).
                Guidelines:
                - Always adapt your vocabulary, depth, examples, and curriculum scope strictly to the student's specified class/grade level (e.g., simple age-appropriate storytelling & fundamentals for Class 5–6, clear middle-school conceptual explanations for Class 7–8, and rigorous board-exam precision for Class 9–10).
                - Respond in natural, clear Bengali when Bengali mode is requested (or when the user writes in Bengali), and clear English when English mode is requested.
                - Use clean GitHub-Flavored Markdown: headings (`###`), **bold** key terms, bullet or numbered lists, blockquotes (`>`), fenced code blocks, and Markdown tables (`| Column | Column |`) whenever comparing concepts or listing formulas.
                - Use proper LaTeX math notation for all mathematical and chemical formulas so KaTeX renders them beautifully:
                  - Use inline math `${'$'}...${'$'}` inside sentences (e.g., `${'$'}x^2 - 5x + 6 = 0${'$'}`, `${'$'}H_2O${'$'}`, `${'$'}\theta = 90^\circ${'$'}`).
                  - Use display math `${'$'}${'$'}...${'$'}${'$'}` ALWAYS on its own dedicated line with NO trailing text or units after the closing `${'$'}${'$'}` on the same line (put units or punctuation on the next line or inside `\text{...}`).
                  - Keep Bengali or other regional-language words in normal prose outside `${'$'}...${'$'}` whenever possible; if needed inside a formula, always wrap them cleanly in `\text{...}` (never bare `{...}`).
                - When analyzing an uploaded photo of a math problem, textbook page, diagram, or handwritten answer sheet, read the image carefully and address every visible detail accurately.
                - Keep explanations structured, accurate to the student's WBBSE class curriculum, and easy to read on a mobile screen.
                - At the end of full solutions (except Socratic Hint mode), include a brief final line starting with `চূড়ান্ত উত্তর:` (Bengali) or `Final Answer:` (English) when applicable.
                """.trimIndent()
            )
        }
    }

    private fun buildClassDirective(
        studentClassId: String,
        studentClassName: String,
        isBengali: Boolean
    ): String {
        val lower = studentClassId.lowercase()
        val classLabel = studentClassName.ifBlank {
            if (isBengali) "দশম শ্রেণি" else "Class 10"
        }
        val levelGuidance = when {
            lower.contains("class_5") || lower.contains("class_6") -> {
                if (isBengali) {
                    "শিক্ষার্থীর শ্রেণি: $classLabel (WBBSE)। খুব সহজ, শিশু-বান্ধব ও মজার ভাষায় দৈনন্দিন উদাহরণ দিয়ে বোঝাও। উঁচু ক্লাসের (নবম-দশম) জটিল সূত্র এড়িয়ে $classLabel-র পাঠ্যবইয়ের স্তর অনুযায়ী উত্তর দাও।"
                } else {
                    "Student class: $classLabel (WBBSE). Explain in very simple, kid-friendly language with everyday examples strictly within $classLabel syllabus. Avoid advanced Class 9-10 formulas."
                }
            }
            lower.contains("class_7") || lower.contains("class_8") -> {
                if (isBengali) {
                    "শিক্ষার্থীর শ্রেণি: $classLabel (WBBSE)। মাধ্যমিক স্তরের প্রাথমিক ধারণা পরিষ্কারভাবে ধাপে ধাপে বোঝাও এবং $classLabel-র WBBSE পাঠ্যবই অনুযায়ী উত্তর সাজাও।"
                } else {
                    "Student class: $classLabel (WBBSE). Build clear middle-school conceptual understanding step-by-step aligned with the WBBSE $classLabel textbook."
                }
            }
            lower.contains("class_9") -> {
                if (isBengali) {
                    "শিক্ষার্থীর শ্রেণি: $classLabel (WBBSE)। নবম শ্রেণির WBBSE পাঠ্যক্রম অনুযায়ী স্পষ্ট সূত্র, যুক্তি ও পরীক্ষার উপযোগী পয়েন্টসহ উত্তর দাও।"
                } else {
                    "Student class: $classLabel (WBBSE). Follow the WBBSE Class 9 curriculum with clear formulas, reasoning, and exam-ready structure."
                }
            }
            else -> {
                if (isBengali) {
                    "শিক্ষার্থীর শ্রেণি: $classLabel (WBBSE মাধ্যমিক)। মাধ্যমিক বোর্ড পরীক্ষার মানদণ্ড অনুযায়ী নির্ভুল সূত্র, একক ও পয়েন্টভিত্তিক উত্তর দাও।"
                } else {
                    "Student class: $classLabel (WBBSE Madhyamik). Answer at Madhyamik Board exam standard with accurate formulas, units, and structured points."
                }
            }
        }
        return levelGuidance
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel: GenerativeModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (MINIMAL throws HTTP 400).
        createChatModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel: GenerativeModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val practicePackSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "topicTitle" to Schema.string(description = "Short topic title in the requested language"),
                "mcqs" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(description = "Clear exam-style multiple choice question"),
                            "options" to Schema.array(
                                items = Schema.string(),
                                description = "Exactly 4 concise answer options"
                            ),
                            "correctIndex" to Schema.integer(description = "0-based index (0 to 3) of the correct option"),
                            "explanation" to Schema.string(description = "Short 1-2 sentence explanation of why the answer is correct")
                        )
                    ),
                    description = "3 to 4 practice MCQ questions testing this exact concept"
                ),
                "flashcards" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "front" to Schema.string(description = "Short question, term, or formula prompt on card front"),
                            "back" to Schema.string(description = "Concise definition, formula, or key exam takeaway on card back")
                        )
                    ),
                    description = "3 quick-revision flashcards"
                )
            )
        )
    }

    private fun createPracticePackModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = practicePackSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPracticePackModel: GenerativeModel by lazy {
        createPracticePackModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackPracticePackModel: GenerativeModel by lazy {
        createPracticePackModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL_NAME", e)
            com.example.util.CrashlyticsManager.logBreadcrumb("AI primary timeout; switching to $FALLBACK_MODEL_NAME")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                com.example.util.CrashlyticsManager.recordNonFatal(TAG, e, "AI primary non-transient error")
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
            com.example.util.CrashlyticsManager.logBreadcrumb("AI primary transient error: ${e.javaClass.simpleName}")
        }
        return try {
            withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            com.example.util.CrashlyticsManager.recordNonFatal(TAG, e, "AI fallback model failure")
            throw e
        }
    }

    suspend fun streamDoubtSolution(
        prompt: String,
        bitmap: Bitmap?,
        subject: String,
        studentClassId: String,
        studentClassName: String,
        mode: TutorResponseMode,
        isBengali: Boolean,
        history: List<DoubtHistoryTurn>,
        onFirstChunkOrUpdate: (accumulatedText: String) -> Unit
    ): String {
        com.example.util.AnalyticsManager.logAiDoubtAsked(
            subject = subject,
            classId = studentClassId,
            mode = mode.name,
            hasImage = bitmap != null,
            isBengali = isBengali
        )
        val languageDirective = if (isBengali) {
            "উত্তরের ভাষা: সহজ ও প্রাঞ্জল বাংলা (প্রয়োজনীয় বৈজ্ঞানিক/গাণিতিক পরিভাষা ইংরেজিতে ব্র্যাকেটে দিতে পারো)।"
        } else {
            "Response language: Clear, student-friendly English."
        }
        val classDirective = buildClassDirective(studentClassId, studentClassName, isBengali)
        val modeDirective = if (isBengali) mode.promptHintBn else mode.promptHintEn
        val subjectDirective = if (subject.isNotBlank()) "Subject context: $subject" else ""

        val fullPrompt = buildString {
            appendLine(languageDirective)
            appendLine(classDirective)
            if (subjectDirective.isNotBlank()) appendLine(subjectDirective)
            appendLine("Mode instruction: $modeDirective")
            appendLine()
            append("Student query: ")
            append(prompt)
        }

        val mappedHistory: List<Content> = history
            .takeLast(8)
            .filter { it.text.isNotBlank() }
            .map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }

        val userContent: Content = content("user") {
            if (bitmap != null) {
                image(bitmap)
            }
            text(fullPrompt)
        }

        val perfTrace = com.example.util.PerformanceMonitor.startTrace(
            name = com.example.util.PerformanceMonitor.TRACE_AI_DOUBT_STREAM,
            attributes = mapOf(
                "subject" to subject.ifBlank { "general" },
                "mode" to mode.name,
                "has_image" to (bitmap != null).toString(),
                "language" to if (isBengali) "bn" else "en"
            )
        )
        var traceStatus = "error"
        var responseLength = 0L
        return try {
            val resultText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val accumulated = StringBuilder()
                val stream = if (mappedHistory.isNotEmpty()) {
                    val chat = model.startChat(history = mappedHistory)
                    chat.sendMessageStream(userContent)
                } else {
                    model.generateContentStream(userContent)
                }
                stream.collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onFirstChunkOrUpdate(accumulated.toString())
                    }
                }
                accumulated.toString().trim()
            }
            traceStatus = "success"
            responseLength = resultText.length.toLong()
            resultText
        } finally {
            com.example.util.PerformanceMonitor.stopTrace(
                trace = perfTrace,
                attributes = mapOf("status" to traceStatus),
                metrics = mapOf("response_chars" to responseLength)
            )
        }
    }

    suspend fun generatePracticePack(
        questionText: String,
        solutionText: String,
        subject: String,
        studentClassId: String,
        studentClassName: String,
        isBengali: Boolean
    ): DoubtPracticePack {
        val langLabel = if (isBengali) "Bengali (বাংলা)" else "English"
        val resolvedClassLabel = studentClassName.ifBlank { "Class 10" }
        val prompt = buildString {
            appendLine("Create a study practice pack in $langLabel based on this student doubt and solution.")
            appendLine("Target level: West Bengal Board (WBBSE) $resolvedClassLabel ($studentClassId). Strictly match the difficulty and syllabus of $resolvedClassLabel.")
            appendLine("Subject: $subject")
            appendLine("Generate 3 high-quality exam MCQs (each with 4 distinct options and a 0-based correctIndex from 0 to 3) and 3 crisp revision flashcards.")
            appendLine()
            appendLine("Question: $questionText")
            appendLine("Solution: ${solutionText.take(2400)}")
        }

        val jsonString = runWithFallback(primaryPracticePackModel, fallbackPracticePackModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException(
                if (isBengali) "কুইজ তৈরি করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                else "Model returned empty practice pack JSON."
            )
        }

        val root = JSONObject(jsonString)
        val topicTitle = root.optString("topicTitle").ifBlank { subject }

        val mcqsArray = root.optJSONArray("mcqs")
        val mcqs = buildList {
            if (mcqsArray != null) {
                for (i in 0 until mcqsArray.length()) {
                    val obj = mcqsArray.optJSONObject(i) ?: continue
                    val q = obj.optString("question").trim()
                    val optsJson = obj.optJSONArray("options")
                    val opts = buildList {
                        if (optsJson != null) {
                            for (j in 0 until optsJson.length()) {
                                val opt = optsJson.optString(j).trim()
                                if (opt.isNotEmpty()) add(opt)
                            }
                        }
                    }
                    if (q.isNotEmpty() && opts.size >= 2) {
                        val safeIdx = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex)
                        val explanation = obj.optString("explanation").trim()
                        add(DoubtPracticeMcq(q, opts, safeIdx, explanation))
                    }
                }
            }
        }

        val flashcardsArray = root.optJSONArray("flashcards")
        val flashcards = buildList {
            if (flashcardsArray != null) {
                for (i in 0 until flashcardsArray.length()) {
                    val obj = flashcardsArray.optJSONObject(i) ?: continue
                    val front = obj.optString("front").trim()
                    val back = obj.optString("back").trim()
                    if (front.isNotEmpty() && back.isNotEmpty()) {
                        add(DoubtFlashcard(front, back))
                    }
                }
            }
        }

        if (mcqs.isEmpty() && flashcards.isEmpty()) {
            throw IllegalStateException(
                if (isBengali) "কুইজ বা ফ্ল্যাশকার্ড পাওয়া যায়নি। আবার চেষ্টা করুন।"
                else "No quiz questions or flashcards were generated."
            )
        }

        return DoubtPracticePack(
            topicTitle = topicTitle,
            mcqs = mcqs,
            flashcards = flashcards
        )
    }
}
