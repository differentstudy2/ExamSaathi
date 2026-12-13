package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Central configuration constants and child-safety / privacy helpers for ExamSaathi.
 */
object ExamSaathiConfig {
    // TODO: Replace with the hosted ExamSaathi Privacy Policy URL before Play Store release.
    const val PRIVACY_POLICY_URL: String = "https://example.com/examsaathi-privacy-policy"

    fun openPrivacyPolicy(context: Context, isBengali: Boolean = true) {
        try {
            val uri = Uri.parse(PRIVACY_POLICY_URL)
            if (uri.scheme.equals("https", ignoreCase = true)) {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        } catch (_: Exception) {
            Toast.makeText(
                context,
                if (isBengali) "ব্রাউজার খোলা সম্ভব হয়নি" else "Unable to open browser",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Returns only the student's first name for leaderboard display and Firestore leaderboard writes.
     * Never exposes surnames or full names on public leaderboards.
     */
    fun toLeaderboardFirstName(rawName: String?, fallback: String = "শিক্ষার্থী"): String {
        val cleaned = rawName?.trim().orEmpty()
        if (cleaned.isBlank()) return fallback
        val firstToken = cleaned
            .split(Regex("\\s+"))
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            .orEmpty()
        return if (firstToken.isBlank()) fallback else firstToken
    }
}

/**
 * Single source of truth for AI Tutor backend proxy routing and active model metadata.
 * Switching the provider or model can be done here or server-side behind SERVER_PROXY_ENDPOINT.
 */
object AiTutorConfig {
    // TODO: Replace with your production ExamSaathi AI Tutor server proxy endpoint before release.
    const val SERVER_PROXY_ENDPOINT: String = "https://api.example.com/examsaathi/v1/ai-tutor"
    const val MODEL_NAME: String = "gemini-2.5-flash"
    const val MODEL_DISPLAY_LABEL: String = "Gemini 2.5 Flash"

    fun isProxyConfigured(): Boolean {
        return SERVER_PROXY_ENDPOINT.startsWith("https://") &&
            !SERVER_PROXY_ENDPOINT.contains("api.example.com", ignoreCase = true)
    }
}

/**
 * Neutral age-band selection stored strictly locally on device (never uploaded to server).
 */
enum class UserAgeBand(val storageKey: String) {
    UNSET("unset"),
    UNDER_13("under_13"),
    AGE_13_PLUS("13_plus");

    companion object {
        fun fromKey(key: String?): UserAgeBand {
            return entries.firstOrNull { it.storageKey == key } ?: UNSET
        }
    }
}

object AgeGatePreferences {
    private const val PREFS_NAME = "examsaathi_child_safety_prefs"
    private const val KEY_AGE_BAND = "age_band_local_only"

    fun getAgeBand(context: Context): UserAgeBand {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return UserAgeBand.fromKey(prefs.getString(KEY_AGE_BAND, null))
    }

    fun setAgeBand(context: Context, band: UserAgeBand) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_AGE_BAND, band.storageKey).apply()
    }

    fun isUnder13(context: Context): Boolean = getAgeBand(context) == UserAgeBand.UNDER_13

    fun hasSelectedAgeBand(context: Context): Boolean = getAgeBand(context) != UserAgeBand.UNSET
}

/**
 * Local 1 / 3 / 7-day spaced repetition schedule persisted per flashcard.
 * - Unknown / Again: resets interval to 1 day and keeps card due immediately.
 * - Known: progresses interval 0 -> 1 day -> 3 days -> 7 days.
 */
data class FlashcardReviewRecord(
    val intervalDays: Int = 0,
    val nextReviewAtMillis: Long = 0L,
    val lastKnown: Boolean = false
) {
    fun isDue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return nextReviewAtMillis <= nowMillis
    }
}

class FlashcardReviewStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "examsaathi_flashcard_srs",
        Context.MODE_PRIVATE
    )

    private val dayMillis = 24L * 60L * 60L * 1000L

    fun getRecord(cardKey: String): FlashcardReviewRecord {
        val raw = prefs.getString(cardKey, null) ?: return FlashcardReviewRecord()
        val parts = raw.split("|")
        if (parts.size < 3) return FlashcardReviewRecord()
        return FlashcardReviewRecord(
            intervalDays = parts[0].toIntOrNull() ?: 0,
            nextReviewAtMillis = parts[1].toLongOrNull() ?: 0L,
            lastKnown = parts[2] == "1"
        )
    }

    fun markKnown(cardKey: String, nowMillis: Long = System.currentTimeMillis()): FlashcardReviewRecord {
        val current = getRecord(cardKey)
        val nextInterval = when {
            current.intervalDays <= 0 -> 1
            current.intervalDays == 1 -> 3
            else -> 7
        }
        val updated = FlashcardReviewRecord(
            intervalDays = nextInterval,
            nextReviewAtMillis = nowMillis + nextInterval * dayMillis,
            lastKnown = true
        )
        saveRecord(cardKey, updated)
        return updated
    }

    fun markUnknown(cardKey: String, nowMillis: Long = System.currentTimeMillis()): FlashcardReviewRecord {
        val updated = FlashcardReviewRecord(
            intervalDays = 1,
            nextReviewAtMillis = nowMillis, // Due right away for reinforcement
            lastKnown = false
        )
        saveRecord(cardKey, updated)
        return updated
    }

    private fun saveRecord(cardKey: String, record: FlashcardReviewRecord) {
        val encoded = "${record.intervalDays}|${record.nextReviewAtMillis}|${if (record.lastKnown) "1" else "0"}"
        prefs.edit().putString(cardKey, encoded).apply()
    }
}
