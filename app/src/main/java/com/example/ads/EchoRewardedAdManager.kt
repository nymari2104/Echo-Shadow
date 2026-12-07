package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

enum class RewardedAdUiState {
    LOADING,
    READY,
    SHOWING,
    UNAVAILABLE
}

/**
 * Manages Google Mobile Ads SDK (AdMob) initialization (gated behind UMP consent),
 * 13+ General Audience content rating, emulator test-device setup, background preloading,
 * and fullscreen RewardedAd playback for earning extra Echo Shadow hints.
 */
class EchoRewardedAdManager(
    context: Context,
    private val adUnitId: String = BuildConfig.ADMOB_REWARDED_AD_UNIT_ID
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isSdkInitialized = AtomicBoolean(false)
    private val isLoading = AtomicBoolean(false)

    @Volatile
    private var rewardedAd: RewardedAd? = null

    private val _state = MutableStateFlow(RewardedAdUiState.LOADING)
    val state: StateFlow<RewardedAdUiState> = _state.asStateFlow()

    private val _lastErrorDetail = MutableStateFlow<String?>(null)
    val lastErrorDetail: StateFlow<String?> = _lastErrorDetail.asStateFlow()

    /**
     * Initializes Google Mobile Ads SDK once after UMP consent authorizes ad requests,
     * then preloads the first RewardedAd. Safe to invoke multiple times (idempotent).
     */
    fun initializeIfAllowed(canRequestAds: Boolean) {
        if (!canRequestAds) {
            if (!isSdkInitialized.get()) {
                _lastErrorDetail.value = "Consent pending or declined"
                _state.value = RewardedAdUiState.UNAVAILABLE
            }
            return
        }
        if (!isSdkInitialized.compareAndSet(false, true)) {
            ensureLoaded()
            return
        }

        _state.value = RewardedAdUiState.LOADING
        _lastErrorDetail.value = null
        initScope.launch {
            runCatching {
                val configBuilder = RequestConfiguration.Builder()
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_T)
                if (BuildConfig.DEBUG) {
                    configBuilder.setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                }
                MobileAds.setRequestConfiguration(configBuilder.build())
                MobileAds.initialize(appContext) {
                    preloadAd(force = true)
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds initialization failed: ${err.message}")
                isSdkInitialized.set(false)
                _lastErrorDetail.value = "Init failed: ${err.message ?: "Play Services unavailable"}"
                _state.value = RewardedAdUiState.UNAVAILABLE
            }
        }
    }

    fun ensureLoaded(loadContext: Context? = null) {
        if (rewardedAd != null) {
            _state.value = RewardedAdUiState.READY
            return
        }
        if (!isSdkInitialized.get()) {
            _state.value = RewardedAdUiState.UNAVAILABLE
            return
        }
        if (_state.value != RewardedAdUiState.SHOWING) {
            preloadAd(force = false, loadContext = loadContext)
        }
    }

    fun preloadAd(force: Boolean = false, loadContext: Context? = null) {
        if (!isSdkInitialized.get()) {
            _state.value = RewardedAdUiState.UNAVAILABLE
            return
        }
        if (rewardedAd != null && !force) {
            _state.value = RewardedAdUiState.READY
            return
        }
        if (!isLoading.compareAndSet(false, true)) return

        _state.value = RewardedAdUiState.LOADING
        _lastErrorDetail.value = null
        val effectiveContext = loadContext ?: appContext

        mainHandler.post {
            runCatching {
                val request = AdRequest.Builder().build()
                RewardedAd.load(
                    effectiveContext,
                    adUnitId,
                    request,
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedAd) {
                            rewardedAd = ad
                            isLoading.set(false)
                            _lastErrorDetail.value = null
                            _state.value = RewardedAdUiState.READY
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            val detail = "AdMob #${loadAdError.code}: ${loadAdError.message}"
                            Log.d(TAG, "Rewarded ad failed to load: $detail")
                            rewardedAd = null
                            isLoading.set(false)
                            _lastErrorDetail.value = detail
                            _state.value = RewardedAdUiState.UNAVAILABLE
                        }
                    }
                )
            }.onFailure { err ->
                Log.w(TAG, "RewardedAd.load threw exception: ${err.message}")
                rewardedAd = null
                isLoading.set(false)
                _lastErrorDetail.value = err.message ?: "Ad SDK error"
                _state.value = RewardedAdUiState.UNAVAILABLE
            }
        }
    }

    /**
     * Shows the preloaded Google AdMob RewardedAd on [activity].
     * Always nullifies the single-use ad instance on close/failure and preloads the next one.
     */
    fun showAd(
        activity: Activity,
        onAdOpened: () -> Unit,
        onRewardEarned: () -> Unit,
        onAdClosed: (earnedReward: Boolean) -> Unit,
        onAdUnavailable: () -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            preloadAd(force = true, loadContext = activity)
            onAdUnavailable()
            return
        }

        mainHandler.post {
            var earnedReward = false
            _state.value = RewardedAdUiState.SHOWING

            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    onAdOpened()
                }

                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    _state.value = RewardedAdUiState.LOADING
                    onAdClosed(earnedReward)
                    preloadAd(force = true)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Rewarded ad failed to show: ${adError.message}")
                    rewardedAd = null
                    _lastErrorDetail.value = "Show #${adError.code}: ${adError.message}"
                    _state.value = RewardedAdUiState.UNAVAILABLE
                    onAdClosed(false)
                    preloadAd(force = true)
                }
            }

            ad.show(activity) {
                earnedReward = true
                onRewardEarned()
            }
        }
    }

    companion object {
        private const val TAG = "EchoRewardedAdManager"
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
