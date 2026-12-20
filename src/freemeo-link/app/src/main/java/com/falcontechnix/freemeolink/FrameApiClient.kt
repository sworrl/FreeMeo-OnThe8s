package com.falcontechnix.freemeolink

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class FrameProbeResult(
    val host: String,
    val port: Int,
    val reachable: Boolean,
    val version: String? = null,
    val temp: String? = null,
    val city: String? = null,
    val deviceId: String? = null,
    val error: String? = null,
)

data class FrameUploadResult(
    val success: Boolean,
    val deliveredVia: String,
    val filename: String? = null,
    val error: String? = null,
)

data class FrameActionResult(
    val success: Boolean,
    val message: String? = null,
    val code: Int? = null,
    val error: String? = null,
)

data class FrameStatusSnapshot(
    val version: String? = null,
    val mode: String? = null,
    val running: Boolean = false,
    val nightMode: Boolean = false,
    val temp: String? = null,
    val condition: String? = null,
    val city: String? = null,
    val state: String? = null,
    val engine: String? = null,
)

enum class ExifMode { STRIP_ALL, LOCATION_DATE, FULL }

object FrameApiClient {

    private const val CONNECT_TIMEOUT_MS = 1_200
    private const val READ_TIMEOUT_MS = 1_500
    private const val CONTROL_CONNECT_TIMEOUT_MS = 4_000
    private const val CONTROL_READ_TIMEOUT_MS = 6_000
    private const val UPLOAD_CONNECT_TIMEOUT_MS = 10_000
    private const val UPLOAD_READ_TIMEOUT_MS = 30_000
    private const val UPLOAD_CHUNK_BYTES = 65_536
    private const val RELAY_BASE_URL = "https://falcontechnix.com/onthe8s/api.php"
    private const val WEBP_QUALITY = 95
    private const val SHELL_READ_TIMEOUT_MS = 60_000
    private const val APK_READ_TIMEOUT_MS = 120_000

    // EXIF tags preserved per mode
    private val GPS_TAGS = listOf(
        ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_SPEED, ExifInterface.TAG_GPS_SPEED_REF,
        ExifInterface.TAG_GPS_TIMESTAMP, ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_TRACK, ExifInterface.TAG_GPS_TRACK_REF,
        ExifInterface.TAG_GPS_IMG_DIRECTION, ExifInterface.TAG_GPS_IMG_DIRECTION_REF,
        ExifInterface.TAG_GPS_DOP, ExifInterface.TAG_GPS_MEASURE_MODE,
    )
    private val DATETIME_TAGS = listOf(
        ExifInterface.TAG_DATETIME, ExifInterface.TAG_DATETIME_ORIGINAL,
        ExifInterface.TAG_OFFSET_TIME, ExifInterface.TAG_OFFSET_TIME_ORIGINAL,
        ExifInterface.TAG_SUBSEC_TIME, ExifInterface.TAG_SUBSEC_TIME_ORIGINAL,
    )
    private val CAMERA_TAGS = listOf(
        ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL,
        ExifInterface.TAG_LENS_MAKE, ExifInterface.TAG_LENS_MODEL,
        ExifInterface.TAG_EXPOSURE_TIME, ExifInterface.TAG_F_NUMBER,
        ExifInterface.TAG_ISO_SPEED_RATINGS, ExifInterface.TAG_FOCAL_LENGTH,
        ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, ExifInterface.TAG_FLASH,
        ExifInterface.TAG_WHITE_BALANCE, ExifInterface.TAG_EXPOSURE_MODE,
        ExifInterface.TAG_METERING_MODE, ExifInterface.TAG_SCENE_CAPTURE_TYPE,
        ExifInterface.TAG_SOFTWARE, ExifInterface.TAG_DIGITAL_ZOOM_RATIO,
        ExifInterface.TAG_EXPOSURE_BIAS_VALUE, ExifInterface.TAG_SHUTTER_SPEED_VALUE,
        ExifInterface.TAG_APERTURE_VALUE, ExifInterface.TAG_SATURATION,
        ExifInterface.TAG_SHARPNESS, ExifInterface.TAG_CONTRAST,
        ExifInterface.TAG_ARTIST, ExifInterface.TAG_COPYRIGHT,
    )

