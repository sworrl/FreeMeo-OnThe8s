package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.android.gms.location.DeviceOrientationRequest;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: GooglePhotosAuthService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u008a\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010$\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0015\u0018\u0000 R2\u00020\u0001:\bQRSTUVWXB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0018\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0011H\u0002J6\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u00112\u0012\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u0019H\u0002J\u0012\u0010\u001a\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J\b\u0010\u001e\u001a\u0004\u0018\u00010\u0011J\b\u0010\u001f\u001a\u0004\u0018\u00010\u0011J\n\u0010 \u001a\u0004\u0018\u00010\u0011H\u0002J\u001a\u0010!\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0011H\u0002J\n\u0010\"\u001a\u0004\u0018\u00010\u0011H\u0002J\b\u0010#\u001a\u0004\u0018\u00010\u0011J\u0006\u0010$\u001a\u00020\nJ\u0010\u0010%\u001a\u00020\n2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J\u0006\u0010&\u001a\u00020\nJ\u0012\u0010'\u001a\u0004\u0018\u00010(2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J\u0012\u0010)\u001a\u0004\u0018\u00010\u001d2\u0006\u0010*\u001a\u00020\u0011H\u0002J2\u0010+\u001a\u00020\u000f2\u0006\u0010,\u001a\u00020-2\b\u0010.\u001a\u0004\u0018\u00010/2\u0006\u00100\u001a\u00020\u00112\u0006\u00101\u001a\u00020(2\u0006\u00102\u001a\u000203H\u0002J0\u00104\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u00112\u0014\b\u0002\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u0019H\u0002J0\u00105\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u001d2\u0014\b\u0002\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u0019H\u0002J\"\u00106\u001a\u0004\u0018\u00010\u00142\u0006\u00107\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u001dH\u0002J \u00108\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00112\u0006\u00109\u001a\u00020\u0011H\u0002J\u0018\u0010:\u001a\u00020\u00112\u0006\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020>H\u0002J\n\u0010?\u001a\u0004\u0018\u00010\u0011H\u0002J\u0014\u0010@\u001a\u0004\u0018\u00010\u00112\b\u00100\u001a\u0004\u0018\u00010\u0011H\u0002J\u001c\u0010A\u001a\u0004\u0018\u00010\u00142\b\u00100\u001a\u0004\u0018\u00010\u00112\u0006\u0010?\u001a\u00020\u0011H\u0002J\u001a\u0010B\u001a\u0004\u0018\u00010\u00142\u0006\u00100\u001a\u00020\u00112\u0006\u00101\u001a\u00020\u0011H\u0002J\n\u0010C\u001a\u0004\u0018\u00010DH\u0002J\u001a\u0010E\u001a\u0004\u0018\u00010\u00142\u0006\u00101\u001a\u00020\u00112\u0006\u0010F\u001a\u00020/H\u0002J\u0012\u0010G\u001a\u0004\u0018\u00010\u00142\u0006\u0010?\u001a\u00020\u0011H\u0002J\u000e\u0010H\u001a\u00020\u000f2\u0006\u00100\u001a\u00020\u0011J\u000e\u0010I\u001a\u00020\u000f2\u0006\u0010J\u001a\u00020\nJ\u0006\u0010K\u001a\u00020\u000fJ\u000e\u0010L\u001a\u00020\u000f2\u0006\u00102\u001a\u000203J\u0006\u0010M\u001a\u00020\u000fJ\u0010\u0010N\u001a\u00020\u000f2\u0006\u0010O\u001a\u00020\u001bH\u0002J\u0006\u0010P\u001a\u00020\nR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n \r*\u0004\u0018\u00010\f0\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006Y"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "falconAuthV2", "Lcom/weatherstartv/FalconAuthV2;", "mainHandler", "Landroid/os/Handler;", "pollingActive", "", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "clearSensitiveValue", "", "legacyKey", "", "secureKey", "executePostRequest", "Lcom/weatherstartv/GooglePhotosAuthService$HttpResult;", ImagesContract.URL, "contentType", "body", "headers", "", "extractTokenPayload", "Lcom/weatherstartv/GooglePhotosAuthService$TokenPayload;", "json", "Lorg/json/JSONObject;", "getAccessToken", "getClientId", "getRefreshToken", "getSensitiveValue", "getStoredClientId", "getValidAccessToken", "isAuthenticated", "looksLikeDeviceCodeResponse", "needsClientId", "parseDeviceCodeResponse", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeResponse;", "parseJsonObject", "raw", "pollForToken", "mode", "Lcom/weatherstartv/GooglePhotosAuthService$AuthMode;", "proxyFlow", "Lcom/weatherstartv/GooglePhotosAuthService$ProxyFlow;", "clientId", "deviceCode", "callback", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeCallback;", "postForm", "postJson", "postProxyJsonWithRatchetRetry", "action", "putSensitiveValue", "value", "readResponseBody", "conn", "Ljava/net/HttpURLConnection;", "code", "", "refreshToken", "requestDirectDeviceCode", "requestDirectRefresh", "requestDirectToken", "requestProxyDeviceCode", "Lcom/weatherstartv/GooglePhotosAuthService$ProxyDeviceCodeResult;", "requestProxyPoll", "flow", "requestProxyRefresh", "setClientId", "setUseProxy", "use", "signOut", "startDeviceCodeFlow", "stopPolling", "storeTokens", "tokens", "useProxy", "AuthMode", "Companion", "DeviceCodeCallback", "DeviceCodeResponse", "HttpResult", "ProxyDeviceCodeResult", "ProxyFlow", "TokenPayload", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GooglePhotosAuthService {
    private static final int CONNECT_TIMEOUT = 15000;
    private static final String DIRECT_DEVICE_CODE_URL = "https://oauth2.googleapis.com/device/code";
    private static final String DIRECT_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_CLIENT_ID = "client_id";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_TOKEN_EXPIRY = "token_expiry";
    private static final String KEY_USE_PROXY = "use_oauth_proxy";
    private static final String PREFS = "google_photos";
    private static final String PROXY_BASE = "https://falcontechnix.com/onthe8s/api.php";
    private static final int READ_TIMEOUT = 15000;
    private static final String SCOPE = "https://www.googleapis.com/auth/photoslibrary.readonly";
    private static final String SECURE_KEY_ACCESS_TOKEN = "photos_access_token";
    private static final String SECURE_KEY_CLIENT_ID = "photos_client_id";
    private static final String SECURE_KEY_REFRESH_TOKEN = "photos_refresh_token";
    private static final String TAG = "GooglePhotosAuth";
    private final Context context;
    private final FalconAuthV2 falconAuthV2;
    private final Handler mainHandler;
    private volatile boolean pollingActive;
    private final SharedPreferences prefs;

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0004\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004¨\u0006\u0005"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$AuthMode;", "", "(Ljava/lang/String;I)V", "PROXY", "DIRECT", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    enum AuthMode {
        PROXY,
        DIRECT;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<AuthMode> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\u0010\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u0006H&J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH&¨\u0006\n"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeCallback;", "", "onAuthorized", "", "onDeviceCode", "response", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeResponse;", "onError", "message", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface DeviceCodeCallback {
        void onAuthorized();

        void onDeviceCode(DeviceCodeResponse response);

        void onError(String message);
    }

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0003\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003¨\u0006\u0004"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$ProxyFlow;", "", "(Ljava/lang/String;I)V", "MODERN", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum ProxyFlow {
        MODERN;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<ProxyFlow> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[AuthMode.values().length];
            try {
                iArr[AuthMode.PROXY.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[AuthMode.DIRECT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public final void stopPolling() {
        this.pollingActive = false;
    }

    public GooglePhotosAuthService(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS, 0);
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.falconAuthV2 = new FalconAuthV2(context);
    }

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0082\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0012\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0013"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$HttpResult;", "", "code", "", "body", "", "(ILjava/lang/String;)V", "getBody", "()Ljava/lang/String;", "getCode", "()I", "component1", "component2", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class HttpResult {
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

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0011\u001a\u00020\u0012HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0014"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$ProxyDeviceCodeResult;", "", "response", "", "flow", "Lcom/weatherstartv/GooglePhotosAuthService$ProxyFlow;", "(Ljava/lang/String;Lcom/weatherstartv/GooglePhotosAuthService$ProxyFlow;)V", "getFlow", "()Lcom/weatherstartv/GooglePhotosAuthService$ProxyFlow;", "getResponse", "()Ljava/lang/String;", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class ProxyDeviceCodeResult {
        private final ProxyFlow flow;
        private final String response;

        public static /* synthetic */ ProxyDeviceCodeResult copy$default(ProxyDeviceCodeResult proxyDeviceCodeResult, String str, ProxyFlow proxyFlow, int i, Object obj) {
            if ((i & 1) != 0) {
                str = proxyDeviceCodeResult.response;
            }
            if ((i & 2) != 0) {
                proxyFlow = proxyDeviceCodeResult.flow;
            }
            return proxyDeviceCodeResult.copy(str, proxyFlow);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getResponse() {
            return this.response;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final ProxyFlow getFlow() {
            return this.flow;
        }

        public final ProxyDeviceCodeResult copy(String response, ProxyFlow flow) {
            Intrinsics.checkNotNullParameter(response, "response");
            Intrinsics.checkNotNullParameter(flow, "flow");
            return new ProxyDeviceCodeResult(response, flow);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ProxyDeviceCodeResult)) {
                return false;
            }
            ProxyDeviceCodeResult proxyDeviceCodeResult = (ProxyDeviceCodeResult) other;
            return Intrinsics.areEqual(this.response, proxyDeviceCodeResult.response) && this.flow == proxyDeviceCodeResult.flow;
        }

        public final ProxyFlow getFlow() {
            return this.flow;
        }

        public final String getResponse() {
            return this.response;
        }

        public int hashCode() {
            return (this.response.hashCode() * 31) + this.flow.hashCode();
        }

        public String toString() {
            return "ProxyDeviceCodeResult(response=" + this.response + ", flow=" + this.flow + ')';
        }

        public ProxyDeviceCodeResult(String response, ProxyFlow flow) {
            Intrinsics.checkNotNullParameter(response, "response");
            Intrinsics.checkNotNullParameter(flow, "flow");
            this.response = response;
            this.flow = flow;
        }
    }

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0082\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u000e\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0006HÆ\u0003J)\u0010\u0010\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0014\u001a\u00020\u0006HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0016"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$TokenPayload;", "", "accessToken", "", "refreshToken", "expiresIn", "", "(Ljava/lang/String;Ljava/lang/String;I)V", "getAccessToken", "()Ljava/lang/String;", "getExpiresIn", "()I", "getRefreshToken", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class TokenPayload {
        private final String accessToken;
        private final int expiresIn;
        private final String refreshToken;

        public static /* synthetic */ TokenPayload copy$default(TokenPayload tokenPayload, String str, String str2, int i, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                str = tokenPayload.accessToken;
            }
            if ((i2 & 2) != 0) {
                str2 = tokenPayload.refreshToken;
            }
            if ((i2 & 4) != 0) {
                i = tokenPayload.expiresIn;
            }
            return tokenPayload.copy(str, str2, i);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getAccessToken() {
            return this.accessToken;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getRefreshToken() {
            return this.refreshToken;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int getExpiresIn() {
            return this.expiresIn;
        }

        public final TokenPayload copy(String accessToken, String refreshToken, int expiresIn) {
            Intrinsics.checkNotNullParameter(accessToken, "accessToken");
            return new TokenPayload(accessToken, refreshToken, expiresIn);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TokenPayload)) {
                return false;
            }
            TokenPayload tokenPayload = (TokenPayload) other;
            return Intrinsics.areEqual(this.accessToken, tokenPayload.accessToken) && Intrinsics.areEqual(this.refreshToken, tokenPayload.refreshToken) && this.expiresIn == tokenPayload.expiresIn;
        }

        public final String getAccessToken() {
            return this.accessToken;
        }

        public final int getExpiresIn() {
            return this.expiresIn;
        }

        public final String getRefreshToken() {
            return this.refreshToken;
        }

        public int hashCode() {
            int iHashCode = this.accessToken.hashCode() * 31;
            String str = this.refreshToken;
            return ((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + this.expiresIn;
        }

        public String toString() {
            return "TokenPayload(accessToken=" + this.accessToken + ", refreshToken=" + this.refreshToken + ", expiresIn=" + this.expiresIn + ')';
        }

        public TokenPayload(String accessToken, String str, int i) {
            Intrinsics.checkNotNullParameter(accessToken, "accessToken");
            this.accessToken = accessToken;
            this.refreshToken = str;
            this.expiresIn = i;
        }
    }

    public final boolean useProxy() {
        return this.prefs.getBoolean(KEY_USE_PROXY, true);
    }

    public final void setUseProxy(boolean use) {
        this.prefs.edit().putBoolean(KEY_USE_PROXY, use).apply();
    }

    private final String getStoredClientId() {
        String sensitiveValue = getSensitiveValue(KEY_CLIENT_ID, SECURE_KEY_CLIENT_ID);
        if (sensitiveValue == null || !(!StringsKt.isBlank(sensitiveValue))) {
            return null;
        }
        return sensitiveValue;
    }

    public final String getClientId() {
        if (useProxy()) {
            return null;
        }
        return getStoredClientId();
    }

    public final void setClientId(String clientId) {
        Intrinsics.checkNotNullParameter(clientId, "clientId");
        String string = StringsKt.trim((CharSequence) clientId).toString();
        if (string.length() == 0) {
            clearSensitiveValue(KEY_CLIENT_ID, SECURE_KEY_CLIENT_ID);
        } else {
            putSensitiveValue(KEY_CLIENT_ID, SECURE_KEY_CLIENT_ID, string);
        }
    }

    public final boolean needsClientId() {
        return !useProxy() && getClientId() == null;
    }

    public final boolean isAuthenticated() {
        return (getRefreshToken() == null && getAccessToken() == null) ? false : true;
    }

    public final String getAccessToken() {
        return getSensitiveValue(KEY_ACCESS_TOKEN, SECURE_KEY_ACCESS_TOKEN);
    }

    public final String getValidAccessToken() {
        long j = this.prefs.getLong(KEY_TOKEN_EXPIRY, 0L);
        String accessToken = getAccessToken();
        return (accessToken == null || System.currentTimeMillis() >= j - ((long) 60000)) ? refreshToken() : accessToken;
    }

    public final void signOut() {
        this.prefs.edit().remove(KEY_TOKEN_EXPIRY).apply();
        clearSensitiveValue(KEY_ACCESS_TOKEN, SECURE_KEY_ACCESS_TOKEN);
        clearSensitiveValue(KEY_REFRESH_TOKEN, SECURE_KEY_REFRESH_TOKEN);
        this.pollingActive = false;
        Log.d(TAG, "Signed out");
    }

    /* JADX INFO: compiled from: GooglePhotosAuthService.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0012\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b¢\u0006\u0002\u0010\nJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u0016\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\bHÆ\u0003J\t\u0010\u0018\u001a\u00020\bHÆ\u0003JG\u0010\u0019\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\bHÆ\u0001J\u0013\u0010\u001a\u001a\u00020\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001d\u001a\u00020\bHÖ\u0001J\t\u0010\u001e\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\fR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\fR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\f¨\u0006\u001f"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeResponse;", "", "deviceCode", "", "userCode", "verificationUrl", "verificationUrlComplete", "expiresIn", "", "interval", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)V", "getDeviceCode", "()Ljava/lang/String;", "getExpiresIn", "()I", "getInterval", "getUserCode", "getVerificationUrl", "getVerificationUrlComplete", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class DeviceCodeResponse {
        private final String deviceCode;
        private final int expiresIn;
        private final int interval;
        private final String userCode;
        private final String verificationUrl;
        private final String verificationUrlComplete;

        public static /* synthetic */ DeviceCodeResponse copy$default(DeviceCodeResponse deviceCodeResponse, String str, String str2, String str3, String str4, int i, int i2, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                str = deviceCodeResponse.deviceCode;
            }
            if ((i3 & 2) != 0) {
                str2 = deviceCodeResponse.userCode;
            }
            String str5 = str2;
            if ((i3 & 4) != 0) {
                str3 = deviceCodeResponse.verificationUrl;
            }
            String str6 = str3;
            if ((i3 & 8) != 0) {
                str4 = deviceCodeResponse.verificationUrlComplete;
            }
            String str7 = str4;
            if ((i3 & 16) != 0) {
                i = deviceCodeResponse.expiresIn;
            }
            int i4 = i;
            if ((i3 & 32) != 0) {
                i2 = deviceCodeResponse.interval;
            }
            return deviceCodeResponse.copy(str, str5, str6, str7, i4, i2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getDeviceCode() {
            return this.deviceCode;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getUserCode() {
            return this.userCode;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getVerificationUrl() {
            return this.verificationUrl;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getVerificationUrlComplete() {
            return this.verificationUrlComplete;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final int getExpiresIn() {
            return this.expiresIn;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final int getInterval() {
            return this.interval;
        }

        public final DeviceCodeResponse copy(String deviceCode, String userCode, String verificationUrl, String verificationUrlComplete, int expiresIn, int interval) {
            Intrinsics.checkNotNullParameter(deviceCode, "deviceCode");
            Intrinsics.checkNotNullParameter(userCode, "userCode");
            Intrinsics.checkNotNullParameter(verificationUrl, "verificationUrl");
            return new DeviceCodeResponse(deviceCode, userCode, verificationUrl, verificationUrlComplete, expiresIn, interval);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DeviceCodeResponse)) {
                return false;
            }
            DeviceCodeResponse deviceCodeResponse = (DeviceCodeResponse) other;
            return Intrinsics.areEqual(this.deviceCode, deviceCodeResponse.deviceCode) && Intrinsics.areEqual(this.userCode, deviceCodeResponse.userCode) && Intrinsics.areEqual(this.verificationUrl, deviceCodeResponse.verificationUrl) && Intrinsics.areEqual(this.verificationUrlComplete, deviceCodeResponse.verificationUrlComplete) && this.expiresIn == deviceCodeResponse.expiresIn && this.interval == deviceCodeResponse.interval;
        }

        public final String getDeviceCode() {
            return this.deviceCode;
        }

        public final int getExpiresIn() {
            return this.expiresIn;
        }

        public final int getInterval() {
            return this.interval;
        }

        public final String getUserCode() {
            return this.userCode;
        }

        public final String getVerificationUrl() {
            return this.verificationUrl;
        }

        public final String getVerificationUrlComplete() {
            return this.verificationUrlComplete;
        }

        public int hashCode() {
            int iHashCode = ((((this.deviceCode.hashCode() * 31) + this.userCode.hashCode()) * 31) + this.verificationUrl.hashCode()) * 31;
            String str = this.verificationUrlComplete;
            return ((((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + this.expiresIn) * 31) + this.interval;
        }

        public String toString() {
            return "DeviceCodeResponse(deviceCode=" + this.deviceCode + ", userCode=" + this.userCode + ", verificationUrl=" + this.verificationUrl + ", verificationUrlComplete=" + this.verificationUrlComplete + ", expiresIn=" + this.expiresIn + ", interval=" + this.interval + ')';
        }

        public DeviceCodeResponse(String deviceCode, String userCode, String verificationUrl, String str, int i, int i2) {
            Intrinsics.checkNotNullParameter(deviceCode, "deviceCode");
            Intrinsics.checkNotNullParameter(userCode, "userCode");
            Intrinsics.checkNotNullParameter(verificationUrl, "verificationUrl");
            this.deviceCode = deviceCode;
            this.userCode = userCode;
            this.verificationUrl = verificationUrl;
            this.verificationUrlComplete = str;
            this.expiresIn = i;
            this.interval = i2;
        }
    }

    public final void startDeviceCodeFlow(final DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        final AuthMode authMode = useProxy() ? AuthMode.PROXY : AuthMode.DIRECT;
        final String storedClientId = getStoredClientId();
        if (authMode == AuthMode.DIRECT && storedClientId == null) {
            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    GooglePhotosAuthService.startDeviceCodeFlow$lambda$1(callback);
                }
            });
        } else {
            new Thread(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    GooglePhotosAuthService.startDeviceCodeFlow$lambda$7(authMode, storedClientId, this, callback);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startDeviceCodeFlow$lambda$1(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("No Google OAuth Client ID configured. Enable proxy mode or enter your own Client ID.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startDeviceCodeFlow$lambda$7(AuthMode configuredMode, String str, GooglePhotosAuthService this$0, final DeviceCodeCallback callback) {
        String response;
        ProxyFlow proxyFlow;
        String str2;
        Intrinsics.checkNotNullParameter(configuredMode, "$configuredMode");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(callback, "$callback");
        try {
            int i = WhenMappings.$EnumSwitchMapping$0[configuredMode.ordinal()];
            if (i == 1) {
                ProxyDeviceCodeResult proxyDeviceCodeResultRequestProxyDeviceCode = this$0.requestProxyDeviceCode();
                ProxyFlow flow = proxyDeviceCodeResultRequestProxyDeviceCode != null ? proxyDeviceCodeResultRequestProxyDeviceCode.getFlow() : null;
                response = proxyDeviceCodeResultRequestProxyDeviceCode != null ? proxyDeviceCodeResultRequestProxyDeviceCode.getResponse() : null;
                proxyFlow = flow;
            } else {
                if (i != 2) {
                    throw new NoWhenBranchMatchedException();
                }
                proxyFlow = null;
                response = this$0.requestDirectDeviceCode(str);
            }
            if (response == null && configuredMode == AuthMode.PROXY && (str2 = str) != null && !StringsKt.isBlank(str2)) {
                Log.w(TAG, "Proxy device-code request failed; retrying direct Google OAuth");
                configuredMode = AuthMode.DIRECT;
                response = this$0.requestDirectDeviceCode(str);
                if (response != null) {
                    this$0.setUseProxy(false);
                    Log.i(TAG, "Switched Google Photos auth mode to direct after proxy failure");
                }
            }
            AuthMode authMode = configuredMode;
            if (response == null) {
                final String str3 = authMode == AuthMode.PROXY ? "Falcon OAuth proxy is unavailable or rejected this device registration. Configure a Google OAuth Client ID to use direct mode." : "Failed to start direct Google OAuth device flow.";
                this$0.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        GooglePhotosAuthService.startDeviceCodeFlow$lambda$7$lambda$3(callback, str3);
                    }
                });
                return;
            }
            final DeviceCodeResponse deviceCodeResponse = this$0.parseDeviceCodeResponse(new JSONObject(response));
            if (deviceCodeResponse == null) {
                Log.e(TAG, "Device code response invalid: " + response);
                this$0.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        GooglePhotosAuthService.startDeviceCodeFlow$lambda$7$lambda$4(callback);
                    }
                });
                return;
            }
            Log.d(TAG, "Device code obtained, user_code=" + deviceCodeResponse.getUserCode());
            this$0.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    GooglePhotosAuthService.startDeviceCodeFlow$lambda$7$lambda$5(callback, deviceCodeResponse);
                }
            });
            if (str == null) {
                str = "";
            }
            this$0.pollForToken(authMode, proxyFlow, str, deviceCodeResponse, callback);
        } catch (Exception e) {
            Log.e(TAG, "Device code flow error: " + e.getMessage());
            this$0.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    GooglePhotosAuthService.startDeviceCodeFlow$lambda$7$lambda$6(callback, e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startDeviceCodeFlow$lambda$7$lambda$3(DeviceCodeCallback callback, String error) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        Intrinsics.checkNotNullParameter(error, "$error");
        callback.onError(error);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startDeviceCodeFlow$lambda$7$lambda$4(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("Auth response invalid: missing code or URL");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startDeviceCodeFlow$lambda$7$lambda$5(DeviceCodeCallback callback, DeviceCodeResponse deviceCodeResponse) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onDeviceCode(deviceCodeResponse);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startDeviceCodeFlow$lambda$7$lambda$6(DeviceCodeCallback callback, Exception e) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        Intrinsics.checkNotNullParameter(e, "$e");
        callback.onError("Auth error: " + e.getMessage());
    }

    /* JADX WARN: Code duplicated, block: B:109:0x01e3  */
    /* JADX WARN: Code duplicated, block: B:149:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:92:0x0190  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    private final void pollForToken(AuthMode mode, ProxyFlow proxyFlow, String clientId, DeviceCodeResponse deviceCode, final DeviceCodeCallback callback) {
        long j;
        HttpResult httpResultRequestProxyPoll;
        int i = 1;
        this.pollingActive = true;
        long jCurrentTimeMillis = System.currentTimeMillis() + (((long) deviceCode.getExpiresIn()) * 1000);
        long interval = ((long) deviceCode.getInterval()) * 1000;
        long j2 = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
        long jCoerceAtLeast = RangesKt.coerceAtLeast(interval, DeviceOrientationRequest.OUTPUT_PERIOD_FAST);
        while (this.pollingActive && System.currentTimeMillis() < jCurrentTimeMillis) {
            try {
                Thread.sleep(jCoerceAtLeast);
                if (!this.pollingActive) {
                    if (this.pollingActive) {
                        this.pollingActive = false;
                        this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda2
                            @Override // java.lang.Runnable
                            public final void run() {
                                GooglePhotosAuthService.pollForToken$lambda$13(callback);
                            }
                        });
                    }
                }
                try {
                    int i2 = WhenMappings.$EnumSwitchMapping$0[mode.ordinal()];
                    if (i2 != i) {
                        if (i2 != 2) {
                            throw new NoWhenBranchMatchedException();
                        }
                        try {
                            httpResultRequestProxyPoll = requestDirectToken(clientId, deviceCode.getDeviceCode());
                        } catch (Exception e) {
                            e = e;
                            j = j2;
                        }
                        j = j2;
                        Log.e(TAG, "Poll error: " + e.getMessage());
                        j2 = j;
                        i = 1;
                    } else {
                        httpResultRequestProxyPoll = requestProxyPoll(deviceCode.getDeviceCode(), proxyFlow == null ? ProxyFlow.MODERN : proxyFlow);
                    }
                    if (httpResultRequestProxyPoll != null) {
                        int code = httpResultRequestProxyPoll.getCode();
                        JSONObject jSONObject = new JSONObject(httpResultRequestProxyPoll.getBody());
                        TokenPayload tokenPayloadExtractTokenPayload = code == 200 ? extractTokenPayload(jSONObject) : null;
                        if (tokenPayloadExtractTokenPayload != null) {
                            storeTokens(tokenPayloadExtractTokenPayload);
                            this.pollingActive = false;
                            Log.d(TAG, "Authorization successful");
                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda8
                                @Override // java.lang.Runnable
                                public final void run() {
                                    GooglePhotosAuthService.pollForToken$lambda$8(callback);
                                }
                            });
                            return;
                        }
                        if (mode == AuthMode.PROXY && code == 200) {
                            try {
                                String strOptString = jSONObject.optString(NotificationCompat.CATEGORY_STATUS, "");
                                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                                String lowerCase = strOptString.toLowerCase(Locale.ROOT);
                                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                                switch (lowerCase.hashCode()) {
                                    case -1335395429:
                                        if (lowerCase.equals("denied")) {
                                            this.pollingActive = false;
                                            Log.w(TAG, "User denied access");
                                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda9
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    GooglePhotosAuthService.pollForToken$lambda$9(callback);
                                                }
                                            });
                                            return;
                                        }
                                        break;
                                    case -1313911455:
                                        if (lowerCase.equals("timeout")) {
                                            this.pollingActive = false;
                                            Log.w(TAG, "Device code expired");
                                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda10
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    GooglePhotosAuthService.pollForToken$lambda$10(callback);
                                                }
                                            });
                                            return;
                                        }
                                        break;
                                    case -1309235419:
                                        if (lowerCase.equals("expired")) {
                                            this.pollingActive = false;
                                            Log.w(TAG, "Device code expired");
                                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda10
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    GooglePhotosAuthService.pollForToken$lambda$10(callback);
                                                }
                                            });
                                            return;
                                        }
                                        break;
                                    case -682587753:
                                        if (lowerCase.equals("pending")) {
                                            i = 1;
                                            j2 = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                        }
                                        break;
                                    case -608496514:
                                        if (lowerCase.equals("rejected")) {
                                            this.pollingActive = false;
                                            Log.w(TAG, "User denied access");
                                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda9
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    GooglePhotosAuthService.pollForToken$lambda$9(callback);
                                                }
                                            });
                                            return;
                                        }
                                        break;
                                    case 40661574:
                                        if (lowerCase.equals("timed_out")) {
                                            this.pollingActive = false;
                                            Log.w(TAG, "Device code expired");
                                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda10
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    GooglePhotosAuthService.pollForToken$lambda$10(callback);
                                                }
                                            });
                                            return;
                                        }
                                        break;
                                    case 476588369:
                                        if (lowerCase.equals("cancelled")) {
                                            this.pollingActive = false;
                                            Log.w(TAG, "User denied access");
                                            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda9
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    GooglePhotosAuthService.pollForToken$lambda$9(callback);
                                                }
                                            });
                                            return;
                                        }
                                        break;
                                    default:
                                        break;
                                }
                            } catch (Exception e2) {
                                e = e2;
                                j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                            }
                        }
                        String strOptString2 = jSONObject.optString("error", "");
                        if (strOptString2 != null) {
                            switch (strOptString2.hashCode()) {
                                case -1916631087:
                                    j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                    if (!strOptString2.equals("authorization_pending")) {
                                        Log.w(TAG, "Poll response (" + mode + "): error=" + strOptString2 + ", code=" + code);
                                    }
                                    break;
                                case -444618026:
                                    j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                    if (strOptString2.equals("access_denied")) {
                                        this.pollingActive = false;
                                        Log.w(TAG, "User denied access");
                                        this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda11
                                            @Override // java.lang.Runnable
                                            public final void run() {
                                                GooglePhotosAuthService.pollForToken$lambda$11(callback);
                                            }
                                        });
                                        return;
                                    }
                                    Log.w(TAG, "Poll response (" + mode + "): error=" + strOptString2 + ", code=" + code);
                                    break;
                                case 772475936:
                                    if (!strOptString2.equals("slow_down")) {
                                        j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                        Log.w(TAG, "Poll response (" + mode + "): error=" + strOptString2 + ", code=" + code);
                                    } else {
                                        j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                        try {
                                            Thread.sleep(DeviceOrientationRequest.OUTPUT_PERIOD_FAST);
                                        } catch (Exception e3) {
                                            e = e3;
                                            Log.e(TAG, "Poll error: " + e.getMessage());
                                        }
                                    }
                                    break;
                                case 1612125279:
                                    if (strOptString2.equals("expired_token")) {
                                        this.pollingActive = false;
                                        Log.w(TAG, "Device code expired");
                                        this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda1
                                            @Override // java.lang.Runnable
                                            public final void run() {
                                                GooglePhotosAuthService.pollForToken$lambda$12(callback);
                                            }
                                        });
                                        return;
                                    }
                                    j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                    Log.w(TAG, "Poll response (" + mode + "): error=" + strOptString2 + ", code=" + code);
                                    break;
                                default:
                                    j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                                    Log.w(TAG, "Poll response (" + mode + "): error=" + strOptString2 + ", code=" + code);
                                    break;
                            }
                        } else {
                            j = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
                            Log.w(TAG, "Poll response (" + mode + "): error=" + strOptString2 + ", code=" + code);
                        }
                        j2 = j;
                        i = 1;
                    }
                } catch (Exception e4) {
                    e = e4;
                }
            } catch (InterruptedException unused) {
            }
        }
        if (this.pollingActive) {
            this.pollingActive = false;
            this.mainHandler.post(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthService$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    GooglePhotosAuthService.pollForToken$lambda$13(callback);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollForToken$lambda$8(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onAuthorized();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollForToken$lambda$9(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("Access denied by user");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollForToken$lambda$10(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("Authorization timed out");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollForToken$lambda$11(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("Access denied by user");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollForToken$lambda$12(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("Authorization timed out");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollForToken$lambda$13(DeviceCodeCallback callback) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.onError("Authorization timed out");
    }

    private final String refreshToken() {
        String refreshToken;
        HttpResult httpResultRequestProxyRefresh;
        AuthMode authMode = useProxy() ? AuthMode.PROXY : AuthMode.DIRECT;
        String storedClientId = getStoredClientId();
        if ((authMode == AuthMode.DIRECT && storedClientId == null) || (refreshToken = getRefreshToken()) == null) {
            return null;
        }
        try {
            int i = WhenMappings.$EnumSwitchMapping$0[authMode.ordinal()];
            if (i == 1) {
                httpResultRequestProxyRefresh = requestProxyRefresh(refreshToken);
            } else {
                if (i != 2) {
                    throw new NoWhenBranchMatchedException();
                }
                httpResultRequestProxyRefresh = requestDirectRefresh(storedClientId, refreshToken);
            }
            if (httpResultRequestProxyRefresh == null) {
                return null;
            }
            int code = httpResultRequestProxyRefresh.getCode();
            if (code != 200) {
                String body = httpResultRequestProxyRefresh.getBody();
                if (StringsKt.isBlank(body)) {
                    body = "HTTP " + code;
                }
                Log.e(TAG, "Token refresh failed: " + body);
                if (code == 400 || code == 401) {
                    signOut();
                }
                return null;
            }
            TokenPayload tokenPayloadExtractTokenPayload = extractTokenPayload(new JSONObject(httpResultRequestProxyRefresh.getBody()));
            if (tokenPayloadExtractTokenPayload == null) {
                Log.e(TAG, "Token refresh returned no access token: " + httpResultRequestProxyRefresh.getBody());
                return null;
            }
            storeTokens(tokenPayloadExtractTokenPayload);
            Log.d(TAG, "Token refreshed successfully");
            return tokenPayloadExtractTokenPayload.getAccessToken();
        } catch (Exception e) {
            Log.e(TAG, "Token refresh error: " + e.getMessage());
            return null;
        }
    }

    private final ProxyDeviceCodeResult requestProxyDeviceCode() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("action", "photos_auth_start");
        jSONObject.put("scope", SCOPE);
        HttpResult httpResultPostProxyJsonWithRatchetRetry = postProxyJsonWithRatchetRetry("photos_auth_start", "https://falcontechnix.com/onthe8s/api.php?action=photos_auth_start", jSONObject);
        if (httpResultPostProxyJsonWithRatchetRetry != null && httpResultPostProxyJsonWithRatchetRetry.getCode() == 200) {
            JSONObject jsonObject = parseJsonObject(httpResultPostProxyJsonWithRatchetRetry.getBody());
            if (jsonObject != null && looksLikeDeviceCodeResponse(jsonObject)) {
                return new ProxyDeviceCodeResult(httpResultPostProxyJsonWithRatchetRetry.getBody(), ProxyFlow.MODERN);
            }
            Log.w(TAG, "Modern proxy device-code response was not usable: " + httpResultPostProxyJsonWithRatchetRetry.getBody());
            return null;
        }
        Log.w(TAG, "Modern proxy device-code request returned no response");
        return null;
    }

    private final String requestDirectDeviceCode(String clientId) {
        if (clientId == null) {
            return null;
        }
        HttpResult httpResultPostForm$default = postForm$default(this, DIRECT_DEVICE_CODE_URL, "client_id=" + URLEncoder.encode(clientId, "UTF-8") + "&scope=" + URLEncoder.encode(SCOPE, "UTF-8"), null, 4, null);
        if (httpResultPostForm$default == null) {
            return null;
        }
        if (httpResultPostForm$default.getCode() != 200) {
            Log.e(TAG, "Direct device code request failed: " + httpResultPostForm$default.getBody());
            return null;
        }
        return httpResultPostForm$default.getBody();
    }

    private final HttpResult requestProxyPoll(String deviceCode, ProxyFlow flow) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("action", "photos_auth_poll");
        jSONObject.put("device_code", deviceCode);
        jSONObject.put("pairing_code", deviceCode);
        Unit unit = Unit.INSTANCE;
        return postProxyJsonWithRatchetRetry("photos_auth_poll", "https://falcontechnix.com/onthe8s/api.php?action=photos_auth_poll", jSONObject);
    }

    private final HttpResult requestDirectToken(String clientId, String deviceCode) {
        return postForm$default(this, DIRECT_TOKEN_URL, "client_id=" + URLEncoder.encode(clientId, "UTF-8") + "&device_code=" + URLEncoder.encode(deviceCode, "UTF-8") + "&grant_type=" + URLEncoder.encode("urn:ietf:params:oauth:grant_type:device_code", "UTF-8"), null, 4, null);
    }

    private final HttpResult requestProxyRefresh(String refreshToken) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("action", "photos_auth_refresh");
        jSONObject.put(KEY_REFRESH_TOKEN, refreshToken);
        Unit unit = Unit.INSTANCE;
        return postProxyJsonWithRatchetRetry("photos_auth_refresh", "https://falcontechnix.com/onthe8s/api.php?action=photos_auth_refresh", jSONObject);
    }

    private final HttpResult requestDirectRefresh(String clientId, String refreshToken) {
        if (clientId == null) {
            return null;
        }
        return postForm$default(this, DIRECT_TOKEN_URL, "client_id=" + URLEncoder.encode(clientId, "UTF-8") + "&refresh_token=" + URLEncoder.encode(refreshToken, "UTF-8") + "&grant_type=refresh_token", null, 4, null);
    }

    private static final HttpResult postProxyJsonWithRatchetRetry$postWithV2(JSONObject jSONObject, GooglePhotosAuthService googlePhotosAuthService, String str, String str2) {
        String string = jSONObject.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        FalconAuthV2 falconAuthV2 = googlePhotosAuthService.falconAuthV2;
        byte[] bytes = string.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        Map<String, String> mapBuildSignedPostHeaders = falconAuthV2.buildSignedPostHeaders(str, bytes);
        if (mapBuildSignedPostHeaders == null) {
            return null;
        }
        return googlePhotosAuthService.executePostRequest(str2, "application/json", string, mapBuildSignedPostHeaders);
    }

    private final HttpResult postProxyJsonWithRatchetRetry(String action, String url, JSONObject body) {
        HttpResult httpResultPostProxyJsonWithRatchetRetry$postWithV2 = postProxyJsonWithRatchetRetry$postWithV2(body, this, action, url);
        if (httpResultPostProxyJsonWithRatchetRetry$postWithV2 == null) {
            return null;
        }
        if (httpResultPostProxyJsonWithRatchetRetry$postWithV2.getCode() != 401 || !this.falconAuthV2.recoverFromAuthFailure(httpResultPostProxyJsonWithRatchetRetry$postWithV2.getCode(), httpResultPostProxyJsonWithRatchetRetry$postWithV2.getBody())) {
            return httpResultPostProxyJsonWithRatchetRetry$postWithV2;
        }
        Log.w(TAG, action + " hit a recoverable Falcon v2 auth error, retrying once");
        HttpResult httpResultPostProxyJsonWithRatchetRetry$postWithV3 = postProxyJsonWithRatchetRetry$postWithV2(body, this, action, url);
        return httpResultPostProxyJsonWithRatchetRetry$postWithV3 == null ? httpResultPostProxyJsonWithRatchetRetry$postWithV2 : httpResultPostProxyJsonWithRatchetRetry$postWithV3;
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0063  */
    /* JADX WARN: Code duplicated, block: B:21:0x008b  */
    /* JADX WARN: Code duplicated, block: B:28:0x00b1  */
    private final boolean looksLikeDeviceCodeResponse(JSONObject json) {
        boolean z;
        boolean z2;
        boolean z3;
        String strOptString = json.optString("verification_url", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        if (!StringsKt.isBlank(strOptString)) {
            z = true;
        } else {
            String strOptString2 = json.optString("verification_uri", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            if (!StringsKt.isBlank(strOptString2)) {
                z = true;
            } else {
                String strOptString3 = json.optString("verification_uri_complete", "");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                if (!StringsKt.isBlank(strOptString3)) {
                    z = true;
                } else {
                    String strOptString4 = json.optString("verification_url_complete", "");
                    Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                    if (!StringsKt.isBlank(strOptString4)) {
                        z = true;
                    } else {
                        String strOptString5 = json.optString("auth_url", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                        if (!StringsKt.isBlank(strOptString5)) {
                            z = true;
                        } else {
                            z = false;
                        }
                    }
                }
            }
        }
        String strOptString6 = json.optString("device_code", "");
        Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
        if (!StringsKt.isBlank(strOptString6)) {
            z2 = true;
        } else {
            String strOptString7 = json.optString("pairing_code", "");
            Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
            if (!StringsKt.isBlank(strOptString7)) {
                z2 = true;
            } else {
                z2 = false;
            }
        }
        String strOptString8 = json.optString("user_code", "");
        Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
        if (!StringsKt.isBlank(strOptString8)) {
            z3 = true;
        } else {
            String strOptString9 = json.optString("pairing_code", "");
            Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
            if (!StringsKt.isBlank(strOptString9)) {
                z3 = true;
            } else {
                z3 = false;
            }
        }
        return z2 && z3 && z;
    }

    /* JADX WARN: Code duplicated, block: B:21:0x008c  */
    /* JADX WARN: Code duplicated, block: B:24:0x00a1  */
    /* JADX WARN: Code duplicated, block: B:27:0x00b5  */
    /* JADX WARN: Code duplicated, block: B:29:0x00c1  */
    /* JADX WARN: Code duplicated, block: B:32:0x00ce  */
    /* JADX WARN: Code duplicated, block: B:34:0x00da  */
    /* JADX WARN: Code duplicated, block: B:36:0x00e6  */
    /* JADX WARN: Code duplicated, block: B:39:0x00f3  */
    private final DeviceCodeResponse parseDeviceCodeResponse(JSONObject json) throws JSONException {
        String str;
        String string;
        String strOptString;
        String str2;
        String strOptString2;
        String str3;
        String strOptString3;
        String strOptString4;
        String strOptString5 = json.optString("verification_url", "");
        Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
        if (!StringsKt.isBlank(strOptString5)) {
            string = json.getString("verification_url");
        } else {
            String strOptString6 = json.optString("verification_uri", "");
            Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
            if (!StringsKt.isBlank(strOptString6)) {
                string = json.getString("verification_uri");
            } else {
                String strOptString7 = json.optString("verification_uri_complete", "");
                Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
                if (!StringsKt.isBlank(strOptString7)) {
                    string = json.getString("verification_uri_complete");
                } else {
                    String strOptString8 = json.optString("verification_url_complete", "");
                    Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
                    if (!(!StringsKt.isBlank(strOptString8))) {
                        String strOptString9 = json.optString("auth_url", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
                        if (!StringsKt.isBlank(strOptString9)) {
                            string = json.getString("auth_url");
                        } else {
                            str = "";
                        }
                        strOptString = json.optString("device_code", "");
                        if (StringsKt.isBlank(strOptString)) {
                            strOptString = json.optString("pairing_code", "");
                        }
                        str2 = strOptString;
                        strOptString2 = json.optString("user_code", "");
                        if (StringsKt.isBlank(strOptString2)) {
                            strOptString2 = json.optString("pairing_code", "");
                        }
                        str3 = strOptString2;
                        Intrinsics.checkNotNull(str);
                        if (!StringsKt.isBlank(str)) {
                            Intrinsics.checkNotNull(str2);
                            if (!StringsKt.isBlank(str2)) {
                                Intrinsics.checkNotNull(str3);
                                if (!StringsKt.isBlank(str3)) {
                                    strOptString3 = json.optString("verification_uri_complete", "");
                                    if (StringsKt.isBlank(strOptString3)) {
                                        strOptString4 = json.optString("verification_url_complete", "");
                                        if (StringsKt.isBlank(strOptString4)) {
                                            String strOptString10 = json.optString("auth_url", "");
                                            strOptString4 = StringsKt.isBlank(strOptString10) ? null : strOptString10;
                                        }
                                        strOptString3 = strOptString4;
                                    }
                                    return new DeviceCodeResponse(str2, str3, str, strOptString3, RangesKt.coerceAtLeast(json.optInt("expires_in", 1800), 60), RangesKt.coerceAtLeast(json.optInt("interval", 5), 1));
                                }
                            }
                        }
                        return null;
                    }
                    string = json.getString("verification_url_complete");
                }
            }
        }
        str = string;
        strOptString = json.optString("device_code", "");
        if (StringsKt.isBlank(strOptString)) {
            strOptString = json.optString("pairing_code", "");
        }
        str2 = strOptString;
        strOptString2 = json.optString("user_code", "");
        if (StringsKt.isBlank(strOptString2)) {
            strOptString2 = json.optString("pairing_code", "");
        }
        str3 = strOptString2;
        Intrinsics.checkNotNull(str);
        if (!StringsKt.isBlank(str)) {
            Intrinsics.checkNotNull(str2);
            if (!StringsKt.isBlank(str2)) {
                Intrinsics.checkNotNull(str3);
                if (!StringsKt.isBlank(str3)) {
                    strOptString3 = json.optString("verification_uri_complete", "");
                    if (StringsKt.isBlank(strOptString3)) {
                        strOptString4 = json.optString("verification_url_complete", "");
                        if (StringsKt.isBlank(strOptString4)) {
                            String strOptString11 = json.optString("auth_url", "");
                            strOptString4 = StringsKt.isBlank(strOptString11) ? null : strOptString11;
                        }
                        strOptString3 = strOptString4;
                    }
                    return new DeviceCodeResponse(str2, str3, str, strOptString3, RangesKt.coerceAtLeast(json.optInt("expires_in", 1800), 60), RangesKt.coerceAtLeast(json.optInt("interval", 5), 1));
                }
            }
        }
        return null;
    }

    private final TokenPayload extractTokenPayload(JSONObject json) {
        String strOptString = json.optString(KEY_ACCESS_TOKEN, "");
        Intrinsics.checkNotNull(strOptString);
        if (!StringsKt.isBlank(strOptString)) {
            String strOptString2 = json.optString(KEY_REFRESH_TOKEN, "");
            return new TokenPayload(strOptString, StringsKt.isBlank(strOptString2) ? null : strOptString2, json.optInt("expires_in", 3600));
        }
        Iterator it = CollectionsKt.listOf((Object[]) new String[]{"tokens", "token", "data", "credentials"}).iterator();
        while (it.hasNext()) {
            JSONObject jSONObjectOptJSONObject = json.optJSONObject((String) it.next());
            if (jSONObjectOptJSONObject != null) {
                String strOptString3 = jSONObjectOptJSONObject.optString(KEY_ACCESS_TOKEN, "");
                Intrinsics.checkNotNull(strOptString3);
                if (!StringsKt.isBlank(strOptString3)) {
                    String strOptString4 = jSONObjectOptJSONObject.optString(KEY_REFRESH_TOKEN, "");
                    return new TokenPayload(strOptString3, StringsKt.isBlank(strOptString4) ? null : strOptString4, jSONObjectOptJSONObject.optInt("expires_in", json.optInt("expires_in", 3600)));
                }
            }
        }
        return null;
    }

    private final void storeTokens(TokenPayload tokens) {
        this.prefs.edit().putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() + (((long) tokens.getExpiresIn()) * 1000)).apply();
        putSensitiveValue(KEY_ACCESS_TOKEN, SECURE_KEY_ACCESS_TOKEN, tokens.getAccessToken());
        String refreshToken = tokens.getRefreshToken();
        if (refreshToken == null || StringsKt.isBlank(refreshToken)) {
            return;
        }
        putSensitiveValue(KEY_REFRESH_TOKEN, SECURE_KEY_REFRESH_TOKEN, tokens.getRefreshToken());
    }

    private final JSONObject parseJsonObject(String raw) {
        try {
            return new JSONObject(raw);
        } catch (Exception unused) {
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    static /* synthetic */ HttpResult postJson$default(GooglePhotosAuthService googlePhotosAuthService, String str, JSONObject jSONObject, Map map, int i, Object obj) {
        if ((i & 4) != 0) {
            map = MapsKt.emptyMap();
        }
        return googlePhotosAuthService.postJson(str, jSONObject, map);
    }

    private final HttpResult postJson(String url, JSONObject body, Map<String, String> headers) {
        String string = body.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return executePostRequest(url, "application/json", string, headers);
    }

    /* JADX WARN: Multi-variable type inference failed */
    static /* synthetic */ HttpResult postForm$default(GooglePhotosAuthService googlePhotosAuthService, String str, String str2, Map map, int i, Object obj) {
        if ((i & 4) != 0) {
            map = MapsKt.emptyMap();
        }
        return googlePhotosAuthService.postForm(str, str2, map);
    }

    private final HttpResult postForm(String url, String body, Map<String, String> headers) {
        return executePostRequest(url, "application/x-www-form-urlencoded", body, headers);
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
                    int responseCode = httpURLConnection.getResponseCode();
                    HttpResult httpResult = new HttpResult(responseCode, readResponseBody(httpURLConnection, responseCode));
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
            } catch (Exception e) {
                Log.e(TAG, "POST request failed (" + url + "): " + e.getMessage());
                httpURLConnection.disconnect();
                return null;
            }
        } catch (Throwable th3) {
            httpURLConnection.disconnect();
            throw th3;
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

    private final String getRefreshToken() {
        return getSensitiveValue(KEY_REFRESH_TOKEN, SECURE_KEY_REFRESH_TOKEN);
    }

    private final String getSensitiveValue(String legacyKey, String secureKey) {
        String secure = SecurePrefs.INSTANCE.getSecure(this.context, secureKey);
        String str = secure;
        if (str != null && !StringsKt.isBlank(str)) {
            return secure;
        }
        String string = this.prefs.getString(legacyKey, null);
        if (string != null) {
            if (!(!StringsKt.isBlank(string))) {
                string = null;
            }
            if (string != null) {
                putSensitiveValue(legacyKey, secureKey, string);
                return string;
            }
        }
        return null;
    }

    private final void putSensitiveValue(String legacyKey, String secureKey, String value) {
        SecurePrefs.INSTANCE.putSecure(this.context, secureKey, value);
        this.prefs.edit().remove(legacyKey).apply();
    }

    private final void clearSensitiveValue(String legacyKey, String secureKey) {
        SecurePrefs.INSTANCE.remove(this.context, secureKey);
        this.prefs.edit().remove(legacyKey).apply();
    }
}
