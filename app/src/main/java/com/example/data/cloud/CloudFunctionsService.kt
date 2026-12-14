package com.example.data.cloud

import android.content.Context
import android.util.Log
import com.example.util.CrashlyticsManager
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.google.firebase.functions.functions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

data class CloudFunctionOutcome<T>(
    val isSuccess: Boolean,
    val data: T? = null,
    val message: String = "",
    val isBackendNotDeployed: Boolean = false
)

data class DailyBonusResult(
    val awardedCoins: Int,
    val alreadyClaimedToday: Boolean,
    val serverDate: String
)

/**
 * Client gateway for ExamSaathi HTTPS Callable Cloud Functions (`asia-south1`).
 * Requires deploying `/functions/index.js` on a Firebase Blaze project via `firebase deploy --only functions`.
 */
class CloudFunctionsService(private val context: Context) {

    private val appContext = context.applicationContext

    private val functionsInstance: FirebaseFunctions? by lazy {
        try {
            val isUnitTest = try {
                Class.forName("org.robolectric.Robolectric") != null
            } catch (_: Throwable) {
                false
            }
            if (isUnitTest || FirebaseApp.getApps(appContext).isEmpty()) {
                null
            } else {
                Firebase.functions(REGION)
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Cloud Functions unavailable: ${e.message}")
            null
        }
    }

    val isAvailable: Boolean
        get() = functionsInstance != null

    /**
     * Admin-only callable to send a topic-targeted FCM push notification via Cloud Functions.
     */
    suspend fun sendAdminBroadcastNotification(
        topic: String,
        title: String,
        body: String,
        targetScreen: String = "home",
        type: String = "board_notice"
    ): CloudFunctionOutcome<String> = withContext(Dispatchers.IO) {
        val fn = functionsInstance ?: return@withContext CloudFunctionOutcome(
            isSuccess = false,
            message = "Firebase is not initialized."
        )
        try {
            val payload = hashMapOf(
                "topic" to topic.trim(),
                "title" to title.trim(),
                "body" to body.trim(),
                "targetScreen" to targetScreen.trim(),
                "type" to type.trim()
            )
            val result = fn.getHttpsCallable("sendAdminBroadcastNotification")
                .withTimeout(15L, TimeUnit.SECONDS)
                .call(payload)
                .await()
            val map = result.getData() as? Map<*, *>
            val messageId = map?.get("messageId")?.toString().orEmpty()
            CloudFunctionOutcome(
                isSuccess = true,
                data = messageId,
                message = "Push broadcast dispatched."
            )
        } catch (e: Throwable) {
            mapException(e, "sendAdminBroadcastNotification")
        }
    }

    /**
     * Server-verified daily study bonus claim (prevents client clock tampering).
     */
    suspend fun claimDailyStreakBonus(): CloudFunctionOutcome<DailyBonusResult> = withContext(Dispatchers.IO) {
        val fn = functionsInstance ?: return@withContext CloudFunctionOutcome(
            isSuccess = false,
            message = "Firebase is not initialized."
        )
        try {
            val result = fn.getHttpsCallable("claimDailyStreakBonus")
                .withTimeout(15L, TimeUnit.SECONDS)
                .call(emptyMap<String, Any>())
                .await()
            val map = result.getData() as? Map<*, *>
            val coins = (map?.get("awardedCoins") as? Number)?.toInt() ?: 0
            val alreadyClaimed = map?.get("alreadyClaimedToday") as? Boolean ?: false
            val serverDate = map?.get("serverDate")?.toString().orEmpty()
            CloudFunctionOutcome(
                isSuccess = true,
                data = DailyBonusResult(
                    awardedCoins = coins,
                    alreadyClaimedToday = alreadyClaimed,
                    serverDate = serverDate
                )
            )
        } catch (e: Throwable) {
            mapException(e, "claimDailyStreakBonus")
        }
    }

    /**
     * Server-side Google Play Billing purchase verification hook for Pro Pass upgrades.
     */
    suspend fun verifyProPassOrder(
        purchaseToken: String,
        productId: String
    ): CloudFunctionOutcome<Boolean> = withContext(Dispatchers.IO) {
        val fn = functionsInstance ?: return@withContext CloudFunctionOutcome(
            isSuccess = false,
            message = "Firebase is not initialized."
        )
        try {
            val payload = hashMapOf(
                "purchaseToken" to purchaseToken,
                "productId" to productId,
                "packageName" to appContext.packageName
            )
            val result = fn.getHttpsCallable("verifyProPassOrder")
                .withTimeout(20L, TimeUnit.SECONDS)
                .call(payload)
                .await()
            val map = result.getData() as? Map<*, *>
            val verified = map?.get("verified") as? Boolean ?: false
            CloudFunctionOutcome(
                isSuccess = verified,
                data = verified,
                message = map?.get("message")?.toString().orEmpty()
            )
        } catch (e: Throwable) {
            mapException(e, "verifyProPassOrder")
        }
    }

    /**
     * Admin-only callable to recalculate statewide leaderboard rankings & percentiles.
     */
    suspend fun computeWeeklyLeaderboardRanks(): CloudFunctionOutcome<Int> = withContext(Dispatchers.IO) {
        val fn = functionsInstance ?: return@withContext CloudFunctionOutcome(
            isSuccess = false,
            message = "Firebase is not initialized."
        )
        try {
            val result = fn.getHttpsCallable("computeWeeklyLeaderboardRanks")
                .withTimeout(25L, TimeUnit.SECONDS)
                .call(emptyMap<String, Any>())
                .await()
            val map = result.getData() as? Map<*, *>
            val updatedCount = (map?.get("updatedCount") as? Number)?.toInt() ?: 0
            CloudFunctionOutcome(
                isSuccess = true,
                data = updatedCount,
                message = "Leaderboard ranks recalculated."
            )
        } catch (e: Throwable) {
            mapException(e, "computeWeeklyLeaderboardRanks")
        }
    }

    private fun <T> mapException(e: Throwable, fnName: String): CloudFunctionOutcome<T> {
        val fnEx = e as? FirebaseFunctionsException
        val notDeployed = fnEx?.code == FirebaseFunctionsException.Code.NOT_FOUND ||
            fnEx?.code == FirebaseFunctionsException.Code.UNIMPLEMENTED
        if (!notDeployed) {
            CrashlyticsManager.recordNonFatal(TAG, e, "Cloud Function '$fnName' failed")
        }
        Log.w(TAG, "Cloud Function '$fnName' error (notDeployed=$notDeployed): ${e.message}")
        return CloudFunctionOutcome(
            isSuccess = false,
            message = if (notDeployed) {
                "Cloud Function '$fnName' is not deployed yet (run firebase deploy --only functions)."
            } else {
                e.localizedMessage ?: "Cloud Function call failed."
            },
            isBackendNotDeployed = notDeployed
        )
    }

    companion object {
        private const val TAG = "CloudFunctionsService"
        const val REGION = "asia-south1"
    }
}
