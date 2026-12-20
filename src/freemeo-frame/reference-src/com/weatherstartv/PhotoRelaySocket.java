package com.weatherstartv;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.app.NotificationCompat;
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
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.java_websocket.WebSocketImpl;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: PhotoRelaySocket.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0016\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u000b\u0018\u0000 02\u00020\u0001:\u000201B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0010\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0005H\u0002J\b\u0010\u001a\u001a\u00020\u0018H\u0002J\u0010\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0005H\u0002J\u0012\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\u0006\u0010\u0019\u001a\u00020\u0005H\u0002J\r\u0010\u001e\u001a\u00020\u0018H\u0000¢\u0006\u0002\b\u001fJ\r\u0010 \u001a\u00020\u0018H\u0000¢\u0006\u0002\b!J\u0015\u0010\"\u001a\u00020\u00182\u0006\u0010#\u001a\u00020\u0005H\u0000¢\u0006\u0002\b$J\b\u0010%\u001a\u00020\u0018H\u0002J\u001a\u0010&\u001a\u0004\u0018\u00010'2\u0006\u0010(\u001a\u00020\u00052\u0006\u0010)\u001a\u00020\u0005H\u0002J\b\u0010*\u001a\u00020\u0018H\u0002J\u0006\u0010+\u001a\u00020\u0018J\u0006\u0010,\u001a\u00020\u0018J\u0018\u0010-\u001a\u00020\u00142\u0006\u0010.\u001a\u00020\u00052\u0006\u0010/\u001a\u00020\u001dH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001b\u0010\t\u001a\u00020\n8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\r\u0010\u000e\u001a\u0004\b\u000b\u0010\fR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\b\u0018\u00010\u0016R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/weatherstartv/PhotoRelaySocket;", "", "context", "Landroid/content/Context;", "deviceId", "", "(Landroid/content/Context;Ljava/lang/String;)V", "handler", "Landroid/os/Handler;", "musicApiService", "Lcom/weatherstartv/MusicApiService;", "getMusicApiService", "()Lcom/weatherstartv/MusicApiService;", "musicApiService$delegate", "Lkotlin/Lazy;", "reconnectAttempt", "", "reconnectDelays", "", "started", "", "wsClient", "Lcom/weatherstartv/PhotoRelaySocket$RelayWsClient;", "ack", "", "relayId", "connectInBackground", "downloadAndSave", "downloadRelay", "", "onConnected", "onConnected$app_release", "onDisconnected", "onDisconnected$app_release", "onWsMessage", NotificationCompat.CATEGORY_MESSAGE, "onWsMessage$app_release", "pollAndDownloadAll", "postJson", "Lorg/json/JSONObject;", "path", "body", "scheduleReconnect", "start", "stop", "writePhoto", "origName", "bytes", "Companion", "RelayWsClient", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoRelaySocket {
    private static final String BASE_URL = "https://falcontechnix.com/onthe8s/api.php";
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 15000;
    private static final String TAG = "PhotoRelaySocket";
    private static final String WS_URL = "wss://falcontechnix.com/onthe8s/api.php?action=relay_ws";
    private final Context context;
    private final String deviceId;
    private final Handler handler;

    /* JADX INFO: renamed from: musicApiService$delegate, reason: from kotlin metadata */
    private final Lazy musicApiService;
    private int reconnectAttempt;
    private final long[] reconnectDelays;
    private boolean started;
    private RelayWsClient wsClient;

    public PhotoRelaySocket(Context context, String deviceId) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(deviceId, "deviceId");
        this.context = context;
        this.deviceId = deviceId;
        this.musicApiService = LazyKt.lazy(new Function0<MusicApiService>() { // from class: com.weatherstartv.PhotoRelaySocket$musicApiService$2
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
        this.reconnectDelays = new long[]{DeviceOrientationRequest.OUTPUT_PERIOD_FAST, DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM, DeviceOrientationRequest.OUTPUT_PERIOD_DEFAULT, 40000, 60000};
    }

    private final MusicApiService getMusicApiService() {
        return (MusicApiService) this.musicApiService.getValue();
    }

    public final void start() {
        if (this.started) {
            return;
        }
        this.started = true;
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoRelaySocket$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                PhotoRelaySocket.start$lambda$1(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$1(PhotoRelaySocket this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            Result.Companion companion = Result.INSTANCE;
            Result.m408constructorimpl(MusicApiService.ensureApiKeySync$default(this$0.getMusicApiService(), false, 1, null));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        this$0.connectInBackground();
    }

    public final void stop() {
        this.started = false;
        this.handler.removeCallbacksAndMessages(null);
        RelayWsClient relayWsClient = this.wsClient;
        if (relayWsClient != null) {
            relayWsClient.close();
        }
        this.wsClient = null;
    }

    private final void scheduleReconnect() {
        if (this.started) {
            long[] jArr = this.reconnectDelays;
            long j = jArr[Math.min(this.reconnectAttempt, jArr.length - 1)];
            this.reconnectAttempt++;
            Log.d(TAG, "reconnect in " + j + "ms (attempt " + this.reconnectAttempt + ')');
            this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.PhotoRelaySocket$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoRelaySocket.scheduleReconnect$lambda$3(this.f$0);
                }
            }, j);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void scheduleReconnect$lambda$3(final PhotoRelaySocket this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoRelaySocket$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                PhotoRelaySocket.scheduleReconnect$lambda$3$lambda$2(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void scheduleReconnect$lambda$3$lambda$2(PhotoRelaySocket this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.connectInBackground();
    }

    private final void connectInBackground() {
        if (this.started) {
            try {
                String apiKey = getMusicApiService().getApiKey();
                if (apiKey == null) {
                    scheduleReconnect();
                    return;
                }
                Triple<String, String, String> tripleSignRequestV2 = getMusicApiService().signRequestV2("relay_ws", apiKey, new byte[0], "GET");
                RelayWsClient relayWsClient = new RelayWsClient(this, new URI(WS_URL), MapsKt.mapOf(TuplesKt.to("X-OTE-Key", apiKey), TuplesKt.to("X-OTE-Timestamp", tripleSignRequestV2.component1()), TuplesKt.to("X-OTE-Nonce", tripleSignRequestV2.component2()), TuplesKt.to("X-OTE-Signature", tripleSignRequestV2.component3())));
                SSLContext sslContext = OteTls.INSTANCE.getSslContext();
                if (sslContext == null) {
                    scheduleReconnect();
                    return;
                }
                Socket socket = new Socket();
                socket.connect(new InetSocketAddress("falcontechnix.com", WebSocketImpl.DEFAULT_WSS_PORT), 5000);
                relayWsClient.setSocket(sslContext.getSocketFactory().createSocket(socket, "falcontechnix.com", WebSocketImpl.DEFAULT_WSS_PORT, true));
                this.wsClient = relayWsClient;
                if (!this.started) {
                    relayWsClient.close();
                } else {
                    relayWsClient.connect();
                }
            } catch (Exception e) {
                Log.w(TAG, "connect failed: " + e.getMessage());
                scheduleReconnect();
            }
        }
    }

    public final void onConnected$app_release() {
        this.reconnectAttempt = 0;
        Log.d(TAG, "relay_ws: connected");
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoRelaySocket$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                PhotoRelaySocket.onConnected$lambda$6(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onConnected$lambda$6(PhotoRelaySocket this$0) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            Result.Companion companion = Result.INSTANCE;
            this$0.pollAndDownloadAll();
            objM408constructorimpl = Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
        if (thM411exceptionOrNullimpl != null) {
            Log.w(TAG, "catchup: " + thM411exceptionOrNullimpl.getMessage());
        }
    }

    public final void onDisconnected$app_release() {
        Log.d(TAG, "relay_ws: disconnected");
        scheduleReconnect();
    }

    public final void onWsMessage$app_release(String msg) {
        Intrinsics.checkNotNullParameter(msg, "msg");
        try {
            JSONObject jSONObject = new JSONObject(msg);
            if (Intrinsics.areEqual(jSONObject.optString("type"), "photo_ready")) {
                final String strOptString = jSONObject.optString("relay_id");
                Intrinsics.checkNotNull(strOptString);
                if (!(!StringsKt.isBlank(strOptString))) {
                    strOptString = null;
                }
                new Thread(new Runnable() { // from class: com.weatherstartv.PhotoRelaySocket$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhotoRelaySocket.onWsMessage$lambda$10(this.f$0, strOptString);
                    }
                }).start();
            }
        } catch (Exception unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onWsMessage$lambda$10(PhotoRelaySocket this$0, String str) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            Result.Companion companion = Result.INSTANCE;
            if (str != null) {
                this$0.downloadAndSave(str);
            } else {
                this$0.pollAndDownloadAll();
            }
            objM408constructorimpl = Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
        if (thM411exceptionOrNullimpl != null) {
            Log.w(TAG, "photo_ready handler: " + thM411exceptionOrNullimpl.getMessage());
        }
    }

    private final void pollAndDownloadAll() {
        JSONArray jSONArrayOptJSONArray;
        String string = new JSONObject().put("device_id", this.deviceId).toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        JSONObject jSONObjectPostJson = postJson("?action=photo_relay_poll", string);
        if (jSONObjectPostJson == null || (jSONArrayOptJSONArray = jSONObjectPostJson.optJSONArray("pending")) == null || jSONArrayOptJSONArray.length() == 0) {
            return;
        }
        Log.d(TAG, "relay catchup: " + jSONArrayOptJSONArray.length() + " pending");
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
                    downloadAndSave(strOptString);
                }
            }
        }
    }

    private final void downloadAndSave(String relayId) {
        byte[] bArrDownloadRelay = downloadRelay(relayId);
        if (bArrDownloadRelay == null) {
            return;
        }
        if (writePhoto("ot8_relay_" + System.currentTimeMillis() + ".jpg", bArrDownloadRelay)) {
            ack(relayId);
            Log.d(TAG, "relay photo saved: " + relayId + " (" + bArrDownloadRelay.length + " bytes)");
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

    /* JADX INFO: compiled from: PhotoRelaySocket.kt */
    @Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0002\u0010\u0007J\"\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\u00062\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0018\u0010\u000f\u001a\u00020\t2\u000e\u0010\u0010\u001a\n\u0018\u00010\u0011j\u0004\u0018\u0001`\u0012H\u0016J\u0012\u0010\u0013\u001a\u00020\t2\b\u0010\u0014\u001a\u0004\u0018\u00010\u0006H\u0016J\u0012\u0010\u0015\u001a\u00020\t2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\u0010\u0010\u0018\u001a\u00020\t2\u0006\u0010\u0019\u001a\u00020\u001aH\u0014¨\u0006\u001b"}, d2 = {"Lcom/weatherstartv/PhotoRelaySocket$RelayWsClient;", "Lorg/java_websocket/client/WebSocketClient;", "uri", "Ljava/net/URI;", "headers", "", "", "(Lcom/weatherstartv/PhotoRelaySocket;Ljava/net/URI;Ljava/util/Map;)V", "onClose", "", "code", "", "reason", "remote", "", "onError", "ex", "Ljava/lang/Exception;", "Lkotlin/Exception;", "onMessage", "message", "onOpen", "handshake", "Lorg/java_websocket/handshake/ServerHandshake;", "onSetSSLParameters", "sslParameters", "Ljavax/net/ssl/SSLParameters;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class RelayWsClient extends WebSocketClient {
        final /* synthetic */ PhotoRelaySocket this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public RelayWsClient(PhotoRelaySocket photoRelaySocket, URI uri, Map<String, String> headers) {
            super(uri, headers);
            Intrinsics.checkNotNullParameter(uri, "uri");
            Intrinsics.checkNotNullParameter(headers, "headers");
            this.this$0 = photoRelaySocket;
        }

        @Override // org.java_websocket.client.WebSocketClient
        public void onOpen(ServerHandshake handshake) {
            this.this$0.onConnected$app_release();
        }

        @Override // org.java_websocket.client.WebSocketClient
        public void onMessage(String message) {
            if (message != null) {
                this.this$0.onWsMessage$app_release(message);
            }
        }

        @Override // org.java_websocket.client.WebSocketClient
        public void onClose(int code, String reason, boolean remote) {
            this.this$0.onDisconnected$app_release();
        }

        @Override // org.java_websocket.client.WebSocketClient
        public void onError(Exception ex) {
            StringBuilder sb = new StringBuilder("ws error: ");
            sb.append(ex != null ? ex.getMessage() : null);
            Log.w(PhotoRelaySocket.TAG, sb.toString());
        }

        @Override // org.java_websocket.client.WebSocketClient
        protected void onSetSSLParameters(SSLParameters sslParameters) {
            Intrinsics.checkNotNullParameter(sslParameters, "sslParameters");
            if (Build.VERSION.SDK_INT >= 24) {
                super.onSetSSLParameters(sslParameters);
            }
        }
    }
}
