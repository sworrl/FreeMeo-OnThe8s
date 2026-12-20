package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.text.util.LocalePreferences;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: VocalLocalService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000¢\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0018\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0012\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 n2\u00020\u0001:\u0002noB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u00106\u001a\u00020$H\u0002J\u001c\u00107\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u00108\u001a\u00020\u00122\u0006\u00109\u001a\u00020\u0012J\u0016\u0010:\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010;\u001a\u00020\u0012H\u0002J\u0016\u0010<\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010=\u001a\u00020\u0012H\u0002J\u0016\u0010>\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010=\u001a\u00020\u0012H\u0002J\u0016\u0010?\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010=\u001a\u00020\u0012H\u0002J\u0016\u0010@\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010;\u001a\u00020\u0012H\u0002J\u0016\u0010A\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010=\u001a\u00020\u0012H\u0002J(\u0010B\u001a\u00020$2\u0006\u0010C\u001a\u00020\u00122\u0006\u0010D\u001a\u00020\u00122\u0010\b\u0002\u0010E\u001a\n\u0012\u0004\u0012\u00020$\u0018\u00010#J\u0010\u0010F\u001a\u00020\u00122\u0006\u0010C\u001a\u00020\u0012H\u0002J\u0006\u0010G\u001a\u00020$J\u0010\u0010H\u001a\u00020\u00122\u0006\u0010;\u001a\u00020\u0012H\u0002J\u0010\u0010I\u001a\u00020\u00122\u0006\u0010J\u001a\u00020\u0012H\u0002J\u0014\u0010K\u001a\u00020!2\f\u0010L\u001a\b\u0012\u0004\u0012\u00020\u00120\u001aJ\u0014\u0010M\u001a\u00020N2\f\u0010L\u001a\b\u0012\u0004\u0012\u00020\u00120\u001aJ\b\u0010O\u001a\u00020$H\u0002J\u0012\u0010P\u001a\u0004\u0018\u00010\u00122\u0006\u0010;\u001a\u00020\u0012H\u0002J\b\u0010Q\u001a\u0004\u0018\u00010\u0012J\u0012\u0010R\u001a\u0004\u0018\u00010\n2\u0006\u0010;\u001a\u00020\u0012H\u0002J\u0006\u0010S\u001a\u00020!J\u0014\u0010T\u001a\u00020\u001f2\f\u0010L\u001a\b\u0012\u0004\u0012\u00020\u00120\u001aJ\u0006\u0010U\u001a\u00020\u001fJ\u0014\u0010V\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010W\u001a\u00020\u0012J\u0012\u0010X\u001a\u0004\u0018\u00010\n2\u0006\u0010;\u001a\u00020\u0012H\u0002J\u000e\u0010Y\u001a\u00020Z2\u0006\u0010W\u001a\u00020\u0012J\u0010\u0010[\u001a\u00020\u00122\u0006\u0010W\u001a\u00020\u0012H\u0002J\u0012\u0010\\\u001a\u0004\u0018\u00010\u00122\u0006\u0010]\u001a\u00020\u0012H\u0002J\b\u0010^\u001a\u00020$H\u0002J\b\u0010_\u001a\u00020$H\u0002J\u0016\u0010`\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010;\u001a\u00020\u0012H\u0002J\u001a\u0010a\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\f\u0010L\u001a\b\u0012\u0004\u0012\u00020\u00120\u001aJ&\u0010b\u001a\u00020$2\u000e\u0010c\u001a\n\u0012\u0004\u0012\u00020$\u0018\u00010#2\u000e\u0010E\u001a\n\u0012\u0004\u0012\u00020$\u0018\u00010#J\u000e\u0010d\u001a\u00020$2\u0006\u0010e\u001a\u000205J\u0014\u0010f\u001a\u00020$2\f\u0010L\u001a\b\u0012\u0004\u0012\u00020\u00120\u001aJ\u0016\u0010g\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u0006\u0010=\u001a\u00020\u0012H\u0002J\u0006\u0010h\u001a\u00020NJ\u0006\u0010i\u001a\u00020$J2\u0010j\u001a\u00020$2\f\u0010k\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\u001c\b\u0002\u0010l\u001a\u0016\u0012\u0004\u0012\u00020!\u0012\u0004\u0012\u00020!\u0012\u0004\u0012\u00020$\u0018\u00010mR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\n0\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0013\u001a\u00020\u00122\u0006\u0010\u0011\u001a\u00020\u0012@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u001e\u0010\u0017\u001a\u00020\u00162\u0006\u0010\u0011\u001a\u00020\u0016@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R*\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a2\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00120\u001a@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020!X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\"\u001a\n\u0012\u0004\u0012\u00020$\u0018\u00010#X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010%\u001a\n\u0012\u0004\u0012\u00020$\u0018\u00010#X\u0082\u000e¢\u0006\u0002\n\u0000R6\u0010&\u001a*\u0012\u0004\u0012\u00020\u0012\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00120\f0'j\u0014\u0012\u0004\u0012\u00020\u0012\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00120\f`(X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010+\u001a\n -*\u0004\u0018\u00010,0,X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010.\u001a\u00020\u001f8BX\u0082\u0004¢\u0006\u0006\u001a\u0004\b/\u00100R\u000e\u00101\u001a\u000202X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u000205X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006p"}, d2 = {"Lcom/weatherstartv/VocalLocalService;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "audioFocusRequest", "Landroid/media/AudioFocusRequest;", "audioManager", "Landroid/media/AudioManager;", "cacheDir", "Ljava/io/File;", "clipQueue", "", "currentPlayer", "Landroid/media/MediaPlayer;", "handler", "Landroid/os/Handler;", "<set-?>", "", "lastPlaybackMode", "getLastPlaybackMode", "()Ljava/lang/String;", "", "lastSpokenAt", "getLastSpokenAt", "()J", "", "lastSpokenKeys", "getLastSpokenKeys", "()Ljava/util/List;", "lexiconLoaded", "", "maxLexiconWords", "", "onDoneCallback", "Lkotlin/Function0;", "", "onStartCallback", "phraseLexicon", "Ljava/util/LinkedHashMap;", "Lkotlin/collections/LinkedHashMap;", "playLock", "playing", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "stitchEnabled", "getStitchEnabled", "()Z", "stitcher", "Lcom/weatherstartv/VoiceStitcher;", "stitching", "volume", "", "abandonAudioFocus", "buildAlmanac", "sunrise", "sunset", "buildAlternateKeys", "key", "buildAqiAlternates", "slug", "buildCityAlternates", "buildConditionAlternates", "buildFallbackSequence", "buildForecastBodyAlternates", "cacheLocalCity", "city", "state", "onDone", "cityToKey", "clearCache", "clipTranscript", "conditionToKey", "condition", "countAvailableClips", "clipKeys", "describe", "Lorg/json/JSONObject;", "ensureLexiconLoaded", "findStoredClipKey", "getApiBase", "getCachedClip", "getCachedClipCount", "hasAnyClip", "isAvailable", "lexiconClipKeysForText", "text", "loadClipFile", "matchLexicon", "Lcom/weatherstartv/VocalLocalService$LexiconMatch;", "normalizeSpeechText", "pickLexiconKey", "phrase", "playNextClip", "requestAudioFocus", "resolveClipKeySequence", "resolvePlayableClipKeys", "setCallbacks", "onStart", "setVolume", "vol", "speakClips", "spellSlug", NotificationCompat.CATEGORY_STATUS, "stop", "syncClips", "manifest", "progressCallback", "Lkotlin/Function2;", "Companion", "LexiconMatch", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VocalLocalService {
    private static final String CACHE_DIR = "voice_clips";
    private static final String CLIP_EXTENSION = ".mp3";
    private static final long CLIP_GAP_MS = 80;
    private static final int DOWNLOAD_TIMEOUT = 5000;
    public static final double MIN_LEXICON_COVERAGE = 0.6d;
    private static final String PREFS = "vocal_local";
    private static final int STITCH_GAP_MS = 90;
    private static final String TAG = "VocalLocal";
    private AudioFocusRequest audioFocusRequest;
    private final AudioManager audioManager;
    private final File cacheDir;
    private List<File> clipQueue;
    private final Context context;
    private MediaPlayer currentPlayer;
    private final Handler handler;
    private volatile String lastPlaybackMode;
    private volatile long lastSpokenAt;
    private volatile List<String> lastSpokenKeys;
    private volatile boolean lexiconLoaded;
    private int maxLexiconWords;
    private Function0<Unit> onDoneCallback;
    private Function0<Unit> onStartCallback;
    private final LinkedHashMap<String, List<String>> phraseLexicon;
    private volatile boolean playLock;
    private volatile boolean playing;
    private final SharedPreferences prefs;
    private final VoiceStitcher stitcher;
    private volatile boolean stitching;
    private float volume;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final Map<String, String> STATE_NAMES = MapsKt.mapOf(TuplesKt.to("AL", "Alabama"), TuplesKt.to("AK", "Alaska"), TuplesKt.to("AZ", "Arizona"), TuplesKt.to("AR", "Arkansas"), TuplesKt.to("CA", "California"), TuplesKt.to("CO", "Colorado"), TuplesKt.to("CT", "Connecticut"), TuplesKt.to("DE", "Delaware"), TuplesKt.to("FL", "Florida"), TuplesKt.to("GA", "Georgia"), TuplesKt.to("HI", "Hawaii"), TuplesKt.to("ID", "Idaho"), TuplesKt.to("IL", "Illinois"), TuplesKt.to("IN", "Indiana"), TuplesKt.to("IA", "Iowa"), TuplesKt.to("KS", "Kansas"), TuplesKt.to("KY", "Kentucky"), TuplesKt.to("LA", "Louisiana"), TuplesKt.to("ME", "Maine"), TuplesKt.to("MD", "Maryland"), TuplesKt.to("MA", "Massachusetts"), TuplesKt.to("MI", "Michigan"), TuplesKt.to("MN", "Minnesota"), TuplesKt.to("MS", "Mississippi"), TuplesKt.to("MO", "Missouri"), TuplesKt.to("MT", "Montana"), TuplesKt.to("NE", "Nebraska"), TuplesKt.to("NV", "Nevada"), TuplesKt.to("NH", "New Hampshire"), TuplesKt.to("NJ", "New Jersey"), TuplesKt.to("NM", "New Mexico"), TuplesKt.to("NY", "New York"), TuplesKt.to("NC", "North Carolina"), TuplesKt.to("ND", "North Dakota"), TuplesKt.to("OH", "Ohio"), TuplesKt.to("OK", "Oklahoma"), TuplesKt.to("OR", "Oregon"), TuplesKt.to("PA", "Pennsylvania"), TuplesKt.to("RI", "Rhode Island"), TuplesKt.to("SC", "South Carolina"), TuplesKt.to("SD", "South Dakota"), TuplesKt.to("TN", "Tennessee"), TuplesKt.to("TX", "Texas"), TuplesKt.to("UT", "Utah"), TuplesKt.to("VT", "Vermont"), TuplesKt.to("VA", "Virginia"), TuplesKt.to("WA", "Washington"), TuplesKt.to("WV", "West Virginia"), TuplesKt.to("WI", "Wisconsin"), TuplesKt.to("WY", "Wyoming"), TuplesKt.to("DC", "the District of Columbia"), TuplesKt.to("PR", "Puerto Rico"));

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestAudioFocus$lambda$46(int i) {
    }

    public final String getLastPlaybackMode() {
        return this.lastPlaybackMode;
    }

    public final long getLastSpokenAt() {
        return this.lastSpokenAt;
    }

    public final List<String> getLastSpokenKeys() {
        return this.lastSpokenKeys;
    }

    public final void setCallbacks(Function0<Unit> onStart, Function0<Unit> onDone) {
        this.onStartCallback = onStart;
        this.onDoneCallback = onDone;
    }

    public VocalLocalService(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS, 0);
        File file = new File(context.getFilesDir(), CACHE_DIR);
        this.cacheDir = file;
        this.handler = new Handler(Looper.getMainLooper());
        Object systemService = context.getSystemService("audio");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        this.audioManager = (AudioManager) systemService;
        this.clipQueue = new ArrayList();
        this.volume = 1.0f;
        this.phraseLexicon = new LinkedHashMap<>();
        this.maxLexiconWords = 1;
        this.stitcher = new VoiceStitcher();
        this.lastSpokenKeys = CollectionsKt.emptyList();
        this.lastPlaybackMode = "";
        file.mkdirs();
    }

    /* JADX INFO: compiled from: VocalLocalService.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\b\u0007\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0013\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u001d\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00040\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0011\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/weatherstartv/VocalLocalService$Companion;", "", "()V", "CACHE_DIR", "", "CLIP_EXTENSION", "CLIP_GAP_MS", "", "DOWNLOAD_TIMEOUT", "", "MIN_LEXICON_COVERAGE", "", "PREFS", "STATE_NAMES", "", "getSTATE_NAMES", "()Ljava/util/Map;", "STITCH_GAP_MS", "TAG", "stateSlug", "state", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final Map<String, String> getSTATE_NAMES() {
            return VocalLocalService.STATE_NAMES;
        }

        public final String stateSlug(String state) {
            Intrinsics.checkNotNullParameter(state, "state");
            Map<String, String> state_names = getSTATE_NAMES();
            String upperCase = StringsKt.trim((CharSequence) state).toString().toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            String str = state_names.get(upperCase);
            if (str != null) {
                state = str;
            }
            String lowerCase = state.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            return StringsKt.trim(new Regex("[^a-z0-9]+").replace(StringsKt.trim((CharSequence) StringsKt.replace$default(lowerCase, "the ", "", false, 4, (Object) null)).toString(), "_"), '_');
        }
    }

    private final boolean getStitchEnabled() {
        return !Intrinsics.areEqual(this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("voice_stitch", "1"), "0");
    }

    public final boolean isAvailable() {
        File[] fileArrListFiles;
        try {
            String[] list = this.context.getAssets().list("voice/transition");
            if (list == null) {
                list = new String[0];
            }
            return true ^ (list.length == 0);
        } catch (Exception unused) {
            return this.cacheDir.exists() && (fileArrListFiles = this.cacheDir.listFiles()) != null && fileArrListFiles.length > 10;
        }
    }

    public final String getApiBase() {
        if (SecurePrefs.INSTANCE.getSecure(this.context, "ote_api_key") == null && this.context.getSharedPreferences("music_api", 0).getString("api_key", null) == null) {
            return null;
        }
        return "https://falcontechnix.com/onthe8s";
    }

    public final void setVolume(float vol) {
        this.volume = RangesKt.coerceIn(vol, 0.0f, 1.0f);
    }

    public final boolean hasAnyClip(List<String> clipKeys) {
        Intrinsics.checkNotNullParameter(clipKeys, "clipKeys");
        List<String> list = clipKeys;
        if ((list instanceof Collection) && list.isEmpty()) {
            return false;
        }
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            if (!resolveClipKeySequence((String) it.next()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public final int countAvailableClips(List<String> clipKeys) {
        Intrinsics.checkNotNullParameter(clipKeys, "clipKeys");
        Iterator<String> it = clipKeys.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (!resolveClipKeySequence(it.next()).isEmpty()) {
                i++;
            }
        }
        return i;
    }

    public final List<String> resolvePlayableClipKeys(List<String> clipKeys) {
        Intrinsics.checkNotNullParameter(clipKeys, "clipKeys");
        ArrayList arrayList = new ArrayList();
        Iterator<String> it = clipKeys.iterator();
        while (it.hasNext()) {
            CollectionsKt.addAll(arrayList, resolveClipKeySequence(it.next()));
        }
        return arrayList;
    }

    /* JADX INFO: compiled from: VocalLocalService.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B1\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\u0002\u0010\tJ\u0010\u0010\u0014\u001a\u00020\u00152\b\b\u0002\u0010\u0016\u001a\u00020\u000bR\u0011\u0010\n\u001a\u00020\u000b8F¢\u0006\u0006\u001a\u0004\b\f\u0010\rR\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000f¨\u0006\u0017"}, d2 = {"Lcom/weatherstartv/VocalLocalService$LexiconMatch;", "", "keys", "", "", "matchedWords", "", "totalWords", "unmatched", "(Ljava/util/List;IILjava/util/List;)V", "coverage", "", "getCoverage", "()D", "getKeys", "()Ljava/util/List;", "getMatchedWords", "()I", "getTotalWords", "getUnmatched", "speakable", "", "min", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class LexiconMatch {
        private final List<String> keys;
        private final int matchedWords;
        private final int totalWords;
        private final List<String> unmatched;

        public final double getCoverage() {
            int i = this.totalWords;
            if (i == 0) {
                return 0.0d;
            }
            return ((double) this.matchedWords) / ((double) i);
        }

        public final List<String> getKeys() {
            return this.keys;
        }

        public final int getMatchedWords() {
            return this.matchedWords;
        }

        public final int getTotalWords() {
            return this.totalWords;
        }

        public final List<String> getUnmatched() {
            return this.unmatched;
        }

        public LexiconMatch(List<String> keys, int i, int i2, List<String> unmatched) {
            Intrinsics.checkNotNullParameter(keys, "keys");
            Intrinsics.checkNotNullParameter(unmatched, "unmatched");
            this.keys = keys;
            this.matchedWords = i;
            this.totalWords = i2;
            this.unmatched = unmatched;
        }

        public static /* synthetic */ boolean speakable$default(LexiconMatch lexiconMatch, double d, int i, Object obj) {
            if ((i & 1) != 0) {
                d = 0.6d;
            }
            return lexiconMatch.speakable(d);
        }

        public final boolean speakable(double min) {
            return (this.keys.isEmpty() ^ true) && getCoverage() >= min;
        }
    }

    public final LexiconMatch matchLexicon(String text) {
        String strPickLexiconKey;
        Intrinsics.checkNotNullParameter(text, "text");
        ensureLexiconLoaded();
        String strNormalizeSpeechText = normalizeSpeechText(text);
        if (StringsKt.isBlank(strNormalizeSpeechText)) {
            return new LexiconMatch(CollectionsKt.emptyList(), 0, 0, CollectionsKt.emptyList());
        }
        List listSplit$default = StringsKt.split$default((CharSequence) strNormalizeSpeechText, new String[]{" "}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList();
        for (Object obj : listSplit$default) {
            if (!StringsKt.isBlank((String) obj)) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        if (arrayList2.isEmpty()) {
            return new LexiconMatch(CollectionsKt.emptyList(), 0, 0, CollectionsKt.emptyList());
        }
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        int i = 0;
        int i2 = 0;
        while (i < arrayList2.size()) {
            int iMin = Math.min(this.maxLexiconWords, arrayList2.size() - i);
            while (true) {
                if (iMin <= 0) {
                    strPickLexiconKey = null;
                    iMin = 0;
                    break;
                }
                strPickLexiconKey = pickLexiconKey(CollectionsKt.joinToString$default(arrayList2.subList(i, i + iMin), " ", null, null, 0, null, null, 62, null));
                if (strPickLexiconKey != null) {
                    break;
                }
                iMin--;
            }
            if (strPickLexiconKey != null) {
                arrayList3.add(strPickLexiconKey);
                i2 += iMin;
                i += iMin;
            } else {
                String str = (String) arrayList2.get(i);
                Integer intOrNull = StringsKt.toIntOrNull(str);
                String strFindStoredClipKey = intOrNull != null ? findStoredClipKey("number/" + intOrNull) : null;
                if (strFindStoredClipKey != null) {
                    arrayList3.add(strFindStoredClipKey);
                    i2++;
                } else {
                    arrayList4.add(str);
                }
                i++;
            }
        }
        return new LexiconMatch(arrayList3, i2, arrayList2.size(), arrayList4);
    }

    public final List<String> lexiconClipKeysForText(String text) {
        Intrinsics.checkNotNullParameter(text, "text");
        LexiconMatch lexiconMatchMatchLexicon = matchLexicon(text);
        if (!LexiconMatch.speakable$default(lexiconMatchMatchLexicon, 0.0d, 1, null)) {
            if (lexiconMatchMatchLexicon.getTotalWords() > 0) {
                Log.d(TAG, "Lexicon covers " + lexiconMatchMatchLexicon.getMatchedWords() + '/' + lexiconMatchMatchLexicon.getTotalWords() + " words — not speaking. Unknown: " + CollectionsKt.joinToString$default(lexiconMatchMatchLexicon.getUnmatched(), " ", null, null, 0, null, null, 62, null));
            }
            return CollectionsKt.emptyList();
        }
        return lexiconMatchMatchLexicon.getKeys();
    }

    public final void speakClips(List<String> clipKeys) {
        Intrinsics.checkNotNullParameter(clipKeys, "clipKeys");
        if (this.playLock) {
            Log.w(TAG, "speakClips blocked by lock — stopping previous");
            stop();
        }
        this.playLock = true;
        stop();
        this.clipQueue.clear();
        List<String> listResolvePlayableClipKeys = resolvePlayableClipKeys(clipKeys);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (String str : listResolvePlayableClipKeys) {
            File cachedClip = getCachedClip(str);
            if (cachedClip != null && cachedClip.exists()) {
                this.clipQueue.add(cachedClip);
                arrayList.add(str);
            }
        }
        for (String str2 : clipKeys) {
            if (resolveClipKeySequence(str2).isEmpty()) {
                arrayList2.add(str2);
            }
        }
        Log.d(TAG, "Clip resolution: " + arrayList.size() + " found, " + arrayList2.size() + " missing");
        if (!arrayList.isEmpty()) {
            Log.d(TAG, "  FOUND: " + CollectionsKt.joinToString$default(arrayList, ", ", null, null, 0, null, null, 62, null));
        }
        if (!arrayList2.isEmpty()) {
            Log.w(TAG, "  MISSING: " + CollectionsKt.joinToString$default(arrayList2, ", ", null, null, 0, null, null, 62, null));
        }
        if (this.clipQueue.isEmpty()) {
            Log.w(TAG, "No clips to play — all " + clipKeys.size() + " keys unresolved");
            this.playLock = false;
            return;
        }
        this.lastSpokenKeys = CollectionsKt.toList(arrayList);
        this.lastSpokenAt = System.currentTimeMillis();
        requestAudioFocus();
        this.playing = true;
        Function0<Unit> function0 = this.onStartCallback;
        if (function0 != null) {
            function0.invoke();
        }
        if (getStitchEnabled()) {
            final List list = CollectionsKt.toList(this.clipQueue);
            this.clipQueue.clear();
            this.stitching = true;
            this.lastPlaybackMode = "stitched";
            new Thread(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    VocalLocalService.speakClips$lambda$6(this.f$0, list);
                }
            }, "voice-decode").start();
            return;
        }
        this.lastPlaybackMode = "mediaplayer";
        Log.d(TAG, "Playing " + this.clipQueue.size() + " clips sequentially");
        playNextClip();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void speakClips$lambda$6(final VocalLocalService this$0, final List files) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(files, "$files");
        try {
            Result.Companion companion = Result.INSTANCE;
            List<File> list = files;
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            for (File file : list) {
                VoiceStitcher.Pcm pcmLoad = this$0.stitcher.load(file);
                if (pcmLoad == null) {
                    throw new IllegalStateException("decode failed: " + file.getName());
                }
                arrayList.add(pcmLoad);
            }
            objM408constructorimpl = Result.m408constructorimpl(VoiceStitcher.stitch$default(this$0.stitcher, arrayList, 90, 0, 4, null));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
        if (thM411exceptionOrNullimpl != null) {
            Log.w(TAG, "Stitch failed, falling back to MediaPlayer: " + thM411exceptionOrNullimpl.getMessage());
        }
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = null;
        }
        VoiceStitcher.Pcm pcm = (VoiceStitcher.Pcm) objM408constructorimpl;
        if (!this$0.playing) {
            this$0.stitching = false;
            return;
        }
        if (pcm != null && this$0.stitcher.play(pcm, this$0.volume, new VocalLocalService$speakClips$1$started$1(this$0))) {
            StringBuilder sb = new StringBuilder("Stitched ");
            sb.append(files.size());
            sb.append(" clips → ");
            Intrinsics.checkNotNull(pcm);
            sb.append(pcm.getDurationMs());
            sb.append(" ms @ ");
            sb.append(pcm.getRate());
            sb.append(" Hz");
            Log.d(TAG, sb.toString());
            return;
        }
        this$0.stitching = false;
        this$0.lastPlaybackMode = "mediaplayer";
        this$0.handler.post(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                VocalLocalService.speakClips$lambda$6$lambda$5(this.f$0, files);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void speakClips$lambda$6$lambda$5(VocalLocalService this$0, List files) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(files, "$files");
        if (this$0.playing) {
            this$0.clipQueue.addAll(files);
            this$0.playNextClip();
        }
    }

    public final JSONObject status() throws JSONException {
        int i;
        ArrayList arrayListEmptyList;
        ensureLexiconLoaded();
        JSONObject jSONObject = new JSONObject();
        boolean z = false;
        try {
            String[] list = this.context.getAssets().list("voice");
            if (list == null) {
                list = new String[0];
            }
            i = 0;
            for (String str : list) {
                try {
                    String[] list2 = this.context.getAssets().list("voice/" + str);
                    int length = list2 != null ? list2.length : 0;
                    jSONObject.put(str, length);
                    i += length;
                } catch (Exception unused) {
                }
            }
        } catch (Exception unused2) {
            i = 0;
        }
        File[] fileArrListFiles = this.cacheDir.listFiles();
        if (fileArrListFiles == null) {
            arrayListEmptyList = CollectionsKt.emptyList();
        } else {
            ArrayList arrayList = new ArrayList();
            for (File file : fileArrListFiles) {
                String name = file.getName();
                Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                if (StringsKt.endsWith$default(name, CLIP_EXTENSION, false, 2, (Object) null)) {
                    arrayList.add(file);
                }
            }
            arrayListEmptyList = arrayList;
        }
        String city = WeatherDataCache.INSTANCE.getCity();
        String state = WeatherDataCache.INSTANCE.getState();
        String strCityToKey = StringsKt.isBlank(city) ^ true ? cityToKey(city) : "";
        String str2 = !StringsKt.isBlank(state) ? "state/" + INSTANCE.stateSlug(state) : "";
        JSONObject jSONObjectPut = new JSONObject().put("voice", "Allen Jackson (Vocal Local)").put("bundledClips", i).put("bundledByNamespace", jSONObject).put("cachedClips", arrayListEmptyList.size()).put("lexiconPhrases", this.phraseLexicon.size()).put("stitch", getStitchEnabled()).put("localCity", city).put("localCityKey", strCityToKey);
        String str3 = strCityToKey;
        JSONObject jSONObjectPut2 = jSONObjectPut.put("localCityCovered", (StringsKt.isBlank(str3) ^ true) && (resolveClipKeySequence(strCityToKey).isEmpty() ^ true)).put("localCityInCovered", (StringsKt.isBlank(str3) ^ true) && (resolveClipKeySequence(StringsKt.replace$default(strCityToKey, "city/", "city_in/", false, 4, (Object) null)).isEmpty() ^ true)).put("localState", state).put("localStateKey", str2);
        if ((!StringsKt.isBlank(str2)) && (!resolveClipKeySequence(str2).isEmpty())) {
            z = true;
        }
        JSONObject jSONObjectPut3 = jSONObjectPut2.put("localStateCovered", z).put("speaking", this.playing).put("lastPlaybackMode", this.lastPlaybackMode).put("lastSpokenAt", this.lastSpokenAt).put("lastSpokenKeys", new JSONArray((Collection) this.lastSpokenKeys));
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut3, "put(...)");
        return jSONObjectPut3;
    }

    public final JSONObject describe(List<String> clipKeys) throws JSONException {
        Intrinsics.checkNotNullParameter(clipKeys, "clipKeys");
        List<String> listResolvePlayableClipKeys = resolvePlayableClipKeys(clipKeys);
        ArrayList arrayList = new ArrayList();
        for (Object obj : clipKeys) {
            if (resolveClipKeySequence((String) obj).isEmpty()) {
                arrayList.add(obj);
            }
        }
        JSONObject jSONObjectPut = new JSONObject().put("requested", new JSONArray((Collection) clipKeys)).put("playable", new JSONArray((Collection) listResolvePlayableClipKeys)).put("missing", new JSONArray((Collection) arrayList)).put("transcript", CollectionsKt.joinToString$default(listResolvePlayableClipKeys, " ", null, null, 0, null, new Function1<String, CharSequence>() { // from class: com.weatherstartv.VocalLocalService.describe.1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public final CharSequence invoke(String it) {
                Intrinsics.checkNotNullParameter(it, "it");
                return VocalLocalService.this.clipTranscript(it);
            }
        }, 30, null));
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
        return jSONObjectPut;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String clipTranscript(String key) {
        ensureLexiconLoaded();
        for (Map.Entry<String, List<String>> entry : this.phraseLexicon.entrySet()) {
            String key2 = entry.getKey();
            if (entry.getValue().contains(key)) {
                return key2;
            }
        }
        String strReplace = new Regex("_\\d+$").replace(key, "");
        for (Map.Entry<String, List<String>> entry2 : this.phraseLexicon.entrySet()) {
            String key3 = entry2.getKey();
            if (entry2.getValue().contains(strReplace)) {
                return key3;
            }
        }
        return "[" + StringsKt.replace$default(StringsKt.substringAfter$default(key, '/', (String) null, 2, (Object) null), '_', ' ', false, 4, (Object) null) + ']';
    }

    public final List<String> buildAlmanac(String sunrise, String sunset) {
        Intrinsics.checkNotNullParameter(sunrise, "sunrise");
        Intrinsics.checkNotNullParameter(sunset, "sunset");
        ArrayList arrayList = new ArrayList();
        arrayList.add("transition/almanac_intro");
        arrayList.add("connector/sunrise_at");
        StringBuilder sb = new StringBuilder("time/");
        String lowerCase = sunrise.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        sb.append(StringsKt.replace$default(lowerCase, " ", "_", false, 4, (Object) null));
        arrayList.add(sb.toString());
        arrayList.add("connector/sunset_at");
        StringBuilder sb2 = new StringBuilder("time/");
        String lowerCase2 = sunset.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        sb2.append(StringsKt.replace$default(lowerCase2, " ", "_", false, 4, (Object) null));
        arrayList.add(sb2.toString());
        return arrayList;
    }

    private final File getCachedClip(String key) {
        String strFindStoredClipKey = findStoredClipKey(key);
        if (strFindStoredClipKey == null) {
            return null;
        }
        return loadClipFile(strFindStoredClipKey);
    }

    private final List<String> resolveClipKeySequence(String key) {
        String strFindStoredClipKey = findStoredClipKey(key);
        if (strFindStoredClipKey != null) {
            return CollectionsKt.listOf(strFindStoredClipKey);
        }
        Iterator<String> it = buildAlternateKeys(key).iterator();
        while (it.hasNext()) {
            String strFindStoredClipKey2 = findStoredClipKey(it.next());
            if (strFindStoredClipKey2 != null) {
                return CollectionsKt.listOf(strFindStoredClipKey2);
            }
        }
        return buildFallbackSequence(key);
    }

    private final String findStoredClipKey(String key) {
        if (loadClipFile(key) != null) {
            return key;
        }
        ArrayList arrayList = new ArrayList();
        for (int i = 1; i < 6; i++) {
            String str = key + '_' + i;
            try {
                this.context.getAssets().open("voice/" + str + CLIP_EXTENSION).close();
                arrayList.add(str);
            } catch (Exception unused) {
                if (new File(this.cacheDir, StringsKt.replace$default(str, "/", "__", false, 4, (Object) null) + CLIP_EXTENSION).exists()) {
                    arrayList.add(str);
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        return (String) arrayList.get((int) (Math.random() * ((double) arrayList.size())));
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0082  */
    /* JADX WARN: Code duplicated, block: B:25:0x008a  */
    /* JADX WARN: Code duplicated, block: B:29:0x00ac A[LOOP:1: B:27:0x00a6->B:29:0x00ac, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:33:0x00dd A[LOOP:2: B:31:0x00d7->B:33:0x00dd, LOOP_END] */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Instruction removed from duplicated block: B:25:0x008a, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:29:0x00ac, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:33:0x00dd, please report this as an issue */
    private final List<String> buildAlternateKeys(String key) {
        Iterator<T> it;
        Iterator<T> it2;
        String str = key;
        int iIndexOf$default = StringsKt.indexOf$default((CharSequence) str, '/', 0, false, 6, (Object) null);
        if (iIndexOf$default <= 0 || iIndexOf$default >= StringsKt.getLastIndex(str)) {
            return CollectionsKt.emptyList();
        }
        String strSubstring = key.substring(0, iIndexOf$default);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        String strSubstring2 = key.substring(iIndexOf$default + 1);
        Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        switch (strSubstring.hashCode()) {
            case -1224222702:
                if (strSubstring.equals("hazard")) {
                    LinkedHashSet linkedHashSet2 = linkedHashSet;
                    linkedHashSet2.add("hazard/" + StringsKt.replace$default(strSubstring2, "_advisories", "_advisory", false, 4, (Object) null));
                    linkedHashSet2.add("hazard/" + StringsKt.replace$default(strSubstring2, "_warnings", "_warning", false, 4, (Object) null));
                    linkedHashSet2.add("hazard/" + StringsKt.replace$default(strSubstring2, "_watches", "_watch", false, 4, (Object) null));
                }
                break;
            case -861311717:
                if (strSubstring.equals("condition")) {
                    Iterator<T> it3 = buildConditionAlternates(strSubstring2).iterator();
                    while (it3.hasNext()) {
                        linkedHashSet.add("condition/" + ((String) it3.next()));
                    }
                }
                break;
            case 96825:
                if (strSubstring.equals("aqi")) {
                    Iterator<T> it4 = buildAqiAlternates(strSubstring2).iterator();
                    while (it4.hasNext()) {
                        linkedHashSet.add("aqi/" + ((String) it4.next()));
                    }
                }
                break;
            case 3053931:
                if (strSubstring.equals("city")) {
                    if (Intrinsics.areEqual(strSubstring, "city_in")) {
                        linkedHashSet.add("city/" + strSubstring2);
                    }
                    it = buildCityAlternates(strSubstring2).iterator();
                    while (it.hasNext()) {
                        linkedHashSet.add(strSubstring + '/' + ((String) it.next()));
                    }
                    it2 = buildCityAlternates(strSubstring2).iterator();
                    while (it2.hasNext()) {
                        linkedHashSet.add("city/" + ((String) it2.next()));
                    }
                }
                break;
            case 785439865:
                if (strSubstring.equals("city_in")) {
                    if (Intrinsics.areEqual(strSubstring, "city_in")) {
                        linkedHashSet.add("city/" + strSubstring2);
                    }
                    it = buildCityAlternates(strSubstring2).iterator();
                    while (it.hasNext()) {
                        linkedHashSet.add(strSubstring + '/' + ((String) it.next()));
                    }
                    it2 = buildCityAlternates(strSubstring2).iterator();
                    while (it2.hasNext()) {
                        linkedHashSet.add("city/" + ((String) it2.next()));
                    }
                }
                break;
            case 1318923622:
                if (strSubstring.equals("forecast_body")) {
                    Iterator<T> it5 = buildForecastBodyAlternates(strSubstring2).iterator();
                    while (it5.hasNext()) {
                        linkedHashSet.add("forecast_body/" + ((String) it5.next()));
                    }
                }
                break;
        }
        linkedHashSet.remove(key);
        return CollectionsKt.toList(linkedHashSet);
    }

    private final List<String> buildFallbackSequence(String key) {
        Integer intOrNull;
        String str = key;
        int iIndexOf$default = StringsKt.indexOf$default((CharSequence) str, '/', 0, false, 6, (Object) null);
        if (iIndexOf$default <= 0 || iIndexOf$default >= StringsKt.getLastIndex(str)) {
            return CollectionsKt.emptyList();
        }
        String strSubstring = key.substring(0, iIndexOf$default);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        String strSubstring2 = key.substring(iIndexOf$default + 1);
        Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        if (Intrinsics.areEqual(strSubstring, "obs_count") && (intOrNull = StringsKt.toIntOrNull(strSubstring2)) != null) {
            ArrayList arrayList = new ArrayList();
            String strFindStoredClipKey = findStoredClipKey("number/" + intOrNull);
            if (strFindStoredClipKey != null) {
                arrayList.add(strFindStoredClipKey);
            }
            String strFindStoredClipKey2 = findStoredClipKey("connector/stations_reporting");
            if (strFindStoredClipKey2 != null) {
                arrayList.add(strFindStoredClipKey2);
            }
            if (!arrayList.isEmpty()) {
                return arrayList;
            }
        }
        return Intrinsics.areEqual(strSubstring, "eas") ? spellSlug(strSubstring2) : CollectionsKt.emptyList();
    }

    private final List<String> buildCityAlternates(String slug) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        String strReplace = new Regex("_city$").replace(new Regex("_station$").replace(new Regex("_(airport|airfield|afb|air_force_base)$").replace(new Regex("_(international|municipal|regional|county|memorial|metro|downtown)_.*$").replace(slug, ""), ""), ""), "");
        if (!StringsKt.isBlank(strReplace)) {
            linkedHashSet.add(strReplace);
        }
        if (StringsKt.startsWith$default(strReplace, "saint_", false, 2, (Object) null)) {
            linkedHashSet.add(StringsKt.replaceFirst$default(strReplace, "saint_", "st_", false, 4, (Object) null));
        }
        if (StringsKt.startsWith$default(strReplace, "st_", false, 2, (Object) null)) {
            linkedHashSet.add(StringsKt.replaceFirst$default(strReplace, "st_", "saint_", false, 4, (Object) null));
        }
        return CollectionsKt.toList(linkedHashSet);
    }

    private final List<String> buildConditionAlternates(String slug) {
        String strReplace$default = StringsKt.replace$default(StringsKt.replace$default(StringsKt.replace$default(slug, "_skies", "", false, 4, (Object) null), "_conditions", "", false, 4, (Object) null), "_weather", "", false, 4, (Object) null);
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        List list = (List) MapsKt.mapOf(TuplesKt.to("a_few_clouds", CollectionsKt.listOf((Object[]) new String[]{"partly_cloudy", "mostly_clear"})), TuplesKt.to("few_clouds", CollectionsKt.listOf((Object[]) new String[]{"partly_cloudy", "mostly_clear"})), TuplesKt.to("fair_skies", CollectionsKt.listOf((Object[]) new String[]{"fair", "clear"})), TuplesKt.to("mostly_clear_skies", CollectionsKt.listOf((Object[]) new String[]{"mostly_clear", "clear"})), TuplesKt.to("mostly_cloudy_skies", CollectionsKt.listOf((Object[]) new String[]{"mostly_cloudy", "cloudy"})), TuplesKt.to("partly_sunny", CollectionsKt.listOf((Object[]) new String[]{"mostly_sunny", "partly_cloudy"})), TuplesKt.to("rain_showers", CollectionsKt.listOf((Object[]) new String[]{"showers", "rain"})), TuplesKt.to("rain_shower", CollectionsKt.listOf((Object[]) new String[]{"showers", "rain"})), TuplesKt.to("light_showers", CollectionsKt.listOf((Object[]) new String[]{"showers", "light_rain"})), TuplesKt.to("showers_and_thunderstorms", CollectionsKt.listOf((Object[]) new String[]{"showers_tstorms", "thunderstorms"})), TuplesKt.to("showers_thunderstorms", CollectionsKt.listOf((Object[]) new String[]{"showers_tstorms", "thunderstorms"})), TuplesKt.to("scattered_showers_and_thunderstorms", CollectionsKt.listOf((Object[]) new String[]{"showers_tstorms", "scattered_thunderstorms"})), TuplesKt.to("isolated_showers_and_thunderstorms", CollectionsKt.listOf((Object[]) new String[]{"showers_tstorms", "isolated_thunderstorms"})), TuplesKt.to("wintry_precipitation", CollectionsKt.listOf((Object[]) new String[]{"wintry_mix", "sleet"}))).get(strReplace$default);
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                linkedHashSet.add((String) it.next());
            }
        }
        LinkedHashSet linkedHashSet2 = linkedHashSet;
        linkedHashSet2.add(strReplace$default);
        String str = strReplace$default;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "isolated", false, 2, (Object) null)) {
            linkedHashSet2.add("isolated_thunderstorms");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "scattered", false, 2, (Object) null)) {
            linkedHashSet2.add("scattered_thunderstorms");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "showers", false, 2, (Object) null)) {
            linkedHashSet2.add("showers_tstorms");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null)) {
            linkedHashSet2.add("thunderstorms");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "light", false, 2, (Object) null)) {
            linkedHashSet2.add("light_rain");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "heavy", false, 2, (Object) null)) {
            linkedHashSet2.add("heavy_rain");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "isolated", false, 2, (Object) null)) {
            linkedHashSet2.add("isolated_rain");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "scattered", false, 2, (Object) null)) {
            linkedHashSet2.add("scattered_rain");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null)) {
            linkedHashSet2.add("rain");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "light", false, 2, (Object) null)) {
            linkedHashSet2.add("light_snow");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "heavy", false, 2, (Object) null)) {
            linkedHashSet2.add("heavy_snow");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "blowing", false, 2, (Object) null)) {
            linkedHashSet2.add("blowing_snow");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null)) {
            linkedHashSet2.add("snow");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "mostly", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) LocalePreferences.FirstDayOfWeek.SUNDAY, false, 2, (Object) null)) {
            linkedHashSet2.add("mostly_sunny");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "partly", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "cloud", false, 2, (Object) null)) {
            linkedHashSet2.add("partly_cloudy");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "mostly", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "cloud", false, 2, (Object) null)) {
            linkedHashSet2.add("mostly_cloudy");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "overcast", false, 2, (Object) null)) {
            linkedHashSet2.add("overcast");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "cloud", false, 2, (Object) null)) {
            linkedHashSet2.add("cloudy");
        } else if (StringsKt.contains$default((CharSequence) str, (CharSequence) "clear", false, 2, (Object) null)) {
            linkedHashSet2.add("clear");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "fog", false, 2, (Object) null)) {
            linkedHashSet2.add("fog");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "haze", false, 2, (Object) null)) {
            linkedHashSet2.add("haze");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "smoke", false, 2, (Object) null)) {
            linkedHashSet2.add("smoke");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "breezy", false, 2, (Object) null)) {
            linkedHashSet2.add("breezy");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "wind", false, 2, (Object) null)) {
            linkedHashSet2.add("windy");
        }
        return CollectionsKt.toList(linkedHashSet);
    }

    private final List<String> buildAqiAlternates(String slug) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashSet linkedHashSet2 = linkedHashSet;
        linkedHashSet2.add(slug);
        if (StringsKt.contains$default((CharSequence) slug, (CharSequence) "sensitive", false, 2, (Object) null)) {
            linkedHashSet2.add("unhealthy_sensitive");
        }
        if (Intrinsics.areEqual(slug, "veryunhealthy")) {
            linkedHashSet2.add("very_unhealthy");
        }
        return CollectionsKt.toList(linkedHashSet);
    }

    /* JADX WARN: Code duplicated, block: B:18:0x003d  */
    /* JADX WARN: Code duplicated, block: B:22:0x004f  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    private final List<String> buildForecastBodyAlternates(String slug) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashSet linkedHashSet2 = linkedHashSet;
        linkedHashSet2.add(slug);
        switch (slug.hashCode()) {
            case -1009392223:
                if (slug.equals("chance_of_tstorms")) {
                    linkedHashSet2.add("chance_of_thunderstorms");
                }
                break;
            case -720857914:
                if (slug.equals("chance_of_precipitation")) {
                    linkedHashSet2.add("chance_of_rain");
                    linkedHashSet2.add("chance_of_showers");
                }
                break;
            case -237921666:
                if (slug.equals("chance_of_tstms")) {
                    linkedHashSet2.add("chance_of_thunderstorms");
                }
                break;
            case 304538107:
                if (slug.equals("chance_of_rain_showers")) {
                    linkedHashSet2.add("chance_of_showers");
                }
                break;
            case 1098466148:
                if (slug.equals("chance_of_precip")) {
                    linkedHashSet2.add("chance_of_rain");
                    linkedHashSet2.add("chance_of_showers");
                }
                break;
        }
        return CollectionsKt.toList(linkedHashSet);
    }

    private final List<String> spellSlug(String slug) {
        ArrayList arrayList = new ArrayList();
        List listSplit$default = StringsKt.split$default((CharSequence) StringsKt.trim(new Regex("[^a-z0-9]+").replace(slug, "_"), '_'), new String[]{"_"}, false, 0, 6, (Object) null);
        ArrayList<String> arrayList2 = new ArrayList();
        for (Object obj : listSplit$default) {
            if (!StringsKt.isBlank((String) obj)) {
                arrayList2.add(obj);
            }
        }
        for (String str : arrayList2) {
            Integer intOrNull = StringsKt.toIntOrNull(str);
            if (intOrNull != null) {
                String strFindStoredClipKey = findStoredClipKey("number/" + intOrNull);
                if (strFindStoredClipKey != null) {
                    arrayList.add(strFindStoredClipKey);
                }
            }
            int length = str.length();
            for (int i = 0; i < length; i++) {
                char cCharAt = str.charAt(i);
                if (Character.isDigit(cCharAt)) {
                    String strFindStoredClipKey2 = findStoredClipKey("digit/" + cCharAt);
                    if (strFindStoredClipKey2 != null) {
                        arrayList.add(strFindStoredClipKey2);
                    }
                } else if ('a' <= cCharAt && cCharAt < '{') {
                    String strFindStoredClipKey3 = findStoredClipKey("letter/" + cCharAt);
                    if (strFindStoredClipKey3 != null) {
                        arrayList.add(strFindStoredClipKey3);
                    }
                }
            }
        }
        return arrayList;
    }

    private final synchronized void ensureLexiconLoaded() {
        if (this.lexiconLoaded) {
            return;
        }
        try {
            try {
                InputStream inputStreamOpen = this.context.getAssets().open("voice_manifest_v4.json");
                Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
                Reader inputStreamReader = new InputStreamReader(inputStreamOpen, Charsets.UTF_8);
                BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                try {
                    String text = TextStreamsKt.readText(bufferedReader);
                    CloseableKt.closeFinally(bufferedReader, null);
                    JSONObject jSONObject = new JSONObject(text);
                    Iterator<String> itKeys = jSONObject.keys();
                    while (itKeys.hasNext()) {
                        String next = itKeys.next();
                        String strOptString = jSONObject.optString(next);
                        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                        String strNormalizeSpeechText = normalizeSpeechText(strOptString);
                        if (!StringsKt.isBlank(strNormalizeSpeechText)) {
                            LinkedHashMap<String, List<String>> linkedHashMap = this.phraseLexicon;
                            ArrayList arrayList = linkedHashMap.get(strNormalizeSpeechText);
                            if (arrayList == null) {
                                arrayList = new ArrayList();
                                linkedHashMap.put(strNormalizeSpeechText, arrayList);
                            }
                            arrayList.add(next);
                            int i = this.maxLexiconWords;
                            int i2 = 0;
                            List listSplit$default = StringsKt.split$default((CharSequence) strNormalizeSpeechText, new String[]{" "}, false, 0, 6, (Object) null);
                            if (!(listSplit$default instanceof Collection) || !listSplit$default.isEmpty()) {
                                Iterator it = listSplit$default.iterator();
                                while (it.hasNext()) {
                                    if ((!StringsKt.isBlank((String) it.next())) && (i2 = i2 + 1) < 0) {
                                        CollectionsKt.throwCountOverflow();
                                    }
                                }
                            }
                            this.maxLexiconWords = Math.max(i, i2);
                        }
                    }
                    Log.d(TAG, "Loaded Allen lexicon: " + this.phraseLexicon.size() + " phrases, maxWords=" + this.maxLexiconWords);
                    this.lexiconLoaded = true;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(bufferedReader, th);
                        throw th2;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to load Allen lexicon: " + e.getMessage());
            }
        } catch (Throwable th3) {
            this.lexiconLoaded = true;
            throw th3;
        }
    }

    private final String pickLexiconKey(String phrase) {
        List<String> list = this.phraseLexicon.get(phrase);
        if (list == null) {
            return null;
        }
        return list.size() == 1 ? list.get(0) : list.get((int) (Math.random() * ((double) list.size())));
    }

    private final String normalizeSpeechText(String text) {
        String lowerCase = text.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return StringsKt.trim((CharSequence) new Regex("\\s+").replace(new Regex("[^a-z0-9]+").replace(StringsKt.replace$default(StringsKt.replace$default(lowerCase, "&", " and ", false, 4, (Object) null), "'", "", false, 4, (Object) null), " "), " ")).toString();
    }

    private final File loadClipFile(String key) {
        File file = new File(this.cacheDir, StringsKt.replace$default(key, "/", "__", false, 4, (Object) null) + CLIP_EXTENSION);
        if (file.exists()) {
            return file;
        }
        try {
            InputStream inputStreamOpen = this.context.getAssets().open("voice/" + key + CLIP_EXTENSION);
            Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
            File parentFile = file.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            InputStream inputStream = inputStreamOpen;
            try {
                InputStream inputStream2 = inputStream;
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    ByteStreamsKt.copyTo$default(inputStream2, fileOutputStream, 0, 2, null);
                    CloseableKt.closeFinally(fileOutputStream, null);
                    CloseableKt.closeFinally(inputStream, null);
                    return file;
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
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void syncClips$default(VocalLocalService vocalLocalService, List list, Function2 function2, int i, Object obj) {
        if ((i & 2) != 0) {
            function2 = null;
        }
        vocalLocalService.syncClips(list, function2);
    }

    /* JADX WARN: Code duplicated, block: B:60:0x019f  */
    public final void syncClips(List<String> manifest, Function2<? super Integer, ? super Integer, Unit> progressCallback) {
        Iterator<String> it;
        String str;
        String str2;
        Object obj;
        VocalLocalService vocalLocalService = this;
        Intrinsics.checkNotNullParameter(manifest, "manifest");
        String apiBase = getApiBase();
        if (apiBase == null) {
            return;
        }
        Object obj2 = null;
        String string = vocalLocalService.context.getSharedPreferences("music_api", 0).getString("api_key", null);
        if (string == null) {
            return;
        }
        int size = manifest.size();
        Iterator<String> it2 = manifest.iterator();
        int i = 0;
        while (it2.hasNext()) {
            String next = it2.next();
            String str3 = StringsKt.replace$default(next, "/", "__", false, 4, (Object) null) + CLIP_EXTENSION;
            File file = new File(vocalLocalService.cacheDir, str3);
            if (file.exists()) {
                i++;
                if (progressCallback != null) {
                    progressCallback.invoke(Integer.valueOf(i), Integer.valueOf(size));
                }
            } else {
                try {
                    URLConnection uRLConnectionOpenConnection = new URL(apiBase + "/api.php?action=voice_clip&key=" + next).openConnection();
                    Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                    HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                    httpURLConnection.setConnectTimeout(5000);
                    httpURLConnection.setReadTimeout(5000);
                    httpURLConnection.setRequestProperty("X-OTE-Key", string);
                    if (httpURLConnection.getResponseCode() == 200) {
                        try {
                            File file2 = new File(vocalLocalService.cacheDir, str3 + ".tmp");
                            InputStream inputStream = httpURLConnection.getInputStream();
                            try {
                                InputStream inputStream2 = inputStream;
                                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                                try {
                                    Intrinsics.checkNotNull(inputStream2);
                                    it = it2;
                                    str = apiBase;
                                    str2 = string;
                                    obj = null;
                                    try {
                                        ByteStreamsKt.copyTo$default(inputStream2, fileOutputStream, 0, 2, null);
                                        try {
                                            CloseableKt.closeFinally(fileOutputStream, null);
                                            try {
                                                CloseableKt.closeFinally(inputStream, null);
                                                file2.renameTo(file);
                                                Log.d(TAG, "Cached clip: " + next);
                                            } catch (Exception e) {
                                                e = e;
                                                Log.e(TAG, "Error downloading clip " + next + ": " + e.getMessage());
                                                i++;
                                                if (progressCallback != null) {
                                                    progressCallback.invoke(Integer.valueOf(i), Integer.valueOf(size));
                                                }
                                                vocalLocalService = this;
                                                it2 = it;
                                                obj2 = obj;
                                                string = str2;
                                                apiBase = str;
                                            }
                                        } catch (Throwable th) {
                                            th = th;
                                            Throwable th2 = th;
                                            try {
                                                throw th2;
                                            } catch (Throwable th3) {
                                                CloseableKt.closeFinally(inputStream, th2);
                                                throw th3;
                                            }
                                        }
                                    } catch (Throwable th4) {
                                        th = th4;
                                        Throwable th5 = th;
                                        try {
                                            throw th5;
                                        } catch (Throwable th6) {
                                            CloseableKt.closeFinally(fileOutputStream, th5);
                                            throw th6;
                                        }
                                    }
                                } catch (Throwable th7) {
                                    th = th7;
                                    it = it2;
                                    str = apiBase;
                                    str2 = string;
                                    obj = null;
                                }
                            } catch (Throwable th8) {
                                th = th8;
                                it = it2;
                                str = apiBase;
                                str2 = string;
                                obj = null;
                            }
                        } catch (Exception e2) {
                            e = e2;
                            it = it2;
                            str = apiBase;
                            str2 = string;
                            obj = null;
                        }
                    } else {
                        it = it2;
                        str = apiBase;
                        str2 = string;
                        obj = obj2;
                        Log.w(TAG, "Failed to download clip " + next + ": " + httpURLConnection.getResponseCode());
                    }
                    httpURLConnection.disconnect();
                } catch (Exception e3) {
                    e = e3;
                    it = it2;
                    str = apiBase;
                    str2 = string;
                    obj = obj2;
                }
                i++;
                if (progressCallback != null) {
                    progressCallback.invoke(Integer.valueOf(i), Integer.valueOf(size));
                }
                vocalLocalService = this;
                it2 = it;
                obj2 = obj;
                string = str2;
                apiBase = str;
            }
        }
        Log.d(TAG, "Sync complete: " + i + '/' + size + " clips cached");
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void cacheLocalCity$default(VocalLocalService vocalLocalService, String str, String str2, Function0 function0, int i, Object obj) {
        if ((i & 4) != 0) {
            function0 = null;
        }
        vocalLocalService.cacheLocalCity(str, str2, function0);
    }

    public final void cacheLocalCity(String city, String state, final Function0<Unit> onDone) {
        Intrinsics.checkNotNullParameter(city, "city");
        Intrinsics.checkNotNullParameter(state, "state");
        final String apiBase = getApiBase();
        final String string = this.context.getSharedPreferences("music_api", 0).getString("api_key", null);
        ArrayList arrayList = new ArrayList();
        if (!StringsKt.isBlank(city)) {
            ArrayList arrayList2 = arrayList;
            arrayList2.add(cityToKey(city));
            arrayList2.add(StringsKt.replace$default(cityToKey(city), "city/", "city_in/", false, 4, (Object) null));
        }
        if (!StringsKt.isBlank(state)) {
            arrayList.add("state/" + INSTANCE.stateSlug(state));
        }
        ArrayList arrayList3 = new ArrayList();
        for (Object obj : arrayList) {
            if (resolveClipKeySequence((String) obj).isEmpty()) {
                arrayList3.add(obj);
            }
        }
        final ArrayList arrayList4 = arrayList3;
        if (arrayList4.isEmpty() || apiBase == null || string == null) {
            if (!arrayList4.isEmpty()) {
                Log.w(TAG, "No voice API access to fetch " + CollectionsKt.joinToString$default(arrayList4, null, null, null, 0, null, null, 63, null));
            }
            if (onDone != null) {
                this.handler.post(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        VocalLocalService.cacheLocalCity$lambda$31$lambda$30(onDone);
                    }
                });
                return;
            }
            return;
        }
        new Thread(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                VocalLocalService.cacheLocalCity$lambda$36(arrayList4, this, apiBase, string, onDone);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void cacheLocalCity$lambda$31$lambda$30(Function0 tmp0) {
        Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
        tmp0.invoke();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void cacheLocalCity$lambda$36(List wanted, VocalLocalService this$0, String str, String str2, final Function0 function0) {
        Iterator it;
        Intrinsics.checkNotNullParameter(wanted, "$wanted");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Iterator it2 = wanted.iterator();
        while (it2.hasNext()) {
            String str3 = (String) it2.next();
            String str4 = StringsKt.replace$default(str3, "/", "__", false, 4, (Object) null) + CLIP_EXTENSION;
            File file = new File(this$0.cacheDir, str4);
            if (!file.exists()) {
                try {
                    StringBuilder sb = new StringBuilder();
                    try {
                        sb.append(str);
                        sb.append("/api.php?action=voice_clip&key=");
                        sb.append(str3);
                        URLConnection uRLConnectionOpenConnection = new URL(sb.toString()).openConnection();
                        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                        httpURLConnection.setConnectTimeout(5000);
                        httpURLConnection.setReadTimeout(5000);
                        try {
                            httpURLConnection.setRequestProperty("X-OTE-Key", str2);
                            if (httpURLConnection.getResponseCode() == 200) {
                                File file2 = new File(this$0.cacheDir, str4 + ".tmp");
                                InputStream inputStream = httpURLConnection.getInputStream();
                                try {
                                    InputStream inputStream2 = inputStream;
                                    FileOutputStream fileOutputStream = new FileOutputStream(file2);
                                    try {
                                        Intrinsics.checkNotNull(inputStream2);
                                        it = it2;
                                        try {
                                            ByteStreamsKt.copyTo$default(inputStream2, fileOutputStream, 0, 2, null);
                                            try {
                                                CloseableKt.closeFinally(fileOutputStream, null);
                                                try {
                                                    CloseableKt.closeFinally(inputStream, null);
                                                    file2.renameTo(file);
                                                    Log.d(TAG, "Cached local clip: " + str3);
                                                } catch (Exception e) {
                                                    e = e;
                                                    Log.e(TAG, "Error caching local clip: " + e.getMessage());
                                                    it2 = it;
                                                }
                                            } catch (Throwable th) {
                                                th = th;
                                                Throwable th2 = th;
                                                try {
                                                    throw th2;
                                                } catch (Throwable th3) {
                                                    CloseableKt.closeFinally(inputStream, th2);
                                                    throw th3;
                                                }
                                            }
                                        } catch (Throwable th4) {
                                            th = th4;
                                            Throwable th5 = th;
                                            try {
                                                throw th5;
                                            } catch (Throwable th6) {
                                                CloseableKt.closeFinally(fileOutputStream, th5);
                                                throw th6;
                                            }
                                        }
                                    } catch (Throwable th7) {
                                        th = th7;
                                        it = it2;
                                    }
                                } catch (Throwable th8) {
                                    th = th8;
                                    it = it2;
                                }
                            } else {
                                it = it2;
                                Log.w(TAG, "Voice API has no clip for " + str3 + " (HTTP " + httpURLConnection.getResponseCode() + ')');
                            }
                            httpURLConnection.disconnect();
                        } catch (Exception e2) {
                            e = e2;
                            it = it2;
                            Log.e(TAG, "Error caching local clip: " + e.getMessage());
                            it2 = it;
                        }
                    } catch (Exception e3) {
                        e = e3;
                        it = it2;
                        Log.e(TAG, "Error caching local clip: " + e.getMessage());
                        it2 = it;
                    }
                } catch (Exception e4) {
                    e = e4;
                }
                it2 = it;
            }
        }
        if (function0 != null) {
            this$0.handler.post(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    VocalLocalService.cacheLocalCity$lambda$36$lambda$35$lambda$34(function0);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void cacheLocalCity$lambda$36$lambda$35$lambda$34(Function0 tmp0) {
        Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
        tmp0.invoke();
    }

    public final int getCachedClipCount() {
        File[] fileArrListFiles = this.cacheDir.listFiles();
        if (fileArrListFiles == null) {
            return 0;
        }
        int i = 0;
        for (File file : fileArrListFiles) {
            String name = file.getName();
            Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
            if (StringsKt.endsWith$default(name, CLIP_EXTENSION, false, 2, (Object) null)) {
                i++;
            }
        }
        return i;
    }

    public final void clearCache() {
        File[] fileArrListFiles = this.cacheDir.listFiles();
        if (fileArrListFiles != null) {
            for (File file : fileArrListFiles) {
                file.delete();
            }
        }
    }

    private final void playNextClip() {
        if (!this.playing || this.clipQueue.isEmpty()) {
            this.playing = false;
            this.playLock = false;
            abandonAudioFocus();
            Function0<Unit> function0 = this.onDoneCallback;
            if (function0 != null) {
                function0.invoke();
                return;
            }
            return;
        }
        File fileRemove = this.clipQueue.remove(0);
        Log.d(TAG, "  Playing: " + StringsKt.replace$default(FilesKt.getNameWithoutExtension(fileRemove), "__", "/", false, 4, (Object) null) + " (" + this.clipQueue.size() + " remaining)");
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(fileRemove.getAbsolutePath());
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(11).setContentType(1).build());
            float f = this.volume;
            mediaPlayer.setVolume(f, f);
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda1
                @Override // android.media.MediaPlayer.OnCompletionListener
                public final void onCompletion(MediaPlayer mediaPlayer2) {
                    VocalLocalService.playNextClip$lambda$43$lambda$40(this.f$0, mediaPlayer2);
                }
            });
            mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda2
                @Override // android.media.MediaPlayer.OnErrorListener
                public final boolean onError(MediaPlayer mediaPlayer2, int i, int i2) {
                    return VocalLocalService.playNextClip$lambda$43$lambda$42(this.f$0, mediaPlayer2, i, i2);
                }
            });
            mediaPlayer.prepare();
            mediaPlayer.start();
            this.currentPlayer = mediaPlayer;
        } catch (Exception e) {
            Log.e(TAG, "Error playing clip: " + e.getMessage());
            this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    VocalLocalService.playNextClip$lambda$44(this.f$0);
                }
            }, CLIP_GAP_MS);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playNextClip$lambda$43$lambda$40(final VocalLocalService this$0, MediaPlayer mediaPlayer) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        mediaPlayer.release();
        this$0.currentPlayer = null;
        this$0.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                VocalLocalService.playNextClip$lambda$43$lambda$40$lambda$39(this.f$0);
            }
        }, CLIP_GAP_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playNextClip$lambda$43$lambda$40$lambda$39(VocalLocalService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.playNextClip();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean playNextClip$lambda$43$lambda$42(final VocalLocalService this$0, MediaPlayer mediaPlayer, int i, int i2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        mediaPlayer.release();
        this$0.currentPlayer = null;
        this$0.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                VocalLocalService.playNextClip$lambda$43$lambda$42$lambda$41(this.f$0);
            }
        }, CLIP_GAP_MS);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playNextClip$lambda$43$lambda$42$lambda$41(VocalLocalService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.playNextClip();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playNextClip$lambda$44(VocalLocalService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.playNextClip();
    }

    public final void stop() {
        this.playing = false;
        this.playLock = false;
        this.clipQueue.clear();
        this.stitcher.stop();
        this.stitching = false;
        abandonAudioFocus();
        MediaPlayer mediaPlayer = this.currentPlayer;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception unused) {
            }
        }
        this.currentPlayer = null;
    }

    private final String conditionToKey(String condition) {
        String lowerCase = condition.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return "condition/" + new Regex("\\s+").replace(StringsKt.trim((CharSequence) StringsKt.replace$default(StringsKt.replace$default(lowerCase, "'", "", false, 4, (Object) null), "/", "_", false, 4, (Object) null)).toString(), "_");
    }

    private final String cityToKey(String city) {
        String lowerCase = city.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return "city/" + new Regex("\\s+").replace(StringsKt.trim((CharSequence) StringsKt.replace$default(lowerCase, ".", "", false, 4, (Object) null)).toString(), "_");
    }

    private final void requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= 26) {
            AudioFocusRequest audioFocusRequestBuild = SecurePrefs$$ExternalSyntheticApiModelOutline0.m(3).setAudioAttributes(new AudioAttributes.Builder().setUsage(11).setContentType(1).build()).setAcceptsDelayedFocusGain(false).setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() { // from class: com.weatherstartv.VocalLocalService$$ExternalSyntheticLambda4
                @Override // android.media.AudioManager.OnAudioFocusChangeListener
                public final void onAudioFocusChange(int i) {
                    VocalLocalService.requestAudioFocus$lambda$46(i);
                }
            }).build();
            this.audioFocusRequest = audioFocusRequestBuild;
            this.audioManager.requestAudioFocus(audioFocusRequestBuild);
            return;
        }
        this.audioManager.requestAudioFocus(null, 3, 3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void abandonAudioFocus() {
        if (Build.VERSION.SDK_INT < 26) {
            this.audioManager.abandonAudioFocus(null);
            return;
        }
        AudioFocusRequest audioFocusRequest = this.audioFocusRequest;
        if (audioFocusRequest != null) {
            this.audioManager.abandonAudioFocusRequest(audioFocusRequest);
        }
        this.audioFocusRequest = null;
    }
}
