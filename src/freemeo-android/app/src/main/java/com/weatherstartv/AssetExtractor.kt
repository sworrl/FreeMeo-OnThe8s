package com.weatherstartv

import android.content.Context
import java.io.File
import java.util.ArrayDeque

/**
 * Iterative (non-recursive) asset extractor matching Power of 10 bounds.
 * Splits UI/JS/media extraction (synchronous, fast boot) from the 2,755 voice MP3s
 * (background thread) so RK312x boots straight to the live display.
 */
object AssetExtractor {
    private const val MAX_ENTRIES = 6000
    private const val BUFFER_BYTES = 16384

    fun ensureUiAssetsExtracted(context: Context, versionCode: Int): File {
        val roots = arrayOf(
            "onthe8s",
            "plugins",
            "branding",
            "css",
            "fonts",
            "sounds",
            "location.js",
            "music.js",
            "settings.js",
            "displays.js",
            "overlay.js",
            "weather-bridge.js",
            "voice-announcer.js",
            "falcon-icon.png",
            "voice_manifest_v4.json",
            "eas_tone.mp3",
        )
        return extractRoots(context, roots, ".ui_version_$versionCode", versionCode)
    }

    fun ensureVoiceAssetsExtracted(context: Context, versionCode: Int): File {
        return extractRoots(context, arrayOf("voice"), ".voice_version_$versionCode", versionCode)
    }

    private fun extractRoots(
        context: Context,
        roots: Array<String>,
        markerName: String,
        versionCode: Int,
    ): File {
        val outRoot = File(context.filesDir, "assets")
        val marker = File(outRoot, markerName)
        if (marker.exists()) {
            return outRoot
        }
        outRoot.mkdirs()

        val am = context.assets
        val queue = ArrayDeque<String>()
        for (r in roots) {
            queue.add(r)
        }

        var processed = 0
        val buf = ByteArray(BUFFER_BYTES)
        while (queue.isNotEmpty() && processed < MAX_ENTRIES) {
            val rel = queue.removeFirst()
            processed++
            val children = try {
                am.list(rel)
            } catch (_: Exception) {
                null
            }
            if (children != null && children.isNotEmpty()) {
                File(outRoot, rel).mkdirs()
                for (child in children) {
                    if (queue.size < MAX_ENTRIES) {
                        queue.add("$rel/$child")
                    }
                }
            } else {
                val target = File(outRoot, rel)
                target.parentFile?.mkdirs()
                try {
                    am.open(rel).use { input ->
                        target.outputStream().use { output ->
                            var read = input.read(buf)
                            while (read >= 0) {
                                output.write(buf, 0, read)
                                read = input.read(buf)
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Skip missing optional asset entries cleanly.
                }
            }
        }

        marker.writeText(versionCode.toString())
        return outRoot
    }
}
