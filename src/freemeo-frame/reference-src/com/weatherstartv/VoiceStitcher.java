package com.weatherstartv;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.util.Log;
import android.view.Surface;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.location.DeviceOrientationRequest;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: VoiceStitcher.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000W\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0007*\u0001\u0004\u0018\u0000 #2\u00020\u0001:\u0002#$B\u0005¢\u0006\u0002\u0010\u0002J\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\rH\u0002J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u000bH\u0002J\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\rJ$\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00152\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00180\u0017J\u0018\u0010\u0019\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u000b2\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J(\u0010\u001c\u001a\u0004\u0018\u00010\u000b2\f\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u000b0\u001e2\u0006\u0010\u001f\u001a\u00020\u001b2\b\b\u0002\u0010 \u001a\u00020\u001bJ\u0006\u0010!\u001a\u00020\u0018J\u0010\u0010\"\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u000bH\u0002R\u0010\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0005R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/weatherstartv/VoiceStitcher;", "", "()V", "cache", "com/weatherstartv/VoiceStitcher$cache$1", "Lcom/weatherstartv/VoiceStitcher$cache$1;", "stopped", "Ljava/util/concurrent/atomic/AtomicBoolean;", "track", "Landroid/media/AudioTrack;", "decode", "Lcom/weatherstartv/VoiceStitcher$Pcm;", "file", "Ljava/io/File;", "level", "p", "load", "play", "", "pcm", "volume", "", "onDone", "Lkotlin/Function0;", "", "resample", "rate", "", "stitch", "clips", "", "gapMs", "fadeMs", "stop", "trimSilence", "Companion", "Pcm", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VoiceStitcher {
    private static final int MAX_CACHED = 160;
    private static final float MAX_GAIN_DB = 6.0f;
    private static final String TAG = "VoiceStitcher";
    private static final float TARGET_RMS = 0.075f;
    private static final int TRIM_KEEP_MS = 20;
    private static final float TRIM_THRESHOLD = 0.012f;
    private final VoiceStitcher$cache$1 cache = new VoiceStitcher$cache$1();
    private final AtomicBoolean stopped = new AtomicBoolean(false);
    private AudioTrack track;

    /* JADX INFO: compiled from: VoiceStitcher.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0017\n\u0002\b\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\t\u001a\u00020\u00038F¢\u0006\u0006\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000b¨\u0006\r"}, d2 = {"Lcom/weatherstartv/VoiceStitcher$Pcm;", "", "rate", "", "data", "", "(I[S)V", "getData", "()[S", "durationMs", "getDurationMs", "()I", "getRate", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Pcm {
        private final short[] data;
        private final int rate;

        public final short[] getData() {
            return this.data;
        }

        public final int getRate() {
            return this.rate;
        }

        public Pcm(int i, short[] data) {
            Intrinsics.checkNotNullParameter(data, "data");
            this.rate = i;
            this.data = data;
        }

        public final int getDurationMs() {
            int i = this.rate;
            if (i <= 0) {
                return 0;
            }
            return (int) ((((long) this.data.length) * 1000) / ((long) i));
        }
    }

    public final synchronized Pcm load(File file) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(file, "file");
        String str = file.getAbsolutePath() + ':' + file.lastModified();
        Pcm pcm = (Pcm) this.cache.get((Object) str);
        if (pcm != null) {
            return pcm;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            VoiceStitcher voiceStitcher = this;
            objM408constructorimpl = Result.m408constructorimpl(decode(file));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
        if (thM411exceptionOrNullimpl != null) {
            Log.w(TAG, "decode " + file.getName() + ": " + thM411exceptionOrNullimpl.getMessage());
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        Pcm pcm2 = (Pcm) objM408constructorimpl;
        if (pcm2 == null) {
            return null;
        }
        Pcm pcmTrimSilence = trimSilence(pcm2);
        this.cache.put(str, pcmTrimSilence);
        return pcmTrimSilence;
    }

    public static /* synthetic */ Pcm stitch$default(VoiceStitcher voiceStitcher, List list, int i, int i2, int i3, Object obj) {
        if ((i3 & 4) != 0) {
            i2 = 6;
        }
        return voiceStitcher.stitch(list, i, i2);
    }

    public final Pcm stitch(List<Pcm> clips, int gapMs, int fadeMs) {
        Intrinsics.checkNotNullParameter(clips, "clips");
        if (clips.isEmpty()) {
            return null;
        }
        List<Pcm> list = clips;
        Iterator<T> it = list.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int rate = ((Pcm) it.next()).getRate();
        while (it.hasNext()) {
            int rate2 = ((Pcm) it.next()).getRate();
            if (rate < rate2) {
                rate = rate2;
            }
        }
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        for (Pcm pcmResample : list) {
            if (pcmResample.getRate() != rate) {
                pcmResample = resample(pcmResample, rate);
            }
            arrayList.add(level(pcmResample));
        }
        ArrayList arrayList2 = arrayList;
        int i = (rate * gapMs) / 1000;
        int i2 = (rate * fadeMs) / 1000;
        Iterator it2 = arrayList2.iterator();
        int i3 = 0;
        int length = 0;
        while (it2.hasNext()) {
            length += ((Pcm) it2.next()).getData().length;
        }
        short[] sArr = new short[length + ((arrayList2.size() - 1) * i)];
        Iterator it3 = arrayList2.iterator();
        int i4 = 0;
        int length2 = 0;
        while (it3.hasNext()) {
            int i5 = i4 + 1;
            short[] data = ((Pcm) it3.next()).getData();
            System.arraycopy(data, i3, sArr, length2, data.length);
            int iMin = Math.min(i2, data.length / 2);
            for (int i6 = 0; i6 < iMin; i6++) {
                float f = i6 / iMin;
                int i7 = length2 + i6;
                sArr[i7] = (short) (sArr[i7] * f);
                int length3 = ((data.length + length2) - 1) - i6;
                sArr[length3] = (short) (sArr[length3] * f);
            }
            length2 += data.length;
            if (i4 < CollectionsKt.getLastIndex(arrayList2)) {
                length2 += i;
            }
            i4 = i5;
            i3 = 0;
        }
        return new Pcm(rate, sArr);
    }

    public final boolean play(final Pcm pcm, float volume, final Function0<Unit> onDone) {
        Intrinsics.checkNotNullParameter(pcm, "pcm");
        Intrinsics.checkNotNullParameter(onDone, "onDone");
        stop();
        this.stopped.set(false);
        final int length = pcm.getData().length * 2;
        int minBufferSize = AudioTrack.getMinBufferSize(pcm.getRate(), 4, 2);
        if (minBufferSize <= 0) {
            return false;
        }
        try {
            final AudioTrack audioTrack = new AudioTrack(new AudioAttributes.Builder().setUsage(11).setContentType(1).build(), new AudioFormat.Builder().setSampleRate(pcm.getRate()).setEncoding(2).setChannelMask(4).build(), Math.max(minBufferSize * 2, (pcm.getRate() / 2) * 2), 1, 0);
            if (audioTrack.getState() != 1) {
                audioTrack.release();
                return false;
            }
            audioTrack.setVolume(RangesKt.coerceIn(volume, 0.0f, 1.0f));
            this.track = audioTrack;
            new Thread(new Runnable() { // from class: com.weatherstartv.VoiceStitcher$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VoiceStitcher.play$lambda$9(audioTrack, length, pcm, this, onDone);
                }
            }, "voice-stitch").start();
            return true;
        } catch (Exception e) {
            Log.w(TAG, "AudioTrack: " + e.getMessage());
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:52:0x011e A[DONT_GENERATE] */
    public static final void play$lambda$9(AudioTrack at, int i, Pcm pcm, VoiceStitcher this$0, Function0 onDone) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(at, "$at");
        Intrinsics.checkNotNullParameter(pcm, "$pcm");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(onDone, "$onDone");
        try {
            at.play();
            ByteBuffer byteBufferOrder = ByteBuffer.allocate(i).order(ByteOrder.LITTLE_ENDIAN);
            byteBufferOrder.asShortBuffer().put(pcm.getData());
            byte[] bArrArray = byteBufferOrder.array();
            int i2 = 0;
            while (i2 < i && !this$0.stopped.get()) {
                int iWrite = at.write(bArrArray, i2, Math.min(i - i2, 8192));
                if (iWrite <= 0) {
                    break;
                } else {
                    i2 += iWrite;
                }
            }
            int length = pcm.getData().length;
            long jCurrentTimeMillis = System.currentTimeMillis() + ((long) pcm.getDurationMs()) + ((long) ConnectionResult.DRIVE_EXTERNAL_STORAGE_REQUIRED);
            while (!this$0.stopped.get() && System.currentTimeMillis() < jCurrentTimeMillis) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(Integer.valueOf(at.getPlaybackHeadPosition()));
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
                }
                Integer numValueOf = Integer.valueOf(length);
                if (Result.m414isFailureimpl(objM408constructorimpl)) {
                    objM408constructorimpl = numValueOf;
                }
                if (((Number) objM408constructorimpl).intValue() >= length - 1) {
                    break;
                } else {
                    Thread.sleep(20L);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "play: " + e.getMessage());
        } finally {
            try {
                Result.Companion companion3 = Result.INSTANCE;
                at.stop();
                Result.m408constructorimpl(Unit.INSTANCE);
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                Result.m408constructorimpl(ResultKt.createFailure(th2));
            }
            try {
                Result.Companion companion5 = Result.INSTANCE;
                at.release();
                Result.m408constructorimpl(Unit.INSTANCE);
            } catch (Throwable th3) {
                Result.Companion companion6 = Result.INSTANCE;
                Result.m408constructorimpl(ResultKt.createFailure(th3));
            }
            if (this$0.track == at) {
                this$0.track = null;
            }
            onDone.invoke();
        }
    }

    public final void stop() {
        Object objM408constructorimpl;
        this.stopped.set(true);
        AudioTrack audioTrack = this.track;
        if (audioTrack != null) {
            try {
                Result.Companion companion = Result.INSTANCE;
                VoiceStitcher voiceStitcher = this;
                audioTrack.pause();
                audioTrack.flush();
                objM408constructorimpl = Result.m408constructorimpl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            Result.m407boximpl(objM408constructorimpl);
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x00c3  */
    private final Pcm decode(File file) throws IOException {
        MediaFormat trackFormat;
        long j;
        MediaExtractor mediaExtractor = new MediaExtractor();
        mediaExtractor.setDataSource(file.getAbsolutePath());
        int trackCount = mediaExtractor.getTrackCount();
        int i = 0;
        int i2 = 0;
        while (true) {
            if (i2 >= trackCount) {
                i2 = -1;
                trackFormat = null;
                break;
            }
            trackFormat = mediaExtractor.getTrackFormat(i2);
            Intrinsics.checkNotNullExpressionValue(trackFormat, "getTrackFormat(...)");
            String string = trackFormat.getString("mime");
            if (string != null && StringsKt.startsWith$default(string, "audio/", false, 2, (Object) null)) {
                break;
            }
            i2++;
        }
        if (i2 < 0 || trackFormat == null) {
            mediaExtractor.release();
            return null;
        }
        mediaExtractor.selectTrack(i2);
        String string2 = trackFormat.getString("mime");
        Intrinsics.checkNotNull(string2);
        MediaCodec mediaCodecCreateDecoderByType = MediaCodec.createDecoderByType(string2);
        Intrinsics.checkNotNullExpressionValue(mediaCodecCreateDecoderByType, "createDecoderByType(...)");
        mediaCodecCreateDecoderByType.configure(trackFormat, (Surface) null, (MediaCrypto) null, 0);
        mediaCodecCreateDecoderByType.start();
        int integer = trackFormat.getInteger("sample-rate");
        String str = "channel-count";
        int integer2 = trackFormat.getInteger("channel-count");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
        int i3 = 0;
        boolean z = false;
        boolean z2 = false;
        while (!z && i3 < 2000) {
            if (z2) {
                j = 10000;
            } else {
                try {
                    int iDequeueInputBuffer = mediaCodecCreateDecoderByType.dequeueInputBuffer(DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM);
                    if (iDequeueInputBuffer >= 0) {
                        ByteBuffer inputBuffer = mediaCodecCreateDecoderByType.getInputBuffer(iDequeueInputBuffer);
                        Intrinsics.checkNotNull(inputBuffer);
                        int sampleData = mediaExtractor.readSampleData(inputBuffer, i);
                        if (sampleData < 0) {
                            j = DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM;
                            mediaCodecCreateDecoderByType.queueInputBuffer(iDequeueInputBuffer, 0, 0, 0L, 4);
                            z2 = true;
                        } else {
                            j = DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM;
                            mediaCodecCreateDecoderByType.queueInputBuffer(iDequeueInputBuffer, 0, sampleData, mediaExtractor.getSampleTime(), 0);
                            mediaExtractor.advance();
                        }
                    } else {
                        j = 10000;
                    }
                } catch (Throwable th) {
                    try {
                        Result.Companion companion = Result.INSTANCE;
                        mediaCodecCreateDecoderByType.stop();
                        Result.m408constructorimpl(Unit.INSTANCE);
                    } catch (Throwable th2) {
                        Result.Companion companion2 = Result.INSTANCE;
                        Result.m408constructorimpl(ResultKt.createFailure(th2));
                    }
                    mediaCodecCreateDecoderByType.release();
                    mediaExtractor.release();
                    throw th;
                }
            }
            int iDequeueOutputBuffer = mediaCodecCreateDecoderByType.dequeueOutputBuffer(bufferInfo, j);
            if (iDequeueOutputBuffer >= 0) {
                ByteBuffer outputBuffer = mediaCodecCreateDecoderByType.getOutputBuffer(iDequeueOutputBuffer);
                Intrinsics.checkNotNull(outputBuffer);
                if (bufferInfo.size > 0) {
                    byte[] bArr = new byte[bufferInfo.size];
                    outputBuffer.position(bufferInfo.offset);
                    outputBuffer.get(bArr);
                    byteArrayOutputStream.write(bArr);
                }
                mediaCodecCreateDecoderByType.releaseOutputBuffer(iDequeueOutputBuffer, false);
                int i4 = bufferInfo.flags & 4;
                bufferInfo = bufferInfo;
                byteArrayOutputStream = byteArrayOutputStream;
                i3 = i3;
                str = str;
                i = 0;
                if (i4 != 0) {
                    z = true;
                }
            } else {
                if (iDequeueOutputBuffer == -2) {
                    MediaFormat outputFormat = mediaCodecCreateDecoderByType.getOutputFormat();
                    Intrinsics.checkNotNullExpressionValue(outputFormat, "getOutputFormat(...)");
                    int integer3 = outputFormat.getInteger("sample-rate");
                    String str2 = str;
                    integer2 = outputFormat.getInteger(str2);
                    integer = integer3;
                    str = str2;
                    i3 = i3;
                } else {
                    i3++;
                    str = str;
                }
                i = 0;
            }
        }
        ByteArrayOutputStream byteArrayOutputStream2 = byteArrayOutputStream;
        try {
            Result.Companion companion3 = Result.INSTANCE;
            VoiceStitcher voiceStitcher = this;
            mediaCodecCreateDecoderByType.stop();
            Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th3) {
            Result.Companion companion4 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th3));
        }
        mediaCodecCreateDecoderByType.release();
        mediaExtractor.release();
        byte[] byteArray = byteArrayOutputStream2.toByteArray();
        int length = (byteArray.length / 2) / integer2;
        if (length <= 0) {
            return null;
        }
        ByteBuffer byteBufferOrder = ByteBuffer.wrap(byteArray).order(ByteOrder.LITTLE_ENDIAN);
        short[] sArr = new short[length];
        if (integer2 == 1) {
            byteBufferOrder.asShortBuffer().get(sArr);
        } else {
            ShortBuffer shortBufferAsShortBuffer = byteBufferOrder.asShortBuffer();
            for (int i5 = 0; i5 < length; i5++) {
                int i6 = 0;
                for (int i7 = 0; i7 < integer2; i7++) {
                    i6 += shortBufferAsShortBuffer.get((i5 * integer2) + i7);
                }
                sArr[i5] = (short) (i6 / integer2);
            }
        }
        return new Pcm(integer, sArr);
    }

    private final Pcm level(Pcm p) {
        if (p.getData().length == 0) {
            return p;
        }
        double d = 0.0d;
        int iAbs = 0;
        for (short s : p.getData()) {
            double d2 = s;
            d += d2 * d2;
            if (Math.abs((int) s) > iAbs) {
                iAbs = Math.abs((int) s);
            }
        }
        float fSqrt = ((float) Math.sqrt(d / ((double) p.getData().length))) / 32767;
        if (fSqrt <= 0.0f || iAbs == 0) {
            return p;
        }
        float fPow = (float) Math.pow(10.0d, 0.3d);
        float fMin = Math.min(RangesKt.coerceIn(TARGET_RMS / fSqrt, 1.0f / fPow, fPow), 31128.65f / iAbs);
        if (Math.abs(fMin - 1.0f) < 0.05f) {
            return p;
        }
        int length = p.getData().length;
        short[] sArr = new short[length];
        for (int i = 0; i < length; i++) {
            sArr[i] = (short) RangesKt.coerceIn(MathKt.roundToInt(p.getData()[i] * fMin), -32768, 32767);
        }
        return new Pcm(p.getRate(), sArr);
    }

    private final Pcm trimSilence(Pcm p) {
        short[] data = p.getData();
        int i = 0;
        while (i < data.length && Math.abs((int) data[i]) < 393) {
            i++;
        }
        int length = data.length;
        while (length > i && Math.abs((int) data[length - 1]) < 393) {
            length--;
        }
        if (i >= length) {
            return p;
        }
        int rate = (p.getRate() * 20) / 1000;
        return new Pcm(p.getRate(), ArraysKt.copyOfRange(data, Math.max(0, i - rate), Math.min(data.length, length + rate)));
    }

    private final Pcm resample(Pcm p, int rate) {
        if (p.getRate() == rate || p.getData().length == 0) {
            return new Pcm(rate, p.getData());
        }
        int length = (int) ((((long) p.getData().length) * ((long) rate)) / ((long) p.getRate()));
        short[] sArr = new short[length];
        double rate2 = ((double) p.getRate()) / ((double) rate);
        for (int i = 0; i < length; i++) {
            double d = ((double) i) * rate2;
            int iCoerceIn = RangesKt.coerceIn((int) d, 0, ArraysKt.getLastIndex(p.getData()));
            double d2 = d - ((double) iCoerceIn);
            sArr[i] = (short) RangesKt.coerceIn(MathKt.roundToInt((((double) p.getData()[iCoerceIn]) * (((double) 1) - d2)) + (((double) p.getData()[Math.min(iCoerceIn + 1, ArraysKt.getLastIndex(p.getData()))]) * d2)), -32768, 32767);
        }
        return new Pcm(rate, sArr);
    }
}
