package com.weatherstartv

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Low-priority background WebP cache generator for RK312x Android 6.0.1.
 * Produces display (<= 1280x800 q84) and thumb (<= 640x480 q80) WebP files
 * without ever enlarging smaller images in pixels or bytes.
 */
class PhotoCacheWorker(
    private val photosDir: File,
    private val cacheRoot: File,
) {
    private val displayDir = File(cacheRoot, "display")
    private val thumbDir = File(cacheRoot, "thumb")
    private var thread: Thread? = null
    @Volatile private var running = false

    companion object {
        private const val TAG = "PhotoCacheWorker"
        private const val MAX_PHOTOS = 2000
        private const val MIN_PHOTO_BYTES = 256L
        private const val DISPLAY_MAX_W = 1280
        private const val DISPLAY_MAX_H = 800
        private const val DISPLAY_QUALITY = 84
        private const val THUMB_MAX_W = 640
        private const val THUMB_MAX_H = 480
        private const val THUMB_QUALITY = 80
        private const val SCAN_INTERVAL_MS = 30_000L
        private val ALLOWED_EXTS = setOf("jpg", "jpeg", "png", "gif", "webp")
    }

    fun start() {
        if (running) return
        running = true
        displayDir.mkdirs()
        thumbDir.mkdirs()
        val t = Thread {
            runLoop()
        }.apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY - 1
            name = "PhotoCacheWorker"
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
        var lastSignature = ""
        while (running) {
            try {
                val files = listPhotos()
                val sig = buildSignature(files)
                if (sig != lastSignature) {
                    lastSignature = sig
                    processAll(files)
                }
            } catch (e: Exception) {
                Log.w(TAG, "cache pass failed: ${e.message}")
            }
            try {
                Thread.sleep(SCAN_INTERVAL_MS)
            } catch (_: InterruptedException) {
                return
            }
        }
    }

    private fun listPhotos(): List<File> {
        val raw = photosDir.listFiles() ?: return emptyList()
        return raw
            .asSequence()
            .filter { f ->
                f.isFile &&
                    f.length() >= MIN_PHOTO_BYTES &&
                    ALLOWED_EXTS.contains(f.extension.lowercase())
            }
            .sortedBy { it.name }
            .take(MAX_PHOTOS)
            .toList()
    }

    private fun buildSignature(files: List<File>): String {
        val sb = StringBuilder(files.size * 24)
        for (f in files) {
            sb.append(f.name).append(':').append(f.length()).append(';')
        }
        return sb.toString()
    }

    private fun processAll(files: List<File>) {
        val keepKeys = HashSet<String>(files.size)
        var origBytes = 0L
        var dispBytes = 0L
        var thumbBytes = 0L
        var builtDisp = 0
        var builtThumb = 0

        for (f in files) {
            if (!running) return
            val key = "${f.name}.${f.length()}.webp"
            keepKeys.add(key)
            val sz = f.length()
            origBytes += sz

            val dispOut = File(displayDir, key)
            val thumbOut = File(thumbDir, key)
            val needDisp = !dispOut.exists() || dispOut.length() == 0L
            val needThumb = !thumbOut.exists() || thumbOut.length() == 0L
            if (needDisp || needThumb) {
                val (dOk, tOk) = buildBothVariants(f, dispOut, thumbOut, needDisp, needThumb)
                if (dOk) builtDisp++
                if (tOk) builtThumb++
            }
            dispBytes += if (dispOut.exists()) dispOut.length() else sz
            thumbBytes += if (thumbOut.exists()) thumbOut.length() else sz
        }

        pruneDir(displayDir, keepKeys)
        pruneDir(thumbDir, keepKeys)

        if (builtDisp > 0 || builtThumb > 0) {
            Log.i(
                TAG,
                "cached ${files.size} photos (built d=$builtDisp t=$builtThumb): " +
                    "orig=${origBytes / 1024}KB disp=${dispBytes / 1024}KB thumb=${thumbBytes / 1024}KB",
            )
        }
    }

    private fun pruneDir(dir: File, keepKeys: Set<String>) {
        val items = dir.listFiles() ?: return
        for (item in items) {
            if (item.isFile && (item.name.endsWith(".tmp") || !keepKeys.contains(item.name))) {
                item.delete()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun buildBothVariants(
        src: File,
        dispDst: File,
        thumbDst: File,
        needDisp: Boolean,
        needThumb: Boolean,
    ): Pair<Boolean, Boolean> {
        var decoded: Bitmap? = null
        var workDisp: Bitmap? = null
        var workThumb: Bitmap? = null
        var dispOk = false
        var thumbOk = false
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(src.absolutePath, bounds)
            val origW = bounds.outWidth
            val origH = bounds.outHeight
            if (origW <= 0 || origH <= 0) {
                return Pair(false, false)
            }

            val rotation = readExifRotation(src)
            val effW = if (rotation == 90 || rotation == 270) origH else origW
            val effH = if (rotation == 90 || rotation == 270) origW else origH

            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeInSampleSize(effW, effH, DISPLAY_MAX_W, DISPLAY_MAX_H)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            decoded = BitmapFactory.decodeFile(src.absolutePath, opts) ?: return Pair(false, false)

            var work: Bitmap = decoded
            if (rotation != 0) {
                val m = Matrix().apply { postRotate(rotation.toFloat()) }
                val rotated = Bitmap.createBitmap(work, 0, 0, work.width, work.height, m, true)
                if (rotated !== work) {
                    work.recycle()
                    decoded = null
                    work = rotated
                }
            }

            val dScale = min(1.0f, min(DISPLAY_MAX_W.toFloat() / work.width.toFloat(), DISPLAY_MAX_H.toFloat() / work.height.toFloat()))
            val dW = (work.width * dScale).roundToInt().coerceAtLeast(1)
            val dH = (work.height * dScale).roundToInt().coerceAtLeast(1)
            val dResized = dW < effW || dH < effH
            if (dW < work.width || dH < work.height) {
                workDisp = Bitmap.createScaledBitmap(work, dW, dH, true)
                if (workDisp !== work) {
                    work.recycle()
                    if (work === decoded) decoded = null
                    work = workDisp
                }
            } else {
                workDisp = work
            }

            if (needDisp) {
                dispOk = writeWebp(work, dispDst, DISPLAY_QUALITY, dResized, src.length())
            }
            if (needThumb) {
                val tScale = min(1.0f, min(THUMB_MAX_W.toFloat() / work.width.toFloat(), THUMB_MAX_H.toFloat() / work.height.toFloat()))
                val tW = (work.width * tScale).roundToInt().coerceAtLeast(1)
                val tH = (work.height * tScale).roundToInt().coerceAtLeast(1)
                val tResized = tW < effW || tH < effH
                workThumb = if (tW < work.width || tH < work.height) {
                    Bitmap.createScaledBitmap(work, tW, tH, true)
                } else {
                    work
                }
                thumbOk = writeWebp(workThumb, thumbDst, THUMB_QUALITY, tResized, src.length())
            }
            return Pair(dispOk, thumbOk)
        } catch (t: Throwable) {
            Log.w(TAG, "variant ${src.name}: ${t.message}")
            return Pair(dispOk, thumbOk)
        } finally {
            try { if (workThumb != null && workThumb !== workDisp && !workThumb.isRecycled) workThumb.recycle() } catch (_: Throwable) {}
            try { if (workDisp != null && workDisp !== decoded && !workDisp.isRecycled) workDisp.recycle() } catch (_: Throwable) {}
            try { if (decoded != null && !decoded.isRecycled) decoded.recycle() } catch (_: Throwable) {}
        }
    }

    @Suppress("DEPRECATION")
    private fun writeWebp(
        bmp: Bitmap,
        dst: File,
        quality: Int,
        resizedPixels: Boolean,
        origSizeBytes: Long,
    ): Boolean {
        val baos = ByteArrayOutputStream(64 * 1024)
        if (!bmp.compress(Bitmap.CompressFormat.WEBP, quality, baos)) {
            return false
        }
        val bytes = baos.toByteArray()
        if (bytes.isEmpty()) {
            return false
        }
        // Never store a cache file that is larger than the original when pixels didn't shrink.
        if (!resizedPixels && bytes.size.toLong() >= origSizeBytes) {
            return false
        }
        val tmp = File(dst.parentFile, "${dst.name}.tmp")
        FileOutputStream(tmp).use { fos ->
            fos.write(bytes)
            fos.flush()
        }
        if (dst.exists()) {
            dst.delete()
        }
        return tmp.renameTo(dst)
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
}
