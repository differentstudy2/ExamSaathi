package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.DoubtAiService
import com.example.data.ai.DoubtHistoryTurn
import com.example.data.ai.DoubtPracticePack
import com.example.data.ai.TutorResponseMode
import com.example.data.local.BookmarkedDoubtRecord
import com.example.data.local.DoubtChatHistoryStore
import com.example.data.local.SavedChatTurn
import com.example.data.local.SavedDoubtSession
import com.example.ui.components.latexToReadableUnicode
import com.example.ui.screens.ChatMessage
import com.example.ui.screens.ResolvedDoubt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "DoubtSolverViewModel"

sealed interface PracticePackUiState {
    data object Idle : PracticePackUiState
    data class Loading(val topicLabel: String) : PracticePackUiState
    data class Success(val pack: DoubtPracticePack) : PracticePackUiState
    data class Error(val message: String, val sourceDoubt: ResolvedDoubt) : PracticePackUiState
}

data class AutoSpeakRequest(
    val messageId: String,
    val textToSpeak: String
)

class DoubtSolverViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService = DoubtAiService()
    private val historyStore = DoubtChatHistoryStore(application.applicationContext)

    private var currentSessionId: String = UUID.randomUUID().toString()
    private val _activeSessionId = MutableStateFlow(currentSessionId)
    val activeSessionId: StateFlow<String> = _activeSessionId.asStateFlow()
    private var activeChatJob: Job? = null
    private var activePracticeJob: Job? = null

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _streamingMessageId = MutableStateFlow<String?>(null)
    val streamingMessageId: StateFlow<String?> = _streamingMessageId.asStateFlow()

    private val _savedSessions = MutableStateFlow<List<SavedDoubtSession>>(emptyList())
    val savedSessions: StateFlow<List<SavedDoubtSession>> = _savedSessions.asStateFlow()

    private val _bookmarkedDoubts = MutableStateFlow<List<BookmarkedDoubtRecord>>(emptyList())
    val bookmarkedDoubts: StateFlow<List<BookmarkedDoubtRecord>> = _bookmarkedDoubts.asStateFlow()

    private val _practicePackState = MutableStateFlow<PracticePackUiState>(PracticePackUiState.Idle)
    val practicePackState: StateFlow<PracticePackUiState> = _practicePackState.asStateFlow()

    private val _autoSpeakEvents = MutableSharedFlow<AutoSpeakRequest>(extraBufferCapacity = 1)
    val autoSpeakEvents: SharedFlow<AutoSpeakRequest> = _autoSpeakEvents.asSharedFlow()

    init {
        _savedSessions.value = historyStore.loadSessions()
        _bookmarkedDoubts.value = historyStore.loadBookmarks()
    }

    fun startNewChat() {
        stopGeneration()
        currentSessionId = UUID.randomUUID().toString()
        _activeSessionId.value = currentSessionId
        _chatMessages.value = emptyList()
    }

    fun stopGeneration() {
        activeChatJob?.cancel()
        activeChatJob = null
        _isAnalyzing.value = false
        _streamingMessageId.value = null
    }

    fun submitQuery(
        query: String,
        bitmap: Bitmap?,
        subject: String,
        studentClassId: String,
        studentClassName: String,
        mode: TutorResponseMode,
        isBengali: Boolean,
        autoReadAloud: Boolean,
        creditCost: Int,
        onConsumeCredit: (Int) -> Unit
    ) {
        if (query.isBlank() && bitmap == null) return

        val nowLabel = if (isBengali) "এখনই" else "Just now"
        val displayQuery = query.ifBlank {
            when (mode) {
                TutorResponseMode.GRADE_SHEET -> {
                    if (isBengali) "আমার হাতে লেখা উত্তরপত্রের ছবি মূল্যায়ন করুন"
                    else "Please grade my handwritten answer sheet photo"
                }
                else -> {
                    if (isBengali) "ছবির প্রশ্নটি ধাপে ধাপে সমাধান করুন"
                    else "Please solve the question in this photo step-by-step"
                }
            }
        }

        // Capture prior conversation turns before appending the new user turn
        val priorHistory = buildHistoryTurns(_chatMessages.value)

        val userMsg = ChatMessage.UserMessage(
            text = displayQuery,
            bitmap = bitmap,
            subject = subject,
            timestamp = nowLabel
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isAnalyzing.value = true
        _streamingMessageId.value = null

        activeChatJob?.cancel()
        activeChatJob = viewModelScope.launch {
            val aiMsgId = UUID.randomUUID().toString()
            val doubtId = UUID.randomUUID().toString()
            var hasInsertedStreamingMessage = false

            try {
                val fullText = aiService.streamDoubtSolution(
                    prompt = displayQuery,
                    bitmap = bitmap,
                    subject = subject,
                    studentClassId = studentClassId,
                    studentClassName = studentClassName,
                    mode = mode,
                    isBengali = isBengali,
                    history = priorHistory
                ) { accumulated ->
                    val streamingDoubt = ResolvedDoubt(
                        id = doubtId,
                        questionText = displayQuery,
                        subject = subject,
                        stepByStepSolution = accumulated.lines().filter { it.isNotBlank() },
                        rawMarkdown = accumulated,
                        finalAnswer = "",
                        keyConcept = "",
                        modeLabel = if (isBengali) mode.labelBn else mode.labelEn,
                        timestamp = nowLabel,
                        isError = false
                    )
                    if (!hasInsertedStreamingMessage) {
                        hasInsertedStreamingMessage = true
                        _streamingMessageId.value = aiMsgId
                        _chatMessages.value = _chatMessages.value + ChatMessage.AiMessage(
                            id = aiMsgId,
                            doubt = streamingDoubt,
                            timestamp = nowLabel
                        )
                    } else {
                        updateAiMessage(aiMsgId, streamingDoubt)
                    }
                }

                _isAnalyzing.value = false
                _streamingMessageId.value = null

                if (fullText.isBlank()) {
                    val emptyError = ResolvedDoubt(
                        id = doubtId,
                        questionText = displayQuery,
                        subject = subject,
                        stepByStepSolution = listOf(
                            if (isBengali) "এআই থেকে কোনো উত্তর পাওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                            else "The AI model returned an empty response. Please try again."
                        ),
                        finalAnswer = if (isBengali) "কোনো ক্রেডিট কাটা হয়নি।" else "No credit was deducted.",
                        keyConcept = "",
                        timestamp = nowLabel,
                        isError = true
                    )
                    if (hasInsertedStreamingMessage) {
                        updateAiMessage(aiMsgId, emptyError)
                    } else {
                        _chatMessages.value = _chatMessages.value + ChatMessage.AiMessage(
                            id = aiMsgId,
                            doubt = emptyError,
                            timestamp = nowLabel
                        )
                    }
                    return@launch
                }

                onConsumeCredit(creditCost.coerceAtLeast(1))

                val parsed = parseStructuredDoubt(
                    doubtId = doubtId,
                    questionText = displayQuery,
                    subject = subject,
                    mode = mode,
                    rawText = fullText,
                    timestamp = nowLabel,
                    isBengali = isBengali
                )

                if (hasInsertedStreamingMessage) {
                    updateAiMessage(aiMsgId, parsed)
                } else {
                    _chatMessages.value = _chatMessages.value + ChatMessage.AiMessage(
                        id = aiMsgId,
                        doubt = parsed,
                        timestamp = nowLabel
                    )
                }

                persistCurrentSession(subject = subject)

                if (autoReadAloud) {
                    val speakText = buildString {
                        append(parsed.stepByStepSolution.joinToString(". "))
                        if (parsed.finalAnswer.isNotBlank()) {
                            append(". ")
                            append(parsed.finalAnswer)
                        }
                    }
                        .replace("$$", " ")
                        .replace("$", " ")
                        .replace("**", "")
                        .replace("`", "")
                        .replace("###", "")
                        .replace("##", "")
                        .replace("#", "")
                        .let { latexToReadableUnicode(it) }
                    _autoSpeakEvents.tryEmit(AutoSpeakRequest(aiMsgId, speakText))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Doubt streaming timed out after fallback attempt", e)
                _isAnalyzing.value = false
                _streamingMessageId.value = null
                val timeoutMsg = if (isBengali) {
                    "উত্তর তৈরি হতে বেশি সময় লাগছে। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                } else {
                    "Generation timed out. Please check your connection and try again."
                }
                emitErrorMessage(
                    aiMsgId = aiMsgId,
                    doubtId = doubtId,
                    hasInserted = hasInsertedStreamingMessage,
                    question = displayQuery,
                    subject = subject,
                    errorText = timeoutMsg,
                    nowLabel = nowLabel,
                    isBengali = isBengali
                )
            } catch (e: CancellationException) {
                _isAnalyzing.value = false
                _streamingMessageId.value = null
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI doubt generation failed", e)
                _isAnalyzing.value = false
                _streamingMessageId.value = null
                val realError = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: if (isBengali) "এআই উত্তর তৈরি করা যায়নি। আবার চেষ্টা করুন।" else "AI generation failed. Please try again."
                emitErrorMessage(
                    aiMsgId = aiMsgId,
                    doubtId = doubtId,
                    hasInserted = hasInsertedStreamingMessage,
                    question = displayQuery,
                    subject = subject,
                    errorText = realError,
                    nowLabel = nowLabel,
                    isBengali = isBengali
                )
            }
        }
    }

    fun generatePracticePack(
        doubt: ResolvedDoubt,
        studentClassId: String,
        studentClassName: String,
        isBengali: Boolean,
        onConsumeCredit: (Int) -> Unit
    ) {
        activePracticeJob?.cancel()
        val topicLabel = doubt.questionText.take(46)
        _practicePackState.value = PracticePackUiState.Loading(topicLabel = topicLabel)

        activePracticeJob = viewModelScope.launch {
            try {
                val solutionText = buildString {
                    append(doubt.stepByStepSolution.joinToString("\n"))
                    if (doubt.finalAnswer.isNotBlank()) {
                        append("\n")
                        append(doubt.finalAnswer)
                    }
                }
                val pack = aiService.generatePracticePack(
                    questionText = doubt.questionText,
                    solutionText = solutionText,
                    subject = doubt.subject,
                    studentClassId = studentClassId,
                    studentClassName = studentClassName,
                    isBengali = isBengali
                )
                onConsumeCredit(com.example.data.ai.AiCreditPolicy.PRACTICE_PACK_COST)
                _practicePackState.value = PracticePackUiState.Success(pack)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Practice pack generation timed out", e)
                _practicePackState.value = PracticePackUiState.Error(
                    message = if (isBengali) "কুইজ তৈরি হতে বেশি সময় লেগেছে। আবার চেষ্টা করুন।"
                    else "Practice pack generation timed out. Please try again.",
                    sourceDoubt = doubt
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Practice pack generation failed", e)
                _practicePackState.value = PracticePackUiState.Error(
                    message = e.localizedMessage ?: if (isBengali) "কুইজ তৈরি করা যায়নি।" else "Failed to generate practice pack.",
                    sourceDoubt = doubt
                )
            }
        }
    }

    fun dismissPracticePack() {
        activePracticeJob?.cancel()
        activePracticeJob = null
        _practicePackState.value = PracticePackUiState.Idle
    }

    fun toggleBookmark(doubt: ResolvedDoubt): Boolean {
        val record = BookmarkedDoubtRecord(
            id = doubt.id,
            questionText = doubt.questionText,
            answerText = doubt.rawMarkdown.ifBlank { doubt.stepByStepSolution.joinToString("\n") },
            finalAnswer = doubt.finalAnswer,
            subject = doubt.subject,
            savedAtMillis = System.currentTimeMillis()
        )
        val (isNowBookmarked, updatedBookmarks) = historyStore.toggleBookmark(record)
        _bookmarkedDoubts.value = updatedBookmarks

        // Sync flag inside active conversation messages too
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg is ChatMessage.AiMessage && msg.doubt.id == doubt.id) {
                msg.copy(doubt = msg.doubt.copy(isBookmarked = isNowBookmarked))
            } else {
                msg
            }
        }
        persistCurrentSession(subject = doubt.subject)
        return isNowBookmarked
    }

    fun removeBookmark(bookmarkId: String) {
        _bookmarkedDoubts.value = historyStore.removeBookmark(bookmarkId)
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg is ChatMessage.AiMessage && msg.doubt.id == bookmarkId) {
                msg.copy(doubt = msg.doubt.copy(isBookmarked = false))
            } else {
                msg
            }
        }
    }

    fun openSavedSession(session: SavedDoubtSession, isBengali: Boolean) {
        stopGeneration()
        currentSessionId = session.sessionId
        _activeSessionId.value = currentSessionId
        val bookmarkedIds = _bookmarkedDoubts.value.map { it.id }.toSet()

        val restored = mutableListOf<ChatMessage>()
        var lastQuestion = session.title
        session.turns.forEach { turn ->
            if (turn.isUser) {
                lastQuestion = turn.text
                restored.add(
                    ChatMessage.UserMessage(
                        id = turn.id.ifBlank { UUID.randomUUID().toString() },
                        text = turn.text,
                        bitmap = null,
                        subject = turn.subject,
                        timestamp = turn.timestamp
                    )
                )
            } else {
                val modeObj = TutorResponseMode.entries.find { it.name == turn.modeName }
                val modeLabel = modeObj?.let { if (isBengali) it.labelBn else it.labelEn }.orEmpty()
                restored.add(
                    ChatMessage.AiMessage(
                        id = turn.id.ifBlank { UUID.randomUUID().toString() },
                        doubt = ResolvedDoubt(
                            id = turn.id.ifBlank { UUID.randomUUID().toString() },
                            questionText = lastQuestion,
                            subject = turn.subject,
                            stepByStepSolution = turn.text.lines().filter { it.isNotBlank() },
                            rawMarkdown = turn.text,
                            finalAnswer = turn.finalAnswer,
                            keyConcept = turn.keyConcept,
                            modeLabel = modeLabel,
                            timestamp = turn.timestamp,
                            isBookmarked = turn.isBookmarked || (turn.id in bookmarkedIds)
                        ),
                        timestamp = turn.timestamp
                    )
                )
            }
        }
        _chatMessages.value = restored
    }

    fun deleteSavedSession(sessionId: String) {
        _savedSessions.value = historyStore.deleteSession(sessionId)
        if (currentSessionId == sessionId) {
            currentSessionId = UUID.randomUUID().toString()
            _activeSessionId.value = currentSessionId
        }
    }

    private fun updateAiMessage(aiMsgId: String, updatedDoubt: ResolvedDoubt) {
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg is ChatMessage.AiMessage && msg.id == aiMsgId) {
                msg.copy(doubt = updatedDoubt)
            } else {
                msg
            }
        }
    }

    private fun emitErrorMessage(
        aiMsgId: String,
        doubtId: String,
        hasInserted: Boolean,
        question: String,
        subject: String,
        errorText: String,
        nowLabel: String,
        isBengali: Boolean
    ) {
        val errorDoubt = ResolvedDoubt(
            id = doubtId,
            questionText = question,
            subject = subject,
            stepByStepSolution = listOf(errorText),
            finalAnswer = if (isBengali) "কোনো ক্রেডিট কাটা হয়নি।" else "No credit was deducted.",
            keyConcept = "",
            timestamp = nowLabel,
            isError = true
        )
        if (hasInserted) {
            updateAiMessage(aiMsgId, errorDoubt)
        } else {
            _chatMessages.value = _chatMessages.value + ChatMessage.AiMessage(
                id = aiMsgId,
                doubt = errorDoubt,
                timestamp = nowLabel
            )
        }
    }

    private fun buildHistoryTurns(messages: List<ChatMessage>): List<DoubtHistoryTurn> {
        return messages.mapNotNull { msg ->
            when (msg) {
                is ChatMessage.UserMessage -> DoubtHistoryTurn(isUser = true, text = msg.text)
                is ChatMessage.AiMessage -> {
                    if (msg.doubt.isError) null
                    else {
                        val combined = buildString {
                            append(msg.doubt.stepByStepSolution.joinToString("\n"))
                            if (msg.doubt.finalAnswer.isNotBlank()) {
                                append("\n")
                                append(msg.doubt.finalAnswer)
                            }
                        }
                        DoubtHistoryTurn(isUser = false, text = combined)
                    }
                }
            }
        }
    }

    private fun parseStructuredDoubt(
        doubtId: String,
        questionText: String,
        subject: String,
        mode: TutorResponseMode,
        rawText: String,
        timestamp: String,
        isBengali: Boolean
    ): ResolvedDoubt {
        val allLines = rawText.replace("\r\n", "\n").lines()
        val keptMarkdownLines = mutableListOf<String>()
        var extractedFinalAnswer = ""
        var extractedKeyConcept = ""

        val finalPrefixes = listOf(
            "চূড়ান্ত উত্তর:", "চূড়ান্ত উত্তর:", "উত্তর:", "Final Answer:", "Final answer:"
        )
        val keyPrefixes = listOf(
            "মনে রেখো:", "মূল সূত্র:", "Key Concept:", "Key Takeaway:", "Tip:"
        )

        var insideFenceOrMath = false
        allLines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.startsWith("```") || trimmed == "$$") {
                insideFenceOrMath = !insideFenceOrMath
                keptMarkdownLines.add(rawLine.trimEnd())
                return@forEach
            }
            if (!insideFenceOrMath && trimmed.isNotEmpty()) {
                val stripped = trimmed.replace("**", "").trim()
                val matchedFinal = finalPrefixes.firstOrNull { stripped.startsWith(it, ignoreCase = true) }
                val matchedKey = keyPrefixes.firstOrNull { stripped.startsWith(it, ignoreCase = true) }
                when {
                    matchedFinal != null && extractedFinalAnswer.isBlank() -> {
                        extractedFinalAnswer = trimmed
                            .replaceFirst(Regex("""^\*?\*?${Regex.escape(matchedFinal)}\*?\*?\s*""", RegexOption.IGNORE_CASE), "")
                            .trim()
                            .ifBlank { stripped }
                        return@forEach
                    }
                    matchedKey != null && extractedKeyConcept.isBlank() -> {
                        extractedKeyConcept = trimmed
                            .replaceFirst(Regex("""^\*?\*?${Regex.escape(matchedKey)}\*?\*?\s*""", RegexOption.IGNORE_CASE), "")
                            .trim()
                        return@forEach
                    }
                }
            }
            keptMarkdownLines.add(rawLine.trimEnd())
        }

        val cleanedMarkdown = keptMarkdownLines.joinToString("\n").trim().ifBlank { rawText.trim() }
        val nonBlankLines = cleanedMarkdown.lines().filter { it.isNotBlank() }

        return ResolvedDoubt(
            id = doubtId,
            questionText = questionText,
            subject = subject,
            stepByStepSolution = nonBlankLines,
            rawMarkdown = cleanedMarkdown,
            finalAnswer = extractedFinalAnswer,
            keyConcept = extractedKeyConcept,
            modeLabel = if (isBengali) mode.labelBn else mode.labelEn,
            timestamp = timestamp,
            isError = false
        )
    }

    private fun persistCurrentSession(subject: String) {
        val msgs = _chatMessages.value
        val validMessages = msgs.filter {
            it is ChatMessage.UserMessage || (it is ChatMessage.AiMessage && !it.doubt.isError)
        }
        if (validMessages.isEmpty()) return

        val firstUserText = validMessages
            .filterIsInstance<ChatMessage.UserMessage>()
            .firstOrNull()?.text.orEmpty()
            .ifBlank { subject }
            .take(70)

        val turns = validMessages.map { msg ->
            when (msg) {
                is ChatMessage.UserMessage -> SavedChatTurn(
                    id = msg.id,
                    isUser = true,
                    text = msg.text,
                    subject = msg.subject,
                    timestamp = msg.timestamp
                )
                is ChatMessage.AiMessage -> SavedChatTurn(
                    id = msg.doubt.id,
                    isUser = false,
                    text = msg.doubt.rawMarkdown.ifBlank { msg.doubt.stepByStepSolution.joinToString("\n") },
                    subject = msg.doubt.subject,
                    finalAnswer = msg.doubt.finalAnswer,
                    keyConcept = msg.doubt.keyConcept,
                    timestamp = msg.timestamp,
                    isBookmarked = msg.doubt.isBookmarked
                )
            }
        }

        val session = SavedDoubtSession(
            sessionId = currentSessionId,
            title = firstUserText,
            subject = subject,
            updatedAtMillis = System.currentTimeMillis(),
            turns = turns
        )
        _savedSessions.value = historyStore.saveSession(session)
    }
}
