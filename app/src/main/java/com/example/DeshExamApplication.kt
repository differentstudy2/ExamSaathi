package com.example

import android.app.Application
import android.util.Log
import com.example.notification.MadhyamikNotificationManager
import com.google.firebase.FirebaseApp

class DeshExamApplication : Application() {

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

        // Initialize Google Mobile Ads SDK safely and lazily
        try {
            com.example.util.AdMobManager.initialize(this)
            Log.i("DeshExamApplication", "AdMob initialized.")
        } catch (e: Throwable) {
            Log.e("DeshExamApplication", "AdMob initialization failed: ${e.message}", e)
        }

        Log.i("DeshExamApplication", "Application onCreate completed")
    }
}
