package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.Signature;
import android.os.Build;
import android.provider.Settings;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;
import androidx.core.app.NotificationCompat;
import androidx.core.os.EnvironmentCompat;
import com.google.common.base.Ascii;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: MusicApiService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 Z2\u00020\u0001:\u0001ZB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u000b\u001a\u00020\fH\u0002J0\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f0\u000e2\u0006\u0010\u0010\u001a\u00020\u000f2\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u000f2\b\b\u0002\u0010\u0012\u001a\u00020\u0013J\u0010\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\fH\u0002J\u0006\u0010\u0016\u001a\u00020\u0017J\u0010\u0010\u0018\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\fH\u0002J\u0010\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u001a\u001a\u00020\u000fH\u0002J(\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u000f2\u0006\u0010\u001e\u001a\u00020\u00062\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\u001cH\u0002J\u0012\u0010\"\u001a\u0004\u0018\u00010\u000f2\b\b\u0002\u0010#\u001a\u00020\u001cJ\u0012\u0010$\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u001d\u001a\u00020\u000fH\u0002J+\u0010%\u001a\u00020\u00172#\u0010&\u001a\u001f\u0012\u0015\u0012\u0013\u0018\u00010\u000f¢\u0006\f\b(\u0012\b\b)\u0012\u0004\b\b(*\u0012\u0004\u0012\u00020\u00170'J\u0012\u0010+\u001a\u0004\u0018\u00010\u000f2\u0006\u0010!\u001a\u00020\u001cH\u0002J\b\u0010,\u001a\u0004\u0018\u00010\u000fJ\b\u0010-\u001a\u0004\u0018\u00010\u000fJ\b\u0010.\u001a\u00020\u000fH\u0002J\u0006\u0010/\u001a\u00020\u000fJ\u0010\u00100\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u001d\u001a\u00020\u000fJ\u000e\u00101\u001a\u00020\u000f2\u0006\u0010\u001d\u001a\u00020\u000fJ\b\u00102\u001a\u00020\u000fH\u0002J\u0010\u00103\u001a\u0002042\u0006\u00105\u001a\u00020\u000fH\u0002J\b\u00106\u001a\u00020\u000fH\u0002J\b\u00107\u001a\u00020\u000fH\u0002J\u000e\u00108\u001a\u00020\u000f2\u0006\u0010\u001d\u001a\u00020\u000fJ\u0006\u00109\u001a\u00020\u0017J\u0018\u0010:\u001a\u00020\u000f2\u0006\u0010;\u001a\u00020\u000f2\u0006\u0010<\u001a\u00020\u000fH\u0002J\u0018\u0010=\u001a\u00020\u000f2\u0006\u0010;\u001a\u00020\u000f2\u0006\u0010<\u001a\u00020\u000fH\u0002J\b\u0010>\u001a\u00020\fH\u0002J$\u0010?\u001a\u0004\u0018\u00010\f2\u0006\u00105\u001a\u00020\u000f2\u0006\u0010@\u001a\u00020\f2\b\u0010A\u001a\u0004\u0018\u00010\u000fH\u0002J\u0010\u0010B\u001a\u00020\u000f2\u0006\u0010C\u001a\u000204H\u0002J\u0010\u0010D\u001a\u00020\u00172\u0006\u0010E\u001a\u00020FH\u0002J+\u0010G\u001a\u00020\u00172#\u0010&\u001a\u001f\u0012\u0015\u0012\u0013\u0018\u00010\u000f¢\u0006\f\b(\u0012\b\b)\u0012\u0004\b\b(H\u0012\u0004\u0012\u00020\u00170'J\u0012\u0010I\u001a\u0004\u0018\u00010\u000f2\u0006\u0010J\u001a\u00020\u000fH\u0002J\u0010\u0010K\u001a\u00020\u00172\u0006\u0010L\u001a\u00020\fH\u0002J\u0010\u0010M\u001a\u00020\u000f2\u0006\u0010N\u001a\u00020\u000fH\u0002J\u0010\u0010O\u001a\u00020\u000f2\u0006\u0010P\u001a\u00020\u0013H\u0002J$\u0010Q\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f0R2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010H\u001a\u00020\u000fH\u0002J:\u0010S\u001a\u0014\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f0T2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010H\u001a\u00020\u000f2\u0006\u0010\u0012\u001a\u00020\u00132\b\b\u0002\u0010U\u001a\u00020\u000fJ\u0010\u0010V\u001a\u00020\u00172\u0006\u0010W\u001a\u00020\u000fH\u0002J\u000e\u0010X\u001a\u00020\u00172\u0006\u0010Y\u001a\u00020\fR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n \n*\u0004\u0018\u00010\t0\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006["}, d2 = {"Lcom/weatherstartv/MusicApiService;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "catalogStateFile", "Ljava/io/File;", "musicCacheDir", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "buildRegistrationBody", "Lorg/json/JSONObject;", "buildSignedHeaders", "", "", "action", "apiKeyOverride", "bodyBytes", "", "buildSongCacheFileName", "song", "clearApiKey", "", "computeSongSignature", "deleteCachedSongFile", "fileName", "downloadSongToCache", "", "songId", "cacheFile", "expectedSize", "", "retryOnAuth", "ensureApiKeySync", "forceRefresh", "ensureSongCached", "fetchCatalog", "callback", "Lkotlin/Function1;", "Lkotlin/ParameterName;", "name", "songsJson", "fetchCatalogInternal", "fetchCatalogSync", "getApiKey", "getAppSigningCertHash", "getAuthHeader", "getCachedSongFile", "getCachedStreamUrl", "getDeviceId", "getPinnedConnection", "Ljava/net/HttpURLConnection;", "urlStr", "getRegistrationId", "getScreenResolution", "getStreamUrl", "heartbeat", "hmacSha512", "payload", "secret", "hmacSign", "loadCatalogState", "postJson", "body", "authHeader", "readStream", "conn", "reconcileSongCache", "songs", "Lorg/json/JSONArray;", "register", "apiKey", "registerSync", "logContext", "saveCatalogState", "state", "sha256", "input", "sha512Hex", "data", "signRequest", "Lkotlin/Pair;", "signRequestV2", "Lkotlin/Triple;", "method", "storeApiKey", "key", "submitMetrics", "metrics", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MusicApiService {
    private static final String BASE_URL = "https://falcontechnix.com/onthe8s/api.php";
    private static final String CATALOG_STATE_FILE = "catalog_state.json";
    private static final int CONNECT_TIMEOUT = 15000;
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_API_KEY_CERT_HASH = "api_key_cert_hash";
    private static final String KEY_DEVICE_ID = "device_id";
    private static final String MUSIC_CACHE_DIR = "music-cache";
    private static final String PREFS = "music_api";
    private static final int READ_TIMEOUT = 15000;
    private static final String TAG = "MusicApiService";
    private final File catalogStateFile;
    private final Context context;
    private final File musicCacheDir;
    private final SharedPreferences prefs;

    public MusicApiService(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS, 0);
        File file = new File(context.getFilesDir(), MUSIC_CACHE_DIR);
        file.mkdirs();
        this.musicCacheDir = file;
        this.catalogStateFile = new File(file, CATALOG_STATE_FILE);
    }

    private final String getDeviceId() {
        String secure = SecurePrefs.INSTANCE.getSecure(this.context, KEY_DEVICE_ID);
        if (secure != null && secure.length() >= 8) {
            return secure;
        }
        String string = this.prefs.getString(KEY_DEVICE_ID, null);
        if (string != null && string.length() >= 8) {
            SecurePrefs.INSTANCE.putSecure(this.context, KEY_DEVICE_ID, string);
            this.prefs.edit().remove(KEY_DEVICE_ID).apply();
            return string;
        }
        String string2 = Settings.Secure.getString(this.context.getContentResolver(), "android_id");
        if (string2 == null || string2.length() < 8) {
            String string3 = UUID.randomUUID().toString();
            Intrinsics.checkNotNullExpressionValue(string3, "toString(...)");
            string2 = StringsKt.replace$default(string3, "-", "", false, 4, (Object) null);
        }
        SecurePrefs.INSTANCE.putSecure(this.context, KEY_DEVICE_ID, string2);
        return string2;
    }

    private final String getRegistrationId() throws NoSuchAlgorithmException, InvalidKeyException {
        String deviceId = getDeviceId();
        String appSigningCertHash = getAppSigningCertHash();
        Mac mac = Mac.getInstance("HmacSHA256");
        byte[] bytes = appSigningCertHash.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        mac.init(new SecretKeySpec(bytes, "HmacSHA256"));
        byte[] bytes2 = deviceId.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
        String strEncodeToString = Base64.encodeToString(mac.doFinal(bytes2), 2);
        Intrinsics.checkNotNullExpressionValue(strEncodeToString, "encodeToString(...)");
        return strEncodeToString;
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
            Log.e(TAG, "Could not get signing cert hash: " + e.getMessage());
            return EnvironmentCompat.MEDIA_UNKNOWN;
        }
    }

    private final String getScreenResolution() {
        try {
            Object systemService = this.context.getSystemService("window");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
            DisplayMetrics displayMetrics = new DisplayMetrics();
            ((WindowManager) systemService).getDefaultDisplay().getMetrics(displayMetrics);
            StringBuilder sb = new StringBuilder();
            sb.append(displayMetrics.widthPixels);
            sb.append('x');
            sb.append(displayMetrics.heightPixels);
            return sb.toString();
        } catch (Exception unused) {
            return EnvironmentCompat.MEDIA_UNKNOWN;
        }
    }

    public final String getApiKey() {
        String secure = SecurePrefs.INSTANCE.getSecure(this.context, "ote_api_key");
        if (secure == null) {
            secure = this.prefs.getString(KEY_API_KEY, null);
        }
        String str = secure;
        if (str == null || StringsKt.isBlank(str)) {
            return null;
        }
        String string = this.prefs.getString(KEY_API_KEY_CERT_HASH, null);
        String appSigningCertHash = getAppSigningCertHash();
        String str2 = string;
        if (str2 == null || StringsKt.isBlank(str2) || Intrinsics.areEqual(string, appSigningCertHash)) {
            return secure;
        }
        Log.w(TAG, "Stored Falcon API key was bound to a different signing cert; clearing it");
        clearApiKey();
        return null;
    }

    private final void storeApiKey(String key) {
        SecurePrefs.INSTANCE.putSecure(this.context, "ote_api_key", key);
        this.prefs.edit().putString(KEY_API_KEY, key).putString(KEY_API_KEY_CERT_HASH, getAppSigningCertHash()).apply();
    }

    public final void clearApiKey() {
        SecurePrefs.INSTANCE.remove(this.context, "ote_api_key");
        this.prefs.edit().remove(KEY_API_KEY).remove(KEY_API_KEY_CERT_HASH).apply();
    }

    public static /* synthetic */ String ensureApiKeySync$default(MusicApiService musicApiService, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        return musicApiService.ensureApiKeySync(z);
    }

    public final String ensureApiKeySync(boolean forceRefresh) {
        if (forceRefresh) {
            clearApiKey();
        }
        String apiKey = getApiKey();
        String str = apiKey;
        return (str == null || StringsKt.isBlank(str)) ? registerSync("Bootstrap register") : apiKey;
    }

    public static /* synthetic */ Map buildSignedHeaders$default(MusicApiService musicApiService, String str, String str2, byte[] bArr, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = null;
        }
        if ((i & 4) != 0) {
            bArr = new byte[0];
        }
        return musicApiService.buildSignedHeaders(str, str2, bArr);
    }

    /* JADX WARN: Code duplicated, block: B:11:0x0021  */
    /* JADX WARN: Code duplicated, block: B:9:0x001b  */
    public final Map<String, String> buildSignedHeaders(String action, String apiKeyOverride, byte[] bodyBytes) {
        Intrinsics.checkNotNullParameter(action, "action");
        Intrinsics.checkNotNullParameter(bodyBytes, "bodyBytes");
        if (apiKeyOverride == null) {
            apiKeyOverride = getApiKey();
            if (apiKeyOverride == null) {
                apiKeyOverride = "";
            }
        } else {
            if (!(!StringsKt.isBlank(apiKeyOverride))) {
                apiKeyOverride = null;
            }
            if (apiKeyOverride == null) {
                apiKeyOverride = getApiKey();
                if (apiKeyOverride == null) {
                    apiKeyOverride = "";
                }
            }
        }
        if (StringsKt.isBlank(apiKeyOverride)) {
            return MapsKt.emptyMap();
        }
        Triple tripleSignRequestV2$default = signRequestV2$default(this, action, apiKeyOverride, bodyBytes, null, 8, null);
        return MapsKt.mapOf(TuplesKt.to("X-OTE-Key", apiKeyOverride), TuplesKt.to("X-OTE-Timestamp", (String) tripleSignRequestV2$default.component1()), TuplesKt.to("X-OTE-Nonce", (String) tripleSignRequestV2$default.component2()), TuplesKt.to("X-OTE-Signature", (String) tripleSignRequestV2$default.component3()));
    }

    public final void register(final Function1<? super String, Unit> callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        new Thread(new Runnable() { // from class: com.weatherstartv.MusicApiService$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                MusicApiService.register$lambda$2(this.f$0, callback);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void register$lambda$2(MusicApiService this$0, Function1 callback) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(callback, "$callback");
        try {
            JSONObject jSONObjectPostJson = this$0.postJson(BASE_URL, this$0.buildRegistrationBody(), null);
            if (jSONObjectPostJson != null && Intrinsics.areEqual(jSONObjectPostJson.optString(NotificationCompat.CATEGORY_STATUS), "ok")) {
                String string = jSONObjectPostJson.getString(KEY_API_KEY);
                Intrinsics.checkNotNull(string);
                this$0.storeApiKey(string);
                Log.d(TAG, "Registered successfully, songs_available=" + jSONObjectPostJson.optInt("songs_available"));
                callback.invoke(string);
                return;
            }
            String strOptString = jSONObjectPostJson != null ? jSONObjectPostJson.optString("message", "unknown error") : null;
            if (strOptString == null) {
                strOptString = "no response";
            }
            Log.e(TAG, "Registration failed: " + strOptString);
            callback.invoke(null);
        } catch (Exception e) {
            Log.e(TAG, "Registration error: " + e.getMessage());
            callback.invoke(null);
        }
    }

    public final void fetchCatalog(final Function1<? super String, Unit> callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        new Thread(new Runnable() { // from class: com.weatherstartv.MusicApiService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                MusicApiService.fetchCatalog$lambda$3(this.f$0, callback);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchCatalog$lambda$3(MusicApiService this$0, Function1 callback) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(callback, "$callback");
        callback.invoke(this$0.fetchCatalogInternal(true));
    }

    public final String fetchCatalogSync() {
        return fetchCatalogInternal(true);
    }

    private final String registerSync(String logContext) {
        try {
            JSONObject jSONObjectPostJson = postJson(BASE_URL, buildRegistrationBody(), null);
            if (jSONObjectPostJson != null && Intrinsics.areEqual(jSONObjectPostJson.optString(NotificationCompat.CATEGORY_STATUS), "ok")) {
                String string = jSONObjectPostJson.getString(KEY_API_KEY);
                Intrinsics.checkNotNull(string);
                storeApiKey(string);
                return string;
            }
            String strOptString = jSONObjectPostJson != null ? jSONObjectPostJson.optString("message", "unknown error") : null;
            if (strOptString == null) {
                strOptString = "no response";
            }
            Log.e(TAG, logContext + " failed: " + strOptString);
            return null;
        } catch (Exception e) {
            Log.e(TAG, logContext + " error: " + e.getMessage());
            return null;
        }
    }

    private final JSONObject buildRegistrationBody() throws JSONException, NoSuchAlgorithmException, InvalidKeyException {
        String strValueOf = String.valueOf(System.currentTimeMillis() / ((long) 1000));
        String deviceId = getDeviceId();
        String registrationId = getRegistrationId();
        String strHmacSign = hmacSign("register|" + registrationId + '|' + strValueOf, getAppSigningCertHash());
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("action", "register");
        jSONObject.put(KEY_DEVICE_ID, deviceId);
        jSONObject.put("registration_id", registrationId);
        jSONObject.put("timestamp", strValueOf);
        jSONObject.put("signature", strHmacSign);
        jSONObject.put("device_model", Build.MANUFACTURER + ' ' + Build.MODEL);
        StringBuilder sb = new StringBuilder("Android ");
        sb.append(Build.VERSION.RELEASE);
        jSONObject.put("os_version", sb.toString());
        jSONObject.put("app_version", BuildConfig.VERSION_NAME);
        jSONObject.put("screen_resolution", getScreenResolution());
        jSONObject.put("timezone", TimeZone.getDefault().getID());
        return jSONObject;
    }

    private final String fetchCatalogInternal(boolean retryOnAuth) {
        String apiKey = getApiKey();
        if (apiKey == null) {
            Log.w(TAG, "No API key for catalog fetch, attempting registration");
            if (registerSync("Auto-register") == null) {
                return null;
            }
            return fetchCatalogInternal(false);
        }
        try {
            HttpURLConnection pinnedConnection = getPinnedConnection("https://falcontechnix.com/onthe8s/api.php?action=songs");
            pinnedConnection.setRequestMethod("GET");
            Triple<String, String, String> tripleSignRequestV2 = signRequestV2("songs", apiKey, new byte[0], "GET");
            String strComponent1 = tripleSignRequestV2.component1();
            String strComponent2 = tripleSignRequestV2.component2();
            String strComponent3 = tripleSignRequestV2.component3();
            pinnedConnection.setRequestProperty("X-OTE-Key", apiKey);
            pinnedConnection.setRequestProperty("X-OTE-Timestamp", strComponent1);
            pinnedConnection.setRequestProperty("X-OTE-Nonce", strComponent2);
            pinnedConnection.setRequestProperty("X-OTE-Signature", strComponent3);
            pinnedConnection.setConnectTimeout(15000);
            pinnedConnection.setReadTimeout(15000);
            int responseCode = pinnedConnection.getResponseCode();
            if (responseCode == 401 && retryOnAuth) {
                pinnedConnection.disconnect();
                Log.w(TAG, "401 on catalog fetch, re-registering");
                clearApiKey();
                if (registerSync("Re-register") == null) {
                    return null;
                }
                return fetchCatalogInternal(false);
            }
            if (responseCode != 200) {
                Log.e(TAG, "Catalog fetch failed with HTTP " + responseCode);
                pinnedConnection.disconnect();
                return null;
            }
            String stream = readStream(pinnedConnection);
            pinnedConnection.disconnect();
            JSONObject jSONObject = new JSONObject(stream);
            if (Intrinsics.areEqual(jSONObject.optString(NotificationCompat.CATEGORY_STATUS), "ok")) {
                JSONArray jSONArray = jSONObject.getJSONArray("songs");
                Intrinsics.checkNotNull(jSONArray);
                reconcileSongCache(jSONArray);
                return jSONArray.toString();
            }
            Log.e(TAG, "Catalog response not ok: " + jSONObject.optString("message"));
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Catalog fetch error: " + e.getMessage());
            return null;
        }
    }

    public final String getStreamUrl(String songId) {
        Intrinsics.checkNotNullParameter(songId, "songId");
        return "https://falcontechnix.com/onthe8s/api.php?action=stream&id=" + songId;
    }

    public final String getCachedStreamUrl(String songId) {
        Intrinsics.checkNotNullParameter(songId, "songId");
        File fileEnsureSongCached = ensureSongCached(songId);
        if (fileEnsureSongCached == null) {
            return getStreamUrl(songId);
        }
        return "https://appassets.androidplatform.net/music-cache/" + fileEnsureSongCached.getName();
    }

    public final File getCachedSongFile(String songId) {
        Intrinsics.checkNotNullParameter(songId, "songId");
        return ensureSongCached(songId);
    }

    public final String getAuthHeader() {
        String apiKey = getApiKey();
        return apiKey == null ? "" : apiKey;
    }

    public final void submitMetrics(final JSONObject metrics) {
        Intrinsics.checkNotNullParameter(metrics, "metrics");
        new Thread(new Runnable() { // from class: com.weatherstartv.MusicApiService$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                MusicApiService.submitMetrics$lambda$7(this.f$0, metrics);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void submitMetrics$lambda$7(MusicApiService this$0, JSONObject metrics) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(metrics, "$metrics");
        String apiKey = this$0.getApiKey();
        if (apiKey == null) {
            return;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("action", "metrics");
            Iterator<String> itKeys = metrics.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                jSONObject.put(next, metrics.get(next));
            }
            JSONObject jSONObjectPostJson = this$0.postJson(BASE_URL, jSONObject, apiKey);
            if (Intrinsics.areEqual(jSONObjectPostJson != null ? jSONObjectPostJson.optString(NotificationCompat.CATEGORY_STATUS) : null, "ok")) {
                Log.d(TAG, "Metrics submitted");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Metrics submission returned: ");
            sb.append(jSONObjectPostJson != null ? jSONObjectPostJson.optString("message") : null);
            Log.w(TAG, sb.toString());
        } catch (Exception e) {
            Log.e(TAG, "Metrics error: " + e.getMessage());
        }
    }

    public final void heartbeat() {
        new Thread(new Runnable() { // from class: com.weatherstartv.MusicApiService$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                MusicApiService.heartbeat$lambda$9(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void heartbeat$lambda$9(MusicApiService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        String apiKey = this$0.getApiKey();
        if (apiKey == null) {
            return;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("action", "heartbeat");
            jSONObject.put("app_version", BuildConfig.VERSION_NAME);
            JSONObject jSONObjectPostJson = this$0.postJson(BASE_URL, jSONObject, apiKey);
            if (Intrinsics.areEqual(jSONObjectPostJson != null ? jSONObjectPostJson.optString(NotificationCompat.CATEGORY_STATUS) : null, "ok")) {
                Log.d(TAG, "Heartbeat OK");
                return;
            }
            StringBuilder sb = new StringBuilder("Heartbeat returned: ");
            sb.append(jSONObjectPostJson != null ? jSONObjectPostJson.optString("message") : null);
            Log.w(TAG, sb.toString());
        } catch (Exception e) {
            Log.e(TAG, "Heartbeat error: " + e.getMessage());
        }
    }

    private final String hmacSha512(String payload, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA512");
        byte[] bytes = secret.getBytes(Charsets.US_ASCII);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        mac.init(new SecretKeySpec(bytes, "HmacSHA512"));
        byte[] bytes2 = payload.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
        byte[] bArrDoFinal = mac.doFinal(bytes2);
        char[] cArr = new char[bArrDoFinal.length * 2];
        Intrinsics.checkNotNull(bArrDoFinal);
        int i = 0;
        for (byte b : bArrDoFinal) {
            int i2 = i + 1;
            cArr[i] = "0123456789abcdef".charAt((b & 255) >>> 4);
            i += 2;
            cArr[i2] = "0123456789abcdef".charAt(b & Ascii.SI);
        }
        return new String(cArr);
    }

    private final String hmacSign(String payload, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        byte[] bytes = secret.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        mac.init(new SecretKeySpec(bytes, "HmacSHA256"));
        byte[] bytes2 = payload.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
        byte[] bArrDoFinal = mac.doFinal(bytes2);
        char[] cArr = new char[bArrDoFinal.length * 2];
        Intrinsics.checkNotNull(bArrDoFinal);
        int i = 0;
        for (byte b : bArrDoFinal) {
            int i2 = i + 1;
            cArr[i] = "0123456789abcdef".charAt((b & 255) >>> 4);
            i += 2;
            cArr[i2] = "0123456789abcdef".charAt(b & Ascii.SI);
        }
        return new String(cArr);
    }

    private final String sha512Hex(byte[] data) {
        byte[] bArrDigest = MessageDigest.getInstance("SHA-512").digest(data);
        char[] cArr = new char[bArrDigest.length * 2];
        Intrinsics.checkNotNull(bArrDigest);
        int i = 0;
        for (byte b : bArrDigest) {
            int i2 = i + 1;
            cArr[i] = "0123456789abcdef".charAt((b & 255) >>> 4);
            i += 2;
            cArr[i2] = "0123456789abcdef".charAt(b & Ascii.SI);
        }
        return new String(cArr);
    }

    public static /* synthetic */ Triple signRequestV2$default(MusicApiService musicApiService, String str, String str2, byte[] bArr, String str3, int i, Object obj) {
        if ((i & 8) != 0) {
            str3 = "POST";
        }
        return musicApiService.signRequestV2(str, str2, bArr, str3);
    }

    public final Triple<String, String, String> signRequestV2(String action, String apiKey, byte[] bodyBytes, String method) {
        Intrinsics.checkNotNullParameter(action, "action");
        Intrinsics.checkNotNullParameter(apiKey, "apiKey");
        Intrinsics.checkNotNullParameter(bodyBytes, "bodyBytes");
        Intrinsics.checkNotNullParameter(method, "method");
        String strValueOf = String.valueOf(System.currentTimeMillis() / ((long) 1000));
        byte[] bArr = new byte[16];
        new SecureRandom().nextBytes(bArr);
        String strJoinToString$default = ArraysKt.joinToString$default(bArr, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.MusicApiService$signRequestV2$nonce$1$1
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
        return new Triple<>(strValueOf, strJoinToString$default, hmacSha512(method + "\n/onthe8s/api.php\n" + sha512Hex(bodyBytes) + '\n' + strValueOf + '\n' + strJoinToString$default + '\n' + action, apiKey));
    }

    private final Pair<String, String> signRequest(String action, String apiKey) {
        String strValueOf = String.valueOf(System.currentTimeMillis() / ((long) 1000));
        return new Pair<>(strValueOf, hmacSign(action + '|' + strValueOf, apiKey));
    }

    private final HttpURLConnection getPinnedConnection(String urlStr) throws IOException {
        URLConnection uRLConnectionOpenConnection = new URL(urlStr).openConnection();
        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
        if ((httpURLConnection instanceof HttpsURLConnection) && StringsKt.contains$default((CharSequence) urlStr, (CharSequence) "falcontechnix.com", false, 2, (Object) null)) {
            ((HttpsURLConnection) httpURLConnection).setHostnameVerifier(new HostnameVerifier() { // from class: com.weatherstartv.MusicApiService$$ExternalSyntheticLambda2
                @Override // javax.net.ssl.HostnameVerifier
                public final boolean verify(String str, SSLSession sSLSession) {
                    return MusicApiService.getPinnedConnection$lambda$11(str, sSLSession);
                }
            });
        }
        return httpURLConnection;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean getPinnedConnection$lambda$11(String str, SSLSession sSLSession) {
        if (!Intrinsics.areEqual(str, "falcontechnix.com")) {
            return false;
        }
        try {
            Certificate[] peerCertificates = sSLSession.getPeerCertificates();
            Intrinsics.checkNotNull(peerCertificates);
            if (!(peerCertificates.length == 0)) {
                Log.d(TAG, "Server cert SHA-256: " + Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(peerCertificates[0].getEncoded()), 2));
            }
        } catch (Exception e) {
            Log.w(TAG, "Cert pin check error: " + e.getMessage());
        }
        return HttpsURLConnection.getDefaultHostnameVerifier().verify(str, sSLSession);
    }

    private final JSONObject postJson(String urlStr, JSONObject body, String authHeader) throws IOException {
        String text;
        HttpURLConnection pinnedConnection = getPinnedConnection(urlStr);
        JSONObject jSONObject = null;
        try {
            try {
                pinnedConnection.setRequestMethod("POST");
                pinnedConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
                if (authHeader != null) {
                    pinnedConnection.setRequestProperty("X-OTE-Key", authHeader);
                    String strOptString = body.optString("action", EnvironmentCompat.MEDIA_UNKNOWN);
                    Intrinsics.checkNotNull(strOptString);
                    Pair<String, String> pairSignRequest = signRequest(strOptString, authHeader);
                    String strComponent1 = pairSignRequest.component1();
                    String strComponent2 = pairSignRequest.component2();
                    pinnedConnection.setRequestProperty("X-OTE-Timestamp", strComponent1);
                    pinnedConnection.setRequestProperty("X-OTE-Signature", strComponent2);
                }
                pinnedConnection.setConnectTimeout(15000);
                pinnedConnection.setReadTimeout(15000);
                pinnedConnection.setDoOutput(true);
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(pinnedConnection.getOutputStream());
                try {
                    OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
                    outputStreamWriter2.write(body.toString());
                    outputStreamWriter2.flush();
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStreamWriter, null);
                    int responseCode = pinnedConnection.getResponseCode();
                    if (200 <= responseCode && responseCode < 300) {
                        jSONObject = new JSONObject(readStream(pinnedConnection));
                    } else {
                        try {
                            InputStream errorStream = pinnedConnection.getErrorStream();
                            if (errorStream != null) {
                                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(errorStream));
                                try {
                                    text = TextStreamsKt.readText(bufferedReader);
                                    CloseableKt.closeFinally(bufferedReader, null);
                                    if (text != null) {
                                        Log.w(TAG, "HTTP " + responseCode + ": " + text);
                                        try {
                                            jSONObject = new JSONObject(text);
                                        } catch (Exception unused) {
                                        }
                                    } else {
                                        Log.w(TAG, "HTTP " + responseCode + " with no body");
                                    }
                                } catch (Throwable th) {
                                    try {
                                        throw th;
                                    } catch (Throwable th2) {
                                        CloseableKt.closeFinally(bufferedReader, th);
                                        throw th2;
                                    }
                                }
                            } else {
                                pinnedConnection.disconnect();
                                return null;
                            }
                        } catch (Exception unused2) {
                            text = null;
                        }
                    }
                    pinnedConnection.disconnect();
                    return jSONObject;
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(outputStreamWriter, th3);
                        throw th4;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "POST error: " + e.getMessage());
            }
        } catch (Throwable th5) {
            pinnedConnection.disconnect();
            throw th5;
        }
    }

    private final String readStream(HttpURLConnection conn) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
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

    private final synchronized void reconcileSongCache(JSONArray songs) {
        JSONObject jSONObjectLoadCatalogState = loadCatalogState();
        JSONObject jSONObject = new JSONObject();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        int length = songs.length();
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            JSONObject jSONObjectOptJSONObject = songs.optJSONObject(i);
            if (jSONObjectOptJSONObject != null) {
                String strOptString = jSONObjectOptJSONObject.optString("id");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                String string = StringsKt.trim((CharSequence) strOptString).toString();
                if (string.length() != 0) {
                    linkedHashSet.add(string);
                    String strComputeSongSignature = computeSongSignature(jSONObjectOptJSONObject);
                    String strBuildSongCacheFileName = buildSongCacheFileName(jSONObjectOptJSONObject);
                    JSONObject jSONObjectOptJSONObject2 = jSONObjectLoadCatalogState.optJSONObject(string);
                    String strOptString2 = jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optString("signature") : null;
                    if (strOptString2 == null) {
                        strOptString2 = "";
                    }
                    String strOptString3 = jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optString("file_name") : null;
                    if (strOptString3 == null) {
                        strOptString3 = "";
                    }
                    if (jSONObjectOptJSONObject2 != null && !Intrinsics.areEqual(strOptString2, strComputeSongSignature)) {
                        deleteCachedSongFile(strOptString3);
                    } else if (strOptString3.length() > 0 && !Intrinsics.areEqual(strOptString3, strBuildSongCacheFileName)) {
                        deleteCachedSongFile(strOptString3);
                    }
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("signature", strComputeSongSignature);
                    jSONObject2.put("file_name", strBuildSongCacheFileName);
                    jSONObject2.put("size_bytes", jSONObjectOptJSONObject.optLong("size_bytes", -1L));
                    jSONObject2.put("filename", jSONObjectOptJSONObject.optString("filename"));
                    jSONObject2.put("added_at", jSONObjectOptJSONObject.optString("added_at"));
                    Unit unit = Unit.INSTANCE;
                    jSONObject.put(string, jSONObject2);
                }
            }
            i++;
        }
        Iterator<String> itKeys = jSONObjectLoadCatalogState.keys();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            if (!linkedHashSet.contains(next)) {
                JSONObject jSONObjectOptJSONObject3 = jSONObjectLoadCatalogState.optJSONObject(next);
                String strOptString4 = jSONObjectOptJSONObject3 != null ? jSONObjectOptJSONObject3.optString("file_name") : null;
                if (strOptString4 == null) {
                    strOptString4 = "";
                }
                deleteCachedSongFile(strOptString4);
            }
        }
        saveCatalogState(jSONObject);
    }

    private final synchronized File ensureSongCached(String songId) {
        JSONObject jSONObjectOptJSONObject = loadCatalogState().optJSONObject(songId);
        if (jSONObjectOptJSONObject == null) {
            fetchCatalogInternal(true);
            jSONObjectOptJSONObject = loadCatalogState().optJSONObject(songId);
        }
        String strOptString = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optString("file_name") : null;
        if (strOptString == null) {
            strOptString = "";
        }
        String str = strOptString;
        if (StringsKt.isBlank(str)) {
            str = songId + ".mp3";
        }
        File file = new File(this.musicCacheDir, str);
        long jOptLong = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optLong("size_bytes", -1L) : -1L;
        if (file.exists() && file.isFile() && (jOptLong <= 0 || file.length() == jOptLong)) {
            return file;
        }
        if (file.exists()) {
            file.delete();
        }
        return downloadSongToCache(songId, file, jOptLong, true) ? file : null;
    }

    private final boolean downloadSongToCache(String songId, File cacheFile, long expectedSize, boolean retryOnAuth) {
        String apiKey = getApiKey();
        if (apiKey == null && (apiKey = ensureApiKeySync$default(this, false, 1, null)) == null) {
            return false;
        }
        String str = apiKey;
        try {
            HttpURLConnection pinnedConnection = getPinnedConnection(getStreamUrl(songId));
            pinnedConnection.setRequestMethod("GET");
            for (Map.Entry entry : buildSignedHeaders$default(this, "stream", str, null, 4, null).entrySet()) {
                pinnedConnection.setRequestProperty((String) entry.getKey(), (String) entry.getValue());
            }
            pinnedConnection.setConnectTimeout(15000);
            pinnedConnection.setReadTimeout(15000);
            int responseCode = pinnedConnection.getResponseCode();
            if (responseCode == 401 && retryOnAuth) {
                pinnedConnection.disconnect();
                clearApiKey();
                if (ensureApiKeySync(true) == null) {
                    return false;
                }
                return downloadSongToCache(songId, cacheFile, expectedSize, false);
            }
            if (200 > responseCode || responseCode >= 300) {
                Log.e(TAG, "Song download failed for " + songId + " with HTTP " + responseCode);
                pinnedConnection.disconnect();
                return false;
            }
            File parentFile = cacheFile.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            File file = new File(cacheFile.getParentFile(), cacheFile.getName() + ".tmp");
            InputStream inputStream = pinnedConnection.getInputStream();
            try {
                InputStream inputStream2 = inputStream;
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    Intrinsics.checkNotNull(inputStream2);
                    ByteStreamsKt.copyTo$default(inputStream2, fileOutputStream, 0, 2, null);
                    CloseableKt.closeFinally(fileOutputStream, null);
                    CloseableKt.closeFinally(inputStream, null);
                    pinnedConnection.disconnect();
                    if (expectedSize > 0 && file.length() != expectedSize) {
                        Log.w(TAG, "Song download size mismatch for " + songId + ": expected=" + expectedSize + " actual=" + file.length());
                        file.delete();
                        return false;
                    }
                    if (cacheFile.exists()) {
                        cacheFile.delete();
                    }
                    file.renameTo(cacheFile);
                    return true;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(fileOutputStream, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                try {
                    throw th3;
                } catch (Throwable th4) {
                    CloseableKt.closeFinally(inputStream, th3);
                    throw th4;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Song download error for " + songId + ": " + e.getMessage());
            return false;
        }
    }

    private final String buildSongCacheFileName(JSONObject song) {
        String lowerCase;
        String strOptString = song.optString("id");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String string = StringsKt.trim((CharSequence) strOptString).toString();
        if (string.length() == 0) {
            String string2 = song.toString();
            Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
            string = StringsKt.take(sha256(string2), 16);
        }
        String str = string;
        String strOptString2 = song.optString("filename");
        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
        String string3 = StringsKt.trim((CharSequence) strOptString2).toString();
        int iLastIndexOf$default = StringsKt.lastIndexOf$default((CharSequence) string3, '.', 0, false, 6, (Object) null);
        if (iLastIndexOf$default < 0 || iLastIndexOf$default >= string3.length() - 1) {
            lowerCase = ".mp3";
        } else {
            String strSubstring = string3.substring(iLastIndexOf$default);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            lowerCase = strSubstring.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        }
        return str + lowerCase;
    }

    private final String computeSongSignature(JSONObject song) {
        return sha256(CollectionsKt.joinToString$default(CollectionsKt.listOf((Object[]) new String[]{song.optString("id"), song.optString("artist"), song.optString("title"), song.optString("filename"), String.valueOf(song.optLong("size_bytes", -1L)), song.optString("added_at")}), "|", null, null, 0, null, null, 62, null));
    }

    private final String sha256(String input) throws NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = input.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bArrDigest = messageDigest.digest(bytes);
        Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
        return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.MusicApiService.sha256.1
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

    private final void deleteCachedSongFile(String fileName) {
        if (StringsKt.isBlank(fileName)) {
            return;
        }
        File file = new File(this.musicCacheDir, fileName);
        if (file.exists()) {
            file.delete();
        }
    }

    private final JSONObject loadCatalogState() {
        try {
            return !this.catalogStateFile.exists() ? new JSONObject() : new JSONObject(FilesKt.readText$default(this.catalogStateFile, null, 1, null));
        } catch (Exception e) {
            Log.w(TAG, "Failed to read song cache state: " + e.getMessage());
            return new JSONObject();
        }
    }

    private final void saveCatalogState(JSONObject state) {
        try {
            File file = this.catalogStateFile;
            String string = state.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            FilesKt.writeText$default(file, string, null, 2, null);
        } catch (Exception e) {
            Log.w(TAG, "Failed to persist song cache state: " + e.getMessage());
        }
    }
}
