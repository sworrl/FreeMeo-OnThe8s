package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.Signature;
import android.os.Build;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.os.EnvironmentCompat;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.common.net.HttpHeaders;
import com.google.crypto.tink.subtle.Hex;
import com.google.crypto.tink.subtle.Hkdf;
import com.google.crypto.tink.subtle.X25519;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: FalconAuthV2.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 22\u00020\u0001:\u0003234B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001c\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010\u000b\u001a\u00020\nH\u0002J$\u0010\f\u001a\u0010\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n\u0018\u00010\t2\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fJ\b\u0010\u0010\u001a\u00020\u0011H\u0002J\u0018\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0012\u0010\u0017\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0018\u001a\u00020\u0019H\u0002J6\u0010\u001a\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\u001c\u001a\u00020\n2\u0006\u0010\u001d\u001a\u00020\n2\u0006\u0010\u001e\u001a\u00020\n2\u0012\u0010\u001f\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\tH\u0002J\b\u0010 \u001a\u00020\nH\u0002J\b\u0010!\u001a\u00020\nH\u0002J\b\u0010\"\u001a\u00020\u000fH\u0002J\u0010\u0010#\u001a\u00020\n2\u0006\u0010$\u001a\u00020\u000fH\u0002J\u0018\u0010%\u001a\u00020\n2\u0006\u0010&\u001a\u00020\u000f2\u0006\u0010'\u001a\u00020\u000fH\u0002J\u0018\u0010(\u001a\u00020\n2\u0006\u0010&\u001a\u00020\u000f2\u0006\u0010'\u001a\u00020\u000fH\u0002J.\u0010)\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\u001c\u001a\u00020\n2\u0006\u0010\u001e\u001a\u00020*2\u0014\b\u0002\u0010\u001f\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\tJ\u0018\u0010+\u001a\u00020\n2\u0006\u0010,\u001a\u00020-2\u0006\u0010.\u001a\u00020\u0016H\u0002J\u0016\u0010/\u001a\u00020\u00192\u0006\u0010.\u001a\u00020\u00162\u0006\u0010\u001e\u001a\u00020\nJ\u0010\u00100\u001a\u00020\n2\u0006\u00101\u001a\u00020\u000fH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00065"}, d2 = {"Lcom/weatherstartv/FalconAuthV2;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "buildRegistrationHeaders", "", "", "devicePubHex", "buildSignedPostHeaders", "action", "bodyBytes", "", "clearSession", "", "deriveMessageKey", "state", "Lcom/weatherstartv/FalconAuthV2$SessionState;", FalconAuthV2.KEY_COUNTER, "", "ensureRegistered", "force", "", "executePostRequest", "Lcom/weatherstartv/FalconAuthV2$HttpResult;", ImagesContract.URL, "contentType", "body", "headers", "getAppSigningCertHash", "getDeviceId", "getOrCreateDevicePrivate", "getOrCreateDevicePub", "devicePrivate", "hmacSha256Hex", "secret", "payload", "hmacSha512Hex", "postJson", "Lorg/json/JSONObject;", "readResponseBody", "conn", "Ljava/net/HttpURLConnection;", "code", "recoverFromAuthFailure", "sha512Hex", "data", "Companion", "HttpResult", "SessionState", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FalconAuthV2 {
    private static final String BASE_URL = "https://falcontechnix.com/onthe8s/api.php";
    private static final int CONNECT_TIMEOUT = 15000;
    private static final String KEY_COUNTER = "counter";
    private static final String KEY_DEVICE_PUB = "device_pub";
    private static final String KEY_ROOT_KEY_VERSION = "root_key_version";
    private static final String KEY_SERVER_PUB = "server_pub";
    private static final String PREFS = "falcon_auth_v2";
    private static final int READ_TIMEOUT = 15000;
    private static final String SECURE_KEY_DEVICE_PRIV = "falcon_v2_device_priv";
    private static final String TAG = "FalconAuthV2";
    private final Context context;
    private final SharedPreferences prefs;

    public FalconAuthV2(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS, 0);
    }

    /* JADX INFO: compiled from: FalconAuthV2.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0082\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\bHÆ\u0003J1\u0010\u0015\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\bHÆ\u0001J\u0013\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\bHÖ\u0001J\t\u0010\u001a\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000b¨\u0006\u001b"}, d2 = {"Lcom/weatherstartv/FalconAuthV2$SessionState;", "", "devicePrivate", "", "devicePubHex", "", "serverPub", "rootKeyVersion", "", "([BLjava/lang/String;[BI)V", "getDevicePrivate", "()[B", "getDevicePubHex", "()Ljava/lang/String;", "getRootKeyVersion", "()I", "getServerPub", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class SessionState {
        private final byte[] devicePrivate;
        private final String devicePubHex;
        private final int rootKeyVersion;
        private final byte[] serverPub;

        public static /* synthetic */ SessionState copy$default(SessionState sessionState, byte[] bArr, String str, byte[] bArr2, int i, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                bArr = sessionState.devicePrivate;
            }
            if ((i2 & 2) != 0) {
                str = sessionState.devicePubHex;
            }
            if ((i2 & 4) != 0) {
                bArr2 = sessionState.serverPub;
            }
            if ((i2 & 8) != 0) {
                i = sessionState.rootKeyVersion;
            }
            return sessionState.copy(bArr, str, bArr2, i);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final byte[] getDevicePrivate() {
            return this.devicePrivate;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getDevicePubHex() {
            return this.devicePubHex;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final byte[] getServerPub() {
            return this.serverPub;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final int getRootKeyVersion() {
            return this.rootKeyVersion;
        }

        public final SessionState copy(byte[] devicePrivate, String devicePubHex, byte[] serverPub, int rootKeyVersion) {
            Intrinsics.checkNotNullParameter(devicePrivate, "devicePrivate");
            Intrinsics.checkNotNullParameter(devicePubHex, "devicePubHex");
            Intrinsics.checkNotNullParameter(serverPub, "serverPub");
            return new SessionState(devicePrivate, devicePubHex, serverPub, rootKeyVersion);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof SessionState)) {
                return false;
            }
            SessionState sessionState = (SessionState) other;
            return Intrinsics.areEqual(this.devicePrivate, sessionState.devicePrivate) && Intrinsics.areEqual(this.devicePubHex, sessionState.devicePubHex) && Intrinsics.areEqual(this.serverPub, sessionState.serverPub) && this.rootKeyVersion == sessionState.rootKeyVersion;
        }

        public final byte[] getDevicePrivate() {
            return this.devicePrivate;
        }

        public final String getDevicePubHex() {
            return this.devicePubHex;
        }

        public final int getRootKeyVersion() {
            return this.rootKeyVersion;
        }

        public final byte[] getServerPub() {
            return this.serverPub;
        }

        public int hashCode() {
            return (((((Arrays.hashCode(this.devicePrivate) * 31) + this.devicePubHex.hashCode()) * 31) + Arrays.hashCode(this.serverPub)) * 31) + this.rootKeyVersion;
        }

        public String toString() {
            return "SessionState(devicePrivate=" + Arrays.toString(this.devicePrivate) + ", devicePubHex=" + this.devicePubHex + ", serverPub=" + Arrays.toString(this.serverPub) + ", rootKeyVersion=" + this.rootKeyVersion + ')';
        }

        public SessionState(byte[] devicePrivate, String devicePubHex, byte[] serverPub, int i) {
            Intrinsics.checkNotNullParameter(devicePrivate, "devicePrivate");
            Intrinsics.checkNotNullParameter(devicePubHex, "devicePubHex");
            Intrinsics.checkNotNullParameter(serverPub, "serverPub");
            this.devicePrivate = devicePrivate;
            this.devicePubHex = devicePubHex;
            this.serverPub = serverPub;
            this.rootKeyVersion = i;
        }
    }

    /* JADX INFO: compiled from: FalconAuthV2.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0012\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0013"}, d2 = {"Lcom/weatherstartv/FalconAuthV2$HttpResult;", "", "code", "", "body", "", "(ILjava/lang/String;)V", "getBody", "()Ljava/lang/String;", "getCode", "()I", "component1", "component2", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class HttpResult {
        private final String body;
        private final int code;

        public static /* synthetic */ HttpResult copy$default(HttpResult httpResult, int i, String str, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                i = httpResult.code;
            }
            if ((i2 & 2) != 0) {
                str = httpResult.body;
            }
            return httpResult.copy(i, str);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int getCode() {
            return this.code;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getBody() {
            return this.body;
        }

        public final HttpResult copy(int code, String body) {
            Intrinsics.checkNotNullParameter(body, "body");
            return new HttpResult(code, body);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof HttpResult)) {
                return false;
            }
            HttpResult httpResult = (HttpResult) other;
            return this.code == httpResult.code && Intrinsics.areEqual(this.body, httpResult.body);
        }

        public final String getBody() {
            return this.body;
        }

        public final int getCode() {
            return this.code;
        }

        public int hashCode() {
            return (this.code * 31) + this.body.hashCode();
        }

        public String toString() {
            return "HttpResult(code=" + this.code + ", body=" + this.body + ')';
        }

        public HttpResult(int i, String body) {
            Intrinsics.checkNotNullParameter(body, "body");
            this.code = i;
            this.body = body;
        }
    }

    public final synchronized Map<String, String> buildSignedPostHeaders(String action, byte[] bodyBytes) {
        Intrinsics.checkNotNullParameter(action, "action");
        Intrinsics.checkNotNullParameter(bodyBytes, "bodyBytes");
        SessionState sessionStateEnsureRegistered = ensureRegistered(false);
        Map<String, String> mapMapOf = null;
        if (sessionStateEnsureRegistered == null) {
            return null;
        }
        int i = this.prefs.getInt(KEY_COUNTER, 0) + 1;
        this.prefs.edit().putInt(KEY_COUNTER, i).apply();
        try {
            String strValueOf = String.valueOf(System.currentTimeMillis() / 1000);
            String str = "POST\n/onthe8s/api.php\n" + sha512Hex(bodyBytes) + '\n' + strValueOf + '\n' + i + '\n' + action;
            byte[] bArrDeriveMessageKey = deriveMessageKey(sessionStateEnsureRegistered, i);
            byte[] bytes = str.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            mapMapOf = MapsKt.mapOf(TuplesKt.to("X-OTE-Device-Pub", sessionStateEnsureRegistered.getDevicePubHex()), TuplesKt.to("X-OTE-Counter", String.valueOf(i)), TuplesKt.to("X-OTE-Timestamp", strValueOf), TuplesKt.to("X-OTE-Signature", hmacSha512Hex(bArrDeriveMessageKey, bytes)));
        } catch (Exception e) {
            Log.e(TAG, "Failed to build v2 headers: " + e.getMessage());
        }
        return mapMapOf;
    }

    /* JADX WARN: Code duplicated, block: B:38:0x008c  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public final synchronized boolean recoverFromAuthFailure(int code, String body) {
        int iOptInt;
        Intrinsics.checkNotNullParameter(body, "body");
        boolean z = false;
        if (code != 401) {
            return false;
        }
        try {
            JSONObject jSONObject = new JSONObject(body);
            String strOptString = jSONObject.optString("error", "");
            if (strOptString != null) {
                switch (strOptString.hashCode()) {
                    case -272376663:
                        if (strOptString.equals("unknown_device_pub")) {
                            if (ensureRegistered(true) != null) {
                                z = true;
                            }
                        }
                        break;
                    case 508787594:
                        if (strOptString.equals("counter_replay") && (iOptInt = jSONObject.optInt("last_seen", -1)) >= 0) {
                            this.prefs.edit().putInt(KEY_COUNTER, iOptInt).apply();
                            z = true;
                        }
                        break;
                    case 1069720514:
                        if (strOptString.equals("bad_counter")) {
                            this.prefs.edit().putInt(KEY_COUNTER, 0).apply();
                            z = true;
                        }
                        break;
                    case 1197767182:
                        if (strOptString.equals("bad_device_pub")) {
                            if (ensureRegistered(true) != null) {
                                z = true;
                            }
                        }
                        break;
                    case 1505065333:
                        if (strOptString.equals("signature_mismatch")) {
                            clearSession();
                            if (ensureRegistered(true) != null) {
                                z = true;
                            }
                        }
                        break;
                }
            }
            return z;
        } catch (Exception unused) {
            return false;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ HttpResult postJson$default(FalconAuthV2 falconAuthV2, String str, JSONObject jSONObject, Map map, int i, Object obj) {
        if ((i & 4) != 0) {
            map = MapsKt.emptyMap();
        }
        return falconAuthV2.postJson(str, jSONObject, map);
    }

    public final HttpResult postJson(String url, JSONObject body, Map<String, String> headers) {
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(body, "body");
        Intrinsics.checkNotNullParameter(headers, "headers");
        String string = body.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return executePostRequest(url, "application/json", string, headers);
    }

    private final SessionState ensureRegistered(boolean force) throws JSONException {
        byte[] orCreateDevicePrivate = getOrCreateDevicePrivate();
        String orCreateDevicePub = getOrCreateDevicePub(orCreateDevicePrivate);
        SessionState sessionState = null;
        if (!force) {
            String string = this.prefs.getString(KEY_SERVER_PUB, null);
            int i = this.prefs.getInt(KEY_ROOT_KEY_VERSION, 0);
            String str = string;
            if (str != null && !StringsKt.isBlank(str) && i > 0) {
                try {
                    byte[] bArrDecode = Hex.decode(string);
                    Intrinsics.checkNotNullExpressionValue(bArrDecode, "decode(...)");
                    return new SessionState(orCreateDevicePrivate, orCreateDevicePub, bArrDecode, i);
                } catch (Exception e) {
                    Log.w(TAG, "Stored Falcon v2 session was invalid, re-registering: " + e.getMessage());
                    clearSession();
                    return null;
                }
            }
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("action", "register_v2");
        jSONObject.put("device_id", getDeviceId());
        jSONObject.put(KEY_DEVICE_PUB, orCreateDevicePub);
        String str2 = Build.MODEL;
        String str3 = EnvironmentCompat.MEDIA_UNKNOWN;
        if (str2 == null) {
            str2 = EnvironmentCompat.MEDIA_UNKNOWN;
        } else {
            Intrinsics.checkNotNull(str2);
        }
        jSONObject.put("device_model", str2);
        String str4 = Build.VERSION.RELEASE;
        if (str4 != null) {
            Intrinsics.checkNotNull(str4);
            str3 = str4;
        }
        jSONObject.put("os_version", str3);
        jSONObject.put("app_version", BuildConfig.VERSION_NAME);
        HttpResult httpResultPostJson = postJson(BASE_URL, jSONObject, buildRegistrationHeaders(orCreateDevicePub));
        if (httpResultPostJson == null) {
            return null;
        }
        int code = httpResultPostJson.getCode();
        if (200 > code || code >= 300) {
            Log.e(TAG, "register_v2 failed (" + httpResultPostJson.getCode() + "): " + httpResultPostJson.getBody());
            return null;
        }
        try {
            JSONObject jSONObject2 = new JSONObject(httpResultPostJson.getBody());
            if (!Intrinsics.areEqual(jSONObject2.optString(NotificationCompat.CATEGORY_STATUS), "ok")) {
                Log.e(TAG, "register_v2 returned non-ok body: " + httpResultPostJson.getBody());
            } else {
                String string2 = jSONObject2.getString(KEY_SERVER_PUB);
                int i2 = jSONObject2.getInt(KEY_ROOT_KEY_VERSION);
                this.prefs.edit().putString(KEY_DEVICE_PUB, orCreateDevicePub).putString(KEY_SERVER_PUB, string2).putInt(KEY_ROOT_KEY_VERSION, i2).putInt(KEY_COUNTER, 0).apply();
                byte[] bArrDecode2 = Hex.decode(string2);
                Intrinsics.checkNotNullExpressionValue(bArrDecode2, "decode(...)");
                sessionState = new SessionState(orCreateDevicePrivate, orCreateDevicePub, bArrDecode2, i2);
            }
        } catch (Exception e2) {
            Log.e(TAG, "register_v2 parse failed: " + e2.getMessage());
        }
        return sessionState;
    }

    private final byte[] getOrCreateDevicePrivate() {
        String secure = SecurePrefs.INSTANCE.getSecure(this.context, SECURE_KEY_DEVICE_PRIV);
        String str = secure;
        if (str != null && !StringsKt.isBlank(str)) {
            byte[] bArrDecode = Hex.decode(secure);
            Intrinsics.checkNotNullExpressionValue(bArrDecode, "decode(...)");
            return bArrDecode;
        }
        byte[] bArrGeneratePrivateKey = X25519.generatePrivateKey();
        SecurePrefs securePrefs = SecurePrefs.INSTANCE;
        Context context = this.context;
        String strEncode = Hex.encode(bArrGeneratePrivateKey);
        Intrinsics.checkNotNullExpressionValue(strEncode, "encode(...)");
        securePrefs.putSecure(context, SECURE_KEY_DEVICE_PRIV, strEncode);
        Intrinsics.checkNotNull(bArrGeneratePrivateKey);
        return bArrGeneratePrivateKey;
    }

    private final String getOrCreateDevicePub(byte[] devicePrivate) {
        String string = this.prefs.getString(KEY_DEVICE_PUB, null);
        String str = string;
        if (str != null && !StringsKt.isBlank(str)) {
            return string;
        }
        String strEncode = Hex.encode(X25519.publicFromPrivate(devicePrivate));
        this.prefs.edit().putString(KEY_DEVICE_PUB, strEncode).apply();
        Intrinsics.checkNotNull(strEncode);
        return strEncode;
    }

    private final byte[] deriveMessageKey(SessionState state, int counter) throws GeneralSecurityException {
        byte[] bytes = ("ote-v2-root-v" + state.getRootKeyVersion()).getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bytes2 = "ote-v2-msg-".getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
        byte[] bArrComputeHkdf = Hkdf.computeHkdf("HmacSha512", Hkdf.computeHkdf("HmacSha512", X25519.computeSharedSecret(state.getDevicePrivate(), state.getServerPub()), new byte[0], bytes, 64), new byte[0], ArraysKt.plus(bytes2, new byte[]{(byte) ((counter >>> 24) & 255), (byte) ((counter >>> 16) & 255), (byte) ((counter >>> 8) & 255), (byte) (counter & 255)}), 64);
        Intrinsics.checkNotNullExpressionValue(bArrComputeHkdf, "computeHkdf(...)");
        return bArrComputeHkdf;
    }

    private final Map<String, String> buildRegistrationHeaders(String devicePubHex) {
        String strValueOf = String.valueOf(System.currentTimeMillis() / 1000);
        String appSigningCertHash = getAppSigningCertHash();
        byte[] bytes = ("register_v2|" + getDeviceId() + '|' + devicePubHex + '|' + strValueOf).getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bytes2 = appSigningCertHash.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
        return MapsKt.mapOf(TuplesKt.to("X-OTE-Reg-Signature", hmacSha256Hex(bytes2, bytes)), TuplesKt.to("X-OTE-Reg-Timestamp", strValueOf));
    }

    private final void clearSession() {
        this.prefs.edit().remove(KEY_SERVER_PUB).remove(KEY_ROOT_KEY_VERSION).remove(KEY_COUNTER).apply();
    }

    private final String getDeviceId() {
        String secure = SecurePrefs.INSTANCE.getSecure(this.context, "device_id");
        String str = secure;
        if (str != null && !StringsKt.isBlank(str) && secure.length() >= 8) {
            return secure;
        }
        String string = Settings.Secure.getString(this.context.getContentResolver(), "android_id");
        String str2 = string;
        if (str2 == null || StringsKt.isBlank(str2) || string.length() < 8) {
            String string2 = UUID.randomUUID().toString();
            Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
            string = StringsKt.replace$default(string2, "-", "", false, 4, (Object) null);
        }
        SecurePrefs securePrefs = SecurePrefs.INSTANCE;
        Context context = this.context;
        Intrinsics.checkNotNull(string);
        securePrefs.putSecure(context, "device_id", string);
        Intrinsics.checkNotNull(string);
        return string;
    }

    private final String getAppSigningCertHash() {
        Signature signature;
        try {
            Signature[] signatureArr = this.context.getPackageManager().getPackageInfo(this.context.getPackageName(), 64).signatures;
            if (signatureArr != null && (signature = (Signature) ArraysKt.firstOrNull(signatureArr)) != null) {
                String strEncodeToString = Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(signature.toByteArray()), 2);
                Intrinsics.checkNotNull(strEncodeToString);
                return strEncodeToString;
            }
            return EnvironmentCompat.MEDIA_UNKNOWN;
        } catch (Exception e) {
            Log.e(TAG, "Could not compute signing cert hash: " + e.getMessage());
            return EnvironmentCompat.MEDIA_UNKNOWN;
        }
    }

    private final HttpResult executePostRequest(String url, String contentType, String body, Map<String, String> headers) throws IOException {
        URLConnection uRLConnectionOpenConnection = new URL(url).openConnection();
        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
        httpURLConnection.setRequestMethod("POST");
        httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, contentType);
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            httpURLConnection.setRequestProperty(entry.getKey(), entry.getValue());
        }
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setDoOutput(true);
        try {
            try {
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(httpURLConnection.getOutputStream());
                try {
                    OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
                    outputStreamWriter2.write(body);
                    outputStreamWriter2.flush();
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStreamWriter, null);
                    HttpResult httpResult = new HttpResult(httpURLConnection.getResponseCode(), readResponseBody(httpURLConnection, httpURLConnection.getResponseCode()));
                    httpURLConnection.disconnect();
                    return httpResult;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(outputStreamWriter, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                httpURLConnection.disconnect();
                throw th3;
            }
        } catch (Exception e) {
            Log.e(TAG, "Falcon v2 POST failed (" + url + "): " + e.getMessage());
            httpURLConnection.disconnect();
            return null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:6:0x000a A[Catch: Exception -> 0x0031, TryCatch #2 {Exception -> 0x0031, blocks: (B:4:0x0004, B:7:0x000e, B:10:0x0026, B:15:0x002d, B:16:0x0030, B:6:0x000a, B:8:0x001c, B:13:0x002b), top: B:23:0x0004, inners: #0, #1 }] */
    private final String readResponseBody(HttpURLConnection conn, int code) {
        InputStream errorStream;
        if (code >= 400) {
            try {
                errorStream = conn.getErrorStream();
                if (errorStream == null) {
                    errorStream = conn.getInputStream();
                }
            } catch (Exception unused) {
                return "HTTP " + code;
            }
        } else {
            errorStream = conn.getInputStream();
        }
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(errorStream));
        try {
            String text = TextStreamsKt.readText(bufferedReader);
            CloseableKt.closeFinally(bufferedReader, null);
            return text;
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                CloseableKt.closeFinally(bufferedReader, th);
                throw th2;
            }
        }
    }

    private final String sha512Hex(byte[] data) {
        byte[] bArrDigest = MessageDigest.getInstance("SHA-512").digest(data);
        Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
        return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.FalconAuthV2.sha512Hex.1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null);
    }

    private final String hmacSha256Hex(byte[] secret, byte[] payload) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        byte[] bArrDoFinal = mac.doFinal(payload);
        Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
        return ArraysKt.joinToString$default(bArrDoFinal, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.FalconAuthV2.hmacSha256Hex.1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null);
    }

    private final String hmacSha512Hex(byte[] secret, byte[] payload) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA512");
        mac.init(new SecretKeySpec(secret, "HmacSHA512"));
        byte[] bArrDoFinal = mac.doFinal(payload);
        Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
        return ArraysKt.joinToString$default(bArrDoFinal, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.FalconAuthV2.hmacSha512Hex.1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null);
    }
}
