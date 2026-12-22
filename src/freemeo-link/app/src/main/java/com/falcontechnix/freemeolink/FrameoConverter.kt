package com.falcontechnix.freemeolink

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

enum class ApkPayloadSource { BUNDLED, GITHUB_LATEST, CUSTOM_URI }

data class ConversionResult(
    val success: Boolean,
    val host: String,
    val port: Int = 8088,
    val frameName: String = "FreeMeo OnThe8s",
    val ownership: FrameOwnership = FrameOwnership.MINE,
    val frameId: String? = null,
    val photoCount: Int = 0,
    val existingFrameoPhotos: Int = 0,
    val pairLink: FramePairLink? = null,
    val logLines: List<String> = emptyList(),
    val error: String? = null,
)

/**
 * Orchestrates one-tap conversion of a beta/ADB-enabled Frameo frame to FreeMeo: OnThe8s
 * using standard ADB-over-TCP (5555). Leaves stock Frameo photos untouched so OnThe8s
 * auto-plays them immediately while converting them to WebP in the background.
 */
object FrameoConverter {
    const val GITHUB_REPO_URL = "https://github.com/sworrl/FreeMeo-OnThe8s"
    const val GITHUB_RELEASES_URL = "https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest"
    const val GITHUB_RELEASES_API = "https://api.github.com/repos/sworrl/FreeMeo-OnThe8s/releases/latest"
    const val BUNDLED_ASSET_PATH = "payload/freemeo-onthe8s.apk"
    private const val REMOTE_TMP_APK = "/data/local/tmp/freemeo_onthe8s.apk"
    private const val FRAME_PKG = "com.onthe8s"
    private const val FRAME_ACTIVITY = "com.onthe8s/com.weatherstartv.MainActivity"

    fun hasBundledPayload(context: Context): Boolean {
        return try {
            val files = context.assets.list("payload") ?: return false
            files.contains("freemeo-onthe8s.apk")
        } catch (_: Exception) {
            false
        }
    }

    fun bundledPayloadSizeBytes(context: Context): Long {
        return try {
            context.assets.openFd(BUNDLED_ASSET_PATH).use { it.length }
        } catch (_: Exception) {
            try {
                context.assets.open(BUNDLED_ASSET_PATH).use { it.available().toLong() }
            } catch (_: Exception) {
                -1L
            }
        }
    }

