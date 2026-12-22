package com.weatherstartv

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaPlayer
import android.util.Log
import android.util.LruCache
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Native gapless Allen Jackson voice stitcher for RK312x Android 6.0.1.
 * Decodes local MP3 clips to mono PCM (bounded 64-clip LRU cache), trims silence,
 * RMS-levels each clip, stitches with 85ms announcer cadence + 6ms fades, and
 * plays through a single AudioTrack (with MediaPlayer sequential fallback).
 */
class VoiceStitcher {
    class Pcm(val rate: Int, val data: ShortArray) {
        val durationMs: Int
            get() = if (rate <= 0) 0 else ((data.size.toLong() * 1000L) / rate.toLong()).toInt()
    }

    private val cache = object : LruCache<String, Pcm>(MAX_CACHED) {}
    private val stopped = AtomicBoolean(false)
    @Volatile private var activeTrack: AudioTrack? = null
    @Volatile private var activePlayer: MediaPlayer? = null
    @Volatile private var playing = false

    companion object {
        private const val TAG = "VoiceStitcher"
        private const val MAX_CACHED = 64
        private const val TARGET_RMS = 0.075f
        private const val TRIM_KEEP_MS = 10
        private const val TRIM_THRESHOLD = 393 // ~0.012 * 32767
        private const val GAP_MS = 35
        private const val FADE_MS = 6
        private const val MAX_DECODE_ITERS = 2000
    }

    fun isPlaying(): Boolean = playing

    fun playFiles(files: List<File>, volume: Float, onDone: () -> Unit) {
        if (files.isEmpty()) {
            onDone()
            return
        }
        stop()
        stopped.set(false)
        playing = true
        Thread({
            var ok = false
            try {
                val pcms = ArrayList<Pcm>(files.size)
                for (f in files) {
                    if (stopped.get()) {
                        finishCall(onDone)
                        return@Thread
                    }
                    val p = load(f)
                    if (p != null && p.data.isNotEmpty()) {
                        pcms.add(p)
                    }
                }
                val stitched = stitch(pcms, GAP_MS, FADE_MS)
                if (stitched != null && !stopped.get()) {
                    ok = playPcm(stitched, volume)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "stitch failed: ${t.message}")
            }
            if (!ok && !stopped.get()) {
                playSequentialFallback(files, volume)
            }
            finishCall(onDone)
        }, "AllenVoicePlay").apply {
            isDaemon = true
            start()
        }
    }

