package com.example.util

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import com.example.BuildConfig
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AdMobManager {
    private const val TAG = "AdMobManager"
    private var isInitialized = false
    private var appContext: Context? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private const val MAX_AD_LOAD_RETRIES_PER_SESSION = 3
    private const val AD_LOAD_RETRY_FIRST_DELAY_MS = 30_000L
    private const val AD_LOAD_RETRY_MAX_DELAY_MS = 300_000L // 5 minutes
    private val adLoadRetryCounts = mutableMapOf<String, Int>()

    @Volatile
    private var isAppInForeground = true

    @Volatile
    private var isChildDirectedUser: Boolean = true

    private val _adsSuppressed = MutableStateFlow(false)
    val adsSuppressed: StateFlow<Boolean> = _adsSuppressed.asStateFlow()

    fun setAdsSuppressed(suppressed: Boolean) {
        _adsSuppressed.value = suppressed
    }

    /** Called from MainActivity's onStart/onStop; retries are skipped while backgrounded. */
    fun setAppInForeground(foreground: Boolean) {
        isAppInForeground = foreground
    }

    fun isChildDirected(): Boolean = isChildDirectedUser

    /**
     * Reads the persisted age band in memory during Application.onCreate without invoking
     * MobileAds SDK initialization or Chromium WebView startup.
     */
    fun prepareAgePolicy(context: Context) {
        appContext = context.applicationContext
        val storedAgeBand = AgeGatePreferences.getAgeBand(context.applicationContext)
        val childDirected = storedAgeBand != UserAgeBand.AGE_13_PLUS
        isChildDirectedUser = childDirected
        if (childDirected) {
            appOpenAd = null
        }
    }

    private fun applySdkRequestConfiguration() {
        try {
            val configBuilder = RequestConfiguration.Builder()
            if (isChildDirectedUser) {
                configBuilder
                    .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            } else {
                configBuilder
                    .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE)
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_T)
            }
            MobileAds.setRequestConfiguration(configBuilder.build())
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to update AdMob RequestConfiguration: ${e.message}")
        }
    }

    /**
     * Applies Google Play Families Policy configuration based on the locally stored age band.
     * - Under 13 (or unset): child-directed treatment TRUE, MAX_AD_CONTENT_RATING_G, NPA=1, App Open ads disabled.
     * - 13+: standard age-appropriate ads, App Open ads enabled.
     */
    fun applyAgePolicy(context: Context, ageBand: UserAgeBand) {
        val childDirected = ageBand != UserAgeBand.AGE_13_PLUS
        isChildDirectedUser = childDirected
        appContext = context.applicationContext
        if (childDirected) {
            appOpenAd = null
        }
        if (isInitialized) {
            applySdkRequestConfiguration()
        }
    }

    /**
     * Builds an AdRequest that enforces non-personalized ads (npa=1) for under-13 users.
     */
    fun buildAdRequest(): AdRequest {
        val builder = AdRequest.Builder()
        if (isChildDirectedUser) {
            val extras = Bundle().apply {
                putString("npa", "1")
            }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    private fun scheduleAdLoadRetry(unit: String, load: () -> Unit) {
        if (!isAppInForeground) {
            Log.d(TAG, "$unit ad: skipping retry while the app is in the background")
            return
        }
        val attempt = (adLoadRetryCounts[unit] ?: 0) + 1
        if (attempt > MAX_AD_LOAD_RETRIES_PER_SESSION) {
            Log.w(TAG, "$unit ad: not retrying; already retried $MAX_AD_LOAD_RETRIES_PER_SESSION times this session")
            return
        }
        adLoadRetryCounts[unit] = attempt
        val delayMs = minOf(AD_LOAD_RETRY_FIRST_DELAY_MS * (1L shl (attempt - 1)), AD_LOAD_RETRY_MAX_DELAY_MS)
        Log.w(TAG, "$unit ad: retry $attempt/$MAX_AD_LOAD_RETRIES_PER_SESSION in ${delayMs / 1000}s")
        scope.launch {
            delay(delayMs)
            if (isAppInForeground) load()
        }
    }

    // Official Google AdMob Test Unit IDs (used automatically in debug builds)
    private const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    private const val TEST_APP_OPEN_AD_UNIT = "ca-app-pub-3940256099942544/9257390701"
    private const val TEST_NATIVE_ADVANCED_AD_UNIT = "ca-app-pub-3940256099942544/2247696110"
    private const val TEST_BANNER_AD_UNIT = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_UNIT = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED_AD_UNIT = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_REWARDED_INTERSTITIAL_AD_UNIT = "ca-app-pub-3940256099942544/5354046379"

    // Production AdMob Unit IDs (used automatically in release builds)
    const val PROD_APP_ID = "ca-app-pub-2002844631471576~1374859376"
    const val PROD_APP_OPEN_AD_UNIT = "ca-app-pub-2002844631471576/1983399534"
    const val PROD_NATIVE_ADVANCED_AD_UNIT = "ca-app-pub-2002844631471576/4101376542"
    const val PROD_BANNER_AD_UNIT = "ca-app-pub-2002844631471576/6671531976"
    const val PROD_INTERSTITIAL_AD_UNIT = "ca-app-pub-2002844631471576/3781530868"
    const val PROD_REWARDED_AD_UNIT = "ca-app-pub-2002844631471576/5760780803"
    const val PROD_REWARDED_INTERSTITIAL_AD_UNIT = "ca-app-pub-2002844631471576/1733041538"

    // Active Unit IDs resolved cleanly by build type
    val APP_ID: String get() = if (BuildConfig.DEBUG) TEST_APP_ID else PROD_APP_ID
    val APP_OPEN_AD_UNIT: String get() = if (BuildConfig.DEBUG) TEST_APP_OPEN_AD_UNIT else PROD_APP_OPEN_AD_UNIT
    val NATIVE_ADVANCED_AD_UNIT: String get() = if (BuildConfig.DEBUG) TEST_NATIVE_ADVANCED_AD_UNIT else PROD_NATIVE_ADVANCED_AD_UNIT
    val BANNER_AD_UNIT: String get() = if (BuildConfig.DEBUG) TEST_BANNER_AD_UNIT else PROD_BANNER_AD_UNIT
    val INTERSTITIAL_AD_UNIT: String get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_AD_UNIT else PROD_INTERSTITIAL_AD_UNIT
    val REWARDED_AD_UNIT: String get() = if (BuildConfig.DEBUG) TEST_REWARDED_AD_UNIT else PROD_REWARDED_AD_UNIT
    val REWARDED_INTERSTITIAL_AD_UNIT: String get() = if (BuildConfig.DEBUG) TEST_REWARDED_INTERSTITIAL_AD_UNIT else PROD_REWARDED_INTERSTITIAL_AD_UNIT

    private const val MIN_INTERSTITIAL_INTERVAL_MS = 180_000L // 3-minute Play-safe frequency cap
    private var lastInterstitialShownAt: Long = 0L

    private var appOpenAd: AppOpenAd? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null

    private var isLoadingAppOpen = false
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var isLoadingRewardedInterstitial = false

    @Volatile
    private var isInitializing = false

    fun initialize(context: Context) {
        val isUnitTest = try {
            Class.forName("org.robolectric.Robolectric") != null
        } catch (_: Throwable) {
            false
        }
        if (isUnitTest) {
            Log.i(TAG, "Unit test environment detected (Robolectric). Skipping AdMob background initialization.")
            return
        }
        val appCtx = context.applicationContext
        appContext = appCtx
        val storedAgeBand = AgeGatePreferences.getAgeBand(appCtx)
        isChildDirectedUser = storedAgeBand != UserAgeBand.AGE_13_PLUS
        if (_adsSuppressed.value || !AgeGatePreferences.hasSelectedAgeBand(appCtx)) {
            return
        }
        if (!isInitialized && !isInitializing) {
            isInitializing = true
            try {
                applySdkRequestConfiguration()
                MobileAds.initialize(appCtx) { initializationStatus ->
                    isInitialized = true
                    isInitializing = false
                    Log.d(TAG, "AdMob SDK Initialized (childDirected=$isChildDirectedUser): $initializationStatus")
                    if (!_adsSuppressed.value) {
                        loadInterstitialAd(appCtx)
                        loadRewardedAd(appCtx)
                        loadRewardedInterstitialAd(appCtx)
                        if (!isChildDirectedUser) {
                            loadAppOpenAd(appCtx)
                        }
                    }
                }
            } catch (e: Throwable) {
                isInitializing = false
                Log.e(TAG, "Failed to initialize AdMob SDK: ${e.message}")
            }
        }
    }

    // --- App Open Ad (Disabled for users under 13 / child-directed mode) ---
    fun loadAppOpenAd(context: Context? = null) {
        if (isChildDirectedUser || _adsSuppressed.value) {
            appOpenAd = null
            return
        }
        val ctx = context?.applicationContext ?: appContext ?: return
        if (appContext == null) appContext = ctx
        if (!AgeGatePreferences.hasSelectedAgeBand(ctx)) return
        if (!isInitialized) {
            initialize(ctx)
            return
        }
        if (appOpenAd != null || isLoadingAppOpen) return
        isLoadingAppOpen = true
        try {
            val adRequest = buildAdRequest()
            AppOpenAd.load(
                ctx,
                APP_OPEN_AD_UNIT,
                adRequest,
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        if (isChildDirectedUser) {
                            appOpenAd = null
                        } else {
                            appOpenAd = ad
                        }
                        isLoadingAppOpen = false
                        Log.d(TAG, "App Open Ad Loaded")
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        appOpenAd = null
                        isLoadingAppOpen = false
                        Log.w(TAG, "App Open Ad Failed to load: ${loadAdError.message}")
                        if (!isChildDirectedUser) {
                            scheduleAdLoadRetry("appOpenAd") { if (appOpenAd == null) loadAppOpenAd() }
                        }
                    }
                }
            )
        } catch (e: Throwable) {
            isLoadingAppOpen = false
        }
    }

    fun hasAppOpenAd(): Boolean = !isChildDirectedUser && appOpenAd != null

    fun showAppOpenAd(activity: Activity, onAdDismissed: () -> Unit = {}): Boolean {
        if (isChildDirectedUser || _adsSuppressed.value) {
            onAdDismissed()
            return false
        }
        val ad = appOpenAd
        if (ad != null) {
            appOpenAd = null
            scope.launch {
                delay(2000L)
                loadAppOpenAd()
            }
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    loadAppOpenAd()
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.e(TAG, "App Open Ad Failed to show: ${adError.message}")
                    loadAppOpenAd()
                    onAdDismissed()
                }
            }
            ad.show(activity)
            return true
        } else {
            loadAppOpenAd(activity)
            onAdDismissed()
            return false
        }
    }

    // --- Interstitial Ad ---
    fun loadInterstitialAd(context: Context? = null) {
        if (_adsSuppressed.value) return
        val ctx = context?.applicationContext ?: appContext ?: return
        if (appContext == null) appContext = ctx
        if (!AgeGatePreferences.hasSelectedAgeBand(ctx)) return
        if (!isInitialized) {
            initialize(ctx)
            return
        }
        if (interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        try {
            val adRequest = buildAdRequest()
            InterstitialAd.load(
                ctx,
                INTERSTITIAL_AD_UNIT,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                        Log.d(TAG, "Interstitial Ad Loaded successfully")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                        Log.w(TAG, "Interstitial Ad Failed: ${error.message} (code: ${error.code})")
                        scheduleAdLoadRetry("interstitialAd") { if (interstitialAd == null) loadInterstitialAd() }
                    }
                }
            )
        } catch (e: Throwable) {
            isLoadingInterstitial = false
            interstitialAd = null
        }
    }

    fun hasInterstitialAd(): Boolean = interstitialAd != null

    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit = {}): Boolean {
        if (_adsSuppressed.value) {
            onAdDismissed()
            return false
        }
        val now = System.currentTimeMillis()
        if (now - lastInterstitialShownAt < MIN_INTERSTITIAL_INTERVAL_MS) {
            onAdDismissed()
            return false
        }
        val ad = interstitialAd
        if (ad != null) {
            interstitialAd = null // Consumed immediately to prevent duplicate display
            lastInterstitialShownAt = now
            scope.launch {
                delay(1000L)
                loadInterstitialAd()
            }
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    loadInterstitialAd()
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Interstitial Ad Failed to show: ${error.message}")
                    loadInterstitialAd()
                    onAdDismissed()
                }
            }
            ad.show(activity)
            return true
        } else {
            loadInterstitialAd(activity)
            onAdDismissed()
            return false
        }
    }

    // --- Rewarded Ad ---
    fun loadRewardedAd(context: Context? = null) {
        val ctx = context?.applicationContext ?: appContext ?: return
        if (appContext == null) appContext = ctx
        if (!AgeGatePreferences.hasSelectedAgeBand(ctx)) return
        if (!isInitialized) {
            initialize(ctx)
            return
        }
        if (rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        try {
            val adRequest = buildAdRequest()
            RewardedAd.load(
                ctx,
                REWARDED_AD_UNIT,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoadingRewarded = false
                        Log.d(TAG, "Rewarded Ad Loaded successfully")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        isLoadingRewarded = false
                        Log.w(TAG, "Rewarded Ad Failed: ${error.message} (code: ${error.code})")
                        scheduleAdLoadRetry("rewardedAd") { if (rewardedAd == null) loadRewardedAd() }
                    }
                }
            )
        } catch (e: Throwable) {
            isLoadingRewarded = false
            rewardedAd = null
        }
    }

    fun hasRewardedAd(): Boolean = rewardedAd != null

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onAdDismissed: () -> Unit
    ): Boolean {
        val ad = rewardedAd
        if (ad != null) {
            rewardedAd = null // Consumed immediately
            scope.launch {
                delay(1000L)
                loadRewardedAd()
            }
            var rewardGranted = false
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    loadRewardedAd()
                    if (!rewardGranted) {
                        onAdDismissed()
                    }
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Rewarded Ad Failed to show: ${error.message}")
                    loadRewardedAd()
                    onAdDismissed()
                }
            }
            ad.show(activity) { rewardItem ->
                rewardGranted = true
                onRewardEarned(rewardItem.amount, rewardItem.type)
                onAdDismissed()
            }
            return true
        } else {
            loadRewardedAd(activity)
            return false
        }
    }

    // --- Rewarded Interstitial Ad ---
    fun loadRewardedInterstitialAd(context: Context? = null) {
        val ctx = context?.applicationContext ?: appContext ?: return
        if (appContext == null) appContext = ctx
        if (!AgeGatePreferences.hasSelectedAgeBand(ctx)) return
        if (!isInitialized) {
            initialize(ctx)
            return
        }
        if (rewardedInterstitialAd != null || isLoadingRewardedInterstitial) return
        isLoadingRewardedInterstitial = true
        try {
            val adRequest = buildAdRequest()
            RewardedInterstitialAd.load(
                ctx,
                REWARDED_INTERSTITIAL_AD_UNIT,
                adRequest,
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        rewardedInterstitialAd = ad
                        isLoadingRewardedInterstitial = false
                        Log.d(TAG, "Rewarded Interstitial Ad Loaded successfully")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedInterstitialAd = null
                        isLoadingRewardedInterstitial = false
                        Log.w(TAG, "Rewarded Interstitial Ad Failed: ${error.message} (code: ${error.code})")
                        scheduleAdLoadRetry("rewardedInterstitialAd") { if (rewardedInterstitialAd == null) loadRewardedInterstitialAd() }
                    }
                }
            )
        } catch (e: Throwable) {
            isLoadingRewardedInterstitial = false
            rewardedInterstitialAd = null
        }
    }

    fun hasRewardedInterstitialAd(): Boolean = rewardedInterstitialAd != null

    fun showRewardedInterstitialAd(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onAdDismissed: () -> Unit
    ): Boolean {
        val ad = rewardedInterstitialAd
        if (ad != null) {
            rewardedInterstitialAd = null // Consumed immediately
            scope.launch {
                delay(1000L)
                loadRewardedInterstitialAd()
            }
            var rewardGranted = false
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    loadRewardedInterstitialAd()
                    if (!rewardGranted) {
                        onAdDismissed()
                    }
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Rewarded Interstitial Ad Failed to show: ${error.message}")
                    loadRewardedInterstitialAd()
                    onAdDismissed()
                }
            }
            ad.show(activity) { rewardItem ->
                rewardGranted = true
                onRewardEarned(rewardItem.amount, rewardItem.type)
                onAdDismissed()
            }
            return true
        } else {
            loadRewardedInterstitialAd(activity)
            return false
        }
    }

    /**
     * Tries to show any available rewarded ad format (Rewarded Interstitial first, then Rewarded Ad).
     * If neither is ready, triggers background preloading for both and returns false.
     */
    fun showAnyRewardedAd(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onAdDismissed: () -> Unit
    ): Boolean {
        if (hasRewardedInterstitialAd()) {
            return showRewardedInterstitialAd(activity, onRewardEarned, onAdDismissed)
        }
        if (hasRewardedAd()) {
            return showRewardedAd(activity, onRewardEarned, onAdDismissed)
        }
        loadRewardedAd(activity)
        loadRewardedInterstitialAd(activity)
        return false
    }
}
