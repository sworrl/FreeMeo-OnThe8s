package com.falcontechnix.freemeolink

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SecurePrefs {

    private const val KEYSTORE_ALIAS_AES = "freemeo_link_secure_aes"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val PREFS_NAME = "freemeo_link_secure_prefs"
    private const val AES_GCM = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128

    private var secretKey: SecretKey? = null

    private fun getOrCreateKey(): SecretKey? {
        if (secretKey != null) return secretKey
        if (Build.VERSION.SDK_INT < 23) return null

        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)

            if (keyStore.containsAlias(KEYSTORE_ALIAS_AES)) {
                val entry = keyStore.getEntry(KEYSTORE_ALIAS_AES, null) as? KeyStore.SecretKeyEntry
                secretKey = entry?.secretKey
                return secretKey
            }

            val keyGen = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER,
            )
            keyGen.init(
                KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS_AES,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            secretKey = keyGen.generateKey()
            secretKey
        } catch (_: Exception) {
            null
        }
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun putSecure(context: Context, key: String, value: String) {
        val encrypted = encrypt(value)
        if (encrypted != null) {
            getPrefs(context).edit().putString(key, encrypted).apply()
        } else {
            val obfuscated = Base64.encodeToString(
                value.toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP,
            )
            getPrefs(context).edit().putString(key, "b64:$obfuscated").apply()
        }
    }

    fun getSecure(context: Context, key: String): String? {
        val stored = getPrefs(context).getString(key, null) ?: return null
        if (stored.startsWith("b64:")) {
            return try {
                String(Base64.decode(stored.removePrefix("b64:"), Base64.NO_WRAP), Charsets.UTF_8)
            } catch (_: Exception) {
                null
            }
        }
        return decrypt(stored)
    }

    private fun encrypt(plaintext: String): String? {
        val key = getOrCreateKey() ?: return null
        return try {
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val encrypted = Base64.encodeToString(
                cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8)),
                Base64.NO_WRAP,
            )
            "aes:$iv:$encrypted"
        } catch (_: Exception) {
            null
        }
    }

    private fun decrypt(encoded: String): String? {
        val key = getOrCreateKey() ?: return null
        return try {
            val stripped = encoded.removePrefix("aes:")
            val parts = stripped.split(":", limit = 2)
            if (parts.size != 2) return null
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }
}
