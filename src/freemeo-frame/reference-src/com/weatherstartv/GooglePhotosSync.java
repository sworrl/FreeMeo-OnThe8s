package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.exifinterface.media.ExifInterface;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: GooglePhotosSync.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0083\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\b*\u0001\n\u0018\u0000 C2\u00020\u0001:\u0003CDEB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0018\u0010&\u001a\u00020\u001f2\u0006\u0010'\u001a\u00020(2\u0006\u0010)\u001a\u00020\u001aH\u0002J\u0016\u0010*\u001a\b\u0012\u0004\u0012\u00020(0+2\u0006\u0010,\u001a\u00020\u0018H\u0002J\u0010\u0010-\u001a\u00020\u00182\u0006\u0010'\u001a\u00020(H\u0002J\u0010\u0010.\u001a\u00020/2\u0006\u00100\u001a\u00020\u0018H\u0002J\u0014\u00101\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u00180\u0017H\u0002J\b\u00102\u001a\u00020/H\u0002J\u0006\u00103\u001a\u00020\rJ\b\u00104\u001a\u00020/H\u0002J\u001f\u00105\u001a\u00020/2\b\u00106\u001a\u0004\u0018\u00010\r2\b\u00107\u001a\u0004\u0018\u00010\u001f¢\u0006\u0002\u00108J\u0018\u00109\u001a\u00020/2\u0006\u0010:\u001a\u00020\u001a2\u0006\u0010;\u001a\u00020\u0018H\u0002J\u0006\u0010<\u001a\u00020/J\u0006\u0010=\u001a\u00020>J\u0006\u0010?\u001a\u00020/J\b\u0010@\u001a\u00020/H\u0002J\u000e\u0010A\u001a\u00020\u001f2\u0006\u0010B\u001a\u00020\u0018R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000bR\u0011\u0010\f\u001a\u00020\r8F¢\u0006\u0006\u001a\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0012\u001a\u00020\u00138F¢\u0006\u0006\u001a\u0004\b\u0014\u0010\u0015R\u001a\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u00180\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u001b\u001a\n \u001d*\u0004\u0018\u00010\u001c0\u001cX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u001e\u001a\u00020\u001f8F¢\u0006\u0006\u001a\u0004\b \u0010!R\u0011\u0010\"\u001a\u00020#¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%¨\u0006F"}, d2 = {"Lcom/weatherstartv/GooglePhotosSync;", "", "context", "Landroid/content/Context;", "photos", "Lcom/weatherstartv/GooglePhotosService;", "auth", "Lcom/weatherstartv/GooglePhotosAuthService;", "(Landroid/content/Context;Lcom/weatherstartv/GooglePhotosService;Lcom/weatherstartv/GooglePhotosAuthService;)V", "autoCheck", "com/weatherstartv/GooglePhotosSync$autoCheck$1", "Lcom/weatherstartv/GooglePhotosSync$autoCheck$1;", "autoHours", "", "getAutoHours", "()I", "handler", "Landroid/os/Handler;", "lastRunMs", "", "getLastRunMs", "()J", "manifest", "", "", "manifestFile", "Ljava/io/File;", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "pruneRemoved", "", "getPruneRemoved", "()Z", "state", "Lcom/weatherstartv/GooglePhotosSync$State;", "getState", "()Lcom/weatherstartv/GooglePhotosSync$State;", "download", "item", "Lcom/weatherstartv/GooglePhotosSync$SyncItem;", "target", "fetchAlbumItems", "", "albumId", "fileNameFor", "finish", "", NotificationCompat.CATEGORY_MESSAGE, "loadManifest", "maybeAutoSync", "mirroredCount", "saveManifest", "setSchedule", "hours", "prune", "(Ljava/lang/Integer;Ljava/lang/Boolean;)V", "stampDate", "file", "creationTime", "start", NotificationCompat.CATEGORY_STATUS, "Lorg/json/JSONObject;", "stop", "sync", "syncAsync", "reason", "Companion", "State", "SyncItem", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GooglePhotosSync {
    private static final String API_BASE = "https://photoslibrary.googleapis.com/v1";
    private static final long CHECK_INTERVAL_MS = 1800000;
    public static final String KEY_AUTO_HOURS = "google_sync_hours";
    public static final String KEY_LAST_RUN = "google_sync_last_run";
    public static final String KEY_PRUNE = "google_sync_prune";
    private static final String MANIFEST = "google_mirror.json";
    private static final String PREFIX = "gp_";
    private static final String RENDITION = "=w2560-h1600";
    private static final String TAG = "GooglePhotosSync";
    private final GooglePhotosAuthService auth;
    private final GooglePhotosSync$autoCheck$1 autoCheck;
    private final Context context;
    private final Handler handler;
    private final Map<String, String> manifest;
    private final File manifestFile;
    private final GooglePhotosService photos;
    private final SharedPreferences prefs;
    private final State state;

    /* JADX INFO: compiled from: GooglePhotosSync.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u000e\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\b\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u0006\"\u0004\b\u000b\u0010\bR\u001a\u0010\f\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0012\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u000f\"\u0004\b\u0014\u0010\u0011R\u001a\u0010\u0015\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u000f\"\u0004\b\u0017\u0010\u0011R\u001a\u0010\u0018\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u0006\"\u0004\b\u001a\u0010\bR\u001a\u0010\u001b\u001a\u00020\u001cX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u001e\"\u0004\b\u001f\u0010 R\u001a\u0010!\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\"\u0010\u0006\"\u0004\b#\u0010\b¨\u0006$"}, d2 = {"Lcom/weatherstartv/GooglePhotosSync$State;", "", "()V", "done", "", "getDone", "()I", "setDone", "(I)V", "failed", "getFailed", "setFailed", "lastReason", "", "getLastReason", "()Ljava/lang/String;", "setLastReason", "(Ljava/lang/String;)V", "lastResult", "getLastResult", "setLastResult", "phase", "getPhase", "setPhase", "pruned", "getPruned", "setPruned", "running", "", "getRunning", "()Z", "setRunning", "(Z)V", "total", "getTotal", "setTotal", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class State {
        private volatile int done;
        private volatile int failed;
        private volatile int pruned;
        private volatile boolean running;
        private volatile int total;
        private volatile String phase = "idle";
        private volatile String lastResult = "";
        private volatile String lastReason = "";

        public final int getDone() {
            return this.done;
        }

        public final int getFailed() {
            return this.failed;
        }

        public final String getLastReason() {
            return this.lastReason;
        }

        public final String getLastResult() {
            return this.lastResult;
        }

        public final String getPhase() {
            return this.phase;
        }

        public final int getPruned() {
            return this.pruned;
        }

        public final boolean getRunning() {
            return this.running;
        }

        public final int getTotal() {
            return this.total;
        }

        public final void setDone(int i) {
            this.done = i;
        }

        public final void setFailed(int i) {
            this.failed = i;
        }

        public final void setLastReason(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.lastReason = str;
        }

        public final void setLastResult(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.lastResult = str;
        }

        public final void setPhase(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.phase = str;
        }

        public final void setPruned(int i) {
            this.pruned = i;
        }

        public final void setRunning(boolean z) {
            this.running = z;
        }

        public final void setTotal(int i) {
            this.total = i;
        }
    }

    public final State getState() {
        return this.state;
    }

    /* JADX WARN: Type inference failed for: r2v3, types: [com.weatherstartv.GooglePhotosSync$autoCheck$1] */
    public GooglePhotosSync(Context context, GooglePhotosService photos, GooglePhotosAuthService auth) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(photos, "photos");
        Intrinsics.checkNotNullParameter(auth, "auth");
        this.context = context;
        this.photos = photos;
        this.auth = auth;
        this.state = new State();
        this.prefs = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        this.handler = new Handler(Looper.getMainLooper());
        this.manifestFile = new File(context.getFilesDir(), MANIFEST);
        this.manifest = loadManifest();
        this.autoCheck = new Runnable() { // from class: com.weatherstartv.GooglePhotosSync$autoCheck$1
            @Override // java.lang.Runnable
            public void run() {
                this.this$0.maybeAutoSync();
                this.this$0.handler.postDelayed(this, 1800000L);
            }
        };
    }

    /* JADX INFO: compiled from: GooglePhotosSync.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J1\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/GooglePhotosSync$SyncItem;", "", "id", "", "baseUrl", "mimeType", "creationTime", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getBaseUrl", "()Ljava/lang/String;", "getCreationTime", "getId", "getMimeType", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class SyncItem {
        private final String baseUrl;
        private final String creationTime;
        private final String id;
        private final String mimeType;

        public static /* synthetic */ SyncItem copy$default(SyncItem syncItem, String str, String str2, String str3, String str4, int i, Object obj) {
            if ((i & 1) != 0) {
                str = syncItem.id;
            }
            if ((i & 2) != 0) {
                str2 = syncItem.baseUrl;
            }
            if ((i & 4) != 0) {
                str3 = syncItem.mimeType;
            }
            if ((i & 8) != 0) {
                str4 = syncItem.creationTime;
            }
            return syncItem.copy(str, str2, str3, str4);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getBaseUrl() {
            return this.baseUrl;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getMimeType() {
            return this.mimeType;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getCreationTime() {
            return this.creationTime;
        }

        public final SyncItem copy(String id, String baseUrl, String mimeType, String creationTime) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(baseUrl, "baseUrl");
            Intrinsics.checkNotNullParameter(mimeType, "mimeType");
            Intrinsics.checkNotNullParameter(creationTime, "creationTime");
            return new SyncItem(id, baseUrl, mimeType, creationTime);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof SyncItem)) {
                return false;
            }
            SyncItem syncItem = (SyncItem) other;
            return Intrinsics.areEqual(this.id, syncItem.id) && Intrinsics.areEqual(this.baseUrl, syncItem.baseUrl) && Intrinsics.areEqual(this.mimeType, syncItem.mimeType) && Intrinsics.areEqual(this.creationTime, syncItem.creationTime);
        }

        public final String getBaseUrl() {
            return this.baseUrl;
        }

        public final String getCreationTime() {
            return this.creationTime;
        }

        public final String getId() {
            return this.id;
        }

        public final String getMimeType() {
            return this.mimeType;
        }

        public int hashCode() {
            return (((((this.id.hashCode() * 31) + this.baseUrl.hashCode()) * 31) + this.mimeType.hashCode()) * 31) + this.creationTime.hashCode();
        }

        public String toString() {
            return "SyncItem(id=" + this.id + ", baseUrl=" + this.baseUrl + ", mimeType=" + this.mimeType + ", creationTime=" + this.creationTime + ')';
        }

        public SyncItem(String id, String baseUrl, String mimeType, String creationTime) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(baseUrl, "baseUrl");
            Intrinsics.checkNotNullParameter(mimeType, "mimeType");
            Intrinsics.checkNotNullParameter(creationTime, "creationTime");
            this.id = id;
            this.baseUrl = baseUrl;
            this.mimeType = mimeType;
            this.creationTime = creationTime;
        }
    }

    public final int getAutoHours() {
        Integer intOrNull;
        String string = this.prefs.getString(KEY_AUTO_HOURS, "6");
        if (string == null || (intOrNull = StringsKt.toIntOrNull(string)) == null) {
            return 6;
        }
        return intOrNull.intValue();
    }

    public final boolean getPruneRemoved() {
        String string = this.prefs.getString(KEY_PRUNE, "true");
        if (string == null) {
            string = "true";
        }
        return Intrinsics.areEqual(string, "true");
    }

    public final long getLastRunMs() {
        return this.prefs.getLong(KEY_LAST_RUN, 0L);
    }

    public final int mirroredCount() {
        return this.manifest.size();
    }

    public final void start() {
        this.photos.setMirroredIds(CollectionsKt.toSet(this.manifest.keySet()));
        this.handler.postDelayed(this.autoCheck, 120000L);
    }

    public final void stop() {
        this.handler.removeCallbacks(this.autoCheck);
    }

    public final void setSchedule(Integer hours, Boolean prune) {
        SharedPreferences.Editor editorEdit = this.prefs.edit();
        if (hours != null) {
            editorEdit.putString(KEY_AUTO_HOURS, String.valueOf(RangesKt.coerceIn(hours.intValue(), 0, 168)));
        }
        if (prune != null) {
            editorEdit.putString(KEY_PRUNE, prune.toString());
        }
        editorEdit.apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void maybeAutoSync() {
        int autoHours = getAutoHours();
        if (autoHours <= 0 || !this.auth.isAuthenticated() || System.currentTimeMillis() - getLastRunMs() < ((long) autoHours) * 3600000) {
            return;
        }
        syncAsync(DebugKt.DEBUG_PROPERTY_VALUE_AUTO);
    }

    public final boolean syncAsync(String reason) {
        Intrinsics.checkNotNullParameter(reason, "reason");
        if (this.state.getRunning()) {
            return false;
        }
        this.state.setRunning(true);
        this.state.setLastReason(reason);
        new Thread(new Runnable() { // from class: com.weatherstartv.GooglePhotosSync$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                GooglePhotosSync.syncAsync$lambda$0(this.f$0);
            }
        }).start();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncAsync$lambda$0(GooglePhotosSync this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            this$0.sync();
        } finally {
            this$0.state.setRunning(false);
        }
    }

    private final void sync() throws Throwable {
        this.state.setPhase("starting");
        this.state.setTotal(0);
        this.state.setDone(0);
        this.state.setFailed(0);
        this.state.setPruned(0);
        if (!this.auth.isAuthenticated()) {
            finish("Not signed in to Google Photos");
            return;
        }
        List<String> listSelectedGoogleAlbumIds = this.photos.selectedGoogleAlbumIds();
        if (listSelectedGoogleAlbumIds.isEmpty()) {
            finish("No albums selected — pick albums first");
            return;
        }
        this.state.setPhase("listing");
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<String> it = listSelectedGoogleAlbumIds.iterator();
        while (it.hasNext()) {
            for (SyncItem syncItem : fetchAlbumItems(it.next())) {
                linkedHashMap.put(syncItem.getId(), syncItem);
            }
        }
        if (linkedHashMap.isEmpty() && this.state.getFailed() > 0) {
            finish("Album listing failed");
            return;
        }
        File file = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
        file.mkdirs();
        Collection collectionValues = linkedHashMap.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        ArrayList arrayList = new ArrayList();
        for (Object obj : collectionValues) {
            String str = this.manifest.get(((SyncItem) obj).getId());
            if (str == null || !new File(file, str).exists()) {
                arrayList.add(obj);
            }
        }
        ArrayList<SyncItem> arrayList2 = arrayList;
        this.state.setTotal(arrayList2.size());
        this.state.setPhase("downloading");
        Log.i(TAG, "Sync (" + this.state.getLastReason() + "): " + linkedHashMap.size() + " in albums, " + arrayList2.size() + " new");
        for (SyncItem syncItem2 : arrayList2) {
            Intrinsics.checkNotNull(syncItem2);
            String strFileNameFor = fileNameFor(syncItem2);
            File file2 = new File(file, strFileNameFor);
            if (download(syncItem2, file2)) {
                stampDate(file2, syncItem2.getCreationTime());
                this.manifest.put(syncItem2.getId(), strFileNameFor);
                State state = this.state;
                state.setDone(state.getDone() + 1);
                if (this.state.getDone() % 10 == 0) {
                    saveManifest();
                }
            } else {
                State state2 = this.state;
                state2.setFailed(state2.getFailed() + 1);
            }
        }
        if (getPruneRemoved()) {
            this.state.setPhase("pruning");
            Set<String> setKeySet = this.manifest.keySet();
            ArrayList arrayList3 = new ArrayList();
            for (Object obj2 : setKeySet) {
                if (!linkedHashMap.containsKey((String) obj2)) {
                    arrayList3.add(obj2);
                }
            }
            Iterator it2 = arrayList3.iterator();
            while (it2.hasNext()) {
                String strRemove = this.manifest.remove((String) it2.next());
                if (strRemove != null) {
                    if (new File(file, strRemove).delete()) {
                        State state3 = this.state;
                        state3.setPruned(state3.getPruned() + 1);
                    }
                    new File(file, StringsKt.substringBeforeLast$default(strRemove, '.', (String) null, 2, (Object) null) + ".gps").delete();
                }
            }
        }
        saveManifest();
        this.photos.setMirroredIds(CollectionsKt.toSet(this.manifest.keySet()));
        this.prefs.edit().putLong(KEY_LAST_RUN, System.currentTimeMillis()).apply();
        this.photos.invalidateCatalog();
        try {
            Result.Companion companion = Result.INSTANCE;
            GooglePhotosSync googlePhotosSync = this;
            Result.m408constructorimpl(Boolean.valueOf(this.photos.refreshMediaItems()));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        finish("Synced " + this.state.getDone() + " new, " + this.state.getFailed() + " failed, " + this.state.getPruned() + " pruned; " + this.manifest.size() + " mirrored");
    }

    private final void finish(String msg) {
        this.state.setPhase("idle");
        this.state.setLastResult(msg);
        Log.i(TAG, msg);
    }

    private final List<SyncItem> fetchAlbumItems(String albumId) {
        String str = "getString(...)";
        String validAccessToken = this.auth.getValidAccessToken();
        if (validAccessToken == null) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        Throwable th = null;
        String str2 = null;
        while (true) {
            try {
                JSONObject jSONObjectPut = new JSONObject().put("albumId", albumId).put("pageSize", 100);
                if (str2 != null) {
                    jSONObjectPut.put("pageToken", str2);
                }
                URLConnection uRLConnectionOpenConnection = new URL("https://photoslibrary.googleapis.com/v1/mediaItems:search").openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setConnectTimeout(15000);
                httpURLConnection.setReadTimeout(30000);
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setRequestProperty(HttpHeaders.AUTHORIZATION, "Bearer " + validAccessToken);
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
                OutputStream outputStream = httpURLConnection.getOutputStream();
                try {
                    String string = jSONObjectPut.toString();
                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                    byte[] bytes = string.getBytes(Charsets.UTF_8);
                    Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                    outputStream.write(bytes);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStream, th);
                    int responseCode = httpURLConnection.getResponseCode();
                    if (responseCode != 200) {
                        Log.w(TAG, "mediaItems:search HTTP " + responseCode + " for album " + albumId);
                        State state = this.state;
                        state.setFailed(state.getFailed() + 1);
                        httpURLConnection.disconnect();
                        break;
                    }
                    InputStream inputStream = httpURLConnection.getInputStream();
                    Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                    Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                    BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                    try {
                        String text = TextStreamsKt.readText(bufferedReader);
                        CloseableKt.closeFinally(bufferedReader, th);
                        JSONObject jSONObject = new JSONObject(text);
                        httpURLConnection.disconnect();
                        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("mediaItems");
                        if (jSONArrayOptJSONArray == null) {
                            jSONArrayOptJSONArray = new JSONArray();
                        }
                        int length = jSONArrayOptJSONArray.length();
                        boolean z = false;
                        int i = 0;
                        while (true) {
                            String str3 = "";
                            if (i >= length) {
                                break;
                            }
                            JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                            String strOptString = jSONObject2.optString("mimeType", "");
                            Intrinsics.checkNotNull(strOptString);
                            String str4 = validAccessToken;
                            if (StringsKt.startsWith$default(strOptString, "image/", z, 2, (Object) th)) {
                                ArrayList arrayList2 = arrayList;
                                String string2 = jSONObject2.getString("id");
                                Intrinsics.checkNotNullExpressionValue(string2, str);
                                String string3 = jSONObject2.getString("baseUrl");
                                Intrinsics.checkNotNullExpressionValue(string3, str);
                                JSONObject jSONObjectOptJSONObject = jSONObject2.optJSONObject("mediaMetadata");
                                String strOptString2 = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optString("creationTime", "") : null;
                                if (strOptString2 != null) {
                                    str3 = strOptString2;
                                }
                                arrayList2.add(new SyncItem(string2, string3, strOptString, str3));
                            }
                            i++;
                            validAccessToken = str4;
                            str = str;
                            th = null;
                            z = false;
                        }
                        String str5 = str;
                        String str6 = validAccessToken;
                        String strOptString3 = jSONObject.optString("nextPageToken", "");
                        if (strOptString3.length() == 0) {
                            strOptString3 = null;
                        }
                        str2 = strOptString3;
                        if (str2 == null) {
                            break;
                        }
                        validAccessToken = str6;
                        str = str5;
                        th = null;
                    } catch (Throwable th2) {
                        try {
                            throw th2;
                        } catch (Throwable th3) {
                            CloseableKt.closeFinally(bufferedReader, th2);
                            throw th3;
                        }
                    }
                } catch (Throwable th4) {
                    try {
                        throw th4;
                    } catch (Throwable th5) {
                        CloseableKt.closeFinally(outputStream, th4);
                        throw th5;
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Album " + albumId + " listing failed: " + e.getMessage());
                State state2 = this.state;
                state2.setFailed(state2.getFailed() + 1);
            }
        }
        return arrayList;
    }

    private final boolean download(SyncItem item, File target) {
        File file = new File(target.getParentFile(), target.getName() + ".part");
        try {
            URLConnection uRLConnectionOpenConnection = new URL(item.getBaseUrl() + RENDITION).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(60000);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/9.5.2");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                Log.w(TAG, "Download HTTP " + responseCode + " for " + item.getId());
                httpURLConnection.disconnect();
                return false;
            }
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
                    if (file.length() >= PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                        return file.renameTo(target);
                    }
                    file.delete();
                    return false;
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
            Log.w(TAG, "Download failed for " + item.getId() + ": " + e.getMessage());
            file.delete();
            return false;
        }
    }

    private final void stampDate(File file, String creationTime) throws Throwable {
        Object objM408constructorimpl;
        if (StringsKt.isBlank(creationTime)) {
            return;
        }
        try {
            ExifInterface exifInterface = new ExifInterface(file.getAbsolutePath());
            String attribute = exifInterface.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
            if (attribute == null || StringsKt.isBlank(attribute)) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    GooglePhotosSync googlePhotosSync = this;
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                    objM408constructorimpl = Result.m408constructorimpl(simpleDateFormat.parse(StringsKt.take(creationTime, 19)));
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
                }
                if (Result.m414isFailureimpl(objM408constructorimpl)) {
                    objM408constructorimpl = null;
                }
                Date date = (Date) objM408constructorimpl;
                if (date == null) {
                    return;
                }
                String str = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).format(date);
                exifInterface.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, str);
                exifInterface.setAttribute(ExifInterface.TAG_DATETIME, str);
                exifInterface.saveAttributes();
                file.setLastModified(date.getTime());
            }
        } catch (Exception e) {
            Log.d(TAG, "EXIF stamp skipped for " + file.getName() + ": " + e.getMessage());
        }
    }

    private final String fileNameFor(SyncItem item) throws NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
        byte[] bytes = item.getId().getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bArrDigest = messageDigest.digest(bytes);
        Intrinsics.checkNotNull(bArrDigest);
        String strTake = StringsKt.take(ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.GooglePhotosSync$fileNameFor$hash$1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null), 16);
        String str = "png";
        if (!StringsKt.contains$default((CharSequence) item.getMimeType(), (CharSequence) "png", false, 2, (Object) null)) {
            str = "webp";
            if (!StringsKt.contains$default((CharSequence) item.getMimeType(), (CharSequence) "webp", false, 2, (Object) null)) {
                str = "gif";
                if (!StringsKt.contains$default((CharSequence) item.getMimeType(), (CharSequence) "gif", false, 2, (Object) null)) {
                    str = "jpg";
                }
            }
        }
        return PREFIX + strTake + '.' + str;
    }

    private final Map<String, String> loadManifest() {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        try {
            if (this.manifestFile.exists()) {
                JSONObject jSONObject = new JSONObject(FilesKt.readText$default(this.manifestFile, null, 1, null));
                Iterator<String> itKeys = jSONObject.keys();
                Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    Intrinsics.checkNotNull(next);
                    String string = jSONObject.getString(next);
                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                    linkedHashMap.put(next, string);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Manifest unreadable, starting fresh: " + e.getMessage());
        }
        return linkedHashMap;
    }

    private final synchronized void saveManifest() {
        try {
            JSONObject jSONObject = new JSONObject();
            for (Map.Entry<String, String> entry : this.manifest.entrySet()) {
                jSONObject.put(entry.getKey(), entry.getValue());
            }
            File file = this.manifestFile;
            String string = jSONObject.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            FilesKt.writeText$default(file, string, null, 2, null);
        } catch (Exception e) {
            Log.w(TAG, "Manifest save failed: " + e.getMessage());
        }
    }

    public final JSONObject status() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("authenticated", this.auth.isAuthenticated());
        jSONObject.put("running", this.state.getRunning());
        jSONObject.put("phase", this.state.getPhase());
        jSONObject.put("total", this.state.getTotal());
        jSONObject.put("done", this.state.getDone());
        jSONObject.put("failed", this.state.getFailed());
        jSONObject.put("pruned", this.state.getPruned());
        jSONObject.put("lastResult", this.state.getLastResult());
        jSONObject.put("lastReason", this.state.getLastReason());
        jSONObject.put("lastRun", getLastRunMs());
        jSONObject.put("mirrored", this.manifest.size());
        jSONObject.put("autoHours", getAutoHours());
        jSONObject.put("prune", getPruneRemoved());
        jSONObject.put("selectedAlbumIds", new JSONArray((Collection) this.photos.selectedGoogleAlbumIds()));
        jSONObject.put("selectedSummary", this.photos.selectedGoogleAlbumSummary());
        return jSONObject;
    }
}
