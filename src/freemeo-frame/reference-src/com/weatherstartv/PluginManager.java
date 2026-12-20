package com.weatherstartv;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import androidx.webkit.ProxyConfig;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.android.gms.location.DeviceOrientationRequest;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: PluginManager.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u001c\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 H2\u00020\u0001:\u0003HIJB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0019\u001a\u00020\t2\u0006\u0010\u001a\u001a\u00020\u0014J\u0018\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u001c\u001a\u00020\t2\u0006\u0010\u001d\u001a\u00020\tH\u0002J\b\u0010\u001e\u001a\u00020\u001fH\u0002J\u000e\u0010 \u001a\u00020!2\u0006\u0010\u001a\u001a\u00020\u0014J\u0018\u0010\"\u001a\u00020\t2\u0006\u0010#\u001a\u00020\t2\u0006\u0010$\u001a\u00020\tH\u0002J\u0010\u0010%\u001a\u0004\u0018\u00010\t2\u0006\u0010\u001a\u001a\u00020\u0014J\u0018\u0010&\u001a\u00020\u001f2\u0006\u0010\u001a\u001a\u00020\u00142\u0006\u0010'\u001a\u00020\tH\u0002J\u0018\u0010(\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u00060*0)J\f\u0010+\u001a\b\u0012\u0004\u0012\u00020\u00140)J\u000e\u0010,\u001a\u00020\t2\u0006\u0010#\u001a\u00020\tJ\u0014\u0010-\u001a\u0010\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\t\u0018\u00010*J\u0014\u0010.\u001a\u0010\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\t\u0018\u00010*J\u0010\u0010/\u001a\u0004\u0018\u00010\u00142\u0006\u00100\u001a\u00020\tJ\f\u00101\u001a\b\u0012\u0004\u0012\u00020\u00140)J\u001e\u00102\u001a\u00020\t2\u0006\u0010#\u001a\u00020\t2\u0006\u00103\u001a\u00020\t2\u0006\u00104\u001a\u00020\tJ\u0006\u00105\u001a\u00020\u001fJ\u000e\u00106\u001a\u00020\f2\u0006\u0010#\u001a\u00020\tJ\u0010\u00107\u001a\u00020\u001f2\u0006\u0010\u001a\u001a\u00020\u0014H\u0002J\u0012\u00108\u001a\u0004\u0018\u00010\u00142\u0006\u00109\u001a\u00020\u0006H\u0002J\u0006\u0010:\u001a\u00020\u001fJ\u0016\u0010;\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020\t2\u0006\u0010<\u001a\u00020\fJ\u001e\u0010=\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020\t2\u0006\u00103\u001a\u00020\t2\u0006\u0010>\u001a\u00020\tJ\u000e\u0010?\u001a\u00020\t2\u0006\u0010\u001a\u001a\u00020\u0014J\u0016\u0010@\u001a\u00020\u000e2\u0006\u0010\u001a\u001a\u00020\u00142\u0006\u0010'\u001a\u00020\tJ\b\u0010A\u001a\u00020\u001fH\u0002J\u0006\u0010B\u001a\u00020\u001fJ\u0010\u0010C\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u0014H\u0002J\"\u0010D\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0*0)2\u0006\u0010'\u001a\u00020\tH\u0002J\u0010\u0010E\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0014H\u0002J\u0010\u0010F\u001a\u00020G2\u0006\u0010\u001a\u001a\u00020\u0014H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u000e0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00140\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u00180\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006K"}, d2 = {"Lcom/weatherstartv/PluginManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "appPluginsDir", "Ljava/io/File;", "dataCache", "", "", "enrichedDataCache", "fetcherRunning", "", "lastFetch", "", "lastScan", "photoCounter", "", "plugins", "", "Lcom/weatherstartv/PluginManager$PluginInfo;", "thumbCache", "weatherCounter", "youtubeClients", "Lcom/weatherstartv/YouTubeChannelClient;", "buildConfigJson", "plugin", "compareVersions", "a", "b", "copyBundledPlugins", "", "describe", "Lorg/json/JSONObject;", "enrichWithThumbs", "pluginId", "raw", "fetchPlugin", "fetchThumbnails", "data", "getAllPluginDirs", "", "Lkotlin/Pair;", "getAllPlugins", "getCachedData", "getNextPhotoPlugin", "getNextWeatherPlugin", "getPlugin", "id", "getPlugins", "getSettingValue", "key", "default", "initialize", "isEnabled", "loadThumbCache", "parseManifest", "dir", "scan", "setEnabled", "enabled", "setSettingValue", "value", "showData", "showDurationMs", "startFetcher", "stop", "thumbDir", "thumbTargets", PluginManager.PROVIDER_YOUTUBE, "youtubeSettings", "Lcom/weatherstartv/YouTubeChannelClient$Settings;", "Companion", "PluginInfo", "SettingDef", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PluginManager {
    private static final int FETCH_TIMEOUT_MS = 10000;
    public static final String PROVIDER_YOUTUBE = "youtube";
    private static final long SCAN_INTERVAL_MS = 1800000;
    private static final String TAG = "PluginManager";
    private final File appPluginsDir;
    private final Context context;
    private final Map<String, String> dataCache;
    private final Map<String, String> enrichedDataCache;
    private volatile boolean fetcherRunning;
    private final Map<String, Long> lastFetch;
    private long lastScan;
    private int photoCounter;
    private final List<PluginInfo> plugins;
    private final Map<String, String> thumbCache;
    private int weatherCounter;
    private final Map<String, YouTubeChannelClient> youtubeClients;
    private static final File SDCARD_PLUGINS_DIR = new File(Environment.getExternalStorageDirectory(), "freemeo/plugins");

    public final void stop() {
        this.fetcherRunning = false;
    }

    public PluginManager(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.appPluginsDir = new File(context.getExternalFilesDir(null), "plugins");
        this.plugins = new ArrayList();
        this.dataCache = new LinkedHashMap();
        this.thumbCache = new LinkedHashMap();
        this.enrichedDataCache = new LinkedHashMap();
        this.lastFetch = new LinkedHashMap();
        this.youtubeClients = new LinkedHashMap();
    }

    /* JADX INFO: compiled from: PluginManager.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b(\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u0095\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\u0006\u0010\u000e\u001a\u00020\u0003\u0012\u0006\u0010\u000f\u001a\u00020\u0003\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0011\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0012\u001a\u00020\u000b\u0012\u0006\u0010\u0013\u001a\u00020\u0014\u0012\u0012\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00170\u0016¢\u0006\u0002\u0010\u0018J\t\u0010.\u001a\u00020\u0003HÆ\u0003J\t\u0010/\u001a\u00020\u0003HÆ\u0003J\t\u00100\u001a\u00020\u0003HÆ\u0003J\u000b\u00101\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u00102\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u00103\u001a\u00020\u000bHÆ\u0003J\t\u00104\u001a\u00020\u0014HÆ\u0003J\u0015\u00105\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00170\u0016HÆ\u0003J\t\u00106\u001a\u00020\u0003HÆ\u0003J\t\u00107\u001a\u00020\u0003HÆ\u0003J\t\u00108\u001a\u00020\u0003HÆ\u0003J\t\u00109\u001a\u00020\u0003HÆ\u0003J\t\u0010:\u001a\u00020\u0003HÆ\u0003J\t\u0010;\u001a\u00020\u0003HÆ\u0003J\t\u0010<\u001a\u00020\u000bHÆ\u0003J\t\u0010=\u001a\u00020\rHÆ\u0003J¹\u0001\u0010>\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u00032\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\u00032\b\b\u0002\u0010\u000f\u001a\u00020\u00032\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0012\u001a\u00020\u000b2\b\b\u0002\u0010\u0013\u001a\u00020\u00142\u0014\b\u0002\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00170\u0016HÆ\u0001J\u0013\u0010?\u001a\u00020@2\b\u0010A\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010B\u001a\u00020\u000bHÖ\u0001J\t\u0010C\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001aR\u0013\u0010\u0010\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001aR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001aR\u0011\u0010\u0013\u001a\u00020\u0014¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u001aR\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b#\u0010$R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010\u001aR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b&\u0010\u001aR\u0011\u0010\u000f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b'\u0010\u001aR\u0011\u0010\u000e\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u001aR\u0013\u0010\u0011\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\u001aR\u0011\u0010\u0012\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b*\u0010$R\u001d\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00170\u0016¢\u0006\b\n\u0000\u001a\u0004\b+\u0010,R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b-\u0010\u001a¨\u0006D"}, d2 = {"Lcom/weatherstartv/PluginManager$PluginInfo;", "", "id", "", "name", "version", "author", "description", "cardFile", "displayMode", "frequency", "", "duration", "", "position", HttpHeaders.ReferrerPolicyValues.ORIGIN, "dataUrl", "provider", "refreshInterval", "dir", "Ljava/io/File;", "settings", "", "Lcom/weatherstartv/PluginManager$SettingDef;", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IJLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/io/File;Ljava/util/Map;)V", "getAuthor", "()Ljava/lang/String;", "getCardFile", "getDataUrl", "getDescription", "getDir", "()Ljava/io/File;", "getDisplayMode", "getDuration", "()J", "getFrequency", "()I", "getId", "getName", "getOrigin", "getPosition", "getProvider", "getRefreshInterval", "getSettings", "()Ljava/util/Map;", "getVersion", "component1", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class PluginInfo {
        private final String author;
        private final String cardFile;
        private final String dataUrl;
        private final String description;
        private final File dir;
        private final String displayMode;
        private final long duration;
        private final int frequency;
        private final String id;
        private final String name;
        private final String origin;
        private final String position;
        private final String provider;
        private final int refreshInterval;
        private final Map<String, SettingDef> settings;
        private final String version;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component10, reason: from getter */
        public final String getPosition() {
            return this.position;
        }

        /* JADX INFO: renamed from: component11, reason: from getter */
        public final String getOrigin() {
            return this.origin;
        }

        /* JADX INFO: renamed from: component12, reason: from getter */
        public final String getDataUrl() {
            return this.dataUrl;
        }

        /* JADX INFO: renamed from: component13, reason: from getter */
        public final String getProvider() {
            return this.provider;
        }

        /* JADX INFO: renamed from: component14, reason: from getter */
        public final int getRefreshInterval() {
            return this.refreshInterval;
        }

        /* JADX INFO: renamed from: component15, reason: from getter */
        public final File getDir() {
            return this.dir;
        }

        public final Map<String, SettingDef> component16() {
            return this.settings;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getName() {
            return this.name;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getVersion() {
            return this.version;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getAuthor() {
            return this.author;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final String getDescription() {
            return this.description;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final String getCardFile() {
            return this.cardFile;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final String getDisplayMode() {
            return this.displayMode;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final int getFrequency() {
            return this.frequency;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final long getDuration() {
            return this.duration;
        }

        public final PluginInfo copy(String id, String name, String version, String author, String description, String cardFile, String displayMode, int frequency, long duration, String position, String origin, String dataUrl, String provider, int refreshInterval, File dir, Map<String, SettingDef> settings) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(author, "author");
            Intrinsics.checkNotNullParameter(description, "description");
            Intrinsics.checkNotNullParameter(cardFile, "cardFile");
            Intrinsics.checkNotNullParameter(displayMode, "displayMode");
            Intrinsics.checkNotNullParameter(position, "position");
            Intrinsics.checkNotNullParameter(origin, "origin");
            Intrinsics.checkNotNullParameter(dir, "dir");
            Intrinsics.checkNotNullParameter(settings, "settings");
            return new PluginInfo(id, name, version, author, description, cardFile, displayMode, frequency, duration, position, origin, dataUrl, provider, refreshInterval, dir, settings);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PluginInfo)) {
                return false;
            }
            PluginInfo pluginInfo = (PluginInfo) other;
            return Intrinsics.areEqual(this.id, pluginInfo.id) && Intrinsics.areEqual(this.name, pluginInfo.name) && Intrinsics.areEqual(this.version, pluginInfo.version) && Intrinsics.areEqual(this.author, pluginInfo.author) && Intrinsics.areEqual(this.description, pluginInfo.description) && Intrinsics.areEqual(this.cardFile, pluginInfo.cardFile) && Intrinsics.areEqual(this.displayMode, pluginInfo.displayMode) && this.frequency == pluginInfo.frequency && this.duration == pluginInfo.duration && Intrinsics.areEqual(this.position, pluginInfo.position) && Intrinsics.areEqual(this.origin, pluginInfo.origin) && Intrinsics.areEqual(this.dataUrl, pluginInfo.dataUrl) && Intrinsics.areEqual(this.provider, pluginInfo.provider) && this.refreshInterval == pluginInfo.refreshInterval && Intrinsics.areEqual(this.dir, pluginInfo.dir) && Intrinsics.areEqual(this.settings, pluginInfo.settings);
        }

        public final String getAuthor() {
            return this.author;
        }

        public final String getCardFile() {
            return this.cardFile;
        }

        public final String getDataUrl() {
            return this.dataUrl;
        }

        public final String getDescription() {
            return this.description;
        }

        public final File getDir() {
            return this.dir;
        }

        public final String getDisplayMode() {
            return this.displayMode;
        }

        public final long getDuration() {
            return this.duration;
        }

        public final int getFrequency() {
            return this.frequency;
        }

        public final String getId() {
            return this.id;
        }

        public final String getName() {
            return this.name;
        }

        public final String getOrigin() {
            return this.origin;
        }

        public final String getPosition() {
            return this.position;
        }

        public final String getProvider() {
            return this.provider;
        }

        public final int getRefreshInterval() {
            return this.refreshInterval;
        }

        public final Map<String, SettingDef> getSettings() {
            return this.settings;
        }

        public final String getVersion() {
            return this.version;
        }

        public int hashCode() {
            int iHashCode = ((((((((((((((((((((this.id.hashCode() * 31) + this.name.hashCode()) * 31) + this.version.hashCode()) * 31) + this.author.hashCode()) * 31) + this.description.hashCode()) * 31) + this.cardFile.hashCode()) * 31) + this.displayMode.hashCode()) * 31) + this.frequency) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.duration)) * 31) + this.position.hashCode()) * 31) + this.origin.hashCode()) * 31;
            String str = this.dataUrl;
            int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
            String str2 = this.provider;
            return ((((((iHashCode2 + (str2 != null ? str2.hashCode() : 0)) * 31) + this.refreshInterval) * 31) + this.dir.hashCode()) * 31) + this.settings.hashCode();
        }

        public String toString() {
            return "PluginInfo(id=" + this.id + ", name=" + this.name + ", version=" + this.version + ", author=" + this.author + ", description=" + this.description + ", cardFile=" + this.cardFile + ", displayMode=" + this.displayMode + ", frequency=" + this.frequency + ", duration=" + this.duration + ", position=" + this.position + ", origin=" + this.origin + ", dataUrl=" + this.dataUrl + ", provider=" + this.provider + ", refreshInterval=" + this.refreshInterval + ", dir=" + this.dir + ", settings=" + this.settings + ')';
        }

        public PluginInfo(String id, String name, String version, String author, String description, String cardFile, String displayMode, int i, long j, String position, String origin, String str, String str2, int i2, File dir, Map<String, SettingDef> settings) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(author, "author");
            Intrinsics.checkNotNullParameter(description, "description");
            Intrinsics.checkNotNullParameter(cardFile, "cardFile");
            Intrinsics.checkNotNullParameter(displayMode, "displayMode");
            Intrinsics.checkNotNullParameter(position, "position");
            Intrinsics.checkNotNullParameter(origin, "origin");
            Intrinsics.checkNotNullParameter(dir, "dir");
            Intrinsics.checkNotNullParameter(settings, "settings");
            this.id = id;
            this.name = name;
            this.version = version;
            this.author = author;
            this.description = description;
            this.cardFile = cardFile;
            this.displayMode = displayMode;
            this.frequency = i;
            this.duration = j;
            this.position = position;
            this.origin = origin;
            this.dataUrl = str;
            this.provider = str2;
            this.refreshInterval = i2;
            this.dir = dir;
            this.settings = settings;
        }
    }

    /* JADX INFO: compiled from: PluginManager.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J'\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0013HÖ\u0001J\t\u0010\u0014\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\b¨\u0006\u0015"}, d2 = {"Lcom/weatherstartv/PluginManager$SettingDef;", "", "type", "", "default", "label", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getDefault", "()Ljava/lang/String;", "getLabel", "getType", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class SettingDef {
        private final String default;
        private final String label;
        private final String type;

        public static /* synthetic */ SettingDef copy$default(SettingDef settingDef, String str, String str2, String str3, int i, Object obj) {
            if ((i & 1) != 0) {
                str = settingDef.type;
            }
            if ((i & 2) != 0) {
                str2 = settingDef.default;
            }
            if ((i & 4) != 0) {
                str3 = settingDef.label;
            }
            return settingDef.copy(str, str2, str3);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getType() {
            return this.type;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getDefault() {
            return this.default;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getLabel() {
            return this.label;
        }

        public final SettingDef copy(String type, String str, String label) {
            Intrinsics.checkNotNullParameter(type, "type");
            Intrinsics.checkNotNullParameter(str, "default");
            Intrinsics.checkNotNullParameter(label, "label");
            return new SettingDef(type, str, label);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof SettingDef)) {
                return false;
            }
            SettingDef settingDef = (SettingDef) other;
            return Intrinsics.areEqual(this.type, settingDef.type) && Intrinsics.areEqual(this.default, settingDef.default) && Intrinsics.areEqual(this.label, settingDef.label);
        }

        public final String getDefault() {
            return this.default;
        }

        public final String getLabel() {
            return this.label;
        }

        public final String getType() {
            return this.type;
        }

        public int hashCode() {
            return (((this.type.hashCode() * 31) + this.default.hashCode()) * 31) + this.label.hashCode();
        }

        public String toString() {
            return "SettingDef(type=" + this.type + ", default=" + this.default + ", label=" + this.label + ')';
        }

        public SettingDef(String type, String str, String label) {
            Intrinsics.checkNotNullParameter(type, "type");
            Intrinsics.checkNotNullParameter(str, "default");
            Intrinsics.checkNotNullParameter(label, "label");
            this.type = type;
            this.default = str;
            this.label = label;
        }
    }

    public final void initialize() {
        copyBundledPlugins();
        scan();
        startFetcher();
    }

    private final PluginInfo parseManifest(File dir) throws JSONException {
        String strOptString;
        String strOptString2;
        Iterator<String> itKeys;
        File file = new File(dir, "plugin.json");
        if (!file.exists()) {
            return null;
        }
        JSONObject jSONObject = new JSONObject(FilesKt.readText$default(file, null, 1, null));
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("display");
        if (jSONObjectOptJSONObject == null) {
            jSONObjectOptJSONObject = new JSONObject();
        }
        JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("data");
        JSONObject jSONObjectOptJSONObject3 = jSONObject.optJSONObject("settings");
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (jSONObjectOptJSONObject3 != null && (itKeys = jSONObjectOptJSONObject3.keys()) != null) {
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                JSONObject jSONObject2 = jSONObjectOptJSONObject3.getJSONObject(next);
                Intrinsics.checkNotNull(next);
                String strOptString3 = jSONObject2.optString("type", "string");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                String strOptString4 = jSONObject2.optString("default", "");
                Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                String strOptString5 = jSONObject2.optString("label", next);
                Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                linkedHashMap.put(next, new SettingDef(strOptString3, strOptString4, strOptString5));
            }
        }
        String str = (jSONObjectOptJSONObject2 == null || (strOptString2 = jSONObjectOptJSONObject2.optString("provider")) == null || strOptString2.length() <= 0) ? null : strOptString2;
        String strOptString6 = jSONObject.optString("id", dir.getName());
        Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
        String strOptString7 = jSONObject.optString("name", dir.getName());
        Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
        String strOptString8 = jSONObject.optString("version", org.sworrl.beaconfix.lite.BuildConfig.LITE_VERSION);
        Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
        String strOptString9 = jSONObject.optString("author", "");
        Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
        String strOptString10 = jSONObject.optString("description", "");
        Intrinsics.checkNotNullExpressionValue(strOptString10, "optString(...)");
        String strOptString11 = jSONObject.optString("card", "card.html");
        Intrinsics.checkNotNullExpressionValue(strOptString11, "optString(...)");
        String strOptString12 = jSONObjectOptJSONObject.optString("mode", "both");
        Intrinsics.checkNotNullExpressionValue(strOptString12, "optString(...)");
        int iCoerceAtLeast = RangesKt.coerceAtLeast(jSONObjectOptJSONObject.optInt("frequency", 5), 1);
        long jOptLong = jSONObjectOptJSONObject.optLong("duration", 12000L);
        String strOptString13 = jSONObjectOptJSONObject.optString("position", "fullscreen");
        Intrinsics.checkNotNullExpressionValue(strOptString13, "optString(...)");
        String str2 = str;
        String strOptString14 = jSONObjectOptJSONObject.optString(HttpHeaders.ReferrerPolicyValues.ORIGIN, Intrinsics.areEqual(str, PROVIDER_YOUTUBE) ? ProxyConfig.MATCH_HTTP : "file");
        Intrinsics.checkNotNullExpressionValue(strOptString14, "optString(...)");
        return new PluginInfo(strOptString6, strOptString7, strOptString8, strOptString9, strOptString10, strOptString11, strOptString12, iCoerceAtLeast, jOptLong, strOptString13, strOptString14, (jSONObjectOptJSONObject2 == null || (strOptString = jSONObjectOptJSONObject2.optString(ImagesContract.URL)) == null || strOptString.length() <= 0) ? null : strOptString, str2, jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optInt("refreshInterval", 300) : 300, dir, linkedHashMap);
    }

    public final synchronized void scan() {
        File[] fileArrListFiles;
        File[] fileArrListFiles2;
        this.plugins.clear();
        ArrayList<File> arrayList = new ArrayList();
        if (this.appPluginsDir.exists() && (fileArrListFiles2 = this.appPluginsDir.listFiles()) != null) {
            CollectionsKt.addAll(arrayList, fileArrListFiles2);
        }
        File file = SDCARD_PLUGINS_DIR;
        if (file.exists() && (fileArrListFiles = file.listFiles()) != null) {
            CollectionsKt.addAll(arrayList, fileArrListFiles);
        }
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        for (File file2 : arrayList) {
            if (file2.isDirectory()) {
                try {
                    PluginInfo manifest = parseManifest(file2);
                    if (manifest != null && !linkedHashSet.contains(manifest.getId())) {
                        linkedHashSet.add(manifest.getId());
                        if (isEnabled(manifest.getId())) {
                            this.plugins.add(manifest);
                            File file3 = new File(file2, "cache.json");
                            if (file3.exists()) {
                                String text$default = FilesKt.readText$default(file3, null, 1, null);
                                this.dataCache.put(manifest.getId(), text$default);
                                loadThumbCache(manifest);
                                this.enrichedDataCache.put(manifest.getId(), enrichWithThumbs(manifest.getId(), text$default));
                            } else if (Intrinsics.areEqual(manifest.getProvider(), PROVIDER_YOUTUBE)) {
                                JSONObject jSONObjectLoadState = youtube(manifest).loadState();
                                if (jSONObjectLoadState.length() > 0) {
                                    Map<String, String> map = this.dataCache;
                                    String id = manifest.getId();
                                    String string = jSONObjectLoadState.toString();
                                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                                    map.put(id, string);
                                }
                            }
                            Log.d(TAG, "Loaded plugin: " + manifest.getName() + " v" + manifest.getVersion());
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Failed to load plugin from " + file2.getName() + ": " + e.getMessage());
                }
            }
        }
        this.lastScan = System.currentTimeMillis();
        Log.d(TAG, this.plugins.size() + " plugin(s) loaded");
    }

    public final List<PluginInfo> getPlugins() {
        List<PluginInfo> list;
        synchronized (this) {
            list = CollectionsKt.toList(this.plugins);
        }
        return list;
    }

    public final PluginInfo getPlugin(String id) {
        Object obj;
        Object next;
        Intrinsics.checkNotNullParameter(id, "id");
        Iterator<T> it = getPlugins().iterator();
        do {
            obj = null;
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!Intrinsics.areEqual(((PluginInfo) next).getId(), id));
        PluginInfo pluginInfo = (PluginInfo) next;
        if (pluginInfo != null) {
            return pluginInfo;
        }
        for (Object obj2 : getAllPlugins()) {
            if (Intrinsics.areEqual(((PluginInfo) obj2).getId(), id)) {
                obj = obj2;
                break;
            }
        }
        return (PluginInfo) obj;
    }

    public final List<PluginInfo> getAllPlugins() {
        File[] fileArrListFiles;
        ArrayList arrayList = new ArrayList();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        for (File file : CollectionsKt.listOf((Object[]) new File[]{this.appPluginsDir, SDCARD_PLUGINS_DIR})) {
            if (file.exists() && (fileArrListFiles = file.listFiles()) != null) {
                ArrayList arrayList2 = new ArrayList();
                for (File file2 : fileArrListFiles) {
                    if (file2.isDirectory()) {
                        arrayList2.add(file2);
                    }
                }
                List<File> listSortedWith = CollectionsKt.sortedWith(arrayList2, new Comparator() { // from class: com.weatherstartv.PluginManager$getAllPlugins$$inlined$sortedBy$1
                    /* JADX WARN: Multi-variable type inference failed */
                    @Override // java.util.Comparator
                    public final int compare(T t, T t2) {
                        return ComparisonsKt.compareValues(((File) t).getName(), ((File) t2).getName());
                    }
                });
                if (listSortedWith != null) {
                    for (File file3 : listSortedWith) {
                        try {
                            Intrinsics.checkNotNull(file3);
                            PluginInfo manifest = parseManifest(file3);
                            if (manifest != null && !linkedHashSet.contains(manifest.getId())) {
                                linkedHashSet.add(manifest.getId());
                                arrayList.add(manifest);
                            }
                        } catch (Exception unused) {
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    public final List<Pair<String, File>> getAllPluginDirs() {
        List<PluginInfo> allPlugins = getAllPlugins();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(allPlugins, 10));
        for (PluginInfo pluginInfo : allPlugins) {
            arrayList.add(TuplesKt.to(pluginInfo.getId(), pluginInfo.getDir()));
        }
        return arrayList;
    }

    public final boolean isEnabled(String pluginId) {
        Intrinsics.checkNotNullParameter(pluginId, "pluginId");
        return this.context.getSharedPreferences("plugin_settings", 0).getBoolean("enabled_" + pluginId, true);
    }

    public final void setEnabled(String pluginId, boolean enabled) {
        Intrinsics.checkNotNullParameter(pluginId, "pluginId");
        this.context.getSharedPreferences("plugin_settings", 0).edit().putBoolean("enabled_" + pluginId, enabled).apply();
        scan();
    }

    public final String getSettingValue(String pluginId, String key, String str) {
        Intrinsics.checkNotNullParameter(pluginId, "pluginId");
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(str, "default");
        String string = this.context.getSharedPreferences("plugin_settings", 0).getString(pluginId + '_' + key, str);
        return string == null ? str : string;
    }

    public final void setSettingValue(String pluginId, String key, String value) {
        Intrinsics.checkNotNullParameter(pluginId, "pluginId");
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(value, "value");
        this.context.getSharedPreferences("plugin_settings", 0).edit().putString(pluginId + '_' + key, value).apply();
        this.lastFetch.remove(pluginId);
    }

    public final Pair<PluginInfo, String> getNextPhotoPlugin() {
        this.photoCounter++;
        List<PluginInfo> plugins = getPlugins();
        ArrayList<PluginInfo> arrayList = new ArrayList();
        for (Object obj : plugins) {
            if (CollectionsKt.listOf((Object[]) new String[]{"photos", "both"}).contains(((PluginInfo) obj).getDisplayMode())) {
                arrayList.add(obj);
            }
        }
        for (PluginInfo pluginInfo : arrayList) {
            if (this.photoCounter % pluginInfo.getFrequency() == 0) {
                return TuplesKt.to(pluginInfo, showData(pluginInfo));
            }
        }
        return null;
    }

    public final Pair<PluginInfo, String> getNextWeatherPlugin() {
        this.weatherCounter++;
        List<PluginInfo> plugins = getPlugins();
        ArrayList<PluginInfo> arrayList = new ArrayList();
        for (Object obj : plugins) {
            if (CollectionsKt.listOf((Object[]) new String[]{"weather", "both"}).contains(((PluginInfo) obj).getDisplayMode())) {
                arrayList.add(obj);
            }
        }
        for (PluginInfo pluginInfo : arrayList) {
            if (this.weatherCounter % pluginInfo.getFrequency() == 0) {
                return TuplesKt.to(pluginInfo, showData(pluginInfo));
            }
        }
        return null;
    }

    public final String getCachedData(String pluginId) {
        Intrinsics.checkNotNullParameter(pluginId, "pluginId");
        String str = this.enrichedDataCache.get(pluginId);
        if (str != null) {
            return str;
        }
        String str2 = this.dataCache.get(pluginId);
        return str2 == null ? "{}" : str2;
    }

    public final String showData(final PluginInfo plugin) {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        if (Intrinsics.areEqual(plugin.getProvider(), PROVIDER_YOUTUBE)) {
            final YouTubeChannelClient youTubeChannelClientYoutube = youtube(plugin);
            String strConsume = youTubeChannelClientYoutube.consume();
            this.dataCache.put(plugin.getId(), strConsume);
            final YouTubeChannelClient.Settings settingsYoutubeSettings = youtubeSettings(plugin);
            Thread thread = new Thread(new Runnable() { // from class: com.weatherstartv.PluginManager$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    PluginManager.showData$lambda$15(youTubeChannelClientYoutube, settingsYoutubeSettings, this, plugin);
                }
            });
            thread.setName("plugin-repick");
            thread.setDaemon(true);
            thread.start();
            return enrichWithThumbs(plugin.getId(), strConsume);
        }
        return getCachedData(plugin.getId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showData$lambda$15(YouTubeChannelClient client, YouTubeChannelClient.Settings settings, PluginManager this$0, PluginInfo plugin) {
        Intrinsics.checkNotNullParameter(client, "$client");
        Intrinsics.checkNotNullParameter(settings, "$settings");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(plugin, "$plugin");
        try {
            String strRepick = client.repick(settings);
            this$0.dataCache.put(plugin.getId(), strRepick);
            this$0.fetchThumbnails(plugin, strRepick);
            this$0.enrichedDataCache.put(plugin.getId(), this$0.enrichWithThumbs(plugin.getId(), strRepick));
        } catch (Exception e) {
            Log.w(TAG, "repick " + plugin.getId() + ": " + e.getMessage());
        }
    }

    public final long showDurationMs(PluginInfo plugin, String data) {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        Intrinsics.checkNotNullParameter(data, "data");
        if (!Intrinsics.areEqual(plugin.getProvider(), PROVIDER_YOUTUBE)) {
            return plugin.getDuration();
        }
        try {
            JSONObject jSONObject = new JSONObject(data);
            boolean z = !Intrinsics.areEqual(getSettingValue(plugin.getId(), "playVideo", "true"), "false");
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("video");
            if (z && jSONObjectOptJSONObject != null) {
                Long longOrNull = StringsKt.toLongOrNull(getSettingValue(plugin.getId(), "introSeconds", "8"));
                long jLongValue = longOrNull != null ? longOrNull.longValue() : 8L;
                Long longOrNull2 = StringsKt.toLongOrNull(getSettingValue(plugin.getId(), "minSeconds", "20"));
                long jLongValue2 = longOrNull2 != null ? longOrNull2.longValue() : 20L;
                Long longOrNull3 = StringsKt.toLongOrNull(getSettingValue(plugin.getId(), "maxSeconds", "90"));
                long jLongValue3 = longOrNull3 != null ? longOrNull3.longValue() : 90L;
                Long lValueOf = Long.valueOf(jSONObjectOptJSONObject.optLong("duration_s"));
                if (lValueOf.longValue() <= 0) {
                    lValueOf = null;
                }
                return (jLongValue + RangesKt.coerceIn(lValueOf != null ? lValueOf.longValue() : jLongValue3, jLongValue2, jLongValue3) + ((long) 6)) * 1000;
            }
            return plugin.getDuration();
        } catch (Exception unused) {
            return plugin.getDuration();
        }
    }

    public final String buildConfigJson(PluginInfo plugin) {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        JSONObject jSONObject = new JSONObject();
        for (Map.Entry<String, SettingDef> entry : plugin.getSettings().entrySet()) {
            String key = entry.getKey();
            jSONObject.put(key, getSettingValue(plugin.getId(), key, entry.getValue().getDefault()));
        }
        String string = jSONObject.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    public final JSONObject describe(PluginInfo plugin) throws JSONException {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("id", plugin.getId());
        jSONObject.put("name", plugin.getName());
        jSONObject.put("version", plugin.getVersion());
        jSONObject.put("author", plugin.getAuthor());
        jSONObject.put("description", plugin.getDescription());
        jSONObject.put("enabled", isEnabled(plugin.getId()));
        jSONObject.put("mode", plugin.getDisplayMode());
        jSONObject.put("frequency", plugin.getFrequency());
        jSONObject.put("duration", plugin.getDuration());
        jSONObject.put("position", plugin.getPosition());
        jSONObject.put(HttpHeaders.ReferrerPolicyValues.ORIGIN, plugin.getOrigin());
        Object provider = plugin.getProvider();
        if (provider == null) {
            provider = JSONObject.NULL;
        }
        jSONObject.put("provider", provider);
        Object dataUrl = plugin.getDataUrl();
        if (dataUrl == null) {
            dataUrl = JSONObject.NULL;
        }
        jSONObject.put("dataUrl", dataUrl);
        jSONObject.put("refreshInterval", plugin.getRefreshInterval());
        jSONObject.put("dir", plugin.getDir().getAbsolutePath());
        Long l = this.lastFetch.get(plugin.getId());
        jSONObject.put("lastFetch", l != null ? l.longValue() : 0L);
        String str = this.dataCache.get(plugin.getId());
        if (str == null) {
            str = "";
        }
        jSONObject.put("dataBytes", str.length());
        JSONArray jSONArray = new JSONArray();
        for (Map.Entry<String, SettingDef> entry : plugin.getSettings().entrySet()) {
            String key = entry.getKey();
            SettingDef value = entry.getValue();
            jSONArray.put(new JSONObject().put("key", key).put("type", value.getType()).put("label", value.getLabel()).put("default", value.getDefault()).put("value", getSettingValue(plugin.getId(), key, value.getDefault())));
        }
        jSONObject.put("settings", jSONArray);
        if (Intrinsics.areEqual(plugin.getProvider(), PROVIDER_YOUTUBE)) {
            jSONObject.put(PROVIDER_YOUTUBE, youtube(plugin).status());
        }
        return jSONObject;
    }

    private final YouTubeChannelClient youtube(PluginInfo plugin) {
        YouTubeChannelClient youTubeChannelClient;
        synchronized (this.youtubeClients) {
            Map<String, YouTubeChannelClient> map = this.youtubeClients;
            String id = plugin.getId();
            YouTubeChannelClient youTubeChannelClient2 = map.get(id);
            if (youTubeChannelClient2 == null) {
                youTubeChannelClient2 = new YouTubeChannelClient(this.context, new File(plugin.getDir(), "state"));
                map.put(id, youTubeChannelClient2);
            }
            youTubeChannelClient = youTubeChannelClient2;
        }
        return youTubeChannelClient;
    }

    private final YouTubeChannelClient.Settings youtubeSettings(PluginInfo plugin) {
        List listSplit$default = StringsKt.split$default((CharSequence) getSettingValue(plugin.getId(), "kinds", "all"), new char[]{','}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
        Iterator it = listSplit$default.iterator();
        while (it.hasNext()) {
            String lowerCase = StringsKt.trim((CharSequence) it.next()).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList.add(lowerCase);
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            String str = (String) obj;
            if (str.length() > 0 && !Intrinsics.areEqual(str, "all")) {
                arrayList2.add(obj);
            }
        }
        Set set = CollectionsKt.toSet(arrayList2);
        String string = StringsKt.trim((CharSequence) getSettingValue(plugin.getId(), "channel", "@Fog-Bank")).toString();
        return new YouTubeChannelClient.Settings(string.length() != 0 ? string : "@Fog-Bank", set, !Intrinsics.areEqual(getSettingValue(plugin.getId(), "playVideo", "true"), "false"));
    }

    public final String fetchPlugin(PluginInfo plugin) {
        String strRefresh;
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        try {
            if (Intrinsics.areEqual(plugin.getProvider(), PROVIDER_YOUTUBE)) {
                strRefresh = youtube(plugin).refresh(youtubeSettings(plugin));
            } else {
                if (plugin.getDataUrl() == null) {
                    return null;
                }
                URLConnection uRLConnectionOpenConnection = new URL(plugin.getDataUrl()).openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                httpURLConnection.setConnectTimeout(FETCH_TIMEOUT_MS);
                httpURLConnection.setReadTimeout(FETCH_TIMEOUT_MS);
                try {
                    InputStream inputStream = httpURLConnection.getInputStream();
                    Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                    Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                    BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                    try {
                        String text = TextStreamsKt.readText(bufferedReader);
                        CloseableKt.closeFinally(bufferedReader, null);
                        httpURLConnection.disconnect();
                        strRefresh = text;
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(bufferedReader, th);
                            throw th2;
                        }
                    }
                } catch (Throwable th3) {
                    httpURLConnection.disconnect();
                    throw th3;
                }
            }
            this.dataCache.put(plugin.getId(), strRefresh);
            this.lastFetch.put(plugin.getId(), Long.valueOf(System.currentTimeMillis()));
            if (plugin.getProvider() == null) {
                FilesKt.writeText$default(new File(plugin.getDir(), "cache.json"), strRefresh, null, 2, null);
            }
            Log.d(TAG, "Fetched data for " + plugin.getId() + ": " + strRefresh.length() + " bytes");
            fetchThumbnails(plugin, strRefresh);
            this.enrichedDataCache.put(plugin.getId(), enrichWithThumbs(plugin.getId(), strRefresh));
            return this.enrichedDataCache.get(plugin.getId());
        } catch (Exception e) {
            Log.w(TAG, "Fetch failed for " + plugin.getId() + ": " + e.getMessage());
            return null;
        }
    }

    private final void startFetcher() {
        if (this.fetcherRunning) {
            return;
        }
        this.fetcherRunning = true;
        Thread thread = new Thread(new Runnable() { // from class: com.weatherstartv.PluginManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PluginManager.startFetcher$lambda$24(this.f$0);
            }
        });
        thread.setName("plugin-fetcher");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startFetcher$lambda$24(PluginManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Log.d(TAG, "Data fetcher started");
        while (this$0.fetcherRunning) {
            try {
                for (PluginInfo pluginInfo : this$0.getPlugins()) {
                    if (pluginInfo.getDataUrl() != null || pluginInfo.getProvider() != null) {
                        Long l = this$0.lastFetch.get(pluginInfo.getId());
                        if (System.currentTimeMillis() - (l != null ? l.longValue() : 0L) >= ((long) pluginInfo.getRefreshInterval()) * 1000 && this$0.fetchPlugin(pluginInfo) == null) {
                            this$0.lastFetch.put(pluginInfo.getId(), Long.valueOf((System.currentTimeMillis() - (((long) pluginInfo.getRefreshInterval()) * 1000)) + 180000));
                        }
                    }
                }
                if (System.currentTimeMillis() - this$0.lastScan > SCAN_INTERVAL_MS) {
                    this$0.scan();
                }
                Thread.sleep(DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM);
            } catch (InterruptedException unused) {
            } catch (Exception e) {
                Log.w(TAG, "fetcher: " + e.getMessage());
            }
        }
        Log.d(TAG, "Data fetcher stopped");
    }

    private final File thumbDir(PluginInfo plugin) {
        File file = new File(plugin.getDir(), "thumbs");
        file.mkdirs();
        return file;
    }

    private final void loadThumbCache(PluginInfo plugin) {
        File[] fileArrListFiles;
        File file = new File(plugin.getDir(), "thumbs");
        if (file.exists() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                Intrinsics.checkNotNull(file2);
                String nameWithoutExtension = FilesKt.getNameWithoutExtension(file2);
                if (!this.thumbCache.containsKey(nameWithoutExtension)) {
                    try {
                        this.thumbCache.put(nameWithoutExtension, "data:image/jpeg;base64," + Base64.encodeToString(FilesKt.readBytes(file2), 2));
                    } catch (Exception e) {
                        Log.w(TAG, "Failed to load thumb " + nameWithoutExtension + ": " + e.getMessage());
                    }
                }
            }
        }
    }

    private final List<Pair<String, String>> thumbTargets(String data) {
        Object objM408constructorimpl;
        ArrayList arrayList = new ArrayList();
        try {
            Result.Companion companion = Result.INSTANCE;
            PluginManager pluginManager = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(data));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        JSONObject jSONObject = (JSONObject) objM408constructorimpl;
        if (jSONObject == null) {
            return arrayList;
        }
        Iterator it = CollectionsKt.listOf((Object[]) new String[]{"finds", "recent"}).iterator();
        while (it.hasNext()) {
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray((String) it.next());
            if (jSONArrayOptJSONArray != null) {
                int length = jSONArrayOptJSONArray.length();
                for (int i = 0; i < length; i++) {
                    thumbTargets$addVideo(arrayList, jSONArrayOptJSONArray.optJSONObject(i));
                }
            }
        }
        thumbTargets$addVideo(arrayList, jSONObject.optJSONObject("video"));
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("channel");
        if (jSONObjectOptJSONObject != null) {
            String strOptString = jSONObjectOptJSONObject.optString("id");
            String strOptString2 = jSONObjectOptJSONObject.optString("avatar_url");
            Intrinsics.checkNotNull(strOptString);
            if (strOptString.length() > 0) {
                Intrinsics.checkNotNull(strOptString2);
                if (strOptString2.length() > 0) {
                    arrayList.add(TuplesKt.to("avatar_" + strOptString, strOptString2));
                }
            }
        }
        return arrayList;
    }

    private static final void thumbTargets$addVideo(ArrayList<Pair<String, String>> arrayList, JSONObject jSONObject) {
        String strOptString;
        if (jSONObject == null || (strOptString = jSONObject.optString("video_id")) == null) {
            return;
        }
        String str = null;
        if (strOptString.length() <= 0) {
            strOptString = null;
        }
        if (strOptString == null) {
            return;
        }
        String strOptString2 = jSONObject.optString("thumbnail_url", "");
        ArrayList<Pair<String, String>> arrayList2 = arrayList;
        Intrinsics.checkNotNull(strOptString2);
        if (strOptString2.length() > 0 && !Intrinsics.areEqual(strOptString2, "null")) {
            str = strOptString2;
        }
        if (str == null) {
            str = "https://img.youtube.com/vi/" + strOptString + "/mqdefault.jpg";
        }
        arrayList2.add(TuplesKt.to(strOptString, str));
    }

    private final void fetchThumbnails(PluginInfo plugin, String data) {
        List listSortedWith;
        try {
            List<Pair<String, String>> listThumbTargets = thumbTargets(data);
            if (listThumbTargets.isEmpty()) {
                return;
            }
            File fileThumbDir = thumbDir(plugin);
            for (Pair<String, String> pair : listThumbTargets) {
                String strComponent1 = pair.component1();
                String strComponent2 = pair.component2();
                if (!this.thumbCache.containsKey(strComponent1)) {
                    File file = new File(fileThumbDir, strComponent1 + ".jpg");
                    if (file.exists()) {
                        String strEncodeToString = Base64.encodeToString(FilesKt.readBytes(file), 2);
                        this.thumbCache.put(strComponent1, "data:image/jpeg;base64," + strEncodeToString);
                    } else {
                        try {
                            URLConnection uRLConnectionOpenConnection = new URL(strComponent2).openConnection();
                            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                            httpURLConnection.setConnectTimeout(FETCH_TIMEOUT_MS);
                            httpURLConnection.setReadTimeout(FETCH_TIMEOUT_MS);
                            InputStream inputStream = httpURLConnection.getInputStream();
                            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                            byte[] bytes = ByteStreamsKt.readBytes(inputStream);
                            httpURLConnection.disconnect();
                            FilesKt.writeBytes(file, bytes);
                            String strEncodeToString2 = Base64.encodeToString(bytes, 2);
                            this.thumbCache.put(strComponent1, "data:image/jpeg;base64," + strEncodeToString2);
                            Log.d(TAG, "Cached thumb " + strComponent1 + " (" + bytes.length + "b)");
                        } catch (Exception e) {
                            Log.w(TAG, "Failed to fetch thumb " + strComponent1 + ": " + e.getMessage());
                        }
                    }
                }
            }
            File[] fileArrListFiles = fileThumbDir.listFiles();
            if (fileArrListFiles == null || (listSortedWith = ArraysKt.sortedWith(fileArrListFiles, new Comparator() { // from class: com.weatherstartv.PluginManager$fetchThumbnails$$inlined$sortedBy$1
                /* JADX WARN: Multi-variable type inference failed */
                @Override // java.util.Comparator
                public final int compare(T t, T t2) {
                    return ComparisonsKt.compareValues(Long.valueOf(((File) t).lastModified()), Long.valueOf(((File) t2).lastModified()));
                }
            })) == null || listSortedWith.size() <= 200) {
                return;
            }
            Iterator it = CollectionsKt.take(listSortedWith, listSortedWith.size() - 200).iterator();
            while (it.hasNext()) {
                ((File) it.next()).delete();
            }
        } catch (Exception e2) {
            Log.w(TAG, "fetchThumbnails: " + e2.getMessage());
        }
    }

    private final String enrichWithThumbs(String pluginId, String raw) {
        if (this.thumbCache.isEmpty()) {
            return raw;
        }
        try {
            JSONObject jSONObject = new JSONObject(raw);
            Iterator it = CollectionsKt.listOf((Object[]) new String[]{"finds", "recent"}).iterator();
            while (it.hasNext()) {
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray((String) it.next());
                if (jSONArrayOptJSONArray != null) {
                    int length = jSONArrayOptJSONArray.length();
                    for (int i = 0; i < length; i++) {
                        enrichWithThumbs$enrich(this, jSONArrayOptJSONArray.optJSONObject(i));
                    }
                }
            }
            enrichWithThumbs$enrich(this, jSONObject.optJSONObject("video"));
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("channel");
            if (jSONObjectOptJSONObject != null) {
                String str = this.thumbCache.get("avatar_" + jSONObjectOptJSONObject.optString("id"));
                if (str != null) {
                    jSONObjectOptJSONObject.put("avatar_data_url", str);
                }
            }
            String string = jSONObject.toString();
            Intrinsics.checkNotNull(string);
            return string;
        } catch (Exception unused) {
            return raw;
        }
    }

    private static final void enrichWithThumbs$enrich(PluginManager pluginManager, JSONObject jSONObject) throws JSONException {
        String strOptString;
        String str;
        if (jSONObject == null || (strOptString = jSONObject.optString("video_id")) == null) {
            return;
        }
        if (strOptString.length() <= 0) {
            strOptString = null;
        }
        if (strOptString == null || (str = pluginManager.thumbCache.get(strOptString)) == null) {
            return;
        }
        jSONObject.put("thumbnail_data_url", str);
    }

    /* JADX WARN: Code duplicated, block: B:61:0x0197 A[Catch: Exception -> 0x0282, TRY_LEAVE, TryCatch #13 {Exception -> 0x0282, blocks: (B:3:0x000a, B:6:0x0014, B:7:0x003a, B:10:0x0049, B:12:0x004d, B:15:0x007c, B:22:0x00ad, B:26:0x00b6, B:45:0x012b, B:49:0x0133, B:52:0x0143, B:55:0x014e, B:59:0x0193, B:61:0x0197, B:100:0x023d, B:99:0x021d, B:101:0x024b, B:44:0x0121, B:56:0x0173, B:58:0x0179, B:21:0x00a3, B:27:0x00b9, B:29:0x00ee, B:31:0x00f9, B:34:0x010e, B:41:0x011c, B:42:0x011f, B:30:0x00f1, B:32:0x00fb, B:38:0x0118, B:18:0x0083), top: B:130:0x000a, inners: #1, #3 }] */
    private final void copyBundledPlugins() {
        Object objM408constructorimpl;
        Object objM408constructorimpl2;
        int length;
        int i;
        String str;
        String str2;
        String[] strArr;
        int i2;
        String str3;
        String str4;
        String str5;
        String[] strArr2;
        int i3;
        InputStream inputStreamOpen;
        FileOutputStream fileOutputStream;
        PluginManager pluginManager = this;
        String str6 = "version";
        String str7 = "plugins/";
        try {
            if (!pluginManager.appPluginsDir.exists()) {
                Log.d(TAG, "Created plugins dir: " + pluginManager.appPluginsDir.mkdirs() + " (" + pluginManager.appPluginsDir.getAbsolutePath() + ')');
            }
            String[] list = pluginManager.context.getAssets().list("plugins");
            if (list == null) {
                return;
            }
            int length2 = list.length;
            int i4 = 0;
            while (i4 < length2) {
                String str8 = list[i4];
                File file = new File(pluginManager.appPluginsDir, str8);
                String[] list2 = pluginManager.context.getAssets().list(str7 + str8);
                if (list2 == null) {
                    str = str6;
                    str2 = str7;
                    strArr = list;
                    i2 = length2;
                } else if (file.exists()) {
                    try {
                        Result.Companion companion = Result.INSTANCE;
                        objM408constructorimpl = Result.m408constructorimpl(new JSONObject(FilesKt.readText$default(new File(file, "plugin.json"), null, 1, null)).optString(str6));
                    } catch (Throwable th) {
                        Result.Companion companion2 = Result.INSTANCE;
                        objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
                    }
                    Object obj = "";
                    if (Result.m414isFailureimpl(objM408constructorimpl)) {
                        objM408constructorimpl = "";
                    }
                    String str9 = (String) objM408constructorimpl;
                    try {
                        Result.Companion companion3 = Result.INSTANCE;
                        InputStream inputStreamOpen2 = pluginManager.context.getAssets().open(str7 + str8 + "/plugin.json");
                        Intrinsics.checkNotNullExpressionValue(inputStreamOpen2, "open(...)");
                        Reader inputStreamReader = new InputStreamReader(inputStreamOpen2, Charsets.UTF_8);
                        BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                        try {
                            String strOptString = new JSONObject(TextStreamsKt.readText(bufferedReader)).optString(str6);
                            CloseableKt.closeFinally(bufferedReader, null);
                            objM408constructorimpl2 = Result.m408constructorimpl(strOptString);
                            if (!Result.m414isFailureimpl(objM408constructorimpl2)) {
                                obj = objM408constructorimpl2;
                            }
                            String str10 = (String) obj;
                            Intrinsics.checkNotNull(str10);
                            if (str10.length() != 0) {
                                Intrinsics.checkNotNull(str9);
                                if (pluginManager.compareVersions(str10, str9) > 0) {
                                    Log.i(TAG, "Updating bundled plugin " + str8 + ' ' + str9 + " → " + str10);
                                    length = list2.length;
                                    i = 0;
                                    while (i < length) {
                                        str3 = list2[i];
                                        File file2 = new File(file, str3);
                                        try {
                                            AssetManager assets = pluginManager.context.getAssets();
                                            StringBuilder sb = new StringBuilder();
                                            sb.append(str7);
                                            sb.append(str8);
                                            str4 = str6;
                                            try {
                                                sb.append('/');
                                                sb.append(str3);
                                                inputStreamOpen = assets.open(sb.toString());
                                                try {
                                                    InputStream inputStream = inputStreamOpen;
                                                    fileOutputStream = new FileOutputStream(file2);
                                                    try {
                                                        Intrinsics.checkNotNull(inputStream);
                                                        str5 = str7;
                                                        strArr2 = list;
                                                        i3 = length2;
                                                        try {
                                                            ByteStreamsKt.copyTo$default(inputStream, fileOutputStream, 0, 2, null);
                                                            try {
                                                                CloseableKt.closeFinally(fileOutputStream, null);
                                                                try {
                                                                    CloseableKt.closeFinally(inputStreamOpen, null);
                                                                } catch (Exception e) {
                                                                    e = e;
                                                                    Log.e(TAG, "Failed to copy " + str3 + ": " + e.getMessage());
                                                                }
                                                                i++;
                                                                pluginManager = this;
                                                                length2 = i3;
                                                                str6 = str4;
                                                                str7 = str5;
                                                                list = strArr2;
                                                            } catch (Throwable th2) {
                                                                th = th2;
                                                                Throwable th3 = th;
                                                                try {
                                                                    throw th3;
                                                                } catch (Throwable th4) {
                                                                    CloseableKt.closeFinally(inputStreamOpen, th3);
                                                                    throw th4;
                                                                }
                                                            }
                                                        } catch (Throwable th5) {
                                                            th = th5;
                                                            Throwable th6 = th;
                                                            try {
                                                                throw th6;
                                                            } catch (Throwable th7) {
                                                                CloseableKt.closeFinally(fileOutputStream, th6);
                                                                throw th7;
                                                            }
                                                        }
                                                    } catch (Throwable th8) {
                                                        th = th8;
                                                        str5 = str7;
                                                        strArr2 = list;
                                                        i3 = length2;
                                                    }
                                                } catch (Throwable th9) {
                                                    th = th9;
                                                    str5 = str7;
                                                    strArr2 = list;
                                                    i3 = length2;
                                                }
                                            } catch (Exception e2) {
                                                e = e2;
                                                str5 = str7;
                                                strArr2 = list;
                                                i3 = length2;
                                                Log.e(TAG, "Failed to copy " + str3 + ": " + e.getMessage());
                                                i++;
                                                pluginManager = this;
                                                length2 = i3;
                                                str6 = str4;
                                                str7 = str5;
                                                list = strArr2;
                                            }
                                        } catch (Exception e3) {
                                            e = e3;
                                            str4 = str6;
                                        }
                                    }
                                    str = str6;
                                    str2 = str7;
                                    strArr = list;
                                    i2 = length2;
                                    Log.d(TAG, "Copied bundled plugin: " + str8 + " (" + list2.length + " files)");
                                }
                            }
                            str = str6;
                            str2 = str7;
                            strArr = list;
                            i2 = length2;
                        } catch (Throwable th10) {
                            try {
                                throw th10;
                            } catch (Throwable th11) {
                                CloseableKt.closeFinally(bufferedReader, th10);
                                throw th11;
                            }
                        }
                    } catch (Throwable th12) {
                        Result.Companion companion4 = Result.INSTANCE;
                        objM408constructorimpl2 = Result.m408constructorimpl(ResultKt.createFailure(th12));
                    }
                } else if (!file.mkdirs()) {
                    Log.e(TAG, "Failed to create dir: " + file.getAbsolutePath());
                    str = str6;
                    str2 = str7;
                    strArr = list;
                    i2 = length2;
                } else {
                    length = list2.length;
                    i = 0;
                    while (i < length) {
                        str3 = list2[i];
                        File file3 = new File(file, str3);
                        AssetManager assets2 = pluginManager.context.getAssets();
                        StringBuilder sb2 = new StringBuilder();
                        sb2.append(str7);
                        sb2.append(str8);
                        str4 = str6;
                        sb2.append('/');
                        sb2.append(str3);
                        inputStreamOpen = assets2.open(sb2.toString());
                        InputStream inputStream2 = inputStreamOpen;
                        fileOutputStream = new FileOutputStream(file3);
                        Intrinsics.checkNotNull(inputStream2);
                        str5 = str7;
                        strArr2 = list;
                        i3 = length2;
                        ByteStreamsKt.copyTo$default(inputStream2, fileOutputStream, 0, 2, null);
                        CloseableKt.closeFinally(fileOutputStream, null);
                        CloseableKt.closeFinally(inputStreamOpen, null);
                        i++;
                        pluginManager = this;
                        length2 = i3;
                        str6 = str4;
                        str7 = str5;
                        list = strArr2;
                    }
                    str = str6;
                    str2 = str7;
                    strArr = list;
                    i2 = length2;
                    Log.d(TAG, "Copied bundled plugin: " + str8 + " (" + list2.length + " files)");
                }
                i4++;
                pluginManager = this;
                length2 = i2;
                str6 = str;
                str7 = str2;
                list = strArr;
            }
        } catch (Exception e4) {
            Log.e(TAG, "Failed to copy bundled plugins: " + e4.getMessage());
        }
    }

    private final int compareVersions(String a, String b) throws IOException {
        List<String> listSplit$default = StringsKt.split$default((CharSequence) a, new char[]{'.'}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
        for (String str : listSplit$default) {
            StringBuilder sb = new StringBuilder();
            int length = str.length();
            for (int i = 0; i < length; i++) {
                char cCharAt = str.charAt(i);
                if (Character.isDigit(cCharAt)) {
                    sb.append(cCharAt);
                }
            }
            String string = sb.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            Integer intOrNull = StringsKt.toIntOrNull(string);
            arrayList.add(Integer.valueOf(intOrNull != null ? intOrNull.intValue() : 0));
        }
        ArrayList arrayList2 = arrayList;
        List<String> listSplit$default2 = StringsKt.split$default((CharSequence) b, new char[]{'.'}, false, 0, 6, (Object) null);
        ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default2, 10));
        for (String str2 : listSplit$default2) {
            StringBuilder sb2 = new StringBuilder();
            int length2 = str2.length();
            for (int i2 = 0; i2 < length2; i2++) {
                char cCharAt2 = str2.charAt(i2);
                if (Character.isDigit(cCharAt2)) {
                    sb2.append(cCharAt2);
                }
            }
            String string2 = sb2.toString();
            Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
            Integer intOrNull2 = StringsKt.toIntOrNull(string2);
            arrayList3.add(Integer.valueOf(intOrNull2 != null ? intOrNull2.intValue() : 0));
        }
        ArrayList arrayList4 = arrayList3;
        int iMax = Math.max(arrayList2.size(), arrayList4.size());
        for (int i3 = 0; i3 < iMax; i3++) {
            Integer num = (Integer) CollectionsKt.getOrNull(arrayList2, i3);
            int iIntValue = num != null ? num.intValue() : 0;
            Integer num2 = (Integer) CollectionsKt.getOrNull(arrayList4, i3);
            int iIntValue2 = iIntValue - (num2 != null ? num2.intValue() : 0);
            if (iIntValue2 != 0) {
                return iIntValue2;
            }
        }
        return 0;
    }
}
