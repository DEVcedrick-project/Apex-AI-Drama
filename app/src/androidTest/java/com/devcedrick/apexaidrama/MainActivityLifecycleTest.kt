package com.devcedrick.apexaidrama

import android.webkit.WebView
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityLifecycleTest {
    @Test
    fun webViewLoadsAndExecutesJavaScriptAfterPauseResumeAndRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            assertWebViewReady(scenario)

            scenario.moveToState(Lifecycle.State.STARTED)
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertWebViewReady(scenario)

            scenario.recreate()
            assertWebViewReady(scenario)
        }
    }

    private fun assertWebViewReady(scenario: ActivityScenario<MainActivity>) {
        val latch = CountDownLatch(1)
        var result: String? = null

        scenario.onActivity { activity ->
            val root = activity.findViewById<FrameLayout>(android.R.id.content)
            val webView = findWebView(root)
            assertNotNull("Activity must contain a WebView", webView)
            assertTrue(
                "WebView must load the packaged local app asset",
                webView!!.url?.startsWith("file:///android_asset/index.html") == true
            )
            webView.evaluateJavascript(
                "JSON.stringify({ready:document.readyState,shell:!!document.getElementById('app-shell')})"
            ) {
                result = it
                latch.countDown()
            }
        }

        assertTrue("WebView JavaScript callback timed out", latch.await(15, TimeUnit.SECONDS))
        assertNotNull("WebView JavaScript returned no result", result)
        assertTrue("App shell must exist and DOM must be ready: $result",
            result!!.contains("\"shell\":true") &&
                (result!!.contains("\"ready\":\"interactive\"") ||
                 result!!.contains("\"ready\":\"complete\"")))
    }

    private fun findWebView(view: android.view.View): WebView? {
        if (view is WebView) return view
        if (view is android.view.ViewGroup) {
            for (index in 0 until view.childCount) {
                findWebView(view.getChildAt(index))?.let { return it }
            }
        }
        return null
    }
}