    private fun finishCall(onDone: () -> Unit) {
        playing = false
        try {
            onDone()
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        stopped.set(true)
        playing = false
        val tr = activeTrack
        if (tr != null) {
            try {
                tr.pause()
                tr.flush()
            } catch (_: Throwable) {
            }
        }
        val mp = activePlayer
        if (mp != null) {
            try {
                mp.stop()
                mp.release()
            } catch (_: Throwable) {
            }
            activePlayer = null
        }
    }

    @Synchronized
    private fun load(file: File): Pcm? {
        val key = "${file.absolutePath}:${file.lastModified()}"
        cache.get(key)?.let { return it }
        val decoded = try {
            decode(file)
        } catch (t: Throwable) {
            Log.w(TAG, "decode ${file.name}: ${t.message}")
            null
        } ?: return null
        val trimmed = trimSilence(decoded)
        cache.put(key, trimmed)
        return trimmed
    }

    private fun decode(file: File): Pcm? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(file.absolutePath)
            var trackIdx = -1
            var trackFmt: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME)
                if (mime != null && mime.startsWith("audio/")) {
                    trackIdx = i
                    trackFmt = fmt
                    break
                }
            }
            if (trackIdx < 0 || trackFmt == null) {
                return null
            }
            extractor.selectTrack(trackIdx)
            val mime = trackFmt.getString(MediaFormat.KEY_MIME) ?: return null
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(trackFmt, null, null, 0)
            codec.start()

            var sampleRate = trackFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var channels = trackFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            val outBytes = ByteArrayOutputStream(32 * 1024)
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var iter = 0

            while (!outputDone && iter < MAX_DECODE_ITERS && !stopped.get()) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            if (size < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }
                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        val chunk = ByteArray(info.size)
                        outBuf.position(info.offset)
                        outBuf.get(chunk)
                        outBytes.write(chunk)
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val fmt = codec.outputFormat
                    sampleRate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    channels = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                } else {
                    iter++
                }
            }

            val raw = outBytes.toByteArray()
            val frameCount = (raw.size / 2) / channels.coerceAtLeast(1)
            if (frameCount <= 0) {
                return null
            }
            val sb = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
            val mono = ShortArray(frameCount)
            if (channels == 1) {
                sb.get(mono)
            } else {
                for (i in 0 until frameCount) {
                    var sum = 0
                    for (c in 0 until channels) {
                        sum += sb.get(i * channels + c)
                    }
                    mono[i] = (sum / channels).toShort()
                }
            }
            return Pcm(sampleRate, mono)
        } finally {
            try { codec?.stop() } catch (_: Throwable) {}
            try { codec?.release() } catch (_: Throwable) {}
            try { extractor.release() } catch (_: Throwable) {}
        }
    }

    private fun stitch(clips: List<Pcm>, gapMs: Int, fadeMs: Int): Pcm? {
        if (clips.isEmpty()) return null
        val targetRate = clips.maxOf { it.rate }
        val normalized = ArrayList<Pcm>(clips.size)
        for (c in clips) {
            val rs = if (c.rate != targetRate) resample(c, targetRate) else c
            normalized.add(level(rs))
        }
        val gapSamples = (targetRate * gapMs) / 1000
        val fadeSamples = (targetRate * fadeMs) / 1000
        var totalSamples = 0
        for (c in normalized) totalSamples += c.data.size
        totalSamples += (normalized.size - 1) * gapSamples
        val out = ShortArray(totalSamples)
        var cursor = 0
        for ((idx, c) in normalized.withIndex()) {
            val data = c.data
            System.arraycopy(data, 0, out, cursor, data.size)
            val fade = min(fadeSamples, data.size / 2)
            for (i in 0 until fade) {
                val f = i.toFloat() / fade.toFloat()
                out[cursor + i] = (out[cursor + i] * f).toInt().toShort()
                val tail = cursor + data.size - 1 - i
                out[tail] = (out[tail] * f).toInt().toShort()
            }
            cursor += data.size
            if (idx < normalized.lastIndex) {
                cursor += gapSamples
            }
        }
        return Pcm(targetRate, out)
    }

    private fun playPcm(pcm: Pcm, volume: Float): Boolean {
        val minBuf = AudioTrack.getMinBufferSize(
            pcm.rate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) return false
        val track = AudioTrack(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
            AudioFormat.Builder()
                .setSampleRate(pcm.rate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            maxOf(minBuf * 2, pcm.rate),
            AudioTrack.MODE_STREAM,
            0,
        )
        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            return false
        }
        track.setVolume(volume.coerceIn(0f, 1f))
        activeTrack = track
        try {
            val byteLen = pcm.data.size * 2
            val bb = ByteBuffer.allocate(byteLen).order(ByteOrder.LITTLE_ENDIAN)
            bb.asShortBuffer().put(pcm.data)
            val bytes = bb.array()
            track.play()
            var off = 0
            while (off < byteLen && !stopped.get()) {
                val n = track.write(bytes, off, min(byteLen - off, 8192))
                if (n <= 0) break
                off += n
            }
            val deadline = System.currentTimeMillis() + pcm.durationMs + 1500L
            while (!stopped.get() && System.currentTimeMillis() < deadline) {
                val head = try { track.playbackHeadPosition } catch (_: Throwable) { pcm.data.size }
                if (head >= pcm.data.size - 1) break
                Thread.sleep(25L)
            }
            return true
        } finally {
            try { track.stop() } catch (_: Throwable) {}
            try { track.release() } catch (_: Throwable) {}
            if (activeTrack === track) activeTrack = null
        }
    }

    private fun playSequentialFallback(files: List<File>, volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        for (f in files) {
            if (stopped.get()) return
            val done = AtomicBoolean(false)
            val mp = MediaPlayer()
            activePlayer = mp
            try {
                mp.setDataSource(f.absolutePath)
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                mp.setVolume(v, v)
                mp.setOnCompletionListener { done.set(true) }
                mp.setOnErrorListener { _, _, _ ->
                    done.set(true)
                    true
                }
                mp.prepare()
                mp.start()
                val limit = System.currentTimeMillis() + 8000L
                while (!stopped.get() && !done.get() && System.currentTimeMillis() < limit) {
                    Thread.sleep(30L)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "fallback clip ${f.name}: ${t.message}")
            } finally {
                try { mp.stop() } catch (_: Throwable) {}
                try { mp.release() } catch (_: Throwable) {}
                if (activePlayer === mp) activePlayer = null
            }
            if (!stopped.get()) {
                try { Thread.sleep(GAP_MS.toLong()) } catch (_: InterruptedException) { return }
            }
        }
    }

    private fun level(p: Pcm): Pcm {
        if (p.data.isEmpty()) return p
        var sq = 0.0
        var peak = 0
        for (s in p.data) {
            val d = s.toDouble()
            sq += d * d
            val a = abs(s.toInt())
            if (a > peak) peak = a
        }
        val rms = (sqrt(sq / p.data.size.toDouble()) / 32767.0).toFloat()
        if (rms <= 0f || peak == 0) return p
        val maxGain = 10.0.pow(0.3).toFloat() // +6 dB
        val gain = min((TARGET_RMS / rms).coerceIn(1f / maxGain, maxGain), 31128.65f / peak.toFloat())
        if (abs(gain - 1f) < 0.05f) return p
        val out = ShortArray(p.data.size)
        for (i in p.data.indices) {
            out[i] = (p.data[i] * gain).roundToInt().coerceIn(-32768, 32767).toShort()
        }
        return Pcm(p.rate, out)
    }

    private fun trimSilence(p: Pcm): Pcm {
        val data = p.data
        var start = 0
        while (start < data.size && abs(data[start].toInt()) < TRIM_THRESHOLD) start++
        var end = data.size
        while (end > start && abs(data[end - 1].toInt()) < TRIM_THRESHOLD) end--
        if (start >= end) return p
        val pad = (p.rate * TRIM_KEEP_MS) / 1000
        val lo = (start - pad).coerceAtLeast(0)
        val hi = (end + pad).coerceAtMost(data.size)
        return Pcm(p.rate, data.copyOfRange(lo, hi))
    }

    private fun resample(p: Pcm, rate: Int): Pcm {
        if (p.rate == rate || p.data.isEmpty()) return Pcm(rate, p.data)
        val newLen = ((p.data.size.toLong() * rate.toLong()) / p.rate.toLong()).toInt()
        val out = ShortArray(newLen)
        val ratio = p.rate.toDouble() / rate.toDouble()
        val last = p.data.lastIndex
        for (i in 0 until newLen) {
            val pos = i * ratio
            val idx = pos.toInt().coerceIn(0, last)
            val frac = pos - idx
            val a = p.data[idx].toDouble()
            val b = p.data[min(idx + 1, last)].toDouble()
            out[i] = (a * (1.0 - frac) + b * frac).roundToInt().coerceIn(-32768, 32767).toShort()
        }
        return Pcm(rate, out)
    }
}
