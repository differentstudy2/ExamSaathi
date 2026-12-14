package com.example.notification

import android.content.Context
import android.util.Log
import com.example.data.firestore.FirestoreService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MadhyamikFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var lastHandledToken: String? = null

    override fun onRegistered(token: String) {
        super.onRegistered(token)
        handleTokenRefresh(token)
    }

    @Deprecated("Use onRegistered instead", ReplaceWith("onRegistered(token)"))
    override fun onNewToken(token: String) {
        handleTokenRefresh(token)
    }

    private fun handleTokenRefresh(token: String) {
        if (token.isBlank() || token == lastHandledToken) return
        lastHandledToken = token
        Log.d(TAG, "FCM registration token refreshed.")
        FcmTopicManager.saveToken(applicationContext, token)

        // Ensure default broadcast topics are subscribed when a fresh token is issued
        val prefs = applicationContext.getSharedPreferences("desh_exam_prefs", Context.MODE_PRIVATE)
        val studyReminders = prefs.getBoolean("pref_study_reminder_enabled", true)
        val mockAlerts = prefs.getBoolean("pref_mock_test_alerts_enabled", true)
        val examTips = prefs.getBoolean("pref_exam_tips_alerts_enabled", true)
        val streakAlerts = prefs.getBoolean("pref_streak_saver_alerts_enabled", true)
        val savedClassId = prefs.getString("pref_last_class_id", null)

        FcmTopicManager.syncPreferencesWithTopics(
            context = applicationContext,
            studyRemindersEnabled = studyReminders,
            mockTestAlertsEnabled = mockAlerts,
            examTipsEnabled = examTips,
            streakAlertsEnabled = streakAlerts,
            activeClassId = savedClassId
        )

        // Sync token to signed-in user's Firestore device document (non-anonymous only)
        val currentUser = try {
            Firebase.auth.currentUser
        } catch (_: Throwable) {
            null
        }
        if (currentUser != null && !currentUser.isAnonymous) {
            serviceScope.launch {
                try {
                    FirestoreService(applicationContext).saveUserFcmToken(
                        userId = currentUser.uid,
                        fcmToken = token,
                        classId = savedClassId ?: "",
                        subscribedTopics = FcmTopicManager.getSubscribedTopics(applicationContext).toList()
                    )
                } catch (e: Throwable) {
                    Log.w(TAG, "Failed to sync refreshed FCM token to Firestore: ${e.message}")
                }
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "FCM message received from: ${remoteMessage.from}")

        val data = remoteMessage.data
        val notification = remoteMessage.notification

        val title = data["title"] ?: notification?.title
        val body = data["body"] ?: notification?.body
        val type = data["type"] ?: data["category"] ?: "general"
        val targetScreen = data["target_screen"]
            ?: data["screen"]
            ?: MadhyamikNotificationManager.DESTINATION_HOME
        val targetId = data["target_id"] ?: data["test_id"]
        val subjectName = data["subject_name"] ?: data["subject"]

        val prefs = applicationContext.getSharedPreferences("desh_exam_prefs", Context.MODE_PRIVATE)
        val isBengali = prefs.getBoolean("pref_is_bengali", true)

        if (!title.isNullOrBlank() || !body.isNullOrBlank()) {
            when (type.lowercase()) {
                "study_reminder", "reminder", "daily_study" -> {
                    MadhyamikNotificationManager.showDailyStudyReminder(
                        context = applicationContext,
                        title = title,
                        body = body,
                        subjectName = subjectName,
                        isBengali = isBengali
                    )
                }
                "mock_test", "mock_test_alert", "exam_alert" -> {
                    val startsIn = data["starts_in_minutes"]?.toIntOrNull()
                    MadhyamikNotificationManager.showMockTestAlert(
                        context = applicationContext,
                        title = title,
                        body = body,
                        testTitle = data["test_title"],
                        testId = targetId,
                        startsInMinutes = startsIn,
                        isBengali = isBengali
                    )
                }
                "streak_saver", "streak_alert" -> {
                    val streakDays = data["streak_days"]?.toIntOrNull() ?: 1
                    MadhyamikNotificationManager.showStreakSaverAlert(
                        context = applicationContext,
                        streakDays = streakDays,
                        isBengali = isBengali
                    )
                }
                "board_notice", "exam_tip", "announcement" -> {
                    MadhyamikNotificationManager.showCustomFcmNotification(
                        context = applicationContext,
                        title = title ?: if (isBengali) "ExamSaathi নোটিশ" else "ExamSaathi Notice",
                        body = body ?: if (isBengali) "নতুন আপডেট এসেছে!" else "New study update available!",
                        channelId = MadhyamikNotificationManager.CHANNEL_BOARD_NOTICES,
                        navigateTo = targetScreen,
                        targetId = targetId
                    )
                }
                else -> {
                    val channel = data["channel"] ?: MadhyamikNotificationManager.CHANNEL_STUDY_REMINDERS
                    MadhyamikNotificationManager.showCustomFcmNotification(
                        context = applicationContext,
                        title = title ?: if (isBengali) "ExamSaathi প্রস্তুতি" else "ExamSaathi",
                        body = body ?: if (isBengali) "আপনার নতুন পাঠ আপডেট এসেছে!" else "New study update available!",
                        channelId = channel,
                        navigateTo = targetScreen,
                        targetId = targetId
                    )
                }
            }
        }
    }

    companion object {
        private const val TAG = "MadhyamikFCMService"
    }
}
