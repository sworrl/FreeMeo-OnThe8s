package com.falcontechnix.freemeolink

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import androidx.exifinterface.media.ExifInterface

/**
 * Foreground service that transfers photos to a frame in the background.
 * Survives screen-off, app switch, and task recents swipe.
 */
class PhotoTransferService : Service() {

    companion object {
        private const val CHANNEL_ID = "photo_transfer"
        private const val NOTIFICATION_ID = 9001
        const val ACTION_START = "com.falcontechnix.freemeolink.TRANSFER_START"
        const val ACTION_CANCEL = "com.falcontechnix.freemeolink.TRANSFER_CANCEL"
        const val EXTRA_URIS = "uris"
        const val EXTRA_FRAME_ID = "frame_id"

        // Broadcast progress back to the Activity
        const val BROADCAST_PROGRESS = "com.falcontechnix.freemeolink.TRANSFER_PROGRESS"
        const val BROADCAST_DONE = "com.falcontechnix.freemeolink.TRANSFER_DONE"
        const val EXTRA_SENT = "sent"
        const val EXTRA_FAILED = "failed"
        const val EXTRA_SKIPPED = "skipped"
        const val EXTRA_TOTAL = "total"
        const val EXTRA_CURRENT = "current"
        const val EXTRA_START_TIME_MS = "start_time_ms"
        const val EXTRA_CURRENT_NAME = "current_name"
        const val EXTRA_BYTES_SENT = "bytes_sent"
        const val EXTRA_BYTES_TOTAL = "bytes_total"

        /** Upper bound on progress broadcasts per photo; 64KB chunks on WiFi would otherwise spam. */
        private const val PROGRESS_THROTTLE_MS = 80L

        @Volatile var isRunning = false
            private set
    }

    @Volatile private var cancelled = false
    private var transferThread: Thread? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancelled = true
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val uriStrings = intent.getStringArrayListExtra(EXTRA_URIS)
                    ?: intent.getStringArrayExtra(EXTRA_URIS)?.let { ArrayList(it.toList()) }
                    ?: run { stopSelf(); return START_NOT_STICKY }
                val frameId = intent.getStringExtra(EXTRA_FRAME_ID) ?: run {
                    stopSelf(); return START_NOT_STICKY
                }
                val uris = uriStrings.map { Uri.parse(it) }

                val frameLibrary = FrameStore.load(this)
                val target = frameLibrary.frames.firstOrNull { it.id == frameId } ?: run {
                    stopSelf(); return START_NOT_STICKY
                }

                startForeground(NOTIFICATION_ID, buildNotification("Preparing photos...", 0, uris.size))
                isRunning = true
                cancelled = false

