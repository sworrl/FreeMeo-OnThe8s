package com.weatherstartv;

import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.FileObserver;
import android.provider.MediaStore;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.exifinterface.media.ExifInterface;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: GooglePhotosService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000¬\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\"\n\u0002\b\u0007\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0019\u0018\u0000 ~2\u00020\u0001:\b~\u007f\u0080\u0001\u0081\u0001\u0082\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010=\u001a\u0004\u0018\u00010\u0010J\u0006\u0010>\u001a\u00020?J\u0012\u0010@\u001a\u0004\u0018\u00010\u00102\u0006\u0010A\u001a\u000200H\u0002J\u0012\u0010B\u001a\u0004\u0018\u00010\u00102\u0006\u0010A\u001a\u000200H\u0002J\n\u0010C\u001a\u0004\u0018\u00010\u0010H\u0002J\u0012\u0010D\u001a\u0004\u0018\u00010\u00102\u0006\u0010A\u001a\u000200H\u0002J\u0014\u0010E\u001a\u0004\u0018\u00010\u00102\b\u0010F\u001a\u0004\u0018\u00010\u0013H\u0002J\u0016\u0010G\u001a\b\u0012\u0004\u0012\u0002000\b2\u0006\u0010H\u001a\u00020\u001cH\u0002J\u000e\u0010I\u001a\b\u0012\u0004\u0012\u0002000\bH\u0002J\u000e\u0010J\u001a\b\u0012\u0004\u0012\u0002000\bH\u0002J\u000e\u0010K\u001a\b\u0012\u0004\u0012\u00020L0\bH\u0002J\u000e\u0010M\u001a\b\u0012\u0004\u0012\u0002000\bH\u0002J\u001c\u0010N\u001a\b\u0012\u0004\u0012\u0002000\b2\f\u0010O\u001a\b\u0012\u0004\u0012\u00020L0\bH\u0002J\u0018\u0010P\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\t0\bJ\u0016\u0010Q\u001a\b\u0012\u0004\u0012\u00020R0\b2\b\b\u0002\u0010S\u001a\u00020\u0019J\u0010\u0010T\u001a\u0004\u0018\u00010\u001c2\u0006\u0010U\u001a\u00020\u0010J\b\u0010V\u001a\u0004\u0018\u00010\u001cJ\b\u0010W\u001a\u0004\u0018\u00010\u001cJ\u000e\u0010X\u001a\u00020\u00112\u0006\u0010U\u001a\u00020\u0010J\u0010\u0010Y\u001a\u0004\u0018\u00010\u00132\u0006\u0010U\u001a\u00020\u0010J\b\u0010Z\u001a\u0004\u0018\u00010\u001cJ\u0006\u0010[\u001a\u00020\u0019J\u0016\u0010\\\u001a\b\u0012\u0004\u0012\u00020\u00100\b2\u0006\u0010]\u001a\u00020\u0019H\u0002J\u000e\u0010^\u001a\b\u0012\u0004\u0012\u00020\u001c0\bH\u0002J\u000e\u0010_\u001a\b\u0012\u0004\u0012\u00020\u001c0\bH\u0002J\b\u0010`\u001a\u00020aH\u0002J\u0006\u0010b\u001a\u00020aJ\u0006\u0010c\u001a\u00020aJ\u0006\u0010d\u001a\u00020aJ\u0006\u0010e\u001a\u00020aJ\u0006\u0010f\u001a\u00020?J\u0010\u0010g\u001a\u00020a2\u0006\u0010A\u001a\u000200H\u0002J\u0010\u0010h\u001a\u00020a2\u0006\u0010i\u001a\u00020jH\u0002J\f\u0010k\u001a\b\u0012\u0004\u0012\u00020L0\bJ\b\u0010l\u001a\u00020?H\u0002J\u0006\u0010m\u001a\u00020aJ\u0018\u0010n\u001a\b\u0012\u0004\u0012\u00020\u001c0\b2\b\u0010o\u001a\u0004\u0018\u00010\u001cH\u0002J\u0006\u0010p\u001a\u00020?J\u0012\u0010q\u001a\u0004\u0018\u00010\u001c2\u0006\u0010F\u001a\u00020\u0013H\u0002J\u001e\u0010r\u001a\u0010\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n\u0018\u00010\t2\u0006\u0010s\u001a\u00020\u001cH\u0002J\u0006\u0010t\u001a\u00020aJ\u0006\u0010u\u001a\u00020?J\b\u0010v\u001a\u00020?H\u0002J\u000e\u0010w\u001a\b\u0012\u0004\u0012\u00020L0\bH\u0002J\f\u0010x\u001a\b\u0012\u0004\u0012\u00020\u001c0\bJ\u0006\u0010y\u001a\u00020\u001cJ\u0014\u0010z\u001a\u00020?2\f\u0010O\u001a\b\u0012\u0004\u0012\u00020L0\bJ\u0006\u0010{\u001a\u00020?J \u0010|\u001a\u00020?2\u0006\u0010U\u001a\u00020\u00102\u0006\u0010F\u001a\u00020\u00132\b\b\u0002\u0010}\u001a\u00020\u0011R\"\u0010\u0007\u001a\u0016\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\t\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\fX\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00130\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\u0015\u001a\u0004\u0018\u00010\u00102\b\u0010\u0014\u001a\u0004\u0018\u00010\u0010@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R*\u0010\u001a\u001a\u001e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u001c0\u001bj\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u001c`\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010 \u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u0011@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\"\u0010#\u001a\u0004\u0018\u00010\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0013@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R \u0010&\u001a\b\u0012\u0004\u0012\u00020\u001c0'X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010)\"\u0004\b*\u0010+R\"\u0010,\u001a\u0004\u0018\u00010\u00102\b\u0010\u0014\u001a\u0004\u0018\u00010\u0010@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b-\u0010\u0017R\u0014\u0010.\u001a\b\u0012\u0004\u0012\u0002000/X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u00101\u001a\n 3*\u0004\u0018\u00010202X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u00104\u001a\b\u0012\u0004\u0012\u00020\u001905X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u00106\u001a\b\u0012\u0004\u0012\u00020\u00190/X\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u00107\u001a\u0002088BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b;\u0010<\u001a\u0004\b9\u0010:¨\u0006\u0083\u0001"}, d2 = {"Lcom/weatherstartv/GooglePhotosService;", "", "context", "Landroid/content/Context;", "authService", "Lcom/weatherstartv/GooglePhotosAuthService;", "(Landroid/content/Context;Lcom/weatherstartv/GooglePhotosAuthService;)V", "allGeoCache", "", "Lkotlin/Pair;", "", "allGeoCacheTime", "", "allGeoTtlMs", "bitmapKinds", "Ljava/util/WeakHashMap;", "Landroid/graphics/Bitmap;", "Lcom/weatherstartv/GooglePhotosService$MediaKind;", "bitmapUris", "Landroid/net/Uri;", "<set-?>", "currentBitmap", "getCurrentBitmap", "()Landroid/graphics/Bitmap;", "currentIndex", "", "exifMonthDayCache", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "lastLocalFetch", "lastMediaFetch", "lastMediaKind", "getLastMediaKind", "()Lcom/weatherstartv/GooglePhotosService$MediaKind;", "lastPhotoUri", "getLastPhotoUri", "()Landroid/net/Uri;", "mirroredIds", "", "getMirroredIds", "()Ljava/util/Set;", "setMirroredIds", "(Ljava/util/Set;)V", "nextBitmap", "getNextBitmap", "photoItems", "", "Lcom/weatherstartv/GooglePhotosService$PhotoItem;", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "recentlyShown", "Ljava/util/ArrayDeque;", "shuffledIndices", "uploadDirObserver", "Landroid/os/FileObserver;", "getUploadDirObserver", "()Landroid/os/FileObserver;", "uploadDirObserver$delegate", "Lkotlin/Lazy;", "advanceToNext", "clearSelectedGoogleAlbums", "", "downloadGooglePhoto", "item", "downloadLocalPhoto", "downloadNextPhoto", "downloadPhoto", "extractVideoThumbnail", "uri", "fetchAlbumMediaItems", "albumId", "fetchAllMediaItems", "fetchFrameoMediaItems", "fetchGoogleAlbums", "Lcom/weatherstartv/GooglePhotosService$GoogleAlbum;", "fetchLocalMediaItems", "fetchSelectedAlbumMediaItems", "albums", "getAllPhotoCoords", "getAllPhotoCoordsWithThumbs", "Lcom/weatherstartv/PhotoMapRenderer$PointPhoto;", "maxItems", "getExifDateRaw", "bitmap", "getLastPhotoExifDate", "getLastPhotoExifLocation", "getMediaKind", "getMediaUri", "getOnThisDayText", "getPhotoCount", "getRandomThumbsRemoved", "n", "getSelectedGoogleAlbumIds", "getSelectedGoogleAlbumTitles", "hasFrameoPhotos", "", "hasLocalPhotoPermission", "hasPhotos", "hasPotentialSources", "initialize", "invalidateCatalog", "isOnThisDay", "isSourceEnabled", "source", "Lcom/weatherstartv/GooglePhotosService$Source;", "listGoogleAlbums", "migrateMissingGpsSidecars", "needsRefresh", "parseStringArray", "raw", "prefetchNext", "readExifDate", "readGpsSidecar", "imagePath", "refreshMediaItems", "release", "reshuffle", "resolveSelectedAlbums", "selectedGoogleAlbumIds", "selectedGoogleAlbumSummary", "setSelectedGoogleAlbums", "startWatchingUploadDir", "trackBitmap", "kind", "Companion", "GoogleAlbum", "MediaKind", "PhotoItem", "Source", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GooglePhotosService {
    private static final String API_BASE = "https://photoslibrary.googleapis.com/v1";
    private static final int CONNECT_TIMEOUT = 15000;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String FRAMEO_MEDIA_DIR = "frameo_files/media";
    private static final String KEY_SELECTED_GOOGLE_ALBUM_IDS = "photo_google_album_ids";
    private static final String KEY_SELECTED_GOOGLE_ALBUM_TITLES = "photo_google_album_titles";
    private static final String KEY_SOURCE_FRAMEO = "photo_source_frameo";
    private static final String KEY_SOURCE_GOOGLE = "photo_source_google";
    private static final String KEY_SOURCE_LOCAL = "photo_source_local";
    private static final String LOCAL_FOLDER_NAME = "onthe8s_photos";
    private static final long LOCAL_REFRESH_INTERVAL = 300000;
    private static final long MEDIA_REFRESH_INTERVAL = 2700000;
    private static final int PAGE_SIZE = 100;
    private static final int PHOTO_HEIGHT = 800;
    private static final int PHOTO_WIDTH = 1280;
    private static final int READ_TIMEOUT = 30000;
    private static final String TAG = "GooglePhotosService";
    private List<Pair<Double, Double>> allGeoCache;
    private long allGeoCacheTime;
    private final long allGeoTtlMs;
    private final GooglePhotosAuthService authService;
    private final WeakHashMap<Bitmap, MediaKind> bitmapKinds;
    private final WeakHashMap<Bitmap, Uri> bitmapUris;
    private final Context context;
    private volatile Bitmap currentBitmap;
    private int currentIndex;
    private final HashMap<String, String> exifMonthDayCache;
    private long lastLocalFetch;
    private long lastMediaFetch;
    private volatile MediaKind lastMediaKind;
    private volatile Uri lastPhotoUri;
    private volatile Set<String> mirroredIds;
    private volatile Bitmap nextBitmap;
    private final List<PhotoItem> photoItems;
    private final SharedPreferences prefs;
    private final ArrayDeque<Integer> recentlyShown;
    private List<Integer> shuffledIndices;

    /* JADX INFO: renamed from: uploadDirObserver$delegate, reason: from kotlin metadata */
    private final Lazy uploadDirObserver;

    /* JADX INFO: compiled from: GooglePhotosService.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/weatherstartv/GooglePhotosService$MediaKind;", "", "(Ljava/lang/String;I)V", "STATIC", "ANIMATED_GIF", "VIDEO", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum MediaKind {
        STATIC,
        ANIMATED_GIF,
        VIDEO;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<MediaKind> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: GooglePhotosService.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/weatherstartv/GooglePhotosService$Source;", "", "(Ljava/lang/String;I)V", "GOOGLE", "LOCAL", "FRAMEO", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum Source {
        GOOGLE,
        LOCAL,
        FRAMEO;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Source> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: GooglePhotosService.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Source.values().length];
            try {
                iArr[Source.GOOGLE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Source.LOCAL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[Source.FRAMEO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public final Bitmap getCurrentBitmap() {
        return this.currentBitmap;
    }

    public final MediaKind getLastMediaKind() {
        return this.lastMediaKind;
    }

    public final Uri getLastPhotoUri() {
        return this.lastPhotoUri;
    }

    public final Set<String> getMirroredIds() {
        return this.mirroredIds;
    }

    public final Bitmap getNextBitmap() {
        return this.nextBitmap;
    }

    public final void setMirroredIds(Set<String> set) {
        Intrinsics.checkNotNullParameter(set, "<set-?>");
        this.mirroredIds = set;
    }

    public GooglePhotosService(Context context, GooglePhotosAuthService authService) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(authService, "authService");
        this.context = context;
        this.authService = authService;
        this.photoItems = new ArrayList();
        this.shuffledIndices = new ArrayList();
        this.prefs = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        this.mirroredIds = SetsKt.emptySet();
        this.uploadDirObserver = LazyKt.lazy(new Function0<GooglePhotosService$uploadDirObserver$2.AnonymousClass1>() { // from class: com.weatherstartv.GooglePhotosService$uploadDirObserver$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            /* JADX WARN: Code duplicated, block: B:8:0x0026  */
            @Override // kotlin.jvm.functions.Function0
            public final AnonymousClass1 invoke() {
                String str;
                String absolutePath;
                File externalFilesDir = this.this$0.context.getExternalFilesDir(null);
                if (externalFilesDir == null || (absolutePath = externalFilesDir.getAbsolutePath()) == null) {
                    str = "";
                } else {
                    str = absolutePath + "/photos";
                    if (str == null) {
                        str = "";
                    }
                }
                return new AnonymousClass1(str, this.this$0);
            }

            /* JADX INFO: renamed from: com.weatherstartv.GooglePhotosService$uploadDirObserver$2$1, reason: invalid class name */
            /* JADX INFO: compiled from: GooglePhotosService.kt */
            @Metadata(d1 = {"\u0000\u001d\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u001a\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007H\u0016¨\u0006\b"}, d2 = {"com/weatherstartv/GooglePhotosService$uploadDirObserver$2$1", "Landroid/os/FileObserver;", "onEvent", "", NotificationCompat.CATEGORY_EVENT, "", "path", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
            public static final class AnonymousClass1 extends FileObserver {
                final /* synthetic */ GooglePhotosService this$0;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                AnonymousClass1(String str, GooglePhotosService googlePhotosService) {
                    super(str, 384);
                    this.this$0 = googlePhotosService;
                }

                @Override // android.os.FileObserver
                public void onEvent(int event, String path) {
                    if (path == null || StringsKt.startsWith$default(path, ".", false, 2, (Object) null)) {
                        return;
                    }
                    Log.d("GooglePhotosService", "New photo detected: " + path + " — refreshing catalog");
                    final GooglePhotosService googlePhotosService = this.this$0;
                    new Thread(
                    /*  JADX ERROR: Method code generation error
                        jadx.core.utils.exceptions.CodegenException: Error generate insn: 0x0032: INVOKE 
                          (wrap java.lang.Thread:0x002f: CONSTRUCTOR 
                          (wrap java.lang.Runnable:0x002c: CONSTRUCTOR (r5v3 'googlePhotosService' com.weatherstartv.GooglePhotosService A[DONT_INLINE]) A[MD:(com.weatherstartv.GooglePhotosService):void (m), WRAPPED] call: com.weatherstartv.GooglePhotosService$uploadDirObserver$2$1$$ExternalSyntheticLambda0.<init>(com.weatherstartv.GooglePhotosService):void type: CONSTRUCTOR)
                         A[MD:(java.lang.Runnable):void (c), WRAPPED] (LINE:107) call: java.lang.Thread.<init>(java.lang.Runnable):void type: CONSTRUCTOR)
                         VIRTUAL call: java.lang.Thread.start():void A[MD:():void (c)] (LINE:107) in method: com.weatherstartv.GooglePhotosService$uploadDirObserver$2.1.onEvent(int, java.lang.String):void, file: classes2.dex
                        	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:310)
                        	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:273)
                        	at jadx.core.codegen.RegionGen.makeSimpleBlock(RegionGen.java:94)
                        	at jadx.core.dex.nodes.IBlock.generate(IBlock.java:15)
                        	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                        	at jadx.core.dex.regions.Region.generate(Region.java:35)
                        	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                        	at jadx.core.dex.regions.Region.generate(Region.java:35)
                        	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                        	at jadx.core.dex.regions.Region.generate(Region.java:35)
                        	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                        	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:291)
                        	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:270)
                        	at jadx.core.codegen.ClassGen.addMethodCode(ClassGen.java:420)
                        	at jadx.core.codegen.ClassGen.addMethod(ClassGen.java:345)
                        	at jadx.core.codegen.ClassGen.lambda$addInnerClsAndMethods$3(ClassGen.java:299)
                        	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.accept(ForEachOps.java:183)
                        	at java.base/java.util.ArrayList.forEach(ArrayList.java:1511)
                        	at java.base/java.util.stream.SortedOps$RefSortingSink.end(SortedOps.java:395)
                        	at java.base/java.util.stream.Sink$ChainedReference.end(Sink.java:258)
                        Caused by: jadx.core.utils.exceptions.JadxRuntimeException: Expected class to be processed at this point, class: com.weatherstartv.GooglePhotosService$uploadDirObserver$2$1$$ExternalSyntheticLambda0, state: NOT_LOADED
                        	at jadx.core.dex.nodes.ClassNode.ensureProcessed(ClassNode.java:315)
                        	at jadx.core.codegen.InsnGen.inlineAnonymousConstructor(InsnGen.java:807)
                        	at jadx.core.codegen.InsnGen.makeConstructor(InsnGen.java:730)
                        	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:418)
                        	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:145)
                        	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:121)
                        	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:108)
                        	at jadx.core.codegen.InsnGen.generateMethodArguments(InsnGen.java:1143)
                        	at jadx.core.codegen.InsnGen.makeConstructor(InsnGen.java:782)
                        	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:418)
                        	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:145)
                        	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:121)
                        	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:108)
                        	at jadx.core.codegen.InsnGen.addArgDot(InsnGen.java:97)
                        	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:878)
                        	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:422)
                        	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:303)
                        	... 19 more
                        */
                    /*
                        this = this;
                        if (r5 == 0) goto L35
                        r4 = 2
                        r0 = 0
                        java.lang.String r1 = "."
                        r2 = 0
                        boolean r4 = kotlin.text.StringsKt.startsWith$default(r5, r1, r2, r4, r0)
                        if (r4 == 0) goto Le
                        goto L35
                    Le:
                        java.lang.StringBuilder r4 = new java.lang.StringBuilder
                        java.lang.String r0 = "New photo detected: "
                        r4.<init>(r0)
                        r4.append(r5)
                        java.lang.String r5 = " — refreshing catalog"
                        r4.append(r5)
                        java.lang.String r4 = r4.toString()
                        java.lang.String r5 = "GooglePhotosService"
                        android.util.Log.d(r5, r4)
                        java.lang.Thread r4 = new java.lang.Thread
                        com.weatherstartv.GooglePhotosService r5 = r3.this$0
                        com.weatherstartv.GooglePhotosService$uploadDirObserver$2$1$$ExternalSyntheticLambda0 r0 = new com.weatherstartv.GooglePhotosService$uploadDirObserver$2$1$$ExternalSyntheticLambda0
                        r0.<init>(r5)
                        r4.<init>(r0)
                        r4.start()
                    L35:
                        return
                    */
                    throw new UnsupportedOperationException("Method not decompiled: com.weatherstartv.GooglePhotosService$uploadDirObserver$2.AnonymousClass1.onEvent(int, java.lang.String):void");
                }

                /* JADX INFO: Access modifiers changed from: private */
                public static final void onEvent$lambda$0(GooglePhotosService this$0) {
                    Intrinsics.checkNotNullParameter(this$0, "this$0");
                    this$0.refreshMediaItems();
                }
            }
        });
        this.lastMediaKind = MediaKind.STATIC;
        this.bitmapUris = new WeakHashMap<>();
        this.bitmapKinds = new WeakHashMap<>();
        this.allGeoTtlMs = 600000L;
        this.recentlyShown = new ArrayDeque<>();
        this.exifMonthDayCache = new HashMap<>();
    }

    /* JADX INFO: compiled from: GooglePhotosService.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\t\n\u0002\b\b\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0016\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000fX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/weatherstartv/GooglePhotosService$Companion;", "", "()V", "API_BASE", "", "CONNECT_TIMEOUT", "", "FRAMEO_MEDIA_DIR", "KEY_SELECTED_GOOGLE_ALBUM_IDS", "KEY_SELECTED_GOOGLE_ALBUM_TITLES", "KEY_SOURCE_FRAMEO", "KEY_SOURCE_GOOGLE", "KEY_SOURCE_LOCAL", "LOCAL_FOLDER_NAME", "LOCAL_REFRESH_INTERVAL", "", "MEDIA_REFRESH_INTERVAL", "PAGE_SIZE", "PHOTO_HEIGHT", "PHOTO_WIDTH", "READ_TIMEOUT", "TAG", "requiredPhotoPermission", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public final String requiredPhotoPermission() {
            return Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_IMAGES" : "android.permission.READ_EXTERNAL_STORAGE";
        }

        private Companion() {
        }
    }

    /* JADX INFO: compiled from: GooglePhotosService.kt */
    @Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u001a\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001BC\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fJ\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0005HÆ\u0003J\u000b\u0010 \u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010!\u001a\u0004\u0018\u00010\bHÆ\u0003J\u000b\u0010\"\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010#\u001a\u00020\u000bHÆ\u0003JK\u0010$\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b2\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\n\u001a\u00020\u000bHÆ\u0001J\u0013\u0010%\u001a\u00020&2\b\u0010'\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010(\u001a\u00020)HÖ\u0001J\t\u0010*\u001a\u00020\u0003HÖ\u0001R\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u001c\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u000eR\u001a\u0010\n\u001a\u00020\u000bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0017\"\u0004\b\u0018\u0010\u0019R\u001c\u0010\t\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001a\u0010\u000e\"\u0004\b\u001b\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001d¨\u0006+"}, d2 = {"Lcom/weatherstartv/GooglePhotosService$PhotoItem;", "", "id", "", "source", "Lcom/weatherstartv/GooglePhotosService$Source;", "baseUrl", "contentUri", "Landroid/net/Uri;", "mimeType", "kind", "Lcom/weatherstartv/GooglePhotosService$MediaKind;", "(Ljava/lang/String;Lcom/weatherstartv/GooglePhotosService$Source;Ljava/lang/String;Landroid/net/Uri;Ljava/lang/String;Lcom/weatherstartv/GooglePhotosService$MediaKind;)V", "getBaseUrl", "()Ljava/lang/String;", "setBaseUrl", "(Ljava/lang/String;)V", "getContentUri", "()Landroid/net/Uri;", "setContentUri", "(Landroid/net/Uri;)V", "getId", "getKind", "()Lcom/weatherstartv/GooglePhotosService$MediaKind;", "setKind", "(Lcom/weatherstartv/GooglePhotosService$MediaKind;)V", "getMimeType", "setMimeType", "getSource", "()Lcom/weatherstartv/GooglePhotosService$Source;", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class PhotoItem {
        private String baseUrl;
        private Uri contentUri;
        private final String id;
        private MediaKind kind;
        private String mimeType;
        private final Source source;

        public static /* synthetic */ PhotoItem copy$default(PhotoItem photoItem, String str, Source source, String str2, Uri uri, String str3, MediaKind mediaKind, int i, Object obj) {
            if ((i & 1) != 0) {
                str = photoItem.id;
            }
            if ((i & 2) != 0) {
                source = photoItem.source;
            }
            Source source2 = source;
            if ((i & 4) != 0) {
                str2 = photoItem.baseUrl;
            }
            String str4 = str2;
            if ((i & 8) != 0) {
                uri = photoItem.contentUri;
            }
            Uri uri2 = uri;
            if ((i & 16) != 0) {
                str3 = photoItem.mimeType;
            }
            String str5 = str3;
            if ((i & 32) != 0) {
                mediaKind = photoItem.kind;
            }
            return photoItem.copy(str, source2, str4, uri2, str5, mediaKind);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final Source getSource() {
            return this.source;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getBaseUrl() {
            return this.baseUrl;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final Uri getContentUri() {
            return this.contentUri;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final String getMimeType() {
            return this.mimeType;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final MediaKind getKind() {
            return this.kind;
        }

        public final PhotoItem copy(String id, Source source, String baseUrl, Uri contentUri, String mimeType, MediaKind kind) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(source, "source");
            Intrinsics.checkNotNullParameter(kind, "kind");
            return new PhotoItem(id, source, baseUrl, contentUri, mimeType, kind);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PhotoItem)) {
                return false;
            }
            PhotoItem photoItem = (PhotoItem) other;
            return Intrinsics.areEqual(this.id, photoItem.id) && this.source == photoItem.source && Intrinsics.areEqual(this.baseUrl, photoItem.baseUrl) && Intrinsics.areEqual(this.contentUri, photoItem.contentUri) && Intrinsics.areEqual(this.mimeType, photoItem.mimeType) && this.kind == photoItem.kind;
        }

        public final String getBaseUrl() {
            return this.baseUrl;
        }

        public final Uri getContentUri() {
            return this.contentUri;
        }

        public final String getId() {
            return this.id;
        }

        public final MediaKind getKind() {
            return this.kind;
        }

        public final String getMimeType() {
            return this.mimeType;
        }

        public final Source getSource() {
            return this.source;
        }

        public int hashCode() {
            int iHashCode = ((this.id.hashCode() * 31) + this.source.hashCode()) * 31;
            String str = this.baseUrl;
            int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
            Uri uri = this.contentUri;
            int iHashCode3 = (iHashCode2 + (uri == null ? 0 : uri.hashCode())) * 31;
            String str2 = this.mimeType;
            return ((iHashCode3 + (str2 != null ? str2.hashCode() : 0)) * 31) + this.kind.hashCode();
        }

        public final void setBaseUrl(String str) {
            this.baseUrl = str;
        }

        public final void setContentUri(Uri uri) {
            this.contentUri = uri;
        }

        public final void setKind(MediaKind mediaKind) {
            Intrinsics.checkNotNullParameter(mediaKind, "<set-?>");
            this.kind = mediaKind;
        }

        public final void setMimeType(String str) {
            this.mimeType = str;
        }

        public String toString() {
            return "PhotoItem(id=" + this.id + ", source=" + this.source + ", baseUrl=" + this.baseUrl + ", contentUri=" + this.contentUri + ", mimeType=" + this.mimeType + ", kind=" + this.kind + ')';
        }

        public PhotoItem(String id, Source source, String str, Uri uri, String str2, MediaKind kind) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(source, "source");
            Intrinsics.checkNotNullParameter(kind, "kind");
            this.id = id;
            this.source = source;
            this.baseUrl = str;
            this.contentUri = uri;
            this.mimeType = str2;
            this.kind = kind;
        }

        public /* synthetic */ PhotoItem(String str, Source source, String str2, Uri uri, String str3, MediaKind mediaKind, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, source, (i & 4) != 0 ? null : str2, (i & 8) != 0 ? null : uri, (i & 16) != 0 ? null : str3, (i & 32) != 0 ? MediaKind.STATIC : mediaKind);
        }
    }

    /* JADX INFO: compiled from: GooglePhotosService.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0006HÆ\u0003¢\u0006\u0002\u0010\u000bJ.\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0006HÆ\u0001¢\u0006\u0002\u0010\u0012J\u0013\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0016\u001a\u00020\u0006HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0015\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\n\n\u0002\u0010\f\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\t¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/GooglePhotosService$GoogleAlbum;", "", "id", "", "title", "mediaItemsCount", "", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;)V", "getId", "()Ljava/lang/String;", "getMediaItemsCount", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getTitle", "component1", "component2", "component3", "copy", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;)Lcom/weatherstartv/GooglePhotosService$GoogleAlbum;", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class GoogleAlbum {
        private final String id;
        private final Integer mediaItemsCount;
        private final String title;

        public static /* synthetic */ GoogleAlbum copy$default(GoogleAlbum googleAlbum, String str, String str2, Integer num, int i, Object obj) {
            if ((i & 1) != 0) {
                str = googleAlbum.id;
            }
            if ((i & 2) != 0) {
                str2 = googleAlbum.title;
            }
            if ((i & 4) != 0) {
                num = googleAlbum.mediaItemsCount;
            }
            return googleAlbum.copy(str, str2, num);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getTitle() {
            return this.title;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final Integer getMediaItemsCount() {
            return this.mediaItemsCount;
        }

        public final GoogleAlbum copy(String id, String title, Integer mediaItemsCount) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(title, "title");
            return new GoogleAlbum(id, title, mediaItemsCount);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof GoogleAlbum)) {
                return false;
            }
            GoogleAlbum googleAlbum = (GoogleAlbum) other;
            return Intrinsics.areEqual(this.id, googleAlbum.id) && Intrinsics.areEqual(this.title, googleAlbum.title) && Intrinsics.areEqual(this.mediaItemsCount, googleAlbum.mediaItemsCount);
        }

        public final String getId() {
            return this.id;
        }

        public final Integer getMediaItemsCount() {
            return this.mediaItemsCount;
        }

        public final String getTitle() {
            return this.title;
        }

        public int hashCode() {
            int iHashCode = ((this.id.hashCode() * 31) + this.title.hashCode()) * 31;
            Integer num = this.mediaItemsCount;
            return iHashCode + (num == null ? 0 : num.hashCode());
        }

        public String toString() {
            return "GoogleAlbum(id=" + this.id + ", title=" + this.title + ", mediaItemsCount=" + this.mediaItemsCount + ')';
        }

        public GoogleAlbum(String id, String title, Integer num) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(title, "title");
            this.id = id;
            this.title = title;
            this.mediaItemsCount = num;
        }

        public /* synthetic */ GoogleAlbum(String str, String str2, Integer num, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, str2, (i & 4) != 0 ? null : num);
        }
    }

    private final FileObserver getUploadDirObserver() {
        return (FileObserver) this.uploadDirObserver.getValue();
    }

    public static /* synthetic */ void trackBitmap$default(GooglePhotosService googlePhotosService, Bitmap bitmap, Uri uri, MediaKind mediaKind, int i, Object obj) {
        if ((i & 4) != 0) {
            mediaKind = MediaKind.STATIC;
        }
        googlePhotosService.trackBitmap(bitmap, uri, mediaKind);
    }

    public final synchronized void trackBitmap(Bitmap bitmap, Uri uri, MediaKind kind) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        Intrinsics.checkNotNullParameter(uri, "uri");
        Intrinsics.checkNotNullParameter(kind, "kind");
        this.bitmapUris.put(bitmap, uri);
        this.bitmapKinds.put(bitmap, kind);
    }

    public final synchronized MediaKind getMediaKind(Bitmap bitmap) {
        MediaKind mediaKind;
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        mediaKind = this.bitmapKinds.get(bitmap);
        if (mediaKind == null) {
            mediaKind = MediaKind.STATIC;
        }
        return mediaKind;
    }

    public final synchronized Uri getMediaUri(Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        return this.bitmapUris.get(bitmap);
    }

    public final synchronized String getExifDateRaw(Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        Uri uri = this.bitmapUris.get(bitmap);
        if (uri == null) {
            return null;
        }
        return readExifDate(uri);
    }

    private final String readExifDate(Uri uri) {
        ExifInterface exifInterface;
        String attribute;
        try {
            if (Intrinsics.areEqual(uri.getScheme(), "file")) {
                String path = uri.getPath();
                Intrinsics.checkNotNull(path);
                exifInterface = new ExifInterface(path);
            } else {
                InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(uri);
                if (inputStreamOpenInputStream != null) {
                    InputStream inputStream = inputStreamOpenInputStream;
                    try {
                        ExifInterface exifInterface2 = new ExifInterface(inputStream);
                        CloseableKt.closeFinally(inputStream, null);
                        exifInterface = exifInterface2;
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(inputStream, th);
                            throw th2;
                        }
                    }
                } else {
                    exifInterface = null;
                }
            }
            if (exifInterface == null || (attribute = exifInterface.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)) == null) {
                if (exifInterface == null) {
                    return null;
                }
                attribute = exifInterface.getAttribute(ExifInterface.TAG_DATETIME);
            }
            return attribute;
        } catch (Exception unused) {
            return null;
        }
    }

    public final List<Pair<Double, Double>> getAllPhotoCoords() {
        List list;
        Pair<Double, Double> gpsSidecar;
        List<Pair<Double, Double>> list2 = this.allGeoCache;
        if (list2 != null && System.currentTimeMillis() - this.allGeoCacheTime < this.allGeoTtlMs) {
            return list2;
        }
        ArrayList arrayList = new ArrayList();
        synchronized (this) {
            list = CollectionsKt.toList(this.photoItems);
        }
        Iterator it = list.iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            Uri contentUri = ((PhotoItem) it.next()).getContentUri();
            if (contentUri != null) {
                i++;
                try {
                    ExifInterface exifInterface = null;
                    if (Intrinsics.areEqual(contentUri.getScheme(), "file")) {
                        String path = contentUri.getPath();
                        Intrinsics.checkNotNull(path);
                        gpsSidecar = readGpsSidecar(path);
                    } else {
                        gpsSidecar = null;
                    }
                    if (gpsSidecar != null) {
                        i2++;
                        arrayList.add(gpsSidecar);
                    } else {
                        if (Intrinsics.areEqual(contentUri.getScheme(), "file")) {
                            String path2 = contentUri.getPath();
                            Intrinsics.checkNotNull(path2);
                            exifInterface = new ExifInterface(path2);
                        } else {
                            InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(contentUri);
                            if (inputStreamOpenInputStream != null) {
                                InputStream inputStream = inputStreamOpenInputStream;
                                try {
                                    ExifInterface exifInterface2 = new ExifInterface(inputStream);
                                    CloseableKt.closeFinally(inputStream, null);
                                    exifInterface = exifInterface2;
                                } catch (Throwable th) {
                                    try {
                                        throw th;
                                    } catch (Throwable th2) {
                                        CloseableKt.closeFinally(inputStream, th);
                                        throw th2;
                                    }
                                }
                            }
                        }
                        if (exifInterface != null) {
                            float[] fArr = new float[2];
                            if (exifInterface.getLatLong(fArr) && GpsCoords.INSTANCE.isUsable(fArr[0], fArr[1])) {
                                i2++;
                                arrayList.add(TuplesKt.to(Double.valueOf(fArr[0]), Double.valueOf(fArr[1])));
                            }
                        }
                    }
                } catch (Exception unused) {
                }
            }
        }
        Log.d(TAG, "getAllPhotoCoords: scanned " + i + " photos, found " + i2 + " with GPS");
        this.allGeoCache = arrayList;
        this.allGeoCacheTime = System.currentTimeMillis();
        return arrayList;
    }

    public static /* synthetic */ List getAllPhotoCoordsWithThumbs$default(GooglePhotosService googlePhotosService, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = 75;
        }
        return googlePhotosService.getAllPhotoCoordsWithThumbs(i);
    }

    public final List<PhotoMapRenderer.PointPhoto> getAllPhotoCoordsWithThumbs(int maxItems) {
        List<PhotoItem> list;
        Pair<Double, Double> gpsSidecar;
        synchronized (this) {
            list = CollectionsKt.toList(this.photoItems);
        }
        ArrayList arrayList = new ArrayList();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 16;
        for (PhotoItem photoItem : list) {
            if (arrayList.size() >= maxItems) {
                break;
            }
            Uri contentUri = photoItem.getContentUri();
            if (contentUri != null) {
                try {
                    Bitmap bitmap = null;
                    if (Intrinsics.areEqual(contentUri.getScheme(), "file")) {
                        String path = contentUri.getPath();
                        Intrinsics.checkNotNull(path);
                        gpsSidecar = readGpsSidecar(path);
                        if (gpsSidecar == null) {
                            GooglePhotosService googlePhotosService = this;
                            float[] fArr = new float[2];
                            String path2 = contentUri.getPath();
                            Intrinsics.checkNotNull(path2);
                            gpsSidecar = new ExifInterface(path2).getLatLong(fArr) ? TuplesKt.to(Double.valueOf(fArr[0]), Double.valueOf(fArr[1])) : null;
                        }
                    } else {
                        float[] fArr2 = new float[2];
                        InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(contentUri);
                        if (inputStreamOpenInputStream != null) {
                            InputStream inputStream = inputStreamOpenInputStream;
                            try {
                                gpsSidecar = new ExifInterface(inputStream).getLatLong(fArr2) ? TuplesKt.to(Double.valueOf(fArr2[0]), Double.valueOf(fArr2[1])) : null;
                                CloseableKt.closeFinally(inputStream, null);
                            } catch (Throwable th) {
                                try {
                                    throw th;
                                } catch (Throwable th2) {
                                    CloseableKt.closeFinally(inputStream, th);
                                    throw th2;
                                }
                            }
                        }
                    }
                    if (gpsSidecar == null) {
                        continue;
                    } else {
                        if (!GpsCoords.INSTANCE.isUsable(gpsSidecar.getFirst().doubleValue(), gpsSidecar.getSecond().doubleValue())) {
                            gpsSidecar = null;
                        }
                        if (gpsSidecar != null) {
                            try {
                                InputStream inputStreamOpenInputStream2 = this.context.getContentResolver().openInputStream(contentUri);
                                if (inputStreamOpenInputStream2 != null) {
                                    InputStream inputStream2 = inputStreamOpenInputStream2;
                                    try {
                                        Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStream2, null, options);
                                        CloseableKt.closeFinally(inputStream2, null);
                                        bitmap = bitmapDecodeStream;
                                    } catch (Throwable th3) {
                                        try {
                                            throw th3;
                                        } catch (Throwable th4) {
                                            CloseableKt.closeFinally(inputStream2, th3);
                                            throw th4;
                                        }
                                    }
                                }
                            } catch (OutOfMemoryError unused) {
                            }
                            arrayList.add(new PhotoMapRenderer.PointPhoto(gpsSidecar.getFirst().doubleValue(), gpsSidecar.getSecond().doubleValue(), bitmap));
                        } else {
                            continue;
                        }
                    }
                } catch (Exception unused2) {
                }
            }
        }
        return arrayList;
    }

    private final List<Bitmap> getRandomThumbsRemoved(int n) {
        List<PhotoItem> listShuffled;
        synchronized (this) {
            List<PhotoItem> list = this.photoItems;
            ArrayList arrayList = new ArrayList();
            for (Object obj : list) {
                if (((PhotoItem) obj).getKind() == MediaKind.STATIC) {
                    arrayList.add(obj);
                }
            }
            listShuffled = CollectionsKt.shuffled(arrayList);
        }
        ArrayList arrayList2 = new ArrayList();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 8;
        for (PhotoItem photoItem : listShuffled) {
            if (arrayList2.size() >= n) {
                break;
            }
            Uri contentUri = photoItem.getContentUri();
            if (contentUri != null) {
                try {
                    InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(contentUri);
                    if (inputStreamOpenInputStream != null) {
                        InputStream inputStream = inputStreamOpenInputStream;
                        try {
                            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStream, null, options);
                            CloseableKt.closeFinally(inputStream, null);
                            if (bitmapDecodeStream != null) {
                                arrayList2.add(bitmapDecodeStream);
                            }
                        } catch (Throwable th) {
                            try {
                                throw th;
                            } catch (Throwable th2) {
                                CloseableKt.closeFinally(inputStream, th);
                                throw th2;
                            }
                        }
                    } else {
                        continue;
                    }
                } catch (Exception unused) {
                }
            }
        }
        return arrayList2;
    }

    public final boolean initialize() {
        try {
            return refreshMediaItems();
        } catch (Exception e) {
            Log.e(TAG, "Initialize error: " + e.getMessage());
            return false;
        }
    }

    public final boolean refreshMediaItems() {
        ArrayList arrayListFetchAllMediaItems;
        try {
            ArrayList arrayList = new ArrayList();
            List<PhotoItem> listFetchLocalMediaItems = isSourceEnabled(Source.LOCAL) ? fetchLocalMediaItems() : CollectionsKt.emptyList();
            if (!listFetchLocalMediaItems.isEmpty()) {
                arrayList.addAll(listFetchLocalMediaItems);
                this.lastLocalFetch = System.currentTimeMillis();
            }
            List<PhotoItem> listFetchFrameoMediaItems = isSourceEnabled(Source.FRAMEO) ? fetchFrameoMediaItems() : CollectionsKt.emptyList();
            if (!listFetchFrameoMediaItems.isEmpty()) {
                arrayList.addAll(listFetchFrameoMediaItems);
            }
            File file = new File(this.context.getExternalFilesDir(null), "photos");
            if (file.exists() && file.isDirectory()) {
                final Set of = SetsKt.setOf((Object[]) new String[]{"webp", "jpg", "jpeg", "png"});
                File[] fileArrListFiles = file.listFiles(new FileFilter() { // from class: com.weatherstartv.GooglePhotosService$$ExternalSyntheticLambda1
                    @Override // java.io.FileFilter
                    public final boolean accept(File file2) {
                        return GooglePhotosService.refreshMediaItems$lambda$13(of, file2);
                    }
                });
                if (fileArrListFiles == null) {
                    fileArrListFiles = new File[0];
                }
                for (File file2 : fileArrListFiles) {
                    arrayList.add(new PhotoItem("app-" + file2.getName(), Source.LOCAL, null, Uri.fromFile(file2), null, null, 52, null));
                }
                if (!(fileArrListFiles.length == 0)) {
                    Log.d(TAG, "Found " + fileArrListFiles.length + " uploaded photos in app storage");
                }
            }
            if (isSourceEnabled(Source.GOOGLE) && this.authService.isAuthenticated()) {
                List<GoogleAlbum> listResolveSelectedAlbums = resolveSelectedAlbums();
                if (!listResolveSelectedAlbums.isEmpty()) {
                    arrayListFetchAllMediaItems = fetchSelectedAlbumMediaItems(listResolveSelectedAlbums);
                } else {
                    arrayListFetchAllMediaItems = fetchAllMediaItems();
                }
                Set<String> set = this.mirroredIds;
                if (!set.isEmpty()) {
                    ArrayList arrayList2 = new ArrayList();
                    for (Object obj : arrayListFetchAllMediaItems) {
                        if (!set.contains(((PhotoItem) obj).getId())) {
                            arrayList2.add(obj);
                        }
                    }
                    arrayListFetchAllMediaItems = arrayList2;
                }
                arrayList.addAll(arrayListFetchAllMediaItems);
            }
            if (arrayList.isEmpty()) {
                Log.w(TAG, "No photos found from enabled local, Frameo, or Google sources");
                return false;
            }
            synchronized (this) {
                this.photoItems.clear();
                this.photoItems.addAll(arrayList);
                reshuffle();
                this.lastMediaFetch = System.currentTimeMillis();
                Unit unit = Unit.INSTANCE;
            }
            Log.d(TAG, "Loaded " + arrayList.size() + " photos (" + listFetchLocalMediaItems.size() + " local, " + listFetchFrameoMediaItems.size() + " frameo, " + ((arrayList.size() - listFetchLocalMediaItems.size()) - listFetchFrameoMediaItems.size()) + " google)");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "refreshMediaItems error: " + e.getMessage());
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean refreshMediaItems$lambda$13(Set imageExtensions, File file) {
        Intrinsics.checkNotNullParameter(imageExtensions, "$imageExtensions");
        if (!file.isFile()) {
            return false;
        }
        Intrinsics.checkNotNull(file);
        String lowerCase = FilesKt.getExtension(file).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (!imageExtensions.contains(lowerCase) || file.length() <= PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
            return false;
        }
        String name = file.getName();
        Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
        if (StringsKt.startsWith$default(name, "frameo_", false, 2, (Object) null)) {
            return false;
        }
        String name2 = file.getName();
        Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
        if (StringsKt.startsWith$default(name2, "api_test", false, 2, (Object) null)) {
            return false;
        }
        String name3 = file.getName();
        Intrinsics.checkNotNullExpressionValue(name3, "getName(...)");
        return !StringsKt.startsWith$default(name3, "test_", false, 2, (Object) null);
    }

    public final boolean needsRefresh() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (isSourceEnabled(Source.GOOGLE) && this.authService.isAuthenticated() && jCurrentTimeMillis - this.lastMediaFetch > MEDIA_REFRESH_INTERVAL) {
            return true;
        }
        return (isSourceEnabled(Source.LOCAL) || isSourceEnabled(Source.FRAMEO)) && hasLocalPhotoPermission() && jCurrentTimeMillis - this.lastLocalFetch > LOCAL_REFRESH_INTERVAL;
    }

    public final boolean hasLocalPhotoPermission() {
        return ContextCompat.checkSelfPermission(this.context, INSTANCE.requiredPhotoPermission()) == 0;
    }

    public final boolean hasPotentialSources() {
        return (isSourceEnabled(Source.LOCAL) && hasLocalPhotoPermission()) || (isSourceEnabled(Source.FRAMEO) && hasFrameoPhotos()) || (isSourceEnabled(Source.GOOGLE) && this.authService.isAuthenticated());
    }

    public final List<GoogleAlbum> listGoogleAlbums() {
        return fetchGoogleAlbums();
    }

    public final List<String> selectedGoogleAlbumIds() {
        return getSelectedGoogleAlbumIds();
    }

    public final String selectedGoogleAlbumSummary() {
        List<String> selectedGoogleAlbumTitles = getSelectedGoogleAlbumTitles();
        if (selectedGoogleAlbumTitles.isEmpty()) {
            return "All photos";
        }
        if (selectedGoogleAlbumTitles.size() == 1) {
            return (String) CollectionsKt.first((List) selectedGoogleAlbumTitles);
        }
        return selectedGoogleAlbumTitles.size() + " albums selected";
    }

    public final void setSelectedGoogleAlbums(List<GoogleAlbum> albums) {
        Intrinsics.checkNotNullParameter(albums, "albums");
        JSONArray jSONArray = new JSONArray();
        JSONArray jSONArray2 = new JSONArray();
        for (GoogleAlbum googleAlbum : albums) {
            jSONArray.put(googleAlbum.getId());
            jSONArray2.put(googleAlbum.getTitle());
        }
        this.prefs.edit().putString(KEY_SELECTED_GOOGLE_ALBUM_IDS, jSONArray.toString()).putString(KEY_SELECTED_GOOGLE_ALBUM_TITLES, jSONArray2.toString()).apply();
        invalidateCatalog();
    }

    public final void clearSelectedGoogleAlbums() {
        this.prefs.edit().remove(KEY_SELECTED_GOOGLE_ALBUM_IDS).remove(KEY_SELECTED_GOOGLE_ALBUM_TITLES).apply();
        invalidateCatalog();
    }

    public final void invalidateCatalog() {
        synchronized (this) {
            this.photoItems.clear();
            this.shuffledIndices.clear();
            this.currentIndex = 0;
            Unit unit = Unit.INSTANCE;
        }
        this.currentBitmap = null;
        this.nextBitmap = null;
        this.lastPhotoUri = null;
        this.lastMediaFetch = 0L;
        this.lastLocalFetch = 0L;
    }

    private final boolean hasFrameoPhotos() {
        File[] fileArrListFiles;
        File file = new File(Environment.getExternalStorageDirectory(), FRAMEO_MEDIA_DIR);
        if (!file.exists() || !file.isDirectory() || (fileArrListFiles = file.listFiles()) == null) {
            return false;
        }
        for (File file2 : fileArrListFiles) {
            if (file2.isFile() && file2.length() > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                return true;
            }
        }
        return false;
    }

    public final Bitmap advanceToNext() {
        this.currentBitmap = this.nextBitmap;
        this.nextBitmap = null;
        if (this.currentBitmap == null) {
            this.currentBitmap = downloadNextPhoto();
        }
        return this.currentBitmap;
    }

    public final void prefetchNext() {
        if (this.nextBitmap != null) {
            return;
        }
        this.nextBitmap = downloadNextPhoto();
    }

    public final boolean hasPhotos() {
        boolean z;
        synchronized (this) {
            z = !this.photoItems.isEmpty();
        }
        return z;
    }

    public final int getPhotoCount() {
        int size;
        synchronized (this) {
            size = this.photoItems.size();
        }
        return size;
    }

    private final Pair<Double, Double> readGpsSidecar(String imagePath) {
        File file = new File(StringsKt.substringBeforeLast$default(imagePath, '.', (String) null, 2, (Object) null) + ".gps");
        if (!file.exists()) {
            return null;
        }
        try {
            JSONObject jSONObject = new JSONObject(FilesKt.readText$default(file, null, 1, null));
            return GpsCoords.INSTANCE.fromDms(jSONObject.optString(LocationBridge.KEY_LAT), jSONObject.optString("latRef", "N"), jSONObject.optString(LocationBridge.KEY_LON), jSONObject.optString("lonRef", ExifInterface.LONGITUDE_EAST));
        } catch (Exception unused) {
            return null;
        }
    }

    public final void startWatchingUploadDir() {
        getUploadDirObserver().startWatching();
        new Thread(new Runnable() { // from class: com.weatherstartv.GooglePhotosService$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                GooglePhotosService.startWatchingUploadDir$lambda$21(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startWatchingUploadDir$lambda$21(GooglePhotosService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.migrateMissingGpsSidecars();
    }

    private final void migrateMissingGpsSidecars() {
        String attribute;
        int i = 2;
        int i2 = 0;
        int i3 = 0;
        for (File file : CollectionsKt.listOf((Object[]) new File[]{new File(this.context.getExternalFilesDir(null), "photos"), new File(Environment.getExternalStorageDirectory(), LOCAL_FOLDER_NAME)})) {
            File[] fileArrListFiles = file.listFiles(new FileFilter() { // from class: com.weatherstartv.GooglePhotosService$$ExternalSyntheticLambda0
                @Override // java.io.FileFilter
                public final boolean accept(File file2) {
                    return GooglePhotosService.migrateMissingGpsSidecars$lambda$22(file2);
                }
            });
            if (fileArrListFiles != null) {
                int length = fileArrListFiles.length;
                int i4 = 0;
                while (i4 < length) {
                    File file2 = fileArrListFiles[i4];
                    StringBuilder sb = new StringBuilder();
                    Intrinsics.checkNotNull(file2);
                    sb.append(FilesKt.getNameWithoutExtension(file2));
                    sb.append(".gps");
                    File file3 = new File(file, sb.toString());
                    if (file3.exists()) {
                        String absolutePath = file2.getAbsolutePath();
                        Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
                        if (readGpsSidecar(absolutePath) == null && file3.delete()) {
                            i3++;
                        }
                    } else {
                        try {
                            ExifInterface exifInterface = new ExifInterface(file2.getAbsolutePath());
                            if (exifInterface.getLatLong(new float[i]) && (attribute = exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE)) != null) {
                                String attribute2 = exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF);
                                if (attribute2 == null) {
                                    attribute2 = "N";
                                }
                                String attribute3 = exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE);
                                if (attribute3 != null) {
                                    String attribute4 = exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF);
                                    if (attribute4 == null) {
                                        attribute4 = ExifInterface.LONGITUDE_EAST;
                                    }
                                    if (GpsCoords.INSTANCE.fromDms(attribute, attribute2, attribute3, attribute4) != null) {
                                        try {
                                            FilesKt.writeText$default(file3, "{\"lat\":\"" + attribute + "\",\"latRef\":\"" + attribute2 + "\",\"lon\":\"" + attribute3 + "\",\"lonRef\":\"" + attribute4 + "\"}", null, 2, null);
                                            i2++;
                                        } catch (Exception unused) {
                                        }
                                    }
                                }
                            }
                        } catch (Exception unused2) {
                        }
                        i4++;
                        i = 2;
                    }
                    i4++;
                    i = 2;
                }
            }
        }
        if (i2 > 0 || i3 > 0) {
            Log.i(TAG, "GPS sidecar maintenance: wrote " + i2 + ", purged " + i3 + " zero/invalid");
            this.allGeoCache = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean migrateMissingGpsSidecars$lambda$22(File file) {
        Set of = SetsKt.setOf((Object[]) new String[]{"webp", "jpg", "jpeg"});
        Intrinsics.checkNotNull(file);
        String lowerCase = FilesKt.getExtension(file).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return of.contains(lowerCase);
    }

    public final void release() {
        getUploadDirObserver().stopWatching();
        this.currentBitmap = null;
        this.nextBitmap = null;
    }

    private final boolean isSourceEnabled(Source source) {
        Pair pair;
        int i = WhenMappings.$EnumSwitchMapping$0[source.ordinal()];
        if (i == 1) {
            pair = TuplesKt.to(KEY_SOURCE_GOOGLE, "true");
        } else if (i == 2) {
            pair = TuplesKt.to(KEY_SOURCE_LOCAL, "true");
        } else {
            if (i != 3) {
                throw new NoWhenBranchMatchedException();
            }
            pair = TuplesKt.to(KEY_SOURCE_FRAMEO, "true");
        }
        String str = (String) pair.component1();
        String str2 = (String) pair.component2();
        String string = this.prefs.getString(str, str2);
        if (string != null) {
            str2 = string;
        }
        return Intrinsics.areEqual(str2, "true");
    }

    private final List<String> getSelectedGoogleAlbumIds() {
        return parseStringArray(this.prefs.getString(KEY_SELECTED_GOOGLE_ALBUM_IDS, null));
    }

    private final List<String> getSelectedGoogleAlbumTitles() {
        return parseStringArray(this.prefs.getString(KEY_SELECTED_GOOGLE_ALBUM_TITLES, null));
    }

    private final List<String> parseStringArray(String raw) {
        String str = raw;
        if (str == null || StringsKt.isBlank(str)) {
            return CollectionsKt.emptyList();
        }
        try {
            JSONArray jSONArray = new JSONArray(raw);
            List listCreateListBuilder = CollectionsKt.createListBuilder();
            int length = jSONArray.length();
            for (int i = 0; i < length; i++) {
                String strOptString = jSONArray.optString(i);
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                String string = StringsKt.trim((CharSequence) strOptString).toString();
                if (string.length() > 0) {
                    listCreateListBuilder.add(string);
                }
            }
            return CollectionsKt.build(listCreateListBuilder);
        } catch (Exception unused) {
            return CollectionsKt.emptyList();
        }
    }

    private final List<GoogleAlbum> resolveSelectedAlbums() {
        List<GoogleAlbum> listFetchGoogleAlbums = fetchGoogleAlbums();
        if (listFetchGoogleAlbums.isEmpty()) {
            return CollectionsKt.emptyList();
        }
        Set set = CollectionsKt.toSet(getSelectedGoogleAlbumIds());
        if (!set.isEmpty()) {
            ArrayList arrayList = new ArrayList();
            for (Object obj : listFetchGoogleAlbums) {
                if (set.contains(((GoogleAlbum) obj).getId())) {
                    arrayList.add(obj);
                }
            }
            ArrayList arrayList2 = arrayList;
            if (!arrayList2.isEmpty()) {
                return arrayList2;
            }
        }
        List<String> selectedGoogleAlbumTitles = getSelectedGoogleAlbumTitles();
        if (!(!selectedGoogleAlbumTitles.isEmpty())) {
            selectedGoogleAlbumTitles = CollectionsKt.listOf("Screensaver");
        }
        List<String> list = selectedGoogleAlbumTitles;
        ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            String string = StringsKt.trim((CharSequence) it.next()).toString();
            Locale US = Locale.US;
            Intrinsics.checkNotNullExpressionValue(US, "US");
            String lowerCase = string.toLowerCase(US);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList3.add(lowerCase);
        }
        Set set2 = CollectionsKt.toSet(arrayList3);
        ArrayList arrayList4 = new ArrayList();
        for (Object obj2 : listFetchGoogleAlbums) {
            String string2 = StringsKt.trim((CharSequence) ((GoogleAlbum) obj2).getTitle()).toString();
            Locale US2 = Locale.US;
            Intrinsics.checkNotNullExpressionValue(US2, "US");
            String lowerCase2 = string2.toLowerCase(US2);
            Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
            if (set2.contains(lowerCase2)) {
                arrayList4.add(obj2);
            }
        }
        return arrayList4;
    }

    public final String getLastPhotoExifLocation() {
        ExifInterface exifInterface;
        Uri uri = this.lastPhotoUri;
        if (uri == null) {
            return null;
        }
        try {
            if (Intrinsics.areEqual(uri.getScheme(), "file")) {
                String path = uri.getPath();
                Intrinsics.checkNotNull(path);
                exifInterface = new ExifInterface(path);
            } else {
                InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(uri);
                if (inputStreamOpenInputStream == null) {
                    return null;
                }
                InputStream inputStream = inputStreamOpenInputStream;
                try {
                    ExifInterface exifInterface2 = new ExifInterface(inputStream);
                    CloseableKt.closeFinally(inputStream, null);
                    exifInterface = exifInterface2;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(inputStream, th);
                        throw th2;
                    }
                }
            }
            float[] fArr = new float[2];
            if (!exifInterface.getLatLong(fArr)) {
                return null;
            }
            double d = fArr[0];
            double d2 = fArr[1];
            if ((d == 0.0d && d2 == 0.0d) || !Geocoder.isPresent()) {
                return null;
            }
            List<Address> fromLocation = new Geocoder(this.context, Locale.getDefault()).getFromLocation(d, d2, 1);
            List<Address> list = fromLocation;
            if (list != null && !list.isEmpty()) {
                Address address = fromLocation.get(0);
                String locality = address.getLocality();
                if (locality == null) {
                    locality = address.getSubAdminArea();
                }
                String adminArea = address.getAdminArea();
                if (locality != null && adminArea != null) {
                    adminArea = locality + ", " + adminArea;
                } else if (locality != null) {
                    return locality;
                }
                return adminArea;
            }
            return null;
        } catch (Exception e) {
            Log.d(TAG, "EXIF location extract failed: " + e.getMessage());
            return null;
        }
    }

    public final String getLastPhotoExifDate() {
        ExifInterface exifInterface;
        Uri uri = this.lastPhotoUri;
        if (uri == null) {
            return null;
        }
        try {
            if (Intrinsics.areEqual(uri.getScheme(), "file")) {
                String path = uri.getPath();
                Intrinsics.checkNotNull(path);
                exifInterface = new ExifInterface(path);
            } else {
                InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(uri);
                if (inputStreamOpenInputStream == null) {
                    return null;
                }
                InputStream inputStream = inputStreamOpenInputStream;
                try {
                    ExifInterface exifInterface2 = new ExifInterface(inputStream);
                    CloseableKt.closeFinally(inputStream, null);
                    exifInterface = exifInterface2;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(inputStream, th);
                        throw th2;
                    }
                }
            }
            String attribute = exifInterface.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
            if ((attribute == null && (attribute = exifInterface.getAttribute(ExifInterface.TAG_DATETIME)) == null) || attribute.length() < 10) {
                return null;
            }
            String strSubstring = attribute.substring(0, 10);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            return StringsKt.replace$default(strSubstring, ':', '-', false, 4, (Object) null);
        } catch (Exception unused) {
            return null;
        }
    }

    public final String getOnThisDayText() {
        Integer intOrNull;
        String lastPhotoExifDate = getLastPhotoExifDate();
        if (lastPhotoExifDate == null) {
            return null;
        }
        try {
            List listSplit$default = StringsKt.split$default((CharSequence) lastPhotoExifDate, new String[]{"-"}, false, 0, 6, (Object) null);
            if (listSplit$default.size() == 3 && (intOrNull = StringsKt.toIntOrNull((String) listSplit$default.get(0))) != null) {
                int iIntValue = intOrNull.intValue();
                Integer intOrNull2 = StringsKt.toIntOrNull((String) listSplit$default.get(1));
                if (intOrNull2 != null) {
                    int iIntValue2 = intOrNull2.intValue();
                    Integer intOrNull3 = StringsKt.toIntOrNull((String) listSplit$default.get(2));
                    if (intOrNull3 != null) {
                        int iIntValue3 = intOrNull3.intValue();
                        Calendar calendar = Calendar.getInstance();
                        int i = calendar.get(1);
                        int i2 = calendar.get(2) + 1;
                        int i3 = calendar.get(5);
                        if (iIntValue2 == i2 && iIntValue3 == i3 && iIntValue < i) {
                            int i4 = i - iIntValue;
                            if (i4 == 1) {
                                return "1 year ago today";
                            }
                            return i4 + " years ago today";
                        }
                    }
                }
            }
        } catch (Exception unused) {
        }
        return null;
    }

    private final Bitmap downloadNextPhoto() {
        synchronized (this) {
            if (this.photoItems.isEmpty()) {
                return null;
            }
            if (this.currentIndex >= this.shuffledIndices.size()) {
                reshuffle();
            }
            int iIntValue = this.shuffledIndices.get(this.currentIndex).intValue();
            PhotoItem photoItem = this.photoItems.get(iIntValue);
            this.currentIndex++;
            int iCoerceIn = RangesKt.coerceIn(this.photoItems.size() / 3, 3, 30);
            this.recentlyShown.addLast(Integer.valueOf(iIntValue));
            while (this.recentlyShown.size() > iCoerceIn) {
                this.recentlyShown.removeFirst();
            }
            Unit unit = Unit.INSTANCE;
            return downloadPhoto(photoItem);
        }
    }

    private final void reshuffle() {
        this.shuffledIndices.clear();
        int size = this.photoItems.size();
        for (int i = 0; i < size; i++) {
            this.shuffledIndices.add(Integer.valueOf(i));
        }
        Collections.shuffle(this.shuffledIndices, new Random(System.nanoTime()));
        if ((!this.recentlyShown.isEmpty()) && this.photoItems.size() > 3) {
            Set set = CollectionsKt.toSet(this.recentlyShown);
            List<Integer> list = this.shuffledIndices;
            ArrayList arrayList = new ArrayList();
            for (Object obj : list) {
                if (!set.contains(Integer.valueOf(((Number) obj).intValue()))) {
                    arrayList.add(obj);
                }
            }
            ArrayList arrayList2 = arrayList;
            List<Integer> list2 = this.shuffledIndices;
            ArrayList arrayList3 = new ArrayList();
            for (Object obj2 : list2) {
                if (set.contains(Integer.valueOf(((Number) obj2).intValue()))) {
                    arrayList3.add(obj2);
                }
            }
            ArrayList arrayList4 = arrayList3;
            this.shuffledIndices.clear();
            this.shuffledIndices.addAll(arrayList2);
            Collections.shuffle(arrayList4, new Random(System.nanoTime()));
            this.shuffledIndices.addAll(arrayList4);
        }
        List<Integer> list3 = this.shuffledIndices;
        ArrayList arrayList5 = new ArrayList();
        for (Object obj3 : list3) {
            if (isOnThisDay(this.photoItems.get(((Number) obj3).intValue()))) {
                arrayList5.add(obj3);
            }
        }
        ArrayList arrayList6 = arrayList5;
        ArrayList arrayList7 = arrayList6;
        if (!arrayList7.isEmpty()) {
            this.shuffledIndices.removeAll(CollectionsKt.toSet(arrayList6));
            this.shuffledIndices.addAll(0, arrayList7);
            Log.d(TAG, "On this day: " + arrayList6.size() + " photo(s) moved to the front");
        }
        this.currentIndex = 0;
        Log.d(TAG, "Reshuffled " + this.shuffledIndices.size() + " photos, " + this.recentlyShown.size() + " suppressed (first 5: " + CollectionsKt.take(this.shuffledIndices, 5) + ')');
    }

    private final boolean isOnThisDay(PhotoItem item) {
        String strReplace$default;
        String strTake;
        Uri contentUri = item.getContentUri();
        if (contentUri == null || !Intrinsics.areEqual(contentUri.getScheme(), "file")) {
            return false;
        }
        String id = item.getId();
        HashMap<String, String> map = this.exifMonthDayCache;
        String str = map.get(id);
        if (str == null) {
            String exifDate = readExifDate(contentUri);
            if (exifDate == null || (strTake = StringsKt.take(exifDate, 10)) == null || (strReplace$default = StringsKt.replace$default(strTake, ':', '-', false, 4, (Object) null)) == null) {
                strReplace$default = "";
            }
            str = strReplace$default;
            map.put(id, str);
        }
        String str2 = str;
        if (str2.length() < 10) {
            return false;
        }
        Calendar calendar = Calendar.getInstance();
        String str3 = String.format("%02d-%02d", Arrays.copyOf(new Object[]{Integer.valueOf(calendar.get(2) + 1), Integer.valueOf(calendar.get(5))}, 2));
        Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
        String strSubstring = str2.substring(0, 4);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        Integer intOrNull = StringsKt.toIntOrNull(strSubstring);
        if (intOrNull == null) {
            return false;
        }
        int iIntValue = intOrNull.intValue();
        String strSubstring2 = str2.substring(5, 10);
        Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        return Intrinsics.areEqual(strSubstring2, str3) && iIntValue < calendar.get(1);
    }

    private final Bitmap downloadPhoto(PhotoItem item) {
        Bitmap bitmapDownloadGooglePhoto;
        Uri contentUri = item.getContentUri();
        this.lastPhotoUri = contentUri;
        this.lastMediaKind = item.getKind();
        int i = WhenMappings.$EnumSwitchMapping$0[item.getSource().ordinal()];
        if (i == 1) {
            bitmapDownloadGooglePhoto = downloadGooglePhoto(item);
        } else if (i == 2 || i == 3) {
            if (item.getKind() == MediaKind.VIDEO) {
                bitmapDownloadGooglePhoto = extractVideoThumbnail(contentUri);
            } else {
                bitmapDownloadGooglePhoto = downloadLocalPhoto(item);
            }
        } else {
            throw new NoWhenBranchMatchedException();
        }
        if (bitmapDownloadGooglePhoto != null && contentUri != null) {
            trackBitmap(bitmapDownloadGooglePhoto, contentUri, item.getKind());
        }
        return bitmapDownloadGooglePhoto;
    }

    private final Bitmap extractVideoThumbnail(Uri uri) {
        if (uri == null) {
            return null;
        }
        try {
            MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
            try {
                if (Intrinsics.areEqual(uri.getScheme(), "file")) {
                    mediaMetadataRetriever.setDataSource(uri.getPath());
                } else {
                    mediaMetadataRetriever.setDataSource(this.context, uri);
                }
                return mediaMetadataRetriever.getFrameAtTime(0L, 2);
            } finally {
                mediaMetadataRetriever.release();
            }
        } catch (Exception e) {
            Log.w(TAG, "Video thumbnail failed for " + uri + ": " + e.getMessage());
            return null;
        }
    }

    private final Bitmap downloadLocalPhoto(PhotoItem item) {
        Uri contentUri = item.getContentUri();
        if (contentUri == null) {
            return null;
        }
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            int i = 1;
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpenInputStream = this.context.getContentResolver().openInputStream(contentUri);
            if (inputStreamOpenInputStream != null) {
                InputStream inputStream = inputStreamOpenInputStream;
                try {
                    BitmapFactory.decodeStream(inputStream, null, options);
                    CloseableKt.closeFinally(inputStream, null);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(inputStream, th);
                        throw th2;
                    }
                }
            }
            if (options.outWidth > PHOTO_WIDTH || options.outHeight > PHOTO_HEIGHT) {
                int i2 = options.outWidth / 2;
                int i3 = options.outHeight / 2;
                while (i2 / i >= PHOTO_WIDTH && i3 / i >= PHOTO_HEIGHT) {
                    i *= 2;
                }
            }
            InputStream inputStreamOpenInputStream2 = this.context.getContentResolver().openInputStream(contentUri);
            if (inputStreamOpenInputStream2 == null) {
                return null;
            }
            InputStream inputStream2 = inputStreamOpenInputStream2;
            try {
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inPreferredConfig = Bitmap.Config.RGB_565;
                options2.inSampleSize = i;
                Unit unit = Unit.INSTANCE;
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStream2, null, options2);
                CloseableKt.closeFinally(inputStream2, null);
                return bitmapDecodeStream;
            } catch (Throwable th3) {
                try {
                    throw th3;
                } catch (Throwable th4) {
                    CloseableKt.closeFinally(inputStream2, th3);
                    throw th4;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Local photo decode error (" + item.getId() + "): " + e.getMessage());
            return null;
        } catch (OutOfMemoryError unused) {
            Log.e(TAG, "OOM decoding local photo (" + item.getId() + "), skipping");
            System.gc();
            return null;
        }
    }

    private final Bitmap downloadGooglePhoto(PhotoItem item) {
        String baseUrl = item.getBaseUrl();
        if (baseUrl == null) {
            return null;
        }
        try {
            URLConnection uRLConnectionOpenConnection = new URL(baseUrl + "=w1280-h800-c").openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT);
            httpURLConnection.setReadTimeout(READ_TIMEOUT);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/1.0");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                Log.w(TAG, "Photo download failed: HTTP " + responseCode + " for " + item.getId());
                httpURLConnection.disconnect();
                return null;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Unit unit = Unit.INSTANCE;
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStream, null, options);
            httpURLConnection.disconnect();
            if (bitmapDecodeStream == null) {
                Log.w(TAG, "Failed to decode Google photo " + item.getId());
            }
            return bitmapDecodeStream;
        } catch (Exception e) {
            Log.e(TAG, "Download Google photo error: " + e.getMessage());
            return null;
        } catch (OutOfMemoryError unused) {
            Log.e(TAG, "OOM decoding Google photo (" + item.getId() + "), skipping");
            System.gc();
            return null;
        }
    }

    private final List<PhotoItem> fetchLocalMediaItems() throws IOException {
        Uri contentUri;
        String[] strArr;
        String str;
        String str2;
        String str3;
        Uri contentUri2;
        String[] strArr2;
        String str4;
        Cursor cursor;
        MediaKind mediaKind;
        if (!hasLocalPhotoPermission()) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        if (Build.VERSION.SDK_INT >= 29) {
            contentUri = MediaStore.Images.Media.getContentUri("external");
        } else {
            contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        }
        List listMutableListOf = CollectionsKt.mutableListOf("_id", "mime_type");
        String str5 = "onthe8s_photos/";
        String str6 = "%onthe8s_photos/%";
        if (Build.VERSION.SDK_INT >= 29) {
            listMutableListOf.add("relative_path");
            strArr = new String[]{"%onthe8s_photos/%", "onthe8s_photos/"};
            str = "(relative_path LIKE ? OR relative_path = ?)";
        } else {
            strArr = new String[]{"%/onthe8s_photos/%"};
            str = "_data LIKE ?";
        }
        Cursor cursorQuery = this.context.getContentResolver().query(contentUri, (String[]) listMutableListOf.toArray(new String[0]), str, strArr, "date_added DESC");
        if (cursorQuery != null) {
            Cursor cursor2 = cursorQuery;
            try {
                Cursor cursor3 = cursor2;
                int columnIndexOrThrow = cursor3.getColumnIndexOrThrow("_id");
                int columnIndex = cursor3.getColumnIndex("mime_type");
                while (cursor3.moveToNext()) {
                    String str7 = str5;
                    String str8 = str6;
                    long j = cursor3.getLong(columnIndexOrThrow);
                    String string = columnIndex >= 0 ? cursor3.getString(columnIndex) : null;
                    if (string != null) {
                        cursor = cursor3;
                        if (StringsKt.equals(string, "image/gif", true)) {
                            mediaKind = MediaKind.ANIMATED_GIF;
                        }
                        arrayList.add(new PhotoItem("local-" + j, Source.LOCAL, null, ContentUris.withAppendedId(contentUri, j), string, mediaKind, 4, null));
                        str5 = str7;
                        str6 = str8;
                        cursor3 = cursor;
                        columnIndexOrThrow = columnIndexOrThrow;
                    } else {
                        cursor = cursor3;
                    }
                    mediaKind = MediaKind.STATIC;
                    arrayList.add(new PhotoItem("local-" + j, Source.LOCAL, null, ContentUris.withAppendedId(contentUri, j), string, mediaKind, 4, null));
                    str5 = str7;
                    str6 = str8;
                    cursor3 = cursor;
                    columnIndexOrThrow = columnIndexOrThrow;
                }
                str2 = str5;
                str3 = str6;
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(cursor2, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(cursor2, th);
                    throw th2;
                }
            }
        } else {
            str2 = "onthe8s_photos/";
            str3 = "%onthe8s_photos/%";
        }
        if (Build.VERSION.SDK_INT >= 29) {
            contentUri2 = MediaStore.Video.Media.getContentUri("external");
        } else {
            contentUri2 = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        }
        List listMutableListOf2 = CollectionsKt.mutableListOf("_id", "mime_type");
        if (Build.VERSION.SDK_INT >= 29) {
            listMutableListOf2.add("relative_path");
            strArr2 = new String[]{str3, str2};
            str4 = "(relative_path LIKE ? OR relative_path = ?)";
        } else {
            strArr2 = new String[]{"%/onthe8s_photos/%"};
            str4 = "_data LIKE ?";
        }
        Cursor cursorQuery2 = this.context.getContentResolver().query(contentUri2, (String[]) listMutableListOf2.toArray(new String[0]), str4, strArr2, "date_added DESC");
        if (cursorQuery2 != null) {
            Cursor cursor4 = cursorQuery2;
            try {
                Cursor cursor5 = cursor4;
                int columnIndexOrThrow2 = cursor5.getColumnIndexOrThrow("_id");
                int columnIndex2 = cursor5.getColumnIndex("mime_type");
                while (cursor5.moveToNext()) {
                    long j2 = cursor5.getLong(columnIndexOrThrow2);
                    arrayList.add(new PhotoItem("video-" + j2, Source.LOCAL, null, ContentUris.withAppendedId(contentUri2, j2), columnIndex2 >= 0 ? cursor5.getString(columnIndex2) : "video/*", MediaKind.VIDEO, 4, null));
                }
                Unit unit2 = Unit.INSTANCE;
                CloseableKt.closeFinally(cursor4, null);
            } catch (Throwable th3) {
                try {
                    throw th3;
                } catch (Throwable th4) {
                    CloseableKt.closeFinally(cursor4, th3);
                    throw th4;
                }
            }
        }
        return arrayList;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:54:0x00e7  */
    /* JADX WARN: Code duplicated, block: B:63:0x00fe  */
    private final List<PhotoItem> fetchFrameoMediaItems() {
        MediaKind mediaKind;
        String str;
        File file = new File(Environment.getExternalStorageDirectory(), FRAMEO_MEDIA_DIR);
        if (!file.exists() || !file.isDirectory()) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        String str2 = "webp";
        Set of = SetsKt.setOf((Object[]) new String[]{"webp", "jpg", "jpeg", "png"});
        Set of2 = SetsKt.setOf((Object[]) new String[]{"mp4", "mov", "webm", "mkv", "3gp"});
        final Set setPlus = SetsKt.plus((Set<? extends String>) SetsKt.plus(of, (Iterable) of2), "gif");
        File[] fileArrListFiles = file.listFiles(new FileFilter() { // from class: com.weatherstartv.GooglePhotosService$$ExternalSyntheticLambda2
            @Override // java.io.FileFilter
            public final boolean accept(File file2) {
                return GooglePhotosService.fetchFrameoMediaItems$lambda$41(setPlus, file2);
            }
        });
        if (fileArrListFiles == null) {
            return CollectionsKt.emptyList();
        }
        int length = fileArrListFiles.length;
        int i = 0;
        while (i < length) {
            File file2 = fileArrListFiles[i];
            Intrinsics.checkNotNull(file2);
            File[] fileArr = fileArrListFiles;
            int i2 = length;
            String lowerCase = FilesKt.getExtension(file2).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (Intrinsics.areEqual(lowerCase, "gif")) {
                mediaKind = MediaKind.ANIMATED_GIF;
            } else {
                mediaKind = of2.contains(lowerCase) ? MediaKind.VIDEO : MediaKind.STATIC;
            }
            MediaKind mediaKind2 = mediaKind;
            switch (lowerCase.hashCode()) {
                case 52316:
                    if (!lowerCase.equals("3gp")) {
                        str = null;
                    } else {
                        str = "video/3gpp";
                    }
                    break;
                case 102340:
                    if (!lowerCase.equals("gif")) {
                        str = null;
                    } else {
                        str = "image/gif";
                    }
                    break;
                case 105441:
                    if (!lowerCase.equals("jpg")) {
                        str = null;
                    } else {
                        str = "image/jpeg";
                    }
                    break;
                case 108184:
                    if (!lowerCase.equals("mkv")) {
                        str = null;
                    } else {
                        str = "video/x-matroska";
                    }
                    break;
                case 108273:
                    if (!lowerCase.equals("mp4")) {
                        str = null;
                    } else {
                        str = "video/mp4";
                    }
                    break;
                case 108308:
                    if (!lowerCase.equals("mov")) {
                        str = null;
                    } else {
                        str = "video/quicktime";
                    }
                    break;
                case 111145:
                    if (!lowerCase.equals("png")) {
                        str = null;
                    } else {
                        str = "image/png";
                    }
                    break;
                case 3268712:
                    if (!lowerCase.equals("jpeg")) {
                        str = null;
                    } else {
                        str = "image/jpeg";
                    }
                    break;
                case 3645337:
                    if (!lowerCase.equals("webm")) {
                        str = null;
                    } else {
                        str = "video/webm";
                    }
                    break;
                case 3645340:
                    if (!lowerCase.equals(str2)) {
                        str = null;
                    } else {
                        str = "image/webp";
                    }
                    break;
                default:
                    str = null;
                    break;
            }
            arrayList.add(new PhotoItem("frameo-" + file2.getName(), Source.FRAMEO, null, Uri.fromFile(file2), str, mediaKind2, 4, null));
            i++;
            fileArrListFiles = fileArr;
            length = i2;
            str2 = str2;
        }
        if (!arrayList.isEmpty()) {
            Log.d(TAG, "Auto-detected " + arrayList.size() + " Frameo photos in " + file);
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean fetchFrameoMediaItems$lambda$41(Set supportedExts, File file) {
        Intrinsics.checkNotNullParameter(supportedExts, "$supportedExts");
        if (file.isFile()) {
            Intrinsics.checkNotNull(file);
            String lowerCase = FilesKt.getExtension(file).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (supportedExts.contains(lowerCase) && file.length() > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                return true;
            }
        }
        return false;
    }

    private final List<GoogleAlbum> fetchGoogleAlbums() {
        String validAccessToken = this.authService.getValidAccessToken();
        if (validAccessToken == null) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        String str = null;
        do {
            String str2 = "https://photoslibrary.googleapis.com/v1/albums?pageSize=50";
            if (str != null) {
                try {
                    str2 = "https://photoslibrary.googleapis.com/v1/albums?pageSize=50&pageToken=" + URLEncoder.encode(str, "UTF-8");
                } catch (Exception e) {
                    Log.e(TAG, "fetchGoogleAlbums error: " + e.getMessage());
                    return CollectionsKt.emptyList();
                }
            }
            URLConnection uRLConnectionOpenConnection = new URL(str2).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setRequestMethod("GET");
            httpURLConnection.setRequestProperty(HttpHeaders.AUTHORIZATION, "Bearer " + validAccessToken);
            httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
            httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT);
            httpURLConnection.setReadTimeout(READ_TIMEOUT);
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                Log.w(TAG, "Albums fetch failed: HTTP " + responseCode);
                httpURLConnection.disconnect();
                return CollectionsKt.emptyList();
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            try {
                String text = TextStreamsKt.readText(bufferedReader);
                CloseableKt.closeFinally(bufferedReader, null);
                httpURLConnection.disconnect();
                JSONObject jSONObject = new JSONObject(text);
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("albums");
                if (jSONArrayOptJSONArray == null) {
                    jSONArrayOptJSONArray = new JSONArray();
                }
                int length = jSONArrayOptJSONArray.length();
                for (int i = 0; i < length; i++) {
                    JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                    String strOptString = jSONObject2.optString("title", "");
                    Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                    String string = StringsKt.trim((CharSequence) strOptString).toString();
                    String strOptString2 = jSONObject2.optString("id", "");
                    Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                    String string2 = StringsKt.trim((CharSequence) strOptString2).toString();
                    if (string2.length() > 0 && string.length() > 0) {
                        String strOptString3 = jSONObject2.optString("mediaItemsCount", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                        arrayList.add(new GoogleAlbum(string2, string, StringsKt.toIntOrNull(strOptString3)));
                    }
                }
                String strOptString4 = jSONObject.optString("nextPageToken", "");
                if (strOptString4.length() == 0) {
                    strOptString4 = null;
                }
                str = strOptString4;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(bufferedReader, th);
                    throw th2;
                }
            }
        } while (str != null);
        return CollectionsKt.sortedWith(arrayList, new Comparator() { // from class: com.weatherstartv.GooglePhotosService$fetchGoogleAlbums$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(T t, T t2) {
                String title = ((GooglePhotosService.GoogleAlbum) t).getTitle();
                Locale US = Locale.US;
                Intrinsics.checkNotNullExpressionValue(US, "US");
                String lowerCase = title.toLowerCase(US);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                String title2 = ((GooglePhotosService.GoogleAlbum) t2).getTitle();
                Locale US2 = Locale.US;
                Intrinsics.checkNotNullExpressionValue(US2, "US");
                String lowerCase2 = title2.toLowerCase(US2);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                return ComparisonsKt.compareValues(lowerCase, lowerCase2);
            }
        });
    }

    private final List<PhotoItem> fetchSelectedAlbumMediaItems(List<GoogleAlbum> albums) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<GoogleAlbum> it = albums.iterator();
        while (it.hasNext()) {
            for (PhotoItem photoItem : fetchAlbumMediaItems(it.next().getId())) {
                linkedHashMap.put(photoItem.getId(), photoItem);
            }
        }
        Log.d(TAG, "Loaded " + linkedHashMap.size() + " Google photos from albums: " + CollectionsKt.joinToString$default(albums, null, null, null, 0, null, new Function1<GoogleAlbum, CharSequence>() { // from class: com.weatherstartv.GooglePhotosService.fetchSelectedAlbumMediaItems.1
            @Override // kotlin.jvm.functions.Function1
            public final CharSequence invoke(GoogleAlbum it2) {
                Intrinsics.checkNotNullParameter(it2, "it");
                return it2.getTitle();
            }
        }, 31, null));
        Collection collectionValues = linkedHashMap.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        return CollectionsKt.toList(collectionValues);
    }

    private final List<PhotoItem> fetchAlbumMediaItems(String albumId) {
        String validAccessToken = this.authService.getValidAccessToken();
        if (validAccessToken == null) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        String strOptString = null;
        do {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("albumId", albumId);
                jSONObject.put("pageSize", 100);
                if (strOptString != null) {
                    jSONObject.put("pageToken", strOptString);
                }
                URLConnection uRLConnectionOpenConnection = new URL("https://photoslibrary.googleapis.com/v1/mediaItems:search").openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setRequestProperty(HttpHeaders.AUTHORIZATION, "Bearer " + validAccessToken);
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
                httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT);
                httpURLConnection.setReadTimeout(READ_TIMEOUT);
                httpURLConnection.setDoOutput(true);
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(httpURLConnection.getOutputStream());
                try {
                    outputStreamWriter.write(jSONObject.toString());
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStreamWriter, null);
                    int responseCode = httpURLConnection.getResponseCode();
                    if (responseCode != 200) {
                        Log.w(TAG, "Album media fetch failed: HTTP " + responseCode);
                        httpURLConnection.disconnect();
                        break;
                    }
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                    try {
                        String text = TextStreamsKt.readText(bufferedReader);
                        CloseableKt.closeFinally(bufferedReader, null);
                        httpURLConnection.disconnect();
                        JSONObject jSONObject2 = new JSONObject(text);
                        JSONArray jSONArrayOptJSONArray = jSONObject2.optJSONArray("mediaItems");
                        if (jSONArrayOptJSONArray == null) {
                            jSONArrayOptJSONArray = new JSONArray();
                        }
                        int length = jSONArrayOptJSONArray.length();
                        for (int i = 0; i < length; i++) {
                            JSONObject jSONObject3 = jSONArrayOptJSONArray.getJSONObject(i);
                            String strOptString2 = jSONObject3.optString("mimeType", "");
                            Intrinsics.checkNotNull(strOptString2);
                            if (StringsKt.startsWith$default(strOptString2, "image/", false, 2, (Object) null)) {
                                String string = jSONObject3.getString("id");
                                Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                                arrayList.add(new PhotoItem(string, Source.GOOGLE, jSONObject3.getString("baseUrl"), null, null, null, 56, null));
                            }
                        }
                        strOptString = jSONObject2.optString("nextPageToken", "");
                        if (strOptString.length() == 0) {
                            strOptString = null;
                        }
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(bufferedReader, th);
                            throw th2;
                        }
                    }
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(outputStreamWriter, th3);
                        throw th4;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "fetchAlbumMediaItems error: " + e.getMessage());
            }
        } while (strOptString != null);
        return arrayList;
    }

    private final List<PhotoItem> fetchAllMediaItems() {
        String validAccessToken = this.authService.getValidAccessToken();
        if (validAccessToken == null) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        Throwable th = null;
        Object obj = null;
        while (true) {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("pageSize", 100);
                JSONObject jSONObject2 = new JSONObject();
                JSONObject jSONObject3 = new JSONObject();
                JSONArray jSONArray = new JSONArray();
                jSONArray.put("PHOTO");
                Unit unit = Unit.INSTANCE;
                jSONObject3.put("mediaTypes", jSONArray);
                Unit unit2 = Unit.INSTANCE;
                jSONObject2.put("mediaTypeFilter", jSONObject3);
                Unit unit3 = Unit.INSTANCE;
                jSONObject.put("filters", jSONObject2);
                if (obj != null) {
                    jSONObject.put("pageToken", obj);
                }
                URLConnection uRLConnectionOpenConnection = new URL("https://photoslibrary.googleapis.com/v1/mediaItems:search").openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setRequestProperty(HttpHeaders.AUTHORIZATION, "Bearer " + validAccessToken);
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
                httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT);
                httpURLConnection.setReadTimeout(READ_TIMEOUT);
                httpURLConnection.setDoOutput(true);
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(httpURLConnection.getOutputStream());
                try {
                    outputStreamWriter.write(jSONObject.toString());
                    Unit unit4 = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStreamWriter, th);
                    int responseCode = httpURLConnection.getResponseCode();
                    if (responseCode != 200) {
                        Log.w(TAG, "All media fetch failed: HTTP " + responseCode);
                        httpURLConnection.disconnect();
                        break;
                    }
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                    try {
                        String text = TextStreamsKt.readText(bufferedReader);
                        CloseableKt.closeFinally(bufferedReader, th);
                        httpURLConnection.disconnect();
                        JSONObject jSONObject4 = new JSONObject(text);
                        JSONArray jSONArrayOptJSONArray = jSONObject4.optJSONArray("mediaItems");
                        if (jSONArrayOptJSONArray == null) {
                            jSONArrayOptJSONArray = new JSONArray();
                        }
                        int length = jSONArrayOptJSONArray.length();
                        for (int i = 0; i < length; i++) {
                            JSONObject jSONObject5 = jSONArrayOptJSONArray.getJSONObject(i);
                            String string = jSONObject5.getString("id");
                            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                            arrayList.add(new PhotoItem(string, Source.GOOGLE, jSONObject5.getString("baseUrl"), null, null, null, 56, null));
                            if (arrayList.size() >= 500) {
                                break;
                            }
                        }
                        if (arrayList.size() >= 500) {
                            break;
                        }
                        String strOptString = jSONObject4.optString("nextPageToken", "");
                        obj = strOptString.length() == 0 ? null : strOptString;
                        if (obj == null) {
                            break;
                        }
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
                        CloseableKt.closeFinally(outputStreamWriter, th4);
                        throw th5;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "fetchAllMediaItems error: " + e.getMessage());
            }
        }
        return arrayList;
    }
}
