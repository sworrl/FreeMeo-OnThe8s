package com.falcontechnix.freemeolink

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class FrameOwnership(
    val label: String,
    val allowLink: Boolean,
    val allowSendPhotos: Boolean,
    val autoSaveOnDeploy: Boolean,
) {
    MINE("My Frame", allowLink = true, allowSendPhotos = true, autoSaveOnDeploy = true),
    FAMILY("Family (Linked)", allowLink = true, allowSendPhotos = true, autoSaveOnDeploy = true),
    FRIEND("Friend (Handoff Only)", allowLink = false, allowSendPhotos = false, autoSaveOnDeploy = false);

    companion object {
        fun fromRaw(raw: String?): FrameOwnership {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MINE
        }
    }
}

data class FrameProfile(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var host: String,
    var port: Int = 8088,
    var ownership: FrameOwnership = FrameOwnership.MINE,
    var deviceId: String? = null,
    var frameId: String? = null,
    var lastVersion: String? = null,
    var lastCity: String? = null,
    var lastTemp: String? = null,
    var lastSeenAt: Long = 0L,
    var lastError: String? = null,
    var pairedAt: Long = 0L,
    var lastPairVerifiedAt: Long = 0L,
    var lastPairingError: String? = null,
    var permissions: MutableList<String> = mutableListOf(),
)

data class FrameLibrary(
    val frames: MutableList<FrameProfile> = mutableListOf(),
    var activeFrameId: String? = null,
)

object FrameStore {

    private const val PREFS = "freemeo_link"
    private const val KEY_FRAMES = "saved_frames"
    private const val KEY_ACTIVE_FRAME_ID = "active_frame_id"
    private const val LEGACY_KEY_FRAME_IP = "frame_ip"

    fun load(context: Context): FrameLibrary {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val frames = mutableListOf<FrameProfile>()
        val raw = prefs.getString(KEY_FRAMES, null)
        if (!raw.isNullOrBlank()) {
            try {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    frames += FrameProfile(
                        id = item.optString("id", UUID.randomUUID().toString()),
                        name = item.optString("name", "Frame"),
                        host = item.optString("host", ""),
                        port = item.optInt("port", 8088),
                        ownership = FrameOwnership.fromRaw(item.optString("ownership", "MINE")),
                        deviceId = item.optString("deviceId", "").ifBlank { null },
                        frameId = item.optString("frameId", "").ifBlank { null },
                        lastVersion = item.optString("lastVersion", "").ifBlank { null },
                        lastCity = item.optString("lastCity", "").ifBlank { null },
                        lastTemp = item.optString("lastTemp", "").ifBlank { null },
                        lastSeenAt = item.optLong("lastSeenAt", 0L),
                        lastError = item.optString("lastError", "").ifBlank { null },
                        pairedAt = item.optLong("pairedAt", 0L),
                        lastPairVerifiedAt = item.optLong("lastPairVerifiedAt", 0L),
                        lastPairingError = item.optString("lastPairingError", "").ifBlank { null },
                        permissions = item.optJSONArray("permissions")
                            ?.let { jsonArray ->
                                MutableList(jsonArray.length()) { index -> jsonArray.optString(index) }
                            }
                            ?.filter { it.isNotBlank() }
                            ?.toMutableList()
                            ?: mutableListOf(),
                    )
                }
            } catch (_: Exception) {
            }
        }

        migrateLegacyIpIfNeeded(prefs, frames)

        val activeId = prefs.getString(KEY_ACTIVE_FRAME_ID, null)
            ?: frames.firstOrNull()?.id
        return FrameLibrary(frames = frames, activeFrameId = activeId)
    }

    fun save(context: Context, library: FrameLibrary) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val array = JSONArray()
        library.frames.forEach { frame ->
            array.put(
                JSONObject().apply {
                    put("id", frame.id)
                    put("name", frame.name)
                    put("host", frame.host)
                    put("port", frame.port)
                    put("ownership", frame.ownership.name)
                    put("deviceId", frame.deviceId)
                    put("frameId", frame.frameId)
                    put("lastVersion", frame.lastVersion)
                    put("lastCity", frame.lastCity)
                    put("lastTemp", frame.lastTemp)
                    put("lastSeenAt", frame.lastSeenAt)
                    put("lastError", frame.lastError)
                    put("pairedAt", frame.pairedAt)
                    put("lastPairVerifiedAt", frame.lastPairVerifiedAt)
                    put("lastPairingError", frame.lastPairingError)
                    put("permissions", JSONArray(frame.permissions))
                }
            )
        }
        prefs.edit()
            .putString(KEY_FRAMES, array.toString())
            .putString(KEY_ACTIVE_FRAME_ID, library.activeFrameId)
            .apply()
    }

    private fun migrateLegacyIpIfNeeded(
        prefs: android.content.SharedPreferences,
        frames: MutableList<FrameProfile>,
    ) {
        if (frames.isNotEmpty()) return
        val legacyIp = prefs.getString(LEGACY_KEY_FRAME_IP, null)?.trim().orEmpty()
        if (legacyIp.isBlank()) return
        if (legacyIp.endsWith(".255")) {
            prefs.edit().remove(LEGACY_KEY_FRAME_IP).apply()
            return
        }
        frames += FrameProfile(
            name = "Saved Frame",
            host = legacyIp,
            port = 8088,
        )
        prefs.edit().remove(LEGACY_KEY_FRAME_IP).apply()
    }
}
