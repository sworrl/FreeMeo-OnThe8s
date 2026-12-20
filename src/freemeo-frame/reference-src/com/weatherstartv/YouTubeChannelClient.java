package com.weatherstartv;

import android.content.Context;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.webkit.ProxyConfig;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: YouTubeChannelClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u000f\u0018\u0000 :2\u00020\u0001:\u0002:;B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006JI\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\t2\u0006\u0010\u0016\u001a\u00020\u00172*\u0010\u0018\u001a\u0016\u0012\u0012\b\u0001\u0012\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\u001a0\u0019\"\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\u001aH\u0002¢\u0006\u0002\u0010\u001bJ\n\u0010\u001c\u001a\u0004\u0018\u00010\tH\u0002J\u0010\u0010\u001d\u001a\u00020\u00142\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\u0010\u0010 \u001a\u00020!2\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0006\u0010\"\u001a\u00020\tJ\u0006\u0010#\u001a\u00020$J\u001a\u0010%\u001a\u00020\t2\u0006\u0010&\u001a\u00020\t2\b\b\u0002\u0010'\u001a\u00020$H\u0002J\b\u0010(\u001a\u00020\u001fH\u0002J\u0006\u0010)\u001a\u00020\u0014J\u0018\u0010*\u001a\u0004\u0018\u00010\u00142\u0006\u0010+\u001a\u00020\u00142\u0006\u0010,\u001a\u00020-J\u0006\u0010.\u001a\u00020\u0017J\u0018\u0010/\u001a\u00020!2\u0006\u0010+\u001a\u00020\u00142\u0006\u00100\u001a\u00020\u0014H\u0002J\u000e\u00101\u001a\u00020\t2\u0006\u0010,\u001a\u00020-J\u0018\u00102\u001a\u00020!2\u0006\u0010+\u001a\u00020\u00142\u0006\u0010,\u001a\u00020-H\u0002J\u0018\u00103\u001a\u00020!2\u0006\u0010+\u001a\u00020\u00142\u0006\u0010,\u001a\u00020-H\u0002J\u000e\u00104\u001a\u00020\t2\u0006\u0010,\u001a\u00020-J\u0010\u00105\u001a\u00020!2\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\u0010\u00106\u001a\u00020!2\u0006\u0010+\u001a\u00020\u0014H\u0002J\u0006\u00107\u001a\u00020\u0014J\u0010\u00108\u001a\u00020\u00142\u0006\u00109\u001a\u00020\u0014H\u0002R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\n\u001a\u0004\u0018\u00010\t2\b\u0010\b\u001a\u0004\u0018\u00010\t@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u001e\u0010\u000e\u001a\u00020\r2\u0006\u0010\b\u001a\u00020\r@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0011\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006<"}, d2 = {"Lcom/weatherstartv/YouTubeChannelClient;", "", "context", "Landroid/content/Context;", "dir", "Ljava/io/File;", "(Landroid/content/Context;Ljava/io/File;)V", "catalogFile", "<set-?>", "", "lastError", "getLastError", "()Ljava/lang/String;", "", "lastRefreshMs", "getLastRefreshMs", "()J", "quotaFile", "stateFile", LocationWatcher.SRC_API, "Lorg/json/JSONObject;", "path", "units", "", "params", "", "Lkotlin/Pair;", "(Ljava/lang/String;I[Lkotlin/Pair;)Lorg/json/JSONObject;", "apiKey", "catalogSummary", "catalog", "Lorg/json/JSONArray;", "chargeQuota", "", "consume", "hasApiKey", "", ProxyConfig.MATCH_HTTP, ImagesContract.URL, "lang", "loadCatalog", "loadState", "pickVideo", "state", "settings", "Lcom/weatherstartv/YouTubeChannelClient$Settings;", "quotaToday", "recordHistory", "channel", "refresh", "refreshViaApi", "refreshViaScrape", "repick", "saveCatalog", "saveState", NotificationCompat.CATEGORY_STATUS, "videoJson", "v", "Companion", "Settings", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class YouTubeChannelClient {
    private static final String API = "https://www.googleapis.com/youtube/v3";
    private static final long HISTORY_KEEP_MS = 5184000000L;
    private static final long HISTORY_MIN_GAP_MS = 3300000;
    public static final String KEY_API = "youtube_api_key";
    private static final int MAX_CATALOG_PAGES = 80;
    private static final int RECENT_PICKS = 25;
    private static final String TAG = "YouTubeChannel";
    private static final int TIMEOUT_MS = 12000;
    private static final String UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36";
    private final File catalogFile;
    private final Context context;
    private final File dir;
    private volatile String lastError;
    private volatile long lastRefreshMs;
    private final File quotaFile;
    private final File stateFile;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final TimeZone PACIFIC = TimeZone.getTimeZone("America/Los_Angeles");

    public final String getLastError() {
        return this.lastError;
    }

    public final long getLastRefreshMs() {
        return this.lastRefreshMs;
    }

    public YouTubeChannelClient(Context context, File dir) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(dir, "dir");
        this.context = context;
        this.dir = dir;
        this.stateFile = new File(dir, "channel.json");
        this.catalogFile = new File(dir, "catalog.json");
        this.quotaFile = new File(dir, "quota.json");
    }

    /* JADX INFO: compiled from: YouTubeChannelClient.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u0004J:\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\u00152\u0006\u0010\u0018\u001a\u00020\u00162\u001e\u0010\u0019\u001a\u001a\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00040\u001b0\u001aJ\u0010\u0010\u001c\u001a\u00020\u00042\b\b\u0002\u0010\u001d\u001a\u00020\u0006J\u0010\u0010\u001e\u001a\u00020\u00062\b\u0010\u001f\u001a\u0004\u0018\u00010\u0004J\u0010\u0010 \u001a\u00020\n2\b\u0010!\u001a\u0004\u0018\u00010\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082T¢\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n \r*\u0004\u0018\u00010\f0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\nX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/weatherstartv/YouTubeChannelClient$Companion;", "", "()V", "API", "", "HISTORY_KEEP_MS", "", "HISTORY_MIN_GAP_MS", "KEY_API", "MAX_CATALOG_PAGES", "", "PACIFIC", "Ljava/util/TimeZone;", "kotlin.jvm.PlatformType", "RECENT_PICKS", "TAG", "TIMEOUT_MS", "UA", "classify", "title", "mergeCatalog", "Lkotlin/Pair;", "Lorg/json/JSONArray;", "", "existing", "page", "", "Lkotlin/Triple;", "pacificDay", "nowMs", "parseCount", "text", "parseIsoDuration", "iso", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final String classify(String title) {
            Intrinsics.checkNotNullParameter(title, "title");
            String lowerCase = title.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            String str = lowerCase;
            if (StringsKt.contains$default((CharSequence) str, (CharSequence) "one hour, every frame", false, 2, (Object) null)) {
                return "hourly";
            }
            if (StringsKt.contains$default((CharSequence) str, (CharSequence) "every frame of the day", false, 2, (Object) null)) {
                return "daily";
            }
            return (StringsKt.contains$default((CharSequence) str, (CharSequence) "in seconds", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "sunrise", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "sunset", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "most alive hour", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "#shorts", false, 2, (Object) null) || StringsKt.split$default((CharSequence) str, new char[]{' ', Typography.middleDot, ':'}, false, 0, 6, (Object) null).contains("short")) ? "short" : "other";
        }

        public final int parseIsoDuration(String iso) {
            MatchResult matchResultFind$default;
            String str = iso;
            if (str == null || StringsKt.isBlank(str) || (matchResultFind$default = Regex.find$default(new Regex("^P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?)?$"), StringsKt.trim((CharSequence) str).toString(), 0, 2, null)) == null) {
                return 0;
            }
            MatchResult.Destructured destructured = matchResultFind$default.getDestructured();
            String str2 = destructured.getMatch().getGroupValues().get(1);
            String str3 = destructured.getMatch().getGroupValues().get(2);
            String str4 = destructured.getMatch().getGroupValues().get(3);
            String str5 = destructured.getMatch().getGroupValues().get(4);
            Integer intOrNull = StringsKt.toIntOrNull(str2);
            int iIntValue = (intOrNull != null ? intOrNull.intValue() : 0) * 86400;
            Integer intOrNull2 = StringsKt.toIntOrNull(str3);
            int iIntValue2 = iIntValue + ((intOrNull2 != null ? intOrNull2.intValue() : 0) * 3600);
            Integer intOrNull3 = StringsKt.toIntOrNull(str4);
            int iIntValue3 = iIntValue2 + ((intOrNull3 != null ? intOrNull3.intValue() : 0) * 60);
            Integer intOrNull4 = StringsKt.toIntOrNull(str5);
            return iIntValue3 + (intOrNull4 != null ? intOrNull4.intValue() : 0);
        }

        /* JADX WARN: Code duplicated, block: B:29:0x0095  */
        public final long parseCount(String text) {
            Double doubleOrNull;
            double d;
            String str = text;
            if (str == null || StringsKt.isBlank(str)) {
                return 0L;
            }
            String upperCase = StringsKt.replace$default(StringsKt.trim((CharSequence) str).toString(), ",", "", false, 4, (Object) null).toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            MatchResult matchResultFind$default = Regex.find$default(new Regex("^([0-9]+(?:\\.[0-9]+)?)\\s*([KMB])?$"), upperCase, 0, 2, null);
            if (matchResultFind$default == null || (doubleOrNull = StringsKt.toDoubleOrNull(matchResultFind$default.getGroupValues().get(1))) == null) {
                return 0L;
            }
            double dDoubleValue = doubleOrNull.doubleValue();
            String str2 = matchResultFind$default.getGroupValues().get(2);
            int iHashCode = str2.hashCode();
            if (iHashCode != 66) {
                if (iHashCode != 75) {
                    if (iHashCode == 77 && str2.equals("M")) {
                        d = 1000000.0d;
                    } else {
                        d = 1.0d;
                    }
                } else if (str2.equals("K")) {
                    d = 1000.0d;
                } else {
                    d = 1.0d;
                }
            } else if (str2.equals("B")) {
                d = 1.0E9d;
            } else {
                d = 1.0d;
            }
            return Math.round(dDoubleValue * d);
        }

        public final Pair<JSONArray, Boolean> mergeCatalog(JSONArray existing, List<Triple<String, String, String>> page) {
            Intrinsics.checkNotNullParameter(existing, "existing");
            Intrinsics.checkNotNullParameter(page, "page");
            HashSet hashSet = new HashSet(existing.length());
            int length = existing.length();
            for (int i = 0; i < length; i++) {
                HashSet hashSet2 = hashSet;
                JSONArray jSONArrayOptJSONArray = existing.optJSONArray(i);
                String strOptString = jSONArrayOptJSONArray != null ? jSONArrayOptJSONArray.optString(0) : null;
                if (strOptString != null) {
                    hashSet2.add(strOptString);
                }
            }
            JSONArray jSONArray = new JSONArray();
            boolean z = false;
            for (Triple<String, String, String> triple : page) {
                String strComponent1 = triple.component1();
                String strComponent2 = triple.component2();
                String strComponent3 = triple.component3();
                if (hashSet.contains(strComponent1)) {
                    z = true;
                } else {
                    hashSet.add(strComponent1);
                    jSONArray.put(new JSONArray().put(strComponent1).put(strComponent2).put(strComponent3));
                }
            }
            if (jSONArray.length() == 0) {
                return TuplesKt.to(existing, Boolean.valueOf(z));
            }
            int length2 = existing.length();
            for (int i2 = 0; i2 < length2; i2++) {
                jSONArray.put(existing.get(i2));
            }
            return TuplesKt.to(jSONArray, Boolean.valueOf(z));
        }

        public static /* synthetic */ String pacificDay$default(Companion companion, long j, int i, Object obj) {
            if ((i & 1) != 0) {
                j = System.currentTimeMillis();
            }
            return companion.pacificDay(j);
        }

        public final String pacificDay(long nowMs) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            simpleDateFormat.setTimeZone(YouTubeChannelClient.PACIFIC);
            String str = simpleDateFormat.format(new Date(nowMs));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
    }

    /* JADX INFO: compiled from: YouTubeChannelClient.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\"\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u000e\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B#\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0007HÆ\u0003J-\u0010\u0012\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00030\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007HÆ\u0001J\u0013\u0010\u0013\u001a\u00020\u00072\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/YouTubeChannelClient$Settings;", "", "channel", "", "kinds", "", "playVideo", "", "(Ljava/lang/String;Ljava/util/Set;Z)V", "getChannel", "()Ljava/lang/String;", "getKinds", "()Ljava/util/Set;", "getPlayVideo", "()Z", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Settings {
        private final String channel;
        private final Set<String> kinds;
        private final boolean playVideo;

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ Settings copy$default(Settings settings, String str, Set set, boolean z, int i, Object obj) {
            if ((i & 1) != 0) {
                str = settings.channel;
            }
            if ((i & 2) != 0) {
                set = settings.kinds;
            }
            if ((i & 4) != 0) {
                z = settings.playVideo;
            }
            return settings.copy(str, set, z);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getChannel() {
            return this.channel;
        }

        public final Set<String> component2() {
            return this.kinds;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final boolean getPlayVideo() {
            return this.playVideo;
        }

        public final Settings copy(String channel, Set<String> kinds, boolean playVideo) {
            Intrinsics.checkNotNullParameter(channel, "channel");
            Intrinsics.checkNotNullParameter(kinds, "kinds");
            return new Settings(channel, kinds, playVideo);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Settings)) {
                return false;
            }
            Settings settings = (Settings) other;
            return Intrinsics.areEqual(this.channel, settings.channel) && Intrinsics.areEqual(this.kinds, settings.kinds) && this.playVideo == settings.playVideo;
        }

        public final String getChannel() {
            return this.channel;
        }

        public final Set<String> getKinds() {
            return this.kinds;
        }

        public final boolean getPlayVideo() {
            return this.playVideo;
        }

        public int hashCode() {
            return (((this.channel.hashCode() * 31) + this.kinds.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.playVideo);
        }

        public String toString() {
            return "Settings(channel=" + this.channel + ", kinds=" + this.kinds + ", playVideo=" + this.playVideo + ')';
        }

        public Settings(String channel, Set<String> kinds, boolean z) {
            Intrinsics.checkNotNullParameter(channel, "channel");
            Intrinsics.checkNotNullParameter(kinds, "kinds");
            this.channel = channel;
            this.kinds = kinds;
            this.playVideo = z;
        }
    }

    private final String apiKey() {
        Object objM408constructorimpl;
        String string;
        try {
            Result.Companion companion = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(SecurePrefs.INSTANCE.getSecure(this.context, KEY_API));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        String str = (String) objM408constructorimpl;
        if (str == null || (string = StringsKt.trim((CharSequence) str).toString()) == null || string.length() <= 0) {
            return null;
        }
        return string;
    }

    public final boolean hasApiKey() {
        return apiKey() != null;
    }

    private final synchronized void chargeQuota(int units) {
        Object objM408constructorimpl;
        String strPacificDay$default = Companion.pacificDay$default(INSTANCE, 0L, 1, null);
        try {
            Result.Companion companion = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(FilesKt.readText$default(this.quotaFile, null, 1, null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        JSONObject jSONObject = new JSONObject();
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = jSONObject;
        }
        JSONObject jSONObject2 = (JSONObject) objM408constructorimpl;
        int iOptInt = Intrinsics.areEqual(jSONObject2.optString("day"), strPacificDay$default) ? jSONObject2.optInt("units") : 0;
        File parentFile = this.quotaFile.getParentFile();
        if (parentFile != null) {
            parentFile.mkdirs();
        }
        File file = this.quotaFile;
        String string = new JSONObject().put("day", strPacificDay$default).put("units", iOptInt + units).toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        FilesKt.writeText$default(file, string, null, 2, null);
    }

    public final int quotaToday() {
        Object objM408constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(FilesKt.readText$default(this.quotaFile, null, 1, null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        JSONObject jSONObject = (JSONObject) objM408constructorimpl;
        if (jSONObject != null && Intrinsics.areEqual(jSONObject.optString("day"), Companion.pacificDay$default(INSTANCE, 0L, 1, null))) {
            return jSONObject.optInt("units");
        }
        return 0;
    }

    static /* synthetic */ String http$default(YouTubeChannelClient youTubeChannelClient, String str, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        return youTubeChannelClient.http(str, z);
    }

    /* JADX WARN: Code duplicated, block: B:27:0x007b  */
    private final String http(String url, boolean lang) throws IOException {
        String text;
        Object objM408constructorimpl;
        URLConnection uRLConnectionOpenConnection = new URL(url).openConnection();
        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
        httpURLConnection.setConnectTimeout(TIMEOUT_MS);
        httpURLConnection.setReadTimeout(TIMEOUT_MS);
        httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, UA);
        if (lang) {
            httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT_LANGUAGE, "en-US,en;q=0.9");
            httpURLConnection.setRequestProperty(HttpHeaders.COOKIE, "CONSENT=YES+1; SOCS=CAI");
        }
        try {
            int responseCode = httpURLConnection.getResponseCode();
            InputStream errorStream = (200 > responseCode || responseCode >= 300) ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
            if (errorStream != null) {
                Reader inputStreamReader = new InputStreamReader(errorStream, Charsets.UTF_8);
                BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                try {
                    text = TextStreamsKt.readText(bufferedReader);
                    CloseableKt.closeFinally(bufferedReader, null);
                    if (text == null) {
                        text = "";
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
                text = "";
            }
            if (200 > responseCode || responseCode >= 300) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    YouTubeChannelClient youTubeChannelClient = this;
                    objM408constructorimpl = Result.m408constructorimpl(new JSONObject(text).getJSONObject("error").getString("message"));
                } catch (Throwable th3) {
                    Result.Companion companion2 = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th3));
                }
                String str = "HTTP " + responseCode;
                if (Result.m414isFailureimpl(objM408constructorimpl)) {
                    objM408constructorimpl = str;
                }
                String str2 = (String) objM408constructorimpl;
                Intrinsics.checkNotNull(str2);
                throw new IOException(new Regex("<[^>]+>").replace(str2, ""));
            }
            httpURLConnection.disconnect();
            return text;
        } catch (Throwable th4) {
            httpURLConnection.disconnect();
            throw th4;
        }
    }

    private final JSONObject api(String path, int units, Pair<String, String>... params) {
        String strApiKey = apiKey();
        if (strApiKey == null) {
            throw new IllegalStateException("no API key");
        }
        String strJoinToString$default = ArraysKt.joinToString$default(params, "&", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, new Function1<Pair<? extends String, ? extends String>, CharSequence>() { // from class: com.weatherstartv.YouTubeChannelClient$api$qs$1
            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final CharSequence invoke2(Pair<String, String> pair) {
                Intrinsics.checkNotNullParameter(pair, "<name for destructuring parameter 0>");
                return pair.component1() + '=' + URLEncoder.encode(pair.component2(), "UTF-8");
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Pair<? extends String, ? extends String> pair) {
                return invoke2((Pair<String, String>) pair);
            }
        }, 30, (Object) null);
        chargeQuota(units);
        return new JSONObject(http$default(this, "https://www.googleapis.com/youtube/v3/" + path + '?' + strJoinToString$default + "&key=" + strApiKey, false, 2, null));
    }

    public final synchronized JSONObject loadState() {
        Object objM408constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(FilesKt.readText$default(this.stateFile, null, 1, null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        JSONObject jSONObject = new JSONObject();
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = jSONObject;
        }
        return (JSONObject) objM408constructorimpl;
    }

    private final synchronized void saveState(JSONObject state) {
        this.dir.mkdirs();
        File file = this.stateFile;
        String string = state.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        FilesKt.writeText$default(file, string, null, 2, null);
    }

    private final JSONArray loadCatalog() {
        Object objM408constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONArray(FilesKt.readText$default(this.catalogFile, null, 1, null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        JSONArray jSONArray = new JSONArray();
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = jSONArray;
        }
        return (JSONArray) objM408constructorimpl;
    }

    private final void saveCatalog(JSONArray catalog) {
        this.dir.mkdirs();
        File file = this.catalogFile;
        String string = catalog.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        FilesKt.writeText$default(file, string, null, 2, null);
    }

    public final String refresh(Settings settings) throws JSONException {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(settings, "settings");
        JSONObject jSONObjectLoadState = loadState();
        try {
            if (apiKey() != null) {
                refreshViaApi(jSONObjectLoadState, settings);
            } else {
                refreshViaScrape(jSONObjectLoadState, settings);
            }
            this.lastError = null;
            jSONObjectLoadState.put("error", JSONObject.NULL);
        } catch (Exception e) {
            String message = e.getMessage();
            if (message == null) {
                message = e.getClass().getSimpleName();
            }
            Log.w(TAG, "refresh failed: " + message);
            this.lastError = message;
            jSONObjectLoadState.put("error", message);
            if (apiKey() != null && !jSONObjectLoadState.has("channel")) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    refreshViaScrape(jSONObjectLoadState, settings);
                    Result.m408constructorimpl(Unit.INSTANCE);
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.INSTANCE;
                    Result.m408constructorimpl(ResultKt.createFailure(th));
                }
            }
        }
        if (settings.getPlayVideo() && (jSONObjectLoadState.optJSONObject("video") == null || jSONObjectLoadState.optBoolean("video_consumed"))) {
            try {
                Result.Companion companion3 = Result.INSTANCE;
                YouTubeChannelClient youTubeChannelClient = this;
                objM408constructorimpl = Result.m408constructorimpl(pickVideo(jSONObjectLoadState, settings));
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th2));
            }
            Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
            if (thM411exceptionOrNullimpl != null) {
                Log.w(TAG, "pick failed: " + thM411exceptionOrNullimpl.getMessage());
            }
        }
        this.lastRefreshMs = System.currentTimeMillis();
        jSONObjectLoadState.put("fetched_at", this.lastRefreshMs);
        jSONObjectLoadState.put("quota_today", quotaToday());
        jSONObjectLoadState.put("has_api_key", apiKey() != null);
        jSONObjectLoadState.put("provider", PluginManager.PROVIDER_YOUTUBE);
        saveState(jSONObjectLoadState);
        String string = jSONObjectLoadState.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    private final void refreshViaApi(JSONObject state, Settings settings) throws JSONException, IOException {
        Object obj;
        String str;
        String str2;
        boolean z;
        int i;
        JSONArray jSONArray;
        String str3;
        JSONObject jSONObjectOptJSONObject;
        JSONObject jSONObjectOptJSONObject2;
        String str4 = "part";
        String str5 = "snippet,statistics,contentDetails";
        String str6 = "items";
        JSONArray jSONArrayOptJSONArray = api("channels", 1, TuplesKt.to("part", "snippet,statistics,contentDetails"), (!StringsKt.startsWith$default(settings.getChannel(), "UC", false, 2, (Object) null) || StringsKt.startsWith$default(settings.getChannel(), "@", false, 2, (Object) null)) ? TuplesKt.to("forHandle", StringsKt.removePrefix(settings.getChannel(), (CharSequence) "@")) : TuplesKt.to("id", settings.getChannel())).optJSONArray("items");
        JSONObject jSONObjectOptJSONObject3 = jSONArrayOptJSONArray != null ? jSONArrayOptJSONArray.optJSONObject(0) : null;
        if (jSONObjectOptJSONObject3 == null) {
            throw new IOException("channel not found: " + settings.getChannel());
        }
        String str7 = "snippet";
        JSONObject jSONObject = jSONObjectOptJSONObject3.getJSONObject("snippet");
        JSONObject jSONObject2 = jSONObjectOptJSONObject3.getJSONObject("statistics");
        JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject3.optJSONObject("contentDetails");
        Object objOptString = (jSONObjectOptJSONObject4 == null || (jSONObjectOptJSONObject2 = jSONObjectOptJSONObject4.optJSONObject("relatedPlaylists")) == null) ? null : jSONObjectOptJSONObject2.optString("uploads");
        if (objOptString == null) {
            StringBuilder sb = new StringBuilder("UU");
            String string = jSONObjectOptJSONObject3.getString("id");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            sb.append(StringsKt.removePrefix(string, (CharSequence) "UC"));
            objOptString = sb.toString();
        }
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("id", jSONObjectOptJSONObject3.getString("id"));
        jSONObject3.put("handle", jSONObject.optString("customUrl", settings.getChannel()));
        jSONObject3.put("title", jSONObject.optString("title"));
        jSONObject3.put("description", jSONObject.optString("description"));
        jSONObject3.put("published", jSONObject.optString("publishedAt"));
        jSONObject3.put("country", jSONObject.optString("country"));
        JSONObject jSONObjectOptJSONObject5 = jSONObject.optJSONObject("thumbnails");
        String strOptString = (jSONObjectOptJSONObject5 == null || (jSONObjectOptJSONObject = jSONObjectOptJSONObject5.optJSONObject("medium")) == null) ? null : jSONObjectOptJSONObject.optString(ImagesContract.URL);
        if (strOptString == null) {
            strOptString = "";
        } else {
            Intrinsics.checkNotNull(strOptString);
        }
        jSONObject3.put("avatar_url", strOptString);
        jSONObject3.put("subscribers", jSONObject2.optLong("subscriberCount"));
        jSONObject3.put("subscribers_hidden", jSONObject2.optBoolean("hiddenSubscriberCount"));
        jSONObject3.put("views", jSONObject2.optLong("viewCount"));
        jSONObject3.put("videos", jSONObject2.optLong("videoCount"));
        jSONObject3.put("uploads_playlist", objOptString);
        state.put("channel", jSONObject3);
        state.put("source", LocationWatcher.SRC_API);
        recordHistory(state, jSONObject3);
        String str8 = "catalog_playlist";
        boolean z2 = state.optBoolean("catalog_complete") && Intrinsics.areEqual(state.optString("catalog_playlist"), objOptString);
        JSONArray jSONArrayLoadCatalog = z2 ? loadCatalog() : new JSONArray();
        HashSet hashSet = new HashSet();
        int length = jSONArrayLoadCatalog.length();
        int i2 = 0;
        while (i2 < length) {
            hashSet.add(jSONArrayLoadCatalog.getJSONArray(i2).optString(0));
            i2++;
            length = length;
            str5 = str5;
            str8 = str8;
        }
        String str9 = str8;
        String str10 = str5;
        ArrayList arrayList = new ArrayList();
        int i3 = 0;
        String str11 = null;
        while (true) {
            if (i3 < 80) {
                str2 = str4;
                obj = objOptString;
                List listMutableListOf = CollectionsKt.mutableListOf(TuplesKt.to(str4, str7), TuplesKt.to("playlistId", objOptString), TuplesKt.to("maxResults", "50"));
                if (str11 != null) {
                    listMutableListOf.add(TuplesKt.to("pageToken", str11));
                }
                Pair[] pairArr = (Pair[]) listMutableListOf.toArray(new Pair[0]);
                JSONObject jSONObjectApi = api("playlistItems", 1, (Pair[]) Arrays.copyOf(pairArr, pairArr.length));
                int i4 = i3 + 1;
                JSONArray jSONArrayOptJSONArray2 = jSONObjectApi.optJSONArray(str6);
                if (jSONArrayOptJSONArray2 == null) {
                    jSONArrayOptJSONArray2 = new JSONArray();
                }
                int length2 = jSONArrayOptJSONArray2.length();
                int i5 = 0;
                boolean z3 = false;
                while (i5 < length2) {
                    int i6 = length2;
                    JSONObject jSONObjectOptJSONObject6 = jSONArrayOptJSONArray2.getJSONObject(i5).optJSONObject(str7);
                    if (jSONObjectOptJSONObject6 == null) {
                        jSONArray = jSONArrayOptJSONArray2;
                        str3 = str7;
                    } else {
                        jSONArray = jSONArrayOptJSONArray2;
                        JSONObject jSONObjectOptJSONObject7 = jSONObjectOptJSONObject6.optJSONObject("resourceId");
                        str3 = str7;
                        String strOptString2 = jSONObjectOptJSONObject7 != null ? jSONObjectOptJSONObject7.optString("videoId") : null;
                        if (strOptString2 == null) {
                            strOptString2 = "";
                        }
                        if (strOptString2.length() != 0) {
                            if (hashSet.contains(strOptString2)) {
                                str6 = str6;
                                z3 = true;
                            } else {
                                hashSet.add(strOptString2);
                                str6 = str6;
                                arrayList.add(new Triple(strOptString2, jSONObjectOptJSONObject6.optString("title"), jSONObjectOptJSONObject6.optString("publishedAt")));
                            }
                        }
                        i5++;
                        length2 = i6;
                        jSONArrayOptJSONArray2 = jSONArray;
                        str7 = str3;
                        hashSet = hashSet;
                        str6 = str6;
                    }
                    i5++;
                    length2 = i6;
                    jSONArrayOptJSONArray2 = jSONArray;
                    str7 = str3;
                    hashSet = hashSet;
                    str6 = str6;
                }
                str = str6;
                String str12 = str7;
                HashSet hashSet2 = hashSet;
                String strOptString3 = jSONObjectApi.optString("nextPageToken");
                Intrinsics.checkNotNull(strOptString3);
                str11 = strOptString3.length() > 0 ? strOptString3 : null;
                if (str11 == null) {
                    z = true;
                    break;
                } else if (!z3) {
                    str4 = str2;
                    objOptString = obj;
                    i3 = i4;
                    str7 = str12;
                    hashSet = hashSet2;
                    str6 = str;
                }
            } else {
                obj = objOptString;
                str = str6;
                str2 = str4;
            }
            z = false;
            break;
        }
        JSONArray first = INSTANCE.mergeCatalog(jSONArrayLoadCatalog, arrayList).getFirst();
        saveCatalog(first);
        if (z2 || !z) {
            i = 0;
            if (!z2) {
                state.put("catalog_complete", false);
            }
        } else {
            state.put("catalog_complete", true);
            state.put(str9, obj);
            i = 0;
        }
        state.put("catalog", catalogSummary(first));
        IntRange intRangeUntil = RangesKt.until(i, Math.min(6, first.length()));
        ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            arrayList2.add(first.getJSONArray(((IntIterator) it).nextInt()).getString(0));
        }
        ArrayList arrayList3 = arrayList2;
        if (!arrayList3.isEmpty()) {
            JSONObject jSONObjectApi2 = api("videos", 1, TuplesKt.to(str2, str10), TuplesKt.to("id", CollectionsKt.joinToString$default(arrayList3, ",", null, null, 0, null, null, 62, null)));
            HashMap map = new HashMap();
            JSONArray jSONArrayOptJSONArray3 = jSONObjectApi2.optJSONArray(str);
            if (jSONArrayOptJSONArray3 != null) {
                int length3 = jSONArrayOptJSONArray3.length();
                for (int i7 = 0; i7 < length3; i7++) {
                    String string2 = jSONArrayOptJSONArray3.getJSONObject(i7).getString("id");
                    Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                    JSONObject jSONObject4 = jSONArrayOptJSONArray3.getJSONObject(i7);
                    Intrinsics.checkNotNullExpressionValue(jSONObject4, "getJSONObject(...)");
                    map.put(string2, jSONObject4);
                }
            }
            JSONArray jSONArray2 = new JSONArray();
            Iterator it2 = arrayList3.iterator();
            while (it2.hasNext()) {
                JSONObject jSONObject5 = (JSONObject) map.get((String) it2.next());
                if (jSONObject5 != null) {
                    jSONArray2.put(videoJson(jSONObject5));
                }
            }
            state.put("recent", jSONArray2);
        }
    }

    private final JSONObject videoJson(JSONObject v) throws JSONException {
        JSONObject jSONObjectOptJSONObject = v.optJSONObject("snippet");
        if (jSONObjectOptJSONObject == null) {
            jSONObjectOptJSONObject = new JSONObject();
        }
        JSONObject jSONObjectOptJSONObject2 = v.optJSONObject("statistics");
        if (jSONObjectOptJSONObject2 == null) {
            jSONObjectOptJSONObject2 = new JSONObject();
        }
        String strOptString = jSONObjectOptJSONObject.optString("title");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("video_id", v.getString("id"));
        jSONObject.put("title", strOptString);
        Companion companion = INSTANCE;
        Intrinsics.checkNotNull(strOptString);
        jSONObject.put("kind", companion.classify(strOptString));
        jSONObject.put("published", jSONObjectOptJSONObject.optString("publishedAt"));
        jSONObject.put("views", jSONObjectOptJSONObject2.optLong("viewCount"));
        jSONObject.put("likes", jSONObjectOptJSONObject2.optLong("likeCount"));
        jSONObject.put("comments", jSONObjectOptJSONObject2.optLong("commentCount"));
        JSONObject jSONObjectOptJSONObject3 = v.optJSONObject("contentDetails");
        String strOptString2 = null;
        jSONObject.put("duration_s", companion.parseIsoDuration(jSONObjectOptJSONObject3 != null ? jSONObjectOptJSONObject3.optString("duration") : null));
        JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject.optJSONObject("thumbnails");
        if (jSONObjectOptJSONObject4 != null) {
            JSONObject jSONObjectOptJSONObject5 = jSONObjectOptJSONObject4.optJSONObject("medium");
            if (jSONObjectOptJSONObject5 == null && (jSONObjectOptJSONObject5 = jSONObjectOptJSONObject4.optJSONObject("high")) == null) {
                jSONObjectOptJSONObject5 = jSONObjectOptJSONObject4.optJSONObject("default");
            }
            if (jSONObjectOptJSONObject5 != null) {
                strOptString2 = jSONObjectOptJSONObject5.optString(ImagesContract.URL);
            }
        }
        if (strOptString2 == null) {
            strOptString2 = "https://img.youtube.com/vi/" + v.getString("id") + "/mqdefault.jpg";
        }
        jSONObject.put("thumbnail_url", strOptString2);
        return jSONObject;
    }

    /* JADX WARN: Code duplicated, block: B:48:0x015b  */
    private final void refreshViaScrape(JSONObject state, Settings settings) throws JSONException, IOException {
        List<String> groupValues;
        String str;
        String channel;
        String str2;
        String channel2;
        boolean z;
        Object objM408constructorimpl;
        List<String> groupValues2;
        List<String> groupValues3;
        List<String> groupValues4;
        List<String> groupValues5;
        String str3 = StringsKt.startsWith$default(settings.getChannel(), "@", false, 2, (Object) null) ? "https://www.youtube.com/" + settings.getChannel() : "https://www.youtube.com/channel/" + settings.getChannel();
        String strHttp = http(str3 + "/about", true);
        String strRefreshViaScrape$pick = refreshViaScrape$pick(strHttp, new Regex("\"([0-9][0-9.,]*\\s?[KMB]?) subscribers\""));
        String strRefreshViaScrape$pick2 = refreshViaScrape$pick(strHttp, new Regex("\"([0-9][0-9.,]*\\s?[KMB]?) videos\""));
        String strRefreshViaScrape$pick3 = refreshViaScrape$pick(strHttp, new Regex("\"([0-9][0-9,]*) views\""));
        String str4 = strHttp;
        MatchResult matchResultFind$default = Regex.find$default(new Regex("\"externalId\":\"(UC[\\w-]+)\""), str4, 0, 2, null);
        if (matchResultFind$default == null || (groupValues5 = matchResultFind$default.getGroupValues()) == null || (str = groupValues5.get(1)) == null) {
            MatchResult matchResultFind$default2 = Regex.find$default(new Regex("\"channelId\":\"(UC[\\w-]+)\""), str4, 0, 2, null);
            if (matchResultFind$default2 == null || (groupValues = matchResultFind$default2.getGroupValues()) == null) {
                throw new IOException("channel page gave no channel id");
            }
            str = groupValues.get(1);
        }
        MatchResult matchResultFind$default3 = Regex.find$default(new Regex("<meta property=\"og:title\" content=\"([^\"]*)\""), str4, 0, 2, null);
        if (matchResultFind$default3 == null || (groupValues4 = matchResultFind$default3.getGroupValues()) == null || (channel = groupValues4.get(1)) == null) {
            channel = settings.getChannel();
        }
        String str5 = channel;
        MatchResult matchResultFind$default4 = Regex.find$default(new Regex("<meta property=\"og:image\" content=\"([^\"]*)\""), str4, 0, 2, null);
        if (matchResultFind$default4 == null || (groupValues3 = matchResultFind$default4.getGroupValues()) == null || (str2 = groupValues3.get(1)) == null) {
            str2 = "";
        }
        MatchResult matchResultFind$default5 = Regex.find$default(new Regex("\"canonicalBaseUrl\":\"/(@[^\"/]+)\""), str4, 0, 2, null);
        if (matchResultFind$default5 == null || (groupValues2 = matchResultFind$default5.getGroupValues()) == null || (channel2 = groupValues2.get(1)) == null) {
            channel2 = settings.getChannel();
            if (!StringsKt.startsWith$default(channel2, "@", false, 2, (Object) null)) {
                channel2 = null;
            }
            if (channel2 == null) {
                channel2 = "";
            }
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("id", str);
        jSONObject.put("handle", channel2);
        jSONObject.put("title", StringsKt.replace$default(str5, "&amp;", "&", false, 4, (Object) null));
        jSONObject.put("avatar_url", str2);
        Companion companion = INSTANCE;
        jSONObject.put("subscribers", companion.parseCount(strRefreshViaScrape$pick));
        if (strRefreshViaScrape$pick == null) {
            z = false;
        } else if (new Regex("[KMB]").containsMatchIn(strRefreshViaScrape$pick)) {
            z = true;
        } else {
            z = false;
        }
        jSONObject.put("subscribers_approx", z);
        jSONObject.put("views", companion.parseCount(strRefreshViaScrape$pick3));
        jSONObject.put("videos", companion.parseCount(strRefreshViaScrape$pick2));
        jSONObject.put("uploads_playlist", "UU" + StringsKt.removePrefix(str, (CharSequence) "UC"));
        state.put("channel", jSONObject);
        state.put("source", "scrape");
        recordHistory(state, jSONObject);
        try {
            Result.Companion companion2 = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(http(str3 + "/videos", true));
        } catch (Throwable th) {
            Result.Companion companion3 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = "";
        }
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        String str6 = (String) objM408constructorimpl;
        Iterator it = Regex.findAll$default(new Regex("\"videoId\":\"([\\w-]{11})\""), str6, 0, 2, null).iterator();
        while (it.hasNext()) {
            linkedHashSet.add(((MatchResult) it.next()).getGroupValues().get(1));
        }
        HashMap map = new HashMap();
        for (MatchResult matchResult : Regex.findAll$default(new Regex("\"videoId\":\"([\\w-]{11})\".{0,600}?\"title\":\\{\"runs\":\\[\\{\"text\":\"((?:[^\"\\\\]|\\\\.)*)\""), str6, 0, 2, null)) {
            map.put(matchResult.getGroupValues().get(1), StringsKt.replace$default(StringsKt.replace$default(matchResult.getGroupValues().get(2), "\\u0026", "&", false, 4, (Object) null), "\\\"", "\"", false, 4, (Object) null));
        }
        if (!linkedHashSet.isEmpty()) {
            Companion companion4 = INSTANCE;
            JSONArray jSONArrayLoadCatalog = loadCatalog();
            LinkedHashSet<String> linkedHashSet2 = linkedHashSet;
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(linkedHashSet2, 10));
            for (String str7 : linkedHashSet2) {
                String str8 = (String) map.get(str7);
                if (str8 == null) {
                    str8 = "";
                }
                arrayList.add(new Triple(str7, str8, ""));
            }
            JSONArray jSONArrayComponent1 = companion4.mergeCatalog(jSONArrayLoadCatalog, arrayList).component1();
            saveCatalog(jSONArrayComponent1);
            state.put("catalog_complete", false);
            state.put("catalog", catalogSummary(jSONArrayComponent1));
            JSONArray jSONArray = new JSONArray();
            for (String str9 : CollectionsKt.take(linkedHashSet2, 6)) {
                JSONObject jSONObjectPut = new JSONObject().put("video_id", str9);
                String str10 = (String) map.get(str9);
                if (str10 == null) {
                    str10 = "";
                }
                JSONObject jSONObjectPut2 = jSONObjectPut.put("title", str10);
                Companion companion5 = INSTANCE;
                String str11 = (String) map.get(str9);
                if (str11 == null) {
                    str11 = "";
                }
                Intrinsics.checkNotNull(str11);
                jSONArray.put(jSONObjectPut2.put("kind", companion5.classify(str11)).put("thumbnail_url", "https://img.youtube.com/vi/" + str9 + "/mqdefault.jpg"));
            }
            state.put("recent", jSONArray);
        }
    }

    private static final String refreshViaScrape$pick(String str, Regex regex) {
        Object next = null;
        Iterator it = SequencesKt.map(Regex.findAll$default(regex, str, 0, 2, null), new Function1<MatchResult, String>() { // from class: com.weatherstartv.YouTubeChannelClient$refreshViaScrape$pick$1
            @Override // kotlin.jvm.functions.Function1
            public final String invoke(MatchResult it2) {
                Intrinsics.checkNotNullParameter(it2, "it");
                return it2.getGroupValues().get(1);
            }
        }).iterator();
        if (it.hasNext()) {
            next = it.next();
            if (it.hasNext()) {
                long count = INSTANCE.parseCount((String) next);
                do {
                    Object next2 = it.next();
                    long count2 = INSTANCE.parseCount((String) next2);
                    if (count < count2) {
                        next = next2;
                        count = count2;
                    }
                } while (it.hasNext());
            }
        }
        return (String) next;
    }

    private final JSONObject catalogSummary(JSONArray catalog) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        int length = catalog.length();
        for (int i = 0; i < length; i++) {
            Companion companion = INSTANCE;
            String strOptString = catalog.getJSONArray(i).optString(1);
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String strClassify = companion.classify(strOptString);
            jSONObject.put(strClassify, jSONObject.optInt(strClassify) + 1);
        }
        JSONObject jSONObjectPut = new JSONObject().put("size", catalog.length()).put("kinds", jSONObject).put("updated", System.currentTimeMillis());
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
        return jSONObjectPut;
    }

    private final void recordHistory(JSONObject state, JSONObject channel) throws JSONException {
        long jCurrentTimeMillis = System.currentTimeMillis();
        JSONArray jSONArrayOptJSONArray = state.optJSONArray("history");
        if (jSONArrayOptJSONArray == null) {
            jSONArrayOptJSONArray = new JSONArray();
        }
        JSONObject jSONObject = jSONArrayOptJSONArray.length() > 0 ? jSONArrayOptJSONArray.getJSONObject(jSONArrayOptJSONArray.length() - 1) : null;
        JSONObject jSONObjectPut = new JSONObject().put("t", jCurrentTimeMillis).put("subs", channel.optLong("subscribers")).put("views", channel.optLong("views")).put("videos", channel.optLong("videos"));
        if (jSONObject == null || jCurrentTimeMillis - jSONObject.optLong("t") >= HISTORY_MIN_GAP_MS) {
            jSONArrayOptJSONArray.put(jSONObjectPut);
        } else {
            jSONArrayOptJSONArray.put(jSONArrayOptJSONArray.length() - 1, jSONObjectPut);
        }
        JSONArray jSONArray = new JSONArray();
        int length = jSONArrayOptJSONArray.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
            if (jCurrentTimeMillis - jSONObject2.optLong("t") <= HISTORY_KEEP_MS) {
                jSONArray.put(jSONObject2);
            }
        }
        state.put("history", jSONArray);
        JSONObject jSONObject3 = new JSONObject();
        for (Pair pair : CollectionsKt.listOf((Object[]) new Pair[]{TuplesKt.to("day", 86400000L), TuplesKt.to("week", 604800000L)})) {
            String str = (String) pair.component1();
            JSONObject jSONObjectRecordHistory$at = recordHistory$at(jCurrentTimeMillis, jSONArray, ((Number) pair.component2()).longValue());
            if (jSONObjectRecordHistory$at != null) {
                jSONObject3.put("subs_" + str, jSONObjectPut.optLong("subs") - jSONObjectRecordHistory$at.optLong("subs"));
                jSONObject3.put("views_" + str, jSONObjectPut.optLong("views") - jSONObjectRecordHistory$at.optLong("views"));
                jSONObject3.put("videos_" + str, jSONObjectPut.optLong("videos") - jSONObjectRecordHistory$at.optLong("videos"));
                jCurrentTimeMillis = jCurrentTimeMillis;
            }
        }
        if (jSONArray.length() > 0) {
            jSONObject3.put("since", jSONArray.getJSONObject(0).optLong("t"));
        }
        state.put("deltas", jSONObject3);
    }

    private static final JSONObject recordHistory$at(long j, JSONArray jSONArray, long j2) throws JSONException {
        long j3 = j - j2;
        int length = jSONArray.length();
        JSONObject jSONObject = null;
        int i = 0;
        while (i < length) {
            JSONObject jSONObject2 = jSONArray.getJSONObject(i);
            if (jSONObject2.optLong("t") > j3) {
                break;
            }
            i++;
            jSONObject = jSONObject2;
        }
        return jSONObject;
    }

    /* JADX WARN: Code duplicated, block: B:24:0x0088 A[Catch: all -> 0x02ab, TryCatch #0 {, blocks: (B:3:0x0001, B:8:0x0018, B:10:0x0020, B:11:0x0025, B:13:0x0032, B:14:0x003f, B:17:0x004c, B:19:0x006c, B:21:0x0076, B:27:0x0098, B:24:0x0088, B:26:0x0092, B:28:0x009b, B:30:0x00a1, B:32:0x00a8, B:33:0x00b5, B:48:0x018a, B:50:0x0190, B:66:0x0259, B:68:0x025f, B:69:0x0279, B:71:0x0281, B:72:0x028b, B:73:0x028e, B:75:0x0296, B:76:0x029a, B:65:0x024f, B:47:0x0180, B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247, B:35:0x0128, B:37:0x014f, B:40:0x0157, B:41:0x0164, B:43:0x016a, B:44:0x0178), top: B:82:0x0001, inners: #1, #2 }] */
    /* JADX WARN: Code duplicated, block: B:26:0x0092 A[Catch: all -> 0x02ab, TryCatch #0 {, blocks: (B:3:0x0001, B:8:0x0018, B:10:0x0020, B:11:0x0025, B:13:0x0032, B:14:0x003f, B:17:0x004c, B:19:0x006c, B:21:0x0076, B:27:0x0098, B:24:0x0088, B:26:0x0092, B:28:0x009b, B:30:0x00a1, B:32:0x00a8, B:33:0x00b5, B:48:0x018a, B:50:0x0190, B:66:0x0259, B:68:0x025f, B:69:0x0279, B:71:0x0281, B:72:0x028b, B:73:0x028e, B:75:0x0296, B:76:0x029a, B:65:0x024f, B:47:0x0180, B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247, B:35:0x0128, B:37:0x014f, B:40:0x0157, B:41:0x0164, B:43:0x016a, B:44:0x0178), top: B:82:0x0001, inners: #1, #2 }] */
    /* JADX WARN: Code duplicated, block: B:58:0x0218 A[Catch: all -> 0x024e, TryCatch #1 {all -> 0x024e, blocks: (B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247), top: B:84:0x01aa, outer: #0 }] */
    /* JADX WARN: Code duplicated, block: B:61:0x0231 A[Catch: all -> 0x024e, TryCatch #1 {all -> 0x024e, blocks: (B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247), top: B:84:0x01aa, outer: #0 }] */
    /* JADX WARN: Code duplicated, block: B:68:0x025f A[Catch: all -> 0x02ab, TryCatch #0 {, blocks: (B:3:0x0001, B:8:0x0018, B:10:0x0020, B:11:0x0025, B:13:0x0032, B:14:0x003f, B:17:0x004c, B:19:0x006c, B:21:0x0076, B:27:0x0098, B:24:0x0088, B:26:0x0092, B:28:0x009b, B:30:0x00a1, B:32:0x00a8, B:33:0x00b5, B:48:0x018a, B:50:0x0190, B:66:0x0259, B:68:0x025f, B:69:0x0279, B:71:0x0281, B:72:0x028b, B:73:0x028e, B:75:0x0296, B:76:0x029a, B:65:0x024f, B:47:0x0180, B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247, B:35:0x0128, B:37:0x014f, B:40:0x0157, B:41:0x0164, B:43:0x016a, B:44:0x0178), top: B:82:0x0001, inners: #1, #2 }] */
    /* JADX WARN: Code duplicated, block: B:71:0x0281 A[Catch: all -> 0x02ab, TryCatch #0 {, blocks: (B:3:0x0001, B:8:0x0018, B:10:0x0020, B:11:0x0025, B:13:0x0032, B:14:0x003f, B:17:0x004c, B:19:0x006c, B:21:0x0076, B:27:0x0098, B:24:0x0088, B:26:0x0092, B:28:0x009b, B:30:0x00a1, B:32:0x00a8, B:33:0x00b5, B:48:0x018a, B:50:0x0190, B:66:0x0259, B:68:0x025f, B:69:0x0279, B:71:0x0281, B:72:0x028b, B:73:0x028e, B:75:0x0296, B:76:0x029a, B:65:0x024f, B:47:0x0180, B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247, B:35:0x0128, B:37:0x014f, B:40:0x0157, B:41:0x0164, B:43:0x016a, B:44:0x0178), top: B:82:0x0001, inners: #1, #2 }] */
    /* JADX WARN: Code duplicated, block: B:75:0x0296 A[Catch: all -> 0x02ab, LOOP:3: B:73:0x028e->B:75:0x0296, LOOP_END, TryCatch #0 {, blocks: (B:3:0x0001, B:8:0x0018, B:10:0x0020, B:11:0x0025, B:13:0x0032, B:14:0x003f, B:17:0x004c, B:19:0x006c, B:21:0x0076, B:27:0x0098, B:24:0x0088, B:26:0x0092, B:28:0x009b, B:30:0x00a1, B:32:0x00a8, B:33:0x00b5, B:48:0x018a, B:50:0x0190, B:66:0x0259, B:68:0x025f, B:69:0x0279, B:71:0x0281, B:72:0x028b, B:73:0x028e, B:75:0x0296, B:76:0x029a, B:65:0x024f, B:47:0x0180, B:51:0x01aa, B:55:0x01ff, B:56:0x0205, B:58:0x0218, B:59:0x0223, B:61:0x0231, B:62:0x0247, B:35:0x0128, B:37:0x014f, B:40:0x0157, B:41:0x0164, B:43:0x016a, B:44:0x0178), top: B:82:0x0001, inners: #1, #2 }] */
    /* JADX WARN: Code duplicated, block: B:92:0x0098 A[SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:68:0x025f, please report this as an issue */
    public final synchronized JSONObject pickVideo(JSONObject state, Settings settings) {
        Object objM408constructorimpl;
        Object objM408constructorimpl2;
        Throwable thM411exceptionOrNullimpl;
        JSONObject jSONObject;
        double dOptDouble;
        double dOptDouble2;
        String strOptString;
        Intrinsics.checkNotNullParameter(state, "state");
        Intrinsics.checkNotNullParameter(settings, "settings");
        JSONArray jSONArrayLoadCatalog = loadCatalog();
        if (jSONArrayLoadCatalog.length() == 0) {
            return null;
        }
        JSONArray jSONArrayOptJSONArray = state.optJSONArray("recent_picks");
        if (jSONArrayOptJSONArray == null) {
            jSONArrayOptJSONArray = new JSONArray();
        }
        HashSet hashSet = new HashSet();
        int length = jSONArrayOptJSONArray.length();
        for (int i = 0; i < length; i++) {
            hashSet.add(jSONArrayOptJSONArray.optString(i));
        }
        ArrayList arrayList = new ArrayList();
        int length2 = jSONArrayLoadCatalog.length();
        for (int i2 = 0; i2 < length2; i2++) {
            JSONArray jSONArray = jSONArrayLoadCatalog.getJSONArray(i2);
            Companion companion = INSTANCE;
            String strOptString2 = jSONArray.optString(1);
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            String strClassify = companion.classify(strOptString2);
            if ((!settings.getKinds().isEmpty()) && !settings.getKinds().contains(strClassify)) {
                String strOptString3 = jSONArray.optString(1);
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                if (strOptString3.length() <= 0) {
                    if (!hashSet.contains(jSONArray.getString(0))) {
                        arrayList.add(jSONArray);
                    }
                }
            } else if (!hashSet.contains(jSONArray.getString(0))) {
                arrayList.add(jSONArray);
            }
        }
        if (arrayList.isEmpty()) {
            int length3 = jSONArrayLoadCatalog.length();
            for (int i3 = 0; i3 < length3; i3++) {
                arrayList.add(jSONArrayLoadCatalog.getJSONArray(i3));
            }
        }
        Object obj = arrayList.get(new Random().nextInt(arrayList.size()));
        Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
        JSONArray jSONArray2 = (JSONArray) obj;
        String string = jSONArray2.getString(0);
        JSONObject jSONObjectPut = new JSONObject().put("video_id", string).put("title", jSONArray2.optString(1));
        Companion companion2 = INSTANCE;
        String strOptString4 = jSONArray2.optString(1);
        Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
        JSONObject jSONObjectPut2 = jSONObjectPut.put("kind", companion2.classify(strOptString4)).put("published", jSONArray2.optString(2)).put("thumbnail_url", "https://img.youtube.com/vi/" + string + "/hqdefault.jpg");
        if (apiKey() != null) {
            try {
                Result.Companion companion3 = Result.INSTANCE;
                YouTubeChannelClient youTubeChannelClient = this;
                JSONArray jSONArrayOptJSONArray2 = api("videos", 1, TuplesKt.to("part", "snippet,statistics,contentDetails"), TuplesKt.to("id", string)).optJSONArray("items");
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray2 != null ? jSONArrayOptJSONArray2.optJSONObject(0) : null;
                if (jSONObjectOptJSONObject != null) {
                    JSONObject jSONObjectVideoJson = videoJson(jSONObjectOptJSONObject);
                    Iterator<String> itKeys = jSONObjectVideoJson.keys();
                    Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
                    while (itKeys.hasNext()) {
                        String next = itKeys.next();
                        jSONObjectPut2.put(next, jSONObjectVideoJson.get(next));
                    }
                }
                objM408constructorimpl = Result.m408constructorimpl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion4 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            Throwable thM411exceptionOrNullimpl2 = Result.m411exceptionOrNullimpl(objM408constructorimpl);
            if (thM411exceptionOrNullimpl2 != null) {
                Log.w(TAG, "video details failed: " + thM411exceptionOrNullimpl2.getMessage());
            }
            try {
                Result.Companion companion5 = Result.INSTANCE;
                YouTubeChannelClient youTubeChannelClient2 = this;
                StringBuilder sb = new StringBuilder();
                sb.append("https://www.youtube.com/oembed?url=");
                sb.append(URLEncoder.encode("https://www.youtube.com/watch?v=" + string, "UTF-8"));
                sb.append("&format=json");
                jSONObject = new JSONObject(http$default(this, sb.toString(), false, 2, null));
                dOptDouble = jSONObject.optDouble("width", 16.0d);
                dOptDouble2 = jSONObject.optDouble("height", 9.0d);
                if (dOptDouble > 0.0d && dOptDouble2 > 0.0d) {
                    jSONObjectPut2.put("aspect", dOptDouble / dOptDouble2);
                }
                strOptString = jSONObjectPut2.optString("title");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                if (strOptString.length() == 0) {
                    jSONObjectPut2.put("title", jSONObject.optString("title"));
                }
                if (Intrinsics.areEqual(jSONObjectPut2.optString("kind"), "other")) {
                    Companion companion6 = INSTANCE;
                    String strOptString5 = jSONObjectPut2.optString("title");
                    Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                    jSONObjectPut2.put("kind", companion6.classify(strOptString5));
                }
                objM408constructorimpl2 = Result.m408constructorimpl(Unit.INSTANCE);
            } catch (Throwable th2) {
                Result.Companion companion7 = Result.INSTANCE;
                objM408constructorimpl2 = Result.m408constructorimpl(ResultKt.createFailure(th2));
            }
            thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl2);
            if (thM411exceptionOrNullimpl != null) {
                Log.d(TAG, "oembed failed: " + thM411exceptionOrNullimpl.getMessage());
            }
            if (!jSONObjectPut2.has("aspect")) {
                jSONObjectPut2.put("aspect", 1.7777777777777777d);
            }
            jSONArrayOptJSONArray.put(string);
            while (jSONArrayOptJSONArray.length() > 25) {
                jSONArrayOptJSONArray.remove(0);
            }
            state.put("recent_picks", jSONArrayOptJSONArray);
            state.put("video", jSONObjectPut2);
            state.put("video_consumed", false);
            return jSONObjectPut2;
        }
        Result.Companion companion8 = Result.INSTANCE;
        YouTubeChannelClient youTubeChannelClient3 = this;
        StringBuilder sb2 = new StringBuilder();
        sb2.append("https://www.youtube.com/oembed?url=");
        sb2.append(URLEncoder.encode("https://www.youtube.com/watch?v=" + string, "UTF-8"));
        sb2.append("&format=json");
        jSONObject = new JSONObject(http$default(this, sb2.toString(), false, 2, null));
        dOptDouble = jSONObject.optDouble("width", 16.0d);
        dOptDouble2 = jSONObject.optDouble("height", 9.0d);
        if (dOptDouble > 0.0d) {
            jSONObjectPut2.put("aspect", dOptDouble / dOptDouble2);
        }
        strOptString = jSONObjectPut2.optString("title");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        if (strOptString.length() == 0) {
            jSONObjectPut2.put("title", jSONObject.optString("title"));
        }
        if (Intrinsics.areEqual(jSONObjectPut2.optString("kind"), "other")) {
            Companion companion9 = INSTANCE;
            String strOptString6 = jSONObjectPut2.optString("title");
            Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
            jSONObjectPut2.put("kind", companion9.classify(strOptString6));
        }
        objM408constructorimpl2 = Result.m408constructorimpl(Unit.INSTANCE);
        thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl2);
        if (thM411exceptionOrNullimpl != null) {
            Log.d(TAG, "oembed failed: " + thM411exceptionOrNullimpl.getMessage());
        }
        if (!jSONObjectPut2.has("aspect")) {
            jSONObjectPut2.put("aspect", 1.7777777777777777d);
        }
        jSONArrayOptJSONArray.put(string);
        while (jSONArrayOptJSONArray.length() > 25) {
            jSONArrayOptJSONArray.remove(0);
        }
        state.put("recent_picks", jSONArrayOptJSONArray);
        state.put("video", jSONObjectPut2);
        state.put("video_consumed", false);
        return jSONObjectPut2;
        throw th;
    }

    public final synchronized String consume() {
        String string;
        JSONObject jSONObjectLoadState = loadState();
        jSONObjectLoadState.put("video_consumed", true);
        saveState(jSONObjectLoadState);
        string = jSONObjectLoadState.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    public final String repick(Settings settings) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(settings, "settings");
        JSONObject jSONObjectLoadState = loadState();
        try {
            Result.Companion companion = Result.INSTANCE;
            YouTubeChannelClient youTubeChannelClient = this;
            objM408constructorimpl = Result.m408constructorimpl(pickVideo(jSONObjectLoadState, settings));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
        if (thM411exceptionOrNullimpl != null) {
            Log.w(TAG, "repick failed: " + thM411exceptionOrNullimpl.getMessage());
        }
        saveState(jSONObjectLoadState);
        String string = jSONObjectLoadState.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    public final JSONObject status() throws JSONException {
        JSONObject jSONObjectLoadState = loadState();
        JSONObject jSONObjectOptJSONObject = jSONObjectLoadState.optJSONObject("channel");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("hasApiKey", apiKey() != null);
        jSONObject.put("source", jSONObjectLoadState.optString("source", ""));
        jSONObject.put("quotaToday", quotaToday());
        JSONObject jSONObjectOptJSONObject2 = jSONObjectLoadState.optJSONObject("catalog");
        jSONObject.put("catalogSize", jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optInt("size") : 0);
        JSONArray jSONArrayOptJSONArray = jSONObjectLoadState.optJSONArray("history");
        jSONObject.put("historyPoints", jSONArrayOptJSONArray != null ? jSONArrayOptJSONArray.length() : 0);
        jSONObject.put("fetchedAt", jSONObjectLoadState.optLong("fetched_at"));
        String strOptString = this.lastError;
        if (strOptString == null) {
            strOptString = jSONObjectLoadState.optString("error", "");
            Intrinsics.checkNotNull(strOptString);
            if (strOptString.length() <= 0 || Intrinsics.areEqual(strOptString, "null")) {
                strOptString = null;
            }
        }
        jSONObject.put("lastError", strOptString);
        if (jSONObjectOptJSONObject != null) {
            jSONObject.put("channel", jSONObjectOptJSONObject.optString("title"));
            jSONObject.put("subscribers", jSONObjectOptJSONObject.optLong("subscribers"));
            jSONObject.put("views", jSONObjectOptJSONObject.optLong("views"));
            jSONObject.put("videos", jSONObjectOptJSONObject.optLong("videos"));
        }
        JSONObject jSONObjectOptJSONObject3 = jSONObjectLoadState.optJSONObject("video");
        if (jSONObjectOptJSONObject3 != null) {
            Intrinsics.checkNotNull(jSONObjectOptJSONObject3);
            jSONObject.put("nextVideo", new JSONObject().put("id", jSONObjectOptJSONObject3.optString("video_id")).put("title", jSONObjectOptJSONObject3.optString("title")).put("kind", jSONObjectOptJSONObject3.optString("kind")).put("duration_s", jSONObjectOptJSONObject3.optInt("duration_s")));
        }
        return jSONObject;
    }
}
