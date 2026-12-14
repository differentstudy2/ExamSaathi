package com.example

import android.app.Application
import android.util.Log
import com.example.notification.MadhyamikNotificationManager
import com.google.firebase.FirebaseApp

class DeshExamApplication : Application() {

    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(base)
        // Clear any stale persisted Firebase Messaging auto_init flag BEFORE FirebaseInitProvider
        // runs so FirebaseInstanceId never starts unguarded background token/topic sync at launch.
        try {
            com.example.notification.FcmTopicManager.disableStaleAutoInitIfNeeded(base)
        } catch (_: Throwable) {
            // Safe fallback if SharedPreferences is unavailable (e.g., direct boot)
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.i("DeshExamApplication", "Application onCreate started")
        
        val isUnitTest = try {
            Class.forName("org.robolectric.Robolectric") != null
        } catch (_: Throwable) {
            false
        }
        if (isUnitTest) {
            Log.i("DeshExamApplication", "Unit test environment detected (Robolectric). Skipping background services initialization.")
            return
        }
        try {
            val app = FirebaseApp.initializeApp(this)
            if (app != null) {
                try {
                    com.example.util.CrashlyticsManager.initialize(this)
                } catch (e: Throwable) {
                    Log.e("DeshExamApplication", "Crashlytics initialization failed: ${e.message}")
                }
                try {
                    com.example.util.AnalyticsManager.initialize(this)
                } catch (e: Throwable) {
                    Log.e("DeshExamApplication", "Analytics initialization failed: ${e.message}")
                }
                try {
                    com.example.util.InAppMessagingManager.initialize(this)
                } catch (e: Throwable) {
                    Log.e("DeshExamApplication", "In-App Messaging initialization failed: ${e.message}")
                }
                try {
                    com.example.util.PerformanceMonitor.initialize(this)
                } catch (e: Throwable) {
                    Log.e("DeshExamApplication", "Performance Monitoring initialization failed: ${e.message}")
                }
                val startupTrace = com.example.util.PerformanceMonitor.startTrace(
                    com.example.util.PerformanceMonitor.TRACE_APP_STARTUP
                )
                try {
                    com.example.notification.FcmTopicManager.initialize(this)
                } catch (e: Throwable) {
                    Log.e("DeshExamApplication", "FCM initialization failed: ${e.message}")
                }
                Log.i("DeshExamApplication", "FirebaseApp successfully initialized.")
                com.example.util.RemoteConfigManager.initialize(this)
                com.example.util.PerformanceMonitor.stopTrace(startupTrace)
            } else {
                Log.i("DeshExamApplication", "FirebaseApp not configured; running in local offline mode.")
            }
        } catch (e: Throwable) {
            Log.e("DeshExamApplication", "CRITICAL: FirebaseApp initialization failed: ${e.message}", e)
        }

        // Initialize notification channels safely
        try {
            MadhyamikNotificationManager.createNotificationChannels(this)
            Log.i("DeshExamApplication", "Notification channels initialized.")
        } catch (e: Throwable) {
            Log.e("DeshExamApplication", "Notification channels setup failed: ${e.message}", e)
        }

        // Prepare age policy in memory only; Google Mobile Ads initializes lazily after the Age Gate
        // when an ad-enabled screen or rewarded action requests it (avoids cold-start WebView init).
        try {
            com.example.util.AdMobManager.prepareAgePolicy(this)
            Log.i("DeshExamApplication", "AdMob age policy prepared (deferred SDK init).")
        } catch (e: Throwable) {
            Log.e("DeshExamApplication", "AdMob age policy prep failed: ${e.message}", e)
        }

        Log.i("DeshExamApplication", "Application onCreate completed")
    }
}
