package com.weatherstartv

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private val mainHandler = Handler(Looper.getMainLooper())
    private var showingControl = false
    private var longPressDown = false

    private val openControlRunnable = Runnable {
        if (longPressDown) {
            showingControl = !showingControl
            val url = if (showingControl) {
                "http://127.0.0.1:8088/control"
            } else {
                "http://127.0.0.1:8089/"
            }
            webView.loadUrl(url)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyImmersiveMode()

        webView = WebView(this)
        setContentView(webView)
        webView.setBackgroundColor(0xFF000000.toInt())
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()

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
            val uiVersionCode = 963
            val voiceVersionCode = 961
            val assetsDir = AssetExtractor.ensureUiAssetsExtracted(this, uiVersionCode)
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

            waitForDisplayServer(attempts = 40)
            mainHandler.post {
                webView.loadUrl("http://127.0.0.1:8089/")
            }

            // Extract 2,755 voice MP3s in background once per voiceVersionCode, then rescan.
            Thread {
                AssetExtractor.ensureVoiceAssetsExtracted(this, voiceVersionCode)
                triggerVoiceRescan()
            }.start()
        }.start()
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
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(openControlRunnable)
        webView.destroy()
        RustCore.nativeStop()
        super.onDestroy()
    }
}
