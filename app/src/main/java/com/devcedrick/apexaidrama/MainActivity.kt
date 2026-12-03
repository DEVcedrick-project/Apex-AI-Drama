package com.devcedrick.apexaidrama

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var bannerAdView: AdView
    private var interstitialSwipeAd: InterstitialAd? = null
    private var interstitialTransitionAd: InterstitialAd? = null
    private var rewardedCoinsAd: RewardedAd? = null
    private var rewardedUnlockAd: RewardedAd? = null

    companion object {
        const val APEX_BANNER_HOME = "ca-app-pub-4497851143738030/3905626309"
        const val APEX_INTERSTITIAL_SWIPE = "ca-app-pub-4497851143738030/2975688016"
        const val APEX_INTERSTITIAL_TRANSITIONS = "ca-app-pub-4497851143738030/5773241745"
        const val APEX_REWARDED_COINS = "ca-app-pub-4497851143738030/5003085552"
        const val APEX_REWARDED_UNLOCK = "ca-app-pub-4497851143738030/1662606344"

        // Official Google sample ad units are used in debug builds.
        const val TEST_BANNER = "ca-app-pub-3940256099942544/9214589741"
        const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
        const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"
    }

    private val bannerUnitId get() = if (BuildConfig.DEBUG) TEST_BANNER else APEX_BANNER_HOME
    private val swipeUnitId get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL else APEX_INTERSTITIAL_SWIPE
    private val transitionUnitId get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL else APEX_INTERSTITIAL_TRANSITIONS
    private val coinsUnitId get() = if (BuildConfig.DEBUG) TEST_REWARDED else APEX_REWARDED_COINS
    private val unlockUnitId get() = if (BuildConfig.DEBUG) TEST_REWARDED else APEX_REWARDED_UNLOCK

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this)
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            addJavascriptInterface(AdMobBridge(), "AndroidAdMob")
            loadUrl("file:///android_asset/index.html")
        }
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        bannerAdView = AdView(this).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = bannerUnitId
            visibility = View.GONE
        }
        root.addView(bannerAdView, FrameLayout.LayoutParams(-2, -2).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            bottomMargin = 160
        })
        setContentView(root)
        MobileAds.initialize(this) {
            runOnUiThread {
                bannerAdView.loadAd(AdRequest.Builder().build())
                loadInterstitialSwipe()
                loadInterstitialTransition()
                loadRewardedCoins()
                loadRewardedUnlock()
            }
        }
    }

    private fun loadInterstitialSwipe() {
        InterstitialAd.load(this, swipeUnitId, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialSwipeAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { interstitialSwipeAd = null }
            })
    }
    private fun loadInterstitialTransition() {
        InterstitialAd.load(this, transitionUnitId, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialTransitionAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { interstitialTransitionAd = null }
            })
    }
    private fun loadRewardedCoins() {
        RewardedAd.load(this, coinsUnitId, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedCoinsAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { rewardedCoinsAd = null }
            })
    }
    private fun loadRewardedUnlock() {
        RewardedAd.load(this, unlockUnitId, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedUnlockAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { rewardedUnlockAd = null }
            })
    }
    private fun showInterstitial(ad: InterstitialAd?, reload: () -> Unit, clear: () -> Unit) {
        runOnUiThread {
            if (ad == null) { reload(); webView.evaluateJavascript("window.onAdMobCompleted && window.onAdMobCompleted()", null); return@runOnUiThread }
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    clear(); reload()
                    webView.evaluateJavascript("window.onAdMobCompleted && window.onAdMobCompleted()", null)
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    clear(); reload()
                    webView.evaluateJavascript("window.onAdMobFailed && window.onAdMobFailed()", null)
                }
            }
            ad.show(this)
        }
    }
    private fun showRewarded(ad: RewardedAd?, reload: () -> Unit, clear: () -> Unit) {
        runOnUiThread {
            if (ad == null) { reload(); webView.evaluateJavascript("window.onAdMobFailed && window.onAdMobFailed()", null); return@runOnUiThread }
            var earned = false
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    clear(); reload()
                    val callback = if (earned) "onAdMobCompleted" else "onAdMobFailed"
                    webView.evaluateJavascript("window.$callback && window.$callback()", null)
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    clear(); reload()
                    webView.evaluateJavascript("window.onAdMobFailed && window.onAdMobFailed()", null)
                }
            }
            ad.show(this) { earned = true }
        }
    }
    inner class AdMobBridge {
        @JavascriptInterface fun setBannerVisible(visible: Boolean) {
            runOnUiThread { bannerAdView.visibility = if (visible) View.VISIBLE else View.GONE }
        }
        @JavascriptInterface fun showInterstitialSwipe() =
            showInterstitial(interstitialSwipeAd, ::loadInterstitialSwipe) { interstitialSwipeAd = null }
        @JavascriptInterface fun showInterstitialTransition() =
            showInterstitial(interstitialTransitionAd, ::loadInterstitialTransition) { interstitialTransitionAd = null }
        @JavascriptInterface fun showRewardedCoins() =
            showRewarded(rewardedCoinsAd, ::loadRewardedCoins) { rewardedCoinsAd = null }
        @JavascriptInterface fun showRewardedUnlock() =
            showRewarded(rewardedUnlockAd, ::loadRewardedUnlock) { rewardedUnlockAd = null }
    }
}
