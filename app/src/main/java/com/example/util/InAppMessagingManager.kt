package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.inappmessaging.FirebaseInAppMessagingClickListener
import com.google.firebase.inappmessaging.FirebaseInAppMessagingImpressionListener
import com.google.firebase.inappmessaging.inAppMessaging
import com.google.firebase.inappmessaging.model.Action
import com.google.firebase.inappmessaging.model.InAppMessage

/**
 * Manages Firebase In-App Messaging (FIAM) campaigns for ExamSaathi.
 * - Automatically suppresses popups during timed quizzes, mock exams, battles, auth, and onboarding
 *   so students are never interrupted while solving questions.
 * - Strictly disables automatic data collection & suppresses messages for Under-13 users
 *   (Google Play Families Policy compliance).
 * - Supports custom ExamSaathi campaign trigger events and `examsaathi://<route>` deep-link CTAs.
 */
object InAppMessagingManager {
    private const val TAG = "InAppMessagingManager"

    const val EVENT_HOME_OPENED = "home_opened"
    const val EVENT_QUIZ_COMPLETED = "quiz_completed"
    const val EVENT_HIGH_SCORE_ACHIEVED = "high_score_achieved"
    const val EVENT_MOCK_HUB_OPENED = "mock_hub_opened"
    const val EVENT_AI_DOUBT_OPENED = "ai_doubt_opened"

    private val DISTRACTION_FREE_SCREENS = setOf(
        "SPLASH",
        "AGE_GATE",
        "AUTH",
        "ONBOARDING",
        "ASSESSMENT",
        "OMR_PRACTICE",
        "LIVE_QUIZ",
        "LIVE_MOCK_TEST",
        "MULTIPLAYER_BATTLE",
        "BATTLE"
    )

    @Volatile
    private var initialized = false

    @Volatile
    private var isChildDirected = false

    @Volatile
    private var isScreenSuppressed = true

    @Volatile
    private var appContextRef: Context? = null

    @Volatile
    private var deepLinkHandler: ((String) -> Unit)? = null

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        isChildDirected = AgeGatePreferences.isUnder13(appContext)

        if (initialized) return
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                Log.d(TAG, "FirebaseApp not initialized; skipping In-App Messaging setup.")
                return
            }

            val fiam = Firebase.inAppMessaging
            fiam.isAutomaticDataCollectionEnabled = !isChildDirected
            // Suppress until the student exits Splash/AgeGate/Auth onto a non-exam screen
            isScreenSuppressed = true
            fiam.setMessagesSuppressed(true)

            fiam.addImpressionListener(FirebaseInAppMessagingImpressionListener { message: InAppMessage ->
                val campaign = message.campaignMetadata?.campaignName ?: "unknown"
                Log.d(TAG, "FIAM impression: $campaign")
                CrashlyticsManager.logBreadcrumb("FIAM impression: $campaign")
            })

            fiam.addClickListener(FirebaseInAppMessagingClickListener { message: InAppMessage, action: Action ->
                val campaign = message.campaignMetadata?.campaignName ?: "unknown"
                val url = action.actionUrl.orEmpty()
                Log.d(TAG, "FIAM click: campaign=$campaign url=$url")
                CrashlyticsManager.logBreadcrumb("FIAM click: $campaign")
                handleActionUrl(url)
            })

            initialized = true
            Log.i(TAG, "Firebase In-App Messaging initialized (under13=$isChildDirected).")
        } catch (e: Throwable) {
            Log.w(TAG, "In-App Messaging initialization failed: ${e.message}")
        }
    }

    fun setDeepLinkHandler(handler: ((String) -> Unit)?) {
        deepLinkHandler = handler
    }

    fun applyAgePolicy(context: Context, band: UserAgeBand) {
        val appContext = context.applicationContext
        appContextRef = appContext
        isChildDirected = band == UserAgeBand.UNDER_13
        try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                val fiam = Firebase.inAppMessaging
                fiam.isAutomaticDataCollectionEnabled = !isChildDirected
                applySuppressionState()
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to apply age policy to FIAM: ${e.message}")
        }
    }

    /**
     * Updates suppression state based on the active screen and fires screen-level trigger events.
     */
    fun onScreenChanged(screenName: String) {
        val normalized = screenName.trim().uppercase()
        isScreenSuppressed = normalized in DISTRACTION_FREE_SCREENS
        applySuppressionState()

        if (!isScreenSuppressed) {
            when (normalized) {
                "HOME" -> triggerEvent(EVENT_HOME_OPENED)
                "MOCK" -> triggerEvent(EVENT_MOCK_HUB_OPENED)
                "DOUBT_SOLVER" -> triggerEvent(EVENT_AI_DOUBT_OPENED)
            }
        }
    }

    fun triggerEvent(eventName: String) {
        if (isChildDirected || isScreenSuppressed || eventName.isBlank() || !isFirebaseReady()) return
        try {
            Firebase.inAppMessaging.triggerEvent(eventName)
            Log.d(TAG, "Triggered FIAM event: $eventName")
        } catch (e: Throwable) {
            Log.w(TAG, "FIAM triggerEvent failed for $eventName: ${e.message}")
        }
    }

    private fun applySuppressionState() {
        if (!isFirebaseReady()) return
        try {
            Firebase.inAppMessaging.setMessagesSuppressed(isChildDirected || isScreenSuppressed)
        } catch (_: Throwable) {}
    }

    private fun handleActionUrl(url: String) {
        if (url.isBlank()) return
        try {
            val uri = Uri.parse(url)
            if (uri.scheme.equals("examsaathi", ignoreCase = true)) {
                val route = uri.host?.takeIf { it.isNotBlank() }
                    ?: uri.lastPathSegment?.takeIf { it.isNotBlank() }
                    ?: return
                deepLinkHandler?.invoke(route)
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Unable to parse FIAM deep link: ${e.message}")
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
