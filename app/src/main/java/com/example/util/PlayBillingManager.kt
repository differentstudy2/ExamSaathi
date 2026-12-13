package com.example.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProSubscriptionPlan(
    val productId: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val fallbackPriceBn: String,
    val fallbackPriceEn: String,
    val badgeBn: String? = null,
    val badgeEn: String? = null,
    val formattedPrice: String? = null,
    val isPlayProductAvailable: Boolean = false
)

enum class ProSource {
    NONE,
    COIN_PASS,
    PLAY_SUBSCRIPTION
}

data class ProPassStatus(
    val isActive: Boolean = false,
    val source: ProSource = ProSource.NONE,
    val expiryTimeMs: Long = 0L,
    val activePlanId: String? = null
) {
    val remainingDays: Int
        get() {
            if (!isActive || expiryTimeMs <= 0L) return 0
            val diff = expiryTimeMs - System.currentTimeMillis()
            if (diff <= 0L) return 0
            return ((diff + 86_399_999L) / 86_400_000L).toInt().coerceAtLeast(1)
        }
}

/**
 * Persists Study Coin Pro Pass expiration and Google Play subscription cache locally.
 */
object ProPassPreferences {
    private const val PREF_NAME = "examsaathi_pro_pass"
    private const val KEY_EXPIRY_MS = "pro_expiry_ms"
    private const val KEY_SOURCE = "pro_source"
    private const val KEY_PLAN_ID = "pro_plan_id"

    fun readStatus(context: Context): ProPassStatus {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val sourceStr = prefs.getString(KEY_SOURCE, ProSource.NONE.name) ?: ProSource.NONE.name
        val source = runCatching { ProSource.valueOf(sourceStr) }.getOrDefault(ProSource.NONE)
        val expiryMs = prefs.getLong(KEY_EXPIRY_MS, 0L)
        val planId = prefs.getString(KEY_PLAN_ID, null)
        val now = System.currentTimeMillis()

        return when (source) {
            ProSource.PLAY_SUBSCRIPTION -> ProPassStatus(
                isActive = true,
                source = ProSource.PLAY_SUBSCRIPTION,
                expiryTimeMs = expiryMs,
                activePlanId = planId
            )
            ProSource.COIN_PASS -> {
                if (expiryMs > now) {
                    ProPassStatus(
                        isActive = true,
                        source = ProSource.COIN_PASS,
                        expiryTimeMs = expiryMs,
                        activePlanId = planId
                    )
                } else {
                    clear(context)
                    ProPassStatus(isActive = false, source = ProSource.NONE)
                }
            }
            ProSource.NONE -> ProPassStatus(isActive = false, source = ProSource.NONE)
        }
    }

