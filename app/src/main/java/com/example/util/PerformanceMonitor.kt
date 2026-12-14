package com.example.util

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.perf.metrics.Trace
import com.google.firebase.perf.performance

/**
 * Privacy-aware wrapper around Firebase Performance Monitoring.
 * - Tracks key ExamSaathi latency traces (app startup, AI Doubt Solver streaming,
 *   quiz/mock loading, and Cloud Storage avatar uploads).
 * - Automatically disables telemetry for Under-13 users (Google Play Families Policy).
 */
object PerformanceMonitor {
    private const val TAG = "PerformanceMonitor"

    const val TRACE_APP_STARTUP = "app_startup_init"
    const val TRACE_AI_DOUBT_STREAM = "ai_doubt_stream_solution"
    const val TRACE_QUIZ_SESSION_LOAD = "quiz_session_load"
    const val TRACE_AVATAR_UPLOAD = "storage_avatar_upload"

    @Volatile
    private var initialized = false

    @Volatile
    private var isChildDirected = false

    @Volatile
    private var appContextRef: Context? = null

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        isChildDirected = AgeGatePreferences.isUnder13(appContext)

        if (initialized) return
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                Log.d(TAG, "FirebaseApp not initialized; skipping Performance Monitoring setup.")
                return
            }
            Firebase.performance.isPerformanceCollectionEnabled = !isChildDirected
            initialized = true
            Log.i(TAG, "Firebase Performance Monitoring initialized (enabled=${!isChildDirected}).")
        } catch (e: Throwable) {
            Log.w(TAG, "Performance Monitoring initialization failed: ${e.message}")
        }
    }

    fun applyAgePolicy(context: Context, band: UserAgeBand) {
        val appContext = context.applicationContext
        appContextRef = appContext
        isChildDirected = band == UserAgeBand.UNDER_13
        try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                Firebase.performance.isPerformanceCollectionEnabled = !isChildDirected
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to apply age policy to Performance Monitoring: ${e.message}")
        }
    }

    fun startTrace(
        name: String,
        attributes: Map<String, String> = emptyMap()
    ): Trace? {
        if (isChildDirected || name.isBlank() || !isFirebaseReady()) return null
        return try {
            val trace = Firebase.performance.newTrace(name.take(100))
            attributes.forEach { (k, v) ->
                if (k.isNotBlank() && v.isNotBlank()) {
                    trace.putAttribute(k.take(40), v.take(100))
                }
            }
            trace.start()
            trace
        } catch (_: Throwable) {
            null
        }
    }

    fun stopTrace(
        trace: Trace?,
        attributes: Map<String, String> = emptyMap(),
        metrics: Map<String, Long> = emptyMap()
    ) {
        if (trace == null) return
        try {
            attributes.forEach { (k, v) ->
                if (k.isNotBlank() && v.isNotBlank()) {
                    trace.putAttribute(k.take(40), v.take(100))
                }
            }
            metrics.forEach { (k, v) ->
                if (k.isNotBlank()) {
                    trace.putMetric(k.take(100), v)
                }
            }
            trace.stop()
        } catch (_: Throwable) {}
    }

    suspend fun <T> traceSuspend(
        name: String,
        attributes: Map<String, String> = emptyMap(),
        block: suspend (Trace?) -> T
    ): T {
        val trace = startTrace(name, attributes)
        var succeeded = false
        return try {
            val result = block(trace)
            succeeded = true
            result
        } finally {
            stopTrace(
                trace = trace,
                attributes = mapOf("status" to if (succeeded) "success" else "error")
            )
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
