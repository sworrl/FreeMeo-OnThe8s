package com.falcontechnix.freemeolink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.util.Base64

class AdbProtocolTest {

    @Test
    fun encodeAdbPublicKeyProducesValid524ByteStruct() {
        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(2048)
        val kp = kpg.generateKeyPair()
        val encoded = String(AdbKeyPair.encodeAdbPublicKey(kp.public as RSAPublicKey, "test@freemeo"), Charsets.UTF_8)
        assertTrue(encoded.endsWith(" test@freemeo\u0000"))

        val b64 = encoded.substringBefore(" ")
        val struct = Base64.getDecoder().decode(b64)
        assertEquals(524, struct.size)

        val buf = ByteBuffer.wrap(struct).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(64, buf.int) // len = 64 words (2048 bits)
        buf.position(520)
        assertEquals(65537, buf.int) // exponent
    }

    @Test
    fun signTokenProduces256ByteSignature() {
        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(2048)
        val kp = kpg.generateKeyPair()
        val token = ByteArray(20) { it.toByte() }
        val sig = AdbKeyPair.signToken(kp.private as RSAPrivateKey, token)
        assertEquals(256, sig.size)
    }

    @Test
    fun encodeHeaderSetsMagicAndChecksum() {
        val payload = "host::\u0000".toByteArray(Charsets.UTF_8)
        val hdr = AdbWifiClient.encodeHeader(AdbWifiClient.A_CNXN, AdbWifiClient.PROTOCOL_VERSION, 262_144, payload)
        assertEquals(24, hdr.size)
        val buf = ByteBuffer.wrap(hdr).order(ByteOrder.LITTLE_ENDIAN)
        val cmd = buf.int
        val arg0 = buf.int
        val arg1 = buf.int
        val len = buf.int
        val crc = buf.int
        val magic = buf.int
        assertEquals(AdbWifiClient.A_CNXN, cmd)
        assertEquals(AdbWifiClient.PROTOCOL_VERSION, arg0)
        assertEquals(262_144, arg1)
        assertEquals(payload.size, len)
        assertEquals(AdbWifiClient.payloadChecksum(payload), crc)
        assertEquals(cmd xor -1, magic)
    }
}
