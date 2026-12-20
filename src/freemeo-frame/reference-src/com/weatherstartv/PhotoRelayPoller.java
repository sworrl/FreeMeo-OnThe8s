package com.weatherstartv;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.android.gms.location.DeviceOrientationRequest;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: PhotoRelayPoller.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000K\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\t*\u0001\u0012\u0018\u0000 $2\u00020\u0001:\u0001$B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0005H\u0002J\u0012\u0010\u0017\u001a\u0004\u0018\u00010\u00182\u0006\u0010\u0016\u001a\u00020\u0005H\u0002J\b\u0010\u0019\u001a\u00020\u0010H\u0002J\b\u0010\u001a\u001a\u00020\u0015H\u0002J\u001a\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u001d\u001a\u00020\u00052\u0006\u0010\u001e\u001a\u00020\u0005H\u0002J\u0006\u0010\u001f\u001a\u00020\u0015J\u0006\u0010 \u001a\u00020\u0015J\u0018\u0010!\u001a\u00020\u00102\u0006\u0010\"\u001a\u00020\u00052\u0006\u0010#\u001a\u00020\u0018H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001b\u0010\t\u001a\u00020\n8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\r\u0010\u000e\u001a\u0004\b\u000b\u0010\fR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0013¨\u0006%"}, d2 = {"Lcom/weatherstartv/PhotoRelayPoller;", "", "context", "Landroid/content/Context;", "deviceId", "", "(Landroid/content/Context;Ljava/lang/String;)V", "handler", "Landroid/os/Handler;", "musicApiService", "Lcom/weatherstartv/MusicApiService;", "getMusicApiService", "()Lcom/weatherstartv/MusicApiService;", "musicApiService$delegate", "Lkotlin/Lazy;", "running", "", "tick", "com/weatherstartv/PhotoRelayPoller$tick$1", "Lcom/weatherstartv/PhotoRelayPoller$tick$1;", "ack", "", "relayId", "downloadRelay", "", "isEnabled", "pollOnce", "postJson", "Lorg/json/JSONObject;", "path", "body", "start", "stop", "writePhoto", "origName", "bytes", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoRelayPoller {
    private static final String BASE_URL = "https://falcontechnix.com/onthe8s/api.php";
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final long POLL_INTERVAL_MS = 60000;
    private static final int READ_TIMEOUT_MS = 15000;
    private static final String TAG = "PhotoRelayPoller";
    private final Context context;
    private final String deviceId;
    private final Handler handler;

    /* JADX INFO: renamed from: musicApiService$delegate, reason: from kotlin metadata */
    private final Lazy musicApiService;
    private boolean running;
    private final PhotoRelayPoller$tick$1 tick;

    public PhotoRelayPoller(Context context, String deviceId) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(deviceId, "deviceId");
        this.context = context;
        this.deviceId = deviceId;
        this.musicApiService = LazyKt.lazy(new Function0<MusicApiService>() { // from class: com.weatherstartv.PhotoRelayPoller$musicApiService$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final MusicApiService invoke() {
                return new MusicApiService(this.this$0.context);
            }
        });
        this.handler = new Handler(Looper.getMainLooper());
        this.tick = new PhotoRelayPoller$tick$1(this);
    }

    private final MusicApiService getMusicApiService() {
        return (MusicApiService) this.musicApiService.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$1(PhotoRelayPoller this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            Result.Companion companion = Result.INSTANCE;
            Result.m408constructorimpl(MusicApiService.ensureApiKeySync$default(this$0.getMusicApiService(), false, 1, null));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
    }

    public final void start() {
        if (this.running) {
            return;
        }
        this.running = true;
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoRelayPoller$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PhotoRelayPoller.start$lambda$1(this.f$0);
            }
        }).start();
        this.handler.postDelayed(this.tick, DeviceOrientationRequest.OUTPUT_PERIOD_FAST);
    }

    public final void stop() {
        this.running = false;
        this.handler.removeCallbacks(this.tick);
    }

    private final boolean isEnabled() {
        String string = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("relay_poll_enabled", "true");
        if (string == null) {
            string = "true";
        }
        return Intrinsics.areEqual(string, "true");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void pollOnce() {
        JSONArray jSONArrayOptJSONArray;
        if (isEnabled()) {
            String string = new JSONObject().put("device_id", this.deviceId).toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            JSONObject jSONObjectPostJson = postJson("?action=photo_relay_poll", string);
            if (jSONObjectPostJson == null || (jSONArrayOptJSONArray = jSONObjectPostJson.optJSONArray("pending")) == null || jSONArrayOptJSONArray.length() == 0) {
                return;
            }
            Log.d(TAG, "Relay queue has " + jSONArrayOptJSONArray.length() + " pending photo(s)");
            int length = jSONArrayOptJSONArray.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                if (jSONObjectOptJSONObject != null) {
                    String strOptString = jSONObjectOptJSONObject.optString("relay_id");
                    Intrinsics.checkNotNull(strOptString);
                    if (!(!StringsKt.isBlank(strOptString))) {
                        strOptString = null;
                    }
                    if (strOptString != null) {
                        String strOptString2 = jSONObjectOptJSONObject.optString("orig_name");
                        Intrinsics.checkNotNull(strOptString2);
                        String str = StringsKt.isBlank(strOptString2) ^ true ? strOptString2 : null;
                        if (str == null) {
                            str = "ot8_relay_" + System.currentTimeMillis() + ".jpg";
                        }
                        byte[] bArrDownloadRelay = downloadRelay(strOptString);
                        if (bArrDownloadRelay != null && writePhoto(str, bArrDownloadRelay)) {
                            ack(strOptString);
                            Log.d(TAG, "Relayed photo applied: " + str + " (" + bArrDownloadRelay.length + " bytes)");
                        }
                    }
                }
            }
        }
    }

    private final JSONObject postJson(String path, String body) {
        try {
            byte[] bytes = body.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            Map mapBuildSignedHeaders$default = MusicApiService.buildSignedHeaders$default(getMusicApiService(), StringsKt.substringBefore$default(StringsKt.substringAfter$default(path, "action=", (String) null, 2, (Object) null), "&", (String) null, 2, (Object) null), null, bytes, 2, null);
            URLConnection uRLConnectionOpenConnection = new URL(BASE_URL + path).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setConnectTimeout(5000);
            httpURLConnection.setReadTimeout(READ_TIMEOUT_MS);
            httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
            for (Map.Entry entry : mapBuildSignedHeaders$default.entrySet()) {
                httpURLConnection.setRequestProperty((String) entry.getKey(), (String) entry.getValue());
            }
            try {
                OutputStream outputStream = httpURLConnection.getOutputStream();
                try {
                    outputStream.write(bytes);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStream, null);
                    int responseCode = httpURLConnection.getResponseCode();
                    if (200 <= responseCode && responseCode < 300) {
                        InputStream inputStream = httpURLConnection.getInputStream();
                        Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                        Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                        BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                        try {
                            String text = TextStreamsKt.readText(bufferedReader);
                            CloseableKt.closeFinally(bufferedReader, null);
                            JSONObject jSONObject = new JSONObject(text);
                            httpURLConnection.disconnect();
                            return jSONObject;
                        } catch (Throwable th) {
                            try {
                                throw th;
                            } catch (Throwable th2) {
                                CloseableKt.closeFinally(bufferedReader, th);
                                throw th2;
                            }
                        }
                    }
                    httpURLConnection.disconnect();
                    return null;
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(outputStream, th3);
                        throw th4;
                    }
                }
            } catch (Throwable th5) {
                httpURLConnection.disconnect();
                throw th5;
            }
        } catch (Exception unused) {
            return null;
        }
    }

    private final byte[] downloadRelay(String relayId) {
        try {
            String string = new JSONObject().put("relay_id", relayId).toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            byte[] bytes = string.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            Map mapBuildSignedHeaders$default = MusicApiService.buildSignedHeaders$default(getMusicApiService(), "photo_relay_download", null, bytes, 2, null);
            URLConnection uRLConnectionOpenConnection = new URL("https://falcontechnix.com/onthe8s/api.php?action=photo_relay_download").openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setConnectTimeout(5000);
            httpURLConnection.setReadTimeout(READ_TIMEOUT_MS);
            httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
            for (Map.Entry entry : mapBuildSignedHeaders$default.entrySet()) {
                httpURLConnection.setRequestProperty((String) entry.getKey(), (String) entry.getValue());
            }
            try {
                OutputStream outputStream = httpURLConnection.getOutputStream();
                try {
                    outputStream.write(bytes);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStream, null);
                    int responseCode = httpURLConnection.getResponseCode();
                    if (200 <= responseCode && responseCode < 300) {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        InputStream inputStream = httpURLConnection.getInputStream();
                        try {
                            InputStream inputStream2 = inputStream;
                            Intrinsics.checkNotNull(inputStream2);
                            ByteStreamsKt.copyTo$default(inputStream2, byteArrayOutputStream, 0, 2, null);
                            CloseableKt.closeFinally(inputStream, null);
                            byte[] byteArray = byteArrayOutputStream.toByteArray();
                            httpURLConnection.disconnect();
                            return byteArray;
                        } catch (Throwable th) {
                            try {
                                throw th;
                            } catch (Throwable th2) {
                                CloseableKt.closeFinally(inputStream, th);
                                throw th2;
                            }
                        }
                    }
                    httpURLConnection.disconnect();
                    return null;
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(outputStream, th3);
                        throw th4;
                    }
                }
            } catch (Throwable th5) {
                httpURLConnection.disconnect();
                throw th5;
            }
        } catch (Exception unused) {
            return null;
        }
    }

    private final void ack(String relayId) {
        String string = new JSONObject().put("device_id", this.deviceId).put("relay_id", relayId).toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        postJson("?action=photo_relay_ack", string);
    }

    private final boolean writePhoto(String origName, byte[] bytes) {
        try {
            String strTake = StringsKt.take(new Regex("[^a-zA-Z0-9._-]").replace(origName, "_"), 120);
            File file = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
            try {
                file.mkdirs();
                File file2 = new File(file, ".write_test");
                FilesKt.writeBytes(file2, new byte[]{0});
                file2.delete();
            } catch (Exception unused) {
                file = new File(this.context.getExternalFilesDir(null), "photos");
                file.mkdirs();
            }
            File file3 = new File(file, "ot8_relay_" + System.currentTimeMillis() + '_' + strTake);
            FilesKt.writeBytes(file3, bytes);
            Intent intent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
            intent.setData(Uri.fromFile(file3));
            this.context.sendBroadcast(intent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "writePhoto failed: " + e.getMessage());
            return false;
        }
    }
}
