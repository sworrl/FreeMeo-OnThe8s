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
            val assetsDir = AssetExtractor.ensureExtracted(this, 960)
            val dataDir = File(filesDir, "rust_data").apply { mkdirs() }
            val legacyPhotos = File("/sdcard/onthe8s_photos")
            val photosDir = if (legacyPhotos.isDirectory) {
                legacyPhotos
            } else {
                File(getExternalFilesDir(null) ?: filesDir, "photos").apply { mkdirs() }
            }

            RustCore.nativeStart(
                assetsDir.absolutePath,
                dataDir.absolutePath,
                photosDir.absolutePath,
                "0.0.0.0",
                8088,
                8089,
            )

            waitForDisplayServer(attempts = 30)
            mainHandler.post {
                webView.loadUrl("http://127.0.0.1:8089/")
            }
        }.start()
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
                Thread.sleep(200L)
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
