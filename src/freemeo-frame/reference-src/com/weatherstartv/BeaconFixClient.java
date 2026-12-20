package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.webkit.ProxyConfig;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.android.gms.location.DeviceOrientationRequest;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: BeaconFixClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\b\u000b\u0018\u0000 42\u00020\u0001:\u00014B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\"\u001a\u00020\u0010H\u0002J\u0006\u0010#\u001a\u00020\bJ\b\u0010$\u001a\u0004\u0018\u00010%J\u0006\u0010&\u001a\u00020'J:\u0010(\u001a\u0010\u0012\u0004\u0012\u00020*\u0012\u0006\u0012\u0004\u0018\u00010\u00100)2\u0006\u0010+\u001a\u00020\u00102\u0006\u0010,\u001a\u00020\u00102\b\u0010-\u001a\u0004\u0018\u00010\u00102\b\u0010.\u001a\u0004\u0018\u00010\u0010H\u0002J\u0012\u0010/\u001a\u0004\u0018\u00010\u00102\b\b\u0002\u00100\u001a\u00020\u0010J\u000e\u00101\u001a\u00020'2\u0006\u00102\u001a\u00020\u0010J\u0006\u00103\u001a\u00020\u0018R\u0016\u0010\u0005\u001a\n \u0006*\u0004\u0018\u00010\u00030\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0007\u001a\u00020\b8F¢\u0006\u0006\u001a\u0004\b\t\u0010\nR\u0016\u0010\u000b\u001a\n \u0006*\u0004\u0018\u00010\f0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082D¢\u0006\u0002\n\u0000R\u0011\u0010\u000f\u001a\u00020\u00108F¢\u0006\u0006\u001a\u0004\b\u0011\u0010\u0012R\u0016\u0010\u0013\u001a\n \u0006*\u0004\u0018\u00010\f0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u0010@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0012R\"\u0010\u0019\u001a\u0004\u0018\u00010\u00182\b\u0010\u0015\u001a\u0004\u0018\u00010\u0018@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\u001c\u001a\u00020\b8F¢\u0006\u0006\u001a\u0004\b\u001d\u0010\nR\u001e\u0010\u001e\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u0010@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u0012R\u001e\u0010 \u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u0010@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0012¨\u00065"}, d2 = {"Lcom/weatherstartv/BeaconFixClient;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "appContext", "kotlin.jvm.PlatformType", "configured", "", "getConfigured", "()Z", "custom", "Landroid/content/SharedPreferences;", "discoverEveryMs", "", "host", "", "getHost", "()Ljava/lang/String;", LocationBridge.PREFS, "lastDiscoverMs", "<set-?>", "lastError", "getLastError", "Lorg/json/JSONObject;", "lastFixJson", "getLastFixJson", "()Lorg/json/JSONObject;", "paired", "getPaired", "pendingCode", "getPendingCode", "pendingId", "getPendingId", "base", "discoverIfDue", "fetchFix", "Lcom/weatherstartv/LocationWatcher$Fix;", "forget", "", ProxyConfig.MATCH_HTTP, "Lkotlin/Pair;", "", "method", ImagesContract.URL, "body", "token", "pair", "name", "setHost", "h", NotificationCompat.CATEGORY_STATUS, "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BeaconFixClient {
    public static final int DEFAULT_PORT = 47822;
    public static final String KEY_HOST = "beaconfix_host";
    public static final String KEY_TOKEN = "beaconfix_token";
    private static final int MAX_AGE_S = 7200;
    private static final String TAG = "BeaconFixClient";
    private final Context appContext;
    private final SharedPreferences custom;
    private final long discoverEveryMs;
    private final SharedPreferences kiosk;
    private volatile long lastDiscoverMs;
    private volatile String lastError;
    private volatile JSONObject lastFixJson;
    private volatile String pendingCode;
    private volatile String pendingId;

    public final String getLastError() {
        return this.lastError;
    }

    public final JSONObject getLastFixJson() {
        return this.lastFixJson;
    }

    public final String getPendingCode() {
        return this.pendingCode;
    }

    public final String getPendingId() {
        return this.pendingId;
    }

    public BeaconFixClient(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.appContext = context.getApplicationContext();
        this.custom = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        this.kiosk = context.getSharedPreferences(LocationBridge.PREFS, 0);
        this.pendingId = "";
        this.pendingCode = "";
        this.lastError = "";
        this.discoverEveryMs = 600000L;
    }

    public final String getHost() {
        String string = this.custom.getString(KEY_HOST, "");
        return string == null ? "" : string;
    }

    public final boolean getConfigured() {
        return !StringsKt.isBlank(getHost());
    }

    public final boolean getPaired() {
        String string = this.kiosk.getString(KEY_TOKEN, null);
        return !(string == null || StringsKt.isBlank(string));
    }

    private final String base() {
        String string = StringsKt.trim((CharSequence) getHost()).toString();
        StringBuilder sb = new StringBuilder("http://");
        if (!StringsKt.contains$default((CharSequence) string, (CharSequence) ":", false, 2, (Object) null)) {
            string = string + ":47822";
        }
        sb.append(string);
        sb.append("/api/v1");
        return sb.toString();
    }

    public final void setHost(String h) {
        Intrinsics.checkNotNullParameter(h, "h");
        this.custom.edit().putString(KEY_HOST, StringsKt.trim((CharSequence) h).toString()).apply();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public final boolean discoverIfDue() {
        if (System.currentTimeMillis() - this.lastDiscoverMs < this.discoverEveryMs) {
            return false;
        }
        this.lastDiscoverMs = System.currentTimeMillis();
        Object systemService = this.appContext.getSystemService("servicediscovery");
        final NsdManager nsdManager = systemService instanceof NsdManager ? (NsdManager) systemService : null;
        if (nsdManager == null) {
            return false;
        }
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        final Ref.ObjectRef objectRef = new Ref.ObjectRef();
        NsdManager.DiscoveryListener discoveryListener = new NsdManager.DiscoveryListener() { // from class: com.weatherstartv.BeaconFixClient$discoverIfDue$listener$1
            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onDiscoveryStarted(String t) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onDiscoveryStopped(String t) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onServiceLost(NsdServiceInfo s) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onStopDiscoveryFailed(String t, int e) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onStartDiscoveryFailed(String t, int e) {
                countDownLatch.countDown();
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onServiceFound(NsdServiceInfo s) {
                if (s == null || objectRef.element != null) {
                    return;
                }
                NsdManager nsdManager2 = nsdManager;
                final Ref.ObjectRef<String> objectRef2 = objectRef;
                final CountDownLatch countDownLatch2 = countDownLatch;
                nsdManager2.resolveService(s, new NsdManager.ResolveListener() { // from class: com.weatherstartv.BeaconFixClient$discoverIfDue$listener$1$onServiceFound$1
                    @Override // android.net.nsd.NsdManager.ResolveListener
                    public void onResolveFailed(NsdServiceInfo i, int e) {
                    }

                    /* JADX WARN: Type inference failed for: r4v2, types: [T, java.lang.String] */
                    @Override // android.net.nsd.NsdManager.ResolveListener
                    public void onServiceResolved(NsdServiceInfo i) {
                        InetAddress host;
                        String hostAddress = (i == null || (host = i.getHost()) == null) ? null : host.getHostAddress();
                        if (hostAddress == null) {
                            return;
                        }
                        objectRef2.element = hostAddress + ':' + i.getPort();
                        countDownLatch2.countDown();
                    }
                });
            }
        };
        try {
            try {
                try {
                    nsdManager.discoverServices("_beaconfix._tcp.", 1, discoveryListener);
                    countDownLatch.await(5L, TimeUnit.SECONDS);
                    Result.Companion companion = Result.INSTANCE;
                    BeaconFixClient beaconFixClient = this;
                    discoveryListener = discoveryListener;
                    nsdManager.stopServiceDiscovery(discoveryListener);
                    Result.m408constructorimpl(Unit.INSTANCE);
                } catch (Throwable th) {
                    try {
                        Result.Companion companion2 = Result.INSTANCE;
                        nsdManager.stopServiceDiscovery(discoveryListener);
                        Result.m408constructorimpl(Unit.INSTANCE);
                    } catch (Throwable th2) {
                        Result.Companion companion3 = Result.INSTANCE;
                        Result.m408constructorimpl(ResultKt.createFailure(th2));
                    }
                    throw th;
                }
            } catch (Exception e) {
                this.lastError = "discovery: " + e.getMessage();
                Result.Companion companion4 = Result.INSTANCE;
                discoveryListener = discoveryListener;
                nsdManager.stopServiceDiscovery(discoveryListener);
                Result.m408constructorimpl(Unit.INSTANCE);
            }
        } catch (Throwable th3) {
            Result.Companion companion5 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th3));
        }
        String str = (String) objectRef.element;
        if (str == null) {
            return false;
        }
        Log.i(TAG, "Discovered BeaconFix at " + str);
        setHost(str);
        return true;
    }

    public final void forget() {
        this.kiosk.edit().remove(KEY_TOKEN).apply();
        this.pendingId = "";
        this.pendingCode = "";
    }

    public final LocationWatcher.Fix fetchFix() {
        String string;
        Object objM408constructorimpl;
        if (!getConfigured() || (string = this.kiosk.getString(KEY_TOKEN, null)) == null) {
            return null;
        }
        Pair<Integer, String> pairHttp = http("GET", base() + "/location", null, string);
        int iIntValue = pairHttp.component1().intValue();
        String strComponent2 = pairHttp.component2();
        if (iIntValue == 401) {
            Log.w(TAG, "Token rejected — forgetting it");
            forget();
            return null;
        }
        if (iIntValue != 200 || strComponent2 == null) {
            return null;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            BeaconFixClient beaconFixClient = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(strComponent2));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        JSONObject jSONObject = (JSONObject) objM408constructorimpl;
        if (jSONObject == null) {
            return null;
        }
        this.lastFixJson = jSONObject;
        if (!jSONObject.optBoolean("valid", false)) {
            return null;
        }
        String strOptString = jSONObject.optString("source", "");
        if (Intrinsics.areEqual(strOptString, LocationWatcher.SRC_IP) || jSONObject.optInt("age_s", 0) > MAX_AGE_S) {
            return null;
        }
        double dOptDouble = jSONObject.optDouble(LocationBridge.KEY_LAT, Double.NaN);
        double dOptDouble2 = jSONObject.optDouble(LocationBridge.KEY_LON, Double.NaN);
        if (!LocationWatcher.INSTANCE.isValid(dOptDouble, dOptDouble2)) {
            return null;
        }
        StringBuilder sb = new StringBuilder("beaconfix/");
        String str = "starlink";
        if (!Intrinsics.areEqual(strOptString, "starlink")) {
            String strOptString2 = jSONObject.optString("provider", strOptString);
            if (!StringsKt.isBlank(strOptString2)) {
                strOptString = strOptString2;
            }
            str = strOptString;
        }
        sb.append(str);
        String string2 = sb.toString();
        String strOptString3 = jSONObject.optString("place", "");
        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
        return new LocationWatcher.Fix(dOptDouble, dOptDouble2, "", LocationWatcher.SRC_API, strOptString3, jSONObject.optDouble("accuracy", Double.NaN), string2, 0, 128, null);
    }

    public static /* synthetic */ String pair$default(BeaconFixClient beaconFixClient, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            str = "On the 8's frame";
        }
        return beaconFixClient.pair(str);
    }

    public final String pair(String name) {
        String strTake;
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(name, "name");
        if (!getConfigured()) {
            this.lastError = "beaconfix_host not set";
            return null;
        }
        Pair<Integer, String> pairHttp = http("POST", base() + "/pair", new JSONObject().put("name", name).put("scopes", new JSONArray().put("read")).toString(), null);
        int iIntValue = pairHttp.component1().intValue();
        String strComponent2 = pairHttp.component2();
        String str = "";
        if (iIntValue != 202 || strComponent2 == null) {
            StringBuilder sb = new StringBuilder("pair → HTTP ");
            sb.append(iIntValue);
            sb.append(' ');
            if (strComponent2 != null && (strTake = StringsKt.take(strComponent2, 80)) != null) {
                str = strTake;
            }
            sb.append(str);
            this.lastError = sb.toString();
            return null;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            BeaconFixClient beaconFixClient = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(strComponent2));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        JSONObject jSONObject = (JSONObject) objM408constructorimpl;
        if (jSONObject == null) {
            return null;
        }
        String strOptString = jSONObject.optString("id", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        this.pendingId = strOptString;
        String strOptString2 = jSONObject.optString("code", "");
        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
        this.pendingCode = strOptString2;
        new Thread(new Runnable() { // from class: com.weatherstartv.BeaconFixClient$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BeaconFixClient.pair$lambda$5(this.f$0);
            }
        }).start();
        return this.pendingCode;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pair$lambda$5(BeaconFixClient this$0) {
        JSONObject jSONObject;
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        long jCurrentTimeMillis = System.currentTimeMillis() + 600000;
        while (System.currentTimeMillis() < jCurrentTimeMillis && (!StringsKt.isBlank(this$0.pendingId))) {
            Pair<Integer, String> pairHttp = this$0.http("GET", this$0.base() + "/pair/" + this$0.pendingId, null, null);
            int iIntValue = pairHttp.component1().intValue();
            String strComponent2 = pairHttp.component2();
            if (iIntValue != 200 || strComponent2 == null) {
                jSONObject = null;
            } else {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(new JSONObject(strComponent2));
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
                }
                if (Result.m414isFailureimpl(objM408constructorimpl)) {
                    objM408constructorimpl = null;
                }
                jSONObject = (JSONObject) objM408constructorimpl;
            }
            String strOptString = jSONObject != null ? jSONObject.optString(NotificationCompat.CATEGORY_STATUS) : null;
            if (Intrinsics.areEqual(strOptString, "approved")) {
                this$0.kiosk.edit().putString(KEY_TOKEN, jSONObject.optString("token", "")).apply();
                Log.i(TAG, "Paired with BeaconFix at " + this$0.getHost());
                this$0.pendingId = "";
                this$0.pendingCode = "";
                return;
            }
            if (Intrinsics.areEqual(strOptString, "denied")) {
                this$0.lastError = "pairing denied";
                this$0.pendingId = "";
                this$0.pendingCode = "";
                return;
            }
            try {
                Thread.sleep(DeviceOrientationRequest.OUTPUT_PERIOD_FAST);
            } catch (InterruptedException unused) {
                return;
            }
        }
        if (!StringsKt.isBlank(this$0.pendingId)) {
            this$0.lastError = "pairing timed out";
            this$0.pendingId = "";
            this$0.pendingCode = "";
        }
    }

    public final JSONObject status() throws JSONException {
        JSONObject jSONObjectPut = new JSONObject().put("host", getHost()).put("configured", getConfigured()).put("paired", getPaired()).put("pendingCode", this.pendingCode).put("lastError", this.lastError);
        Object obj = this.lastFixJson;
        if (obj == null) {
            obj = JSONObject.NULL;
        }
        JSONObject jSONObjectPut2 = jSONObjectPut.put("lastFix", obj);
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut2, "put(...)");
        return jSONObjectPut2;
    }

    private final Pair<Integer, String> http(String method, String url, String body, String token) {
        Object objM408constructorimpl;
        String text;
        try {
            URLConnection uRLConnectionOpenConnection = new URL(url).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setRequestMethod(method);
            httpURLConnection.setConnectTimeout(4000);
            httpURLConnection.setReadTimeout(8000);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/9.5.2");
            if (token != null) {
                httpURLConnection.setRequestProperty(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            }
            if (body != null) {
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
                OutputStream outputStream = httpURLConnection.getOutputStream();
                try {
                    byte[] bytes = body.getBytes(Charsets.UTF_8);
                    Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                    outputStream.write(bytes);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStream, null);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(outputStream, th);
                        throw th2;
                    }
                }
            }
            int responseCode = httpURLConnection.getResponseCode();
            try {
                Result.Companion companion = Result.INSTANCE;
                BeaconFixClient beaconFixClient = this;
                InputStream errorStream = (200 > responseCode || responseCode >= 300) ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
                if (errorStream != null) {
                    Intrinsics.checkNotNull(errorStream);
                    Reader inputStreamReader = new InputStreamReader(errorStream, Charsets.UTF_8);
                    BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                    try {
                        text = TextStreamsKt.readText(bufferedReader);
                        CloseableKt.closeFinally(bufferedReader, null);
                    } catch (Throwable th3) {
                        try {
                            throw th3;
                        } catch (Throwable th4) {
                            CloseableKt.closeFinally(bufferedReader, th3);
                            throw th4;
                        }
                    }
                } else {
                    text = null;
                }
                objM408constructorimpl = Result.m408constructorimpl(text);
            } catch (Throwable th5) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th5));
            }
            if (Result.m414isFailureimpl(objM408constructorimpl)) {
                objM408constructorimpl = null;
            }
            httpURLConnection.disconnect();
            return TuplesKt.to(Integer.valueOf(responseCode), (String) objM408constructorimpl);
        } catch (Exception e) {
            this.lastError = url + " → " + e.getMessage();
            return TuplesKt.to(-1, null);
        }
    }
}
