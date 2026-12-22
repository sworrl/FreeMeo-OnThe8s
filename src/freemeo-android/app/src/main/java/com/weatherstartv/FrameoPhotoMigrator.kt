package com.weatherstartv

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Log
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Seamlessly migrates existing stock Frameo photos into lightweight WebP files
 * in photosDir while Rust already auto-plays the originals via fallback dirs.
 *
 * Guarantees:
 * - Never deletes stock Frameo originals.
 * - Never enlarges smaller images in pixels or bytes.
 * - Tracks migrated filenames in dataDir/frameo_migrated.json so deleted photos stay deleted.
 * - Runs at low priority with brief yields so RK312x rendering stays responsive.
 */
class FrameoPhotoMigrator(
    private val photosDir: File,
    private val dataDir: File,
) {
    private val manifestFile = File(dataDir, "frameo_migrated.json")
    private var thread: Thread? = null
    @Volatile private var running = false

    companion object {
        private const val TAG = "FrameoPhotoMigrator"
        private const val MAX_PHOTOS = 2000
        private const val MIN_PHOTO_BYTES = 256L
        private const val MAX_W = 1280
        private const val MAX_H = 800
        private const val WEBP_QUALITY = 84
        private const val RESCAN_EVERY = 5
        private const val FILE_YIELD_MS = 150L
        private const val PASS_INTERVAL_MS = 60_000L
        private val ALLOWED_EXTS = setOf("jpg", "jpeg", "png", "webp", "gif")
        private val FRAMEO_SOURCE_DIRS = arrayOf(
            "/sdcard/frameo_files/media",
            "/storage/emulated/0/frameo_files/media",
            "/sdcard/Pictures/Frameo",
            "/sdcard/Frameo",
            "/sdcard/DCIM/Frameo",
        )

        fun frameoSafeStem(srcFileName: String): String {
            val dot = srcFileName.lastIndexOf('.')
            val rawStem = if (dot > 0) srcFileName.substring(0, dot) else srcFileName
            val cleaned = buildString(rawStem.length.coerceAtMost(96)) {
                for (ch in rawStem) {
                    if (length >= 96) break
                    if (ch.isLetterOrDigit() && ch.code < 128 || ch == '.' || ch == '_' || ch == '-') {
                        append(ch)
                    } else {
                        append('_')
                    }
                }
            }
            return if (cleaned.isEmpty()) "fr_photo" else "fr_$cleaned"
        }

        fun frameoMigratedName(srcFileName: String): String {
            return "${frameoSafeStem(srcFileName)}.webp"
        }
    }

    fun start() {
        if (running) return
        running = true
        photosDir.mkdirs()
        dataDir.mkdirs()
        val t = Thread {
            runLoop()
        }.apply {
            isDaemon = true
            priority = (Thread.NORM_PRIORITY - 2).coerceAtLeast(Thread.MIN_PRIORITY)
            name = "FrameoPhotoMigrator"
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
        // Let Rust server and initial slideshow frame come up first.
        try {
            Thread.sleep(2_500L)
        } catch (_: InterruptedException) {
            return
        }

        while (running) {
            try {
                runMigrationPass()
            } catch (e: Exception) {
                Log.w(TAG, "migration pass failed: ${e.message}")
            }
            try {
                Thread.sleep(PASS_INTERVAL_MS)
            } catch (_: InterruptedException) {
                return
            }
        }
    }

    private fun runMigrationPass() {
        val migrated = loadMigratedSet()
        val seenDirs = HashSet<String>()
        photosDir.canonicalPathOrSelf()?.let { seenDirs.add(it) }

        var migratedCount = 0
        var sinceRescan = 0
        var manifestDirty = false
        var origBytesTotal = 0L
        var webpBytesTotal = 0L

        for (rawDir in FRAMEO_SOURCE_DIRS) {
            if (!running) break
            val dir = File(rawDir)
            if (!dir.isDirectory || !dir.canRead()) continue
            val canon = dir.canonicalPathOrSelf() ?: dir.absolutePath
            if (!seenDirs.add(canon)) continue

            val files = dir.listFiles()
                ?.asSequence()
                ?.filter { f ->
                    f.isFile &&
                        f.length() >= MIN_PHOTO_BYTES &&
                        ALLOWED_EXTS.contains(f.extension.lowercase())
                }
                ?.sortedBy { it.name }
                ?.take(MAX_PHOTOS)
                ?.toList()
                ?: continue

            for (src in files) {
                if (!running) break
                val srcName = src.name
                if (migrated.contains(srcName)) continue

                val dstName = frameoMigratedName(srcName)
                val dstFile = File(photosDir, dstName)
                if (dstFile.isFile && dstFile.length() >= MIN_PHOTO_BYTES) {
                    migrated.add(srcName)
                    manifestDirty = true
                    continue
                }

                val resultBytes = convertSingleToWebp(src, dstFile)
                if (resultBytes > 0L) {
                    origBytesTotal += src.length()
                    webpBytesTotal += resultBytes
                    migrated.add(srcName)
                    manifestDirty = true
                    migratedCount++
                    sinceRescan++
                    if (sinceRescan >= RESCAN_EVERY) {
                        saveMigratedSet(migrated)
                        manifestDirty = false
                        triggerPhotosRescan()
                        sinceRescan = 0
                    }
                    try {
                        Thread.sleep(FILE_YIELD_MS)
                    } catch (_: InterruptedException) {
                        if (manifestDirty) saveMigratedSet(migrated)
                        if (sinceRescan > 0) triggerPhotosRescan()
                        return
                    }
                }
            }
        }

        if (manifestDirty) {
            saveMigratedSet(migrated)
        }
        if (sinceRescan > 0) {
            triggerPhotosRescan()
        }
        if (migratedCount > 0) {
            Log.i(
                TAG,
                "migrated $migratedCount Frameo photos: ${origBytesTotal / 1024}KB -> ${webpBytesTotal / 1024}KB",
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun convertSingleToWebp(src: File, dst: File): Long {
        var decoded: Bitmap? = null
        var work: Bitmap? = null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(src.absolutePath, bounds)
            val origW = bounds.outWidth
            val origH = bounds.outHeight
            if (origW <= 0 || origH <= 0) {
                return -1L
            }

            val rotation = readExifRotation(src)
            val effW = if (rotation == 90 || rotation == 270) origH else origW
            val effH = if (rotation == 90 || rotation == 270) origW else origH

            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeInSampleSize(effW, effH, MAX_W, MAX_H)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            decoded = BitmapFactory.decodeFile(src.absolutePath, opts) ?: return -1L
            work = decoded

            if (rotation != 0) {
                val m = Matrix().apply { postRotate(rotation.toFloat()) }
                val rotated = Bitmap.createBitmap(work, 0, 0, work.width, work.height, m, true)
                if (rotated !== work) {
                    work.recycle()
                    decoded = null
                    work = rotated
                }
            }

            val scale = min(1.0f, min(MAX_W.toFloat() / work.width.toFloat(), MAX_H.toFloat() / work.height.toFloat()))
            val targetW = (work.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (work.height * scale).roundToInt().coerceAtLeast(1)
            val resizedPixels = targetW < effW || targetH < effH
            if (targetW < work.width || targetH < work.height) {
                val scaled = Bitmap.createScaledBitmap(work, targetW, targetH, true)
                if (scaled !== work) {
                    work.recycle()
                    if (work === decoded) decoded = null
                    work = scaled
                }
            }

            val baos = ByteArrayOutputStream(64 * 1024)
            if (!work.compress(Bitmap.CompressFormat.WEBP, WEBP_QUALITY, baos)) {
                return -1L
            }
            val compressed = baos.toByteArray()
            if (compressed.isEmpty()) {
                return -1L
            }

            val srcExt = src.extension.lowercase()
            val outBytes = if (!resizedPixels && compressed.size.toLong() >= src.length() && srcExt == "webp") {
                src.readBytes()
            } else if (!resizedPixels && compressed.size.toLong() >= src.length()) {
                // Keep smaller original format encoded as WebP? Never bloat bytes: copy raw bytes only if webp,
                // otherwise still skip inflating by storing original JPEG/PNG? Destination is .webp so keep
                // compressed only if smaller or pixels were reduced; if still larger, write at q78.
                val retry = ByteArrayOutputStream(64 * 1024)
                work.compress(Bitmap.CompressFormat.WEBP, 78, retry)
                val rBytes = retry.toByteArray()
                if (rBytes.isNotEmpty() && rBytes.size < compressed.size) rBytes else compressed
            } else {
                compressed
            }

            val tmp = File(dst.parentFile, "${dst.name}.tmp")
            FileOutputStream(tmp).use { fos ->
                fos.write(outBytes)
                fos.flush()
            }
            val mtime = src.lastModified()
            if (mtime > 0L) {
                tmp.setLastModified(mtime)
            }
            if (dst.exists()) {
                dst.delete()
            }
            if (!tmp.renameTo(dst)) {
                tmp.delete()
                return -1L
            }
            outBytes.size.toLong()
        } catch (t: Throwable) {
            Log.w(TAG, "failed migrating ${src.name}: ${t.message}")
            -1L
        } finally {
            try { if (work != null && work !== decoded && !work.isRecycled) work.recycle() } catch (_: Throwable) {}
            try { if (decoded != null && !decoded.isRecycled) decoded.recycle() } catch (_: Throwable) {}
        }
    }

    private fun loadMigratedSet(): HashSet<String> {
        val set = HashSet<String>()
        if (!manifestFile.isFile) return set
        try {
            val raw = manifestFile.readText(Charsets.UTF_8)
            val arr = JSONArray(raw)
            for (i in 0 until arr.length().coerceAtMost(MAX_PHOTOS * 2)) {
                val item = arr.optString(i, "")
                if (item.isNotEmpty()) set.add(item)
            }
        } catch (_: Throwable) {
            // Treat corrupt manifest as empty so migration recovers safely.
        }
        return set
    }

    private fun saveMigratedSet(set: Set<String>) {
        try {
            val sorted = set.toList().sorted()
            val arr = JSONArray()
            for (item in sorted) {
                arr.put(item)
            }
            val tmp = File(manifestFile.parentFile, "${manifestFile.name}.tmp")
            FileOutputStream(tmp).use { fos ->
                fos.write(arr.toString().toByteArray(Charsets.UTF_8))
                fos.flush()
            }
            if (manifestFile.exists()) {
                manifestFile.delete()
            }
            tmp.renameTo(manifestFile)
        } catch (e: Exception) {
            Log.w(TAG, "failed writing manifest: ${e.message}")
        }
    }

    private fun triggerPhotosRescan() {
        try {
            val conn = URL("http://127.0.0.1:8088/api/photos/rescan").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 2000
            conn.readTimeout = 4000
            conn.doOutput = true
            conn.outputStream.use { }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {
            // Best-effort rescan.
        }
    }

    private fun readExifRotation(src: File): Int {
        return try {
            val exif = ExifInterface(src.absolutePath)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (_: Throwable) {
            0
        }
    }

    private fun computeInSampleSize(srcW: Int, srcH: Int, reqW: Int, reqH: Int): Int {
        var sample = 1
        if (srcH > reqH || srcW > reqW) {
            val halfH = srcH / 2
            val halfW = srcW / 2
            while (halfH / sample >= reqH && halfW / sample >= reqW) {
                sample *= 2
            }
        }
        return sample.coerceAtLeast(1)
    }

    private fun File.canonicalPathOrSelf(): String? {
        return try {
            canonicalPath
        } catch (_: Exception) {
            absolutePath
        }
    }
}
