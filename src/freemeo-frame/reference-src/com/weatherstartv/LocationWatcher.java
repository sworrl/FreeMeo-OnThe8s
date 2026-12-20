package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.sworrl.beaconfix.lite.Heard;
import org.sworrl.beaconfix.lite.LiteFix;
import org.sworrl.beaconfix.lite.LiteLocator;
import org.sworrl.beaconfix.lite.Mac;
import org.sworrl.beaconfix.lite.android.BeaconFixLite;

/* JADX INFO: compiled from: LocationWatcher.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u009e\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u000b\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0018\u0002\n\u0002\b\u0005*\u000238\u0018\u0000 _2\u00020\u0001:\u0002_`B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0018\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020\u001f2\u0006\u0010>\u001a\u00020\u001bH\u0002J\"\u0010?\u001a\u00020<2\u0006\u0010>\u001a\u00020\u001b2\b\b\u0002\u0010@\u001a\u00020\n2\b\b\u0002\u0010A\u001a\u00020\nJ\b\u0010B\u001a\u00020\u001bH\u0002J\b\u0010C\u001a\u00020\nH\u0002J\b\u0010D\u001a\u00020\nH\u0002J\u0012\u0010E\u001a\u0004\u0018\u00010\u001b2\u0006\u0010F\u001a\u00020\u001bH\u0002J\u000e\u0010G\u001a\u00020H2\u0006\u0010I\u001a\u00020JJ\u0012\u0010K\u001a\u0004\u0018\u00010\u001f2\u0006\u0010L\u001a\u00020\nH\u0002J\u0006\u0010M\u001a\u00020JJ\u0014\u0010N\u001a\u0004\u0018\u00010\u001f2\b\b\u0002\u0010A\u001a\u00020\nH\u0002J\b\u0010O\u001a\u00020<H\u0002J\u0006\u0010P\u001a\u00020\u0019J\u0010\u0010Q\u001a\u00020\u001b2\u0006\u0010R\u001a\u00020\u001bH\u0002J\u0010\u0010S\u001a\u00020<2\u0006\u0010=\u001a\u00020\u001fH\u0002J\u0006\u0010T\u001a\u00020<J\u0006\u0010U\u001a\u00020<J\u001e\u0010V\u001a\u00020\n2\u0006\u0010W\u001a\u00020/2\u0006\u0010X\u001a\u00020/2\u0006\u0010Y\u001a\u00020/J\u0016\u0010Z\u001a\b\u0012\u0004\u0012\u00020\u001b0(2\u0006\u0010[\u001a\u00020\\H\u0002J\f\u0010]\u001a\b\u0012\u0004\u0012\u00020\u001b0(J\u0010\u0010^\u001a\u00020\n2\u0006\u0010=\u001a\u00020\u001fH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\r\u001a\n \u000f*\u0004\u0018\u00010\u000e0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0010\u001a\u00020\n8F¢\u0006\u0006\u001a\u0004\b\u0011\u0010\u0012R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0015\u001a\u00020\n8F¢\u0006\u0006\u001a\u0004\b\u0016\u0010\u0012R\u0011\u0010\u0017\u001a\u00020\n8F¢\u0006\u0006\u001a\u0004\b\u0017\u0010\u0012R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010\u001c\u001a\u00020\u001b2\u0006\u0010\u001a\u001a\u00020\u001b@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\"\u0010 \u001a\u0004\u0018\u00010\u001f2\b\u0010\u001a\u001a\u0004\u0018\u00010\u001f@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\"\u0010$\u001a\u0004\u0018\u00010#2\b\u0010\u001a\u001a\u0004\u0018\u00010#@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b%\u0010&R\u0014\u0010'\u001a\b\u0012\u0004\u0012\u00020)0(X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010*\u001a\u00020+¢\u0006\b\n\u0000\u001a\u0004\b,\u0010-R\u0011\u0010.\u001a\u00020/8F¢\u0006\u0006\u001a\u0004\b0\u00101R\u0010\u00102\u001a\u000203X\u0082\u0004¢\u0006\u0004\n\u0002\u00104R\u000e\u00105\u001a\u000206X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u00107\u001a\u000208X\u0082\u0004¢\u0006\u0004\n\u0002\u00109R\u0016\u0010:\u001a\n \u000f*\u0004\u0018\u00010\u000e0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006a"}, d2 = {"Lcom/weatherstartv/LocationWatcher;", "", "activity", "Lcom/weatherstartv/MainActivity;", "(Lcom/weatherstartv/MainActivity;)V", "beaconFix", "Lcom/weatherstartv/BeaconFixClient;", "getBeaconFix", "()Lcom/weatherstartv/BeaconFixClient;", "checking", "", "connectivity", "Landroid/net/ConnectivityManager;", "customPrefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "frameTravels", "getFrameTravels", "()Z", "handler", "Landroid/os/Handler;", "ipGeoEnabled", "getIpGeoEnabled", "isAuto", "lastCheckMs", "", "<set-?>", "", "lastError", "getLastError", "()Ljava/lang/String;", "Lcom/weatherstartv/LocationWatcher$Fix;", "lastFix", "getLastFix", "()Lcom/weatherstartv/LocationWatcher$Fix;", "Lorg/sworrl/beaconfix/lite/LiteFix;", "lastLiteFix", "getLastLiteFix", "()Lorg/sworrl/beaconfix/lite/LiteFix;", "lastScan", "", "Lorg/sworrl/beaconfix/lite/Heard;", "lite", "Lorg/sworrl/beaconfix/lite/android/BeaconFixLite;", "getLite", "()Lorg/sworrl/beaconfix/lite/android/BeaconFixLite;", "moveThresholdKm", "", "getMoveThresholdKm", "()D", "networkCallback", "com/weatherstartv/LocationWatcher$networkCallback$1", "Lcom/weatherstartv/LocationWatcher$networkCallback$1;", "networkCheck", "Ljava/lang/Runnable;", "periodic", "com/weatherstartv/LocationWatcher$periodic$1", "Lcom/weatherstartv/LocationWatcher$periodic$1;", "prefs", "apply", "", "fix", "reason", "check", "force", "offlineOnly", "currentPublicIp", "ensureLocationPermission", "hasNetwork", "httpGet", "urlStr", "importPlacements", "", "json", "Lorg/json/JSONObject;", "liteFix", "allowNetwork", "liteStats", "lookup", "migrateBeaconLog", "nextPeriodMs", "redact", ImagesContract.URL, "rememberFixIp", "start", "stop", "teach", LocationBridge.KEY_LAT, LocationBridge.KEY_LON, "accM", "travellingNow", "wm", "Landroid/net/wifi/WifiManager;", "travellingSsids", "usableWifiFix", "Companion", "Fix", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LocationWatcher {
    public static final double DEFAULT_MOVE_KM = 20.0d;
    public static final double IP_MOVE_KM = 150.0d;
    public static final String KEY_FRAME_TRAVELS = "frame_travels";
    public static final String KEY_IPGEO = "ipgeo";
    public static final String KEY_LAST_CHECK = "loc_last_check";
    public static final String KEY_LAST_IP = "loc_last_ip";
    public static final String KEY_LAST_MOVE = "loc_last_move";
    public static final String KEY_LAST_SOURCE = "loc_last_source";
    public static final String KEY_LOC_IP = "loc_fix_ip";
    public static final String KEY_LOC_MODE = "loc_mode";
    public static final String KEY_LOC_SOURCE = "loc_source";
    public static final String KEY_MOVE_KM = "location_move_km";
    public static final String KEY_TRAVELLING_SSIDS = "travelling_ssids";
    private static final double MAX_WIFI_ACCURACY_M = 5000.0d;
    private static final long MIN_INTERVAL_MS = 60000;
    private static final long NETWORK_DEBOUNCE_MS = 12000;
    private static final long PERIODIC_MS = 3600000;
    public static final String SRC_API = "api";
    public static final String SRC_MANUAL = "manual";
    public static final String SRC_WIFI = "wifi";
    private static final long STARTUP_DELAY_MS = 6000;
    private static final String TAG = "LocationWatcher";
    private final MainActivity activity;
    private final BeaconFixClient beaconFix;
    private volatile boolean checking;
    private final ConnectivityManager connectivity;
    private final SharedPreferences customPrefs;
    private final Handler handler;
    private volatile long lastCheckMs;
    private volatile String lastError;
    private volatile Fix lastFix;
    private volatile LiteFix lastLiteFix;
    private volatile List<Heard> lastScan;
    private final BeaconFixLite lite;
    private final LocationWatcher$networkCallback$1 networkCallback;
    private final Runnable networkCheck;
    private final LocationWatcher$periodic$1 periodic;
    private final SharedPreferences prefs;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String SRC_IP = "ip";
    public static final String SRC_JS = "js";
    private static final Set<String> IP_MAY_OVERRIDE = SetsKt.setOf((Object[]) new String[]{"", SRC_IP, SRC_JS});

    public final BeaconFixClient getBeaconFix() {
        return this.beaconFix;
    }

    public final String getLastError() {
        return this.lastError;
    }

    public final Fix getLastFix() {
        return this.lastFix;
    }

    public final LiteFix getLastLiteFix() {
        return this.lastLiteFix;
    }

    public final BeaconFixLite getLite() {
        return this.lite;
    }

    /* JADX WARN: Type inference failed for: r15v5, types: [com.weatherstartv.LocationWatcher$periodic$1] */
    /* JADX WARN: Type inference failed for: r15v7, types: [com.weatherstartv.LocationWatcher$networkCallback$1] */
    public LocationWatcher(MainActivity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        this.activity = activity;
        this.handler = new Handler(Looper.getMainLooper());
        this.prefs = activity.getSharedPreferences(LocationBridge.PREFS, 0);
        this.customPrefs = activity.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        Object systemService = activity.getSystemService("connectivity");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.ConnectivityManager");
        this.connectivity = (ConnectivityManager) systemService;
        Context applicationContext = activity.getApplicationContext();
        Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
        this.beaconFix = new BeaconFixClient(applicationContext);
        Context applicationContext2 = activity.getApplicationContext();
        Intrinsics.checkNotNullExpressionValue(applicationContext2, "getApplicationContext(...)");
        this.lite = new BeaconFixLite(applicationContext2, new File(activity.getApplicationContext().getFilesDir(), "beaconfix-lite"), null, null, travellingSsids(), 0L, getFrameTravels(), 44, null);
        this.lastScan = CollectionsKt.emptyList();
        migrateBeaconLog();
        this.lastError = "";
        this.periodic = new Runnable() { // from class: com.weatherstartv.LocationWatcher$periodic$1
            @Override // java.lang.Runnable
            public void run() {
                LocationWatcher.check$default(this.this$0, "periodic", false, false, 6, null);
                this.this$0.handler.postDelayed(this, this.this$0.nextPeriodMs());
            }
        };
        this.networkCheck = new Runnable() { // from class: com.weatherstartv.LocationWatcher$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                LocationWatcher.networkCheck$lambda$2(this.f$0);
            }
        };
        this.networkCallback = new ConnectivityManager.NetworkCallback() { // from class: com.weatherstartv.LocationWatcher$networkCallback$1
            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onAvailable(Network network) {
                Intrinsics.checkNotNullParameter(network, "network");
                Log.d("LocationWatcher", "Network available — scheduling location check");
                this.this$0.handler.removeCallbacks(this.this$0.networkCheck);
                this.this$0.handler.postDelayed(this.this$0.networkCheck, 12000L);
            }
        };
    }

    /* JADX INFO: compiled from: LocationWatcher.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\"\n\u0002\u0010\u000e\n\u0002\b\u000e\n\u0002\u0010\t\n\u0002\b\u0012\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010 \u001a\u00020\u00072\u0006\u0010!\u001a\u00020\u00072\u0006\u0010\"\u001a\u00020\u0007H\u0002J&\u0010#\u001a\u00020\u00042\u0006\u0010$\u001a\u00020\u00042\u0006\u0010%\u001a\u00020\u00042\u0006\u0010&\u001a\u00020\u00042\u0006\u0010'\u001a\u00020\u0004J&\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020\u00072\u0006\u0010+\u001a\u00020\u00072\u0006\u0010,\u001a\u00020\u00072\u0006\u0010-\u001a\u00020\u0004J\u0016\u0010.\u001a\u00020)2\u0006\u0010/\u001a\u00020\u00042\u0006\u00100\u001a\u00020\u0004J\u0010\u00101\u001a\u0004\u0018\u0001022\u0006\u00103\u001a\u00020\u0007J\u0010\u00104\u001a\u0004\u0018\u0001022\u0006\u00103\u001a\u00020\u0007J\u000e\u00105\u001a\u00020\u00072\u0006\u00106\u001a\u00020\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0016X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0016X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0016X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000¨\u00067"}, d2 = {"Lcom/weatherstartv/LocationWatcher$Companion;", "", "()V", "DEFAULT_MOVE_KM", "", "IP_MAY_OVERRIDE", "", "", "IP_MOVE_KM", "KEY_FRAME_TRAVELS", "KEY_IPGEO", "KEY_LAST_CHECK", "KEY_LAST_IP", "KEY_LAST_MOVE", "KEY_LAST_SOURCE", "KEY_LOC_IP", "KEY_LOC_MODE", "KEY_LOC_SOURCE", "KEY_MOVE_KM", "KEY_TRAVELLING_SSIDS", "MAX_WIFI_ACCURACY_M", "MIN_INTERVAL_MS", "", "NETWORK_DEBOUNCE_MS", "PERIODIC_MS", "SRC_API", "SRC_IP", "SRC_JS", "SRC_MANUAL", "SRC_WIFI", "STARTUP_DELAY_MS", "TAG", "cityLabel", "city", "region", "distanceKm", "lat1", "lon1", "lat2", "lon2", "ipFixMayReplace", "", "savedSource", "savedIp", "fixIp", "km", "isValid", LocationBridge.KEY_LAT, LocationBridge.KEY_LON, "parseIpApi", "Lcom/weatherstartv/LocationWatcher$Fix;", "body", "parseIpInfo", "radioFamily", "bssid", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean ipFixMayReplace(String savedSource, String savedIp, String fixIp, double km) {
            Intrinsics.checkNotNullParameter(savedSource, "savedSource");
            Intrinsics.checkNotNullParameter(savedIp, "savedIp");
            Intrinsics.checkNotNullParameter(fixIp, "fixIp");
            if (LocationWatcher.IP_MAY_OVERRIDE.contains(savedSource)) {
                return true;
            }
            return (StringsKt.isBlank(fixIp) ^ true) && !Intrinsics.areEqual(fixIp, savedIp) && km >= 150.0d;
        }

        public final double distanceKm(double lat1, double lon1, double lat2, double lon2) {
            double radians = Math.toRadians(lat2 - lat1);
            double radians2 = Math.toRadians(lon2 - lon1);
            double d = 2;
            double d2 = radians / d;
            double d3 = radians2 / d;
            return d * 6371.0d * Math.asin(Math.sqrt((Math.sin(d2) * Math.sin(d2)) + (Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(d3) * Math.sin(d3))));
        }

        public final Fix parseIpInfo(String body) {
            Double doubleOrNull;
            Intrinsics.checkNotNullParameter(body, "body");
            JSONObject jSONObject = new JSONObject(body);
            String strOptString = jSONObject.optString("loc", "");
            Intrinsics.checkNotNull(strOptString);
            List listSplit$default = StringsKt.split$default((CharSequence) strOptString, new String[]{","}, false, 0, 6, (Object) null);
            if (listSplit$default.size() == 2 && (doubleOrNull = StringsKt.toDoubleOrNull((String) listSplit$default.get(0))) != null) {
                double dDoubleValue = doubleOrNull.doubleValue();
                Double doubleOrNull2 = StringsKt.toDoubleOrNull((String) listSplit$default.get(1));
                if (doubleOrNull2 == null) {
                    return null;
                }
                double dDoubleValue2 = doubleOrNull2.doubleValue();
                String strOptString2 = jSONObject.optString(LocationWatcher.SRC_IP, "");
                Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                String str = LocationWatcher.SRC_IP;
                String strOptString3 = jSONObject.optString("city");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                String strOptString4 = jSONObject.optString("region");
                Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                return new Fix(dDoubleValue, dDoubleValue2, strOptString2, str, cityLabel(strOptString3, strOptString4), 0.0d, "ipinfo", 0, 160, null);
            }
            return null;
        }

        public final Fix parseIpApi(String body) {
            Intrinsics.checkNotNullParameter(body, "body");
            JSONObject jSONObject = new JSONObject(body);
            if (!jSONObject.has("latitude") || !jSONObject.has("longitude")) {
                return null;
            }
            double dOptDouble = jSONObject.optDouble("latitude", Double.NaN);
            double dOptDouble2 = jSONObject.optDouble("longitude", Double.NaN);
            if (Double.isNaN(dOptDouble) || Double.isNaN(dOptDouble2)) {
                return null;
            }
            String strOptString = jSONObject.optString(LocationWatcher.SRC_IP, "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String str = LocationWatcher.SRC_IP;
            String strOptString2 = jSONObject.optString("city");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            String strOptString3 = jSONObject.optString("region_code");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            return new Fix(dOptDouble, dOptDouble2, strOptString, str, cityLabel(strOptString2, strOptString3), 0.0d, "ipapi", 0, 160, null);
        }

        public final String radioFamily(String bssid) {
            Intrinsics.checkNotNullParameter(bssid, "bssid");
            String lowerCase = bssid.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            List listSplit$default = StringsKt.split$default((CharSequence) lowerCase, new String[]{":"}, false, 0, 6, (Object) null);
            if (listSplit$default.size() != 6) {
                String lowerCase2 = bssid.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                return lowerCase2;
            }
            return StringsKt.take((String) listSplit$default.get(0), 1) + ((String) listSplit$default.get(1)) + ((String) listSplit$default.get(2)) + StringsKt.drop((String) listSplit$default.get(3), 1) + ((String) listSplit$default.get(4)) + ((String) listSplit$default.get(5));
        }

        private final String cityLabel(String city, String region) {
            List listListOf = CollectionsKt.listOf((Object[]) new String[]{city, region});
            ArrayList arrayList = new ArrayList();
            for (Object obj : listListOf) {
                if (!StringsKt.isBlank((String) obj)) {
                    arrayList.add(obj);
                }
            }
            return CollectionsKt.joinToString$default(arrayList, ", ", null, null, 0, null, null, 62, null);
        }

        public final boolean isValid(double lat, double lon) {
            return !Double.isNaN(lat) && !Double.isNaN(lon) && -90.0d <= lat && lat <= 90.0d && -180.0d <= lon && lon <= 180.0d && !(lat == 0.0d && lon == 0.0d);
        }
    }

    /* JADX INFO: compiled from: LocationWatcher.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0016\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BK\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\b\b\u0002\u0010\t\u001a\u00020\u0003\u0012\b\b\u0002\u0010\n\u001a\u00020\u0006\u0012\b\b\u0002\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0006HÆ\u0003J\t\u0010 \u001a\u00020\fHÆ\u0003JY\u0010!\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\b\b\u0002\u0010\t\u001a\u00020\u00032\b\b\u0002\u0010\n\u001a\u00020\u00062\b\b\u0002\u0010\u000b\u001a\u00020\fHÆ\u0001J\u0013\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010%\u001a\u00020\fHÖ\u0001J\t\u0010&\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0013R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u000fR\u0011\u0010\n\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0013R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0013¨\u0006'"}, d2 = {"Lcom/weatherstartv/LocationWatcher$Fix;", "", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, LocationWatcher.SRC_IP, "", "source", "label", "accuracyM", "provider", "apUsed", "", "(DDLjava/lang/String;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;I)V", "getAccuracyM", "()D", "getApUsed", "()I", "getIp", "()Ljava/lang/String;", "getLabel", "getLat", "getLon", "getProvider", "getSource", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Fix {
        private final double accuracyM;
        private final int apUsed;
        private final String ip;
        private final String label;
        private final double lat;
        private final double lon;
        private final String provider;
        private final String source;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final double getLat() {
            return this.lat;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final double getLon() {
            return this.lon;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getIp() {
            return this.ip;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getSource() {
            return this.source;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final String getLabel() {
            return this.label;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final double getAccuracyM() {
            return this.accuracyM;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final String getProvider() {
            return this.provider;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final int getApUsed() {
            return this.apUsed;
        }

        public final Fix copy(double lat, double lon, String ip, String source, String label, double accuracyM, String provider, int apUsed) {
            Intrinsics.checkNotNullParameter(ip, "ip");
            Intrinsics.checkNotNullParameter(source, "source");
            Intrinsics.checkNotNullParameter(label, "label");
            Intrinsics.checkNotNullParameter(provider, "provider");
            return new Fix(lat, lon, ip, source, label, accuracyM, provider, apUsed);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Fix)) {
                return false;
            }
            Fix fix = (Fix) other;
            return Double.compare(this.lat, fix.lat) == 0 && Double.compare(this.lon, fix.lon) == 0 && Intrinsics.areEqual(this.ip, fix.ip) && Intrinsics.areEqual(this.source, fix.source) && Intrinsics.areEqual(this.label, fix.label) && Double.compare(this.accuracyM, fix.accuracyM) == 0 && Intrinsics.areEqual(this.provider, fix.provider) && this.apUsed == fix.apUsed;
        }

        public final double getAccuracyM() {
            return this.accuracyM;
        }

        public final int getApUsed() {
            return this.apUsed;
        }

        public final String getIp() {
            return this.ip;
        }

        public final String getLabel() {
            return this.label;
        }

        public final double getLat() {
            return this.lat;
        }

        public final double getLon() {
            return this.lon;
        }

        public final String getProvider() {
            return this.provider;
        }

        public final String getSource() {
            return this.source;
        }

        public int hashCode() {
            return (((((((((((((AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lat) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lon)) * 31) + this.ip.hashCode()) * 31) + this.source.hashCode()) * 31) + this.label.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.accuracyM)) * 31) + this.provider.hashCode()) * 31) + this.apUsed;
        }

        public String toString() {
            return "Fix(lat=" + this.lat + ", lon=" + this.lon + ", ip=" + this.ip + ", source=" + this.source + ", label=" + this.label + ", accuracyM=" + this.accuracyM + ", provider=" + this.provider + ", apUsed=" + this.apUsed + ')';
        }

        public Fix(double d, double d2, String ip, String source, String label, double d3, String provider, int i) {
            Intrinsics.checkNotNullParameter(ip, "ip");
            Intrinsics.checkNotNullParameter(source, "source");
            Intrinsics.checkNotNullParameter(label, "label");
            Intrinsics.checkNotNullParameter(provider, "provider");
            this.lat = d;
            this.lon = d2;
            this.ip = ip;
            this.source = source;
            this.label = label;
            this.accuracyM = d3;
            this.provider = provider;
            this.apUsed = i;
        }

        public /* synthetic */ Fix(double d, double d2, String str, String str2, String str3, double d3, String str4, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(d, d2, str, str2, str3, (i2 & 32) != 0 ? Double.NaN : d3, (i2 & 64) != 0 ? str2 : str4, (i2 & 128) != 0 ? 0 : i);
        }
    }

    public final boolean getFrameTravels() {
        String string = this.customPrefs.getString(KEY_FRAME_TRAVELS, "1");
        return !Intrinsics.areEqual(string != null ? string : "1", "0");
    }

    public final List<String> travellingSsids() {
        String string = this.customPrefs.getString(KEY_TRAVELLING_SSIDS, "");
        List listSplit$default = StringsKt.split$default((CharSequence) (string != null ? string : ""), new char[]{','}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
        Iterator it = listSplit$default.iterator();
        while (it.hasNext()) {
            arrayList.add(StringsKt.trim((CharSequence) it.next()).toString());
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            if (((String) obj).length() > 0) {
                arrayList2.add(obj);
            }
        }
        return arrayList2;
    }

    public final long nextPeriodMs() {
        return RangesKt.coerceIn(this.lite.getNextCheckMs(), MIN_INTERVAL_MS, PERIODIC_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void networkCheck$lambda$2(LocationWatcher this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        check$default(this$0, "network", false, false, 6, null);
    }

    public final double getMoveThresholdKm() {
        Double doubleOrNull;
        String string = this.customPrefs.getString(KEY_MOVE_KM, null);
        if (string != null && (doubleOrNull = StringsKt.toDoubleOrNull(string)) != null) {
            Double d = doubleOrNull.doubleValue() > 0.0d ? doubleOrNull : null;
            if (d != null) {
                return d.doubleValue();
            }
        }
        return 20.0d;
    }

    public final boolean isAuto() {
        SharedPreferences sharedPreferences = this.prefs;
        String str = DebugKt.DEBUG_PROPERTY_VALUE_AUTO;
        String string = sharedPreferences.getString(KEY_LOC_MODE, DebugKt.DEBUG_PROPERTY_VALUE_AUTO);
        if (string != null) {
            str = string;
        }
        return !Intrinsics.areEqual(str, SRC_MANUAL);
    }

    public final boolean getIpGeoEnabled() {
        String string = this.prefs.getString(KEY_IPGEO, "1");
        return !Intrinsics.areEqual(string != null ? string : "1", "0");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$4(LocationWatcher this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        check$default(this$0, "startup", false, false, 6, null);
    }

    public final void start() {
        this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.LocationWatcher$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                LocationWatcher.start$lambda$4(this.f$0);
            }
        }, STARTUP_DELAY_MS);
        this.handler.postDelayed(this.periodic, PERIODIC_MS);
        try {
            this.connectivity.registerNetworkCallback(new NetworkRequest.Builder().addCapability(12).build(), this.networkCallback);
        } catch (Exception e) {
            Log.w(TAG, "Network callback registration failed: " + e.getMessage());
        }
    }

    public final void stop() {
        this.handler.removeCallbacksAndMessages(null);
        try {
            Result.Companion companion = Result.INSTANCE;
            LocationWatcher locationWatcher = this;
            this.connectivity.unregisterNetworkCallback(this.networkCallback);
            Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
    }

    public static /* synthetic */ void check$default(LocationWatcher locationWatcher, String str, boolean z, boolean z2, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        if ((i & 4) != 0) {
            z2 = false;
        }
        locationWatcher.check(str, z, z2);
    }

    public final void check(final String reason, boolean force, final boolean offlineOnly) {
        Intrinsics.checkNotNullParameter(reason, "reason");
        if (!force) {
            if (!isAuto()) {
                Log.d(TAG, "Skip (" + reason + "): manual location mode");
                return;
            }
            if (!getIpGeoEnabled()) {
                Log.d(TAG, "Skip (" + reason + "): IP geo disabled");
                return;
            }
            if (System.currentTimeMillis() - this.lastCheckMs < MIN_INTERVAL_MS) {
                Log.d(TAG, "Skip (" + reason + "): checked " + ((System.currentTimeMillis() - this.lastCheckMs) / ((long) 1000)) + "s ago");
                return;
            }
        }
        if (this.checking) {
            Log.d(TAG, "Skip (" + reason + "): check already running");
            return;
        }
        this.checking = true;
        this.lastCheckMs = System.currentTimeMillis();
        new Thread(new Runnable() { // from class: com.weatherstartv.LocationWatcher$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                LocationWatcher.check$lambda$7(this.f$0, offlineOnly, reason);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void check$lambda$7(LocationWatcher this$0, boolean z, String reason) {
        boolean z2;
        String str = "";
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(reason, "$reason");
        try {
            try {
                Fix fixLookup = this$0.lookup(z);
                if (fixLookup == null) {
                    Log.w(TAG, "Check (" + reason + "): no IP geo result — " + this$0.lastError);
                    this$0.checking = false;
                    return;
                }
                this$0.lastFix = fixLookup;
                this$0.prefs.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).putString(KEY_LAST_SOURCE, fixLookup.getProvider()).putString(KEY_LAST_IP, fixLookup.getIp()).apply();
                double d = this$0.prefs.getFloat(LocationBridge.KEY_LAT, Float.NaN);
                double d2 = this$0.prefs.getFloat(LocationBridge.KEY_LON, Float.NaN);
                String string = this$0.prefs.getString(KEY_LOC_SOURCE, "");
                if (string == null) {
                    string = "";
                }
                String string2 = this$0.prefs.getString(KEY_LOC_IP, "");
                if (string2 != null) {
                    str = string2;
                }
                Companion companion = INSTANCE;
                if (!companion.isValid(d, d2)) {
                    Log.i(TAG, "Check (" + reason + "): no saved location — adopting " + fixLookup.getLabel() + " via " + fixLookup.getProvider());
                    this$0.apply(fixLookup, reason);
                    this$0.checking = false;
                    return;
                }
                double dDistanceKm = companion.distanceKm(d, d2, fixLookup.getLat(), fixLookup.getLon());
                String str2 = string;
                double dMax = Math.max(this$0.getMoveThresholdKm(), (Double.isNaN(fixLookup.getAccuracyM()) ? 0.0d : fixLookup.getAccuracyM() / 1000.0d) * ((double) 3));
                if (dDistanceKm < dMax) {
                    String str3 = String.format("Check (" + reason + "): still here (%.1f km from saved, %s via %s)", Arrays.copyOf(new Object[]{Double.valueOf(dDistanceKm), fixLookup.getLabel(), fixLookup.getProvider()}, 3));
                    Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                    Log.d(TAG, str3);
                    this$0.rememberFixIp(fixLookup);
                    this$0.checking = false;
                    return;
                }
                if (Intrinsics.areEqual(fixLookup.getSource(), SRC_IP) && !companion.ipFixMayReplace(str2, str, fixLookup.getIp(), dDistanceKm)) {
                    String str4 = String.format("Check (" + reason + "): IP geo says %s (%.0f km away) but saved '%s' fix was confirmed on this IP — ignoring PoP-level IP location", Arrays.copyOf(new Object[]{fixLookup.getLabel(), Double.valueOf(dDistanceKm), str2}, 3));
                    Intrinsics.checkNotNullExpressionValue(str4, "format(...)");
                    Log.i(TAG, str4);
                    this$0.checking = false;
                    return;
                }
                if (Intrinsics.areEqual(fixLookup.getSource(), SRC_IP)) {
                    String str5 = "Check (" + reason + "): public IP changed (%s → %s) and Wi-Fi positioning failed — adopting approximate IP location %s";
                    Object[] objArr = new Object[3];
                    String str6 = str;
                    if (StringsKt.isBlank(str6)) {
                        str6 = "?";
                    }
                    objArr[0] = str6;
                    objArr[1] = fixLookup.getIp();
                    objArr[2] = fixLookup.getLabel();
                    String str7 = String.format(str5, Arrays.copyOf(objArr, 3));
                    Intrinsics.checkNotNullExpressionValue(str7, "format(...)");
                    Log.i(TAG, str7);
                }
                String str8 = String.format("Check (" + reason + "): moved %.1f km (>= %.0f) → %s via %s", Arrays.copyOf(new Object[]{Double.valueOf(dDistanceKm), Double.valueOf(dMax), fixLookup.getLabel(), fixLookup.getProvider()}, 4));
                Intrinsics.checkNotNullExpressionValue(str8, "format(...)");
                Log.i(TAG, str8);
                this$0.apply(fixLookup, reason);
                z2 = false;
                this$0.checking = z2;
            } catch (Exception e) {
                String message = e.getMessage();
                if (message == null) {
                    message = e.toString();
                }
                this$0.lastError = message;
                Log.w(TAG, "Check (" + reason + ") failed: " + this$0.lastError);
                z2 = false;
            }
        } catch (Throwable th) {
            this$0.checking = false;
            throw th;
        }
    }

    static /* synthetic */ Fix lookup$default(LocationWatcher locationWatcher, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        return locationWatcher.lookup(z);
    }

    private final Fix lookup(boolean offlineOnly) {
        Object objM408constructorimpl;
        Object objM408constructorimpl2;
        if (offlineOnly || !hasNetwork()) {
            Log.i(TAG, offlineOnly ? "Offline self-test — Lite cache only" : "No network — Lite cache only");
            Fix fixLiteFix = liteFix(false);
            if (fixLiteFix != null) {
                return fixLiteFix;
            }
            this.lastError = "offline: none of the " + this.lastScan.size() + " heard APs is placed in Lite's cache";
            return null;
        }
        if (!this.beaconFix.getConfigured()) {
            this.beaconFix.discoverIfDue();
        }
        Fix fixFetchFix = this.beaconFix.fetchFix();
        if (fixFetchFix != null) {
            Log.i(TAG, "BeaconFix fix via " + fixFetchFix.getProvider() + " (±" + ((int) fixFetchFix.getAccuracyM()) + " m)");
            teach(fixFetchFix.getLat(), fixFetchFix.getLon(), Double.isNaN(fixFetchFix.getAccuracyM()) ? 50.0d : fixFetchFix.getAccuracyM());
            return fixFetchFix;
        }
        Fix fixLiteFix2 = liteFix(true);
        if (fixLiteFix2 != null) {
            return fixLiteFix2;
        }
        String strHttpGet = httpGet("https://ipinfo.io/json");
        if (strHttpGet != null) {
            try {
                Result.Companion companion = Result.INSTANCE;
                LocationWatcher locationWatcher = this;
                objM408constructorimpl = Result.m408constructorimpl(INSTANCE.parseIpInfo(strHttpGet));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            if (Result.m414isFailureimpl(objM408constructorimpl)) {
                objM408constructorimpl = null;
            }
            Fix fix = (Fix) objM408constructorimpl;
            if (fix != null && INSTANCE.isValid(fix.getLat(), fix.getLon())) {
                return fix;
            }
        }
        String strHttpGet2 = httpGet("https://ipapi.co/json/");
        if (strHttpGet2 != null) {
            try {
                Result.Companion companion3 = Result.INSTANCE;
                LocationWatcher locationWatcher2 = this;
                objM408constructorimpl2 = Result.m408constructorimpl(INSTANCE.parseIpApi(strHttpGet2));
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                objM408constructorimpl2 = Result.m408constructorimpl(ResultKt.createFailure(th2));
            }
            if (Result.m414isFailureimpl(objM408constructorimpl2)) {
                objM408constructorimpl2 = null;
            }
            Fix fix2 = (Fix) objM408constructorimpl2;
            if (fix2 != null && INSTANCE.isValid(fix2.getLat(), fix2.getLon())) {
                return fix2;
            }
        }
        return null;
    }

    private final Fix liteFix(boolean allowNetwork) {
        Object objM408constructorimpl;
        ArrayList arrayList;
        Object systemService = this.activity.getApplicationContext().getSystemService(SRC_WIFI);
        WifiManager wifiManager = systemService instanceof WifiManager ? (WifiManager) systemService : null;
        if (wifiManager == null || !wifiManager.isWifiEnabled()) {
            return null;
        }
        if (!ensureLocationPermission()) {
            Log.w(TAG, "Wi-Fi: no location permission — scan results would be empty");
            return null;
        }
        List<Heard> listScan$default = BeaconFixLite.scan$default(this.lite, 0L, 1, null);
        this.lastScan = listScan$default;
        if (listScan$default.isEmpty()) {
            Log.d(TAG, "Wi-Fi: nothing heard");
            return null;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            LocationWatcher locationWatcher = this;
            WifiInfo connectionInfo = wifiManager.getConnectionInfo();
            objM408constructorimpl = Result.m408constructorimpl(connectionInfo != null ? connectionInfo.getBSSID() : null);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        String str = (String) objM408constructorimpl;
        String strRadioFamily = str != null ? INSTANCE.radioFamily(str) : null;
        if (strRadioFamily == null) {
            arrayList = listScan$default;
        } else {
            ArrayList arrayList2 = new ArrayList();
            for (Object obj : listScan$default) {
                if (!Intrinsics.areEqual(INSTANCE.radioFamily(((Heard) obj).getBssid()), strRadioFamily)) {
                    arrayList2.add(obj);
                }
            }
            arrayList = arrayList2;
        }
        LiteFix liteFixLocate$default = LiteLocator.locate$default(this.lite.getLocator(), arrayList, travellingNow(wifiManager), allowNetwork, 0L, 8, null);
        this.lite.getPacer().next(liteFixLocate$default);
        if (liteFixLocate$default == null) {
            Log.i(TAG, "Wi-Fi: Lite could not place us from " + arrayList.size() + " of " + listScan$default.size() + " APs (network=" + allowNetwork + "); next look in " + (this.lite.getNextCheckMs() / ((long) 60000)) + " min");
            return null;
        }
        this.lastLiteFix = liteFixLocate$default;
        Log.i(TAG, "Wi-Fi: Lite " + liteFixLocate$default.getSource() + " ±" + ((int) liteFixLocate$default.getAccM()) + " m (r95 " + ((int) liteFixLocate$default.getR95M()) + " m, " + liteFixLocate$default.getIntegrity() + ", " + liteFixLocate$default.getUsed() + '/' + liteFixLocate$default.getHeard() + " APs, " + liteFixLocate$default.getLookups() + " lookups); next look in " + (this.lite.getNextCheckMs() / ((long) 60000)) + " min");
        double lat = liteFixLocate$default.getLat();
        double lon = liteFixLocate$default.getLon();
        String str2 = String.format("%.3f, %.3f", Arrays.copyOf(new Object[]{Double.valueOf(liteFixLocate$default.getLat()), Double.valueOf(liteFixLocate$default.getLon())}, 2));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        double accM = liteFixLocate$default.getAccM();
        StringBuilder sb = new StringBuilder("lite/");
        sb.append(liteFixLocate$default.getSource());
        Fix fix = new Fix(lat, lon, "", SRC_WIFI, str2, accM, sb.toString(), liteFixLocate$default.getUsed());
        if (usableWifiFix(fix)) {
            return fix;
        }
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:32:0x006e  */
    private final List<String> travellingNow(WifiManager wm) {
        Object objM408constructorimpl;
        List listEmptyList;
        String strTrim;
        String string;
        if (getFrameTravels()) {
            String str = null;
            try {
                Result.Companion companion = Result.INSTANCE;
                LocationWatcher locationWatcher = this;
                WifiInfo connectionInfo = wm.getConnectionInfo();
                objM408constructorimpl = Result.m408constructorimpl(connectionInfo != null ? connectionInfo.getSSID() : null);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            if (Result.m414isFailureimpl(objM408constructorimpl)) {
                objM408constructorimpl = null;
            }
            String str2 = (String) objM408constructorimpl;
            if (str2 == null || (strTrim = StringsKt.trim(str2, Typography.quote)) == null || (string = StringsKt.trim((CharSequence) strTrim).toString()) == null) {
                listEmptyList = CollectionsKt.emptyList();
            } else {
                if ((true ^ StringsKt.isBlank(string)) && !Intrinsics.areEqual(string, "<unknown ssid>")) {
                    str = string;
                }
                if (str == null || (listEmptyList = CollectionsKt.listOf(str)) == null) {
                    listEmptyList = CollectionsKt.emptyList();
                }
            }
        } else {
            listEmptyList = CollectionsKt.emptyList();
        }
        return CollectionsKt.plus((Collection) travellingSsids(), (Iterable) listEmptyList);
    }

    private final boolean usableWifiFix(Fix fix) {
        if (!INSTANCE.isValid(fix.getLat(), fix.getLon())) {
            return false;
        }
        if (Double.isNaN(fix.getAccuracyM()) || fix.getAccuracyM() <= 5000.0d) {
            return true;
        }
        Log.d(TAG, "Wi-Fi: " + fix.getProvider() + " accuracy " + ((int) fix.getAccuracyM()) + " m too coarse — ignoring");
        return false;
    }

    public final boolean teach(double lat, double lon, double accM) {
        if (!INSTANCE.isValid(lat, lon) || accM <= 0.0d) {
            return false;
        }
        Object systemService = this.activity.getApplicationContext().getSystemService(SRC_WIFI);
        WifiManager wifiManager = systemService instanceof WifiManager ? (WifiManager) systemService : null;
        List<Heard> listEmptyList = this.lastScan;
        if (listEmptyList.isEmpty()) {
            if (wifiManager == null || !ensureLocationPermission()) {
                listEmptyList = CollectionsKt.emptyList();
            } else {
                listEmptyList = BeaconFixLite.scan$default(this.lite, 0L, 1, null);
                this.lastScan = listEmptyList;
            }
        }
        List<Heard> list = listEmptyList;
        if (list.isEmpty()) {
            return false;
        }
        this.lite.getLocator().teach(list, lat, lon, accM, (32 & 16) != 0 ? CollectionsKt.emptyList() : wifiManager != null ? travellingNow(wifiManager) : travellingSsids(), (32 & 32) != 0 ? System.currentTimeMillis() : 0L);
        String str = String.format("Lite taught %.5f, %.5f ±%d m from %d APs", Arrays.copyOf(new Object[]{Double.valueOf(lat), Double.valueOf(lon), Integer.valueOf((int) accM), Integer.valueOf(list.size())}, 4));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        Log.i(TAG, str);
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:25:0x00d2  */
    public final int importPlacements(JSONObject json) {
        String str;
        Intrinsics.checkNotNullParameter(json, "json");
        HashMap map = new HashMap();
        JSONObject jSONObjectOptJSONObject = json.optJSONObject("records");
        boolean z = false;
        String str2 = "keys(...)";
        double d = Double.NaN;
        if (jSONObjectOptJSONObject != null) {
            Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
            Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject(next);
                if (jSONObjectOptJSONObject2 != null) {
                    Intrinsics.checkNotNull(jSONObjectOptJSONObject2);
                    if (jSONObjectOptJSONObject2.optBoolean("wigle", z)) {
                        double dOptDouble = jSONObjectOptJSONObject2.optDouble("wLat", Double.NaN);
                        double dOptDouble2 = jSONObjectOptJSONObject2.optDouble("wLon", Double.NaN);
                        if (INSTANCE.isValid(dOptDouble, dOptDouble2)) {
                            Intrinsics.checkNotNull(next);
                            map.put(next, new Triple(Double.valueOf(dOptDouble), Double.valueOf(dOptDouble2), Double.valueOf(100.0d)));
                            z = false;
                        }
                    }
                }
            }
        }
        JSONObject jSONObjectOptJSONObject3 = json.optJSONObject("placements");
        String str3 = "acc";
        if (jSONObjectOptJSONObject3 != null) {
            Iterator<String> itKeys2 = jSONObjectOptJSONObject3.keys();
            Intrinsics.checkNotNullExpressionValue(itKeys2, "keys(...)");
            while (itKeys2.hasNext()) {
                String next2 = itKeys2.next();
                JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject3.optJSONArray(next2);
                if (jSONArrayOptJSONArray != null) {
                    Intrinsics.checkNotNull(jSONArrayOptJSONArray);
                    double dOptDouble3 = jSONArrayOptJSONArray.optDouble(0, d);
                    double dOptDouble4 = jSONArrayOptJSONArray.optDouble(1, d);
                    if (INSTANCE.isValid(dOptDouble3, dOptDouble4)) {
                        Intrinsics.checkNotNull(next2);
                        map.put(next2, new Triple(Double.valueOf(dOptDouble3), Double.valueOf(dOptDouble4), Double.valueOf(jSONArrayOptJSONArray.optDouble(2, 100.0d))));
                    }
                }
                JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject3.optJSONObject(next2);
                if (jSONObjectOptJSONObject4 != null) {
                    Intrinsics.checkNotNull(jSONObjectOptJSONObject4);
                    double dOptDouble5 = jSONObjectOptJSONObject4.optDouble(LocationBridge.KEY_LAT, Double.NaN);
                    double dOptDouble6 = jSONObjectOptJSONObject4.optDouble(LocationBridge.KEY_LON, Double.NaN);
                    if (INSTANCE.isValid(dOptDouble5, dOptDouble6)) {
                        Intrinsics.checkNotNull(next2);
                        str = str3;
                        map.put(next2, new Triple(Double.valueOf(dOptDouble5), Double.valueOf(dOptDouble6), Double.valueOf(jSONObjectOptJSONObject4.optDouble(str, 100.0d))));
                    } else {
                        str = str3;
                    }
                    str3 = str;
                } else {
                    str3 = str3;
                }
                d = Double.NaN;
            }
        }
        String str4 = str3;
        String str5 = str2;
        if (map.isEmpty()) {
            Iterator<String> itKeys3 = json.keys();
            Intrinsics.checkNotNullExpressionValue(itKeys3, str5);
            while (itKeys3.hasNext()) {
                String next3 = itKeys3.next();
                JSONObject jSONObjectOptJSONObject5 = json.optJSONObject(next3);
                if (jSONObjectOptJSONObject5 != null) {
                    double dOptDouble7 = jSONObjectOptJSONObject5.optDouble(LocationBridge.KEY_LAT, Double.NaN);
                    double dOptDouble8 = jSONObjectOptJSONObject5.optDouble(LocationBridge.KEY_LON, Double.NaN);
                    if (INSTANCE.isValid(dOptDouble7, dOptDouble8)) {
                        Mac mac = Mac.INSTANCE;
                        Intrinsics.checkNotNull(next3);
                        if (mac.key(next3) >= 0) {
                            map.put(next3, new Triple(Double.valueOf(dOptDouble7), Double.valueOf(dOptDouble8), Double.valueOf(jSONObjectOptJSONObject5.optDouble(str4, 100.0d))));
                        }
                    }
                }
            }
        }
        int iM2037import = this.lite.getLocator().m2037import(map);
        Log.i(TAG, "Lite imported " + iM2037import + " of " + map.size() + " placement(s)");
        return iM2037import;
    }

    public final JSONObject liteStats() throws JSONException {
        JSONObject jSONObjectPut = new JSONObject().put("engine", "beaconfix-lite 1.0.0").put("cachedAps", this.lite.getLocator().getCache().getSize()).put("placedAps", this.lite.getLocator().getCache().placedCount()).put("lastHeard", this.lastScan.size());
        LiteFix liteFix = this.lastLiteFix;
        JSONObject jSONObjectPut2 = jSONObjectPut.put("lastFix", liteFix != null ? new JSONObject(liteFix.toJson()) : JSONObject.NULL).put("nextLookMin", this.lite.getNextCheckMs() / ((long) 60000)).put("frameTravels", getFrameTravels()).put("travellingSsids", new JSONArray((Collection) travellingSsids()));
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut2, "put(...)");
        return jSONObjectPut2;
    }

    private final void migrateBeaconLog() {
        File file = new File(this.activity.getApplicationContext().getFilesDir(), "beacons.json");
        if (file.exists()) {
            try {
                JSONObject jSONObject = null;
                JSONObject jSONObjectOptJSONObject = new JSONObject(FilesKt.readText$default(file, null, 1, null)).optJSONObject("records");
                if (jSONObjectOptJSONObject == null) {
                    jSONObjectOptJSONObject = new JSONObject();
                }
                HashMap map = new HashMap();
                Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
                Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject(next);
                    JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optJSONObject("place") : jSONObject;
                    if (jSONObjectOptJSONObject3 != null) {
                        double dOptDouble = jSONObjectOptJSONObject3.optDouble(LocationBridge.KEY_LAT, Double.NaN);
                        double dOptDouble2 = jSONObjectOptJSONObject3.optDouble(LocationBridge.KEY_LON, Double.NaN);
                        if (INSTANCE.isValid(dOptDouble, dOptDouble2)) {
                            Intrinsics.checkNotNull(next);
                            map.put(next, new Triple(Double.valueOf(dOptDouble), Double.valueOf(dOptDouble2), Double.valueOf(RangesKt.coerceAtLeast(jSONObjectOptJSONObject3.optDouble("acc", 100.0d), 1.0d))));
                            itKeys = itKeys;
                            jSONObject = null;
                        }
                    }
                }
                Log.i(TAG, "Migrated " + this.lite.getLocator().m2037import(map) + " placed beacon(s) from beacons.json into Lite's cache");
                file.renameTo(new File(file.getParentFile(), "beacons.json.migrated"));
            } catch (Exception e) {
                Log.w(TAG, "beacons.json migration failed: " + e.getMessage());
            }
        }
    }

    private static final boolean ensureLocationPermission$granted(LocationWatcher locationWatcher) {
        return ContextCompat.checkSelfPermission(locationWatcher.activity, "android.permission.ACCESS_FINE_LOCATION") == 0 || ContextCompat.checkSelfPermission(locationWatcher.activity, "android.permission.ACCESS_COARSE_LOCATION") == 0;
    }

    private final boolean ensureLocationPermission() {
        if (ensureLocationPermission$granted(this)) {
            return true;
        }
        try {
            String packageName = this.activity.getPackageName();
            Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "pm grant " + packageName + " android.permission.ACCESS_FINE_LOCATION; pm grant " + packageName + " android.permission.ACCESS_COARSE_LOCATION"});
            processExec.waitFor();
            StringBuilder sb = new StringBuilder("Self-granted location permission via su (exit ");
            sb.append(processExec.exitValue());
            sb.append(')');
            Log.i(TAG, sb.toString());
        } catch (Exception e) {
            Log.w(TAG, "Self-grant failed: " + e.getMessage());
        }
        return ensureLocationPermission$granted(this);
    }

    private final boolean hasNetwork() {
        NetworkInfo activeNetworkInfo = this.connectivity.getActiveNetworkInfo();
        if (activeNetworkInfo == null) {
            return false;
        }
        return activeNetworkInfo.isConnected();
    }

    private final String redact(String url) {
        return new Regex("([?&]key=)[^&]+").replace(url, "$1…");
    }

    private final String httpGet(String urlStr) {
        try {
            URLConnection uRLConnectionOpenConnection = new URL(urlStr).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(8000);
            httpURLConnection.setReadTimeout(10000);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/9.5.2");
            httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
            int responseCode = httpURLConnection.getResponseCode();
            if (200 > responseCode || responseCode >= 300) {
                this.lastError = redact(urlStr) + " → HTTP " + responseCode;
                httpURLConnection.disconnect();
                return null;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
            try {
                String text = TextStreamsKt.readText(bufferedReader);
                CloseableKt.closeFinally(bufferedReader, null);
                httpURLConnection.disconnect();
                return text;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(bufferedReader, th);
                    throw th2;
                }
            }
        } catch (Exception e) {
            this.lastError = redact(urlStr) + " → " + e.getMessage();
            return null;
        }
    }

    private final void rememberFixIp(Fix fix) {
        String ip = fix.getIp();
        if (StringsKt.isBlank(ip)) {
            ip = currentPublicIp();
        }
        String str = ip;
        if (!StringsKt.isBlank(str)) {
            this.prefs.edit().putString(KEY_LOC_IP, str).apply();
        }
    }

    private final String currentPublicIp() {
        Object objM408constructorimpl;
        String strHttpGet = httpGet("https://ipinfo.io/json");
        if (strHttpGet == null) {
            return "";
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            LocationWatcher locationWatcher = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(strHttpGet).optString(SRC_IP, ""));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        String str = (String) objM408constructorimpl;
        return str == null ? "" : str;
    }

    private final void apply(final Fix fix, final String reason) {
        this.prefs.edit().putFloat(LocationBridge.KEY_LAT, (float) fix.getLat()).putFloat(LocationBridge.KEY_LON, (float) fix.getLon()).putString(KEY_LOC_SOURCE, fix.getSource()).putLong(KEY_LAST_MOVE, System.currentTimeMillis()).apply();
        rememberFixIp(fix);
        WeatherDataCache.INSTANCE.invalidateLocation();
        this.activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationWatcher$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                LocationWatcher.apply$lambda$35(this.f$0, fix, reason);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void apply$lambda$35(LocationWatcher this$0, Fix fix, String reason) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(fix, "$fix");
        Intrinsics.checkNotNullParameter(reason, "$reason");
        this$0.activity.onLocationChanged(fix, reason);
    }
}
