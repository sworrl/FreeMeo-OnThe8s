package com.falcontechnix.freemeolink

import android.content.Context
import java.io.File
import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher

/**
 * Persistent 2048-bit RSA keypair formatted for standard Android ADB AUTH.
 * Uses pure-JVM java.util.Base64 so protocol encoding is directly unit-testable.
 */
object AdbKeyPair {
    private const val KEY_BITS = 2048
    private const val RSAPUBLICKEY_WORDS = KEY_BITS / 32 // 64
    private const val RSAPUBLICKEY_STRUCT_BYTES = 4 + 4 + (RSAPUBLICKEY_WORDS * 4) + (RSAPUBLICKEY_WORDS * 4) + 4 // 524
    private const val DEFAULT_COMMENT = "freemeo@android"

    // ASN.1 DigestInfo header for SHA-1 (RFC 3447 / AOSP libcrypto_utils).
    private val SHA1_DIGEST_INFO_PREFIX = byteArrayOf(
        0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e,
        0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14,
    )

    fun loadOrCreate(context: Context): KeyPair {
        val dir = File(context.filesDir, "adb_keys").apply { mkdirs() }
        val privFile = File(dir, "adbkey.der")
        val pubFile = File(dir, "adbkey.pub.der")
        if (privFile.isFile && pubFile.isFile) {
            try {
                val kf = KeyFactory.getInstance("RSA")
                val priv = kf.generatePrivate(PKCS8EncodedKeySpec(privFile.readBytes()))
                val pub = kf.generatePublic(X509EncodedKeySpec(pubFile.readBytes()))
                return KeyPair(pub, priv)
            } catch (_: Exception) {
                // Regenerate corrupt key files cleanly.
            }
        }
        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(KEY_BITS)
        val kp = kpg.generateKeyPair()
        privFile.writeBytes(kp.private.encoded)
        pubFile.writeBytes(kp.public.encoded)
        return kp
    }

    /**
     * Encodes an RSAPublicKey into AOSP's 524-byte RSAPublicKey struct,
     * Base64-encoded (no wrap) followed by " <comment>\0".
     */
    fun encodeAdbPublicKey(pubKey: RSAPublicKey, comment: String = DEFAULT_COMMENT): ByteArray {
        val struct = encodeAdbPublicKeyStruct(pubKey)
        val b64 = Base64.getEncoder().encodeToString(struct)
        return "$b64 $comment\u0000".toByteArray(Charsets.UTF_8)
    }

    fun encodeAdbPublicKeyStruct(pubKey: RSAPublicKey): ByteArray {
        val n = pubKey.modulus
        val e = pubKey.publicExponent
        val r32 = BigInteger.ONE.shiftLeft(32)
        val r = BigInteger.ONE.shiftLeft(KEY_BITS)
        val rr = r.multiply(r).mod(n)
        val n0Inv = r32.subtract(n.mod(r32).modInverse(r32))

        val buf = ByteBuffer.allocate(RSAPUBLICKEY_STRUCT_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(RSAPUBLICKEY_WORDS)
        buf.putInt(n0Inv.toLong().toInt())

        val nWords = bigIntToLittleEndianWords(n, RSAPUBLICKEY_WORDS)
        for (w in nWords) {
            buf.putInt(w)
        }
        val rrWords = bigIntToLittleEndianWords(rr, RSAPUBLICKEY_WORDS)
        for (w in rrWords) {
            buf.putInt(w)
        }
        buf.putInt(e.toInt())
        return buf.array()
    }

    /**
     * Signs ADB's raw 20-byte AUTH token using PKCS#1 v1.5 padding over
     * SHA1 DigestInfo || token (matching AOSP adbd verification without double-hashing).
     */
    fun signToken(privateKey: RSAPrivateKey, token: ByteArray): ByteArray {
        val digestInfo = ByteArray(SHA1_DIGEST_INFO_PREFIX.size + token.size)
        System.arraycopy(SHA1_DIGEST_INFO_PREFIX, 0, digestInfo, 0, SHA1_DIGEST_INFO_PREFIX.size)
        System.arraycopy(token, 0, digestInfo, SHA1_DIGEST_INFO_PREFIX.size, token.size)
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, privateKey)
        return cipher.doFinal(digestInfo)
    }

    private fun bigIntToLittleEndianWords(value: BigInteger, wordCount: Int): IntArray {
        val out = IntArray(wordCount)
        val mask32 = BigInteger.valueOf(0xFFFF_FFFFL)
        var rem = value
        for (i in 0 until wordCount) {
            out[i] = rem.and(mask32).toLong().toInt()
            rem = rem.shiftRight(32)
        }
        return out
    }
}
