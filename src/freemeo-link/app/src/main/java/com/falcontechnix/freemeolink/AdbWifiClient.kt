package com.falcontechnix.freemeolink

import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyPair
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.util.concurrent.atomic.AtomicInteger

/**
 * Pure-Kotlin standard ADB-over-TCP client (port 5555).
 * Implements CNXN, AUTH (TOKEN/SIGNATURE/RSAPUBLICKEY), OPEN, OKAY, WRTE, CLSE,
 * shell:, and sync: SEND/DATA/DONE file transfer with strict peer maxdata flow control.
 */
class AdbWifiClient(
    private val keyPair: KeyPair,
) : Closeable {

    data class AdbPacket(
        val command: Int,
        val arg0: Int,
        val arg1: Int,
        val data: ByteArray,
    )

    class AdbAuthRequiredException(message: String) : Exception(message)

    companion object {
        const val A_CNXN = 0x4E584E43 // "CNXN"
        const val A_AUTH = 0x48545541 // "AUTH"
        const val A_OPEN = 0x4E45504F // "OPEN"
        const val A_OKAY = 0x59414B4F // "OKAY"
        const val A_CLSE = 0x45534C43 // "CLSE"
        const val A_WRTE = 0x45545257 // "WRTE"

        const val AUTH_TOKEN = 1
        const val AUTH_SIGNATURE = 2
        const val AUTH_RSAPUBLICKEY = 3

        const val PROTOCOL_VERSION = 0x01000000
        const val DEFAULT_MAX_DATA = 262_144
        const val HEADER_BYTES = 24
        private const val AUTH_PROMPT_TIMEOUT_MS = 45_000
        private const val SYNC_CHUNK_BYTES = 65_536

        fun encodeHeader(command: Int, arg0: Int, arg1: Int, data: ByteArray): ByteArray {
            val buf = ByteBuffer.allocate(HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN)
            buf.putInt(command)
            buf.putInt(arg0)
            buf.putInt(arg1)
            buf.putInt(data.size)
            buf.putInt(payloadChecksum(data))
            buf.putInt(command xor -1)
            return buf.array()
        }

        fun payloadChecksum(data: ByteArray): Int {
            var sum = 0
            for (b in data) {
                sum += b.toInt() and 0xFF
            }
            return sum
        }

        private fun syncId(tag: String): ByteArray = tag.toByteArray(Charsets.US_ASCII)
        private fun leInt(v: Int): ByteArray =
            ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(v).array()
    }

    private var socket: Socket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null
    private var peerMaxData = 4096
    private val nextLocalId = AtomicInteger(1)
    private var deviceBanner = ""

    fun connect(
        host: String,
        port: Int = 5555,
        connectTimeoutMs: Int = 4_000,
        authWaitTimeoutMs: Int = AUTH_PROMPT_TIMEOUT_MS,
        failFastOnAuthPrompt: Boolean = false,
        onAwaitingAuth: (() -> Unit)? = null,
    ): String {
        val sock = Socket()
        sock.tcpNoDelay = true
        sock.connect(InetSocketAddress(host, port), connectTimeoutMs)
        sock.soTimeout = connectTimeoutMs.coerceAtLeast(3_000)
        socket = sock
        input = sock.getInputStream()
        output = sock.getOutputStream()

        sendPacket(A_CNXN, PROTOCOL_VERSION, DEFAULT_MAX_DATA, "host::\u0000".toByteArray(Charsets.UTF_8))

        var triedSignature = false
        var sentPubKey = false
        var attempts = 0
        while (attempts < 12) {
            attempts++
            val pkt = readPacket()
            when (pkt.command) {
                A_CNXN -> {
                    peerMaxData = pkt.arg1.coerceIn(4096, DEFAULT_MAX_DATA)
                    deviceBanner = String(pkt.data, Charsets.UTF_8).trimEnd('\u0000')
                    sock.soTimeout = 30_000
                    return deviceBanner
                }
                A_AUTH -> {
                    if (pkt.arg0 != AUTH_TOKEN) {
                        throw IllegalStateException("Unexpected ADB AUTH type: ${pkt.arg0}")
                    }
                    if (!triedSignature) {
                        triedSignature = true
                        val sig = AdbKeyPair.signToken(keyPair.private as RSAPrivateKey, pkt.data)
                        sendPacket(A_AUTH, AUTH_SIGNATURE, 0, sig)
                    } else if (!sentPubKey) {
                        if (failFastOnAuthPrompt) {
                            throw AdbAuthRequiredException("Device requires ADB authorization")
                        }
                        sentPubKey = true
                        onAwaitingAuth?.invoke()
                        sock.soTimeout = authWaitTimeoutMs
                        val pubBytes = AdbKeyPair.encodeAdbPublicKey(keyPair.public as RSAPublicKey)
                        sendPacket(A_AUTH, AUTH_RSAPUBLICKEY, 0, pubBytes)
                    } else {
                        throw AdbAuthRequiredException("ADB authorization declined or timed out")
                    }
                }
                else -> throw IllegalStateException("Unexpected ADB response: 0x${pkt.command.toString(16)}")
            }
        }
        throw IllegalStateException("ADB handshake exceeded retry limit")
    }

    fun shell(command: String, timeoutMs: Int = 60_000): String {
        val sock = socket ?: throw IllegalStateException("ADB not connected")
        val prevTimeout = sock.soTimeout
        sock.soTimeout = timeoutMs
        val localId = nextLocalId.getAndIncrement()
        val dest = "shell:$command\u0000".toByteArray(Charsets.UTF_8)
        sendPacket(A_OPEN, localId, 0, dest)

        val out = ByteArrayOutputStream()
        var remoteId = 0
        try {
            while (true) {
                val pkt = readPacket()
                when (pkt.command) {
                    A_OKAY -> {
                        if (pkt.arg1 == localId && remoteId == 0) {
                            remoteId = pkt.arg0
                        }
                    }
                    A_WRTE -> {
                        if (pkt.arg1 == localId) {
                            if (remoteId == 0) remoteId = pkt.arg0
                            if (pkt.data.isNotEmpty()) {
                                out.write(pkt.data)
                            }
                            sendPacket(A_OKAY, localId, remoteId, ByteArray(0))
                        }
                    }
                    A_CLSE -> {
                        if (pkt.arg1 == localId) {
                            sendPacket(A_CLSE, localId, pkt.arg0, ByteArray(0))
                            break
                        }
                    }
                }
            }
            return String(out.toByteArray(), Charsets.UTF_8)
        } finally {
            sock.soTimeout = prevTimeout
        }
    }

    fun pushFile(
        fileInput: InputStream,
        totalBytes: Long,
        remotePath: String,
        mode: Int = 0b110_100_100, // 0644
        timeoutMs: Int = 180_000,
        onProgress: ((Long, Long) -> Unit)? = null,
    ) {
        val sock = socket ?: throw IllegalStateException("ADB not connected")
        val prevTimeout = sock.soTimeout
        sock.soTimeout = timeoutMs
        val localId = nextLocalId.getAndIncrement()
        sendPacket(A_OPEN, localId, 0, "sync:\u0000".toByteArray(Charsets.UTF_8))

        val remoteId = awaitOkay(localId)
        try {
            val specBytes = "$remotePath,$mode".toByteArray(Charsets.UTF_8)
            val sendFrame = ByteArrayOutputStream(8 + specBytes.size)
            sendFrame.write(syncId("SEND"))
            sendFrame.write(leInt(specBytes.size))
            sendFrame.write(specBytes)
            writeStreamBytes(localId, remoteId, sendFrame.toByteArray())

            val chunkSize = SYNC_CHUNK_BYTES.coerceAtMost(peerMaxData * 2)
            val readBuf = ByteArray(chunkSize)
            var sentBytes = 0L
            onProgress?.invoke(0L, totalBytes)

            while (true) {
                val n = fileInput.read(readBuf)
                if (n <= 0) break
                val dataFrame = ByteArray(8 + n)
                System.arraycopy(syncId("DATA"), 0, dataFrame, 0, 4)
                System.arraycopy(leInt(n), 0, dataFrame, 4, 4)
                System.arraycopy(readBuf, 0, dataFrame, 8, n)
                writeStreamBytes(localId, remoteId, dataFrame)
                sentBytes += n
                onProgress?.invoke(sentBytes, totalBytes)
            }

            val mtimeSec = (System.currentTimeMillis() / 1000L).toInt()
            val doneFrame = ByteArray(8)
            System.arraycopy(syncId("DONE"), 0, doneFrame, 0, 4)
            System.arraycopy(leInt(mtimeSec), 0, doneFrame, 4, 4)
            writeStreamBytes(localId, remoteId, doneFrame)

            // Read sync OKAY / FAIL response.
            val resp = ByteArrayOutputStream()
            while (resp.size() < 8) {
                val pkt = readPacket()
                when (pkt.command) {
                    A_WRTE -> if (pkt.arg1 == localId) {
                        resp.write(pkt.data)
                        sendPacket(A_OKAY, localId, remoteId, ByteArray(0))
                    }
                    A_CLSE -> if (pkt.arg1 == localId) {
                        break
                    }
                }
            }
            val respBytes = resp.toByteArray()
            if (respBytes.size >= 4) {
                val tag = String(respBytes, 0, 4, Charsets.US_ASCII)
                if (tag == "FAIL") {
                    val msgLen = if (respBytes.size >= 8) {
                        ByteBuffer.wrap(respBytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
                    } else 0
                    val msg = if (msgLen > 0 && respBytes.size >= 8 + msgLen) {
                        String(respBytes, 8, msgLen, Charsets.UTF_8)
                    } else "ADB sync push failed"
                    throw IllegalStateException(msg)
                }
                if (tag != "OKAY") {
                    throw IllegalStateException("Unexpected ADB sync response: $tag")
                }
            }
        } finally {
            runCatching { sendPacket(A_CLSE, localId, remoteId, ByteArray(0)) }
            sock.soTimeout = prevTimeout
        }
    }

    private fun writeStreamBytes(localId: Int, remoteId: Int, data: ByteArray) {
        var offset = 0
        val maxChunk = peerMaxData.coerceAtLeast(4096)
        while (offset < data.size) {
            val len = (data.size - offset).coerceAtMost(maxChunk)
            val slice = if (offset == 0 && len == data.size) {
                data
            } else {
                data.copyOfRange(offset, offset + len)
            }
            sendPacket(A_WRTE, localId, remoteId, slice)
            awaitOkay(localId)
            offset += len
        }
    }

    private fun awaitOkay(localId: Int): Int {
        while (true) {
            val pkt = readPacket()
            when (pkt.command) {
                A_OKAY -> if (pkt.arg1 == localId) return pkt.arg0
                A_CLSE -> if (pkt.arg1 == localId) {
                    throw IllegalStateException("ADB stream closed unexpectedly")
                }
                A_WRTE -> {
                    // Acknowledge unexpected interleaving write to prevent deadlock.
                    if (pkt.arg1 == localId) {
                        sendPacket(A_OKAY, localId, pkt.arg0, ByteArray(0))
                    }
                }
            }
        }
    }

    private fun sendPacket(command: Int, arg0: Int, arg1: Int, data: ByteArray) {
        val out = output ?: throw IllegalStateException("ADB output stream closed")
        val header = encodeHeader(command, arg0, arg1, data)
        out.write(header)
        if (data.isNotEmpty()) {
            out.write(data)
        }
        out.flush()
    }

    private fun readPacket(): AdbPacket {
        val inp = input ?: throw IllegalStateException("ADB input stream closed")
        val hdrBytes = readFully(inp, HEADER_BYTES)
        val hdr = ByteBuffer.wrap(hdrBytes).order(ByteOrder.LITTLE_ENDIAN)
        val cmd = hdr.int
        val arg0 = hdr.int
        val arg1 = hdr.int
        val dataLen = hdr.int
        hdr.int // crc32 (ignored by modern ADB implementations)
        val magic = hdr.int
        if (magic != (cmd xor -1)) {
            throw IllegalStateException("Invalid ADB packet magic")
        }
        if (dataLen < 0 || dataLen > DEFAULT_MAX_DATA * 2) {
            throw IllegalStateException("Invalid ADB payload length: $dataLen")
        }
        val data = if (dataLen > 0) readFully(inp, dataLen) else ByteArray(0)
        return AdbPacket(cmd, arg0, arg1, data)
    }

    private fun readFully(inp: InputStream, count: Int): ByteArray {
        val buf = ByteArray(count)
        var offset = 0
        while (offset < count) {
            val n = inp.read(buf, offset, count - offset)
            if (n < 0) throw EOFException("ADB connection closed")
            offset += n
        }
        return buf
    }

    override fun close() {
        runCatching { socket?.close() }
        socket = null
        input = null
        output = null
    }
}