                transferThread = Thread {
                    runTransfer(uris, target)
                    isRunning = false
                    stopForeground(true)
                    stopSelf()
                }
                transferThread?.start()
            }
        }
        return START_NOT_STICKY
    }

    private fun runTransfer(uris: List<Uri>, target: FrameProfile) {
        val items = uris.map { uri ->
            val fp = UploadHistory.fingerprint(contentResolver, uri)
            Triple(uri, fp, fp != null && UploadHistory.alreadySent(this, target.id, fp))
        }
        val newItems = items.filter { !it.third }
        val skipped  = items.size - newItems.size
        val total    = newItems.size

        if (total == 0) {
            broadcastDone(0, 0, skipped, 0L)
            return
        }

        val startMs = System.currentTimeMillis()

        // Tell frame how many photos are coming
        runCatching {
            val body = """{"total":$total}""".toByteArray(Charsets.UTF_8)
            (java.net.URL("http://${target.host}:${target.port}/api/photos/batch_start")
                .openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "POST"; doOutput = true
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 3_000; readTimeout = 3_000
                outputStream.use { it.write(body) }
                responseCode; disconnect()
            }
        }

        val exifMode = when (getSharedPreferences("freemeo_link", MODE_PRIVATE)
            .getString("exif_mode", "location_date")) {
            "strip_all" -> ExifMode.STRIP_ALL
            "full"      -> ExifMode.FULL
            else        -> ExifMode.LOCATION_DATE
        }
        val hasSecret = PairingStore.hasSharedSecret(this, target.id)

        var sent = 0; var failed = 0
        var lastProgressMs = 0L

        newItems.forEachIndexed { index, (uri, fp, _) ->
            if (cancelled) { broadcastDone(sent, failed, skipped, startMs); return }

            val photoName = fp?.substringBeforeLast('|') ?: "photo ${index + 1}"
            updateNotification("Sending ${index + 1} of $total…", index, total)
            broadcastProgress(index, total, sent, failed, skipped, startMs, photoName)

            val result = runCatching {
                FrameApiClient.upload(
                    contentResolver = contentResolver,
                    uri = uri,
                    target = target,
                    context = this,
                    authHeaderFactory = if (hasSecret) {
                        { bodyBytes ->
                            PairingClient.buildSignedHeaders(
                                context = this, profile = target,
                                method = "POST", path = "/api/photos/upload",
                                bodyBytes = bodyBytes, action = "photo_upload",
                            )
                        }
                    } else null,
                    exifMode = exifMode,
                    onProgress = { bytesSent, bytesTotal ->
                        val now = System.currentTimeMillis()
                        if (now - lastProgressMs >= PROGRESS_THROTTLE_MS || bytesSent >= bytesTotal) {
                            lastProgressMs = now
                            broadcastProgress(
                                index, total, sent, failed, skipped, startMs, photoName,
                                bytesSent, bytesTotal,
                            )
                        }
                    },
                )
            }.getOrDefault(FrameUploadResult(success = false, deliveredVia = "direct", error = "Upload failed"))

            if (result.success) {
                sent++
                if (fp != null) UploadHistory.recordSent(this, target.id, fp, result.filename)
            } else {
                failed++
            }
        }

        updateNotification("Syncing GPS…", total, total)
        syncAllGps(target)
        updateNotification("Done — $sent sent", total, total)
        broadcastDone(sent, failed, skipped, startMs)
    }

    /**
     * For every uploaded photo that has a known frame filename and a GPS-bearing original
     * still on the phone, POST the coordinates to the frame's /api/photos/gps endpoint.
     * Silently skips photos with no GPS (nothing to sync).
     */
    private fun syncAllGps(target: FrameProfile) {
        val mapping = UploadHistory.getFingerprintFilenameMap(this, target.id)
        if (mapping.isEmpty()) return

        // Build MediaStore lookup: display_name -> List<(size, Uri)>
        val cursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
            ),
            null, null, null,
        ) ?: return

        data class LocalPhoto(val uri: Uri, val size: Long)
        val localByFp = mutableMapOf<String, LocalPhoto>()
        cursor.use {
            val idCol   = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val sizeCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            while (it.moveToNext()) {
                val name = it.getString(nameCol) ?: continue
                val size = it.getLong(sizeCol)
                val uri  = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, it.getLong(idCol).toString()
                )
                localByFp["$name|$size"] = LocalPhoto(uri, size)
            }
        }

        for ((fp, frameFilename) in mapping) {
            val local = localByFp[fp] ?: continue
            runCatching {
                contentResolver.openInputStream(local.uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    val latDms  = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE)  ?: return@runCatching
                    val latRef  = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF) ?: return@runCatching
                    val lonDms  = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE) ?: return@runCatching
                    val lonRef  = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF) ?: return@runCatching
                    FrameApiClient.postGps(target, frameFilename, latDms, latRef, lonDms, lonRef)
                }
            }
        }
    }

    private fun broadcastProgress(
        current: Int, total: Int, sent: Int, failed: Int, skipped: Int,
        startMs: Long, currentName: String,
        bytesSent: Long = 0L, bytesTotal: Long = 0L,
    ) {
        sendBroadcast(Intent(BROADCAST_PROGRESS).apply {
            putExtra(EXTRA_CURRENT, current)
            putExtra(EXTRA_TOTAL, total)
            putExtra(EXTRA_SENT, sent)
            putExtra(EXTRA_FAILED, failed)
            putExtra(EXTRA_SKIPPED, skipped)
            putExtra(EXTRA_START_TIME_MS, startMs)
            putExtra(EXTRA_CURRENT_NAME, currentName)
            putExtra(EXTRA_BYTES_SENT, bytesSent)
            putExtra(EXTRA_BYTES_TOTAL, bytesTotal)
        })
    }

    private fun broadcastDone(sent: Int, failed: Int, skipped: Int, startMs: Long) {
        sendBroadcast(Intent(BROADCAST_DONE).apply {
            putExtra(EXTRA_SENT, sent)
            putExtra(EXTRA_FAILED, failed)
            putExtra(EXTRA_SKIPPED, skipped)
            putExtra(EXTRA_START_TIME_MS, startMs)
        })
    }

    private fun buildNotification(text: String, progress: Int, max: Int): Notification {
        val cancelIntent = Intent(this, PhotoTransferService::class.java).apply {
            action = ACTION_CANCEL
        }
        val cancelPi = PendingIntent.getService(
            this, 0, cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_upload)
            .setContentTitle("Freemeo Link")
            .setContentText(text)
            .setProgress(max, progress, false)
            .setOngoing(true)
            .setContentIntent(openPi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelPi)
            .build()
    }

    private fun updateNotification(text: String, progress: Int, max: Int) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(text, progress, max))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Photo Transfer",
                NotificationManager.IMPORTANCE_LOW,
            ).apply { description = "Photo upload progress" }
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }
}