    fun activateCoinPass(context: Context, durationDays: Int, passId: String): ProPassStatus {
        val existing = readStatus(context)
        val now = System.currentTimeMillis()
        val baseTime = if (existing.isActive && existing.source == ProSource.COIN_PASS && existing.expiryTimeMs > now) {
            existing.expiryTimeMs
        } else {
            now
        }
        val newExpiry = baseTime + durationDays * 86_400_000L
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_SOURCE, ProSource.COIN_PASS.name)
            .putLong(KEY_EXPIRY_MS, newExpiry)
            .putString(KEY_PLAN_ID, passId)
            .apply()
        return ProPassStatus(
            isActive = true,
            source = ProSource.COIN_PASS,
            expiryTimeMs = newExpiry,
            activePlanId = passId
        )
    }

    fun activatePlaySubscription(context: Context, planId: String): ProPassStatus {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_SOURCE, ProSource.PLAY_SUBSCRIPTION.name)
            .putLong(KEY_EXPIRY_MS, 0L)
            .putString(KEY_PLAN_ID, planId)
            .apply()
        return ProPassStatus(
            isActive = true,
            source = ProSource.PLAY_SUBSCRIPTION,
            expiryTimeMs = 0L,
            activePlanId = planId
        )
    }

    fun clearPlaySubscriptionIfNoCoinPass(context: Context): ProPassStatus {
        val current = readStatus(context)
        if (current.source == ProSource.PLAY_SUBSCRIPTION) {
            clear(context)
            return ProPassStatus(isActive = false, source = ProSource.NONE)
        }
        return current
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

/**
 * Official Google Play Billing v7 manager for ExamSaathi Pro subscriptions.
 * Configure matching subscription Product IDs in Google Play Console to enable live checkout.
 */
object PlayBillingManager : PurchasesUpdatedListener {
    private const val TAG = "PlayBillingManager"

    const val PRODUCT_PRO_MONTHLY = "examsaathi_pro_monthly"
    const val PRODUCT_PRO_HALFYEARLY = "examsaathi_pro_halfyearly"
    const val PRODUCT_PRO_YEARLY = "examsaathi_pro_yearly"

    private val defaultPlans = listOf(
        ProSubscriptionPlan(
            productId = PRODUCT_PRO_MONTHLY,
            titleBn = "মাসিক প্রো প্ল্যান",
            titleEn = "Monthly Pro",
            subtitleBn = "প্রতি মাসে রিনিউ • যেকোনো সময় বাতিলযোগ্য",
            subtitleEn = "Renews monthly • Cancel anytime",
            fallbackPriceBn = "₹৪৯ / মাস",
            fallbackPriceEn = "₹49 / month"
        ),
        ProSubscriptionPlan(
            productId = PRODUCT_PRO_HALFYEARLY,
            titleBn = "৬ মাসের এক্সাম পাস",
            titleEn = "6-Month Exam Pass",
            subtitleBn = "বোর্ড পরীক্ষার সম্পূর্ণ প্রস্তুতির জন্য",
            subtitleEn = "Complete board exam season coverage",
            fallbackPriceBn = "₹১৯৯ / ৬ মাস",
            fallbackPriceEn = "₹199 / 6 months",
            badgeBn = "৩২% সাশ্রয়",
            badgeEn = "Save 32%"
        ),
        ProSubscriptionPlan(
            productId = PRODUCT_PRO_YEARLY,
            titleBn = "বার্ষিক প্রো প্ল্যান",
            titleEn = "Annual Pro",
            subtitleBn = "সারা বছরের সব সুবিধা সবচেয়ে কম খরচে",
            subtitleEn = "Best value for full academic year",
            fallbackPriceBn = "₹২৯৯ / বছর",
            fallbackPriceEn = "₹299 / year",
            badgeBn = "সবচেয়ে জনপ্রিয়",
            badgeEn = "Most Popular"
        )
    )

    private var billingClient: BillingClient? = null
    private var appContext: Context? = null
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var onEntitlementChanged: ((Boolean, String?) -> Unit)? = null
    private var onUserFeedback: ((String, Boolean) -> Unit)? = null

    private val _plans = MutableStateFlow(defaultPlans)
    val plans: StateFlow<List<ProSubscriptionPlan>> = _plans.asStateFlow()

    private val _isBillingReady = MutableStateFlow(false)
    val isBillingReady: StateFlow<Boolean> = _isBillingReady.asStateFlow()

    private val _isPurchasing = MutableStateFlow(false)
    val isPurchasing: StateFlow<Boolean> = _isPurchasing.asStateFlow()

    fun initialize(
        context: Context,
        onEntitlement: (isActive: Boolean, productId: String?) -> Unit,
        onFeedback: (message: String, isError: Boolean) -> Unit
    ) {
        appContext = context.applicationContext
        onEntitlementChanged = onEntitlement
        onUserFeedback = onFeedback

        if (billingClient == null) {
            try {
                billingClient = BillingClient.newBuilder(context.applicationContext)
                    .setListener(this)
                    .enablePendingPurchases(
                        com.android.billingclient.api.PendingPurchasesParams.newBuilder()
                            .enableOneTimeProducts()
                            .enablePrepaidPlans()
                            .build()
                    )
                    .build()
            } catch (e: Throwable) {
                Log.w(TAG, "BillingClient init skipped: ${e.message}")
                return
            }
        }
        connectIfNeeded()
    }

    private fun connectIfNeeded() {
        val client = billingClient ?: return
        if (client.isReady) {
            _isBillingReady.value = true
            querySubscriptionProducts()
            queryActiveSubscriptions(silent = true)
            return
        }
        try {
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isBillingReady.value = true
                        querySubscriptionProducts()
                        queryActiveSubscriptions(silent = true)
                    } else {
                        _isBillingReady.value = false
                        Log.w(TAG, "Billing setup unavailable: ${result.debugMessage}")
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _isBillingReady.value = false
                }
            })
        } catch (e: Throwable) {
            _isBillingReady.value = false
            Log.w(TAG, "Billing connection failed: ${e.message}")
        }
    }

    private fun querySubscriptionProducts() {
        val client = billingClient ?: return
        if (!client.isReady) return

        val productList = defaultPlans.map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        client.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                productDetailsMap.clear()
                productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                _plans.value = defaultPlans.map { plan ->
                    val details = productDetailsMap[plan.productId]
                    val offerPrice = details?.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                    plan.copy(
                        formattedPrice = offerPrice,
                        isPlayProductAvailable = details != null
                    )
                }
            }
        }
    }

    fun launchSubscriptionPurchase(activity: Activity, productId: String, isBengali: Boolean) {
        val client = billingClient
        if (client == null || !client.isReady) {
            connectIfNeeded()
            onUserFeedback?.invoke(
                if (isBengali) {
                    "গুগল প্লে স্টোরের সাথে সংযোগ পাওয়া যাচ্ছে না। অনুগ্রহ করে ইন্টারনেট পরীক্ষা করুন অথবা স্টাডি কয়েন দিয়ে প্রো পাস চালু করুন।"
                } else {
                    "Google Play Store is currently unavailable. Please check your connection or unlock a Study Coin Pro Pass."
                },
                true
            )
            return
        }

        val details = productDetailsMap[productId]
        val offerToken = details?.subscriptionOfferDetails?.firstOrNull()?.offerToken
        if (details == null || offerToken.isNullOrBlank()) {
            onUserFeedback?.invoke(
                if (isBengali) {
                    "এই প্ল্যানটি প্লে কনসোলে এখনো সক্রিয় করা হয়নি। এখনই স্টাডি কয়েন দিয়ে প্রো পাস চালু করতে পারেন!"
                } else {
                    "This plan is awaiting Google Play Console activation. You can activate a Study Coin Pro Pass right now!"
                },
                true
            )
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        _isPurchasing.value = true
        val launchResult = client.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _isPurchasing.value = false
            onUserFeedback?.invoke(
                if (isBengali) "পেমেন্ট স্ক্রিন খোলা যায়নি। আবার চেষ্টা করুন।" else "Could not open Play checkout. Please try again.",
                true
            )
        }
    }

    fun queryActiveSubscriptions(silent: Boolean, isBengali: Boolean = true) {
        val client = billingClient
        if (client == null || !client.isReady) {
            if (!silent) {
                onUserFeedback?.invoke(
                    if (isBengali) "গুগল প্লে স্টোরের সাথে সংযোগ নেই।" else "Google Play Store is not connected.",
                    true
                )
            }
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val activePurchase = purchases.firstOrNull {
                    it.purchaseState == Purchase.PurchaseState.PURCHASED
                }
                if (activePurchase != null) {
                    acknowledgeIfNeeded(activePurchase)
                    val planId = activePurchase.products.firstOrNull() ?: PRODUCT_PRO_MONTHLY
                    onEntitlementChanged?.invoke(true, planId)
                    if (!silent) {
                        onUserFeedback?.invoke(
                            if (isBengali) "আপনার প্রো সাবস্ক্রিপশন সফলভাবে পুনরুদ্ধার হয়েছে!" else "Pro subscription restored successfully!",
                            false
                        )
                    }
                } else {
                    onEntitlementChanged?.invoke(false, null)
                    if (!silent) {
                        onUserFeedback?.invoke(
                            if (isBengali) "কোনো সক্রিয় গুগল প্লে সাবস্ক্রিপশন পাওয়া যায়নি।" else "No active Google Play subscription found.",
                            true
                        )
                    }
                }
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        _isPurchasing.value = false
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val purchased = purchases?.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                if (purchased != null) {
                    acknowledgeIfNeeded(purchased)
                    val planId = purchased.products.firstOrNull() ?: PRODUCT_PRO_MONTHLY
                    onEntitlementChanged?.invoke(true, planId)
                    onUserFeedback?.invoke("অভিনন্দন! ExamSaathi Pro সফলভাবে চালু হয়েছে।", false)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                // User cancelled checkout — no error toast needed
            }
            else -> {
                Log.w(TAG, "Purchase failed (${billingResult.responseCode}): ${billingResult.debugMessage}")
                onUserFeedback?.invoke("পেমেন্ট সম্পন্ন হয়নি। অনুগ্রহ করে আবার চেষ্টা করুন।", true)
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient?.acknowledgePurchase(params) { ackResult ->
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    Log.w(TAG, "Acknowledge failed: ${ackResult.debugMessage}")
                }
            }
        }
    }
}
