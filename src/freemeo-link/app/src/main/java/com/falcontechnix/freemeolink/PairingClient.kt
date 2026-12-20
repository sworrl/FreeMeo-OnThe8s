package com.falcontechnix.freemeolink

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class FramePairLink(
    val pairingId: String,
    val pairingCode: String,
    val host: String,
    val port: Int,
    val frameId: String,
)

data class PairingIdentity(
    val phoneId: String,
    val phoneName: String,
    val appCertHash: String,
    val fingerprint: JSONObject,
)

data class PairingCompletion(
    val frameId: String,
    val frameName: String?,
    val permissions: List<String>,
    val sharedSecret: String,
    val identity: PairingIdentity,
)

object PairingStore {

    private const val KEY_PAIR_PHONE_ID = "freemeo_pair_phone_id"
    private const val KEY_PAIR_SECRET_PREFIX = "freemeo_pair_secret_"

    fun getOrCreatePhoneId(context: Context): String {
        val existing = SecurePrefs.getSecure(context, KEY_PAIR_PHONE_ID)
        if (!existing.isNullOrBlank()) return existing

        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        val stableSeed = buildString {
            append(androidId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString())
            append('|')
            append(Build.MANUFACTURER ?: "unknown")
            append('|')
            append(Build.MODEL ?: "unknown")
            append('|')
            append(PairingClient.getAppSigningCertHash(context))
        }
        val phoneId = PairingClient.sha512Hex(stableSeed.toByteArray(Charsets.UTF_8)).take(32)
        SecurePrefs.putSecure(context, KEY_PAIR_PHONE_ID, phoneId)
        return phoneId
    }

    fun getSharedSecret(context: Context, profileId: String): String? {
        return SecurePrefs.getSecure(context, KEY_PAIR_SECRET_PREFIX + profileId)
    }

    fun storeSharedSecret(context: Context, profileId: String, sharedSecret: String) {
        SecurePrefs.putSecure(context, KEY_PAIR_SECRET_PREFIX + profileId, sharedSecret)
    }

    fun clearSharedSecret(context: Context, profileId: String) {
        SecurePrefs.putSecure(context, KEY_PAIR_SECRET_PREFIX + profileId, "")
    }

    fun hasSharedSecret(context: Context, profileId: String): Boolean {
        return !getSharedSecret(context, profileId).isNullOrBlank()
    }
}

object PairingClient {

    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 12_000
    private val rng = SecureRandom()

    fun parseLink(raw: String?): FramePairLink? {
        if (raw.isNullOrBlank()) return null
        return try {
            parseLink(Uri.parse(raw.trim()))
        } catch (_: Exception) {
            null
        }
    }

    fun parseLink(uri: Uri?): FramePairLink? {
        if (uri == null) return null
        if (!uri.scheme.equals("freemeo", ignoreCase = true)) return null
        if (!uri.host.equals("pair", ignoreCase = true)) return null

        val pairingId = uri.getQueryParameter("id").orEmpty()
        val pairingCode = uri.getQueryParameter("code").orEmpty()
        val host = uri.getQueryParameter("ip").orEmpty()
        val port = uri.getQueryParameter("port")?.toIntOrNull() ?: 8088
        val frameId = uri.getQueryParameter("fid").orEmpty()
        if (pairingId.isBlank() || pairingCode.isBlank() || host.isBlank() || frameId.isBlank()) {
            return null
        }
        return FramePairLink(
            pairingId = pairingId,
            pairingCode = pairingCode,
            host = sanitizeHost(host),
            port = port,
            frameId = frameId,
        )
    }

    fun requestPairing(host: String, port: Int): FramePairLink {
        val conn = openConnection(
            url = "http://${sanitizeHost(host)}:$port/api/pair/start",
            method = "POST",
            contentType = null,
        )
        return try {
            val code = conn.responseCode
            val body = readBody(conn, code)
            if (code !in 200..299) {
                throw IllegalStateException("Frame rejected pairing start ($code)")
            }
            val json = JSONObject(body)
            if (!json.optString("status").equals("ok", ignoreCase = true)) {
                throw IllegalStateException(json.optString("message", "Pairing start failed"))
            }
            parsePairLink(json, fallbackHost = host, fallbackPort = port)
        } finally {
            conn.disconnect()
        }
    }

