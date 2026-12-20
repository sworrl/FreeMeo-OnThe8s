package com.weatherstartv;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.common.net.HttpHeaders;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: LocationBridge.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0098\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b#\n\u0002\u0010!\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u001d\n\u0002\u0010 \n\u0002\b\u0004\u0018\u0000 \u0088\u00012\u00020\u0001:\u0002\u0088\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u001e\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020\u00142\u0006\u0010$\u001a\u00020\u00142\u0006\u0010%\u001a\u00020\u0014J\u0010\u0010&\u001a\u00020\u00142\u0006\u0010'\u001a\u00020\u0014H\u0002J\u0010\u0010(\u001a\u00020\u00142\u0006\u0010)\u001a\u00020\u0014H\u0002J(\u0010*\u001a\u00020\"2\u0006\u0010#\u001a\u00020\u00142\u0006\u0010$\u001a\u00020\u00142\u0010\b\u0002\u0010+\u001a\n\u0012\u0004\u0012\u00020\"\u0018\u00010,J\u0018\u0010-\u001a\u00020\u00142\u0006\u0010.\u001a\u00020\u00142\u0006\u0010/\u001a\u00020\u0014H\u0007J \u00100\u001a\u00020\u00142\u0006\u0010.\u001a\u00020\u00142\u0006\u0010/\u001a\u00020\u00142\u0006\u00101\u001a\u000202H\u0007J \u00103\u001a\u00020\u00142\u0006\u0010.\u001a\u00020\u00142\u0006\u0010/\u001a\u00020\u00142\u0006\u00101\u001a\u000202H\u0002J\b\u00104\u001a\u00020\"H\u0002J\u0018\u00105\u001a\u00020\"2\u0006\u00106\u001a\u0002072\u0006\u00108\u001a\u000207H\u0002J\b\u00109\u001a\u00020\"H\u0007J\u0010\u0010:\u001a\u00020\u00142\u0006\u0010'\u001a\u00020\u0014H\u0002J\b\u0010;\u001a\u00020\"H\u0002J\b\u0010<\u001a\u00020\"H\u0002J\b\u0010=\u001a\u00020\"H\u0007J\b\u0010>\u001a\u00020\"H\u0002J\b\u0010?\u001a\u00020\u0014H\u0007J\u0018\u0010@\u001a\u00020\u00142\u0006\u0010A\u001a\u00020\u00142\u0006\u0010B\u001a\u00020\u0014H\u0007J\b\u0010C\u001a\u00020\u0014H\u0007J\b\u0010D\u001a\u00020\u0014H\u0007J\b\u0010E\u001a\u00020\u0014H\u0007J\b\u0010F\u001a\u00020\u0014H\u0007J\u0010\u0010G\u001a\u00020\u00142\u0006\u0010H\u001a\u00020\u0014H\u0007J\b\u0010I\u001a\u00020\u0016H\u0007J\u0012\u0010J\u001a\u0004\u0018\u00010\u00142\u0006\u0010A\u001a\u00020\u0014H\u0002J\b\u0010K\u001a\u00020\u0016H\u0007J\b\u0010L\u001a\u00020\u0014H\u0007J\b\u0010M\u001a\u00020\u0014H\u0007J\b\u0010N\u001a\u00020\u0014H\u0007J\u0010\u0010O\u001a\u00020\u00142\u0006\u0010.\u001a\u00020\u0014H\u0002J\u0006\u0010P\u001a\u00020\"J\b\u0010Q\u001a\u00020\"H\u0002J\b\u0010R\u001a\u00020\u0018H\u0007J\u0006\u0010S\u001a\u00020\u0018J\b\u0010T\u001a\u00020\u0018H\u0007J\u000e\u0010U\u001a\u00020\"2\u0006\u0010V\u001a\u00020\u0018J\b\u0010W\u001a\u00020\"H\u0007J\u001e\u0010X\u001a\u00020\"2\u0006\u0010Y\u001a\u00020\u00142\f\u0010Z\u001a\b\u0012\u0004\u0012\u00020\u00140[H\u0002J\u000e\u0010\\\u001a\u00020\"2\u0006\u0010]\u001a\u00020\u0014J\b\u0010^\u001a\u00020\"H\u0002J\u000e\u0010_\u001a\u00020`2\u0006\u0010a\u001a\u00020\u0014J\b\u0010b\u001a\u00020\"H\u0007J\b\u0010c\u001a\u00020\"H\u0007J\b\u0010d\u001a\u00020\"H\u0007J\b\u0010e\u001a\u00020\"H\u0007J\u0018\u0010f\u001a\u00020g2\u0006\u0010.\u001a\u00020\u00142\u0006\u0010/\u001a\u00020\u0014H\u0002J\b\u0010h\u001a\u00020\"H\u0002J\u0018\u0010i\u001a\u00020\"2\u0006\u0010A\u001a\u00020\u00142\u0006\u0010'\u001a\u00020\u0014H\u0007J\u0018\u0010j\u001a\u00020\"2\u0006\u00106\u001a\u0002072\u0006\u00108\u001a\u000207H\u0007J\u0010\u0010k\u001a\u00020\"2\u0006\u0010l\u001a\u00020\u0014H\u0007J \u0010m\u001a\u00020\"2\u0006\u0010n\u001a\u00020\u00162\u0006\u0010o\u001a\u00020\u00162\u0006\u0010p\u001a\u00020\u0014H\u0007J\u0018\u0010q\u001a\u00020\"2\u0006\u0010r\u001a\u00020\u00142\u0006\u0010s\u001a\u00020\u0018H\u0007J\u0010\u0010t\u001a\u00020\"2\u0006\u0010'\u001a\u00020\u0016H\u0007J\u0010\u0010u\u001a\u00020\"2\u0006\u0010v\u001a\u00020\u0016H\u0007J\u0010\u0010w\u001a\u00020\"2\u0006\u0010x\u001a\u00020\u0018H\u0007J\u000e\u0010y\u001a\u00020\"2\u0006\u0010z\u001a\u00020\u0018J\u000e\u0010{\u001a\u00020\"2\u0006\u0010|\u001a\u00020\u001eJ\b\u0010}\u001a\u00020\"H\u0007J\b\u0010~\u001a\u00020\"H\u0007J\u0011\u0010\u007f\u001a\u00020\"2\u0007\u0010\u0080\u0001\u001a\u00020\u0014H\u0007J\u0007\u0010\u0081\u0001\u001a\u00020\"J\u0011\u0010\u0082\u0001\u001a\u00020\"2\u0006\u0010a\u001a\u00020\u0014H\u0007J\u0007\u0010\u0083\u0001\u001a\u00020\"J\u0018\u0010\u0084\u0001\u001a\t\u0012\u0004\u0012\u00020\u00140\u0085\u00012\u0006\u0010a\u001a\u00020\u0014H\u0002J\u0011\u0010\u0086\u0001\u001a\u00020\u00142\u0006\u0010'\u001a\u00020\u0014H\u0002J\u0007\u0010\u0087\u0001\u001a\u00020`R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020 X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0089\u0001"}, d2 = {"Lcom/weatherstartv/LocationBridge;", "", "activity", "Landroid/app/Activity;", "webView", "Landroid/webkit/WebView;", "(Landroid/app/Activity;Landroid/webkit/WebView;)V", "audioManager", "Landroid/media/AudioManager;", "fusedClient", "Lcom/google/android/gms/location/FusedLocationProviderClient;", "locationWatcher", "Lcom/weatherstartv/LocationWatcher;", "getLocationWatcher", "()Lcom/weatherstartv/LocationWatcher;", "setLocationWatcher", "(Lcom/weatherstartv/LocationWatcher;)V", "musicApiService", "Lcom/weatherstartv/MusicApiService;", "pendingSpeakText", "", "savedMusicVolume", "", "speakingNow", "", "tts", "Landroid/speech/tts/TextToSpeech;", "ttsEnabled", "ttsReady", "ttsVolume", "", "vocalLocal", "Lcom/weatherstartv/VocalLocalService;", "announceMove", "", "city", "state", "fallbackLabel", "aqiVoiceSlug", "value", "buildCachedAssetUrl", "fileName", "cacheLocalVoice", "onDone", "Lkotlin/Function0;", "cacheRemoteAsset", ImagesContract.URL, "cacheKey", "cacheRemoteAssetFresh", "maxAgeMs", "", "cacheRemoteAssetInternal", "callbackError", "callbackSuccess", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "clearSavedLocation", "conditionVoiceSlug", "configureFallbackTts", "duckMusicVolume", "exitApp", "fetchLocation", "getAppVersion", "getCustomSetting", "key", "defaultValue", "getGoogleApiKey", "getMapAssetMode", "getMergedWeather", "getMusicApiCatalog", "getMusicApiStreamUrl", "songId", "getScreenBrightness", "getSecureSetting", "getSystemVolume", "getWindyMapKey", "getWindyPointKey", "getWindyWebcamsKey", "guessRemoteAssetSuffix", "initDefaultVolume", "initTtsEngine", "isMusicApiEnabled", "isNightMode", "isNightModeActive", "onPermissionResult", "granted", "onWeatherCycleComplete", "parseForecastBody", "body", "keys", "", "playCustomAudio", "path", "playPendingSpeechIfAny", "previewSpeech", "Lorg/json/JSONObject;", "text", "redetectLocation", "registerMusicApi", "requestLocation", "requestReload", "resolveRemoteAssetFile", "Ljava/io/File;", "restoreMusicVolume", "saveCustomSetting", "saveLocation", "saveSettings", "queryString", "setAlarm", "hour", "minute", "label", "setLocationMode", "mode", "ipGeo", "setScreenBrightness", "setSystemVolume", "percent", "setTtsEnabled", "enabled", "setTtsMuted", "muted", "setTtsVolume", "vol", "showClockSettings", "showNativeSettings", "showScreen", "displayId", "shutdownTts", "speak", "stopSpeaking", "textToClipKeys", "", "voiceSlug", "voiceStatus", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LocationBridge {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String KEY_LAT = "lat";
    public static final String KEY_LON = "lon";
    public static final int PERMISSION_REQUEST_CODE = 1001;
    private static final String PIPER_ENGINE_PACKAGE = "com.k2fsa.sherpa.onnx.tts.engine";
    public static final String PREFS = "kiosk";
    public static final String PREFS_CUSTOM = "custom_settings";
    private final Activity activity;
    private final AudioManager audioManager;
    private final FusedLocationProviderClient fusedClient;
    private LocationWatcher locationWatcher;
    private final MusicApiService musicApiService;
    private String pendingSpeakText;
    private int savedMusicVolume;
    private boolean speakingNow;
    private TextToSpeech tts;
    private boolean ttsEnabled;
    private boolean ttsReady;
    private float ttsVolume;
    private final VocalLocalService vocalLocal;
    private final WebView webView;

    @JavascriptInterface
    public final String getAppVersion() {
        return BuildConfig.VERSION_NAME;
    }

    public final LocationWatcher getLocationWatcher() {
        return this.locationWatcher;
    }

    @JavascriptInterface
    public final boolean isMusicApiEnabled() {
        return true;
    }

    public final void setLocationWatcher(LocationWatcher locationWatcher) {
        this.locationWatcher = locationWatcher;
    }

    public LocationBridge(Activity activity, WebView webView) {
        float fIntValue;
        Integer intOrNull;
        Intrinsics.checkNotNullParameter(activity, "activity");
        Intrinsics.checkNotNullParameter(webView, "webView");
        this.activity = activity;
        this.webView = webView;
        FusedLocationProviderClient fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(activity);
        Intrinsics.checkNotNullExpressionValue(fusedLocationProviderClient, "getFusedLocationProviderClient(...)");
        this.fusedClient = fusedLocationProviderClient;
        Object systemService = activity.getSystemService("audio");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        this.audioManager = (AudioManager) systemService;
        this.musicApiService = new MusicApiService(activity);
        this.savedMusicVolume = -1;
        boolean zBooleanValue = false;
        SharedPreferences sharedPreferences = activity.getSharedPreferences(PREFS_CUSTOM, 0);
        boolean z = true;
        try {
            Object obj = sharedPreferences.getAll().get("tts_enabled");
            if (obj instanceof Boolean) {
                zBooleanValue = ((Boolean) obj).booleanValue();
            } else if (!(obj instanceof String) || !Intrinsics.areEqual(obj, "false")) {
                zBooleanValue = true;
            }
            z = zBooleanValue;
        } catch (Exception unused) {
        }
        this.ttsEnabled = z;
        try {
            String string = sharedPreferences.getString("tts_volume", "100");
            fIntValue = ((string == null || (intOrNull = StringsKt.toIntOrNull(string)) == null) ? 100 : intOrNull.intValue()) / 100.0f;
        } catch (Exception unused2) {
            fIntValue = 1.0f;
        }
        this.ttsVolume = fIntValue;
        Log.d("LocationBridge", "Init: ttsEnabled=" + this.ttsEnabled + " ttsVolume=" + this.ttsVolume);
        initTtsEngine();
        this.vocalLocal = new VocalLocalService(this.activity);
    }

    /* JADX INFO: compiled from: LocationBridge.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0006\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\u000b\u001a\u00020\u0004J\u0016\u0010\f\u001a\u00020\u00042\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000eR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/weatherstartv/LocationBridge$Companion;", "", "()V", "KEY_LAT", "", "KEY_LON", "PERMISSION_REQUEST_CODE", "", "PIPER_ENGINE_PACKAGE", "PREFS", "PREFS_CUSTOM", "buildErrorJs", "buildSuccessJs", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public final String buildErrorJs() {
            return "onLocationError()";
        }

        private Companion() {
        }

        public final String buildSuccessJs(double lat, double lon) {
            String str = String.format("onLocationResult(%f, %f)", Arrays.copyOf(new Object[]{Double.valueOf(lat), Double.valueOf(lon)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
    }

    public final boolean isNightMode() {
        Integer intOrNull;
        Integer intOrNull2;
        SharedPreferences sharedPreferences = this.activity.getSharedPreferences(PREFS_CUSTOM, 0);
        String string = sharedPreferences.getString("night_mode_enabled", "true");
        if (string == null) {
            string = "true";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            return false;
        }
        String string2 = sharedPreferences.getString("night_mode_start", "23");
        int iIntValue = (string2 == null || (intOrNull2 = StringsKt.toIntOrNull(string2)) == null) ? 23 : intOrNull2.intValue();
        String string3 = sharedPreferences.getString("night_mode_end", "6");
        int iIntValue2 = (string3 == null || (intOrNull = StringsKt.toIntOrNull(string3)) == null) ? 6 : intOrNull.intValue();
        int i = Calendar.getInstance().get(11);
        if (iIntValue > iIntValue2) {
            if (i < iIntValue && i >= iIntValue2) {
                return false;
            }
        } else if (iIntValue > i || i >= iIntValue2) {
            return false;
        }
        return true;
    }

    @JavascriptInterface
    public final boolean isNightModeActive() {
        return isNightMode();
    }

    @JavascriptInterface
    public final String getMergedWeather() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("temp", WeatherDataCache.INSTANCE.getTemp());
        jSONObject.put("condition", WeatherDataCache.INSTANCE.getCondition());
        jSONObject.put("humidity", WeatherDataCache.INSTANCE.getHumidity());
        jSONObject.put("windSpeed", WeatherDataCache.INSTANCE.getWindSpeed());
        jSONObject.put("windDir", WeatherDataCache.INSTANCE.getWindDir());
        jSONObject.put("windGust", WeatherDataCache.INSTANCE.getWindGust());
        jSONObject.put("cloudCover", WeatherDataCache.INSTANCE.getCloudCover());
        jSONObject.put("pressure", WeatherDataCache.INSTANCE.getPressure());
        jSONObject.put("dewPoint", WeatherDataCache.INSTANCE.getDewPoint());
        jSONObject.put("feelsLike", WeatherDataCache.INSTANCE.getFeelsLike());
        jSONObject.put("aqi", WeatherDataCache.INSTANCE.getAqi());
        jSONObject.put("aqiCategory", WeatherDataCache.INSTANCE.getAqiCategory());
        jSONObject.put("pollenGrass", WeatherDataCache.INSTANCE.getPollenGrass());
        jSONObject.put("pollenTree", WeatherDataCache.INSTANCE.getPollenTree());
        jSONObject.put("pollenWeed", WeatherDataCache.INSTANCE.getPollenWeed());
        jSONObject.put("uvIndex", WeatherDataCache.INSTANCE.getUvIndex());
        jSONObject.put("precipProb", WeatherDataCache.INSTANCE.getPrecipProb());
        jSONObject.put("sunrise", WeatherDataCache.INSTANCE.getSunrise());
        jSONObject.put("sunset", WeatherDataCache.INSTANCE.getSunset());
        jSONObject.put("city", WeatherDataCache.INSTANCE.getCity());
        jSONObject.put("state", WeatherDataCache.INSTANCE.getState());
        jSONObject.put("sources", WeatherDataCache.INSTANCE.getSourcesUsed());
        jSONObject.put("sunAltitude", WeatherDataCache.INSTANCE.getSunAltitude());
        jSONObject.put("sunAzimuth", WeatherDataCache.INSTANCE.getSunAzimuth());
        jSONObject.put("solarPhase", WeatherDataCache.INSTANCE.getSolarPhase());
        jSONObject.put("isSunUp", WeatherDataCache.INSTANCE.isSunUp());
        jSONObject.put("moonAltitude", WeatherDataCache.INSTANCE.getMoonAltitude());
        jSONObject.put("moonAzimuth", WeatherDataCache.INSTANCE.getMoonAzimuth());
        jSONObject.put("moonIllumination", WeatherDataCache.INSTANCE.getMoonIllumination());
        jSONObject.put("moonPhaseName", WeatherDataCache.INSTANCE.getMoonPhaseName());
        jSONObject.put("isMoonUp", WeatherDataCache.INSTANCE.isMoonUp());
        jSONObject.put("kpIndex", WeatherDataCache.INSTANCE.getKpIndex());
        jSONObject.put("geomagneticScale", WeatherDataCache.INSTANCE.getGeomagneticScale());
        jSONObject.put("auroraActive", WeatherDataCache.INSTANCE.getAuroraActive());
        jSONObject.put("solarWindSpeed", WeatherDataCache.INSTANCE.getSolarWindSpeed());
        jSONObject.put("solarFlareClass", WeatherDataCache.INSTANCE.getSolarFlareClass());
        jSONObject.put("hasSolarHalo22Deg", WeatherDataCache.INSTANCE.getHasSolarHalo22Deg());
        jSONObject.put("hasSunDogsParhelia", WeatherDataCache.INSTANCE.getHasSunDogsParhelia());
        jSONObject.put("hasRainbow42Deg", WeatherDataCache.INSTANCE.getHasRainbow42Deg());
        jSONObject.put("turbidityIndex", WeatherDataCache.INSTANCE.getTurbidityIndex());
        jSONObject.put("skyReddeningFactor", WeatherDataCache.INSTANCE.getSkyReddeningFactor());
        jSONObject.put("cape", WeatherDataCache.INSTANCE.getCape());
        jSONObject.put("cloudCoverLow", WeatherDataCache.INSTANCE.getCloudCoverLow());
        jSONObject.put("cloudCoverMid", WeatherDataCache.INSTANCE.getCloudCoverMid());
        jSONObject.put("cloudCoverHigh", WeatherDataCache.INSTANCE.getCloudCoverHigh());
        jSONObject.put("distantStormActive", WeatherDataCache.INSTANCE.getDistantStormActive());
        jSONObject.put("distantStormAzimuth", WeatherDataCache.INSTANCE.getDistantStormAzimuth());
        jSONObject.put("stormglassMorphology", WeatherDataCache.INSTANCE.getStormglassMorphology());
        jSONObject.put("stormglassForecast", WeatherDataCache.INSTANCE.getStormglassForecast());
        jSONObject.put("stormglassColorHex", WeatherDataCache.INSTANCE.getStormglassColorHex());
        jSONObject.put("icsCode", WeatherDataCache.INSTANCE.getIcsCode());
        jSONObject.put("icsName", WeatherDataCache.INSTANCE.getIcsName());
        jSONObject.put("icsDescription", WeatherDataCache.INSTANCE.getIcsDescription());
        jSONObject.put("semaphoreSymbol", WeatherDataCache.INSTANCE.getSemaphoreSymbol());
        jSONObject.put("semaphoreMeaning", WeatherDataCache.INSTANCE.getSemaphoreMeaning());
        jSONObject.put("semaphoreLeftAngle", WeatherDataCache.INSTANCE.getSemaphoreLeftAngle());
        jSONObject.put("semaphoreRightAngle", WeatherDataCache.INSTANCE.getSemaphoreRightAngle());
        String string = jSONObject.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    @JavascriptInterface
    public final void onWeatherCycleComplete() {
        Log.d("LocationBridge", "Weather cycle complete — switching back to photos");
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.onWeatherCycleComplete$lambda$0(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onWeatherCycleComplete$lambda$0(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Activity activity = this$0.activity;
        MainActivity mainActivity = activity instanceof MainActivity ? (MainActivity) activity : null;
        if (mainActivity != null) {
            mainActivity.onWeatherCycleComplete();
        }
    }

    private final void initTtsEngine() {
        TextToSpeech textToSpeech;
        final String str = PIPER_ENGINE_PACKAGE;
        final boolean z = false;
        try {
            this.activity.getPackageManager().getPackageInfo(PIPER_ENGINE_PACKAGE, 0);
            z = true;
        } catch (PackageManager.NameNotFoundException unused) {
        }
        if (!z) {
            str = null;
        }
        TextToSpeech.OnInitListener onInitListener = new TextToSpeech.OnInitListener() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda12
            @Override // android.speech.tts.TextToSpeech.OnInitListener
            public final void onInit(int i) {
                LocationBridge.initTtsEngine$lambda$3(this.f$0, z, str, i);
            }
        };
        if (str != null) {
            textToSpeech = new TextToSpeech(this.activity, onInitListener, str);
        } else {
            textToSpeech = new TextToSpeech(this.activity, onInitListener);
        }
        this.tts = textToSpeech;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initTtsEngine$lambda$3(final LocationBridge this$0, boolean z, String str, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (i != 0) {
            if (z && str != null) {
                Log.w("LocationBridge", "Piper TTS init failed (status " + i + "), falling back to default engine");
                this$0.tts = new TextToSpeech(this$0.activity, new TextToSpeech.OnInitListener() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda9
                    @Override // android.speech.tts.TextToSpeech.OnInitListener
                    public final void onInit(int i2) {
                        LocationBridge.initTtsEngine$lambda$3$lambda$2(this.f$0, i2);
                    }
                });
                return;
            }
            Log.e("LocationBridge", "TTS init failed with status " + i);
            return;
        }
        TextToSpeech textToSpeech = this$0.tts;
        if (textToSpeech != null) {
            textToSpeech.setLanguage(Locale.US);
            if (!Intrinsics.areEqual(textToSpeech.getDefaultEngine(), PIPER_ENGINE_PACKAGE)) {
                textToSpeech.setSpeechRate(0.9f);
                textToSpeech.setPitch(0.95f);
            }
            textToSpeech.setOnUtteranceProgressListener(new LocationBridge$initTtsEngine$listener$1$1$1(this$0));
            this$0.ttsReady = true;
            StringBuilder sb = new StringBuilder("TTS engine initialized: ");
            sb.append(textToSpeech.getDefaultEngine());
            sb.append(z ? " (Piper)" : " (fallback)");
            Log.d("LocationBridge", sb.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initTtsEngine$lambda$3$lambda$2(LocationBridge this$0, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (i == 0) {
            this$0.configureFallbackTts();
            return;
        }
        Log.e("LocationBridge", "Fallback TTS init also failed with status " + i);
    }

    private final void configureFallbackTts() {
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.setLanguage(Locale.US);
            textToSpeech.setSpeechRate(0.9f);
            textToSpeech.setPitch(0.95f);
            textToSpeech.setOnUtteranceProgressListener(new LocationBridge$configureFallbackTts$1$1(this));
            this.ttsReady = true;
            Log.d("LocationBridge", "TTS fallback engine initialized: " + textToSpeech.getDefaultEngine());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void duckMusicVolume() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.duckMusicVolume$lambda$5(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void duckMusicVolume$lambda$5(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window.musicDuck)window.musicDuck()", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void restoreMusicVolume() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.restoreMusicVolume$lambda$6(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void restoreMusicVolume$lambda$6(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window.musicUnduck)window.musicUnduck()", null);
    }

    public final void playCustomAudio(String path) {
        Intrinsics.checkNotNullParameter(path, "path");
        duckMusicVolume();
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(path);
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(1).build());
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda11
                @Override // android.media.MediaPlayer.OnCompletionListener
                public final void onCompletion(MediaPlayer mediaPlayer2) {
                    LocationBridge.playCustomAudio$lambda$7(this.f$0, mediaPlayer2);
                }
            });
            mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda14
                @Override // android.media.MediaPlayer.OnErrorListener
                public final boolean onError(MediaPlayer mediaPlayer2, int i, int i2) {
                    return LocationBridge.playCustomAudio$lambda$8(this.f$0, mediaPlayer2, i, i2);
                }
            });
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (Exception e) {
            Log.e("LocationBridge", "Custom audio failed: " + e.getMessage());
            restoreMusicVolume();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playCustomAudio$lambda$7(LocationBridge this$0, MediaPlayer mediaPlayer) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        mediaPlayer.release();
        this$0.restoreMusicVolume();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean playCustomAudio$lambda$8(LocationBridge this$0, MediaPlayer mediaPlayer, int i, int i2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        mediaPlayer.release();
        this$0.restoreMusicVolume();
        return true;
    }

    @JavascriptInterface
    public final void speak(String text) {
        List<String> listEmptyList;
        Intrinsics.checkNotNullParameter(text, "text");
        if (this.ttsEnabled && !isNightMode()) {
            String string = StringsKt.trim((CharSequence) text).toString();
            if (string.length() == 0) {
                return;
            }
            if (this.speakingNow) {
                this.pendingSpeakText = string;
                Log.d("LocationBridge", "speak() queued while busy: " + StringsKt.take(string, 80));
                return;
            }
            Log.d("LocationBridge", "speak() called: " + StringsKt.take(string, 80));
            this.vocalLocal.stop();
            List<String> listTextToClipKeys = textToClipKeys(string);
            List<String> list = listTextToClipKeys;
            final List<String> listResolvePlayableClipKeys = list.isEmpty() ^ true ? this.vocalLocal.resolvePlayableClipKeys(listTextToClipKeys) : CollectionsKt.emptyList();
            if (listResolvePlayableClipKeys.isEmpty()) {
                VocalLocalService vocalLocalService = this.vocalLocal;
                listEmptyList = vocalLocalService.resolvePlayableClipKeys(vocalLocalService.lexiconClipKeysForText(string));
            } else {
                listEmptyList = CollectionsKt.emptyList();
            }
            List<String> list2 = listResolvePlayableClipKeys;
            if (!(!list2.isEmpty())) {
                listResolvePlayableClipKeys = listEmptyList;
            }
            int size = list2.isEmpty() ^ true ? listTextToClipKeys.size() : listEmptyList.size();
            String str = list2.isEmpty() ^ true ? "parser" : "lexicon";
            if (!listResolvePlayableClipKeys.isEmpty()) {
                this.speakingNow = true;
                Log.d("LocationBridge", "VocalLocal(" + str + "): " + listResolvePlayableClipKeys.size() + " playable clips from " + size + " requested: " + CollectionsKt.joinToString$default(listResolvePlayableClipKeys, ", ", null, null, 0, null, null, 62, null));
                this.vocalLocal.setVolume(this.ttsVolume);
                this.vocalLocal.setCallbacks(null, new C00431());
                this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        LocationBridge.speak$lambda$9(this.f$0, listResolvePlayableClipKeys);
                    }
                });
                return;
            }
            if (!list.isEmpty()) {
                Log.w("LocationBridge", "Allen clip path matched the card but resolved no playable clips, skipping engine fallback for: " + StringsKt.take(string, 80));
            } else {
                Log.d("LocationBridge", "No clips for text, skipping: " + StringsKt.take(string, 80));
            }
        }
    }

    /* JADX INFO: renamed from: com.weatherstartv.LocationBridge$speak$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LocationBridge.kt */
    @Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0010\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class C00431 extends Lambda implements Function0<Unit> {
        C00431() {
            super(0);
        }

        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            LocationBridge.this.speakingNow = false;
            LocationBridge.this.restoreMusicVolume();
            Activity activity = LocationBridge.this.activity;
            final LocationBridge locationBridge = LocationBridge.this;
            activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$speak$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    LocationBridge.C00431.invoke$lambda$0(locationBridge);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(LocationBridge this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.webView.evaluateJavascript("if(window._ot8TtsDone)window._ot8TtsDone()", null);
            this$0.playPendingSpeechIfAny();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void speak$lambda$9(LocationBridge this$0, List allenClips) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(allenClips, "$allenClips");
        this$0.webView.evaluateJavascript("if(window._ot8TtsStart)window._ot8TtsStart()", null);
        this$0.duckMusicVolume();
        this$0.vocalLocal.speakClips(allenClips);
    }

    public final void announceMove(String city, String state, final String fallbackLabel) {
        Intrinsics.checkNotNullParameter(city, "city");
        Intrinsics.checkNotNullParameter(state, "state");
        Intrinsics.checkNotNullParameter(fallbackLabel, "fallbackLabel");
        if (!StringsKt.isBlank(city)) {
            if (!StringsKt.isBlank(state)) {
                fallbackLabel = city + ", " + state;
            } else {
                fallbackLabel = city;
            }
        }
        if (StringsKt.isBlank(fallbackLabel)) {
            return;
        }
        this.vocalLocal.cacheLocalCity(city, state, new Function0<Unit>() { // from class: com.weatherstartv.LocationBridge.announceMove.1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                LocationBridge.this.speak("Looks like we've moved. Your Local on the 8's now covers " + fallbackLabel + '.');
            }
        });
    }

    public final JSONObject previewSpeech(String text) throws JSONException {
        String str;
        Intrinsics.checkNotNullParameter(text, "text");
        String string = StringsKt.trim((CharSequence) text).toString();
        List<String> listTextToClipKeys = textToClipKeys(string);
        JSONObject jSONObjectDescribe = this.vocalLocal.describe(listTextToClipKeys);
        VocalLocalService.LexiconMatch lexiconMatchMatchLexicon = this.vocalLocal.matchLexicon(string);
        JSONObject jSONObjectPut = this.vocalLocal.describe(lexiconMatchMatchLexicon.getKeys()).put("coverage", lexiconMatchMatchLexicon.getCoverage()).put("matchedWords", lexiconMatchMatchLexicon.getMatchedWords()).put("totalWords", lexiconMatchMatchLexicon.getTotalWords()).put("unmatched", new JSONArray((Collection) lexiconMatchMatchLexicon.getUnmatched())).put("speakable", VocalLocalService.LexiconMatch.speakable$default(lexiconMatchMatchLexicon, 0.0d, 1, null));
        JSONArray jSONArrayOptJSONArray = jSONObjectDescribe.optJSONArray("playable");
        if (jSONArrayOptJSONArray != null && jSONArrayOptJSONArray.length() > 0) {
            str = "parser";
        } else if (!listTextToClipKeys.isEmpty()) {
            str = "none (parser matched but no playable clips)";
        } else {
            str = VocalLocalService.LexiconMatch.speakable$default(lexiconMatchMatchLexicon, 0.0d, 1, null) ? "lexicon" : "none";
        }
        JSONObject jSONObjectPut2 = new JSONObject().put("text", string).put("path", str).put("parser", jSONObjectDescribe).put("lexicon", jSONObjectPut);
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut2, "put(...)");
        return jSONObjectPut2;
    }

    public final void stopSpeaking() {
        this.vocalLocal.stop();
        this.speakingNow = false;
        this.pendingSpeakText = null;
        restoreMusicVolume();
        this.webView.evaluateJavascript("if(window._ot8TtsDone)window._ot8TtsDone()", null);
    }

    public final JSONObject voiceStatus() throws JSONException {
        JSONObject jSONObjectPut = this.vocalLocal.status().put("ttsEnabled", this.ttsEnabled).put("ttsVolume", Float.valueOf(this.ttsVolume)).put("nightMode", isNightMode());
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
        return jSONObjectPut;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void cacheLocalVoice$default(LocationBridge locationBridge, String str, String str2, Function0 function0, int i, Object obj) {
        if ((i & 4) != 0) {
            function0 = null;
        }
        locationBridge.cacheLocalVoice(str, str2, function0);
    }

    public final void cacheLocalVoice(String city, String state, Function0<Unit> onDone) {
        Intrinsics.checkNotNullParameter(city, "city");
        Intrinsics.checkNotNullParameter(state, "state");
        this.vocalLocal.cacheLocalCity(city, state, onDone);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void playPendingSpeechIfAny() {
        final String str = this.pendingSpeakText;
        String str2 = str;
        if (str2 == null || StringsKt.isBlank(str2) || !this.ttsEnabled) {
            return;
        }
        this.pendingSpeakText = null;
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.playPendingSpeechIfAny$lambda$10(this.f$0, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playPendingSpeechIfAny$lambda$10(LocationBridge this$0, String str) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.speak(str);
    }

    /* JADX WARN: Code duplicated, block: B:149:0x04dc  */
    /* JADX WARN: Code duplicated, block: B:151:0x04e7  */
    /* JADX WARN: Code duplicated, block: B:153:0x0505  */
    /* JADX WARN: Code duplicated, block: B:154:0x051f  */
    /* JADX WARN: Instruction removed from duplicated block: B:151:0x04e7, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:153:0x0505, please report this as an issue */
    private final List<String> textToClipKeys(String text) {
        String strVoiceSlug;
        List<String> groupValues;
        String str;
        String string;
        List<String> groupValues2;
        String str2;
        Integer intOrNull;
        ArrayList arrayList = new ArrayList();
        String string2 = StringsKt.trim((CharSequence) text).toString();
        Log.d("TTS", "textToClipKeys input: \"" + string2 + Typography.quote);
        if (StringsKt.startsWith$default(string2, "Currently", false, 2, (Object) null) || StringsKt.startsWith$default(string2, "Current Conditions", false, 2, (Object) null) || StringsKt.startsWith$default(string2, "Current conditions", false, 2, (Object) null)) {
            String str3 = string2;
            MatchResult matchResultFind$default = Regex.find$default(new Regex("Current Conditions in (.+)", RegexOption.IGNORE_CASE), str3, 0, 2, null);
            MatchResult matchResultFind$default2 = Regex.find$default(new Regex("(-?\\d+)\\s*degrees?\\s+and\\s+(.+?)\\s+in\\s+(.+)"), str3, 0, 2, null);
            if (matchResultFind$default != null) {
                String strVoiceSlug2 = voiceSlug(matchResultFind$default.getGroupValues().get(1));
                arrayList.add("transition/current_intro");
                arrayList.add("city_in/" + strVoiceSlug2);
            } else if (matchResultFind$default2 != null) {
                String strVoiceSlug3 = voiceSlug(matchResultFind$default2.getGroupValues().get(3));
                Integer intOrNull2 = StringsKt.toIntOrNull(matchResultFind$default2.getGroupValues().get(1));
                String strConditionVoiceSlug = conditionVoiceSlug(matchResultFind$default2.getGroupValues().get(2));
                arrayList.add("transition/current_intro");
                arrayList.add("city_in/" + strVoiceSlug3);
                if (intOrNull2 != null) {
                    arrayList.add("temp/" + intOrNull2);
                }
                arrayList.add("condition/" + strConditionVoiceSlug);
            } else {
                arrayList.add("transition/current_intro");
                Log.w("TTS", "Current conditions regex FAILED for: \"" + string2 + Typography.quote);
            }
        } else if (StringsKt.startsWith$default(string2, "Extended forecast", false, 2, (Object) null) || StringsKt.startsWith$default(string2, "And continuing", false, 2, (Object) null)) {
            arrayList.add(StringsKt.startsWith$default(string2, "And", false, 2, (Object) null) ? "transition/extended_cont" : "transition/extended_intro");
            for (MatchResult matchResult : Regex.findAll$default(new Regex("(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday|Today|Tonight|Tomorrow|This Afternoon),?\\s*([^,]*?),?\\s*high\\s+(-?\\d+),?\\s*low\\s+(-?\\d+)"), string2, 0, 2, null)) {
                String lowerCase = matchResult.getGroupValues().get(1).toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                String strReplace$default = StringsKt.replace$default(lowerCase, " ", "_", false, 4, (Object) null);
                if (Intrinsics.areEqual(strReplace$default, "today") || Intrinsics.areEqual(strReplace$default, "tonight")) {
                    arrayList.add("day/" + strReplace$default + "_2");
                } else {
                    arrayList.add("day/" + strReplace$default);
                }
                String string3 = StringsKt.trim((CharSequence) matchResult.getGroupValues().get(2)).toString();
                if (string3.length() > 0) {
                    arrayList.add("condition/" + conditionVoiceSlug(string3));
                }
                Integer intOrNull3 = StringsKt.toIntOrNull(matchResult.getGroupValues().get(3));
                Integer intOrNull4 = StringsKt.toIntOrNull(matchResult.getGroupValues().get(4));
                if (intOrNull3 != null) {
                    arrayList.add("high/" + intOrNull3);
                }
                if (intOrNull4 != null) {
                    arrayList.add("low/" + intOrNull4);
                }
            }
        } else if (StringsKt.startsWith$default(string2, "Your local doppler radar for", false, 2, (Object) null)) {
            arrayList.add("transition/radar_for");
            arrayList.add("city/" + voiceSlug(StringsKt.removePrefix(string2, (CharSequence) "Your local doppler radar for")));
        } else {
            String str4 = string2;
            if (StringsKt.contains$default((CharSequence) str4, (CharSequence) "doppler radar", false, 2, (Object) null)) {
                arrayList.add("transition/radar_intro");
            } else if (StringsKt.startsWith$default(string2, "Latest observations", false, 2, (Object) null)) {
                arrayList.add("transition/observations_intro");
                MatchResult matchResultFind$default3 = Regex.find$default(new Regex("(\\d+)\\s+stations"), str4, 0, 2, null);
                if (matchResultFind$default3 != null && (intOrNull = StringsKt.toIntOrNull(matchResultFind$default3.getGroupValues().get(1))) != null) {
                    arrayList.add("obs_count/" + intOrNull);
                }
                MatchResult matchResultFind$default4 = Regex.find$default(new Regex("including\\s+(.+?)(?:,|$)"), str4, 0, 2, null);
                if (matchResultFind$default4 != null) {
                    arrayList.add("connector/including");
                    arrayList.add("city/" + voiceSlug(matchResultFind$default4.getGroupValues().get(1)));
                }
                if (StringsKt.contains$default((CharSequence) str4, (CharSequence) "average temperature", false, 2, (Object) null)) {
                    arrayList.add("connector/with_avg_temp");
                    MatchResult matchResultFind$default5 = Regex.find$default(new Regex("temperature of (\\d+)"), str4, 0, 2, null);
                    if (matchResultFind$default5 != null) {
                        arrayList.add("temp/" + matchResultFind$default5.getGroupValues().get(1));
                    }
                }
            } else if (StringsKt.startsWith$default(string2, "Local forecast", false, 2, (Object) null)) {
                int i = Calendar.getInstance().get(11);
                arrayList.add("transition/".concat((i >= 18 || i < 6) ? "forecast_tonight" : "forecast_today"));
                String string4 = StringsKt.trim((CharSequence) StringsKt.removePrefix(string2, (CharSequence) "Local forecast.")).toString();
                if (string4.length() > 0) {
                    parseForecastBody(string4, arrayList);
                }
            } else if (StringsKt.startsWith$default(string2, "Your hourly", false, 2, (Object) null)) {
                arrayList.add("transition/hourly_intro");
            } else if (StringsKt.startsWith$default(string2, "Hourly temperature", false, 2, (Object) null)) {
                arrayList.add("transition/hourly_graph");
            } else if (StringsKt.startsWith$default(string2, "Regional", false, 2, (Object) null)) {
                arrayList.add("transition/regional_intro");
            } else if (StringsKt.startsWith$default(string2, "Advanced radar", false, 2, (Object) null)) {
                arrayList.add("transition/advanced_radar");
                MatchResult matchResultFind$default6 = Regex.find$default(new Regex("for\\s+(.+)"), str4, 0, 2, null);
                if (matchResultFind$default6 != null) {
                    arrayList.add("city/" + voiceSlug(matchResultFind$default6.getGroupValues().get(1)));
                }
            } else if (StringsKt.startsWith$default(string2, "Live webcam", false, 2, (Object) null)) {
                arrayList.add("transition/webcam_intro");
                MatchResult matchResultFind$default7 = Regex.find$default(new Regex("from\\s+(.+?)(?:[,.]|$)", RegexOption.IGNORE_CASE), str4, 0, 2, null);
                if (matchResultFind$default7 != null) {
                    arrayList.add("city/" + voiceSlug(matchResultFind$default7.getGroupValues().get(1)));
                }
                MatchResult matchResultFind$default8 = Regex.find$default(new Regex("(?:Local|Nearby)\\s+weather:\\s*(-?\\d+)[^A-Za-z0-9]+([A-Za-z][A-Za-z '\\-/]*)", RegexOption.IGNORE_CASE), str4, 0, 2, null);
                if (matchResultFind$default8 != null) {
                    Integer intOrNull5 = StringsKt.toIntOrNull(matchResultFind$default8.getGroupValues().get(1));
                    String strConditionVoiceSlug2 = conditionVoiceSlug(matchResultFind$default8.getGroupValues().get(2));
                    if (intOrNull5 != null) {
                        arrayList.add("temp/" + intOrNull5);
                    }
                    if (strConditionVoiceSlug2.length() > 0) {
                        arrayList.add("condition/" + strConditionVoiceSlug2);
                    }
                }
            } else if (StringsKt.startsWith$default(string2, "Air quality", false, 2, (Object) null) || StringsKt.startsWith$default(string2, "The air quality", false, 2, (Object) null)) {
                arrayList.add("transition/aqi_intro");
                MatchResult matchResultFind$default9 = Regex.find$default(new Regex("index is\\s+(\\d+)(?:,|\\s)+(.*?)(?:\\.|$)", RegexOption.IGNORE_CASE), str4, 0, 2, null);
                if (matchResultFind$default9 != null) {
                    Integer intOrNull6 = StringsKt.toIntOrNull(matchResultFind$default9.getGroupValues().get(1));
                    arrayList.add("aqi/" + aqiVoiceSlug(matchResultFind$default9.getGroupValues().get(2)));
                    if (intOrNull6 != null) {
                        arrayList.add("connector/aqi_value");
                        arrayList.add("number/" + intOrNull6);
                    }
                }
            } else if (StringsKt.startsWith$default(string2, "Pollen forecast", false, 2, (Object) null)) {
                arrayList.add("transition/pollen_intro");
                for (MatchResult matchResult2 : Regex.findAll$default(new Regex("(\\w+)\\s+pollen\\s+is\\s+(\\w[\\w\\s]*?)(?:\\.|,|$)", RegexOption.IGNORE_CASE), str4, 0, 2, null)) {
                    String strVoiceSlug4 = voiceSlug(matchResult2.getGroupValues().get(1));
                    String strVoiceSlug5 = voiceSlug(matchResult2.getGroupValues().get(2));
                    arrayList.add("pollen/" + strVoiceSlug4);
                    arrayList.add("pollen/is_" + strVoiceSlug5);
                }
            } else if (StringsKt.startsWith$default(string2, "The almanac", false, 2, (Object) null)) {
                arrayList.add("transition/almanac_intro");
                MatchResult matchResultFind$default10 = Regex.find$default(new Regex("[Ss]unrise at (\\d{1,2}:\\d{2}(?:\\s*[AP]M)?)", RegexOption.IGNORE_CASE), str4, 0, 2, null);
                if (matchResultFind$default10 != null) {
                    arrayList.add("connector/sunrise_at");
                    arrayList.addAll(textToClipKeys$parseTimeToNumberClips(matchResultFind$default10.getGroupValues().get(1)));
                }
                MatchResult matchResultFind$default11 = Regex.find$default(new Regex("[Ss]unset at (\\d{1,2}:\\d{2}(?:\\s*[AP]M)?)", RegexOption.IGNORE_CASE), str4, 0, 2, null);
                if (matchResultFind$default11 != null) {
                    arrayList.add("connector/sunset_at");
                    arrayList.addAll(textToClipKeys$parseTimeToNumberClips(matchResultFind$default11.getGroupValues().get(1)));
                }
            } else if (StringsKt.startsWith$default(string2, "The travel", false, 2, (Object) null)) {
                arrayList.add("transition/travel_intro");
            } else if (StringsKt.startsWith$default(string2, "Storm prediction", false, 2, (Object) null)) {
                arrayList.add("transition/spc_intro");
            } else if (StringsKt.startsWith$default(string2, "Weather alert", false, 2, (Object) null)) {
                arrayList.add("transition/hazard_intro");
                String lowerCase2 = StringsKt.trim((CharSequence) StringsKt.substringBefore$default(StringsKt.trim((CharSequence) StringsKt.removePrefix(string2, (CharSequence) "Weather alert.")).toString(), ".", (String) null, 2, (Object) null)).toString().toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                String strVoiceSlug6 = voiceSlug(lowerCase2);
                if (strVoiceSlug6.length() > 0) {
                    arrayList.add("hazard/" + strVoiceSlug6);
                }
            } else if (StringsKt.startsWith$default(string2, "Looks like we've moved", false, 2, (Object) null) || StringsKt.startsWith$default(string2, "Your Local on the 8's now covers", false, 2, (Object) null)) {
                arrayList.add("transition/moved_intro");
                MatchResult matchResultFind$default12 = Regex.find$default(new Regex("covers\\s+(.+?)(?:,\\s*([A-Za-z .]+?))?\\.?$"), str4, 0, 2, null);
                String str5 = "";
                if (matchResultFind$default12 == null || (groupValues2 = matchResultFind$default12.getGroupValues()) == null || (str2 = groupValues2.get(1)) == null || (strVoiceSlug = voiceSlug(str2)) == null) {
                    strVoiceSlug = "";
                }
                if (matchResultFind$default12 != null && (groupValues = matchResultFind$default12.getGroupValues()) != null && (str = groupValues.get(2)) != null && (string = StringsKt.trim((CharSequence) str).toString()) != null) {
                    str5 = string;
                }
                if (strVoiceSlug.length() > 0) {
                    if (this.vocalLocal.hasAnyClip(CollectionsKt.listOf("city/" + strVoiceSlug))) {
                        arrayList.add("city/" + strVoiceSlug);
                        if (str5.length() > 0) {
                            String str6 = "state/" + VocalLocalService.INSTANCE.stateSlug(str5);
                            if (this.vocalLocal.hasAnyClip(CollectionsKt.listOf(str6))) {
                                arrayList.add(str6);
                            }
                        }
                    } else if (str5.length() > 0) {
                        if (this.vocalLocal.hasAnyClip(CollectionsKt.listOf("state/" + VocalLocalService.INSTANCE.stateSlug(str5)))) {
                            arrayList.add("connector/your_area");
                            arrayList.add("state/" + VocalLocalService.INSTANCE.stateSlug(str5));
                        } else {
                            arrayList.add("connector/your_area");
                        }
                    } else {
                        arrayList.add("connector/your_area");
                    }
                } else if (str5.length() > 0) {
                    if (this.vocalLocal.hasAnyClip(CollectionsKt.listOf("state/" + VocalLocalService.INSTANCE.stateSlug(str5)))) {
                        arrayList.add("connector/your_area");
                        arrayList.add("state/" + VocalLocalService.INSTANCE.stateSlug(str5));
                    } else {
                        arrayList.add("connector/your_area");
                    }
                } else {
                    arrayList.add("connector/your_area");
                }
            } else if (StringsKt.startsWith$default(string2, "Booting", false, 2, (Object) null)) {
                arrayList.add("template/booting");
            } else if (StringsKt.startsWith$default(string2, "Now it's time", false, 2, (Object) null)) {
                arrayList.add("template/on_the_8s");
            } else if (StringsKt.startsWith$default(string2, "Alarm", false, 2, (Object) null)) {
                arrayList.add("template/alarm");
            } else if (StringsKt.startsWith$default(string2, "Snoozed", false, 2, (Object) null)) {
                arrayList.add("template/snooze");
            } else {
                Log.w("TTS", "No clip mapping for text: \"" + StringsKt.take(string2, 60) + Typography.quote);
            }
        }
        Log.d("TTS", "Clip keys (" + arrayList.size() + "): " + CollectionsKt.joinToString$default(arrayList, " -> ", null, null, 0, null, null, 62, null));
        return arrayList;
    }

    private static final List<String> textToClipKeys$parseTimeToNumberClips(String str) {
        MatchResult matchResultFind$default = Regex.find$default(new Regex("(\\d{1,2}):(\\d{2})(?:\\s*(AM|PM))?", RegexOption.IGNORE_CASE), str, 0, 2, null);
        if (matchResultFind$default == null) {
            return CollectionsKt.emptyList();
        }
        int i = Integer.parseInt(matchResultFind$default.getGroupValues().get(1));
        Integer intOrNull = StringsKt.toIntOrNull(matchResultFind$default.getGroupValues().get(2));
        int iIntValue = intOrNull != null ? intOrNull.intValue() : 0;
        String lowerCase = matchResultFind$default.getGroupValues().get(3).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (lowerCase.length() == 0) {
            if (i == 0) {
                i = 12;
            } else if (i > 12) {
                i -= 12;
            }
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add("number/" + i);
        if (iIntValue > 0) {
            arrayList.add("number/" + iIntValue);
        }
        return arrayList;
    }

    /* JADX WARN: Code duplicated, block: B:41:0x020d  */
    /* JADX WARN: Code duplicated, block: B:43:0x0222  */
    /* JADX WARN: Code duplicated, block: B:46:0x0246  */
    /* JADX WARN: Code duplicated, block: B:48:0x025b  */
    /* JADX WARN: Code duplicated, block: B:57:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:58:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:43:0x0222, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:48:0x025b, please report this as an issue */
    private final void parseForecastBody(String body, List<String> keys) {
        MatchResult matchResultFind$default;
        MatchResult matchResultFind$default2;
        Integer intOrNull;
        Integer intOrNull2;
        String str;
        String lowerCase = body.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str2 = lowerCase;
        MatchResult matchResultFind$default3 = Regex.find$default(new Regex("^(tomorrow|this afternoon|monday|tuesday|wednesday|thursday|friday|saturday|sunday)", RegexOption.IGNORE_CASE), str2, 0, 2, null);
        if (matchResultFind$default3 != null) {
            String lowerCase2 = matchResultFind$default3.getGroupValues().get(1).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
            keys.add("day/" + StringsKt.replace$default(lowerCase2, " ", "_", false, 4, (Object) null));
        }
        for (Map.Entry entry : MapsKt.linkedMapOf(TuplesKt.to("areas of fog", "areas_of_fog"), TuplesKt.to("patchy frost", "patchy_frost"), TuplesKt.to("clearing late", "clearing_late"), TuplesKt.to("increasing clouds", "increasing_clouds"), TuplesKt.to("decreasing clouds", "decreasing_clouds"), TuplesKt.to("wind chill", "wind_chill"), TuplesKt.to("heat index", "heat_index"), TuplesKt.to("overnight", "overnight")).entrySet()) {
            String str3 = (String) entry.getKey();
            String str4 = (String) entry.getValue();
            if (StringsKt.contains$default((CharSequence) str2, (CharSequence) str3, false, 2, (Object) null)) {
                keys.add("forecast_body/" + str4);
            }
        }
        String str5 = body;
        MatchResult matchResultFind$default4 = Regex.find$default(new Regex("(?:slight\\s+)?chance\\s+of\\s+(rain\\s*showers?|rain|snow\\s*showers?|snow|thunderstorms?|showers?\\s*(?:and\\s*)?thunderstorms?|showers?|freezing\\s*rain|sleet|wintry\\s*mix)(?:\\s+(\\d+)\\s*(?:%|percent))?", RegexOption.IGNORE_CASE), str5, 0, 2, null);
        if (matchResultFind$default4 != null) {
            String lowerCase3 = matchResultFind$default4.getGroupValues().get(1).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase3, "toLowerCase(...)");
            String str6 = lowerCase3;
            if (StringsKt.contains$default((CharSequence) str6, (CharSequence) "thunder", false, 2, (Object) null)) {
                str = "thunderstorms";
            } else if (StringsKt.contains$default((CharSequence) str6, (CharSequence) "snow", false, 2, (Object) null)) {
                str = "snow";
            } else if (StringsKt.contains$default((CharSequence) str6, (CharSequence) "shower", false, 2, (Object) null)) {
                str = "showers";
            } else {
                if (!StringsKt.contains$default((CharSequence) str6, (CharSequence) "sleet", false, 2, (Object) null) && !StringsKt.contains$default((CharSequence) str6, (CharSequence) "wintry", false, 2, (Object) null)) {
                    StringsKt.contains$default((CharSequence) str6, (CharSequence) "freezing", false, 2, (Object) null);
                }
                str = "rain";
            }
            keys.add("forecast_body/chance_of_".concat(str));
            Integer intOrNull3 = StringsKt.toIntOrNull(matchResultFind$default4.getGroupValues().get(2));
            if (intOrNull3 != null) {
                keys.add("number/" + intOrNull3);
                keys.add("unit/percent");
            }
        } else {
            Iterator it = CollectionsKt.listOf((Object[]) new String[]{"scattered thunderstorms", "isolated thunderstorms", "showers and thunderstorms", "scattered showers", "rain showers", "mostly sunny", "partly cloudy", "mostly cloudy", "freezing rain", "freezing drizzle", "light rain", "heavy rain", "light snow", "heavy snow", "blowing snow", "sunny", "cloudy", "overcast", "clear", "rain", "showers", "snow", "thunderstorms", "thunderstorm", "fog", "sleet", "windy", "breezy"}).iterator();
            while (true) {
                if (it.hasNext()) {
                    String str7 = (String) it.next();
                    if (StringsKt.contains$default((CharSequence) str2, (CharSequence) str7, false, 2, (Object) null)) {
                        keys.add("condition/" + conditionVoiceSlug(str7));
                        break;
                    }
                }
            }
            matchResultFind$default = Regex.find$default(new Regex("highs?\\s+(?:near|around|of|up to)\\s+(-?\\d+)", RegexOption.IGNORE_CASE), str5, 0, 2, null);
            if (matchResultFind$default != null) {
                keys.add("forecast_body/highs_near");
                intOrNull2 = StringsKt.toIntOrNull(matchResultFind$default.getGroupValues().get(1));
                if (intOrNull2 != null) {
                    keys.add("temp/" + intOrNull2.intValue());
                }
            }
            matchResultFind$default2 = Regex.find$default(new Regex("lows?\\s+(?:near|around|of|down to)\\s+(-?\\d+)", RegexOption.IGNORE_CASE), str5, 0, 2, null);
            if (matchResultFind$default2 != null) {
                keys.add("forecast_body/lows_near");
                intOrNull = StringsKt.toIntOrNull(matchResultFind$default2.getGroupValues().get(1));
                if (intOrNull != null) {
                    keys.add("temp/" + intOrNull.intValue());
                }
            }
        }
        matchResultFind$default = Regex.find$default(new Regex("highs?\\s+(?:near|around|of|up to)\\s+(-?\\d+)", RegexOption.IGNORE_CASE), str5, 0, 2, null);
        if (matchResultFind$default != null) {
            keys.add("forecast_body/highs_near");
            intOrNull2 = StringsKt.toIntOrNull(matchResultFind$default.getGroupValues().get(1));
            if (intOrNull2 != null) {
                keys.add("temp/" + intOrNull2.intValue());
            }
        }
        matchResultFind$default2 = Regex.find$default(new Regex("lows?\\s+(?:near|around|of|down to)\\s+(-?\\d+)", RegexOption.IGNORE_CASE), str5, 0, 2, null);
        if (matchResultFind$default2 != null) {
            keys.add("forecast_body/lows_near");
            intOrNull = StringsKt.toIntOrNull(matchResultFind$default2.getGroupValues().get(1));
            if (intOrNull != null) {
                keys.add("temp/" + intOrNull.intValue());
            }
        }
    }

    private final String voiceSlug(String value) {
        String lowerCase = StringsKt.trim((CharSequence) value).toString().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return StringsKt.trim(new Regex("[^a-z0-9]+").replace(StringsKt.replace$default(StringsKt.replace$default(StringsKt.replace$default(StringsKt.replace$default(lowerCase, "&", " and ", false, 4, (Object) null), ".", "", false, 4, (Object) null), "'", "", false, 4, (Object) null), "/", "_", false, 4, (Object) null), "_"), '_');
    }

    private final String conditionVoiceSlug(String value) {
        String strVoiceSlug = voiceSlug(value);
        if (Intrinsics.areEqual(strVoiceSlug, "fair_skies")) {
            return "fair";
        }
        if (Intrinsics.areEqual(strVoiceSlug, "mostly_clear_skies")) {
            return "mostly_clear";
        }
        if (Intrinsics.areEqual(strVoiceSlug, "mostly_cloudy_skies")) {
            return "mostly_cloudy";
        }
        if (Intrinsics.areEqual(strVoiceSlug, "a_few_clouds") || Intrinsics.areEqual(strVoiceSlug, "few_clouds")) {
            return "partly_cloudy";
        }
        if (Intrinsics.areEqual(strVoiceSlug, "partly_sunny")) {
            return "mostly_sunny";
        }
        String str = strVoiceSlug;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "showers", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null)) {
            return "showers_tstorms";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "isolated", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null)) {
            return "isolated_thunderstorms";
        }
        return (StringsKt.contains$default((CharSequence) str, (CharSequence) "scattered", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null)) ? "scattered_thunderstorms" : strVoiceSlug;
    }

    private final String aqiVoiceSlug(String value) {
        String strVoiceSlug = voiceSlug(value);
        if (StringsKt.contains$default((CharSequence) strVoiceSlug, (CharSequence) "very_unhealthy", false, 2, (Object) null)) {
            return "very_unhealthy";
        }
        if (StringsKt.contains$default((CharSequence) strVoiceSlug, (CharSequence) "sensitive", false, 2, (Object) null)) {
            return "unhealthy_sensitive";
        }
        if (StringsKt.contains$default((CharSequence) strVoiceSlug, (CharSequence) "hazardous", false, 2, (Object) null)) {
            return "hazardous";
        }
        if (StringsKt.contains$default((CharSequence) strVoiceSlug, (CharSequence) "unhealthy", false, 2, (Object) null)) {
            return "unhealthy";
        }
        return StringsKt.contains$default((CharSequence) strVoiceSlug, (CharSequence) "moderate", false, 2, (Object) null) ? "moderate" : "good";
    }

    public final void setTtsVolume(float vol) {
        this.ttsVolume = RangesKt.coerceIn(vol, 0.0f, 1.0f);
    }

    @JavascriptInterface
    public final void setTtsEnabled(boolean enabled) {
        this.ttsEnabled = enabled;
        this.activity.getSharedPreferences(PREFS_CUSTOM, 0).edit().putString("tts_enabled", enabled ? "true" : "false").apply();
        Log.d("LocationBridge", "TTS enabled=" + enabled + " (saved)");
        if (enabled) {
            return;
        }
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
        this.vocalLocal.stop();
        this.speakingNow = false;
        this.pendingSpeakText = null;
        restoreMusicVolume();
    }

    public final void setTtsMuted(boolean muted) {
        this.ttsEnabled = !muted;
        if (muted) {
            this.vocalLocal.stop();
            this.speakingNow = false;
            this.pendingSpeakText = null;
        }
        Log.d("LocationBridge", "TTS muted=" + muted + " (temporary)");
    }

    public final void shutdownTts() {
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
        TextToSpeech textToSpeech2 = this.tts;
        if (textToSpeech2 != null) {
            textToSpeech2.shutdown();
        }
        this.tts = null;
        this.ttsReady = false;
    }

    @JavascriptInterface
    public final void requestLocation() {
        if (ContextCompat.checkSelfPermission(this.activity, "android.permission.ACCESS_FINE_LOCATION") != 0) {
            this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    LocationBridge.requestLocation$lambda$14(this.f$0);
                }
            });
        } else {
            fetchLocation();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestLocation$lambda$14(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ActivityCompat.requestPermissions(this$0.activity, new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 1001);
    }

    public final void onPermissionResult(boolean granted) {
        if (granted) {
            fetchLocation();
        } else {
            callbackError();
        }
    }

    private final void fetchLocation() {
        if (ContextCompat.checkSelfPermission(this.activity, "android.permission.ACCESS_FINE_LOCATION") != 0) {
            callbackError();
        } else {
            this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    LocationBridge.fetchLocation$lambda$17(this.f$0);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchLocation$lambda$17(final LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Task<Location> lastLocation = this$0.fusedClient.getLastLocation();
        final Function1<Location, Unit> function1 = new Function1<Location, Unit>() { // from class: com.weatherstartv.LocationBridge$fetchLocation$1$1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Location location) {
                invoke2(location);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(Location location) {
                if (location != null) {
                    this.this$0.callbackSuccess(location.getLatitude(), location.getLongitude());
                } else {
                    this.this$0.callbackError();
                }
            }
        };
        lastLocation.addOnSuccessListener(new OnSuccessListener() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda6
            @Override // com.google.android.gms.tasks.OnSuccessListener
            public final void onSuccess(Object obj) {
                LocationBridge.fetchLocation$lambda$17$lambda$15(function1, obj);
            }
        }).addOnFailureListener(new OnFailureListener() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda7
            @Override // com.google.android.gms.tasks.OnFailureListener
            public final void onFailure(Exception exc) {
                LocationBridge.fetchLocation$lambda$17$lambda$16(this.f$0, exc);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchLocation$lambda$17$lambda$15(Function1 tmp0, Object obj) {
        Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
        tmp0.invoke(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchLocation$lambda$17$lambda$16(LocationBridge this$0, Exception it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(it, "it");
        this$0.callbackError();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void callbackSuccess(double lat, double lon) {
        Log.d("LocationBridge", "Location fix: lat=" + lat + " lon=" + lon);
        final String strBuildSuccessJs = INSTANCE.buildSuccessJs(lat, lon);
        this.webView.post(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.callbackSuccess$lambda$18(this.f$0, strBuildSuccessJs);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void callbackSuccess$lambda$18(LocationBridge this$0, String js) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(js, "$js");
        this$0.webView.evaluateJavascript(js, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void callbackError() {
        Log.d("LocationBridge", "Location unavailable, falling back to IP geo");
        this.webView.post(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.callbackError$lambda$19(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void callbackError$lambda$19(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript(INSTANCE.buildErrorJs(), null);
    }

    @JavascriptInterface
    public final void saveLocation(double lat, double lon) {
        SharedPreferences sharedPreferences = this.activity.getSharedPreferences(PREFS, 0);
        float f = (float) lat;
        boolean z = (sharedPreferences.getFloat(KEY_LAT, Float.NaN) == f && sharedPreferences.getFloat(KEY_LON, Float.NaN) == ((float) lon)) ? false : true;
        SharedPreferences.Editor editorPutFloat = sharedPreferences.edit().putFloat(KEY_LAT, f).putFloat(KEY_LON, (float) lon);
        if (z) {
            String string = sharedPreferences.getString(LocationWatcher.KEY_LOC_MODE, DebugKt.DEBUG_PROPERTY_VALUE_AUTO);
            String str = LocationWatcher.SRC_MANUAL;
            if (!Intrinsics.areEqual(string, LocationWatcher.SRC_MANUAL)) {
                str = LocationWatcher.SRC_JS;
            }
            editorPutFloat.putString(LocationWatcher.KEY_LOC_SOURCE, str);
            WeatherDataCache.INSTANCE.invalidateLocation();
        }
        editorPutFloat.apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestReload$lambda$20(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.reload();
    }

    @JavascriptInterface
    public final void requestReload() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.requestReload$lambda$20(this.f$0);
            }
        });
    }

    @JavascriptInterface
    public final String getWindyWebcamsKey() {
        String secureSetting = getSecureSetting("windy_webcams_key");
        return secureSetting == null ? "" : secureSetting;
    }

    @JavascriptInterface
    public final String getWindyPointKey() {
        String secureSetting = getSecureSetting("windy_point_key");
        return secureSetting == null ? "" : secureSetting;
    }

    @JavascriptInterface
    public final String getWindyMapKey() {
        String secureSetting = getSecureSetting("windy_map_key");
        return secureSetting == null ? "" : secureSetting;
    }

    @JavascriptInterface
    public final String getGoogleApiKey() {
        String secureSetting = getSecureSetting("google_api_key");
        return secureSetting == null ? "" : secureSetting;
    }

    @JavascriptInterface
    public final String getMapAssetMode() {
        String string = this.activity.getSharedPreferences(PREFS_CUSTOM, 0).getString("map_asset_mode", "bundled");
        return string == null ? "bundled" : string;
    }

    @JavascriptInterface
    public final String cacheRemoteAsset(String url, String cacheKey) {
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(cacheKey, "cacheKey");
        return cacheRemoteAssetInternal(url, cacheKey, 86400000L);
    }

    @JavascriptInterface
    public final String cacheRemoteAssetFresh(String url, String cacheKey, long maxAgeMs) {
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(cacheKey, "cacheKey");
        return cacheRemoteAssetInternal(url, cacheKey, RangesKt.coerceAtLeast(maxAgeMs, 60000L));
    }

    private final String cacheRemoteAssetInternal(String url, String cacheKey, long maxAgeMs) throws NoSuchAlgorithmException {
        if (StringsKt.isBlank(url)) {
            return url;
        }
        File fileResolveRemoteAssetFile = resolveRemoteAssetFile(url, cacheKey);
        if (fileResolveRemoteAssetFile.exists() && System.currentTimeMillis() - fileResolveRemoteAssetFile.lastModified() < maxAgeMs) {
            String name = fileResolveRemoteAssetFile.getName();
            Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
            return buildCachedAssetUrl(name);
        }
        try {
            URLConnection uRLConnectionOpenConnection = new URL(url).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(AccessibilityNodeInfoCompat.EXTRA_DATA_TEXT_CHARACTER_LOCATION_ARG_MAX_LENGTH);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/0.8");
            int responseCode = httpURLConnection.getResponseCode();
            if (200 > responseCode || responseCode >= 300) {
                httpURLConnection.disconnect();
                if (!fileResolveRemoteAssetFile.exists()) {
                    return url;
                }
                String name2 = fileResolveRemoteAssetFile.getName();
                Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
                return buildCachedAssetUrl(name2);
            }
            File parentFile = fileResolveRemoteAssetFile.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            File file = new File(fileResolveRemoteAssetFile.getParentFile(), fileResolveRemoteAssetFile.getName() + ".tmp");
            InputStream inputStream = httpURLConnection.getInputStream();
            try {
                InputStream inputStream2 = inputStream;
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    Intrinsics.checkNotNull(inputStream2);
                    ByteStreamsKt.copyTo$default(inputStream2, fileOutputStream, 0, 2, null);
                    CloseableKt.closeFinally(fileOutputStream, null);
                    CloseableKt.closeFinally(inputStream, null);
                    httpURLConnection.disconnect();
                    if (fileResolveRemoteAssetFile.exists()) {
                        fileResolveRemoteAssetFile.delete();
                    }
                    file.renameTo(fileResolveRemoteAssetFile);
                    String name3 = fileResolveRemoteAssetFile.getName();
                    Intrinsics.checkNotNullExpressionValue(name3, "getName(...)");
                    return buildCachedAssetUrl(name3);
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
        } catch (Exception unused) {
            if (!fileResolveRemoteAssetFile.exists()) {
                return url;
            }
            String name4 = fileResolveRemoteAssetFile.getName();
            Intrinsics.checkNotNullExpressionValue(name4, "getName(...)");
            return buildCachedAssetUrl(name4);
        }
    }

    private final String getSecureSetting(String key) {
        String string;
        String secure = SecurePrefs.INSTANCE.getSecure(this.activity, key);
        String string2 = secure != null ? StringsKt.trim((CharSequence) secure).toString() : null;
        String str = string2;
        if (str != null && str.length() != 0) {
            return string2;
        }
        String string3 = this.activity.getSharedPreferences(PREFS_CUSTOM, 0).getString(key, null);
        if (string3 == null || (string = StringsKt.trim((CharSequence) string3).toString()) == null || string.length() <= 0) {
            return null;
        }
        return string;
    }

    private final File resolveRemoteAssetFile(String url, String cacheKey) throws NoSuchAlgorithmException {
        File file = new File(this.activity.getCacheDir(), "remote-assets");
        String strGuessRemoteAssetSuffix = guessRemoteAssetSuffix(url);
        if (!StringsKt.isBlank(cacheKey)) {
            url = cacheKey;
        }
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = url.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bArrDigest = messageDigest.digest(bytes);
        Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
        return new File(file, ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.LocationBridge$resolveRemoteAssetFile$digest$1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null) + strGuessRemoteAssetSuffix);
    }

    private final String guessRemoteAssetSuffix(String url) {
        try {
            url = new URL(url).getPath();
        } catch (Exception unused) {
        }
        Intrinsics.checkNotNull(url);
        int iLastIndexOf$default = StringsKt.lastIndexOf$default((CharSequence) url, '.', 0, false, 6, (Object) null);
        if (iLastIndexOf$default < 0 || iLastIndexOf$default == url.length() - 1) {
            return ".bin";
        }
        String strSubstring = url.substring(iLastIndexOf$default);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        Locale US = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US, "US");
        String lowerCase = strSubstring.toLowerCase(US);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (lowerCase.length() <= 8) {
            return new Regex("\\.[a-z0-9]+").matches(lowerCase) ? lowerCase : ".bin";
        }
        return ".bin";
    }

    private final String buildCachedAssetUrl(String fileName) {
        return "https://appassets.androidplatform.net/cache/" + fileName;
    }

    @JavascriptInterface
    public final void clearSavedLocation() {
        this.activity.getSharedPreferences(PREFS, 0).edit().remove(KEY_LAT).remove(KEY_LON).remove(LocationWatcher.KEY_LOC_SOURCE).apply();
        WeatherDataCache.INSTANCE.invalidateLocation();
    }

    @JavascriptInterface
    public final void setLocationMode(String mode, boolean ipGeo) {
        Intrinsics.checkNotNullParameter(mode, "mode");
        String str = LocationWatcher.SRC_MANUAL;
        if (!Intrinsics.areEqual(mode, LocationWatcher.SRC_MANUAL)) {
            str = DebugKt.DEBUG_PROPERTY_VALUE_AUTO;
        }
        this.activity.getSharedPreferences(PREFS, 0).edit().putString(LocationWatcher.KEY_LOC_MODE, str).putString(LocationWatcher.KEY_IPGEO, ipGeo ? "1" : "0").apply();
        Log.d("LocationBridge", "Location mode=" + str + " ipGeo=" + ipGeo + " (saved)");
    }

    @JavascriptInterface
    public final void redetectLocation() {
        LocationWatcher locationWatcher = this.locationWatcher;
        if (locationWatcher != null) {
            LocationWatcher.check$default(locationWatcher, "redetect", true, false, 4, null);
        }
    }

    @JavascriptInterface
    public final void saveSettings(String queryString) {
        Intrinsics.checkNotNullParameter(queryString, "queryString");
        String string = "";
        String strReplace = new Regex("[?&]latLon=[^&]*").replace(queryString, "");
        if (strReplace.length() != 0) {
            if (StringsKt.startsWith$default(strReplace, "&", false, 2, (Object) null)) {
                StringBuilder sb = new StringBuilder("?");
                String strSubstring = strReplace.substring(1);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                sb.append(strSubstring);
                string = sb.toString();
            } else {
                string = strReplace;
            }
        }
        this.activity.getSharedPreferences(PREFS, 0).edit().putString("saved_query", string).apply();
    }

    @JavascriptInterface
    public final void setSystemVolume(int percent) {
        int streamMaxVolume = this.audioManager.getStreamMaxVolume(3);
        this.audioManager.setStreamVolume(3, RangesKt.coerceIn((percent * streamMaxVolume) / 100, 0, streamMaxVolume), 0);
    }

    @JavascriptInterface
    public final int getSystemVolume() {
        int streamMaxVolume = this.audioManager.getStreamMaxVolume(3);
        int streamVolume = this.audioManager.getStreamVolume(3);
        if (streamMaxVolume > 0) {
            return (streamVolume * 100) / streamMaxVolume;
        }
        return 50;
    }

    @JavascriptInterface
    public final void setScreenBrightness(int value) {
        final int iCoerceIn = RangesKt.coerceIn(value, 10, 255);
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.setScreenBrightness$lambda$26(this.f$0, iCoerceIn);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setScreenBrightness$lambda$26(LocationBridge this$0, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            Settings.System.putInt(this$0.activity.getContentResolver(), "screen_brightness_mode", 0);
            Settings.System.putInt(this$0.activity.getContentResolver(), "screen_brightness", i);
            WindowManager.LayoutParams attributes = this$0.activity.getWindow().getAttributes();
            attributes.screenBrightness = i / 255.0f;
            this$0.activity.getWindow().setAttributes(attributes);
        } catch (Exception e) {
            Log.e("LocationBridge", "Brightness error: " + e.getMessage());
        }
    }

    @JavascriptInterface
    public final int getScreenBrightness() {
        try {
            return Settings.System.getInt(this.activity.getContentResolver(), "screen_brightness", 128);
        } catch (Exception unused) {
            return 128;
        }
    }

    @JavascriptInterface
    public final void saveCustomSetting(String key, String value) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(value, "value");
        try {
            this.activity.getSharedPreferences(PREFS_CUSTOM, 0).edit().putString(key, value).apply();
        } catch (Exception e) {
            Log.e("LocationBridge", "saveCustomSetting(" + key + ") error: " + e.getMessage());
        }
    }

    @JavascriptInterface
    public final String getCustomSetting(String key, String defaultValue) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(defaultValue, "defaultValue");
        try {
            String string = this.activity.getSharedPreferences(PREFS_CUSTOM, 0).getString(key, defaultValue);
            return string == null ? defaultValue : string;
        } catch (Exception e) {
            Log.e("LocationBridge", "getCustomSetting(" + key + ") error: " + e.getMessage());
            return defaultValue;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void exitApp$lambda$27(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.activity.finishAffinity();
    }

    @JavascriptInterface
    public final void exitApp() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.exitApp$lambda$27(this.f$0);
            }
        });
    }

    @JavascriptInterface
    public final void showNativeSettings() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.showNativeSettings$lambda$28(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showNativeSettings$lambda$28(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Activity activity = this$0.activity;
        MainActivity mainActivity = activity instanceof MainActivity ? (MainActivity) activity : null;
        if (mainActivity != null) {
            mainActivity.showNativeSettings();
        }
    }

    @JavascriptInterface
    public final void showScreen(final String displayId) {
        Intrinsics.checkNotNullParameter(displayId, "displayId");
        this.webView.post(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.showScreen$lambda$29(this.f$0, displayId);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showScreen$lambda$29(LocationBridge this$0, String displayId) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(displayId, "$displayId");
        this$0.webView.evaluateJavascript(StringsKt.trimIndent("\n                (function() {\n                    var all = document.querySelectorAll('.weather-display');\n                    for (var i = 0; i < all.length; i++) all[i].style.display = 'none';\n                    var target = document.getElementById('" + displayId + "');\n                    if (target) { target.style.display = ''; return 'ok'; }\n                    return 'not found';\n                })()\n            "), null);
    }

    @JavascriptInterface
    public final void showClockSettings() {
        this.webView.post(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.showClockSettings$lambda$30(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showClockSettings$lambda$30(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window.openClockModal)window.openClockModal();", null);
    }

    @JavascriptInterface
    public final void setAlarm(final int hour, final int minute, final String label) {
        Intrinsics.checkNotNullParameter(label, "label");
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge.setAlarm$lambda$32(this.f$0, hour, minute, label);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setAlarm$lambda$32(LocationBridge this$0, int i, int i2, String label) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(label, "$label");
        Intent intent = new Intent("android.intent.action.SET_ALARM");
        intent.putExtra("android.intent.extra.alarm.HOUR", i);
        intent.putExtra("android.intent.extra.alarm.MINUTES", i2);
        intent.putExtra("android.intent.extra.alarm.MESSAGE", label);
        intent.putExtra("android.intent.extra.alarm.SKIP_UI", false);
        try {
            this$0.activity.startActivity(intent);
        } catch (Exception e) {
            Log.e("LocationBridge", "No alarm app: " + e.getMessage());
        }
    }

    @JavascriptInterface
    public final String getMusicApiCatalog() {
        String strFetchCatalogSync = this.musicApiService.fetchCatalogSync();
        return strFetchCatalogSync == null ? "[]" : strFetchCatalogSync;
    }

    @JavascriptInterface
    public final String getMusicApiStreamUrl(String songId) {
        Intrinsics.checkNotNullParameter(songId, "songId");
        return this.musicApiService.getCachedStreamUrl(songId) + '|' + this.musicApiService.getAuthHeader();
    }

    @JavascriptInterface
    public final void registerMusicApi() {
        this.musicApiService.register(new Function1<String, Unit>() { // from class: com.weatherstartv.LocationBridge.registerMusicApi.1
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(String str) {
                invoke2(str);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(String str) {
                if (str != null) {
                    Log.d("LocationBridge", "Music API registered, key obtained");
                } else {
                    Log.e("LocationBridge", "Music API registration failed");
                }
            }
        });
    }

    public final void initDefaultVolume() {
        SharedPreferences sharedPreferences = this.activity.getSharedPreferences(PREFS_CUSTOM, 0);
        if (!sharedPreferences.getBoolean("volume_initialized", false)) {
            setSystemVolume(50);
            sharedPreferences.edit().putBoolean("volume_initialized", true).putString("system_volume", "50").apply();
        } else {
            String string = sharedPreferences.getString("system_volume", "50");
            Integer intOrNull = StringsKt.toIntOrNull(string != null ? string : "50");
            setSystemVolume(intOrNull != null ? intOrNull.intValue() : 50);
        }
        String string2 = sharedPreferences.getString("tts_volume", "80");
        Integer intOrNull2 = StringsKt.toIntOrNull(string2 != null ? string2 : "80");
        this.ttsVolume = (intOrNull2 != null ? intOrNull2.intValue() : 80) / 100.0f;
    }
}
