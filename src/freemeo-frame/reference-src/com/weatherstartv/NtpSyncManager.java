package com.weatherstartv;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import com.google.common.base.Ascii;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NtpSyncManager.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u000f\u0010\u0014\u001a\u0004\u0018\u00010\u0004H\u0002¢\u0006\u0002\u0010\u0015J\u000e\u0010\u0016\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013J\u0006\u0010\u0017\u001a\u00020\u0011J\b\u0010\u0018\u001a\u00020\u0011H\u0002J\b\u0010\u0019\u001a\u00020\u0011H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/weatherstartv/NtpSyncManager;", "", "()V", "NTP_DELTA", "", "NTP_HOST", "", "NTP_PORT", "", "SYNC_INTERVAL_MS", "TAG", "TIMEOUT_MS", "handler", "Landroid/os/Handler;", "syncRunnable", "Ljava/lang/Runnable;", "ensureNtpServerSetting", "", "context", "Landroid/content/Context;", "queryNtp", "()Ljava/lang/Long;", "start", "stop", "syncAndReschedule", "syncNow", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class NtpSyncManager {
    private static final long NTP_DELTA = 2208988800L;
    private static final int NTP_PORT = 123;
    private static final long SYNC_INTERVAL_MS = 86400000;
    private static final String TAG = "NtpSyncManager";
    private static final int TIMEOUT_MS = 5000;
    public static final NtpSyncManager INSTANCE = new NtpSyncManager();
    private static final String NTP_HOST = BuildConfig.NTP_HOST;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final Runnable syncRunnable = new Runnable() { // from class: com.weatherstartv.NtpSyncManager$$ExternalSyntheticLambda1
        @Override // java.lang.Runnable
        public final void run() {
            NtpSyncManager.syncRunnable$lambda$0();
        }
    };

    private NtpSyncManager() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncRunnable$lambda$0() {
        INSTANCE.syncAndReschedule();
    }

    public final void start(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        ensureNtpServerSetting(context);
        new Thread(new Runnable() { // from class: com.weatherstartv.NtpSyncManager$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                NtpSyncManager.start$lambda$1();
            }
        }).start();
        handler.postDelayed(syncRunnable, SYNC_INTERVAL_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$1() {
        INSTANCE.syncNow();
    }

    public final void stop() {
        handler.removeCallbacks(syncRunnable);
    }

    private final void syncAndReschedule() {
        new Thread(new Runnable() { // from class: com.weatherstartv.NtpSyncManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                NtpSyncManager.syncAndReschedule$lambda$2();
            }
        }).start();
        handler.postDelayed(syncRunnable, SYNC_INTERVAL_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncAndReschedule$lambda$2() {
        INSTANCE.syncNow();
    }

    private final void ensureNtpServerSetting(Context context) {
        try {
            Settings.Global.putString(context.getContentResolver(), "ntp_server", NTP_HOST);
        } catch (Exception unused) {
        }
    }

    private final void syncNow() {
        Long lQueryNtp = queryNtp();
        if (lQueryNtp == null) {
            Log.w(TAG, "NTP query to " + NTP_HOST + " failed");
            return;
        }
        long jLongValue = lQueryNtp.longValue();
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = jLongValue - jCurrentTimeMillis;
        Log.d(TAG, "NTP offset: " + j + "ms (ntp=" + jLongValue + " sys=" + jCurrentTimeMillis + ')');
        if (Math.abs(j) < 1000) {
            Log.d(TAG, "Clock within 1s — no adjustment needed");
            return;
        }
        long j2 = jLongValue / ((long) 1000);
        try {
            int iWaitFor = Runtime.getRuntime().exec(new String[]{"su", "-c", "date @" + j2}).waitFor();
            if (iWaitFor == 0) {
                Log.i(TAG, "System clock set to " + j2 + " (offset was " + j + "ms)");
            } else {
                Log.w(TAG, "date command exited " + iWaitFor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to set clock via su: " + e);
        }
    }

    private final Long queryNtp() {
        try {
            DatagramSocket datagramSocket = new DatagramSocket();
            datagramSocket.setSoTimeout(5000);
            byte[] bArr = new byte[48];
            bArr[0] = Ascii.ESC;
            DatagramPacket datagramPacket = new DatagramPacket(bArr, 48, InetAddress.getByName(NTP_HOST), NTP_PORT);
            long jCurrentTimeMillis = System.currentTimeMillis();
            datagramSocket.send(datagramPacket);
            DatagramPacket datagramPacket2 = new DatagramPacket(new byte[48], 48);
            datagramSocket.receive(datagramPacket2);
            long jCurrentTimeMillis2 = System.currentTimeMillis();
            datagramSocket.close();
            byte[] data = datagramPacket2.getData();
            return Long.valueOf((((((((((long) data[40]) & 255) << 24) | ((((long) data[41]) & 255) << 16)) | ((((long) data[42]) & 255) << 8)) | (((long) data[43]) & 255)) - NTP_DELTA) * 1000) + ((((255 & ((long) data[47])) | ((((((long) data[44]) & 255) << 24) | ((((long) data[45]) & 255) << 16)) | ((((long) data[46]) & 255) << 8))) * 1000) >>> 32) + ((jCurrentTimeMillis2 - jCurrentTimeMillis) / ((long) 2)));
        } catch (Exception e) {
            Log.e(TAG, "NTP query error: " + e);
            return null;
        }
    }
}