    fun requestActivePairing(host: String, port: Int, expectedCode: String? = null): FramePairLink? {
        val conn = openConnection(
            url = "http://${sanitizeHost(host)}:$port/api/pair/active",
            method = "GET",
            contentType = null,
        )
        return try {
            val code = conn.responseCode
            val body = readBody(conn, code)
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return null
            }
            if (code !in 200..299) {
                throw IllegalStateException("Frame rejected active pairing lookup ($code)")
            }
            val json = JSONObject(body)
            if (!json.optString("status").equals("ok", ignoreCase = true)) {
                return null
            }
            val link = parsePairLink(json, fallbackHost = host, fallbackPort = port)
            if (!expectedCode.isNullOrBlank() && link.pairingCode != expectedCode.trim()) {
                throw IllegalStateException("The frame is in link mode, but the code does not match.")
            }
            link
        } finally {
            conn.disconnect()
        }
    }

    fun completePairing(context: Context, link: FramePairLink): PairingCompletion {
        val identity = buildIdentity(context)
        val sharedSecret = deriveSecret(
            code = link.pairingCode,
            pairingId = link.pairingId,
            frameId = link.frameId,
            phoneId = identity.phoneId,
        )

        val body = JSONObject().apply {
            put("pairing_id", link.pairingId)
            put("phone_id", identity.phoneId)
            put("phone_name", identity.phoneName)
            put("app_cert_hash", identity.appCertHash)
            put("fingerprint", identity.fingerprint)
        }
        val bodyBytes = body.toString().toByteArray(Charsets.UTF_8)
        val headers = buildPairCompleteHeaders(
            phoneId = identity.phoneId,
            appCertHash = identity.appCertHash,
            bodyBytes = bodyBytes,
            sharedSecret = sharedSecret,
        )

        val conn = openConnection(
            url = "http://${link.host}:${link.port}/api/pair/complete",
            method = "POST",
            contentType = "application/json",
            extraHeaders = headers,
        )
        return try {
            conn.outputStream.use { it.write(bodyBytes) }
            val code = conn.responseCode
            val responseBody = readBody(conn, code)
            if (code !in 200..299) {
                val message = runCatching { JSONObject(responseBody).optString("error") }.getOrNull()
                throw IllegalStateException(message?.ifBlank { null } ?: "Frame rejected pairing ($code)")
            }
            val json = JSONObject(responseBody)
            if (!json.optString("status").equals("ok", ignoreCase = true)) {
                throw IllegalStateException(json.optString("error", "Pairing failed"))
            }
            val permissions = mutableListOf<String>()
            val permissionsArray = json.optJSONArray("permissions") ?: JSONArray()
            for (i in 0 until permissionsArray.length()) {
                permissions += permissionsArray.optString(i)
            }
            PairingCompletion(
                frameId = json.optString("frame_id").ifBlank { link.frameId },
                frameName = json.optString("frame_name").ifBlank { null },
                permissions = permissions,
                sharedSecret = sharedSecret,
                identity = identity,
            )
        } finally {
            conn.disconnect()
        }
    }

    fun buildSignedHeaders(
        context: Context,
        profile: FrameProfile,
        method: String,
        path: String,
        bodyBytes: ByteArray,
        action: String,
    ): Map<String, String>? {
        val sharedSecret = PairingStore.getSharedSecret(context, profile.id) ?: return null
        val phoneId = PairingStore.getOrCreatePhoneId(context)
        val timestamp = (System.currentTimeMillis() / 1000L).toString()
        val nonce = randomHex(16)
        val requestSecret = sha512Hex(sharedSecret.toByteArray(Charsets.UTF_8))
        val canonical = buildString {
            append(method.uppercase())
            append('\n')
            append(path)
            append('\n')
            append(sha512Hex(bodyBytes))
            append('\n')
            append(timestamp)
            append('\n')
            append(nonce)
            append('\n')
            append(action)
        }
        val signature = hmacSha512Hex(canonical, requestSecret)
        return mapOf(
            "X-Pair-ID" to phoneId,
            "X-Pair-Timestamp" to timestamp,
            "X-Pair-Nonce" to nonce,
            "X-Pair-Sig" to signature,
            "X-Pair-AppCert" to getAppSigningCertHash(context),
        )
    }

    fun verifyPairing(context: Context, profile: FrameProfile): Boolean {
        if (!PairingStore.hasSharedSecret(context, profile.id)) return false
        val conn = openConnection(
            url = "http://${profile.host}:${profile.port}/api/pair/verify",
            method = "GET",
            contentType = null,
            extraHeaders = mapOf("X-Pair-ID" to PairingStore.getOrCreatePhoneId(context)),
        )
        return try {
            val code = conn.responseCode
            val body = readBody(conn, code)
            if (code !in 200..299) return false
            JSONObject(body).optBoolean("paired", false)
        } finally {
            conn.disconnect()
        }
    }

    fun buildIdentity(context: Context): PairingIdentity {
        return PairingIdentity(
            phoneId = PairingStore.getOrCreatePhoneId(context),
            phoneName = listOfNotNull(
                Build.MANUFACTURER?.takeIf { it.isNotBlank() },
                Build.MODEL?.takeIf { it.isNotBlank() },
            ).joinToString(" ").ifBlank { "Android Phone" },
            appCertHash = getAppSigningCertHash(context),
            fingerprint = JSONObject().apply {
                put("manufacturer", Build.MANUFACTURER ?: "unknown")
                put("model", Build.MODEL ?: "unknown")
                put("os_version", "Android ${Build.VERSION.RELEASE ?: "unknown"}")
                put("sdk_int", Build.VERSION.SDK_INT)
            },
        )
    }

    fun deriveSecret(code: String, pairingId: String, frameId: String, phoneId: String): String {
        val ikm = "$code|$pairingId|$frameId|$phoneId"
        val salt = sha512Hex("$frameId$phoneId".toByteArray(Charsets.UTF_8))
        val prk = hmacSha512Hex(ikm, salt)
        return hmacSha512Hex("freemeo-pair-v1", prk)
    }

    fun getAppSigningCertHash(context: Context): String {
        return try {
            val signatureBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES,
                )
                info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES,
                ).signatures?.firstOrNull()?.toByteArray()
            } ?: return "unknown"
            Base64.encodeToString(
                MessageDigest.getInstance("SHA-256").digest(signatureBytes),
                Base64.NO_WRAP,
            )
        } catch (_: Exception) {
            "unknown"
        }
    }

    internal fun sha512Hex(data: ByteArray): String {
        return MessageDigest.getInstance("SHA-512")
            .digest(data)
            .joinToString("") { "%02x".format(it) }
    }

    private fun buildPairCompleteHeaders(
        phoneId: String,
        appCertHash: String,
        bodyBytes: ByteArray,
        sharedSecret: String,
    ): Map<String, String> {
        val timestamp = (System.currentTimeMillis() / 1000L).toString()
        val nonce = randomHex(16)
        val canonical = buildString {
            append("POST\n/api/pair/complete\n")
            append(sha512Hex(bodyBytes))
            append('\n')
            append(timestamp)
            append('\n')
            append(nonce)
            append("\npair_complete")
        }
        return mapOf(
            "X-Pair-ID" to phoneId,
            "X-Pair-Timestamp" to timestamp,
            "X-Pair-Nonce" to nonce,
            "X-Pair-Sig" to hmacSha512Hex(canonical, sharedSecret),
            "X-Pair-AppCert" to appCertHash,
        )
    }

    private fun hmacSha512Hex(data: String, key: String): String {
        val mac = Mac.getInstance("HmacSHA512")
        mac.init(SecretKeySpec(key.toByteArray(Charsets.US_ASCII), "HmacSHA512"))
        return mac.doFinal(data.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    private fun randomHex(bytes: Int): String {
        val buf = ByteArray(bytes)
        rng.nextBytes(buf)
        return buf.joinToString("") { "%02x".format(it) }
    }

    private fun openConnection(
        url: String,
        method: String,
        contentType: String?,
        extraHeaders: Map<String, String> = emptyMap(),
    ): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doInput = true
            if (method != "GET") {
                doOutput = true
            }
            contentType?.let { setRequestProperty("Content-Type", it) }
            extraHeaders.forEach { (key, value) -> setRequestProperty(key, value) }
        }
    }

    private fun readBody(conn: HttpURLConnection, code: Int): String {
        return try {
            val stream = if (code >= 400) conn.errorStream ?: conn.inputStream else conn.inputStream
            BufferedReader(InputStreamReader(stream)).use { it.readText() }
        } catch (_: Exception) {
            ""
        }
    }

    private fun parsePairLink(json: JSONObject, fallbackHost: String, fallbackPort: Int): FramePairLink {
        return parseLink(json.optString("qr_payload"))
            ?: FramePairLink(
                pairingId = json.optString("pairing_id"),
                pairingCode = json.optString("code"),
                host = sanitizeHost(json.optString("frame_ip").ifBlank { fallbackHost }),
                port = json.optInt("port", fallbackPort).takeIf { it > 0 } ?: fallbackPort,
                frameId = json.optString("frame_id"),
            )
    }

    private fun sanitizeHost(raw: String): String {
        return raw.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
    }
}
