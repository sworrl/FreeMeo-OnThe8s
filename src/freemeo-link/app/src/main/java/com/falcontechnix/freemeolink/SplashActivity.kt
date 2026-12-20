package com.falcontechnix.freemeolink

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Splash screen that plays the same FreeMeo boot animation as the frame.
 * 48 frames at 24fps = 2 seconds, then launches MainActivity.
 */
class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var currentFrame = 0
    private val totalFrames = 48
    private val frameDelayMs = 1000L / 24 // 24fps

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Full immersive
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val imageView = ImageView(this).apply {
            setBackgroundColor(Color.BLACK)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        setContentView(imageView)

        // Play animation
        val frameRunnable = object : Runnable {
            override fun run() {
                if (currentFrame >= totalFrames) {
                    launchMain()
                    return
                }
                try {
                    val name = String.format("splash/%03d.png", currentFrame)
                    val stream = assets.open(name)
                    val bmp = BitmapFactory.decodeStream(stream)
                    stream.close()
                    imageView.setImageBitmap(bmp)
                } catch (_: Exception) {
                    launchMain()
                    return
                }
                currentFrame++
                handler.postDelayed(this, frameDelayMs)
            }
        }
        handler.post(frameRunnable)
    }

    private fun launchMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            // Forward any incoming intents (share, deep link)
            intent?.data?.let { data = it }
            intent?.action?.let { action = it }
            intent?.extras?.let { putExtras(it) }
        })
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
