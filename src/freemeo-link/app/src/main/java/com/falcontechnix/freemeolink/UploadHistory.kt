package com.falcontechnix.freemeolink

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.MediaStore

/**
 * Tracks which photos have been uploaded to each frame.
 * Uses a fingerprint of (display_name + size) to identify photos across sessions.
 * Persists to SharedPreferences as a Set<String> per frame ID.
 */
object UploadHistory {

    private const val PREFS_NAME = "upload_history"
    private const val KEY_PREFIX = "sent_"
    private const val FILEMAP_PREFIX = "filemap_"

    /** Build a stable fingerprint for a content URI. */
    fun fingerprint(contentResolver: ContentResolver, uri: Uri): String? {
        return try {
            var name: String? = null
            var size: Long = -1
            contentResolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE),
                null, null, null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    name = cursor.getString(0)
                    size = cursor.getLong(1)
                }
            }
            if (name.isNullOrBlank()) return null
            "$name|$size"
        } catch (_: Exception) {
            null
        }
    }

    /** Check if a photo was already uploaded to a specific frame. */
    fun alreadySent(context: Context, frameId: String, fp: String): Boolean {
        return getSet(context, frameId).contains(fp)
    }

    /** Record a successful upload, optionally storing the frame filename for GPS sync. */
    fun recordSent(context: Context, frameId: String, fp: String, filename: String? = null) {
        val edit = prefs(context).edit()
        val set = getSet(context, frameId).toMutableSet()
        set.add(fp)
        edit.putStringSet(KEY_PREFIX + frameId, set)
        if (filename != null) {
            val mapSet = getFileMapSet(context, frameId).toMutableSet()
            mapSet.removeAll { it.startsWith("$fp\t") }
            mapSet.add("$fp\t$filename")
            edit.putStringSet(FILEMAP_PREFIX + frameId, mapSet)
        }
        edit.commit()
    }

    /** Returns the frame filename stored for a fingerprint, or null if not tracked. */
    fun getFilename(context: Context, frameId: String, fp: String): String? =
        getFileMapSet(context, frameId).firstOrNull { it.startsWith("$fp\t") }?.substringAfter('\t')

    /** Returns all fingerprint→frameFilename mappings for a frame. */
    fun getFingerprintFilenameMap(context: Context, frameId: String): Map<String, String> =
        getFileMapSet(context, frameId).mapNotNull { entry ->
            val tab = entry.indexOf('\t')
            if (tab < 0) null else entry.substring(0, tab) to entry.substring(tab + 1)
        }.toMap()

    /** Number of photos previously sent to a frame. */
    fun sentCount(context: Context, frameId: String): Int {
        return getSet(context, frameId).size
    }

    /** All fingerprints previously recorded for a frame. */
    fun getAllFingerprints(context: Context, frameId: String): Set<String> = getSet(context, frameId)

    /** Clear history for a frame. */
    fun clear(context: Context, frameId: String) {
        prefs(context).edit().remove(KEY_PREFIX + frameId).apply()
    }

    /** Clear all history. */
    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun getSet(context: Context, frameId: String): Set<String> =
        prefs(context).getStringSet(KEY_PREFIX + frameId, emptySet()) ?: emptySet()

    private fun getFileMapSet(context: Context, frameId: String): Set<String> =
        prefs(context).getStringSet(FILEMAP_PREFIX + frameId, emptySet()) ?: emptySet()

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
