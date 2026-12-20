package com.falcontechnix.freemeolink

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Base64
import com.google.crypto.tink.subtle.Hex
import com.google.crypto.tink.subtle.X25519
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class FalconRegistrationManager(private val context: Context) {

    companion object {
        private const val BASE_URL = "https://falcontechnix.com/onthe8s/api.php"
        private const val PREFS = "freemeo_falcon_v2"
        private const val KEY_DEVICE_PUB = "device_pub"
        private const val KEY_SERVER_PUB = "server_pub"
        private const val KEY_ROOT_KEY_VERSION = "root_key_version"
        private const val KEY_LAST_OK_AT = "last_ok_at"
        private const val KEY_LAST_ERROR = "last_error"
        private const val KEY_COUNTER = "ote_v2_counter"
        private const val SECURE_KEY_DEVICE_PRIV = "freemeo_falcon_device_priv"
        private const val CONNECT_TIMEOUT = 8_000
        private const val READ_TIMEOUT = 8_000
    }

    data class Status(
        val registered: Boolean,
        val deviceId: String,
        val rootKeyVersion: Int?,
        val checkedAt: Long,
        val message: String,
    )

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun getCachedStatus(): Status {
        val okAt = prefs.getLong(KEY_LAST_OK_AT, 0L)
        val rootKeyVersion = prefs.getInt(KEY_ROOT_KEY_VERSION, 0).takeIf { it > 0 }
        val lastError = prefs.getString(KEY_LAST_ERROR, null)
        return if (okAt > 0L && rootKeyVersion != null) {
            Status(
                registered = true,
                deviceId = getDeviceId(),
                rootKeyVersion = rootKeyVersion,
                checkedAt = okAt,
                message = "Registered with Falcon v2 (root v$rootKeyVersion)",
            )
        } else {
            Status(
                registered = false,
                deviceId = getDeviceId(),
                rootKeyVersion = null,
                checkedAt = 0L,
                message = lastError ?: "Falcon API not checked yet",
            )
        }
    }

    @Synchronized
    fun checkRegistration(): Status {
        val devicePrivate = getOrCreateDevicePrivate()
        val devicePubHex = getOrCreateDevicePub(devicePrivate)
        val body = JSONObject().apply {
            put("action", "register_v2")
            put("device_id", getDeviceId())
            put("device_pub", devicePubHex)
            put("device_model", Build.MODEL ?: "unknown")
            put("os_version", Build.VERSION.RELEASE ?: "unknown")
            put("app_version", BuildConfig.VERSION_NAME)
        }

        return try {
            val response = executePost(
                url = BASE_URL,
                body = body.toString(),
                headers = buildRegistrationHeaders(devicePubHex),
            )
            if (response.code !in 200..299) {
                val message = "Falcon registration failed (${response.code})"
                prefs.edit().putString(KEY_LAST_ERROR, message).apply()
                Status(false, getDeviceId(), null, System.currentTimeMillis(), message)
            } else {
                val json = JSONObject(response.body)
                if (json.optString("status") != "ok") {
                    val message = json.optString("message", "Falcon API returned a non-ok response")
                    prefs.edit().putString(KEY_LAST_ERROR, message).apply()
                    Status(false, getDeviceId(), null, System.currentTimeMillis(), message)
                } else {
                    val rootKeyVersion = json.optInt("root_key_version", 0)
                    val serverPub = json.optString("server_pub", "")
                    val checkedAt = System.currentTimeMillis()
                    prefs.edit()
                        .putString(KEY_SERVER_PUB, serverPub)
                        .putInt(KEY_ROOT_KEY_VERSION, rootKeyVersion)
                        .putLong(KEY_LAST_OK_AT, checkedAt)
                        .remove(KEY_LAST_ERROR)
                        .apply()
                    Status(
                        registered = true,
                        deviceId = getDeviceId(),
                        rootKeyVersion = rootKeyVersion.takeIf { it > 0 },
                        checkedAt = checkedAt,
                        message = "Falcon registration ok — relay auth is ready",
                    )
                }
            }
        } catch (e: Exception) {
            val message = "Falcon unreachable: ${e.message ?: "network error"}"
            prefs.edit().putString(KEY_LAST_ERROR, message).apply()
            Status(false, getDeviceId(), null, System.currentTimeMillis(), message)
        }
    }

    private data class HttpResult(val code: Int, val body: String)

    private fun executePost(url: String, body: String, headers: Map<String, String>): HttpResult {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT
            readTimeout = READ_TIMEOUT
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            headers.forEach { (key, value) -> setRequestProperty(key, value) }
        }
        return try {
            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(body)
                writer.flush()
            }
            HttpResult(conn.responseCode, readResponseBody(conn, conn.responseCode))
        } finally {
            conn.disconnect()
        }
    }

    private fun readResponseBody(conn: HttpURLConnection, code: Int): String {
        return try {
            val stream = if (code >= 400) conn.errorStream ?: conn.inputStream else conn.inputStream
            BufferedReader(InputStreamReader(stream)).use { it.readText() }
        } catch (_: Exception) {
            ""
        }
    }

    private fun buildRegistrationHeaders(devicePubHex: String): Map<String, String> {
        val timestamp = (System.currentTimeMillis() / 1000L).toString()
        val payload = "register_v2|${getDeviceId()}|$devicePubHex|$timestamp".toByteArray(Charsets.UTF_8)
        val certHash = getAppSigningCertHash().toByteArray(Charsets.UTF_8)
        val signature = hmacSha256Hex(certHash, payload)
        return mapOf(
            "X-OTE-Reg-Signature" to signature,
            "X-OTE-Reg-Timestamp" to timestamp,
        )
    }

    private fun getOrCreateDevicePrivate(): ByteArray {
        val existing = SecurePrefs.getSecure(context, SECURE_KEY_DEVICE_PRIV)
        if (!existing.isNullOrBlank()) return Hex.decode(existing)
        val generated = X25519.generatePrivateKey()
        SecurePrefs.putSecure(context, SECURE_KEY_DEVICE_PRIV, Hex.encode(generated))
        return generated
    }

    private fun getOrCreateDevicePub(devicePrivate: ByteArray): String {
        val existing = prefs.getString(KEY_DEVICE_PUB, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = Hex.encode(X25519.publicFromPrivate(devicePrivate))
        prefs.edit().putString(KEY_DEVICE_PUB, generated).apply()
        return generated
    }

    private fun getDeviceId(): String {
        val existing = SecurePrefs.getSecure(context, "freemeo_device_id")
        if (!existing.isNullOrBlank() && existing.length >= 8) return existing
        var deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        if (deviceId.isNullOrBlank() || deviceId.length < 8) {
            deviceId = java.util.UUID.randomUUID().toString().replace("-", "")
        }
        SecurePrefs.putSecure(context, "freemeo_device_id", deviceId)
        return deviceId
    }

    @Suppress("DEPRECATION", "PackageManagerGetSignatures")
    private fun getAppSigningCertHash(): String {
        return try {
            val sigs = context.packageManager.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_SIGNATURES,
            ).signatures
            val sig = sigs?.firstOrNull() ?: return "unknown"
            Base64.encodeToString(
                MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()),
                Base64.NO_WRAP,
            )
        } catch (_: Exception) {
            "unknown"
        }
    }

    /**
     * Builds OTE v2 ECDH-ratchet auth headers for a request. Returns null if
     * registration hasn't completed (no server_pub stored yet).
     *
     * Headers: X-OTE-Device-Pub, X-OTE-Counter, X-OTE-Timestamp, X-OTE-Signature
     */
    fun buildV2Headers(method: String, path: String, bodyBytes: ByteArray, action: String): Map<String, String>? {
        val devicePubHex = prefs.getString(KEY_DEVICE_PUB, null)?.lowercase() ?: return null
        val serverPubHex = prefs.getString(KEY_SERVER_PUB, null)?.lowercase() ?: return null
        val rootKeyVersion = prefs.getInt(KEY_ROOT_KEY_VERSION, 0).takeIf { it > 0 } ?: return null
        val devicePrivHex = SecurePrefs.getSecure(context, SECURE_KEY_DEVICE_PRIV) ?: return null
        return try {
            val shared = X25519.computeSharedSecret(Hex.decode(devicePrivHex), Hex.decode(serverPubHex))
            val rootKey = hkdfSha512(shared, "ote-v2-root-v$rootKeyVersion".toByteArray(Charsets.UTF_8))
            val counter = nextV2Counter()
            val counterBE = ByteArray(4) { i -> (counter shr (24 - i * 8)).toByte() }
            val msgKey = hkdfSha512(rootKey, "ote-v2-msg-".toByteArray(Charsets.UTF_8) + counterBE)
            val bodyHashHex = MessageDigest.getInstance("SHA-512").digest(bodyBytes)
                .joinToString("") { "%02x".format(it) }
            val ts = (System.currentTimeMillis() / 1000L).toString()
            val canonical = "$method\n$path\n$bodyHashHex\n$ts\n$counter\n$action"
            val mac = Mac.getInstance("HmacSHA512")
            mac.init(SecretKeySpec(msgKey, "HmacSHA512"))
            val sig = mac.doFinal(canonical.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
            mapOf(
                "X-OTE-Device-Pub" to devicePubHex,
                "X-OTE-Counter" to counter.toString(),
                "X-OTE-Timestamp" to ts,
                "X-OTE-Signature" to sig,
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun hkdfSha512(ikm: ByteArray, info: ByteArray): ByteArray {
        // HKDF-Extract: PRK = HMAC-SHA512(salt=0x00×64, IKM)
        val mac = Mac.getInstance("HmacSHA512")
        mac.init(SecretKeySpec(ByteArray(64), "HmacSHA512"))
        val prk = mac.doFinal(ikm)
        // HKDF-Expand T(1): first and only 64-byte block
        mac.init(SecretKeySpec(prk, "HmacSHA512"))
        mac.update(info)
        mac.update(0x01.toByte())
        return mac.doFinal()
    }

    @Synchronized
    private fun nextV2Counter(): Long {
        val next = prefs.getLong(KEY_COUNTER, 0L) + 1L
        prefs.edit().putLong(KEY_COUNTER, next).commit()
        return next
    }

    private fun hmacSha256Hex(secret: ByteArray, payload: ByteArray): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret, "HmacSHA256"))
        return mac.doFinal(payload).joinToString("") { "%02x".format(it) }
    }
}
