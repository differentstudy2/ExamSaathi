package com.example.notification

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FcmTopicManager {
    private const val TAG = "FcmTopicManager"
    private const val PREFS_NAME = "fcm_prefs"
    private const val FCM_SDK_PREFS_NAME = "com.google.firebase.messaging"
    private const val FCM_SDK_AUTO_INIT_KEY = "auto_init"
    private const val KEY_FCM_TOKEN = "fcm_registration_token"
    private const val KEY_SUBSCRIBED_TOPICS = "subscribed_topics"
    private const val KEY_ACTIVE_CLASS_TOPIC = "active_class_topic"
    private const val KEY_HARD_FAILURE_UNTIL = "fcm_hard_failure_until_ms"
    private const val HARD_FAILURE_COOLDOWN_MS = 24L * 60L * 60L * 1000L

    const val TOPIC_ALL_STUDENTS = "examsaathi_all"
    const val TOPIC_DAILY_STUDY_REMINDERS = "daily_study_reminders"
    const val TOPIC_MOCK_TEST_ALERTS = "mock_test_alerts"
    const val TOPIC_EXAM_TIPS = "exam_tips_bengali"
    const val TOPIC_MADHYAMIK_ALL = "madhyamik_all"
    const val TOPIC_STREAK_ALERTS = "streak_alerts"

    private val _tokenFlow = MutableStateFlow("")
    val tokenFlow: StateFlow<String> = _tokenFlow.asStateFlow()

    private val _isConnectedFlow = MutableStateFlow(false)
    val isConnectedFlow: StateFlow<Boolean> = _isConnectedFlow.asStateFlow()

    private val _subscribedTopicsFlow = MutableStateFlow<Set<String>>(emptySet())
    val subscribedTopicsFlow: StateFlow<Set<String>> = _subscribedTopicsFlow.asStateFlow()

    private val _activeClassTopicFlow = MutableStateFlow("")
    val activeClassTopicFlow: StateFlow<String> = _activeClassTopicFlow.asStateFlow()

    @Volatile
    private var initialized = false

    private val registrationHardFailed = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun getPrefs(context: Context): SharedPreferences {
        return (context.applicationContext ?: context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun isHardRegistrationFailure(error: Throwable?): Boolean {
        val msg = error?.message.orEmpty()
        return msg.contains("TOO_MANY_REGISTRATIONS", ignoreCase = true) ||
            msg.contains("AUTHENTICATION_FAILED", ignoreCase = true) ||
            msg.contains("INVALID_SENDER", ignoreCase = true) ||
            msg.contains("MISSING_INSTANCEID_SERVICE", ignoreCase = true)
    }

    private fun isEmulatorDevice(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty().lowercase()
        val model = Build.MODEL.orEmpty().lowercase()
        val hardware = Build.HARDWARE.orEmpty().lowercase()
        val product = Build.PRODUCT.orEmpty().lowercase()
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
        val brand = Build.BRAND.orEmpty().lowercase()
        val device = Build.DEVICE.orEmpty().lowercase()
        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("emulator") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            hardware.contains("cutf_cvm") ||
            product.contains("sdk") ||
            product.contains("emulator") ||
            product.contains("simulator") ||
            manufacturer.contains("genymotion") ||
            (brand.startsWith("generic") && device.startsWith("generic"))
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        val appContext = context.applicationContext ?: context
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            runCatching { NotificationManagerCompat.from(appContext).areNotificationsEnabled() }
                .getOrDefault(true)
        }
    }

    private fun isInHardFailureCooldown(context: Context): Boolean {
        if (registrationHardFailed.get()) return true
        val blockedUntil = runCatching {
            getPrefs(context).getLong(KEY_HARD_FAILURE_UNTIL, 0L)
        }.getOrDefault(0L)
        if (blockedUntil > System.currentTimeMillis()) {
            registrationHardFailed.set(true)
            return true
        }
        return false
    }

    private fun recordHardFailure(context: Context) {
        registrationHardFailed.set(true)
        _isConnectedFlow.value = false
        val appContext = context.applicationContext ?: context
        runCatching {
            getPrefs(appContext).edit {
                putLong(KEY_HARD_FAILURE_UNTIL, System.currentTimeMillis() + HARD_FAILURE_COOLDOWN_MS)
            }
        }
        runCatching {
            appContext.getSharedPreferences(FCM_SDK_PREFS_NAME, Context.MODE_PRIVATE)
                .edit { putBoolean(FCM_SDK_AUTO_INIT_KEY, false) }
        }
        runCatching { Firebase.messaging.isAutoInitEnabled = false }
    }

    /**
     * Called from Application.attachBaseContext BEFORE FirebaseInitProvider runs.
     * Ensures any previously persisted `auto_init = true` flag inside Firebase Messaging's
     * SharedPreferences does not override AndroidManifest's `firebase_messaging_auto_init_enabled=false`.
     */
    fun disableStaleAutoInitIfNeeded(context: Context) {
        val hasValidToken = !getStoredToken(context).isNullOrBlank()
        val blocked = isInHardFailureCooldown(context)
        if (!hasValidToken || blocked || isEmulatorDevice()) {
            runCatching {
                context.getSharedPreferences(FCM_SDK_PREFS_NAME, Context.MODE_PRIVATE)
                    .edit { putBoolean(FCM_SDK_AUTO_INIT_KEY, false) }
            }
        }
    }

    /**
     * Restores cached FCM token and local topic preferences without triggering eager
     * FirebaseInstanceId network registration on cold start.
     */
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        restoreCachedState(appContext)
        isInHardFailureCooldown(appContext)
        if (initialized) return
        initialized = true
    }

    /**
     * Requests an FCM token automatically on eligible physical devices once notification
     * permission has been granted. Skips emulators and hard-failed devices so GMS never
     * enters a TOO_MANY_REGISTRATIONS error loop.
     */
    fun requestTokenIfEligible(context: Context) {
        val appContext = context.applicationContext
        if (isEmulatorDevice() || isInHardFailureCooldown(appContext) || !hasNotificationPermission(appContext)) {
            return
        }
        if (!getStoredToken(appContext).isNullOrBlank()) {
            restoreCachedState(appContext)
            return
        }
        fetchFcmToken(appContext, userInitiated = false)
    }

    private fun restoreCachedState(context: Context) {
        val stored = getStoredToken(context)
        if (!stored.isNullOrBlank() && !stored.startsWith("local_dev_token_")) {
            _tokenFlow.value = stored
            _isConnectedFlow.value = true
        }
        _subscribedTopicsFlow.value = getSubscribedTopics(context)
        _activeClassTopicFlow.value = getPrefs(context).getString(KEY_ACTIVE_CLASS_TOPIC, "") ?: ""
    }

    fun saveToken(context: Context, token: String) {
        if (token.isBlank() || token.startsWith("local_dev_token_")) return
        val appContext = context.applicationContext
        registrationHardFailed.set(false)
        getPrefs(appContext).edit {
            putString(KEY_FCM_TOKEN, token)
            remove(KEY_HARD_FAILURE_UNTIL)
        }
        _tokenFlow.value = token
        _isConnectedFlow.value = true
        Log.d(TAG, "FCM registration token updated.")
        syncStoredTopicsToCloud(appContext)
    }

    fun getStoredToken(context: Context): String? {
        val token = getPrefs(context).getString(KEY_FCM_TOKEN, null)
        return token?.takeUnless { it.startsWith("local_dev_token_") }
    }

    fun getSubscribedTopics(context: Context): Set<String> {
        return getPrefs(context).getStringSet(KEY_SUBSCRIBED_TOPICS, emptySet())?.toSet() ?: emptySet()
    }

    private fun recordTopicSubscription(context: Context, topic: String, isSubscribed: Boolean) {
        val appContext = context.applicationContext
        val current = getSubscribedTopics(appContext).toMutableSet()
        if (isSubscribed) {
            current.add(topic)
        } else {
            current.remove(topic)
        }
        getPrefs(appContext).edit { putStringSet(KEY_SUBSCRIBED_TOPICS, current) }
        _subscribedTopicsFlow.value = current
    }

    /**
     * Fetches the current FCM registration token from Firebase and saves it locally.
     * Automatically trips a persisted circuit breaker on TOO_MANY_REGISTRATIONS so Play Services isn't hammered.
     */
    fun fetchFcmToken(
        context: Context,
        userInitiated: Boolean = false,
        onTokenRetrieved: ((String) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        getStoredToken(appContext)?.let { cached ->
            _tokenFlow.value = cached
            _isConnectedFlow.value = true
            onTokenRetrieved?.invoke(cached)
        }

        if (isInHardFailureCooldown(appContext)) return
        if (!userInitiated && (isEmulatorDevice() || !hasNotificationPermission(appContext))) return

        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) return
            Firebase.messaging.token
                .addOnCompleteListener { task ->
                    try {
                        if (task.isSuccessful && !task.result.isNullOrBlank()) {
                            val token = task.result
                            if (!isEmulatorDevice()) {
                                runCatching { Firebase.messaging.isAutoInitEnabled = true }
                            }
                            saveToken(appContext, token)
                            onTokenRetrieved?.invoke(token)
                            Log.i(TAG, "FCM registration token retrieved successfully.")
                        } else {
                            val ex = task.exception
                            if (isHardRegistrationFailure(ex)) {
                                recordHardFailure(appContext)
                                Log.w(TAG, "FCM paused due to device Play Services limit (${ex?.message}).")
                            } else {
                                Log.w(TAG, "FCM token retrieval deferred: ${ex?.message}")
                            }
                        }
                    } catch (e: Throwable) {
                        Log.w(TAG, "FCM token callback warning: ${e.message}")
                    }
                }
        } catch (e: Throwable) {
            Log.w(TAG, "FCM messaging service unavailable: ${e.message}")
        }
    }

    private fun syncStoredTopicsToCloud(context: Context) {
        if (isInHardFailureCooldown(context) || _tokenFlow.value.isBlank()) return
        try {
            if (FirebaseApp.getApps(context).isEmpty()) return
            val topics = getSubscribedTopics(context)
            val messaging = Firebase.messaging
            topics.forEach { topic ->
                if (isValidTopicName(topic)) {
                    messaging.subscribeToTopic(topic)
                        .addOnFailureListener { e ->
                            if (isHardRegistrationFailure(e)) {
                                recordHardFailure(context)
                            }
                            Log.w(TAG, "Deferred topic sync failed for $topic: ${e.message}")
                        }
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Topic cloud sync skipped: ${e.message}")
        }
    }

    /**
     * Converts any ExamSaathi classId (e.g. "class_10_wbbse") into a valid FCM topic name
     * such as "examsaathi_class_10".
     */
    fun buildClassTopic(classId: String): String {
        val cleaned = classId.trim().lowercase()
        val digitMatch = Regex("class_(\\d+)").find(cleaned)?.groupValues?.getOrNull(1)
        if (!digitMatch.isNullOrBlank()) {
            return "examsaathi_class_$digitMatch"
        }
        val sanitized = cleaned.replace(Regex("[^a-z0-9_\\-]"), "_").trim('_')
        return if (sanitized.isNotBlank()) "examsaathi_$sanitized" else "examsaathi_class_10"
    }

    /**
     * Keeps the device subscribed exclusively to the student's active class topic.
     */
    fun syncClassTopic(context: Context, classId: String) {
        if (classId.isBlank()) return
        val appContext = context.applicationContext
        val newTopic = buildClassTopic(classId)
        val prefs = getPrefs(appContext)
        val previousTopic = prefs.getString(KEY_ACTIVE_CLASS_TOPIC, null)

        if (!previousTopic.isNullOrBlank() && previousTopic != newTopic) {
            unsubscribeFromTopic(appContext, previousTopic)
        }
        prefs.edit { putString(KEY_ACTIVE_CLASS_TOPIC, newTopic) }
        _activeClassTopicFlow.value = newTopic
        subscribeToTopic(appContext, newTopic)
    }

    fun subscribeToTopic(context: Context, topic: String, onComplete: ((Boolean) -> Unit)? = null) {
        if (!isValidTopicName(topic)) {
            onComplete?.invoke(false)
            return
        }
        val appContext = context.applicationContext
        recordTopicSubscription(appContext, topic, isSubscribed = true)

        // Only call cloud topic API when a valid FCM registration token is active
        if (isInHardFailureCooldown(appContext) || _tokenFlow.value.isBlank()) {
            onComplete?.invoke(false)
            return
        }

        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                onComplete?.invoke(false)
                return
            }
            Firebase.messaging.subscribeToTopic(topic)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.i(TAG, "Subscribed to FCM topic: $topic")
                        onComplete?.invoke(true)
                    } else {
                        if (isHardRegistrationFailure(task.exception)) {
                            recordHardFailure(appContext)
                        }
                        Log.w(TAG, "FCM topic subscribe failed for $topic: ${task.exception?.message}")
                        onComplete?.invoke(false)
                    }
                }
        } catch (e: Throwable) {
            Log.w(TAG, "FCM subscribeToTopic error for $topic: ${e.message}")
            onComplete?.invoke(false)
        }
    }

    fun unsubscribeFromTopic(context: Context, topic: String, onComplete: ((Boolean) -> Unit)? = null) {
        if (!isValidTopicName(topic)) {
            onComplete?.invoke(false)
            return
        }
        val appContext = context.applicationContext
        recordTopicSubscription(appContext, topic, isSubscribed = false)

        if (isInHardFailureCooldown(appContext) || _tokenFlow.value.isBlank()) {
            onComplete?.invoke(false)
            return
        }

        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                onComplete?.invoke(false)
                return
            }
            Firebase.messaging.unsubscribeFromTopic(topic)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.i(TAG, "Unsubscribed from FCM topic: $topic")
                        onComplete?.invoke(true)
                    } else {
                        if (isHardRegistrationFailure(task.exception)) {
                            recordHardFailure(appContext)
                        }
                        Log.w(TAG, "FCM topic unsubscribe failed for $topic: ${task.exception?.message}")
                        onComplete?.invoke(false)
                    }
                }
        } catch (e: Throwable) {
            Log.w(TAG, "FCM unsubscribeFromTopic error for $topic: ${e.message}")
            onComplete?.invoke(false)
        }
    }

    /**
     * Syncs all notification preferences and the active class topic with Firebase Cloud Messaging.
     */
    fun syncPreferencesWithTopics(
        context: Context,
        studyRemindersEnabled: Boolean,
        mockTestAlertsEnabled: Boolean,
        examTipsEnabled: Boolean,
        streakAlertsEnabled: Boolean,
        activeClassId: String? = null
    ) {
        val appContext = context.applicationContext

        if (studyRemindersEnabled) {
            subscribeToTopic(appContext, TOPIC_DAILY_STUDY_REMINDERS)
        } else {
            unsubscribeFromTopic(appContext, TOPIC_DAILY_STUDY_REMINDERS)
        }

        if (mockTestAlertsEnabled) {
            subscribeToTopic(appContext, TOPIC_MOCK_TEST_ALERTS)
        } else {
            unsubscribeFromTopic(appContext, TOPIC_MOCK_TEST_ALERTS)
        }

        if (examTipsEnabled) {
            subscribeToTopic(appContext, TOPIC_EXAM_TIPS)
        } else {
            unsubscribeFromTopic(appContext, TOPIC_EXAM_TIPS)
        }

        if (streakAlertsEnabled) {
            subscribeToTopic(appContext, TOPIC_STREAK_ALERTS)
        } else {
            unsubscribeFromTopic(appContext, TOPIC_STREAK_ALERTS)
        }

        // General broadcast topics for ExamSaathi announcements
        subscribeToTopic(appContext, TOPIC_ALL_STUDENTS)
        subscribeToTopic(appContext, TOPIC_MADHYAMIK_ALL)

        if (!activeClassId.isNullOrBlank()) {
            syncClassTopic(appContext, activeClassId)
        }
    }

    private fun isValidTopicName(topic: String): Boolean {
        return topic.matches(Regex("[a-zA-Z0-9\\-_.~%]+"))
    }
}
