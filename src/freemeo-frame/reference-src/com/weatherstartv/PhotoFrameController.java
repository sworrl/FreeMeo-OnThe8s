package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.jvm.internal.Ref;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: PhotoFrameController.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000§\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\u0011\n\u0002\u0010 \n\u0002\b\u001b*\u0001\u0014\u0018\u0000 p2\u00020\u0001:\u0002pqBM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u000f\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u0011¢\u0006\u0002\u0010\u0012J\u0010\u0010F\u001a\u00020.2\u0006\u0010G\u001a\u00020&H\u0002J\u0016\u0010H\u001a\u0004\u0018\u00010\u00172\n\b\u0002\u0010I\u001a\u0004\u0018\u00010,H\u0002J\u0010\u0010J\u001a\u0004\u0018\u00010\u00172\u0006\u0010K\u001a\u00020,J\b\u0010L\u001a\u0004\u0018\u00010\u0017J\u0010\u0010M\u001a\u00020.2\u0006\u0010N\u001a\u00020&H\u0002J\n\u0010O\u001a\u0004\u0018\u00010\u0017H\u0002J\n\u0010P\u001a\u0004\u0018\u00010\u0017H\u0002J\b\u0010Q\u001a\u0004\u0018\u00010\u0017J\u0006\u0010R\u001a\u00020&J\u0006\u0010S\u001a\u00020.J\u0014\u0010T\u001a\u00020.2\n\b\u0002\u0010U\u001a\u0004\u0018\u00010\u0017H\u0002J$\u0010V\u001a\b\u0012\u0004\u0012\u00020\u00170W2\f\u0010X\u001a\b\u0012\u0004\u0012\u00020\u00170W2\u0006\u0010Y\u001a\u00020<H\u0002J\u0016\u0010Z\u001a\u00020.2\u0006\u0010[\u001a\u00020+2\u0006\u0010\\\u001a\u00020,J\u0010\u0010]\u001a\u00020.2\u0006\u0010^\u001a\u00020\u0017H\u0002J\u0006\u0010_\u001a\u00020.J\u0006\u0010`\u001a\u00020.J\n\u0010a\u001a\u0004\u0018\u00010\u0017H\u0002J\b\u0010b\u001a\u00020.H\u0002J\b\u0010c\u001a\u00020&H\u0002J\b\u0010d\u001a\u00020&H\u0002J\b\u0010e\u001a\u00020&H\u0002J\b\u0010f\u001a\u00020&H\u0002J\u0006\u0010g\u001a\u00020.J\u0006\u0010h\u001a\u00020.J\b\u0010i\u001a\u00020.H\u0002J\b\u0010j\u001a\u00020.H\u0002J\u0006\u0010k\u001a\u00020.J\u0014\u0010l\u001a\u00020.2\n\b\u0002\u0010U\u001a\u0004\u0018\u00010\u0017H\u0002J\u0010\u0010m\u001a\u00020.2\b\u0010U\u001a\u0004\u0018\u00010\u0017J\b\u0010n\u001a\u00020.H\u0002J\b\u0010o\u001a\u00020.H\u0002R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0015R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010\u001a\u001a\u00020\u00192\u0006\u0010\u0018\u001a\u00020\u0019@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001d\u0010\u001f\u001a\u0004\u0018\u00010 8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b#\u0010$\u001a\u0004\b!\u0010\"R\u000e\u0010%\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R:\u0010)\u001a\"\u0012\u0004\u0012\u00020+\u0012\u0004\u0012\u00020,\u0012\n\u0012\b\u0012\u0004\u0012\u00020.0-\u0012\u0004\u0012\u00020.\u0018\u00010*X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b/\u00100\"\u0004\b1\u00102R\u0010\u00103\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00104\u001a\b\u0012\u0004\u0012\u00020\u001705X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u00106\u001a\u00020&X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b7\u00108\"\u0004\b9\u0010:R\u000e\u0010;\u001a\u00020<X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010>\u001a\b\u0012\u0004\u0012\u00020\u00170?X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010B\u001a\u00020<X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010C\u001a\u00020<X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010D\u001a\u00020EX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006r"}, d2 = {"Lcom/weatherstartv/PhotoFrameController;", "", "context", "Landroid/content/Context;", "webView", "Landroid/webkit/WebView;", "slideshowView", "Lcom/weatherstartv/PhotoSlideshowView;", "clockOverlay", "Landroid/view/View;", "photosService", "Lcom/weatherstartv/GooglePhotosService;", "authService", "Lcom/weatherstartv/GooglePhotosAuthService;", "locationBridge", "Lcom/weatherstartv/LocationBridge;", "transitionView", "Lcom/weatherstartv/OnThe8sTransitionView;", "(Landroid/content/Context;Landroid/webkit/WebView;Lcom/weatherstartv/PhotoSlideshowView;Landroid/view/View;Lcom/weatherstartv/GooglePhotosService;Lcom/weatherstartv/GooglePhotosAuthService;Lcom/weatherstartv/LocationBridge;Lcom/weatherstartv/OnThe8sTransitionView;)V", "clockCheck", "com/weatherstartv/PhotoFrameController$clockCheck$1", "Lcom/weatherstartv/PhotoFrameController$clockCheck$1;", "currentDisplayedBitmap", "Landroid/graphics/Bitmap;", "<set-?>", "Lcom/weatherstartv/PhotoFrameController$Mode;", "currentMode", "getCurrentMode", "()Lcom/weatherstartv/PhotoFrameController$Mode;", "handler", "Landroid/os/Handler;", "handwritingFont", "Landroid/graphics/Typeface;", "getHandwritingFont", "()Landroid/graphics/Typeface;", "handwritingFont$delegate", "Lkotlin/Lazy;", "heatmapBuilding", "", "initialized", "lastWasComposed", "onShowPluginCard", "Lkotlin/Function3;", "Lcom/weatherstartv/PluginManager$PluginInfo;", "", "Lkotlin/Function0;", "", "getOnShowPluginCard", "()Lkotlin/jvm/functions/Function3;", "setOnShowPluginCard", "(Lkotlin/jvm/functions/Function3;)V", "pendingHeatmap", "photoHistory", "Ljava/util/ArrayDeque;", "pluginCardShowing", "getPluginCardShowing", "()Z", "setPluginCardShowing", "(Z)V", "pluginPhotoCounter", "", "preWeatherRefreshScheduled", "prefetchQueue", "Ljava/util/concurrent/LinkedBlockingQueue;", "prefetchRunning", "running", "slidesSinceCollage", "slidesSinceHeatmap", "weatherEndTime", "", "applyMusicState", "enabled", "buildCollageBitmap", "forcedMode", "buildComposedBitmap", "mode", "buildHeatmapBitmap", "finishSwitchToWeather", "wasRunning", "getNextBitmap", "getPreviousBitmap", "getReadyBitmap", "isRunning", "pause", "performPhotoSwitch", "firstBitmap", "pickClusteredOrAll", "", "candidates", "target", "presentPlugin", "plugin", "data", "rememberDisplayedBitmap", "next", "resetInitialization", "resume", "safeBuildCollage", "setupSlideshowCallbacks", "shouldMusicPlay", "shouldShowCollage", "shouldShowHeatmap", "shouldTtsPlay", "skipPhoto", "start", "startPhotoSlideshow", "startPrefetcher", "stop", "switchToPhotos", "switchToPhotosFromCallback", "switchToWeather", "triggerPreWeatherRefresh", "Companion", "Mode", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoFrameController {
    private static final long CLOCK_CHECK_INTERVAL = 1000;
    private static final String TAG = "PhotoFrameController";
    private static final long WEATHER_MAX_MS = 300000;
    private final GooglePhotosAuthService authService;
    private final PhotoFrameController$clockCheck$1 clockCheck;
    private final View clockOverlay;
    private final Context context;
    private Bitmap currentDisplayedBitmap;
    private Mode currentMode;
    private final Handler handler;

    /* JADX INFO: renamed from: handwritingFont$delegate, reason: from kotlin metadata */
    private final Lazy handwritingFont;
    private volatile boolean heatmapBuilding;
    private boolean initialized;
    private boolean lastWasComposed;
    private final LocationBridge locationBridge;
    private Function3<? super PluginManager.PluginInfo, ? super String, ? super Function0<Unit>, Unit> onShowPluginCard;
    private volatile Bitmap pendingHeatmap;
    private final ArrayDeque<Bitmap> photoHistory;
    private final GooglePhotosService photosService;
    private volatile boolean pluginCardShowing;
    private int pluginPhotoCounter;
    private boolean preWeatherRefreshScheduled;
    private final LinkedBlockingQueue<Bitmap> prefetchQueue;
    private volatile boolean prefetchRunning;
    private boolean running;
    private int slidesSinceCollage;
    private int slidesSinceHeatmap;
    private final PhotoSlideshowView slideshowView;
    private final OnThe8sTransitionView transitionView;
    private long weatherEndTime;
    private final WebView webView;

    /* JADX INFO: compiled from: PhotoFrameController.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0004\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004¨\u0006\u0005"}, d2 = {"Lcom/weatherstartv/PhotoFrameController$Mode;", "", "(Ljava/lang/String;I)V", "PHOTO", "WEATHER", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Mode {
        PHOTO,
        WEATHER;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Mode> getEntries() {
            return $ENTRIES;
        }
    }

    public final Mode getCurrentMode() {
        return this.currentMode;
    }

    public final Function3<PluginManager.PluginInfo, String, Function0<Unit>, Unit> getOnShowPluginCard() {
        return this.onShowPluginCard;
    }

    public final boolean getPluginCardShowing() {
        return this.pluginCardShowing;
    }

    /* JADX INFO: renamed from: isRunning, reason: from getter */
    public final boolean getRunning() {
        return this.running;
    }

    public final void setOnShowPluginCard(Function3<? super PluginManager.PluginInfo, ? super String, ? super Function0<Unit>, Unit> function3) {
        this.onShowPluginCard = function3;
    }

    public final void setPluginCardShowing(boolean z) {
        this.pluginCardShowing = z;
    }

    /* JADX WARN: Type inference failed for: r2v5, types: [com.weatherstartv.PhotoFrameController$clockCheck$1] */
    public PhotoFrameController(Context context, WebView webView, PhotoSlideshowView slideshowView, View clockOverlay, GooglePhotosService photosService, GooglePhotosAuthService authService, LocationBridge locationBridge, OnThe8sTransitionView onThe8sTransitionView) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(webView, "webView");
        Intrinsics.checkNotNullParameter(slideshowView, "slideshowView");
        Intrinsics.checkNotNullParameter(clockOverlay, "clockOverlay");
        Intrinsics.checkNotNullParameter(photosService, "photosService");
        Intrinsics.checkNotNullParameter(authService, "authService");
        this.context = context;
        this.webView = webView;
        this.slideshowView = slideshowView;
        this.clockOverlay = clockOverlay;
        this.photosService = photosService;
        this.authService = authService;
        this.locationBridge = locationBridge;
        this.transitionView = onThe8sTransitionView;
        this.currentMode = Mode.WEATHER;
        this.handler = new Handler(Looper.getMainLooper());
        this.prefetchQueue = new LinkedBlockingQueue<>(5);
        this.photoHistory = new ArrayDeque<>();
        this.clockCheck = new Runnable() { // from class: com.weatherstartv.PhotoFrameController$clockCheck$1

            /* JADX INFO: compiled from: PhotoFrameController.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[PhotoFrameController.Mode.values().length];
                    try {
                        iArr[PhotoFrameController.Mode.PHOTO.ordinal()] = 1;
                    } catch (NoSuchFieldError unused) {
                    }
                    try {
                        iArr[PhotoFrameController.Mode.WEATHER.ordinal()] = 2;
                    } catch (NoSuchFieldError unused2) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // java.lang.Runnable
            public void run() {
                MainActivity mainActivity;
                if (this.this$0.running) {
                    Calendar calendar = Calendar.getInstance();
                    int i = calendar.get(12) % 10;
                    int i2 = calendar.get(13);
                    int i3 = WhenMappings.$EnumSwitchMapping$0[this.this$0.getCurrentMode().ordinal()];
                    if (i3 == 1) {
                        if (i == 8 && i2 < 2) {
                            this.this$0.switchToWeather();
                        }
                        if (i == 6 && i2 < 2 && !this.this$0.preWeatherRefreshScheduled) {
                            this.this$0.preWeatherRefreshScheduled = true;
                            this.this$0.triggerPreWeatherRefresh();
                            Context context2 = this.this$0.context;
                            MainActivity mainActivity2 = context2 instanceof MainActivity ? (MainActivity) context2 : null;
                            if (mainActivity2 != null) {
                                mainActivity2.cacheWeatherData();
                            }
                        }
                        if (i != 6) {
                            this.this$0.preWeatherRefreshScheduled = false;
                        }
                        if (i2 == 0) {
                            Context context3 = this.this$0.context;
                            mainActivity = context3 instanceof MainActivity ? (MainActivity) context3 : null;
                            if (mainActivity != null) {
                                mainActivity.cacheWeatherData();
                            }
                        }
                        if (!this.this$0.prefetchRunning) {
                            this.this$0.startPrefetcher();
                        }
                    } else if (i3 == 2) {
                        long jCurrentTimeMillis = this.this$0.weatherEndTime - System.currentTimeMillis();
                        if (i2 == 0 || i2 == 30) {
                            Context context4 = this.this$0.context;
                            mainActivity = context4 instanceof MainActivity ? (MainActivity) context4 : null;
                            if (mainActivity != null) {
                                mainActivity.cacheWeatherData();
                            }
                        }
                        if (this.this$0.clockOverlay.getVisibility() != 8) {
                            this.this$0.clockOverlay.setVisibility(8);
                        }
                        if (!this.this$0.prefetchRunning) {
                            this.this$0.startPrefetcher();
                        }
                        if (System.currentTimeMillis() - (this.this$0.weatherEndTime - 300000) > 120000 && i >= 1 && i <= 6) {
                            Log.w("PhotoFrameController", "Weather clock fallback — minute digit " + i + ", forcing switch to photos");
                            this.this$0.switchToPhotos((Bitmap) this.this$0.prefetchQueue.poll());
                        }
                        if (jCurrentTimeMillis <= 0) {
                            Log.w("PhotoFrameController", "Weather max time reached — forcing switch to photos");
                            this.this$0.switchToPhotos((Bitmap) this.this$0.prefetchQueue.poll());
                        }
                    }
                    this.this$0.handler.postDelayed(this, 1000L);
                }
            }
        };
        this.handwritingFont = LazyKt.lazy(new Function0<Typeface>() { // from class: com.weatherstartv.PhotoFrameController$handwritingFont$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Typeface invoke() {
                try {
                    return Typeface.createFromAsset(this.this$0.context.getAssets(), "fonts/Caveat.ttf");
                } catch (Exception e) {
                    Log.w("PhotoFrameController", "Caveat font load failed: " + e.getMessage());
                    return null;
                }
            }
        });
    }

    public /* synthetic */ PhotoFrameController(Context context, WebView webView, PhotoSlideshowView photoSlideshowView, View view, GooglePhotosService googlePhotosService, GooglePhotosAuthService googlePhotosAuthService, LocationBridge locationBridge, OnThe8sTransitionView onThe8sTransitionView, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, webView, photoSlideshowView, view, googlePhotosService, googlePhotosAuthService, (i & 64) != 0 ? null : locationBridge, (i & 128) != 0 ? null : onThe8sTransitionView);
    }

    private final boolean shouldMusicPlay() {
        String string = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("music_enabled", "1");
        if (string == null) {
            string = "1";
        }
        boolean zAreEqual = Intrinsics.areEqual(string, "1");
        LocationBridge locationBridge = this.locationBridge;
        return zAreEqual && !(locationBridge != null && locationBridge.isNightMode());
    }

    private final boolean shouldTtsPlay() {
        LocationBridge locationBridge = this.locationBridge;
        boolean z = false;
        if (locationBridge != null && locationBridge.isNightMode()) {
            z = true;
        }
        return !z;
    }

    private final void applyMusicState(boolean enabled) {
        final boolean z = enabled && shouldMusicPlay();
        Log.d(TAG, "applyMusicState: requested=" + enabled + ", shouldPlay=" + shouldMusicPlay() + ", actual=" + z);
        this.webView.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.applyMusicState$lambda$0(this.f$0, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void applyMusicState$lambda$0(PhotoFrameController this$0, boolean z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window.musicSetEnabled)window.musicSetEnabled(" + z + ");", null);
    }

    public final void start() {
        if (this.running) {
            return;
        }
        if (!this.photosService.hasPotentialSources()) {
            Log.w(TAG, "No photo sources available");
            return;
        }
        this.running = true;
        Log.d(TAG, "Starting photo frame controller");
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.start$lambda$6(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$6(final PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            if (!this$0.initialized) {
                if (!this$0.photosService.initialize()) {
                    Log.w(TAG, "Failed to initialize photos service");
                    this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            PhotoFrameController.start$lambda$6$lambda$1(this.f$0);
                        }
                    });
                    return;
                }
                this$0.initialized = true;
            }
            final Bitmap bitmapAdvanceToNext = this$0.photosService.advanceToNext();
            if (bitmapAdvanceToNext == null) {
                Log.w(TAG, "No photos available");
                this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhotoFrameController.start$lambda$6$lambda$2(this.f$0);
                    }
                });
            } else {
                this$0.startPrefetcher();
                this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhotoFrameController.start$lambda$6$lambda$3(this.f$0, bitmapAdvanceToNext);
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Photo init error: " + e.getMessage());
            this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.start$lambda$6$lambda$5(this.f$0);
                }
            });
        } catch (OutOfMemoryError unused) {
            Log.e(TAG, "Photo init OOM");
            System.gc();
            this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.start$lambda$6$lambda$4(this.f$0);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$6$lambda$1(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.stop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$6$lambda$2(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.stop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$6$lambda$3(PhotoFrameController this$0, Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.running) {
            this$0.switchToPhotos(bitmap);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$6$lambda$4(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.stop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$6$lambda$5(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.stop();
    }

    public final void stop() {
        this.running = false;
        this.prefetchRunning = false;
        this.handler.removeCallbacks(this.clockCheck);
        this.slideshowView.stopSlideshow();
        this.prefetchQueue.clear();
        this.photoHistory.clear();
        this.currentDisplayedBitmap = null;
        this.pendingHeatmap = null;
        this.slidesSinceCollage = 0;
        this.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.stop$lambda$7(this.f$0);
            }
        });
        Log.d(TAG, "Stopped photo frame controller");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void stop$lambda$7(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        LocationBridge locationBridge = this$0.locationBridge;
        if (locationBridge != null) {
            locationBridge.setTtsMuted(!this$0.shouldTtsPlay());
        }
        this$0.webView.resumeTimers();
        this$0.webView.onResume();
        this$0.webView.setVisibility(0);
        this$0.slideshowView.setVisibility(8);
        this$0.clockOverlay.setVisibility(8);
        this$0.applyMusicState(true);
    }

    public final void skipPhoto() {
        if (this.currentMode == Mode.PHOTO) {
            this.slideshowView.skipToNext();
        }
    }

    public final Bitmap getReadyBitmap() {
        return this.prefetchQueue.poll();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void switchToPhotosFromCallback$lambda$8(PhotoFrameController this$0, Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.switchToPhotos(bitmap);
    }

    public final void switchToPhotosFromCallback(final Bitmap firstBitmap) {
        this.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.switchToPhotosFromCallback$lambda$8(this.f$0, firstBitmap);
            }
        });
    }

    public final void pause() {
        if (this.running) {
            this.handler.removeCallbacks(this.clockCheck);
            this.slideshowView.stopSlideshow();
        }
    }

    public final void resume() {
        if (this.running) {
            if (this.currentMode == Mode.PHOTO) {
                startPhotoSlideshow();
            }
            this.handler.removeCallbacks(this.clockCheck);
            this.handler.post(this.clockCheck);
        }
    }

    static /* synthetic */ void switchToPhotos$default(PhotoFrameController photoFrameController, Bitmap bitmap, int i, Object obj) {
        if ((i & 1) != 0) {
            bitmap = null;
        }
        photoFrameController.switchToPhotos(bitmap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void switchToPhotos(final Bitmap firstBitmap) {
        if (this.running) {
            this.currentMode = Mode.PHOTO;
            StringBuilder sb = new StringBuilder("Switching to PHOTO mode (bitmap=");
            sb.append(firstBitmap != null ? "ready" : "null");
            sb.append(')');
            Log.d(TAG, sb.toString());
            Context context = this.context;
            MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            if (mainActivity != null) {
                mainActivity.cacheWeatherData();
            }
            if (firstBitmap != null) {
                this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda8
                    @Override // java.lang.Runnable
                    public final void run() throws InterruptedException {
                        PhotoFrameController.switchToPhotos$lambda$9(this.f$0, firstBitmap);
                    }
                }, 500L);
            } else {
                new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda9
                    @Override // java.lang.Runnable
                    public final void run() throws InterruptedException {
                        PhotoFrameController.switchToPhotos$lambda$11(this.f$0);
                    }
                }).start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void switchToPhotos$lambda$9(PhotoFrameController this$0, Bitmap bitmap) throws InterruptedException {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.running && this$0.currentMode == Mode.PHOTO) {
            this$0.performPhotoSwitch(bitmap);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void switchToPhotos$lambda$11(final PhotoFrameController this$0) throws InterruptedException {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        final Bitmap bitmapPoll = this$0.prefetchQueue.poll(2L, TimeUnit.SECONDS);
        if (bitmapPoll == null) {
            try {
                bitmapPoll = this$0.photosService.advanceToNext();
            } catch (Exception e) {
                Log.e(TAG, "Failed to load photo: " + e.getMessage());
                bitmapPoll = null;
            }
        }
        this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() throws InterruptedException {
                PhotoFrameController.switchToPhotos$lambda$11$lambda$10(this.f$0, bitmapPoll);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void switchToPhotos$lambda$11$lambda$10(PhotoFrameController this$0, Bitmap bitmap) throws InterruptedException {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.running && this$0.currentMode == Mode.PHOTO) {
            this$0.performPhotoSwitch(bitmap);
        }
    }

    static /* synthetic */ void performPhotoSwitch$default(PhotoFrameController photoFrameController, Bitmap bitmap, int i, Object obj) throws InterruptedException {
        if ((i & 1) != 0) {
            bitmap = null;
        }
        photoFrameController.performPhotoSwitch(bitmap);
    }

    private final void performPhotoSwitch(Bitmap firstBitmap) throws InterruptedException {
        applyMusicState(false);
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge != null) {
            locationBridge.setTtsMuted(true);
        }
        this.slideshowView.setAlpha(0.0f);
        this.slideshowView.setVisibility(0);
        this.clockOverlay.setAlpha(0.0f);
        this.clockOverlay.setVisibility(0);
        this.slideshowView.animate().alpha(1.0f).setDuration(800L).start();
        this.clockOverlay.animate().alpha(1.0f).setDuration(800L).start();
        this.webView.animate().alpha(0.0f).setDuration(800L).withEndAction(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.performPhotoSwitch$lambda$12(this.f$0);
            }
        }).start();
        setupSlideshowCallbacks();
        if (firstBitmap != null) {
            this.currentDisplayedBitmap = firstBitmap;
            this.slideshowView.startSlideshow(firstBitmap);
        } else {
            Log.w(TAG, "No prefetched bitmap — starting slideshow from scratch");
            startPhotoSlideshow();
        }
        if (!this.prefetchRunning) {
            startPrefetcher();
        }
        this.handler.removeCallbacks(this.clockCheck);
        this.handler.post(this.clockCheck);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void performPhotoSwitch$lambda$12(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.setVisibility(8);
        this$0.webView.setAlpha(1.0f);
        this$0.webView.onPause();
        this$0.webView.pauseTimers();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void switchToWeather() {
        final boolean z = this.running;
        this.currentMode = Mode.WEATHER;
        this.weatherEndTime = System.currentTimeMillis() + WEATHER_MAX_MS;
        Log.d(TAG, "Switching to WEATHER mode (scheduled=" + z + ')');
        if (z && this.transitionView != null) {
            this.slideshowView.stopSlideshow();
            this.slideshowView.setVisibility(8);
            this.clockOverlay.setVisibility(8);
            this.transitionView.setOnTransitionComplete(new Function0<Unit>() { // from class: com.weatherstartv.PhotoFrameController.switchToWeather.1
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
                    PhotoFrameController.this.finishSwitchToWeather(z);
                }
            });
            this.transitionView.showTransition(this.photosService);
            LocationBridge locationBridge = this.locationBridge;
            if (locationBridge != null) {
                locationBridge.speak("Now it's time for your Local on the 8's");
                return;
            }
            return;
        }
        finishSwitchToWeather(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void finishSwitchToWeather(boolean wasRunning) {
        this.webView.resumeTimers();
        this.webView.onResume();
        this.webView.setVisibility(0);
        this.slideshowView.setVisibility(8);
        this.clockOverlay.setVisibility(8);
        this.slideshowView.stopSlideshow();
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge != null) {
            locationBridge.setTtsMuted(!shouldTtsPlay());
        }
        applyMusicState(true);
        long[] jArr = {CLOCK_CHECK_INTERVAL, 3000};
        for (int i = 0; i < 2; i++) {
            this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda19
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.finishSwitchToWeather$lambda$13(this.f$0);
                }
            }, jArr[i]);
        }
        if (wasRunning) {
            final String str = "(function(){window._ot8OnCycleComplete=function(){  if(window.Android&&window.Android.onWeatherCycleComplete){    window.Android.onWeatherCycleComplete();  }};window._ot8CycleActive=true;if(window.resetDisplayCycle)window.resetDisplayCycle();})()";
            this.webView.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda20
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.finishSwitchToWeather$lambda$14(this.f$0, str);
                }
            });
            this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.finishSwitchToWeather$lambda$16(this.f$0, str);
                }
            }, 2000L);
        }
        if (wasRunning && this.photosService.needsRefresh()) {
            new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda22
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.finishSwitchToWeather$lambda$17(this.f$0);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void finishSwitchToWeather$lambda$13(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.applyMusicState(true);
        LocationBridge locationBridge = this$0.locationBridge;
        if (locationBridge != null) {
            locationBridge.setTtsMuted(!this$0.shouldTtsPlay());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void finishSwitchToWeather$lambda$14(PhotoFrameController this$0, String jsSetup) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(jsSetup, "$jsSetup");
        this$0.webView.evaluateJavascript(jsSetup, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void finishSwitchToWeather$lambda$16(final PhotoFrameController this$0, final String jsSetup) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(jsSetup, "$jsSetup");
        this$0.webView.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.finishSwitchToWeather$lambda$16$lambda$15(this.f$0, jsSetup);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void finishSwitchToWeather$lambda$16$lambda$15(PhotoFrameController this$0, String jsSetup) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(jsSetup, "$jsSetup");
        this$0.webView.evaluateJavascript(jsSetup, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void finishSwitchToWeather$lambda$17(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            this$0.photosService.refreshMediaItems();
        } catch (Exception e) {
            Log.e(TAG, "Media refresh error: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startPrefetcher() {
        if (this.prefetchRunning) {
            return;
        }
        this.prefetchRunning = true;
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.startPrefetcher$lambda$18(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startPrefetcher$lambda$18(PhotoFrameController this$0) {
        Integer intOrNull;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Log.d(TAG, "Prefetcher started");
        while (this$0.prefetchRunning && this$0.running) {
            try {
                try {
                    if (this$0.prefetchQueue.size() < 5) {
                        Bitmap bitmapAdvanceToNext = this$0.photosService.advanceToNext();
                        if (bitmapAdvanceToNext != null) {
                            this$0.slideshowView.precomputeSaliency(bitmapAdvanceToNext);
                            this$0.prefetchQueue.offer(bitmapAdvanceToNext, 2L, TimeUnit.SECONDS);
                        } else {
                            Thread.sleep(500L);
                        }
                    } else {
                        Thread.sleep(200L);
                    }
                    if (!this$0.heatmapBuilding && this$0.pendingHeatmap == null) {
                        SharedPreferences sharedPreferences = this$0.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
                        String string = sharedPreferences.getString("photo_heatmap_enabled", "true");
                        if (string == null) {
                            string = "true";
                        }
                        boolean zAreEqual = Intrinsics.areEqual(string, "true");
                        String string2 = sharedPreferences.getString("photo_heatmap_frequency", "20");
                        int iCoerceAtLeast = RangesKt.coerceAtLeast((string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 20 : intOrNull.intValue(), 5);
                        if (zAreEqual && this$0.slidesSinceHeatmap >= iCoerceAtLeast - 2) {
                            this$0.heatmapBuilding = true;
                            try {
                                this$0.pendingHeatmap = this$0.buildHeatmapBitmap();
                                this$0.heatmapBuilding = false;
                            } catch (Throwable th) {
                                this$0.heatmapBuilding = false;
                                throw th;
                            }
                        }
                    }
                } catch (InterruptedException unused) {
                } catch (Exception e) {
                    Log.e(TAG, "Prefetch error: " + e.getMessage());
                    Thread.sleep(CLOCK_CHECK_INTERVAL);
                } catch (OutOfMemoryError unused2) {
                    Log.e(TAG, "Prefetch OOM — clearing queue and backing off");
                    this$0.prefetchQueue.clear();
                    System.gc();
                    Thread.sleep(3000L);
                }
            } catch (Throwable th2) {
                this$0.prefetchRunning = false;
                throw th2;
            }
        }
        this$0.prefetchRunning = false;
        Log.d(TAG, "Prefetcher stopped");
    }

    public final void presentPlugin(final PluginManager.PluginInfo plugin, final String data) {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        Intrinsics.checkNotNullParameter(data, "data");
        this.pluginCardShowing = true;
        this.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.presentPlugin$lambda$19(this.f$0, plugin, data);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void presentPlugin$lambda$19(PhotoFrameController this$0, PluginManager.PluginInfo plugin, String data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(plugin, "$plugin");
        Intrinsics.checkNotNullParameter(data, "$data");
        this$0.slideshowView.stopSlideshow();
        Function3<? super PluginManager.PluginInfo, ? super String, ? super Function0<Unit>, Unit> function3 = this$0.onShowPluginCard;
        if (function3 != null) {
            function3.invoke(plugin, data, new PhotoFrameController$presentPlugin$1$1(this$0));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Bitmap getNextBitmap() {
        Bitmap bitmapSafeBuildCollage;
        PluginManager pluginManager;
        this.pluginPhotoCounter++;
        Context context = this.context;
        Bitmap bitmap = null;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        Pair<PluginManager.PluginInfo, String> nextPhotoPlugin = (mainActivity == null || (pluginManager = mainActivity.getPluginManager()) == null) ? null : pluginManager.getNextPhotoPlugin();
        if (nextPhotoPlugin != null) {
            presentPlugin(nextPhotoPlugin.component1(), nextPhotoPlugin.component2());
            return null;
        }
        this.slidesSinceCollage++;
        this.slidesSinceHeatmap++;
        try {
            if (shouldShowHeatmap()) {
                bitmapSafeBuildCollage = this.pendingHeatmap;
                if (bitmapSafeBuildCollage != null) {
                    this.pendingHeatmap = null;
                    this.slidesSinceHeatmap = 0;
                } else {
                    this.slidesSinceHeatmap--;
                    if (shouldShowCollage()) {
                        bitmapSafeBuildCollage = safeBuildCollage();
                    }
                }
                bitmap = bitmapSafeBuildCollage;
            } else if (shouldShowCollage()) {
                bitmapSafeBuildCollage = safeBuildCollage();
                bitmap = bitmapSafeBuildCollage;
            }
        } catch (OutOfMemoryError e) {
            Log.w(TAG, "composed-slide OOM: " + e.getMessage());
        }
        Bitmap bitmapPoll = bitmap == null ? this.prefetchQueue.poll(500L, TimeUnit.MILLISECONDS) : bitmap;
        if (bitmapPoll != null) {
            this.lastWasComposed = bitmap != null;
            rememberDisplayedBitmap(bitmapPoll);
        }
        return bitmapPoll;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Bitmap getPreviousBitmap() {
        if (this.photoHistory.isEmpty()) {
            return null;
        }
        Bitmap bitmapRemoveLast = this.photoHistory.removeLast();
        this.currentDisplayedBitmap = bitmapRemoveLast;
        return bitmapRemoveLast;
    }

    private final void setupSlideshowCallbacks() {
        this.slideshowView.setOnNeedNextPhoto(new Function0<Bitmap>() { // from class: com.weatherstartv.PhotoFrameController.setupSlideshowCallbacks.1
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Bitmap invoke() {
                return PhotoFrameController.this.getNextBitmap();
            }
        });
        this.slideshowView.setOnNeedPrevPhoto(new Function0<Bitmap>() { // from class: com.weatherstartv.PhotoFrameController.setupSlideshowCallbacks.2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Bitmap invoke() {
                Bitmap previousBitmap = PhotoFrameController.this.getPreviousBitmap();
                return previousBitmap == null ? PhotoFrameController.this.getNextBitmap() : previousBitmap;
            }
        });
        this.slideshowView.setMediaKindResolver(new Function1<Bitmap, GooglePhotosService.MediaKind>() { // from class: com.weatherstartv.PhotoFrameController.setupSlideshowCallbacks.3
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public final GooglePhotosService.MediaKind invoke(Bitmap bmp) {
                Intrinsics.checkNotNullParameter(bmp, "bmp");
                return PhotoFrameController.this.photosService.getMediaKind(bmp);
            }
        });
        this.slideshowView.setMediaUriResolver(new Function1<Bitmap, Uri>() { // from class: com.weatherstartv.PhotoFrameController.setupSlideshowCallbacks.4
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public final Uri invoke(Bitmap bmp) {
                Intrinsics.checkNotNullParameter(bmp, "bmp");
                return PhotoFrameController.this.photosService.getMediaUri(bmp);
            }
        });
        this.slideshowView.setOnExitRequested(new Function0<Unit>() { // from class: com.weatherstartv.PhotoFrameController.setupSlideshowCallbacks.5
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
                Log.d(PhotoFrameController.TAG, "Exit requested by long-press");
                PhotoFrameController.this.stop();
            }
        });
        final Ref.FloatRef floatRef = new Ref.FloatRef();
        this.slideshowView.setOnPhotoFillsScreen(new Function1<Float, Unit>() { // from class: com.weatherstartv.PhotoFrameController.setupSlideshowCallbacks.6
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Float f) {
                invoke(f.floatValue());
                return Unit.INSTANCE;
            }

            public final void invoke(float f) {
                Ref.FloatRef floatRef2 = floatRef;
                floatRef2.element = (floatRef2.element * 0.75f) + (f * 0.25f);
                this.clockOverlay.setAlpha(RangesKt.coerceIn(1.0f - (floatRef.element * 0.8f), 0.2f, 1.0f));
            }
        });
        this.clockOverlay.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda23
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.setupSlideshowCallbacks$lambda$20(this.f$0);
            }
        });
        String string = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("photo_show_exif_location", "true");
        if (string == null) {
            string = "true";
        }
        boolean zAreEqual = Intrinsics.areEqual(string, "true");
        this.slideshowView.setShowExifLocation(zAreEqual);
        this.slideshowView.setOnPhotoDisplayed(new AnonymousClass8(zAreEqual));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupSlideshowCallbacks$lambda$20(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.slideshowView.setClockBounds(new RectF(this$0.clockOverlay.getLeft(), this$0.clockOverlay.getTop(), this$0.clockOverlay.getRight(), this$0.clockOverlay.getBottom()));
    }

    /* JADX INFO: renamed from: com.weatherstartv.PhotoFrameController$setupSlideshowCallbacks$8, reason: invalid class name */
    /* JADX INFO: compiled from: PhotoFrameController.kt */
    @Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0010\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class AnonymousClass8 extends Lambda implements Function0<Unit> {
        final /* synthetic */ boolean $showExif;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass8(boolean z) {
            super(0);
            this.$showExif = z;
        }

        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            if (PhotoFrameController.this.lastWasComposed) {
                Handler handler = PhotoFrameController.this.handler;
                final PhotoFrameController photoFrameController = PhotoFrameController.this;
                handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$setupSlideshowCallbacks$8$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhotoFrameController.AnonymousClass8.invoke$lambda$0(photoFrameController);
                    }
                });
            } else {
                final Bitmap bitmap = PhotoFrameController.this.currentDisplayedBitmap;
                final boolean z = this.$showExif;
                final PhotoFrameController photoFrameController2 = PhotoFrameController.this;
                new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$setupSlideshowCallbacks$8$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhotoFrameController.AnonymousClass8.invoke$lambda$6(z, photoFrameController2, bitmap);
                    }
                }).start();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(PhotoFrameController this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.slideshowView.setCaption(null, null);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$6(boolean z, final PhotoFrameController this$0, final Bitmap bitmap) {
            String lastPhotoExifLocation;
            String str;
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            String str2 = null;
            if (z) {
                try {
                    lastPhotoExifLocation = this$0.photosService.getLastPhotoExifLocation();
                } catch (Exception e) {
                    Log.d(PhotoFrameController.TAG, "EXIF error: " + e.getMessage());
                    this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$setupSlideshowCallbacks$8$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() {
                            PhotoFrameController.AnonymousClass8.invoke$lambda$6$lambda$5(this$0);
                        }
                    });
                    return;
                }
            } else {
                lastPhotoExifLocation = null;
            }
            String onThisDayText = this$0.photosService.getOnThisDayText();
            String lastPhotoExifDate = this$0.photosService.getLastPhotoExifDate();
            if (lastPhotoExifDate != null) {
                try {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM d, yyyy", Locale.US);
                    Date date = simpleDateFormat.parse(lastPhotoExifDate);
                    if (date == null) {
                        str = null;
                    } else {
                        Intrinsics.checkNotNull(date);
                        str = simpleDateFormat2.format(date);
                    }
                } catch (Exception unused) {
                }
            } else {
                str = null;
            }
            StringBuilder sb = new StringBuilder();
            if (lastPhotoExifLocation != null) {
                sb.append(lastPhotoExifLocation);
            }
            if (str != null) {
                if (sb.length() > 0) {
                    sb.append(" — ");
                }
                sb.append(str);
            }
            if (onThisDayText != null) {
                if (sb.length() > 0) {
                    sb.append(" · ");
                }
                sb.append(onThisDayText);
            }
            String string = sb.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            String str3 = string;
            if (str3.length() != 0) {
                str2 = str3;
            }
            final String str4 = str2;
            this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$setupSlideshowCallbacks$8$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.AnonymousClass8.invoke$lambda$6$lambda$4(this$0, str4, bitmap);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$6$lambda$4(PhotoFrameController this$0, String str, Bitmap bitmap) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.slideshowView.setCaption(str, bitmap);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$6$lambda$5(PhotoFrameController this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.slideshowView.setCaption(null, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startPhotoSlideshow() throws InterruptedException {
        setupSlideshowCallbacks();
        Bitmap bitmapPoll = this.prefetchQueue.poll(1L, TimeUnit.SECONDS);
        if (bitmapPoll == null) {
            bitmapPoll = this.photosService.getCurrentBitmap();
        }
        if (bitmapPoll != null) {
            this.currentDisplayedBitmap = bitmapPoll;
            this.slideshowView.startSlideshow(bitmapPoll);
        } else {
            new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.startPhotoSlideshow$lambda$22(this.f$0);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startPhotoSlideshow$lambda$22(final PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            final Bitmap bitmapPoll = this$0.prefetchQueue.poll(3L, TimeUnit.SECONDS);
            if (bitmapPoll == null) {
                bitmapPoll = this$0.photosService.advanceToNext();
            }
            this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoFrameController.startPhotoSlideshow$lambda$22$lambda$21(this.f$0, bitmapPoll);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Photo fetch error: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startPhotoSlideshow$lambda$22$lambda$21(PhotoFrameController this$0, Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (!this$0.running || bitmap == null) {
            return;
        }
        this$0.currentDisplayedBitmap = bitmap;
        this$0.slideshowView.startSlideshow(bitmap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void triggerPreWeatherRefresh() {
        Log.d(TAG, "Pre-weather refresh");
        this.webView.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController.triggerPreWeatherRefresh$lambda$23(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void triggerPreWeatherRefresh$lambda$23(PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window.refreshDisplays)window.refreshDisplays();", null);
    }

    public final void resetInitialization() {
        this.initialized = false;
        this.photosService.release();
    }

    private final boolean shouldShowCollage() {
        Integer intOrNull;
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string = sharedPreferences.getString("photo_collage_enabled", "true");
        if (string == null) {
            string = "true";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            return false;
        }
        String string2 = sharedPreferences.getString("photo_collage_frequency", "5");
        return this.slidesSinceCollage >= RangesKt.coerceAtLeast((string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 5 : intOrNull.intValue(), 2);
    }

    private final boolean shouldShowHeatmap() {
        Integer intOrNull;
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string = sharedPreferences.getString("photo_heatmap_enabled", "true");
        if (string == null) {
            string = "true";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            return false;
        }
        String string2 = sharedPreferences.getString("photo_heatmap_frequency", "20");
        return this.slidesSinceHeatmap >= RangesKt.coerceAtLeast((string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 20 : intOrNull.intValue(), 5);
    }

    private final Bitmap safeBuildCollage() {
        try {
            return buildCollageBitmap$default(this, null, 1, null);
        } catch (OutOfMemoryError e) {
            Log.w(TAG, "collage OOM swallowed: " + e.getMessage());
            return null;
        }
    }

    public final Bitmap buildComposedBitmap(String mode) {
        Intrinsics.checkNotNullParameter(mode, "mode");
        return buildCollageBitmap(mode);
    }

    static /* synthetic */ Bitmap buildCollageBitmap$default(PhotoFrameController photoFrameController, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            str = null;
        }
        return photoFrameController.buildCollageBitmap(str);
    }

    private final Bitmap buildCollageBitmap(String forcedMode) {
        Bitmap bitmapPoll;
        int width = this.slideshowView.getWidth() > 0 ? this.slideshowView.getWidth() : 1280;
        int height = this.slideshowView.getHeight() > 0 ? this.slideshowView.getHeight() : 800;
        int photoCount = this.photosService.getPhotoCount();
        if (photoCount < 2) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        for (int i = 0; arrayList.size() < Math.min(8, photoCount) && i < 16 && ((bitmapPoll = this.prefetchQueue.poll()) != null || (bitmapPoll = this.photosService.advanceToNext()) != null); i++) {
            int width2 = (bitmapPoll.getWidth() * 10000) + bitmapPoll.getHeight() + bitmapPoll.getPixel(bitmapPoll.getWidth() / 2, bitmapPoll.getHeight() / 2);
            if (!linkedHashSet.contains(Integer.valueOf(width2))) {
                linkedHashSet.add(Integer.valueOf(width2));
                arrayList.add(bitmapPoll);
            }
        }
        if (arrayList.size() < 2) {
            return null;
        }
        if (forcedMode == null) {
            this.slidesSinceCollage = 0;
        }
        List<Bitmap> listPickClusteredOrAll = pickClusteredOrAll(arrayList, 4);
        List<Bitmap> list = listPickClusteredOrAll;
        ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            arrayList2.add(this.slideshowView.getSaliencyCenter((Bitmap) it.next()));
        }
        ArrayList arrayList3 = arrayList2;
        ArrayList arrayList4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it2 = list.iterator();
        while (it2.hasNext()) {
            arrayList4.add(this.photosService.getExifDateRaw((Bitmap) it2.next()));
        }
        PhotoComposer.Input input = new PhotoComposer.Input(listPickClusteredOrAll, width, height, arrayList3, arrayList4, getHandwritingFont(), null, 64, null);
        if (forcedMode != null) {
            return PhotoComposer.INSTANCE.renderMode(forcedMode, input);
        }
        String string = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("photo_compose_modes", "");
        List listSplit$default = StringsKt.split$default((CharSequence) (string != null ? string : ""), new char[]{','}, false, 0, 6, (Object) null);
        ArrayList arrayList5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
        Iterator it3 = listSplit$default.iterator();
        while (it3.hasNext()) {
            String lowerCase = StringsKt.trim((CharSequence) it3.next()).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList5.add(lowerCase);
        }
        ArrayList arrayList6 = new ArrayList();
        for (Object obj : arrayList5) {
            if (((String) obj).length() > 0) {
                arrayList6.add(obj);
            }
        }
        Set<String> set = CollectionsKt.toSet(arrayList6);
        if (set.isEmpty()) {
            List<Pair<String, Integer>> modes = PhotoComposer.INSTANCE.getMODES();
            ArrayList arrayList7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(modes, 10));
            Iterator<T> it4 = modes.iterator();
            while (it4.hasNext()) {
                arrayList7.add((String) ((Pair) it4.next()).getFirst());
            }
            set = CollectionsKt.toSet(arrayList7);
        }
        return PhotoComposer.INSTANCE.render(input, set);
    }

    private final List<Bitmap> pickClusteredOrAll(List<Bitmap> candidates, int target) {
        Object next;
        if (candidates.size() <= 2) {
            return candidates;
        }
        List<Bitmap> list = candidates;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Object obj : list) {
            String exifDateRaw = this.photosService.getExifDateRaw((Bitmap) obj);
            if (exifDateRaw == null) {
                exifDateRaw = "";
            }
            String strTake = StringsKt.take(exifDateRaw, 10);
            Object obj2 = linkedHashMap.get(strTake);
            if (obj2 == null) {
                obj2 = (List) new ArrayList();
                linkedHashMap.put(strTake, obj2);
            }
            ((List) obj2).add(obj);
        }
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            if ((!StringsKt.isBlank((CharSequence) entry.getKey())) && ((List) entry.getValue()).size() >= 2) {
                linkedHashMap2.put(entry.getKey(), entry.getValue());
            }
        }
        Iterator it = linkedHashMap2.entrySet().iterator();
        if (it.hasNext()) {
            next = it.next();
            if (it.hasNext()) {
                int size = ((List) ((Map.Entry) next).getValue()).size();
                do {
                    Object next2 = it.next();
                    int size2 = ((List) ((Map.Entry) next2).getValue()).size();
                    if (size < size2) {
                        next = next2;
                        size = size2;
                    }
                } while (it.hasNext());
            }
        } else {
            next = null;
        }
        Map.Entry entry2 = (Map.Entry) next;
        List list2 = entry2 != null ? (List) entry2.getValue() : null;
        if (list2 != null && list2.size() >= 2) {
            return CollectionsKt.take(list2, target);
        }
        return CollectionsKt.take(list, target);
    }

    private final Typeface getHandwritingFont() {
        return (Typeface) this.handwritingFont.getValue();
    }

    public final Bitmap buildHeatmapBitmap() {
        int width = this.slideshowView.getWidth() > 0 ? this.slideshowView.getWidth() : 1280;
        int height = this.slideshowView.getHeight() > 0 ? this.slideshowView.getHeight() : 800;
        List<PhotoMapRenderer.PointPhoto> allPhotoCoordsWithThumbs$default = GooglePhotosService.getAllPhotoCoordsWithThumbs$default(this.photosService, 0, 1, null);
        Log.d(TAG, "buildHeatmapBitmap: " + allPhotoCoordsWithThumbs$default.size() + " photos with GPS");
        if (allPhotoCoordsWithThumbs$default.isEmpty()) {
            return null;
        }
        String str = allPhotoCoordsWithThumbs$default.size() == 1 ? "Your Photos · 1 location" : "Your Photos · " + allPhotoCoordsWithThumbs$default.size() + " locations";
        List listListOf = CollectionsKt.listOf((Object[]) new String[]{StringsKt.trim((CharSequence) WeatherDataCache.INSTANCE.getCity()).toString(), StringsKt.trim((CharSequence) WeatherDataCache.INSTANCE.getState()).toString()});
        ArrayList arrayList = new ArrayList();
        for (Object obj : listListOf) {
            if (!StringsKt.isBlank((String) obj)) {
                arrayList.add(obj);
            }
        }
        String strJoinToString$default = CollectionsKt.joinToString$default(arrayList, ", ", null, null, 0, null, null, 62, null);
        return PhotoMapRenderer.INSTANCE.render(this.context, width, height, allPhotoCoordsWithThumbs$default, str, StringsKt.isBlank(strJoinToString$default) ? null : strJoinToString$default, getHandwritingFont());
    }

    private final void rememberDisplayedBitmap(Bitmap next) {
        Bitmap bitmap = this.currentDisplayedBitmap;
        if (bitmap != null) {
            if (this.photoHistory.size() >= 8) {
                this.photoHistory.removeFirst();
            }
            this.photoHistory.addLast(bitmap);
        }
        this.currentDisplayedBitmap = next;
    }
}