    data class ShellResult(val exitCode: Int, val stdout: String, val stderr: String)

    data class FrameoStatusResult(
        val installed: Boolean, val version: String?, val enabled: Boolean,
        val sandboxActive: Boolean, val photoCount: Int,
    )

    fun executeShell(target: FrameProfile, command: String, root: Boolean = true): ShellResult {
        val body = JSONObject().apply {
            put("command", command)
            put("root", root)
        }.toString().toByteArray(Charsets.UTF_8)
        val conn = (URL("http://${target.host}:${target.port}/api/system/shell").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            connectTimeout = CONTROL_CONNECT_TIMEOUT_MS
            readTimeout = SHELL_READ_TIMEOUT_MS
            doOutput = true
        }
        return try {
            conn.outputStream.use { it.write(body) }
            val code = conn.responseCode
            val json = JSONObject(readBody(conn, code))
            ShellResult(json.optInt("exitCode", -1), json.optString("stdout", ""), json.optString("stderr", ""))
        } catch (e: Exception) {
            ShellResult(-1, "", e.message ?: "Connection failed")
        } finally { conn.disconnect() }
    }

    fun uploadApk(
        contentResolver: ContentResolver, uri: Uri, target: FrameProfile,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): FrameActionResult {
        val size = try {
            contentResolver.query(uri, arrayOf(android.provider.MediaStore.MediaColumns.SIZE), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getLong(0) else -1L } ?: -1L
        } catch (_: Exception) { -1L }

        val conn = (URL("http://${target.host}:${target.port}/api/system/install").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/vnd.android.package-archive")
            connectTimeout = UPLOAD_CONNECT_TIMEOUT_MS
            readTimeout = APK_READ_TIMEOUT_MS
            doOutput = true
            if (size > 0) setFixedLengthStreamingMode(size) else setChunkedStreamingMode(65536)
        }
        return try {
            val input = contentResolver.openInputStream(uri) ?: return FrameActionResult(false, error = "Cannot open APK")
            val output = conn.outputStream
            val buf = ByteArray(65536)
            var sent = 0L
            input.use { inp ->
                output.use { out ->
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        sent += n
                        onProgress?.invoke(sent, if (size > 0) size else sent)
                    }
                }
            }
            val code = conn.responseCode
            val body = readBody(conn, code)
            val json = runCatching { JSONObject(body) }.getOrNull()
            if (code in 200..299) {
                FrameActionResult(true, message = json?.optString("message") ?: "Installed", code = code)
            } else {
                FrameActionResult(false, error = json?.optString("error") ?: "HTTP $code", code = code)
            }
        } catch (e: Exception) {
            FrameActionResult(false, error = e.message ?: "Upload failed")
        } finally { conn.disconnect() }
    }

    fun toggleAdbWifi(target: FrameProfile, enable: Boolean): FrameActionResult {
        val body = """{"enable":$enable}""".toByteArray(Charsets.UTF_8)
        return postAction(target, "/api/system/adb-wifi", body, "application/json")
    }

    fun fetchFrameoStatus(target: FrameProfile): FrameoStatusResult? {
        val conn = openControlConnection(target, "/api/frameo/status", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            val json = JSONObject(readBody(conn, code))
            FrameoStatusResult(
                installed = json.optBoolean("installed", false),
                version = json.optString("version", "").ifBlank { null },
                enabled = json.optBoolean("enabled", false),
                sandboxActive = json.optBoolean("sandboxActive", false),
                photoCount = json.optInt("photoCount", 0),
            )
        } catch (_: Exception) { null } finally { conn.disconnect() }
    }

    fun frameoEnable(target: FrameProfile) = postAction(target, "/api/frameo/enable")
    fun frameoDisable(target: FrameProfile) = postAction(target, "/api/frameo/disable")

    fun probe(host: String, port: Int): FrameProbeResult {
        val sanitizedHost = host.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        val url = URL("http://$sanitizedHost:$port/api/status")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
        }
        return try {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            FrameProbeResult(
                host = sanitizedHost,
                port = port,
                reachable = true,
                version = json.optString("version", "").ifBlank { null },
                temp = json.optString("temp", "").ifBlank { null },
                city = json.optString("city", "").ifBlank { null },
                deviceId = json.optString("deviceId", "").ifBlank { null },
            )
        } catch (e: Exception) {
            FrameProbeResult(
                host = sanitizedHost,
                port = port,
                reachable = false,
                error = e.message ?: "connection failed",
            )
        } finally {
            conn.disconnect()
        }
    }

    fun fetchStatus(target: FrameProfile): FrameStatusSnapshot? {
        val conn = openControlConnection(target, "/api/status", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            val json = JSONObject(readBody(conn, code))
            FrameStatusSnapshot(
                version = json.optString("version", "").ifBlank { null },
                mode = json.optString("mode", "").ifBlank { null },
                running = json.optBoolean("running", false),
                nightMode = json.optBoolean("nightMode", false),
                temp = json.optString("temp", "").ifBlank { null },
                condition = json.optString("condition", "").ifBlank { null },
                city = json.optString("city", "").ifBlank { null },
                state = json.optString("state", "").ifBlank { null },
                engine = json.optString("engine", "").ifBlank { null },
            )
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    fun fetchConfig(target: FrameProfile): JSONObject? {
        val conn = openControlConnection(target, "/api/config", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            JSONObject(readBody(conn, code))
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    data class FramePhoto(val name: String, val size: Long, val source: String, val modified: Long)

    fun fetchPhotoList(target: FrameProfile): List<FramePhoto> {
        val conn = openControlConnection(target, "/api/photos/list", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return emptyList()
            val json = JSONObject(readBody(conn, code))
            val arr = json.optJSONArray("photos") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val p = arr.getJSONObject(i)
                    add(FramePhoto(
                        name = p.optString("name"),
                        size = p.optLong("size"),
                        source = p.optString("source"),
                        modified = p.optLong("modified"),
                    ))
                }
            }
        } catch (_: Exception) { emptyList() } finally { conn.disconnect() }
    }

    fun deletePhoto(target: FrameProfile, filename: String): FrameActionResult {
        val body = JSONObject().apply { put("filename", filename) }.toString().toByteArray()
        return postAction(target, "/api/photos/delete", body, "application/json")
    }

    fun postGps(
        target: FrameProfile,
        filename: String,
        latDms: String, latRef: String,
        lonDms: String, lonRef: String,
    ): FrameActionResult {
        val body = JSONObject().apply {
            put("filename", filename)
            put("lat", latDms); put("lat_ref", latRef)
            put("lon", lonDms); put("lon_ref", lonRef)
        }.toString().toByteArray(Charsets.UTF_8)
        return postAction(target, "/api/photos/gps", body, "application/json")
    }

    fun fetchFrame(target: FrameProfile): android.graphics.Bitmap? {
        val conn = openControlConnection(target, "/api/frame", "GET").apply {
            readTimeout = UPLOAD_READ_TIMEOUT_MS
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            android.graphics.BitmapFactory.decodeStream(conn.inputStream)
        } catch (_: Exception) { null } finally { conn.disconnect() }
    }

    fun fetchSettings(target: FrameProfile): JSONObject? {
        val conn = openControlConnection(target, "/api/settings/get", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            JSONObject(readBody(conn, code))
        } catch (_: Exception) { null } finally { conn.disconnect() }
    }

    fun fetchAndroidSettings(target: FrameProfile): JSONObject? {
        val conn = openControlConnection(target, "/api/settings/android", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            JSONObject(readBody(conn, code))
        } catch (_: Exception) { null } finally { conn.disconnect() }
    }

    fun setSettings(target: FrameProfile, settings: Map<String, String>): Boolean {
        val body = JSONObject(settings).toString().toByteArray(Charsets.UTF_8)
        val result = postAction(target, "/api/settings/set", body, "application/json")
        return result.success
    }

    fun fetchSystemInfo(target: FrameProfile): JSONObject? {
        val conn = openControlConnection(target, "/api/system/info", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            JSONObject(readBody(conn, code))
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    fun fetchScreens(target: FrameProfile): List<String> {
        val conn = openControlConnection(target, "/api/screens", "GET")
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return emptyList()
            val json = JSONObject(readBody(conn, code))
            val array = json.optJSONArray("screens") ?: JSONArray()
            buildList {
                for (index in 0 until array.length()) {
                    val name = array.optString(index)
                    if (name.isNotBlank()) add(name)
                }
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            conn.disconnect()
        }
    }

    fun postAction(target: FrameProfile, path: String, body: ByteArray = ByteArray(0), contentType: String? = null): FrameActionResult {
        val conn = openControlConnection(target, path, "POST")
        return try {
            contentType?.let { conn.setRequestProperty("Content-Type", it) }
            if (body.isNotEmpty()) {
                conn.outputStream.use { it.write(body) }
            } else {
                conn.outputStream.use { }
            }
            val code = conn.responseCode
            val responseBody = readBody(conn, code)
            val json = runCatching { JSONObject(responseBody) }.getOrNull()
            val message = json?.optString("message", "")?.ifBlank { null }
            val error = json?.optString("error", "")?.ifBlank { null }
                ?: responseBody.ifBlank { null }
            if (code in 200..299) {
                FrameActionResult(
                    success = true,
                    message = message ?: "OK",
                    code = code,
                )
            } else {
                FrameActionResult(
                    success = false,
                    message = message,
                    code = code,
                    error = error ?: "HTTP $code",
                )
            }
        } catch (e: Exception) {
            FrameActionResult(
                success = false,
                error = e.message ?: "Request failed",
            )
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Upload [uri] to [target] as WebP. All photos are always re-encoded so
     * filenames are randomised and format is consistent.
     *
     * [exifMode] controls what metadata survives the re-encode:
     *   STRIP_ALL     — no user EXIF; only the internal upload timestamp is kept
     *   LOCATION_DATE — GPS + original date/time (default)
     *   FULL          — GPS + date + camera make/model/settings
     *
     * The upload timestamp (when the photo arrived on the frame) is always
     * written to TAG_DATETIME_DIGITIZED regardless of mode.
     */
    fun upload(
        contentResolver: ContentResolver,
        uri: Uri,
        target: FrameProfile,
        context: Context? = null,
        authHeaderFactory: ((ByteArray) -> Map<String, String>?)? = null,
        exifMode: ExifMode = ExifMode.LOCATION_DATE,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): FrameUploadResult {
        // 1. Extract source EXIF before decode (Bitmap strips everything).
        val srcTags = mutableMapOf<String, String>()
        if (exifMode != ExifMode.STRIP_ALL) {
            runCatching {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    val tagsToRead = GPS_TAGS + DATETIME_TAGS +
                        if (exifMode == ExifMode.FULL) CAMERA_TAGS else emptyList()
                    for (tag in tagsToRead) {
                        exif.getAttribute(tag)?.let { srcTags[tag] = it }
                    }
                }
            }
        }

        // 2. Decode — downsample if very large to avoid OOM (frame is 1280×800).
        val bitmap = try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            var sampleSize = 1
            if (opts.outWidth > 2560 || opts.outHeight > 1600) {
                val halfW = opts.outWidth / 2; val halfH = opts.outHeight / 2
                while (halfW / sampleSize >= 2560 && halfH / sampleSize >= 1600) sampleSize *= 2
            }
            contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                })
            }
        } catch (_: OutOfMemoryError) {
            return FrameUploadResult(false, "direct", error = "Photo too large to decode")
        } ?: return FrameUploadResult(false, "direct", error = "Could not decode image")

        // 3. Compress to WebP.
        var payload = try {
            ByteArrayOutputStream().use { out ->
                val fmt = if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY
                          else @Suppress("DEPRECATION") Bitmap.CompressFormat.WEBP
                bitmap.compress(fmt, WEBP_QUALITY, out)
                out.toByteArray()
            }
        } catch (_: OutOfMemoryError) {
            bitmap.recycle()
            return FrameUploadResult(false, "direct", error = "Photo too large to compress")
        }
        bitmap.recycle()

        // 4. Re-inject EXIF into the WebP via a temp file.
        //    Always writes the upload timestamp (TAG_DATETIME_DIGITIZED).
        //    Also copies source tags when context is available.
        //    Explicitly null GPS tags when source has none — WebP saveAttributes()
        //    otherwise creates a GPS IFD filled with zeros that looks like real data.
        if (context != null) {
            runCatching {
                val tmp = File(context.cacheDir, "fm_upload_${System.currentTimeMillis()}.webp")
                try {
                    tmp.writeBytes(payload)
                    ExifInterface(tmp.absolutePath).apply {
                        val uploadTime = java.text.SimpleDateFormat(
                            "yyyy:MM:dd HH:mm:ss", java.util.Locale.US
                        ).format(java.util.Date())
                        setAttribute(ExifInterface.TAG_DATETIME_DIGITIZED, uploadTime)
                        for ((tag, value) in srcTags) setAttribute(tag, value)
                        if (GPS_TAGS.none { srcTags.containsKey(it) }) {
                            for (tag in GPS_TAGS) setAttribute(tag, null)
                        }
                        saveAttributes()
                    }
                    payload = tmp.readBytes()
                } finally { tmp.delete() }
            }
        }

        // 5. Internal filename — opaque, not derived from the original.
        val filename = "ph_${System.currentTimeMillis()}_${
            java.util.UUID.randomUUID().toString().replace("-", "").take(8)
        }.webp"

        // Extract GPS for sidecar header — more reliable than WebP EXIF on older Android.
        val gpsLat = srcTags[ExifInterface.TAG_GPS_LATITUDE]
        val gpsLatRef = srcTags[ExifInterface.TAG_GPS_LATITUDE_REF]
        val gpsLon = srcTags[ExifInterface.TAG_GPS_LONGITUDE]
        val gpsLonRef = srcTags[ExifInterface.TAG_GPS_LONGITUDE_REF]
        val extraHeaders = if (gpsLat != null && gpsLatRef != null && gpsLon != null && gpsLonRef != null) {
            mapOf(
                "X-GPS-Lat" to gpsLat,
                "X-GPS-Lat-Ref" to gpsLatRef,
                "X-GPS-Lon" to gpsLon,
                "X-GPS-Lon-Ref" to gpsLonRef,
            )
        } else emptyMap()

        return sendBytes(payload, filename, "image/webp", target, authHeaderFactory,
            extraHeaders = extraHeaders, context = context, onProgress = onProgress)
    }

    /**
     * Shared sender for any byte payload (raw original or recompressed).
     * Tries direct first, falls back to relay if `target.deviceId` is set.
     */
    private fun sendBytes(
        payload: ByteArray,
        filename: String,
        contentType: String,
        target: FrameProfile,
        authHeaderFactory: ((ByteArray) -> Map<String, String>?)? = null,
        deliveredVia: String = "direct",
        extraHeaders: Map<String, String> = emptyMap(),
        context: Context? = null,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): FrameUploadResult {
        val url = URL("http://${target.host}:${target.port}/api/photos/upload")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", contentType)
            setRequestProperty("X-Filename", filename)
            setRequestProperty("X-Upload-Source", "FreeMeo")
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            doOutput = true
            connectTimeout = UPLOAD_CONNECT_TIMEOUT_MS
            readTimeout = UPLOAD_READ_TIMEOUT_MS
            // Without a streaming mode the whole body is buffered and flushed on
            // responseCode, so onProgress would jump straight to 100%.
            setFixedLengthStreamingMode(payload.size)
            authHeaderFactory?.invoke(payload)?.orEmpty()?.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        val direct = try {
            val totalBytes = payload.size.toLong()
            conn.outputStream.use { out ->
                var written = 0
                onProgress?.invoke(0L, totalBytes)
                while (written < payload.size) {
                    val n = minOf(UPLOAD_CHUNK_BYTES, payload.size - written)
                    out.write(payload, written, n)
                    written += n
                    onProgress?.invoke(written.toLong(), totalBytes)
                }
                out.flush()
            }
            val code = conn.responseCode
            if (code in 200..299) {
                FrameUploadResult(success = true, deliveredVia = deliveredVia, filename = filename)
            } else {
                FrameUploadResult(success = false, deliveredVia = deliveredVia, filename = filename,
                    error = readErrorBody(conn, code))
            }
        } catch (e: Exception) {
            FrameUploadResult(success = false, deliveredVia = deliveredVia, filename = filename,
                error = e.message ?: "Upload failed")
        } finally { conn.disconnect() }
        if (direct.success) return direct
        val deviceId = target.deviceId
        if (deviceId.isNullOrBlank()) return direct
        return relayUpload(payload, filename, deviceId, direct.error, context)
    }

    private fun relayUpload(
        payload: ByteArray,
        filename: String,
        deviceId: String,
        directError: String?,
        context: Context? = null,
    ): FrameUploadResult {
        val encodedTarget = java.net.URLEncoder.encode(deviceId, "UTF-8")
        val encodedFilename = java.net.URLEncoder.encode(filename, "UTF-8")
        val relayUrl = "$RELAY_BASE_URL?action=photo_relay_upload&target=$encodedTarget&filename=$encodedFilename"

        val authHeaders = context?.let { ctx ->
            FalconRegistrationManager(ctx).buildV2Headers("POST", "/onthe8s/api.php", payload, "photo_relay_upload")
        }

        return try {
            val url = URL(relayUrl)
            val rconn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = UPLOAD_CONNECT_TIMEOUT_MS
                readTimeout = UPLOAD_READ_TIMEOUT_MS
                setRequestProperty("Content-Type", "image/webp")
                setFixedLengthStreamingMode(payload.size)
                authHeaders?.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            try {
                rconn.outputStream.use { it.write(payload) }
                val code = rconn.responseCode
                if (code in 200..299) {
                    FrameUploadResult(success = true, deliveredVia = "relay", filename = filename)
                } else {
                    val body = readErrorBody(rconn, code)
                    FrameUploadResult(
                        success = false,
                        deliveredVia = "relay",
                        filename = filename,
                        error = "direct: ${directError ?: "?"} | relay HTTP $code: $body",
                    )
                }
            } finally {
                rconn.disconnect()
            }
        } catch (e: Exception) {
            FrameUploadResult(
                success = false,
                deliveredVia = "relay",
                filename = filename,
                error = "direct: ${directError ?: "?"} | relay: ${e.message ?: "failed"}",
            )
        }
    }

    private fun resolveFilename(contentResolver: ContentResolver, uri: Uri): String {
        try {
            contentResolver.query(uri, arrayOf(android.provider.MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val name = cursor.getString(0)
                        if (!name.isNullOrBlank()) {
                            return name.substringBeforeLast('.', name) + ".webp"
                        }
                    }
                }
        } catch (_: Exception) {
        }
        return "photo_${System.currentTimeMillis()}.webp"
    }

    private fun readErrorBody(conn: HttpURLConnection, code: Int): String {
        return try {
            val stream = if (code >= 400) conn.errorStream ?: conn.inputStream else conn.inputStream
            stream.bufferedReader().use { it.readText() }.ifBlank { "HTTP $code" }
        } catch (_: Exception) {
            "HTTP $code"
        }
    }

    private fun openControlConnection(target: FrameProfile, path: String, method: String): HttpURLConnection {
        return (URL("http://${target.host}:${target.port}$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONTROL_CONNECT_TIMEOUT_MS
            readTimeout = CONTROL_READ_TIMEOUT_MS
            doInput = true
            doOutput = method != "GET"
        }
    }

    private fun readBody(conn: HttpURLConnection, code: Int): String {
        return try {
            val stream = if (code >= 400) conn.errorStream ?: conn.inputStream else conn.inputStream
            stream.bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            ""
        }
    }
}
