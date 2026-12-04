package com.devcedrick.apexaidrama

import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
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
    fun localWebAppLoadsAndSurvivesActivityRecreation() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            assertWebAppReady(scenario)
            scenario.recreate()
            assertWebAppReady(scenario)
        } finally {
            scenario.close()
        }
    }

    private fun assertWebAppReady(scenario: ActivityScenario<MainActivity>) {
        val completed = CountDownLatch(1)
        var jsResult: String? = null
        var localUrl: String? = null

        scenario.onActivity { activity ->
            val webView = findWebView(activity.window.decorView)
            assertTrue("MainActivity must contain a WebView", webView != null)
            localUrl = webView?.url
            webView?.evaluateJavascript(
                "JSON.stringify({title:document.title,ready:document.readyState,stage:!!document.getElementById('stage-img'),buttons:document.querySelectorAll('button').length})"
            ) { value ->
                jsResult = value
                completed.countDown()
            }
        }

        assertTrue("WebView JavaScript did not respond within 30 seconds",
            completed.await(30, TimeUnit.SECONDS))
        assertTrue("WebView must load the bundled local asset: $localUrl",
            localUrl?.startsWith("file:///android_asset/index.html") == true)
        assertTrue("Expected Apex document title and player shell, got: $jsResult",
            jsResult?.contains("Apex AI Drama") == true &&
                jsResult?.contains("\\\"stage\\\":true") == true)
        assertTrue("Expected interactive controls in the rendered page, got: $jsResult",
            jsResult?.contains("\\\"buttons\\\":") == true)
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
