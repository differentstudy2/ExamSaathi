package com.example.util

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AppRemoteConfig(
    val dailyFreeAiCredits: Int = 15,
    val adRewardAiCredits: Int = 3,
    val aiDoubtEnabled: Boolean = true,
    val homeNoticeEnabled: Boolean = false,
    val homeNoticeTitleBn: String = "",
    val homeNoticeTitleEn: String = "",
    val homeNoticeBodyBn: String = "",
    val homeNoticeBodyEn: String = "",
    val examCountdownLabelBn: String = "",
    val examCountdownLabelEn: String = "",
    val examCountdownDate: String = "",
    val minSupportedVersionCode: Int = 1,
    val lastSyncedEpochMs: Long = 0L
) {
    fun getNoticeTitle(isBengali: Boolean): String =
        if (isBengali) homeNoticeTitleBn.ifBlank { homeNoticeTitleEn }
        else homeNoticeTitleEn.ifBlank { homeNoticeTitleBn }

    fun getNoticeBody(isBengali: Boolean): String =
        if (isBengali) homeNoticeBodyBn.ifBlank { homeNoticeBodyEn }
        else homeNoticeBodyEn.ifBlank { homeNoticeBodyBn }

    fun getCountdownLabel(isBengali: Boolean): String =
        if (isBengali) examCountdownLabelBn.ifBlank { examCountdownLabelEn }
        else examCountdownLabelEn.ifBlank { examCountdownLabelBn }

    fun getDaysUntilExam(): Int? {
        val rawDate = examCountdownDate.trim()
        if (rawDate.isBlank()) return null
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val target = fmt.parse(rawDate) ?: return null
            val diffMs = target.time - Date().time
            val days = TimeUnit.MILLISECONDS.toDays(diffMs).toInt() + 1
            if (days >= 0) days else null
        } catch (_: Exception) {
            null
        }
    }

    fun hasVisibleHomeNotice(): Boolean {
        val noticeReady = homeNoticeEnabled && (
            homeNoticeTitleBn.isNotBlank() ||
                homeNoticeTitleEn.isNotBlank() ||
                homeNoticeBodyBn.isNotBlank() ||
                homeNoticeBodyEn.isNotBlank()
            )
        val countdownReady = getDaysUntilExam() != null &&
            (examCountdownLabelBn.isNotBlank() || examCountdownLabelEn.isNotBlank())
        return noticeReady || countdownReady
    }
}

object RemoteConfigManager {
    private const val TAG = "RemoteConfigManager"

    const val KEY_DAILY_FREE_AI_CREDITS = "daily_free_ai_credits"
    const val KEY_AD_REWARD_AI_CREDITS = "ad_reward_ai_credits"
    const val KEY_AI_DOUBT_ENABLED = "ai_doubt_enabled"
    const val KEY_HOME_NOTICE_ENABLED = "home_notice_enabled"
    const val KEY_HOME_NOTICE_TITLE_BN = "home_notice_title_bn"
    const val KEY_HOME_NOTICE_TITLE_EN = "home_notice_title_en"
    const val KEY_HOME_NOTICE_BODY_BN = "home_notice_body_bn"
    const val KEY_HOME_NOTICE_BODY_EN = "home_notice_body_en"
    const val KEY_EXAM_COUNTDOWN_LABEL_BN = "exam_countdown_label_bn"
    const val KEY_EXAM_COUNTDOWN_LABEL_EN = "exam_countdown_label_en"
    const val KEY_EXAM_COUNTDOWN_DATE = "exam_countdown_date"
    const val KEY_MIN_SUPPORTED_VERSION_CODE = "min_supported_version_code"

    private val _config = MutableStateFlow(AppRemoteConfig())
    val config: StateFlow<AppRemoteConfig> = _config.asStateFlow()

    @Volatile
    private var initialized = false

    fun initialize(context: Context) {
        if (initialized) return
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                Log.d(TAG, "FirebaseApp not initialized; using Remote Config defaults.")
                return
            }

