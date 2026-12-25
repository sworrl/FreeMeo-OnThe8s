package com.weatherstartv

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipFile

/**
 * Checks GitHub Releases (https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest)
 * once on boot (after warm-up) and every 12 hours thereafter (>= 1x/day).
 * If a newer FreeMeo-OnThe8s frame APK is published, downloads, verifies the APK zip,
 * and applies an unattended OTA install via su / pm install.
 */
class AutoUpdater(
    private val context: Context,
    private val currentVersionCode: Int,
) {
    private var thread: Thread? = null
    @Volatile private var running = false
    @Volatile private var lastStatus = "idle"
    @Volatile private var lastCheckedMs = 0L
    @Volatile private var latestRemoteVersion = 0

    companion object {
        private const val TAG = "FreeMeoAutoUpdater"
        private const val RELEASES_API = "https://api.github.com/repos/sworrl/FreeMeo-OnThe8s/releases/latest"
        private const val INITIAL_DELAY_MS = 45_000L
        private const val CHECK_INTERVAL_MS = 12L * 3600L * 1000L // 12 hours (>= once per day)
        private const val MIN_APK_BYTES = 1_000_000L

        /**
         * Extracts integer versionCode from release tag/name/body, e.g.:
         * - tag_name: "v979", "frame-v979", "r979"
         * - body: "versionCode: 979" or "versionCode=979"
         * - asset name: "FreeMeo-OnThe8s-Rust-v979.apk"
         */
        fun parseVersionCode(tagName: String, title: String, body: String, assetName: String): Int {
            val bodyMatch = Regex("""versionCode\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE).find(body)
            if (bodyMatch != null) {
                return bodyMatch.groupValues[1].toIntOrNull() ?: 0
            }
            for (candidate in listOf(tagName, assetName, title)) {
                val m = Regex("""(?:^|[^0-9.])v?(\d{3,5})(?:[^0-9.]|$)""", RegexOption.IGNORE_CASE).find(candidate)
                if (m != null) {
                    val v = m.groupValues[1].toIntOrNull() ?: 0
                    if (v >= 900) return v
                }
            }
            return 0
        }
    }

    fun start() {
        if (running) return
        running = true
        val t = Thread {
            runLoop()
        }.apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY + 1
            name = "FreeMeoAutoUpdater"
        }
        thread = t
        t.start()
    }

    fun stop() {
        running = false
        thread?.interrupt()
        thread = null
    }

    private fun runLoop() {
        try {
            Thread.sleep(INITIAL_DELAY_MS)
        } catch (_: InterruptedException) {
            return
        }

        while (running) {
            try {
                if (isAutoUpdateEnabled()) {
                    checkAndInstallOnce()
                } else {
                    lastStatus = "disabled"
                }
            } catch (e: Exception) {
                lastStatus = "error: ${e.message}"
                Log.w(TAG, "update check failed: ${e.message}")
            }
            try {
                Thread.sleep(CHECK_INTERVAL_MS)
            } catch (_: InterruptedException) {
                return
            }
        }
    }

    fun checkAndInstallOnce(): Boolean {
        lastCheckedMs = System.currentTimeMillis()
        lastStatus = "checking"

        val releaseJson = fetchReleaseJson() ?: run {
            lastStatus = "unreachable"
            return false
        }

        val tagName = releaseJson.optString("tag_name", "")
        val title = releaseJson.optString("name", "")
        val body = releaseJson.optString("body", "")
        val assets = releaseJson.optJSONArray("assets") ?: run {
            lastStatus = "no_assets"
            return false
        }

        var apkUrl: String? = null
        var apkName = ""
        for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            val name = a.optString("name", "")
            if (name.endsWith(".apk", ignoreCase = true) &&
                (name.contains("OnThe8s", ignoreCase = true) || name.contains("frame", ignoreCase = true)) &&
                !name.contains("link", ignoreCase = true)
            ) {
                apkUrl = a.optString("browser_download_url", "")
                apkName = name
                break
            }
        }

        val remoteUrl = apkUrl?.takeIf { it.isNotBlank() } ?: run {
            lastStatus = "no_frame_apk"
            return false
        }

        val remoteCode = parseVersionCode(tagName, title, body, apkName)
        latestRemoteVersion = remoteCode
        if (remoteCode <= currentVersionCode) {
            lastStatus = "up_to_date ($currentVersionCode >= $remoteCode)"
            Log.i(TAG, "Auto-update check: up to date (current=$currentVersionCode remote=$remoteCode)")
            return false
        }

        Log.i(TAG, "Newer frame release found: remote=$remoteCode > current=$currentVersionCode ($apkName)")
        lastStatus = "downloading ($remoteCode)"

        val tmpFile = File(context.cacheDir, "ota_update.apk.tmp")
        val apkFile = File(context.cacheDir, "ota_update.apk")
        if (!downloadFile(remoteUrl, tmpFile) || !isValidApk(tmpFile)) {
            tmpFile.delete()
            lastStatus = "download_or_verify_failed"
            return false
        }
        if (apkFile.exists()) apkFile.delete()
        if (!tmpFile.renameTo(apkFile)) {
            tmpFile.delete()
            lastStatus = "stage_rename_failed"
            return false
        }

        lastStatus = "installing ($remoteCode)"
        return installApkSilently(apkFile)
    }

    private fun isAutoUpdateEnabled(): Boolean {
        return try {
            val conn = (URL("http://127.0.0.1:8088/api/settings/get").openConnection() as HttpURLConnection).apply {
                connectTimeout = 2_000
                readTimeout = 3_000
            }
            try {
                if (conn.responseCode !in 200..299) return true
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val v = json.optJSONObject("settings")?.optString("auto_update_enabled", "true") ?: "true"
                v != "false" && v != "0"
            } finally {
                conn.disconnect()
            }
        } catch (_: Exception) {
            true
        }
    }

    private fun fetchReleaseJson(): JSONObject? {
        val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "FreeMeo-OnThe8s/$currentVersionCode")
        }
        return try {
            if (conn.responseCode !in 200..299) null
            else JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadFile(urlStr: String, dst: File): Boolean {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 180_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "FreeMeo-OnThe8s/$currentVersionCode")
        }
        return try {
            if (conn.responseCode !in 200..299) return false
            val buf = ByteArray(65_536)
            conn.inputStream.use { inp ->
                FileOutputStream(dst).use { out ->
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                    }
                    out.flush()
                }
            }
            dst.isFile && dst.length() >= MIN_APK_BYTES
        } catch (e: Exception) {
            Log.w(TAG, "download failed: ${e.message}")
            false
        } finally {
            conn.disconnect()
        }
    }

    private fun isValidApk(file: File): Boolean {
        return try {
            ZipFile(file).use { zip ->
                zip.getEntry("AndroidManifest.xml") != null
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun installApkSilently(apkFile: File): Boolean {
        // Primary: post directly to local Rust OTA installer (/api/system/install) if su is available,
        // or execute su/pm directly.
        val path = apkFile.absolutePath
        val suCmd = "cp '$path' /data/local/tmp/ot8_ota.apk && chmod 644 /data/local/tmp/ot8_ota.apk && rm -f '$path' && " +
            "nohup sh -c 'sleep 1; pm install -r -d /data/local/tmp/ot8_ota.apk && " +
            "am start -n com.onthe8s/com.weatherstartv.MainActivity; rm -f /data/local/tmp/ot8_ota.apk' >/data/local/tmp/ot8_ota.log 2>&1 </dev/null &"
        try {
            val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", suCmd))
            val rc = proc.waitFor()
            if (rc == 0) {
                lastStatus = "install_started_su"
                return true
            }
        } catch (_: Exception) {
        }

        // Fallback: direct pm install (works on userdebug/eng or privileged ROMs without su)
        try {
            val pmCmd = "pm install -r -d '$path' && am start -n com.onthe8s/com.weatherstartv.MainActivity; rm -f '$path'"
            val proc = Runtime.getRuntime().exec(arrayOf("sh", "-c", pmCmd))
            val rc = proc.waitFor()
            if (rc == 0) {
                lastStatus = "installed_pm"
                return true
            }
        } catch (_: Exception) {
        }

        lastStatus = "install_requires_root_or_adb"
        return false
    }
}
