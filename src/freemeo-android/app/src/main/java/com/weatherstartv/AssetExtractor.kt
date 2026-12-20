package com.weatherstartv

import android.content.Context
import java.io.File
import java.util.ArrayDeque

/**
 * Iterative (non-recursive) asset extractor matching Power of 10 bounds.
 * Copies `onthe8s/`, `plugins/`, and `voice_manifest_v4.json` into filesDir/assets
 * once per APK versionCode.
 */
object AssetExtractor {
    private const val MAX_ENTRIES = 6000
    private const val BUFFER_BYTES = 16384

    fun ensureExtracted(context: Context, versionCode: Int): File {
        val outRoot = File(context.filesDir, "assets")
        val marker = File(outRoot, ".version_$versionCode")
        if (marker.exists()) {
            return outRoot
        }
        outRoot.mkdirs()

        val am = context.assets
        val roots = arrayOf("onthe8s", "plugins", "voice", "voice_manifest_v4.json", "eas_tone.mp3")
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
