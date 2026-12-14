package com.example.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.crashlytics.setCustomKeys
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Centralized, privacy-aware wrapper around Firebase Crashlytics.
 * - Never attaches PII (names, emails, phone numbers) or user IDs for under-13 users.
 * - Attaches non-PII diagnostic keys (screen, class, language, build info) and breadcrumbs.
 * - Respects user opt-in toggle persisted in SharedPreferences.
 */
object CrashlyticsManager {
    private const val TAG = "CrashlyticsManager"
    private const val PREFS_NAME = "crashlytics_prefs"
    private const val KEY_COLLECTION_ENABLED = "crash_reporting_enabled"

    private val _isCollectionEnabled = MutableStateFlow(true)
    val isCollectionEnabled: StateFlow<Boolean> = _isCollectionEnabled.asStateFlow()

    @Volatile
    private var initialized = false

    @Volatile
    private var appContextRef: Context? = null

    private fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        val savedEnabled = getPrefs(appContext).getBoolean(KEY_COLLECTION_ENABLED, true)
        _isCollectionEnabled.value = savedEnabled

        if (initialized) return
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                Log.d(TAG, "FirebaseApp not initialized; skipping Crashlytics setup.")
                return
            }

            val crashlytics = Firebase.crashlytics
            crashlytics.isCrashlyticsCollectionEnabled = savedEnabled
            crashlytics.setCustomKeys {
                key("app_version", BuildConfig.VERSION_NAME)
                key("version_code", BuildConfig.VERSION_CODE)
                key("build_type", BuildConfig.BUILD_TYPE)
                key("app_id", BuildConfig.APPLICATION_ID)
            }
            crashlytics.log("App initialized: v${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE})")
            initialized = true
            Log.i(TAG, "Firebase Crashlytics initialized (enabled=$savedEnabled).")
        } catch (e: Throwable) {
            Log.w(TAG, "Crashlytics initialization failed: ${e.message}")
        }
    }

    fun setCollectionEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        appContextRef = appContext
        getPrefs(appContext).edit { putBoolean(KEY_COLLECTION_ENABLED, enabled) }
        _isCollectionEnabled.value = enabled
        try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                Firebase.crashlytics.isCrashlyticsCollectionEnabled = enabled
                Log.i(TAG, "Crashlytics collection toggled: $enabled")
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to update Crashlytics collection flag: ${e.message}")
        }
    }

    fun setCurrentScreen(screenName: String) {
        if (!_isCollectionEnabled.value || !isFirebaseReady()) return
        try {
            val crashlytics = Firebase.crashlytics
            crashlytics.setCustomKey("current_screen", screenName)
            crashlytics.log("Navigate -> $screenName")
        } catch (_: Throwable) {}
    }

    fun updateAppContext(
        activeClassId: String? = null,
        isBengali: Boolean? = null,
        isGuest: Boolean? = null,
        isPro: Boolean? = null,
        isUnder13: Boolean? = null
    ) {
        if (!_isCollectionEnabled.value || !isFirebaseReady()) return
        try {
            val crashlytics = Firebase.crashlytics
            crashlytics.setCustomKeys {
                activeClassId?.takeIf { it.isNotBlank() }?.let { key("active_class", it) }
                isBengali?.let { key("app_language", if (it) "bn" else "en") }
                isGuest?.let { key("is_guest", it) }
                isPro?.let { key("is_pro", it) }
                isUnder13?.let { key("age_band", if (it) "under_13" else "13_plus") }
            }
            if (isUnder13 == true) {
                // Families Policy compliance: never associate a persistent user identifier for under-13 users
                crashlytics.setUserId("")
            }
        } catch (_: Throwable) {}
    }

    fun setOpaqueUserId(uid: String?, isUnder13: Boolean, isAnonymous: Boolean) {
        if (!_isCollectionEnabled.value || !isFirebaseReady()) return
        try {
            val safeId = if (isUnder13 || isAnonymous || uid.isNullOrBlank()) "" else uid
            Firebase.crashlytics.setUserId(safeId)
        } catch (_: Throwable) {}
    }

    fun clearUserContext() {
        if (!isFirebaseReady()) return
        try {
            val crashlytics = Firebase.crashlytics
            crashlytics.setUserId("")
            crashlytics.setCustomKey("is_guest", true)
            crashlytics.log("User signed out")
        } catch (_: Throwable) {}
    }

    fun logBreadcrumb(message: String) {
        if (!_isCollectionEnabled.value || !isFirebaseReady() || message.isBlank()) return
        try {
            Firebase.crashlytics.log(message.take(200))
        } catch (_: Throwable) {}
    }

    fun recordNonFatal(tag: String, throwable: Throwable, contextMessage: String? = null) {
        if (!_isCollectionEnabled.value || !isFirebaseReady()) return
        try {
            val crashlytics = Firebase.crashlytics
            if (!contextMessage.isNullOrBlank()) {
                crashlytics.log("[$tag] $contextMessage")
            } else {
                crashlytics.log("[$tag] Non-fatal: ${throwable.javaClass.simpleName}")
            }
            crashlytics.recordException(throwable)
        } catch (_: Throwable) {}
    }

    /**
     * Records a harmless non-fatal diagnostic event so admins can verify
     * Firebase Crashlytics pipeline delivery without crashing the app.
     */
    fun sendDiagnosticTestEvent(): Boolean {
        if (!_isCollectionEnabled.value || !isFirebaseReady()) return false
        return try {
            val crashlytics = Firebase.crashlytics
            crashlytics.log("Admin diagnostic non-fatal verification event triggered")
            crashlytics.recordException(
                IllegalStateException("ExamSaathi Crashlytics Diagnostic Verification (non-fatal)")
            )
            crashlytics.sendUnsentReports()
            true
        } catch (e: Throwable) {
            Log.w(TAG, "Diagnostic test event failed: ${e.message}")
            false
        }
    }

    private fun isFirebaseReady(): Boolean {
        val ctx = appContextRef ?: return false
        return try {
            FirebaseApp.getApps(ctx).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }
}
