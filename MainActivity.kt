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
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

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
    }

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
        root.addView(webView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        bannerAdView = AdView(this).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = APEX_BANNER_HOME
            visibility = View.GONE
        }
        val bannerParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            bottomMargin = 160
        }
        root.addView(bannerAdView, bannerParams)
        setContentView(root)

        MobileAds.initialize(this) {
            bannerAdView.loadAd(AdRequest.Builder().build())
            loadInterstitialSwipe()
            loadInterstitialTransition()
            loadRewardedCoins()
            loadRewardedUnlock()
        }
    }

    private fun loadInterstitialSwipe() {
        InterstitialAd.load(this, APEX_INTERSTITIAL_SWIPE, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialSwipeAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { interstitialSwipeAd = null }
            })
    }

    private fun loadInterstitialTransition() {
        InterstitialAd.load(this, APEX_INTERSTITIAL_TRANSITIONS, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialTransitionAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { interstitialTransitionAd = null }
            })
    }

    private fun loadRewardedCoins() {
        RewardedAd.load(this, APEX_REWARDED_COINS, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedCoinsAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { rewardedCoinsAd = null }
            })
    }

    private fun loadRewardedUnlock() {
        RewardedAd.load(this, APEX_REWARDED_UNLOCK, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedUnlockAd = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { rewardedUnlockAd = null }
            })
    }

    private fun showInterstitialInstance(ad: InterstitialAd?, reload: () -> Unit, clear: () -> Unit) {
        runOnUiThread {
            if (ad != null) {
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        clear(); reload()
                        webView.evaluateJavascript("window.onAdMobCompleted && window.onAdMobCompleted()", null)
                    }
                    override fun onAdFailedToShowFullScreenContent(err: AdError) {
                        clear(); reload()
                        webView.evaluateJavascript("window.onAdMobCompleted && window.onAdMobCompleted()", null)
                    }
                }
                ad.show(this@MainActivity)
            } else {
                reload()
                webView.evaluateJavascript("window.onAdMobCompleted && window.onAdMobCompleted()", null)
            }
        }
    }

    private fun showRewardedInstance(ad: RewardedAd?, reload: () -> Unit, clear: () -> Unit) {
        runOnUiThread {
            if (ad != null) {
                var earned = false
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        clear(); reload()
                        val js = if (earned) "window.onAdMobCompleted && window.onAdMobCompleted()" else "window.onAdMobFailed && window.onAdMobFailed()"
                        webView.evaluateJavascript(js, null)
                    }
                    override fun onAdFailedToShowFullScreenContent(err: AdError) {
                        clear(); reload()
                        webView.evaluateJavascript("window.onAdMobFailed && window.onAdMobFailed()", null)
                    }
                }
                ad.show(this@MainActivity) { earned = true }
            } else {
                reload()
                webView.evaluateJavascript("window.onAdMobFailed && window.onAdMobFailed()", null)
            }
        }
    }

    inner class AdMobBridge {
        @JavascriptInterface
        fun setBannerVisible(visible: Boolean) {
            runOnUiThread { bannerAdView.visibility = if (visible) View.VISIBLE else View.GONE }
        }

        @JavascriptInterface
        fun showInterstitialSwipe() = showInterstitialInstance(interstitialSwipeAd, ::loadInterstitialSwipe) { interstitialSwipeAd = null }

        @JavascriptInterface
        fun showInterstitialTransition() = showInterstitialInstance(interstitialTransitionAd, ::loadInterstitialTransition) { interstitialTransitionAd = null }

        @JavascriptInterface
        fun showRewardedCoins() = showRewardedInstance(rewardedCoinsAd, ::loadRewardedCoins) { rewardedCoinsAd = null }

        @JavascriptInterface
        fun showRewardedUnlock() = showRewardedInstance(rewardedUnlockAd, ::loadRewardedUnlock) { rewardedUnlockAd = null }
    }
}