            val rc = Firebase.remoteConfig
            val settings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 60L else 3600L
            }
            rc.setConfigSettingsAsync(settings)
            rc.setDefaultsAsync(R.xml.remote_config_defaults)
                .addOnCompleteListener {
                    publishCurrentValues(rc)
                    fetchAndActivate(rc)
                }

            // Real-time Remote Config listener for instant parameter updates
            rc.addOnConfigUpdateListener(object : ConfigUpdateListener {
                override fun onUpdate(configUpdate: ConfigUpdate) {
                    Log.d(TAG, "Remote Config real-time update keys: ${configUpdate.updatedKeys}")
                    rc.activate().addOnCompleteListener {
                        publishCurrentValues(rc)
                    }
                }

                override fun onError(error: FirebaseRemoteConfigException) {
                    Log.w(TAG, "Remote Config real-time listener error: ${error.code}", error)
                }
            })

            initialized = true
        } catch (e: Throwable) {
            Log.w(TAG, "Remote Config initialization failed; using defaults: ${e.message}")
        }
    }

    fun refreshNow(onComplete: ((Boolean) -> Unit)? = null) {
        try {
            val rc = Firebase.remoteConfig
            rc.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        publishCurrentValues(rc)
                        Log.d(TAG, "Remote Config refreshed (updated=${task.result}).")
                        onComplete?.invoke(true)
                    } else {
                        Log.w(TAG, "Remote Config refresh failed: ${task.exception?.message}")
                        onComplete?.invoke(false)
                    }
                }
        } catch (e: Throwable) {
            Log.w(TAG, "Remote Config refresh unavailable: ${e.message}")
            onComplete?.invoke(false)
        }
    }

    private fun fetchAndActivate(rc: FirebaseRemoteConfig) {
        rc.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    publishCurrentValues(rc)
                    Log.d(TAG, "Remote Config fetchAndActivate succeeded (updated=${task.result}).")
                } else {
                    Log.w(TAG, "Remote Config fetchAndActivate failed: ${task.exception?.message}")
                }
            }
    }

    private fun publishCurrentValues(rc: FirebaseRemoteConfig) {
        try {
            val dailyCredits = rc.getLong(KEY_DAILY_FREE_AI_CREDITS).toInt().coerceIn(1, 500)
            val adCredits = rc.getLong(KEY_AD_REWARD_AI_CREDITS).toInt().coerceIn(1, 50)
            val minVer = rc.getLong(KEY_MIN_SUPPORTED_VERSION_CODE).toInt().coerceAtLeast(1)

            _config.value = AppRemoteConfig(
                dailyFreeAiCredits = dailyCredits,
                adRewardAiCredits = adCredits,
                aiDoubtEnabled = rc.getBoolean(KEY_AI_DOUBT_ENABLED),
                homeNoticeEnabled = rc.getBoolean(KEY_HOME_NOTICE_ENABLED),
                homeNoticeTitleBn = rc.getString(KEY_HOME_NOTICE_TITLE_BN).trim(),
                homeNoticeTitleEn = rc.getString(KEY_HOME_NOTICE_TITLE_EN).trim(),
                homeNoticeBodyBn = rc.getString(KEY_HOME_NOTICE_BODY_BN).trim(),
                homeNoticeBodyEn = rc.getString(KEY_HOME_NOTICE_BODY_EN).trim(),
                examCountdownLabelBn = rc.getString(KEY_EXAM_COUNTDOWN_LABEL_BN).trim(),
                examCountdownLabelEn = rc.getString(KEY_EXAM_COUNTDOWN_LABEL_EN).trim(),
                examCountdownDate = rc.getString(KEY_EXAM_COUNTDOWN_DATE).trim(),
                minSupportedVersionCode = minVer,
                lastSyncedEpochMs = System.currentTimeMillis()
            )
        } catch (e: Throwable) {
            Log.w(TAG, "Unable to read Remote Config values: ${e.message}")
        }
    }
}
