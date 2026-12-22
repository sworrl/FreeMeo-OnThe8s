package com.weatherstartv

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var clockView: ClockOverlayView
    private val voiceStitcher = VoiceStitcher()
    private var photoCacheWorker: PhotoCacheWorker? = null
    private var frameoPhotoMigrator: FrameoPhotoMigrator? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var showingControl = false
    private var longPressDown = false
    @Volatile private var pollingActive = true
    @Volatile private var lastMode = "photos"
    @Volatile private var lastVoiceGen = 0L
    @Volatile private var currentVoiceAssetsDir: File? = null

    private inner class AndroidVoiceBridge {
        @JavascriptInterface
        fun isNative(): Boolean = true
    }

    private inner class AndroidClockBridge {
        @JavascriptInterface
        fun setMode(mode: String) {
            val normalized = mode.lowercase()
            lastMode = normalized
            mainHandler.post {
                syncClockVisibility()
            }
        }

        @JavascriptInterface
        fun setOverlap(frac: Float) {
            if (::clockView.isInitialized) {
                clockView.setTargetOverlap(frac)
            }
        }
    }

    private fun syncClockVisibility() {
        if (!::clockView.isInitialized) return
        val shouldShow = !showingControl && lastMode == "photos"
        clockView.visibility = if (shouldShow) View.VISIBLE else View.GONE
    }

    private val redrawPump = object : Runnable {
        override fun run() {
            if (::webView.isInitialized && webView.visibility == View.VISIBLE && webView.isAttachedToWindow) {
                webView.postInvalidateOnAnimation()
            }
            mainHandler.postDelayed(this, 33L)
        }
    }

    private val openControlRunnable = Runnable {
        if (longPressDown) {
            showingControl = !showingControl
            syncClockVisibility()
            val url = if (showingControl) {
                "http://127.0.0.1:8088/control"
            } else {
                "http://127.0.0.1:8089/?nativeClock=1"
            }
            webView.loadUrl(url)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyImmersiveMode()

        val root = FrameLayout(this)
        root.setBackgroundColor(0xFF000000.toInt())

        webView = WebView(this)
        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        clockView = ClockOverlayView(this)
        clockView.visibility = View.GONE
        val clockLp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END,
        )
        root.addView(clockView, clockLp)

        setContentView(root)
        webView.setBackgroundColor(0xFF000000.toInt())
        webView.setLayerType(View.LAYER_TYPE_NONE, null)
        webView.addJavascriptInterface(AndroidClockBridge(), "AndroidClock")
        webView.addJavascriptInterface(AndroidVoiceBridge(), "AndroidVoice")
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        mainHandler.post(redrawPump)

        val ws = webView.settings
        ws.javaScriptEnabled = true
        ws.domStorageEnabled = true
        ws.mediaPlaybackRequiresUserGesture = false
        ws.loadWithOverviewMode = true
        ws.useWideViewPort = true
        ws.allowFileAccess = true
        ws.allowContentAccess = true
        ws.cacheMode = WebSettings.LOAD_DEFAULT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ws.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        webView.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    longPressDown = true
                    mainHandler.postDelayed(openControlRunnable, 1500L)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    longPressDown = false
                    mainHandler.removeCallbacks(openControlRunnable)
                }
            }
            false
        }

        Thread {
            val uiVersionCode = 975
            val voiceVersionCode = 961
            val assetsDir = AssetExtractor.ensureUiAssetsExtracted(this, uiVersionCode)
            currentVoiceAssetsDir = File(assetsDir, "voice")
            clockView.setAssetsDir(assetsDir)
            val dataDir = File(filesDir, "rust_data").apply { mkdirs() }
            migrateLegacyPluginHistory(dataDir)

            val photosDir = resolvePhotosDir()

            RustCore.nativeStart(
                assetsDir.absolutePath,
                dataDir.absolutePath,
                photosDir.absolutePath,
                "0.0.0.0",
                8088,
                8089,
            )

            // Start low-priority NEON WebP display/thumb cache builder right away.
            photoCacheWorker = PhotoCacheWorker(photosDir, File(dataDir, "photo_cache")).apply {
                start()
            }
            // Seamlessly migrate any existing stock Frameo photos into lightweight WebP.
            frameoPhotoMigrator = FrameoPhotoMigrator(photosDir, dataDir).apply {
                start()
            }

            waitForDisplayServer(attempts = 40)
            fetchClockDataOnce()
            mainHandler.post {
                webView.clearCache(true)
                webView.loadUrl("http://127.0.0.1:8089/?nativeClock=1")
            }

            startClockDataPoller()
            startVoicePoller()

            // Extract 2,755 voice MP3s in background once per voiceVersionCode, then rescan.
            Thread {
                AssetExtractor.ensureVoiceAssetsExtracted(this, voiceVersionCode)
                triggerVoiceRescan()
            }.start()
        }.start()
    }

    private fun startVoicePoller() {
        val t = Thread {
            while (pollingActive) {
                try {
                    val body = fetchJson("http://127.0.0.1:8088/api/voice/active")
                    if (body != null) {
                        val obj = JSONObject(body)
                        val muted = obj.optBoolean("muted", false)
                        val active = obj.optJSONObject("active")
                        if (muted || active == null) {
                            if (voiceStitcher.isPlaying()) {
                                voiceStitcher.stop()
                                setMusicDuck(false)
                            }
                        } else {
                            val gen = active.optLong("generation", 0L)
                            if (gen > 0L && gen != lastVoiceGen) {
                                lastVoiceGen = gen
                                val urls = active.optJSONArray("clip_urls")
                                val voiceRoot = currentVoiceAssetsDir
                                val files = ArrayList<File>()
                                if (urls != null && voiceRoot != null) {
                                    for (i in 0 until urls.length()) {
                                        val u = urls.optString(i, "")
                                        val rel = u.removePrefix("/voice/").trimStart('/')
                                        if (rel.isNotEmpty() && !rel.contains("..")) {
                                            val f = File(voiceRoot, rel)
                                            if (f.isFile) files.add(f)
                                        }
                                    }
                                }
                                if (files.isEmpty()) {
                                    ackVoice(gen)
                                } else {
                                    setMusicDuck(true)
                                    voiceStitcher.playFiles(files, 1.0f) {
                                        setMusicDuck(false)
                                        ackVoice(gen)
                                    }
                                }
                            }
                        }
                    }
                } catch (_: Throwable) {
                    // Best-effort polling.
                }
                try {
                    Thread.sleep(300L)
                } catch (_: InterruptedException) {
                    return@Thread
                }
            }
        }
        t.isDaemon = true
        t.name = "VoicePoller"
        t.start()
    }

    private fun setMusicDuck(duck: Boolean) {
        mainHandler.post {
            if (::webView.isInitialized) {
                webView.evaluateJavascript(
                    "if(window.__ot8DuckMusic)window.__ot8DuckMusic(${if (duck) "true" else "false"});",
                    null,
                )
            }
        }
    }

    private fun ackVoice(gen: Long) {
        Thread {
            try {
                val conn = URL("http://127.0.0.1:8088/api/voice/ack").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 1500
                conn.readTimeout = 2000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                    it.write("{\"generation\":$gen}")
                }
                conn.responseCode
                conn.disconnect()
            } catch (_: Throwable) {
            }
        }.start()
    }

    private fun startClockDataPoller() {
        val t = Thread {
            while (pollingActive) {
                try {
                    Thread.sleep(15_000L)
                } catch (_: InterruptedException) {
                    return@Thread
                }
                if (!pollingActive) return@Thread
                fetchClockDataOnce()
            }
        }
        t.isDaemon = true
        t.name = "ClockDataPoller"
        t.start()
    }

    private fun fetchClockDataOnce() {
        fetchJson("http://127.0.0.1:8088/api/settings/get")?.let {
            clockView.updateFromSettingsJson(it)
        }
        fetchJson("http://127.0.0.1:8088/api/weather")?.let {
            clockView.updateFromWeatherJson(it)
        }
    }

    private fun fetchJson(urlStr: String): String? {
        return try {
            val conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 2000
            conn.readTimeout = 4000
            val code = conn.responseCode
            val body = if (code in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
            conn.disconnect()
            body
        } catch (_: Exception) {
            null
        }
    }

    private fun triggerVoiceRescan() {
        try {
            val conn = URL("http://127.0.0.1:8088/api/voice/rescan").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 2000
            conn.readTimeout = 4000
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {
            // Best-effort rescan.
        }
    }

    private fun resolvePhotosDir(): File {
        val candidates = arrayOf(
            File("/sdcard/onthe8s_photos"),
            File("/storage/emulated/0/onthe8s_photos"),
        )
        for (dir in candidates) {
            if (dir.isDirectory && dir.canRead()) {
                return dir
            }
        }
        val preferred = File("/sdcard/onthe8s_photos")
        if (preferred.mkdirs() || preferred.isDirectory) {
            if (preferred.canWrite()) {
                return preferred
            }
        }
        return File(getExternalFilesDir(null) ?: filesDir, "photos").apply { mkdirs() }
    }

    private fun migrateLegacyPluginHistory(dataDir: File) {
        val dst = File(dataDir, "plugins/youtube-channel/history.json")
        if (dst.exists()) {
            return
        }
        val legacyCandidates = arrayOf(
            File("/storage/emulated/0/Android/data/com.onthe8s/files/plugins/youtube-channel/history.json"),
            File(getExternalFilesDir(null) ?: filesDir, "plugins/youtube-channel/history.json"),
        )
        for (src in legacyCandidates) {
            if (src.isFile && src.canRead()) {
                try {
                    dst.parentFile?.mkdirs()
                    src.copyTo(dst, overwrite = false)
                    return
                } catch (_: Exception) {
                    // Best-effort migration.
                }
            }
        }
    }

    private fun waitForDisplayServer(attempts: Int) {
        for (i in 0 until attempts) {
            try {
                val conn = URL("http://127.0.0.1:8088/api/status").openConnection() as HttpURLConnection
                conn.connectTimeout = 400
                conn.readTimeout = 400
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..299) {
                    return
                }
            } catch (_: Exception) {
                // Server still binding.
            }
            try {
                Thread.sleep(250L)
            } catch (_: InterruptedException) {
                return
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun applyImmersiveMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveMode()
        if (::webView.isInitialized) {
            webView.resumeTimers()
            webView.onResume()
        }
        syncClockVisibility()
        if (::clockView.isInitialized && clockView.visibility == View.VISIBLE) {
            clockView.startLoop()
        }
        mainHandler.removeCallbacks(redrawPump)
        mainHandler.post(redrawPump)
    }

    override fun onPause() {
        if (::clockView.isInitialized) {
            clockView.stopLoop()
        }
        super.onPause()
    }

    override fun onDestroy() {
        pollingActive = false
        frameoPhotoMigrator?.stop()
        photoCacheWorker?.stop()
        voiceStitcher.stop()
        mainHandler.removeCallbacks(redrawPump)
        mainHandler.removeCallbacks(openControlRunnable)
        if (::clockView.isInitialized) {
            clockView.stopLoop()
        }
        webView.destroy()
        RustCore.nativeStop()
        super.onDestroy()
    }
}