    fun downloadLatestFrameApk(
        context: Context,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): File {
        val conn = (URL(GITHUB_RELEASES_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "FreeMeo-Link/2.2")
        }
        val downloadUrl = try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("GitHub Releases API returned HTTP $code")
            }
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val assets = json.optJSONArray("assets")
                ?: throw IllegalStateException("Latest release has no APK assets yet")
            var matchUrl: String? = null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val name = a.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true) &&
                    (name.contains("OnThe8s", ignoreCase = true) || name.contains("frame", ignoreCase = true))
                ) {
                    matchUrl = a.optString("browser_download_url", "")
                    break
                }
            }
            matchUrl?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("No FreeMeo-OnThe8s APK found in latest GitHub release")
        } finally {
            conn.disconnect()
        }

        val dstDir = File(context.filesDir, "payload").apply { mkdirs() }
        val tmp = File(dstDir, "freemeo-onthe8s-latest.apk.tmp")
        val dst = File(dstDir, "freemeo-onthe8s-latest.apk")

        val dlConn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 120_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "FreeMeo-Link/2.2")
        }
        try {
            val code = dlConn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("APK download failed (HTTP $code)")
            }
            val total = dlConn.contentLengthLong
            var readTotal = 0L
            val buf = ByteArray(65_536)
            dlConn.inputStream.use { inp ->
                FileOutputStream(tmp).use { out ->
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        readTotal += n
                        onProgress?.invoke(readTotal, total)
                    }
                    out.flush()
                }
            }
            if (dst.exists()) dst.delete()
            if (!tmp.renameTo(dst)) {
                throw IllegalStateException("Failed saving downloaded APK")
            }
            return dst
        } finally {
            dlConn.disconnect()
        }
    }

    fun convertFrame(
        context: Context,
        host: String,
        adbPort: Int = 5555,
        payloadSource: ApkPayloadSource,
        customApkUri: Uri? = null,
        desiredFrameName: String = "",
        ownership: FrameOwnership = FrameOwnership.MINE,
        blankCleanSetup: Boolean = true,
        setDefaultLauncher: Boolean = true,
        onProgress: (pct: Int, step: String, detail: String) -> Unit,
    ): ConversionResult {
        val logLines = mutableListOf<String>()
        fun log(pct: Int, step: String, detail: String) {
            logLines.add("[$pct%] $step: $detail")
            onProgress(pct, step, detail)
        }

        val keyPair = AdbKeyPair.loadOrCreate(context)
        val client = AdbWifiClient(keyPair)
        return try {
            log(5, "Connecting", "Opening ADB session to $host:$adbPort...")
            val banner = client.connect(
                host = host,
                port = adbPort,
                connectTimeoutMs = 5_000,
                onAwaitingAuth = {
                    log(7, "Waiting for approval", "Tap 'Allow' on the frame screen for WiFi debugging.")
                },
            )
            log(10, "Connected", "ADB online ($banner)")

            val preOut = client.shell(
                "echo SDK=\$(getprop ro.build.version.sdk); " +
                    "echo PHOTOS=\$(( \$(ls -1 /sdcard/frameo_files/media 2>/dev/null | wc -l) + \$(ls -1 /sdcard/Pictures/Frameo 2>/dev/null | wc -l) ))",
                timeoutMs = 10_000,
            )
            val sdk = parseField(preOut, "SDK").toIntOrNull() ?: 23
            val existingFrameoPhotos = parseField(preOut, "PHOTOS").toIntOrNull() ?: 0
            log(12, "Inspected frame", "Android API $sdk, $existingFrameoPhotos Frameo photo(s) found")

            val (payloadStream, payloadSize, payloadLabel) = openPayload(context, payloadSource, customApkUri) { got, total ->
                val mb = got / 1024 / 1024
                val totMb = if (total > 0) total / 1024 / 1024 else 0
                log(14, "Downloading APK", if (totMb > 0) "${mb}MB / ${totMb}MB" else "${mb}MB")
            }

            log(15, "Uploading APK", "Pushing $payloadLabel (${if (payloadSize > 0) "${payloadSize / 1024 / 1024}MB" else "unknown size"})...")
            payloadStream.use { inp ->
                var lastPct = -1
                client.pushFile(
                    fileInput = inp,
                    totalBytes = payloadSize,
                    remotePath = REMOTE_TMP_APK,
                    onProgress = { sent, total ->
                        if (total > 0) {
                            val subPct = ((sent * 100L) / total).toInt().coerceIn(0, 100)
                            if (subPct >= lastPct + 5 || subPct == 100) {
                                lastPct = subPct
                                val overall = 15 + (subPct * 50 / 100)
                                val mb = sent / 1024 / 1024
                                val totMb = total / 1024 / 1024
                                log(overall, "Uploading APK", "$subPct% (${mb}MB / ${totMb}MB)")
                            }
                        }
                    },
                )
            }

            log(70, "Installing", "Running pm install on frame...")
            var installOut = client.shell("pm install -r -g $REMOTE_TMP_APK", timeoutMs = 180_000)
            if (!installOut.contains("Success")) {
                log(73, "Retrying install", "Retrying pm install -r for Android $sdk compatibility...")
                installOut = client.shell("pm install -r $REMOTE_TMP_APK", timeoutMs = 180_000)
            }
            client.shell("rm -f $REMOTE_TMP_APK", timeoutMs = 10_000)
            if (!installOut.contains("Success")) {
                return ConversionResult(
                    success = false,
                    host = host,
                    existingFrameoPhotos = existingFrameoPhotos,
                    logLines = logLines,
                    error = "Install failed: ${installOut.trim().ifBlank { "unknown pm error" }}",
                )
            }
            log(78, "Installed", "FreeMeo: OnThe8s installed cleanly")

            if (blankCleanSetup) {
                log(80, "Resetting setup", "Clearing app private data for blank first-time setup (photos untouched)...")
                client.shell("pm clear $FRAME_PKG", timeoutMs = 15_000)
            }

            log(82, "Permissions", "Granting storage access for auto-playing Frameo photos...")
            client.shell("pm grant $FRAME_PKG android.permission.READ_EXTERNAL_STORAGE", timeoutMs = 10_000)
            client.shell("pm grant $FRAME_PKG android.permission.WRITE_EXTERNAL_STORAGE", timeoutMs = 10_000)

            if (setDefaultLauncher) {
                log(84, "Setting launcher", "Configuring FreeMeo as default home app...")
                if (sdk >= 24) {
                    client.shell("cmd package set-home-activity $FRAME_ACTIVITY", timeoutMs = 10_000)
                }
                val disOut = client.shell("pm disable-user --user 0 net.frameo.frame", timeoutMs = 10_000)
                if (!disOut.contains("disabled", ignoreCase = true) && !disOut.contains("new state", ignoreCase = true)) {
                    client.shell("pm hide net.frameo.frame", timeoutMs = 10_000)
                }
            }

            log(88, "Launching", "Starting FreeMeo: OnThe8s...")
            client.shell("am start -W -n $FRAME_ACTIVITY", timeoutMs = 30_000)

            // Wait for Rust server on port 8088.
            var onlineStatus: FrameProbeResult? = null
            var photoCount = 0
            var frameName = desiredFrameName.trim().ifBlank { "FreeMeo OnThe8s" }
            var frameId: String? = null
            for (attempt in 1..24) {
                val pct = 90 + (attempt * 8 / 24).coerceAtMost(8)
                log(pct, "Waiting for frame", "Checking http://$host:8088/api/status ($attempt/24)...")
                val probe = FrameApiClient.probe(host, 8088)
                if (probe.reachable) {
                    onlineStatus = probe
                    if (desiredFrameName.isNotBlank()) {
                        pushFrameName(host, 8088, desiredFrameName.trim())
                    }
                    val full = fetchRawStatus(host, 8088)
                    if (full != null) {
                        photoCount = full.optInt("photoCount", 0)
                        if (desiredFrameName.isBlank()) {
                            frameName = full.optString("frameName", frameName).ifBlank { frameName }
                        }
                        frameId = full.optString("frameId", "").ifBlank { probe.deviceId }
                    } else {
                        frameId = probe.deviceId
                    }
                    break
                }
                Thread.sleep(1_500L)
            }

            val pairLink = if (onlineStatus != null) {
                runCatching { PairingClient.requestPairing(host, 8088) }.getOrNull()
            } else null

            if (onlineStatus != null) {
                log(100, "Done", "$frameName (${ownership.label}) live on $host:8088! Photos: $photoCount.")
                ConversionResult(
                    success = true,
                    host = host,
                    port = 8088,
                    frameName = frameName,
                    ownership = ownership,
                    frameId = frameId,
                    photoCount = photoCount,
                    existingFrameoPhotos = existingFrameoPhotos,
                    pairLink = pairLink,
                    logLines = logLines,
                )
            } else {
                ConversionResult(
                    success = true,
                    host = host,
                    port = 8088,
                    frameName = frameName,
                    ownership = ownership,
                    existingFrameoPhotos = existingFrameoPhotos,
                    logLines = logLines,
                    error = "Installed and launched, still warming up on port 8088. Check again in 15 seconds.",
                )
            }
        } catch (e: Exception) {
            ConversionResult(
                success = false,
                host = host,
                logLines = logLines,
                error = e.message ?: "Conversion failed",
            )
        } finally {
            client.close()
        }
    }

    private fun openPayload(
        context: Context,
        source: ApkPayloadSource,
        customApkUri: Uri?,
        onDownloadProgress: (Long, Long) -> Unit,
    ): Triple<InputStream, Long, String> {
        return when (source) {
            ApkPayloadSource.BUNDLED -> {
                if (!hasBundledPayload(context)) {
                    throw IllegalStateException("No bundled frame APK found. Switch to GitHub Latest or Pick APK.")
                }
                val size = bundledPayloadSizeBytes(context)
                Triple(context.assets.open(BUNDLED_ASSET_PATH), size, "bundled FreeMeo-OnThe8s APK")
            }
            ApkPayloadSource.GITHUB_LATEST -> {
                val apkFile = downloadLatestFrameApk(context, onDownloadProgress)
                Triple(FileInputStream(apkFile), apkFile.length(), "GitHub latest APK")
            }
            ApkPayloadSource.CUSTOM_URI -> {
                val uri = customApkUri ?: throw IllegalStateException("Choose an APK file first")
                val size = try {
                    context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.SIZE), null, null, null)
                        ?.use { c -> if (c.moveToFirst()) c.getLong(0) else -1L } ?: -1L
                } catch (_: Exception) {
                    -1L
                }
                val inp = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("Cannot open selected APK")
                Triple(inp, size, "custom APK")
            }
        }
    }

    private fun pushFrameName(host: String, port: Int, frameName: String) {
        try {
            val conn = (URL("http://$host:$port/api/settings/set").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 2_000
                readTimeout = 3_000
                doOutput = true
            }
            try {
                val payload = JSONObject().put("frame_name", frameName).toString().toByteArray(Charsets.UTF_8)
                conn.outputStream.use { it.write(payload) }
                conn.responseCode
            } finally {
                conn.disconnect()
            }
        } catch (_: Exception) {
        }
    }

    private fun fetchRawStatus(host: String, port: Int): JSONObject? {
        return try {
            val conn = (URL("http://$host:$port/api/status").openConnection() as HttpURLConnection).apply {
                connectTimeout = 2_000
                readTimeout = 2_500
            }
            try {
                if (conn.responseCode in 200..299) {
                    JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                } else null
            } finally {
                conn.disconnect()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseField(output: String, key: String): String {
        val prefix = "$key="
        for (line in output.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith(prefix)) {
                return trimmed.removePrefix(prefix).trim()
            }
        }
        return ""
    }
}
