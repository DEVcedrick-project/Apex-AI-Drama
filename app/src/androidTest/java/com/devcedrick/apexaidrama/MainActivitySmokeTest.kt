package com.devcedrick.apexaidrama

import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {

    @Test
    fun webViewLoadsNavigatesAndSurvivesLifecycleChanges() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            assertWebAppReadyAndNavigable(scenario)
            scenario.moveToState(Lifecycle.State.STARTED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertWebAppReadyAndNavigable(scenario)
            scenario.recreate()
            assertWebAppReadyAndNavigable(scenario)
        } finally {
            scenario.close()
        }
    }

    private fun assertWebAppReadyAndNavigable(scenario: ActivityScenario<MainActivity>) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30)
        var result: String? = null
        var localUrl: String? = null

        while (System.nanoTime() < deadline) {
            val callback = CountDownLatch(1)
            scenario.onActivity { activity ->
                val webView = findWebView(activity.window.decorView)
                assertTrue("MainActivity must contain a WebView", webView != null)
                localUrl = webView?.url
                webView?.evaluateJavascript(
                    """(function() {
                        if (document.readyState !== 'complete') return 'LOADING';
                        const discover = document.querySelector('[data-tab="discover"]');
                        const feed = document.querySelector('[data-tab="feed"]');
                        if (!discover || !feed) return 'NAV_CONTROLS_MISSING';
                        discover.click();
                        const discoverVisible = !document.getElementById('tab-discover').classList.contains('hidden');
                        feed.click();
                        const feedVisible = !document.getElementById('tab-feed').classList.contains('hidden');
                        return JSON.stringify({
                            title: document.title,
                            stage: !!document.getElementById('stage-img'),
                            buttons: document.querySelectorAll('button').length,
                            discoverVisible: discoverVisible,
                            feedVisible: feedVisible
                        });
                    })()""".trimIndent()
                ) { value ->
                    result = value
                    callback.countDown()
                } ?: callback.countDown()
            }
            callback.await(2, TimeUnit.SECONDS)
            if (result?.contains("Apex AI Drama") == true &&
                result?.contains("discoverVisible") == true &&
                result?.contains("feedVisible") == true) break
            Thread.sleep(250)
        }

        assertTrue("WebView must load the bundled local asset: $localUrl",
            localUrl?.startsWith("file:///android_asset/index.html") == true)
        assertTrue("WebView did not render and navigate the app tabs: $result",
            result?.contains("Apex AI Drama") == true &&
                result?.contains("stage") == true &&
                result?.contains("discoverVisible") == true &&
                result?.contains("feedVisible") == true)
    }

    private fun findWebView(view: View): WebView? {
        if (view is WebView) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findWebView(view.getChildAt(index))?.let { return it }
            }
        }
        return null
    }
}
