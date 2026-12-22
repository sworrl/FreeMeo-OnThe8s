package com.falcontechnix.freemeolink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class ShareKitTest {

    @Test
    fun buildInviteTextContainsGithubAndPairLink() {
        val link = FramePairLink(
            pairingId = "abc123",
            pairingCode = "654321",
            host = "192.168.1.44",
            port = 8088,
            frameId = "fid999",
        )
        val text = ShareKitDialog.buildInviteText("Mom's Frame", "192.168.1.44", 8088, link)
        assertTrue(text.contains("https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest"))
        assertTrue(text.contains("freemeo://pair?id=abc123&code=654321&ip=192.168.1.44&port=8088&fid=fid999"))
        assertTrue(text.contains("192.168.1.44:8088"))
        assertTrue(text.contains("654321"))
    }

    @Test
    fun deriveSecretMatchesRustV1Formula() {
        val actual = PairingClient.deriveSecret("123456", "pid0", "fid0", "ph0")
        assertEquals(128, actual.length)

        val ikm = "123456|pid0|fid0|ph0"
        val salt = PairingClient.sha512Hex("fid0ph0".toByteArray(Charsets.UTF_8))
        val prk = hmac(ikm, salt)
        val expected = hmac("freemeo-pair-v1", prk)
        assertEquals(expected, actual)
    }

    @Test
    fun ownershipModelEnforcesFriendHandoffVsFamily() {
        assertTrue(FrameOwnership.MINE.allowLink)
        assertTrue(FrameOwnership.MINE.allowSendPhotos)
        assertTrue(FrameOwnership.MINE.autoSaveOnDeploy)

        assertTrue(FrameOwnership.FAMILY.allowLink)
        assertTrue(FrameOwnership.FAMILY.allowSendPhotos)
        assertTrue(FrameOwnership.FAMILY.autoSaveOnDeploy)

        assertTrue(!FrameOwnership.FRIEND.allowLink)
        assertTrue(!FrameOwnership.FRIEND.allowSendPhotos)
        assertTrue(!FrameOwnership.FRIEND.autoSaveOnDeploy)
        assertEquals(FrameOwnership.FRIEND, FrameOwnership.fromRaw("friend"))
        assertEquals(FrameOwnership.MINE, FrameOwnership.fromRaw("unknown"))
    }

    private fun hmac(data: String, key: String): String {
        val mac = Mac.getInstance("HmacSHA512")
        mac.init(SecretKeySpec(key.toByteArray(Charsets.US_ASCII), "HmacSHA512"))
        return mac.doFinal(data.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
}
