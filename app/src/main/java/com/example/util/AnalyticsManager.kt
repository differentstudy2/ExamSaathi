package com.example.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Privacy-first wrapper around Firebase Analytics.
 * - Strictly disables collection for Under-13 users (Google Play Families Policy compliance).
 * - Never collects Advertising ID (ADID disabled in AndroidManifest.xml) or PII.
 * - Tracks screen views, quiz/mock completions, AI doubt usage, and class switches.
 */
object AnalyticsManager {
    private const val TAG = "AnalyticsManager"
    private const val PREFS_NAME = "analytics_prefs"
    private const val KEY_ANALYTICS_ENABLED = "usage_analytics_enabled"

    private val _isAnalyticsEnabled = MutableStateFlow(true)
    val isAnalyticsEnabled: StateFlow<Boolean> = _isAnalyticsEnabled.asStateFlow()

    @Volatile
    private var initialized = false

    @Volatile
    private var isChildDirected = false

    @Volatile
    private var appContextRef: Context? = null

    private fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        isChildDirected = AgeGatePreferences.isUnder13(appContext)
        val userPref = getPrefs(appContext).getBoolean(KEY_ANALYTICS_ENABLED, true)
        val effectiveEnabled = !isChildDirected && userPref
        _isAnalyticsEnabled.value = effectiveEnabled

        if (initialized) return
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                Log.d(TAG, "FirebaseApp not initialized; skipping Analytics setup.")
                return
            }
            val analytics = Firebase.analytics
            analytics.setAnalyticsCollectionEnabled(effectiveEnabled)
            if (isChildDirected) {
                analytics.setUserId(null)
            }
            initialized = true
            Log.i(TAG, "Firebase Analytics initialized (enabled=$effectiveEnabled, under13=$isChildDirected).")
        } catch (e: Throwable) {
            Log.w(TAG, "Analytics initialization failed: ${e.message}")
        }
    }

    fun applyAgePolicy(context: Context, band: UserAgeBand) {
        val appContext = context.applicationContext
        appContextRef = appContext
        isChildDirected = band == UserAgeBand.UNDER_13
        val userPref = getPrefs(appContext).getBoolean(KEY_ANALYTICS_ENABLED, true)
        val effectiveEnabled = !isChildDirected && userPref
        _isAnalyticsEnabled.value = effectiveEnabled

        try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                val analytics = Firebase.analytics
                analytics.setAnalyticsCollectionEnabled(effectiveEnabled)
                if (isChildDirected) {
                    analytics.setUserId(null)
                    analytics.resetAnalyticsData()
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to apply age policy to Analytics: ${e.message}")
        }
    }

    fun setCollectionEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        appContextRef = appContext
        getPrefs(appContext).edit { putBoolean(KEY_ANALYTICS_ENABLED, enabled) }
        val effectiveEnabled = !isChildDirected && enabled
        _isAnalyticsEnabled.value = effectiveEnabled
        try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                Firebase.analytics.setAnalyticsCollectionEnabled(effectiveEnabled)
                Log.i(TAG, "Analytics collection updated: $effectiveEnabled")
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to update Analytics collection flag: ${e.message}")
        }
    }

    fun setUserProperties(
        classId: String? = null,
        isBengali: Boolean? = null,
        isPro: Boolean? = null
    ) {
        if (!canLog()) return
        try {
            val analytics = Firebase.analytics
            classId?.takeIf { it.isNotBlank() }?.let {
                analytics.setUserProperty("student_class", it.take(36))
            }
            isBengali?.let {
                analytics.setUserProperty("app_language", if (it) "bn" else "en")
            }
            isPro?.let {
                analytics.setUserProperty("is_pro", it.toString())
            }
        } catch (_: Throwable) {}
    }

    fun clearUserContext() {
        if (!isFirebaseReady()) return
        try {
            Firebase.analytics.setUserId(null)
        } catch (_: Throwable) {}
    }

    fun logScreenView(screenName: String) {
        if (!canLog() || screenName.isBlank()) return
        try {
            Firebase.analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
                param(FirebaseAnalytics.Param.SCREEN_NAME, screenName.take(40))
                param(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
            }
        } catch (_: Throwable) {}
    }

    fun logQuizStarted(mode: String, classId: String, questionCount: Int) {
        if (!canLog()) return
        try {
            Firebase.analytics.logEvent("quiz_started") {
                param("quiz_mode", mode.take(40))
                param("student_class", classId.take(40))
                param("question_count", questionCount.toLong())
            }
        } catch (_: Throwable) {}
    }

    fun logQuizCompleted(
        mode: String,
        classId: String,
        score: Int,
        totalQuestions: Int,
        accuracyPct: Int,
        xpEarned: Int
    ) {
        if (!canLog()) return
        try {
            Firebase.analytics.logEvent("quiz_completed") {
                param("quiz_mode", mode.take(40))
                param("student_class", classId.take(40))
                param("score", score.toLong())
                param("total_questions", totalQuestions.toLong())
                param("accuracy_pct", accuracyPct.toLong())
                param("xp_earned", xpEarned.toLong())
            }
        } catch (_: Throwable) {}
    }

    fun logAiDoubtAsked(
        subject: String,
        classId: String,
        mode: String,
        hasImage: Boolean,
        isBengali: Boolean
    ) {
        if (!canLog()) return
        try {
            Firebase.analytics.logEvent("ai_doubt_asked") {
                param("subject", subject.ifBlank { "general" }.take(40))
                param("student_class", classId.ifBlank { "unknown" }.take(40))
                param("tutor_mode", mode.take(40))
                param("has_image", if (hasImage) 1L else 0L)
                param("language", if (isBengali) "bn" else "en")
            }
        } catch (_: Throwable) {}
    }

    fun logClassSwitched(classId: String) {
        if (!canLog() || classId.isBlank()) return
        try {
            Firebase.analytics.logEvent("class_switched") {
                param("student_class", classId.take(40))
            }
        } catch (_: Throwable) {}
    }

    fun logLogin(method: String) {
        if (!canLog()) return
        try {
            Firebase.analytics.logEvent(FirebaseAnalytics.Event.LOGIN) {
                param(FirebaseAnalytics.Param.METHOD, method.take(40))
            }
        } catch (_: Throwable) {}
    }

    private fun canLog(): Boolean = !isChildDirected && _isAnalyticsEnabled.value && isFirebaseReady()

    private fun isFirebaseReady(): Boolean {
        val ctx = appContextRef ?: return false
        return try {
            FirebaseApp.getApps(ctx).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }
}
