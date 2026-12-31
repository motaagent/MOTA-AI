package com.motaagent.mota

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Turns text into the numbers the Shobdo voice reads. It runs Shobdo's own JavaScript
 * (assets/shobdo/frontend.js) in a hidden WebView, so the pronunciation is exactly the
 * original one. Call from a background thread only.
 */
class ShobdoText(private val context: Context) {
    class Part(val ids: LongArray, val weights: LongArray)

    private val main = Handler(Looper.getMainLooper())
    private var web: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    private fun start(): WebView {
        web?.let { return it }
        val script = context.assets.open("shobdo/frontend.js").bufferedReader().use { it.readText() }
        val ready = CountDownLatch(1)
        var view: WebView? = null
        var problem: Throwable? = null
        main.post {
            runCatching {
                view = WebView(context.applicationContext).apply {
                    settings.javaScriptEnabled = true
                    settings.blockNetworkLoads = true
                    // Without this the hidden page is slowed down while another app is in front.
                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(page: WebView?, url: String?) = ready.countDown()
                    }
                    loadDataWithBaseURL(null, "<meta charset=\"utf-8\"><script>$script</script>", "text/html", "utf-8", null)
                }
            }.onFailure {
                problem = it
                ready.countDown()
            }
        }
        check(ready.await(20, TimeUnit.SECONDS)) { "WebView did not start" }
        problem?.let { throw it }
        return view!!.also { web = it }
    }

    fun parts(text: String): List<Part> {
        val view = start()
        val done = CountDownLatch(1)
        var answer = "null"
        main.post {
            view.evaluateJavascript("JSON.stringify(motaTokens(${JSONObject.quote(text)}))") {
                answer = it
                done.countDown()
            }
        }
        check(done.await(20, TimeUnit.SECONDS)) { "pronunciation timed out" }
        val json = JSONTokener(answer).nextValue() as? String ?: error("pronunciation failed")
        val array = JSONArray(json)
        fun longs(values: JSONArray) = LongArray(values.length()) { values.getLong(it) }
        return (0 until array.length()).map {
            val part = array.getJSONObject(it)
            Part(longs(part.getJSONArray("ids")), longs(part.getJSONArray("weights")))
        }
    }

    fun close() {
        val view = web ?: return
        web = null
        main.post { view.destroy() }
    }
}
