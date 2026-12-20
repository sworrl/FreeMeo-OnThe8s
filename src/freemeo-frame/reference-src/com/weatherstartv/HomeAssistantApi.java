package com.weatherstartv;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.StatFs;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import androidx.car.app.CarContext;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.vectordrawable.graphics.drawable.PathInterpolatorCompat;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.android.gms.location.DeviceOrientationRequest;
import com.google.common.net.HttpHeaders;
import com.google.common.primitives.Ints;
import fi.iki.elonen.NanoHTTPD;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlin.time.DurationKt;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: HomeAssistantApi.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000¼\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\b\u0010\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0010\u000b\n\u0002\b-\n\u0002\u0018\u0002\n\u0002\b\u001b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\f\u0018\u0000 ´\u00012\u00020\u0001:\u0004´\u0001µ\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u00104\u001a\b\u0012\u0004\u0012\u00020605H\u0002J\b\u00107\u001a\u00020\u0014H\u0002J\b\u00108\u001a\u00020\u0014H\u0002J\u0010\u00109\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0014H\u0002J\u001c\u0010<\u001a\u0004\u0018\u00010\u00142\u0006\u0010=\u001a\u00020\u00142\b\b\u0002\u0010>\u001a\u00020\nH\u0002J\u0010\u0010?\u001a\u00020@2\u0006\u0010A\u001a\u00020BH\u0002J\n\u0010C\u001a\u0004\u0018\u00010DH\u0002J\u0010\u0010E\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010H\u001a\u00020:H\u0002J\u0010\u0010I\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0012\u0010J\u001a\u00020:2\b\u0010F\u001a\u0004\u0018\u00010GH\u0002J\b\u0010K\u001a\u00020:H\u0002J\u0010\u0010L\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010M\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010N\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010O\u001a\u00020:H\u0002J\u0010\u0010P\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010Q\u001a\u00020:H\u0002J\b\u0010R\u001a\u00020:H\u0002J\b\u0010S\u001a\u00020:H\u0002J\u0010\u0010T\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010U\u001a\u00020:H\u0002J\b\u0010V\u001a\u00020:H\u0002J\u0010\u0010W\u001a\u00020:2\u0006\u0010X\u001a\u00020YH\u0002J\b\u0010Z\u001a\u00020:H\u0002J\b\u0010[\u001a\u00020:H\u0002J\b\u0010\\\u001a\u00020:H\u0002J\u0010\u0010]\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010^\u001a\u00020:H\u0002J\b\u0010_\u001a\u00020:H\u0002J\u0010\u0010`\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010a\u001a\u00020:H\u0002J\b\u0010b\u001a\u00020:H\u0002J\b\u0010c\u001a\u00020:H\u0002J\b\u0010d\u001a\u00020:H\u0002J\u0010\u0010e\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010f\u001a\u00020:H\u0002J\u0010\u0010g\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010h\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010i\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010j\u001a\u00020:H\u0002J\b\u0010k\u001a\u00020:H\u0002J\u0010\u0010l\u001a\u00020:2\u0006\u0010m\u001a\u00020YH\u0002J\b\u0010n\u001a\u00020:H\u0002J\b\u0010o\u001a\u00020:H\u0002J\u0010\u0010p\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010q\u001a\u00020:2\u0006\u0010m\u001a\u00020YH\u0002J\b\u0010r\u001a\u00020:H\u0002J\b\u0010s\u001a\u00020:H\u0002J\u0010\u0010t\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010u\u001a\u00020:H\u0002J\u0010\u0010v\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010w\u001a\u00020:H\u0002J\u0010\u0010x\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010y\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010z\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0010\u0010{\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010|\u001a\u00020:H\u0002J\u0010\u0010}\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\b\u0010~\u001a\u00020:H\u0002J\u0010\u0010\u007f\u001a\u00020:2\u0006\u0010X\u001a\u00020YH\u0002J\t\u0010\u0080\u0001\u001a\u00020:H\u0002J\t\u0010\u0081\u0001\u001a\u00020:H\u0002J\u0011\u0010\u0082\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0011\u0010\u0083\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J$\u0010\u0084\u0001\u001a\u00020:2\u0007\u0010\u0085\u0001\u001a\u00020\u00142\b\u0010\u0086\u0001\u001a\u00030\u0087\u00012\u0006\u0010F\u001a\u00020GH\u0002J\u0012\u0010\u0088\u0001\u001a\u00020:2\u0007\u0010\u0085\u0001\u001a\u00020\u0014H\u0002J\t\u0010\u0089\u0001\u001a\u00020:H\u0002J\t\u0010\u008a\u0001\u001a\u00020:H\u0002J\t\u0010\u008b\u0001\u001a\u00020:H\u0002J\t\u0010\u008c\u0001\u001a\u00020:H\u0002J\t\u0010\u008d\u0001\u001a\u00020:H\u0002J\t\u0010\u008e\u0001\u001a\u00020:H\u0002J\u0011\u0010\u008f\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0011\u0010\u0090\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0012\u0010\u0091\u0001\u001a\u00020:2\u0007\u0010\u0092\u0001\u001a\u00020\u0014H\u0002J\u0011\u0010\u0093\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0011\u0010\u0094\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\t\u0010\u0095\u0001\u001a\u00020:H\u0002J\t\u0010\u0096\u0001\u001a\u00020:H\u0002J\t\u0010\u0097\u0001\u001a\u00020:H\u0002J\t\u0010\u0098\u0001\u001a\u00020:H\u0002J\t\u0010\u0099\u0001\u001a\u00020:H\u0002J\u0011\u0010\u009a\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0011\u0010\u009b\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\u0011\u0010\u009c\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\t\u0010\u009d\u0001\u001a\u00020:H\u0002J\t\u0010\u009e\u0001\u001a\u00020:H\u0002J\u0011\u0010\u009f\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0002J\t\u0010 \u0001\u001a\u00020:H\u0002J\u0013\u0010¡\u0001\u001a\u00020\u00142\b\u0010¢\u0001\u001a\u00030£\u0001H\u0002J\u0011\u0010¤\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0014H\u0002J\f\u0010¥\u0001\u001a\u0005\u0018\u00010¦\u0001H\u0002J\u0011\u0010§\u0001\u001a\u00020\u00142\u0006\u0010F\u001a\u00020GH\u0002J\u0012\u0010¨\u0001\u001a\u00020\u00142\u0007\u0010\u0092\u0001\u001a\u00020\u0014H\u0002J'\u0010©\u0001\u001a\u000f\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00140ª\u00012\u0007\u0010«\u0001\u001a\u00020\u00142\u0006\u0010>\u001a\u00020\nH\u0002J\u0011\u0010¬\u0001\u001a\u00020:2\u0006\u0010F\u001a\u00020GH\u0016J\u0012\u0010\u00ad\u0001\u001a\u00020@2\t\u0010®\u0001\u001a\u0004\u0018\u000100J\u0012\u0010¯\u0001\u001a\u00020\u00142\u0007\u0010°\u0001\u001a\u00020\u0014H\u0002J\u0011\u0010±\u0001\u001a\u00020@2\u0006\u0010A\u001a\u00020BH\u0002J\u0012\u0010²\u0001\u001a\u00020@2\u0007\u0010³\u0001\u001a\u00020:H\u0002R\u000e\u0010\t\u001a\u00020\nX\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R$\u0010\u0017\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0019\u0018\u00010\u0018X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001a\u0010\u001b\"\u0004\b\u001c\u0010\u001dR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001e\u001a\u00020\u0014X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010 \"\u0004\b!\u0010\"R\u001a\u0010#\u001a\u00020\u0014X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b$\u0010 \"\u0004\b%\u0010\"R\u000e\u0010&\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010)\u001a\u0004\u0018\u00010*X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010+\u001a\u00020,¢\u0006\b\n\u0000\u001a\u0004\b-\u0010.R\u0010\u0010/\u001a\u0004\u0018\u000100X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u000203X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006¶\u0001"}, d2 = {"Lcom/weatherstartv/HomeAssistantApi;", "Lfi/iki/elonen/NanoHTTPD;", "context", "Landroid/content/Context;", "locationBridge", "Lcom/weatherstartv/LocationBridge;", "port", "", "(Landroid/content/Context;Lcom/weatherstartv/LocationBridge;I)V", "BATCH_STALL_MS", "", "BATCH_WINDOW_MS", "batchBytes", "batchCount", "batchHandler", "Landroid/os/Handler;", "batchLastTime", "batchLock", "", "batchSourceLabel", "", "batchTotal", "batchTotalBytes", "captureFrame", "Lkotlin/Function0;", "", "getCaptureFrame", "()Lkotlin/jvm/functions/Function0;", "setCaptureFrame", "(Lkotlin/jvm/functions/Function0;)V", "currentPhoto", "getCurrentPhoto", "()Ljava/lang/String;", "setCurrentPhoto", "(Ljava/lang/String;)V", "currentScreen", "getCurrentScreen", "setCurrentScreen", "googleAuthError", "googleAuthLock", "googleAuthStartedMs", "googleDeviceCode", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeResponse;", "pairingManager", "Lcom/weatherstartv/PairingManager;", "getPairingManager", "()Lcom/weatherstartv/PairingManager;", "photoFrameController", "Lcom/weatherstartv/PhotoFrameController;", "startedAtMs", "uploadSemaphore", "Ljava/util/concurrent/Semaphore;", "apiCatalog", "", "Lcom/weatherstartv/HomeAssistantApi$Endpoint;", "currentFrameIp", "effectiveMode", "error", "Lfi/iki/elonen/NanoHTTPD$Response;", NotificationCompat.CATEGORY_MESSAGE, "evalJs", "script", "timeoutMs", "finishBatch", "", "activity", "Lcom/weatherstartv/MainActivity;", "googleSyncOrNull", "Lcom/weatherstartv/GooglePhotosSync;", "handleAdbWifi", "session", "Lfi/iki/elonen/NanoHTTPD$IHTTPSession;", "handleAndroidSettings", "handleBatchStart", "handleBeaconFix", "handleBeacons", "handleBeaconsImport", "handleBeaconsTeach", "handleBrightness", "handleCatalog", "handleCompose", "handleComposeModes", "handleConfig", "handleCycleReset", "handleDebugEval", "handleFrame", "handleFrameoOpen", "handleFrameoSandbox", "enable", "", "handleFrameoStatus", "handleGetSettings", "handleGoogleAlbums", "handleGoogleAlbumsSelect", "handleGoogleAuthStart", "handleGoogleAuthStatus", "handleGoogleSettings", "handleGoogleSignOut", "handleGoogleStatus", "handleGoogleSync", "handleHeatmapTest", "handleInstallApk", "handleLocation", "handleLocationRedetect", "handleLocationSet", "handleLogs", "handleModePhotos", "handleModeWeather", "handleMusicEnabled", "enabled", "handleMusicNext", "handleMusicStatus", "handleMusicVolume", "handleNight", "handleOpenSettings", "handlePairActive", "handlePairComplete", "handlePairDevices", "handlePairRevoke", "handlePairStart", "handlePairVerify", "handlePhotoDelete", "handlePhotoFile", "handlePhotoGps", "handlePhotoNext", "handlePhotoUpload", "handlePhotosAuth", "handlePhotosEnable", "handlePhotosList", "handlePhotosStatus", "handlePhotosThumb", "handlePlayAudio", "handlePlugin", "rest", "method", "Lfi/iki/elonen/NanoHTTPD$Method;", "handlePluginFile", "handlePluginsList", "handleReload", "handleRestartApp", "handleRoot", "handleScreens", "handleScreenshot", "handleSetSetting", "handleShell", "handleShowScreen", "name", "handleSolarPreview", "handleSpeak", "handleStatus", "handleStripExif", "handleSystemInfo", "handleSystemReboot", "handleTime", "handleTimeZone", "handleVoiceCache", "handleVoicePreview", "handleVoiceStatus", "handleVoiceStop", "handleVolume", "handleWeather", "mediaKind", "file", "Ljava/io/File;", "ok", "pluginManager", "Lcom/weatherstartv/PluginManager;", "readBody", "readSystemProperty", "runRoot", "Lkotlin/Pair;", "cmd", "serve", "setPhotoFrameController", "controller", "shellQuote", "s", "updateBatchProgress", "withCors", "r", "Companion", "Endpoint", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class HomeAssistantApi extends NanoHTTPD {
    private static final long MAX_IMAGE_BYTES = 20000000;
    private static final long MAX_VIDEO_BYTES = 200000000;
    public static final int PORT = 8088;
    private static final String TAG = "HomeAssistantApi";
    private final long BATCH_STALL_MS;
    private final long BATCH_WINDOW_MS;
    private long batchBytes;
    private int batchCount;
    private final Handler batchHandler;
    private long batchLastTime;
    private final Object batchLock;
    private String batchSourceLabel;
    private int batchTotal;
    private long batchTotalBytes;
    private Function0<byte[]> captureFrame;
    private final Context context;
    private volatile String currentPhoto;
    private volatile String currentScreen;
    private volatile String googleAuthError;
    private final Object googleAuthLock;
    private volatile long googleAuthStartedMs;
    private volatile GooglePhotosAuthService.DeviceCodeResponse googleDeviceCode;
    private final LocationBridge locationBridge;
    private final PairingManager pairingManager;
    private PhotoFrameController photoFrameController;
    private final long startedAtMs;
    private final Semaphore uploadSemaphore;
    private static final Set<String> VIDEO_EXTS = SetsKt.setOf((Object[]) new String[]{"mp4", "mov", "webm", "mkv", "3gp"});
    private static final String MIME_JSON = "application/json";
    private static final Map<String, String> STATIC_MIME = MapsKt.mapOf(TuplesKt.to("html", "text/html; charset=utf-8"), TuplesKt.to("htm", "text/html; charset=utf-8"), TuplesKt.to("css", "text/css"), TuplesKt.to(LocationWatcher.SRC_JS, "application/javascript"), TuplesKt.to("mjs", "application/javascript"), TuplesKt.to("json", MIME_JSON), TuplesKt.to("png", "image/png"), TuplesKt.to("jpg", "image/jpeg"), TuplesKt.to("jpeg", "image/jpeg"), TuplesKt.to("gif", "image/gif"), TuplesKt.to("webp", "image/webp"), TuplesKt.to("svg", "image/svg+xml"), TuplesKt.to("ico", "image/x-icon"), TuplesKt.to("woff", "font/woff"), TuplesKt.to("woff2", "font/woff2"), TuplesKt.to("ttf", "font/ttf"), TuplesKt.to("otf", "font/otf"), TuplesKt.to("mp3", "audio/mpeg"), TuplesKt.to("wav", "audio/wav"), TuplesKt.to("mp4", "video/mp4"), TuplesKt.to("webm", "video/webm"), TuplesKt.to("txt", "text/plain; charset=utf-8"));

    public final Function0<byte[]> getCaptureFrame() {
        return this.captureFrame;
    }

    public final String getCurrentPhoto() {
        return this.currentPhoto;
    }

    public final String getCurrentScreen() {
        return this.currentScreen;
    }

    public final PairingManager getPairingManager() {
        return this.pairingManager;
    }

    public final void setCaptureFrame(Function0<byte[]> function0) {
        this.captureFrame = function0;
    }

    public final void setCurrentPhoto(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        this.currentPhoto = str;
    }

    public final void setCurrentScreen(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        this.currentScreen = str;
    }

    public final void setPhotoFrameController(PhotoFrameController controller) {
        this.photoFrameController = controller;
    }

    public /* synthetic */ HomeAssistantApi(Context context, LocationBridge locationBridge, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, locationBridge, (i2 & 4) != 0 ? PORT : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public HomeAssistantApi(Context context, LocationBridge locationBridge, int i) {
        super(i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.locationBridge = locationBridge;
        this.pairingManager = new PairingManager(context);
        this.currentScreen = "Loading";
        this.batchLock = new Object();
        this.batchSourceLabel = "Freemeo Link";
        this.batchHandler = new Handler(Looper.getMainLooper());
        this.BATCH_WINDOW_MS = DeviceOrientationRequest.OUTPUT_PERIOD_FAST;
        this.BATCH_STALL_MS = 30000L;
        this.currentPhoto = "";
        this.startedAtMs = System.currentTimeMillis();
        this.googleAuthLock = new Object();
        this.googleAuthError = "";
        this.uploadSemaphore = new Semaphore(1);
    }

    @Override // fi.iki.elonen.NanoHTTPD
    public NanoHTTPD.Response serve(NanoHTTPD.IHTTPSession session) throws Throwable {
        NanoHTTPD.Response responseNewFixedLengthResponse;
        Intrinsics.checkNotNullParameter(session, "session");
        String uri = session.getUri();
        NanoHTTPD.Method method = session.getMethod();
        Log.d(TAG, method.name() + ' ' + uri);
        if (method == NanoHTTPD.Method.OPTIONS) {
            NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NO_CONTENT, "text/plain", "");
            Intrinsics.checkNotNull(responseNewFixedLengthResponse2);
            withCors(responseNewFixedLengthResponse2);
            return responseNewFixedLengthResponse2;
        }
        try {
            if ((Intrinsics.areEqual(uri, "/api") || Intrinsics.areEqual(uri, "/api/") || Intrinsics.areEqual(uri, "/api/openapi.json")) && method == NanoHTTPD.Method.GET) {
                responseNewFixedLengthResponse = handleCatalog();
            } else if (Intrinsics.areEqual(uri, "/api/status") && method == NanoHTTPD.Method.GET) {
                responseNewFixedLengthResponse = handleStatus();
            } else if (Intrinsics.areEqual(uri, "/api/logs") && method == NanoHTTPD.Method.GET) {
                responseNewFixedLengthResponse = handleLogs(session);
            } else if (Intrinsics.areEqual(uri, "/api/music/status") && method == NanoHTTPD.Method.GET) {
                responseNewFixedLengthResponse = handleMusicStatus();
            } else if (Intrinsics.areEqual(uri, "/api/music/play") && method == NanoHTTPD.Method.POST) {
                responseNewFixedLengthResponse = handleMusicEnabled(true);
            } else if (Intrinsics.areEqual(uri, "/api/music/pause") && method == NanoHTTPD.Method.POST) {
                responseNewFixedLengthResponse = handleMusicEnabled(false);
            } else if (Intrinsics.areEqual(uri, "/api/music/next") && method == NanoHTTPD.Method.POST) {
                responseNewFixedLengthResponse = handleMusicNext();
            } else if (Intrinsics.areEqual(uri, "/api/music/volume") && method == NanoHTTPD.Method.POST) {
                responseNewFixedLengthResponse = handleMusicVolume(session);
            } else if (Intrinsics.areEqual(uri, "/api/photos/next") && method == NanoHTTPD.Method.POST) {
                responseNewFixedLengthResponse = handlePhotoNext();
            } else if (Intrinsics.areEqual(uri, "/api/photos/compose") && method == NanoHTTPD.Method.GET) {
                responseNewFixedLengthResponse = handleCompose(session);
            } else if (Intrinsics.areEqual(uri, "/api/photos/compose/modes") && method == NanoHTTPD.Method.GET) {
                responseNewFixedLengthResponse = handleComposeModes();
            } else if (Intrinsics.areEqual(uri, "/api/display/cycle/reset") && method == NanoHTTPD.Method.POST) {
                responseNewFixedLengthResponse = handleCycleReset();
            } else {
                if (Intrinsics.areEqual(uri, "/api/debug/eval")) {
                    NanoHTTPD.Method method2 = NanoHTTPD.Method.POST;
                }
                if (Intrinsics.areEqual(uri, "/api/google/status") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleGoogleStatus();
                } else if (Intrinsics.areEqual(uri, "/api/google/albums") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleGoogleAlbums();
                } else if (Intrinsics.areEqual(uri, "/api/google/albums/select") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleGoogleAlbumsSelect(session);
                } else if (Intrinsics.areEqual(uri, "/api/google/sync") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleGoogleSync();
                } else if (Intrinsics.areEqual(uri, "/api/google/sync/status") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleGoogleStatus();
                } else if (Intrinsics.areEqual(uri, "/api/google/settings") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleGoogleSettings(session);
                } else if (Intrinsics.areEqual(uri, "/api/google/auth/start") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleGoogleAuthStart();
                } else if (Intrinsics.areEqual(uri, "/api/google/auth/status") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleGoogleAuthStatus();
                } else if (Intrinsics.areEqual(uri, "/api/google/signout") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleGoogleSignOut();
                } else if (Intrinsics.areEqual(uri, "/api/weather") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleWeather();
                } else if (Intrinsics.areEqual(uri, "/api/config") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleConfig();
                } else if (Intrinsics.areEqual(uri, "/api/mode/weather") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleModeWeather();
                } else if (Intrinsics.areEqual(uri, "/api/mode/photos") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleModePhotos();
                } else if (Intrinsics.areEqual(uri, "/api/speak") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleSpeak(session);
                } else if (Intrinsics.areEqual(uri, "/api/voice/status") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleVoiceStatus();
                } else if (Intrinsics.areEqual(uri, "/api/time") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleTime();
                } else if (Intrinsics.areEqual(uri, "/api/time/zone") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleTimeZone(session);
                } else if (Intrinsics.areEqual(uri, "/api/voice/preview") && (method == NanoHTTPD.Method.GET || method == NanoHTTPD.Method.POST)) {
                    responseNewFixedLengthResponse = handleVoicePreview(session);
                } else if (Intrinsics.areEqual(uri, "/api/voice/cache") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleVoiceCache(session);
                } else if (Intrinsics.areEqual(uri, "/api/voice/stop") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleVoiceStop();
                } else if (Intrinsics.areEqual(uri, "/api/display/reload") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleReload();
                } else if (Intrinsics.areEqual(uri, "/api/location") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleLocation();
                } else if (Intrinsics.areEqual(uri, "/api/location/redetect") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleLocationRedetect(session);
                } else if (Intrinsics.areEqual(uri, "/api/location/set") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleLocationSet(session);
                } else if (Intrinsics.areEqual(uri, "/api/location/beacons") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleBeacons();
                } else if (Intrinsics.areEqual(uri, "/api/location/beaconfix") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleBeaconFix(null);
                } else if (Intrinsics.areEqual(uri, "/api/location/beaconfix") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleBeaconFix(session);
                } else if (Intrinsics.areEqual(uri, "/api/location/beacons/import") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleBeaconsImport(session);
                } else if (Intrinsics.areEqual(uri, "/api/location/beacons/teach") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleBeaconsTeach(session);
                } else if (Intrinsics.areEqual(uri, "/api/night/on") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleNight(true);
                } else if (Intrinsics.areEqual(uri, "/api/night/off") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleNight(false);
                } else if (Intrinsics.areEqual(uri, "/api/brightness") && method == NanoHTTPD.Method.POST) {
                    responseNewFixedLengthResponse = handleBrightness(session);
                } else if (Intrinsics.areEqual(uri, "/api/screens") && method == NanoHTTPD.Method.GET) {
                    responseNewFixedLengthResponse = handleScreens();
                } else {
                    Intrinsics.checkNotNull(uri);
                    if (StringsKt.startsWith$default(uri, "/api/screen/", false, 2, (Object) null) && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleShowScreen(StringsKt.removePrefix(uri, (CharSequence) "/api/screen/"));
                    } else if (Intrinsics.areEqual(uri, "/api/screenshot") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleScreenshot();
                    } else if (Intrinsics.areEqual(uri, "/api/frame") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleFrame();
                    } else if (Intrinsics.areEqual(uri, "/api/volume") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleVolume(session);
                    } else if (Intrinsics.areEqual(uri, "/api/play") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePlayAudio(session);
                    } else if (Intrinsics.areEqual(uri, "/api/system/reboot") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleSystemReboot();
                    } else if (Intrinsics.areEqual(uri, "/api/system/restart-app") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleRestartApp();
                    } else if (Intrinsics.areEqual(uri, "/api/system/adb-wifi") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleAdbWifi(session);
                    } else if (Intrinsics.areEqual(uri, "/api/system/shell") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleShell(session);
                    } else if (Intrinsics.areEqual(uri, "/api/system/info") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleSystemInfo();
                    } else if (Intrinsics.areEqual(uri, "/api/system/install") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleInstallApk(session);
                    } else if (Intrinsics.areEqual(uri, "/api/settings/set") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleSetSetting(session);
                    } else if (Intrinsics.areEqual(uri, "/api/settings/get") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleGetSettings();
                    } else if (Intrinsics.areEqual(uri, "/api/settings/android") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleAndroidSettings();
                    } else if (Intrinsics.areEqual(uri, "/api/photos/enable") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePhotosEnable(true);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/disable") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePhotosEnable(false);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/status") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePhotosStatus();
                    } else if (Intrinsics.areEqual(uri, "/api/settings/open") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleOpenSettings();
                    } else if (Intrinsics.areEqual(uri, "/api/photos/auth") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePhotosAuth();
                    } else if (Intrinsics.areEqual(uri, "/api/photos/batch_start") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleBatchStart(session);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/upload") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePhotoUpload(session);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/list") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePhotosList();
                    } else if (Intrinsics.areEqual(uri, "/api/photos/thumb") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePhotosThumb(session);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/file") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePhotoFile(session);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/delete") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePhotoDelete(session);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/gps") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePhotoGps(session);
                    } else if (Intrinsics.areEqual(uri, "/api/photos/strip_exif") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleStripExif();
                    } else if (Intrinsics.areEqual(uri, "/api/photos/heatmap_test") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleHeatmapTest();
                    } else if (Intrinsics.areEqual(uri, "/api/solar/preview") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleSolarPreview(session);
                    } else if (Intrinsics.areEqual(uri, "/api/frameo/enable") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleFrameoSandbox(true);
                    } else if (Intrinsics.areEqual(uri, "/api/frameo/disable") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleFrameoSandbox(false);
                    } else if (Intrinsics.areEqual(uri, "/api/frameo/open") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handleFrameoOpen();
                    } else if (Intrinsics.areEqual(uri, "/api/frameo/status") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handleFrameoStatus();
                    } else if (Intrinsics.areEqual(uri, "/api/pair/start") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePairStart();
                    } else if (Intrinsics.areEqual(uri, "/api/pair/active") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePairActive();
                    } else if (Intrinsics.areEqual(uri, "/api/pair/complete") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePairComplete(session);
                    } else if (Intrinsics.areEqual(uri, "/api/pair/devices") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePairDevices();
                    } else if (Intrinsics.areEqual(uri, "/api/pair/revoke") && method == NanoHTTPD.Method.POST) {
                        responseNewFixedLengthResponse = handlePairRevoke(session);
                    } else if (Intrinsics.areEqual(uri, "/api/pair/verify") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePairVerify(session);
                    } else if (Intrinsics.areEqual(uri, "/api/plugins") && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePluginsList();
                    } else if (StringsKt.startsWith$default(uri, "/api/plugins/", false, 2, (Object) null)) {
                        String strRemovePrefix = StringsKt.removePrefix(uri, (CharSequence) "/api/plugins/");
                        Intrinsics.checkNotNull(method);
                        responseNewFixedLengthResponse = handlePlugin(strRemovePrefix, method, session);
                    } else if (StringsKt.startsWith$default(uri, "/plugins/", false, 2, (Object) null) && method == NanoHTTPD.Method.GET) {
                        responseNewFixedLengthResponse = handlePluginFile(StringsKt.removePrefix(uri, (CharSequence) "/plugins/"));
                    } else if (Intrinsics.areEqual(uri, "/")) {
                        responseNewFixedLengthResponse = handleRoot();
                    } else {
                        responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, MIME_JSON, "{\"error\":\"not found\",\"uri\":\"" + uri + "\"}");
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "API error: " + e.getMessage());
            responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.INTERNAL_ERROR, MIME_JSON, "{\"error\":\"" + e.getMessage() + "\"}");
        }
        Intrinsics.checkNotNull(responseNewFixedLengthResponse);
        withCors(responseNewFixedLengthResponse);
        return responseNewFixedLengthResponse;
    }

    private final void withCors(NanoHTTPD.Response r) {
        r.addHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
        r.addHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, OPTIONS");
        r.addHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Content-Type, Authorization");
        r.addHeader(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "600");
    }

    private final NanoHTTPD.Response handleRoot() {
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, NanoHTTPD.MIME_HTML, "            <html><head><title>On the 8's API</title>\n            <style>body{font-family:sans-serif;background:#0a1628;color:#fff;padding:20px}\n            a{color:#4fc3f7}h1{color:#ffd54f}pre{background:#1a2b44;padding:10px;border-radius:8px}</style>\n            </head><body>\n            <h1>On the 8's — Home Assistant API</h1>\n            <p>Endpoints:</p>\n            <pre>\nGET  /api/status           — mode + weather + screen\nGET  /api/weather          — weather data (JSON)\nGET  /api/config           — app settings\nGET  /api/screens          — available screens\nGET  /api/frame            — live JPEG frame capture\nGET  /api/system/info      — device info, memory, disk\nGET  /api/settings/get     — all app settings\nGET  /api/settings/android — Android system settings\nGET  /api/photos/status    — photo mode status\nPOST /api/screen/{name}    — jump to screen\nPOST /api/mode/weather     — weather mode\nPOST /api/mode/photos      — photo mode\nPOST /api/photos/enable    — enable photo cycling\nPOST /api/photos/disable   — disable photo cycling\nPOST /api/speak            — TTS: {\"text\":\"...\"}\nPOST /api/play             — play audio (WAV/MP3 body)\nPOST /api/display/reload   — reload WebView\nGET  /api/location         — saved coords, mode, last IP-geo check\nPOST /api/location/redetect — force an IP-geo check now\nPOST /api/location/set     — {\"lat\":..,\"lon\":..,\"mode\":\"manual\"|\"auto\"}\nPOST /api/night/on|off     — night mode\nPOST /api/brightness       — {\"value\":0-255}\nPOST /api/volume           — {\"value\":0-100}\nPOST /api/settings/set     — {\"key\":\"value\",...}\nPOST /api/system/reboot    — reboot device\nPOST /api/system/restart-app — restart On the 8's\nPOST /api/system/adb-wifi  — {\"enable\":true/false}\nPOST /api/system/shell     — {\"command\":\"...\",\"root\":bool}\nPOST /api/system/install   — push APK body to install\n            </pre>\n            <p>Version: 9.5.2</p>\n            </body></html>");
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final String effectiveMode() {
        PhotoFrameController photoFrameController = this.photoFrameController;
        return (photoFrameController != null && photoFrameController.getRunning()) ? photoFrameController.getCurrentMode().name() : "WEATHER";
    }

    private final NanoHTTPD.Response handleStatus() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("version", BuildConfig.VERSION_NAME);
        jSONObject.put("mode", effectiveMode());
        PhotoFrameController photoFrameController = this.photoFrameController;
        jSONObject.put("running", photoFrameController != null ? photoFrameController.getRunning() : false);
        LocationBridge locationBridge = this.locationBridge;
        jSONObject.put("nightMode", locationBridge != null ? locationBridge.isNightMode() : false);
        jSONObject.put("currentScreen", this.currentScreen);
        jSONObject.put("currentPhoto", this.currentPhoto);
        jSONObject.put("temp", WeatherDataCache.INSTANCE.getTemp());
        jSONObject.put("condition", WeatherDataCache.INSTANCE.getCondition());
        jSONObject.put("city", WeatherDataCache.INSTANCE.getCity());
        jSONObject.put("state", WeatherDataCache.INSTANCE.getState());
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS, 0);
        Float fValueOf = Float.valueOf(sharedPreferences.getFloat(LocationBridge.KEY_LAT, Float.NaN));
        if (!(!Float.isNaN(fValueOf.floatValue()))) {
            fValueOf = null;
        }
        jSONObject.put(LocationBridge.KEY_LAT, fValueOf != null ? Double.valueOf(fValueOf.floatValue()) : JSONObject.NULL);
        Float fValueOf2 = Float.valueOf(sharedPreferences.getFloat(LocationBridge.KEY_LON, Float.NaN));
        Float f = Float.isNaN(fValueOf2.floatValue()) ^ true ? fValueOf2 : null;
        jSONObject.put(LocationBridge.KEY_LON, f != null ? Double.valueOf(f.floatValue()) : JSONObject.NULL);
        jSONObject.put("locationSource", sharedPreferences.getString(LocationWatcher.KEY_LOC_SOURCE, ""));
        SharedPreferences sharedPreferences2 = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string = sharedPreferences2.getString("photos_enabled", "true");
        if (string == null) {
            string = "true";
        }
        jSONObject.put("photosEnabled", Intrinsics.areEqual(string, "true"));
        String string2 = sharedPreferences2.getString("music_enabled", "1");
        if (string2 == null) {
            string2 = "1";
        }
        jSONObject.put("musicEnabled", Intrinsics.areEqual(string2, "1"));
        long j = 1000;
        jSONObject.put("deviceUptimeSec", SystemClock.elapsedRealtime() / j);
        jSONObject.put("appUptimeSec", (System.currentTimeMillis() - this.startedAtMs) / j);
        Runtime runtime = Runtime.getRuntime();
        long j2 = 1048576;
        jSONObject.put("heapUsedMb", (runtime.totalMemory() - runtime.freeMemory()) / j2);
        jSONObject.put("heapMaxMb", runtime.maxMemory() / j2);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    /* JADX INFO: compiled from: HomeAssistantApi.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J1\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/HomeAssistantApi$Endpoint;", "", "method", "", "path", "summary", "body", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getBody", "()Ljava/lang/String;", "getMethod", "getPath", "getSummary", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class Endpoint {
        private final String body;
        private final String method;
        private final String path;
        private final String summary;

        public static /* synthetic */ Endpoint copy$default(Endpoint endpoint, String str, String str2, String str3, String str4, int i, Object obj) {
            if ((i & 1) != 0) {
                str = endpoint.method;
            }
            if ((i & 2) != 0) {
                str2 = endpoint.path;
            }
            if ((i & 4) != 0) {
                str3 = endpoint.summary;
            }
            if ((i & 8) != 0) {
                str4 = endpoint.body;
            }
            return endpoint.copy(str, str2, str3, str4);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getMethod() {
            return this.method;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getPath() {
            return this.path;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getSummary() {
            return this.summary;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getBody() {
            return this.body;
        }

        public final Endpoint copy(String method, String path, String summary, String body) {
            Intrinsics.checkNotNullParameter(method, "method");
            Intrinsics.checkNotNullParameter(path, "path");
            Intrinsics.checkNotNullParameter(summary, "summary");
            Intrinsics.checkNotNullParameter(body, "body");
            return new Endpoint(method, path, summary, body);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Endpoint)) {
                return false;
            }
            Endpoint endpoint = (Endpoint) other;
            return Intrinsics.areEqual(this.method, endpoint.method) && Intrinsics.areEqual(this.path, endpoint.path) && Intrinsics.areEqual(this.summary, endpoint.summary) && Intrinsics.areEqual(this.body, endpoint.body);
        }

        public final String getBody() {
            return this.body;
        }

        public final String getMethod() {
            return this.method;
        }

        public final String getPath() {
            return this.path;
        }

        public final String getSummary() {
            return this.summary;
        }

        public int hashCode() {
            return (((((this.method.hashCode() * 31) + this.path.hashCode()) * 31) + this.summary.hashCode()) * 31) + this.body.hashCode();
        }

        public String toString() {
            return "Endpoint(method=" + this.method + ", path=" + this.path + ", summary=" + this.summary + ", body=" + this.body + ')';
        }

        public Endpoint(String method, String path, String summary, String body) {
            Intrinsics.checkNotNullParameter(method, "method");
            Intrinsics.checkNotNullParameter(path, "path");
            Intrinsics.checkNotNullParameter(summary, "summary");
            Intrinsics.checkNotNullParameter(body, "body");
            this.method = method;
            this.path = path;
            this.summary = summary;
            this.body = body;
        }

        public /* synthetic */ Endpoint(String str, String str2, String str3, String str4, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, str2, str3, (i & 8) != 0 ? "" : str4);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final List<Endpoint> apiCatalog() {
        int i = 8;
        int i2 = 8;
        DefaultConstructorMarker defaultConstructorMarker = null;
        String str = null;
        int i3 = 8;
        DefaultConstructorMarker defaultConstructorMarker2 = null;
        String str2 = null;
        int i4 = 8;
        DefaultConstructorMarker defaultConstructorMarker3 = null;
        return CollectionsKt.listOf((Object[]) new Endpoint[]{new Endpoint("GET", "/api", "This catalog (also /api/openapi.json)", null, 8, null), new Endpoint("GET", "/api/status", "Mode, screen, weather summary, location, uptime, heap", null, 8, null), new Endpoint("GET", "/api/weather", "Current conditions + today/tomorrow", 0 == true ? 1 : 0, i, null), new Endpoint("GET", "/api/config", "Current settings snapshot", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("GET", "/api/screens", "Weather displays (live list from the page)", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("POST", "/api/screen/{name|index|next|prev}", "Jump to a weather display", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("POST", "/api/mode/weather", "Switch to weather display", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("POST", "/api/mode/photos", "Switch to photo slideshow", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("POST", "/api/display/reload", "Reload the WebView", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("POST", "/api/display/cycle/reset", "Restart the weather cycle from the first display", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("GET", "/api/screenshot", "PNG of the framebuffer (JPEG fallback)", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("GET", "/api/frame", "JPEG of the view hierarchy (fast, no root)", 0 == true ? 1 : 0, i, 0 == true ? 1 : 0), new Endpoint("POST", "/api/speak", "Speak text in Allen's voice (clip parser, then lexicon)", "{\"text\":\"...\"}"), new Endpoint("GET", "/api/voice/status", "Voice clip inventory, local city/state coverage, last utterance", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("GET", "/api/time", "System vs location time zone, follow flag, current time", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/time/zone", "Set the system time zone (root); omit zone to re-sync to the location", "{\"zone\":\"America/New_York\"}"), new Endpoint("GET", "/api/voice/preview", "Dry run: clips the parser/lexicon would play for ?text=", "?text=..."), new Endpoint("POST", "/api/voice/cache", "Fetch city/state clips from the voice API", "{\"city\":\"...\",\"state\":\"WV\"}"), new Endpoint("POST", "/api/voice/stop", "Stop the current utterance", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("GET", "/api/plugins", "Installed plugin cards: manifest, settings, data age, provider status", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("GET", "/api/plugins/{id}", "One plugin's description", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("GET", "/api/plugins/{id}/data", "The plugin's current card data (JSON)", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/plugins/{id}/show", "Show the card now (photo or weather mode)", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/plugins/{id}/refresh", "Fetch the plugin's data now", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/plugins/{id}/enable", "Enable the plugin", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/plugins/{id}/disable", "Disable the plugin", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/plugins/{id}/settings", "Set plugin settings", "{\"channel\":\"@Fog-Bank\",\"playVideo\":\"true\"}"), new Endpoint("GET", "/plugins/{id}/{file}", "Static files of a plugin (cards with origin \"http\" load from here)", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/play", "Play WAV/MP3 body with music ducking", 0 == true ? 1 : 0, i2, defaultConstructorMarker), new Endpoint("POST", "/api/volume", "System volume", "{\"value\":0-100}"), new Endpoint("POST", "/api/brightness", "Screen brightness", "{\"value\":0-255}"), new Endpoint("POST", "/api/night/on", "Night mode on (mutes audio, dims)", str, i3, defaultConstructorMarker2), new Endpoint("POST", "/api/night/off", "Night mode off", str, i3, defaultConstructorMarker2), new Endpoint("GET", "/api/music/status", "Music enabled, volume, current title", str, i3, defaultConstructorMarker2), new Endpoint("POST", "/api/music/play", "Enable background music", str, i3, defaultConstructorMarker2), new Endpoint("POST", "/api/music/pause", "Disable background music", str, i3, defaultConstructorMarker2), new Endpoint("POST", "/api/music/next", "Skip to next track", str, i3, defaultConstructorMarker2), new Endpoint("POST", "/api/music/volume", "Music volume", "{\"value\":0-100}"), new Endpoint("GET", "/api/location", "Saved coords, source, mode, last fix", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/location/redetect?offline=1", "Run detection now (offline=1: beacon log only, as with no network)", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/location/set", "Pin coordinates", "{\"lat\":..,\"lon\":..,\"mode\":\"manual|auto\"}"), new Endpoint("GET", "/api/location/beacons", "Beacon log stats (placed / travelling counts)", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/location/beaconfix", "BeaconFix LAN-API link: host, paired, pending pairing code, last fix", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/location/beaconfix", "Set the BeaconFix host and pair (shows a 4-digit code to approve in BeaconFix)", "{\"host\":\"192.168.1.10\",\"pair\":true,\"forget\":false}"), new Endpoint("POST", "/api/location/beacons/import", "Import a BeaconFix aps.json (placed beacons + travelling list)", "<aps.json body>"), new Endpoint("POST", "/api/location/beacons/teach", "Teach BeaconFix Lite a trusted position; it learns the APs heard now", "{\"lat\":..,\"lon\":..,\"acc\":30}"), new Endpoint("GET", "/api/photos/status", "Photo mode state", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/photos/enable", "Enable photo mode", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/photos/disable", "Disable photo mode", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/photos/next", "Advance the slideshow now", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/photos/compose?mode=polaroid", "Render a composed slide now (PNG) — modes from /api/photos/compose/modes", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/photos/compose/modes", "Composed slide modes, weights, and which are enabled (photo_compose_modes)", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/photos/list", "Photos on the frame", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/photos/thumb?name=", "Thumbnail JPEG", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/photos/file?name=", "Original file as stored on the frame (backups)", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/photos/upload", "Upload image body (X-Filename, X-GPS-* headers)", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/photos/delete", "Delete a photo", "{\"filename\":\"...\"}"), new Endpoint("POST", "/api/photos/gps", "Attach GPS to a photo", "{\"filename\":..,\"lat\":\"dms\",\"lat_ref\":\"N\",\"lon\":\"dms\",\"lon_ref\":\"W\"}"), new Endpoint("POST", "/api/photos/strip_exif", "Strip EXIF from all photos", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/photos/heatmap_test", "Render the photo map now (PNG)", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/settings/get", "All custom settings", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/settings/set", "Set custom settings", "{\"key\":\"value\",...}"), new Endpoint("GET", "/api/settings/android", "Brightness, volume, timeouts, permissions", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/settings/open", "Open the on-frame settings dialog", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/system/info", "Device model, firmware, storage, IP", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/logs?lines=300&tag=", "Recent logcat (root)", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/system/reboot", "Reboot the frame", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/system/restart-app", "Restart On the 8's", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/system/adb-wifi", "Toggle ADB over Wi-Fi", "{\"enable\":true}"), new Endpoint("POST", "/api/system/shell", "Run a shell command", "{\"command\":\"...\",\"root\":false}"), new Endpoint("POST", "/api/system/install", "Install an APK body", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/frameo/status", "Frameo sandbox state", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/frameo/enable", "Enable Frameo sandbox", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/frameo/disable", "Disable Frameo sandbox", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/frameo/open", "Open the Frameo app", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/pair/start", "Start phone pairing", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/pair/active", "Pairing code in progress", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/pair/devices", "Paired devices", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/pair/revoke", "Revoke a device", "{\"id\":\"...\"}"), new Endpoint("GET", "/api/google/status", "Google Photos sign-in, selected albums, mirror/sync state", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/google/auth/start", "Start device-code sign-in (returns code + URL via auth/status)", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/google/auth/status", "Sign-in progress: user code, URL, authenticated", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/google/signout", "Forget the Google account", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/google/albums", "Albums in the account (id, title, count, selected)", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/google/albums/select", "Choose albums to show/sync (empty = all)", "{\"ids\":[\"...\"]}"), new Endpoint("POST", "/api/google/sync", "Mirror selected albums to local storage now", str2, i4, defaultConstructorMarker3), new Endpoint("GET", "/api/google/sync/status", "Sync progress (same as /api/google/status)", str2, i4, defaultConstructorMarker3), new Endpoint("POST", "/api/google/settings", "Auto-sync schedule", "{\"hours\":6,\"prune\":true}"), new Endpoint("POST", "/api/debug/eval", "Debug builds: run JS in the page, return the value", "{\"js\":\"document.title\"}")});
    }

    private final NanoHTTPD.Response handleCatalog() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("name", "On the 8's Frame API");
        jSONObject.put("version", BuildConfig.VERSION_NAME);
        JSONArray jSONArray = new JSONArray();
        for (Endpoint endpoint : apiCatalog()) {
            JSONObject jSONObjectPut = new JSONObject().put("method", endpoint.getMethod()).put("path", endpoint.getPath()).put("summary", endpoint.getSummary());
            if (endpoint.getBody().length() > 0) {
                jSONObjectPut.put("body", endpoint.getBody());
            }
            jSONArray.put(jSONObjectPut);
        }
        jSONObject.put("endpoints", jSONArray);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final Pair<Integer, String> runRoot(String cmd, long timeoutMs) throws InterruptedException, IOException {
        Object objM408constructorimpl;
        int iIntValue;
        final Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
        final StringBuilder sb = new StringBuilder();
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda23
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.runRoot$lambda$6(this.f$0, countDownLatch, processExec, sb);
            }
        }).start();
        boolean zAwait = countDownLatch.await(timeoutMs, TimeUnit.MILLISECONDS);
        if (!zAwait) {
            processExec.destroy();
        }
        if (zAwait) {
            try {
                Result.Companion companion = Result.INSTANCE;
                HomeAssistantApi homeAssistantApi = this;
                objM408constructorimpl = Result.m408constructorimpl(Integer.valueOf(processExec.exitValue()));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            if (Result.m414isFailureimpl(objM408constructorimpl)) {
                objM408constructorimpl = -1;
            }
            iIntValue = ((Number) objM408constructorimpl).intValue();
        } else {
            iIntValue = -2;
        }
        Integer numValueOf = Integer.valueOf(iIntValue);
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return TuplesKt.to(numValueOf, string);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void runRoot$lambda$6(HomeAssistantApi this$0, CountDownLatch done, Process process, final StringBuilder out) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(done, "$done");
        Intrinsics.checkNotNullParameter(out, "$out");
        try {
            Result.Companion companion = Result.INSTANCE;
            InputStream inputStream = process.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
            try {
                TextStreamsKt.forEachLine(bufferedReader, new Function1<String, Unit>() { // from class: com.weatherstartv.HomeAssistantApi$runRoot$1$1$1$1
                    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                    {
                        super(1);
                    }

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(String str) {
                        invoke2(str);
                        return Unit.INSTANCE;
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final void invoke2(String it) {
                        Intrinsics.checkNotNullParameter(it, "it");
                        StringBuilder sb = out;
                        sb.append(it);
                        sb.append('\n');
                    }
                });
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(bufferedReader, null);
                Result.m408constructorimpl(Unit.INSTANCE);
                try {
                    Result.Companion companion2 = Result.INSTANCE;
                    InputStream errorStream = process.getErrorStream();
                    Intrinsics.checkNotNullExpressionValue(errorStream, "getErrorStream(...)");
                    Reader inputStreamReader2 = new InputStreamReader(errorStream, Charsets.UTF_8);
                    Result.m408constructorimpl(TextStreamsKt.readText(inputStreamReader2 instanceof BufferedReader ? (BufferedReader) inputStreamReader2 : new BufferedReader(inputStreamReader2, 8192)));
                } catch (Throwable th) {
                    Result.Companion companion3 = Result.INSTANCE;
                    Result.m408constructorimpl(ResultKt.createFailure(th));
                }
                try {
                    Result.Companion companion4 = Result.INSTANCE;
                    Result.m408constructorimpl(Integer.valueOf(process.waitFor()));
                } catch (Throwable th2) {
                    Result.Companion companion5 = Result.INSTANCE;
                    Result.m408constructorimpl(ResultKt.createFailure(th2));
                }
                done.countDown();
            } catch (Throwable th3) {
                try {
                    throw th3;
                } catch (Throwable th4) {
                    CloseableKt.closeFinally(bufferedReader, th3);
                    throw th4;
                }
            }
        } catch (Throwable th5) {
            Result.Companion companion6 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th5));
        }
    }

    private final NanoHTTPD.Response handleLogs(NanoHTTPD.IHTTPSession session) throws InterruptedException, IOException {
        String str;
        String str2;
        String str3;
        Integer intOrNull;
        List<String> list = session.getParameters().get("lines");
        int iCoerceIn = RangesKt.coerceIn((list == null || (str3 = (String) CollectionsKt.firstOrNull((List) list)) == null || (intOrNull = StringsKt.toIntOrNull(str3)) == null) ? 300 : intOrNull.intValue(), 10, NanoHTTPD.SOCKET_READ_TIMEOUT);
        List<String> list2 = session.getParameters().get("tag");
        String str4 = null;
        if (list2 != null && (str2 = (String) CollectionsKt.firstOrNull((List) list2)) != null && (!StringsKt.isBlank(str2))) {
            str4 = str2;
        }
        if (str4 != null) {
            str = "logcat -d -v time -t " + RangesKt.coerceIn(iCoerceIn * 20, PathInterpolatorCompat.MAX_NUM_POINTS, AccessibilityNodeInfoCompat.EXTRA_DATA_TEXT_CHARACTER_LOCATION_ARG_MAX_LENGTH) + " | grep -F " + shellQuote(str4) + " | tail -n " + iCoerceIn + "; true";
        } else {
            str = "logcat -d -v time -t " + iCoerceIn;
        }
        Pair<Integer, String> pairRunRoot = runRoot(str, 15000L);
        int iIntValue = pairRunRoot.component1().intValue();
        String strComponent2 = pairRunRoot.component2();
        if (iIntValue == 0 || !StringsKt.isBlank(strComponent2)) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "text/plain; charset=utf-8", strComponent2);
            responseNewFixedLengthResponse.addHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            Intrinsics.checkNotNull(responseNewFixedLengthResponse);
            return responseNewFixedLengthResponse;
        }
        return error("logcat failed (rc=" + iIntValue + ')');
    }

    private final String shellQuote(String s) {
        return "'" + StringsKt.replace$default(s, "'", "'\\''", false, 4, (Object) null) + '\'';
    }

    private final NanoHTTPD.Response handleMusicStatus() throws JSONException {
        String strTrim;
        Integer intOrNull;
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        JSONObject jSONObject = new JSONObject();
        String string = sharedPreferences.getString("music_enabled", "1");
        if (string == null) {
            string = "1";
        }
        jSONObject.put("enabled", Intrinsics.areEqual(string, "1"));
        String string2 = sharedPreferences.getString("music_volume", "50");
        jSONObject.put("volume", (string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 50 : intOrNull.intValue());
        LocationBridge locationBridge = this.locationBridge;
        jSONObject.put("nightMode", locationBridge != null ? locationBridge.isNightMode() : false);
        String strEvalJs$default = evalJs$default(this, "(function(){try{return window.musicGetCurrentTitle?String(window.musicGetCurrentTitle()||''):''}catch(e){return ''}})()", 0L, 2, null);
        if (strEvalJs$default == null || (strTrim = StringsKt.trim(strEvalJs$default, Typography.quote)) == null) {
            strTrim = "";
        }
        jSONObject.put("title", strTrim);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleMusicEnabled(boolean enabled) {
        this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).edit().putString("music_enabled", enabled ? "1" : "0").apply();
        evalJs$default(this, "(function(){if(window.musicSetEnabled){window.musicSetEnabled(" + enabled + ");return true}return false})()", 0L, 2, null);
        return ok(enabled ? "Music enabled" : "Music paused");
    }

    private final NanoHTTPD.Response handleMusicNext() {
        return Intrinsics.areEqual(evalJs$default(this, "(function(){if(window.musicForceNextTrack){window.musicForceNextTrack();return true}return false})()", 0L, 2, null), "true") ? ok("Next track") : error("Music player not ready");
    }

    private final NanoHTTPD.Response handleMusicVolume(NanoHTTPD.IHTTPSession session) {
        int iCoerceIn = RangesKt.coerceIn(new JSONObject(readBody(session)).optInt("value", 50), 0, 100);
        this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).edit().putString("music_volume", String.valueOf(iCoerceIn)).apply();
        evalJs$default(this, "(function(){if(window.musicSetVolume){window.musicSetVolume(" + (((double) iCoerceIn) / 100.0d) + ");return true}return false})()", 0L, 2, null);
        return ok("Music volume: " + iCoerceIn);
    }

    private final NanoHTTPD.Response handlePhotoNext() {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        final PhotoFrameController photoFrameController = mainActivity.getPhotoFrameController();
        if (photoFrameController == null) {
            return error("PhotoFrameController not initialized");
        }
        if (photoFrameController.getCurrentMode() != PhotoFrameController.Mode.PHOTO) {
            return error("Not in photo mode");
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handlePhotoNext$lambda$9(photoFrameController);
            }
        });
        return ok("Advancing to next photo");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePhotoNext$lambda$9(PhotoFrameController controller) {
        Intrinsics.checkNotNullParameter(controller, "$controller");
        controller.skipPhoto();
    }

    private final NanoHTTPD.Response handleDebugEval(NanoHTTPD.IHTTPSession session) throws JSONException, InterruptedException {
        try {
            JSONObject jSONObject = new JSONObject(readBody(session));
            String strOptString = jSONObject.optString(LocationWatcher.SRC_JS, "");
            Intrinsics.checkNotNull(strOptString);
            if (StringsKt.isBlank(strOptString)) {
                return error("Missing 'js'");
            }
            Object objEvalJs = evalJs(strOptString, RangesKt.coerceIn(jSONObject.optLong("timeoutMs", DeviceOrientationRequest.OUTPUT_PERIOD_FAST), 100L, 30000L));
            JSONObject jSONObject2 = new JSONObject();
            if (objEvalJs == null) {
                objEvalJs = JSONObject.NULL;
            }
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject2.put("result", objEvalJs).toString(2));
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        } catch (Exception unused) {
            return error("Invalid JSON");
        }
    }

    private final NanoHTTPD.Response handleComposeModes() {
        String string = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("photo_compose_modes", "");
        List listSplit$default = StringsKt.split$default((CharSequence) (string != null ? string : ""), new char[]{','}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
        Iterator it = listSplit$default.iterator();
        while (it.hasNext()) {
            String lowerCase = StringsKt.trim((CharSequence) it.next()).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList.add(lowerCase);
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            if (((String) obj).length() > 0) {
                arrayList2.add(obj);
            }
        }
        Set set = CollectionsKt.toSet(arrayList2);
        JSONArray jSONArray = new JSONArray();
        for (Pair<String, Integer> pair : PhotoComposer.INSTANCE.getMODES()) {
            String strComponent1 = pair.component1();
            jSONArray.put(new JSONObject().put("mode", strComponent1).put("weight", pair.component2().intValue()).put("enabled", set.isEmpty() || set.contains(strComponent1)));
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, new JSONObject().put("modes", jSONArray).toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0023  */
    private final NanoHTTPD.Response handleCompose(NanoHTTPD.IHTTPSession session) {
        String lowerCase;
        PhotoFrameController photoFrameController;
        String str;
        List<String> list = session.getParameters().get("mode");
        if (list == null || (str = (String) CollectionsKt.firstOrNull((List) list)) == null) {
            lowerCase = "polaroid";
        } else {
            lowerCase = str.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (lowerCase == null) {
                lowerCase = "polaroid";
            }
        }
        List<Pair<String, Integer>> modes = PhotoComposer.INSTANCE.getMODES();
        if (!(modes instanceof Collection) || !modes.isEmpty()) {
            Iterator<T> it = modes.iterator();
            while (it.hasNext()) {
                if (Intrinsics.areEqual(((Pair) it.next()).getFirst(), lowerCase)) {
                    Context context = this.context;
                    MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
                    if (mainActivity == null || (photoFrameController = mainActivity.getPhotoFrameController()) == null) {
                        return error("PhotoFrameController not initialized");
                    }
                    Bitmap bitmapBuildComposedBitmap = photoFrameController.buildComposedBitmap(lowerCase);
                    if (bitmapBuildComposedBitmap == null) {
                        return error("Nothing to render for '" + lowerCase + "' (need ≥2 photos; thennow needs two on the same calendar date in different years)");
                    }
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    bitmapBuildComposedBitmap.compress(Bitmap.CompressFormat.PNG, 90, byteArrayOutputStream);
                    bitmapBuildComposedBitmap.recycle();
                    byte[] byteArray = byteArrayOutputStream.toByteArray();
                    NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/png", new ByteArrayInputStream(byteArray), byteArray.length);
                    responseNewFixedLengthResponse.addHeader(HttpHeaders.CACHE_CONTROL, "no-store");
                    Intrinsics.checkNotNull(responseNewFixedLengthResponse);
                    return responseNewFixedLengthResponse;
                }
            }
        }
        return error("Unknown mode: " + lowerCase);
    }

    private final NanoHTTPD.Response handleCycleReset() {
        return Intrinsics.areEqual(evalJs$default(this, "(function(){if(window.resetDisplayCycle){window.resetDisplayCycle();return true}return false})()", 0L, 2, null), "true") ? ok("Weather cycle reset") : error("Page not ready");
    }

    private final GooglePhotosSync googleSyncOrNull() {
        Object objM408constructorimpl;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return null;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            HomeAssistantApi homeAssistantApi = this;
            objM408constructorimpl = Result.m408constructorimpl(mainActivity.getGoogleSync());
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        return (GooglePhotosSync) (Result.m414isFailureimpl(objM408constructorimpl) ? null : objM408constructorimpl);
    }

    private final NanoHTTPD.Response handleGoogleStatus() throws JSONException {
        GooglePhotosAuthService photosAuthService;
        GooglePhotosSync googlePhotosSyncGoogleSyncOrNull = googleSyncOrNull();
        if (googlePhotosSyncGoogleSyncOrNull == null) {
            return error("Google sync not initialized");
        }
        JSONObject jSONObjectStatus = googlePhotosSyncGoogleSyncOrNull.status();
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        jSONObjectStatus.put("useProxy", (mainActivity == null || (photosAuthService = mainActivity.getPhotosAuthService()) == null) ? true : photosAuthService.useProxy());
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObjectStatus.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleGoogleAlbums() throws JSONException {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        if (!mainActivity.getPhotosAuthService().isAuthenticated()) {
            return error("Not signed in to Google Photos");
        }
        Set set = CollectionsKt.toSet(mainActivity.getPhotosService().selectedGoogleAlbumIds());
        JSONArray jSONArray = new JSONArray();
        for (GooglePhotosService.GoogleAlbum googleAlbum : mainActivity.getPhotosService().listGoogleAlbums()) {
            JSONObject jSONObjectPut = new JSONObject().put("id", googleAlbum.getId()).put("title", googleAlbum.getTitle());
            Object mediaItemsCount = googleAlbum.getMediaItemsCount();
            if (mediaItemsCount == null) {
                mediaItemsCount = JSONObject.NULL;
            }
            jSONArray.put(jSONObjectPut.put("count", mediaItemsCount).put("selected", set.contains(googleAlbum.getId())));
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, new JSONObject().put("albums", jSONArray).put("selectedCount", set.size()).toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleGoogleAlbumsSelect(NanoHTTPD.IHTTPSession session) {
        ArrayList arrayListEmptyList;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        try {
            JSONArray jSONArrayOptJSONArray = new JSONObject(readBody(session)).optJSONArray("ids");
            if (jSONArrayOptJSONArray == null) {
                arrayListEmptyList = CollectionsKt.emptyList();
            } else {
                IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
                Iterator<Integer> it = intRangeUntil.iterator();
                while (it.hasNext()) {
                    arrayList.add(jSONArrayOptJSONArray.getString(((IntIterator) it).nextInt()));
                }
                arrayListEmptyList = arrayList;
            }
            if (arrayListEmptyList.isEmpty()) {
                mainActivity.getPhotosService().clearSelectedGoogleAlbums();
                return ok("Album selection cleared — all photos");
            }
            List<GooglePhotosService.GoogleAlbum> listListGoogleAlbums = mainActivity.getPhotosService().listGoogleAlbums();
            ArrayList arrayList2 = new ArrayList();
            for (Object obj : listListGoogleAlbums) {
                if (arrayListEmptyList.contains(((GooglePhotosService.GoogleAlbum) obj).getId())) {
                    arrayList2.add(obj);
                }
            }
            ArrayList arrayList3 = arrayList2;
            if (arrayList3.isEmpty()) {
                return error("None of the ids match an album");
            }
            mainActivity.getPhotosService().setSelectedGoogleAlbums(arrayList3);
            return ok("Selected " + arrayList3.size() + " album(s): " + CollectionsKt.joinToString$default(arrayList3, null, null, null, 0, null, new Function1<GooglePhotosService.GoogleAlbum, CharSequence>() { // from class: com.weatherstartv.HomeAssistantApi.handleGoogleAlbumsSelect.1
                @Override // kotlin.jvm.functions.Function1
                public final CharSequence invoke(GooglePhotosService.GoogleAlbum it2) {
                    Intrinsics.checkNotNullParameter(it2, "it");
                    return it2.getTitle();
                }
            }, 31, null));
        } catch (Exception unused) {
            return error("Invalid JSON");
        }
    }

    private final NanoHTTPD.Response handleGoogleSync() {
        GooglePhotosSync googlePhotosSyncGoogleSyncOrNull = googleSyncOrNull();
        if (googlePhotosSyncGoogleSyncOrNull == null) {
            return error("Google sync not initialized");
        }
        return googlePhotosSyncGoogleSyncOrNull.syncAsync(LocationWatcher.SRC_API) ? ok("Sync started") : error("Sync already running");
    }

    private final NanoHTTPD.Response handleGoogleSettings(NanoHTTPD.IHTTPSession session) {
        GooglePhotosSync googlePhotosSyncGoogleSyncOrNull = googleSyncOrNull();
        if (googlePhotosSyncGoogleSyncOrNull == null) {
            return error("Google sync not initialized");
        }
        try {
            JSONObject jSONObject = new JSONObject(readBody(session));
            googlePhotosSyncGoogleSyncOrNull.setSchedule(jSONObject.has("hours") ? Integer.valueOf(jSONObject.optInt("hours", 6)) : null, jSONObject.has("prune") ? Boolean.valueOf(jSONObject.optBoolean("prune", true)) : null);
            return ok("Auto-sync every " + googlePhotosSyncGoogleSyncOrNull.getAutoHours() + " h, prune=" + googlePhotosSyncGoogleSyncOrNull.getPruneRemoved());
        } catch (Exception unused) {
            return error("Invalid JSON");
        }
    }

    private final NanoHTTPD.Response handleGoogleAuthStart() {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        synchronized (this.googleAuthLock) {
            this.googleDeviceCode = null;
            this.googleAuthError = "";
            this.googleAuthStartedMs = System.currentTimeMillis();
            Unit unit = Unit.INSTANCE;
        }
        mainActivity.getPhotosAuthService().startDeviceCodeFlow(new AnonymousClass2(mainActivity));
        return ok("Sign-in started — poll /api/google/auth/status for the code");
    }

    /* JADX INFO: renamed from: com.weatherstartv.HomeAssistantApi$handleGoogleAuthStart$2, reason: invalid class name */
    /* JADX INFO: compiled from: HomeAssistantApi.kt */
    @Metadata(d1 = {"\u0000!\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\u0010\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH\u0016¨\u0006\n"}, d2 = {"com/weatherstartv/HomeAssistantApi$handleGoogleAuthStart$2", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeCallback;", "onAuthorized", "", "onDeviceCode", "response", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeResponse;", "onError", "message", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnonymousClass2 implements GooglePhotosAuthService.DeviceCodeCallback {
        final /* synthetic */ MainActivity $activity;

        AnonymousClass2(MainActivity mainActivity) {
            this.$activity = mainActivity;
        }

        @Override // com.weatherstartv.GooglePhotosAuthService.DeviceCodeCallback
        public void onDeviceCode(GooglePhotosAuthService.DeviceCodeResponse response) {
            Intrinsics.checkNotNullParameter(response, "response");
            HomeAssistantApi.this.googleDeviceCode = response;
        }

        @Override // com.weatherstartv.GooglePhotosAuthService.DeviceCodeCallback
        public void onAuthorized() {
            HomeAssistantApi.this.googleDeviceCode = null;
            final MainActivity mainActivity = this.$activity;
            new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$handleGoogleAuthStart$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.AnonymousClass2.onAuthorized$lambda$1(this.f$0, mainActivity);
                }
            }).start();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onAuthorized$lambda$1(AnonymousClass2 this$0, MainActivity activity) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(activity, "$activity");
            try {
                Result.Companion companion = Result.INSTANCE;
                Result.m408constructorimpl(Boolean.valueOf(activity.getPhotosService().refreshMediaItems()));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                Result.m408constructorimpl(ResultKt.createFailure(th));
            }
        }

        @Override // com.weatherstartv.GooglePhotosAuthService.DeviceCodeCallback
        public void onError(String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            HomeAssistantApi.this.googleAuthError = message;
        }
    }

    private final NanoHTTPD.Response handleGoogleAuthStatus() throws JSONException {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("authenticated", mainActivity.getPhotosAuthService().isAuthenticated());
        GooglePhotosAuthService.DeviceCodeResponse deviceCodeResponse = this.googleDeviceCode;
        if (deviceCodeResponse != null) {
            jSONObject.put("userCode", deviceCodeResponse.getUserCode());
            jSONObject.put("verificationUrl", deviceCodeResponse.getVerificationUrl());
            Object verificationUrlComplete = deviceCodeResponse.getVerificationUrlComplete();
            if (verificationUrlComplete == null) {
                verificationUrlComplete = JSONObject.NULL;
            }
            jSONObject.put("verificationUrlComplete", verificationUrlComplete);
            jSONObject.put("expiresIn", deviceCodeResponse.getExpiresIn());
        }
        jSONObject.put("error", this.googleAuthError);
        jSONObject.put("pending", (this.googleDeviceCode == null || mainActivity.getPhotosAuthService().isAuthenticated()) ? false : true);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleGoogleSignOut() {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        mainActivity.getPhotosAuthService().stopPolling();
        mainActivity.getPhotosAuthService().signOut();
        this.googleDeviceCode = null;
        return ok("Signed out of Google Photos");
    }

    private final NanoHTTPD.Response handleWeather() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("temp", WeatherDataCache.INSTANCE.getTemp());
        jSONObject.put("condition", WeatherDataCache.INSTANCE.getCondition());
        jSONObject.put("humidity", WeatherDataCache.INSTANCE.getHumidity());
        jSONObject.put("wind", WeatherDataCache.INSTANCE.getWindSpeed() + ' ' + WeatherDataCache.INSTANCE.getWindDir());
        jSONObject.put("city", WeatherDataCache.INSTANCE.getCity());
        jSONObject.put("state", WeatherDataCache.INSTANCE.getState());
        jSONObject.put("todayHi", WeatherDataCache.INSTANCE.getTodayHi());
        jSONObject.put("todayLo", WeatherDataCache.INSTANCE.getTodayLo());
        jSONObject.put("todayCond", WeatherDataCache.INSTANCE.getTodayCond());
        jSONObject.put("tomorrowDay", WeatherDataCache.INSTANCE.getTomorrowDay());
        jSONObject.put("tomorrowHi", WeatherDataCache.INSTANCE.getTomorrowHi());
        jSONObject.put("tomorrowLo", WeatherDataCache.INSTANCE.getTomorrowLo());
        jSONObject.put("tomorrowCond", WeatherDataCache.INSTANCE.getTomorrowCond());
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
        jSONObject.put("sources", WeatherDataCache.INSTANCE.getSourcesUsed());
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleConfig() throws JSONException {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("musicEnabled", sharedPreferences.getString("music_enabled", "1"));
        jSONObject.put("ttsEnabled", sharedPreferences.getString("tts_enabled", "true"));
        jSONObject.put("photosEnabled", sharedPreferences.getString("photos_enabled", "true"));
        jSONObject.put("photoDuration", sharedPreferences.getString("photo_duration", "15"));
        jSONObject.put("nightModeEnabled", sharedPreferences.getString("night_mode_enabled", "true"));
        jSONObject.put("nightModeStart", sharedPreferences.getString("night_mode_start", "23"));
        jSONObject.put("nightModeEnd", sharedPreferences.getString("night_mode_end", "6"));
        jSONObject.put("displaySpeed", sharedPreferences.getString("display_speed", "1.25"));
        jSONObject.put("crtEnabled", sharedPreferences.getString("crt_enabled", "false"));
        jSONObject.put("vcrEnabled", sharedPreferences.getString("vcr_enabled", "false"));
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleModeWeather() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    mainActivity.stopPhotoFrame();
                }
            });
        }
        return ok("Switched to weather mode");
    }

    private final NanoHTTPD.Response handleModePhotos() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.startPhotoFrame$default(mainActivity, false, 1, null);
                }
            });
        }
        return ok("Switched to photo mode");
    }

    private final NanoHTTPD.Response handleSpeak(NanoHTTPD.IHTTPSession session) {
        String strOptString = new JSONObject(readBody(session)).optString("text", "");
        Intrinsics.checkNotNull(strOptString);
        if (strOptString.length() == 0) {
            return error("Missing 'text' field");
        }
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge != null) {
            locationBridge.speak(strOptString);
        }
        return ok("Speaking: " + strOptString);
    }

    private final NanoHTTPD.Response handleTime() {
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, TimeZoneSync.INSTANCE.status(this.context).toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleTimeZone(NanoHTTPD.IHTTPSession session) {
        Object objM408constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            HomeAssistantApi homeAssistantApi = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(readBody(session)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        JSONObject jSONObject = new JSONObject();
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = jSONObject;
        }
        String strOptString = ((JSONObject) objM408constructorimpl).optString("zone", "");
        if (StringsKt.isBlank(strOptString)) {
            strOptString = WeatherDataCache.INSTANCE.getTimeZone();
        }
        String str = strOptString;
        Intrinsics.checkNotNull(str);
        if (StringsKt.isBlank(str)) {
            return error("No zone given and the location has not resolved one yet");
        }
        if (!TimeZoneSync.INSTANCE.isValidZone(str)) {
            return error("Unknown zone '" + str + '\'');
        }
        boolean z = !Intrinsics.areEqual(str, TimeZoneSync.INSTANCE.systemZone()) && TimeZoneSync.INSTANCE.apply(str);
        if (z) {
            Context context = this.context;
            final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            if (mainActivity != null) {
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda17
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeAssistantApi.handleTimeZone$lambda$24$lambda$23(mainActivity);
                    }
                });
            }
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, TimeZoneSync.INSTANCE.status(this.context).put("changed", z).toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleTimeZone$lambda$24$lambda$23(MainActivity a) {
        Intrinsics.checkNotNullParameter(a, "$a");
        WebView webView = (WebView) a.findViewById(R.id.webview);
        if (webView != null) {
            webView.reload();
        }
    }

    private final NanoHTTPD.Response handleVoiceStatus() {
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge == null) {
            return error("Voice not ready");
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, locationBridge.voiceStatus().toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleVoicePreview(NanoHTTPD.IHTTPSession session) {
        String strOptString;
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge == null) {
            return error("Voice not ready");
        }
        List<String> list = session.getParameters().get("text");
        if (list == null || (strOptString = (String) CollectionsKt.firstOrNull((List) list)) == null) {
            strOptString = session.getMethod() == NanoHTTPD.Method.POST ? new JSONObject(readBody(session)).optString("text", "") : "";
        }
        Intrinsics.checkNotNull(strOptString);
        if (StringsKt.isBlank(strOptString)) {
            return error("Missing 'text'");
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, locationBridge.previewSpeech(strOptString).toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleVoiceCache(NanoHTTPD.IHTTPSession session) throws InterruptedException {
        Object objM408constructorimpl;
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge == null) {
            return error("Voice not ready");
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            HomeAssistantApi homeAssistantApi = this;
            objM408constructorimpl = Result.m408constructorimpl(new JSONObject(readBody(session)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        JSONObject jSONObject = new JSONObject();
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = jSONObject;
        }
        JSONObject jSONObject2 = (JSONObject) objM408constructorimpl;
        String strOptString = jSONObject2.optString("city", WeatherDataCache.INSTANCE.getCity());
        String strOptString2 = jSONObject2.optString("state", WeatherDataCache.INSTANCE.getState());
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        Intrinsics.checkNotNull(strOptString);
        Intrinsics.checkNotNull(strOptString2);
        locationBridge.cacheLocalVoice(strOptString, strOptString2, new Function0<Unit>() { // from class: com.weatherstartv.HomeAssistantApi.handleVoiceCache.1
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
                countDownLatch.countDown();
            }
        });
        countDownLatch.await(15L, TimeUnit.SECONDS);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, locationBridge.voiceStatus().toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleVoiceStop() {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handleVoiceStop$lambda$26(this.f$0);
                }
            });
        }
        return ok("Stopped");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleVoiceStop$lambda$26(HomeAssistantApi this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        LocationBridge locationBridge = this$0.locationBridge;
        if (locationBridge != null) {
            locationBridge.stopSpeaking();
        }
    }

    private final NanoHTTPD.Response handleReload() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda28
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handleReload$lambda$27(mainActivity);
                }
            });
        }
        return ok("Display reloading");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleReload$lambda$27(MainActivity mainActivity) {
        WebView webView = (WebView) mainActivity.findViewById(R.id.webview);
        if (webView != null) {
            webView.reload();
        }
    }

    private final NanoHTTPD.Response handleLocation() throws JSONException {
        String lastError;
        LocationWatcher.Fix lastFix;
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS, 0);
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        LocationWatcher locationWatcher = mainActivity != null ? mainActivity.getLocationWatcher() : null;
        JSONObject jSONObject = new JSONObject();
        float f = sharedPreferences.getFloat(LocationBridge.KEY_LAT, Float.NaN);
        float f2 = sharedPreferences.getFloat(LocationBridge.KEY_LON, Float.NaN);
        jSONObject.put(LocationBridge.KEY_LAT, Float.isNaN(f) ? JSONObject.NULL : Double.valueOf(f));
        jSONObject.put(LocationBridge.KEY_LON, Float.isNaN(f2) ? JSONObject.NULL : Double.valueOf(f2));
        jSONObject.put("mode", sharedPreferences.getString(LocationWatcher.KEY_LOC_MODE, DebugKt.DEBUG_PROPERTY_VALUE_AUTO));
        String str = "";
        jSONObject.put("source", sharedPreferences.getString(LocationWatcher.KEY_LOC_SOURCE, ""));
        String string = sharedPreferences.getString(LocationWatcher.KEY_IPGEO, "1");
        jSONObject.put("ipGeo", !Intrinsics.areEqual(string != null ? string : "1", "0"));
        jSONObject.put("moveThresholdKm", locationWatcher != null ? locationWatcher.getMoveThresholdKm() : 20.0d);
        jSONObject.put("city", WeatherDataCache.INSTANCE.getCity());
        jSONObject.put("state", WeatherDataCache.INSTANCE.getState());
        jSONObject.put("lastCheck", sharedPreferences.getLong(LocationWatcher.KEY_LAST_CHECK, 0L));
        jSONObject.put("lastMove", sharedPreferences.getLong(LocationWatcher.KEY_LAST_MOVE, 0L));
        jSONObject.put("lastSource", sharedPreferences.getString(LocationWatcher.KEY_LAST_SOURCE, ""));
        jSONObject.put("lastIp", sharedPreferences.getString(LocationWatcher.KEY_LAST_IP, ""));
        if (locationWatcher != null && (lastFix = locationWatcher.getLastFix()) != null) {
            jSONObject.put("lastFix", new JSONObject().put(LocationBridge.KEY_LAT, lastFix.getLat()).put(LocationBridge.KEY_LON, lastFix.getLon()).put("label", lastFix.getLabel()).put("source", lastFix.getSource()).put("provider", lastFix.getProvider()).put("accuracyM", Double.isNaN(lastFix.getAccuracyM()) ? JSONObject.NULL : Double.valueOf(lastFix.getAccuracyM())));
        }
        if (locationWatcher != null && (lastError = locationWatcher.getLastError()) != null) {
            str = lastError;
        }
        jSONObject.put("lastError", str);
        if (locationWatcher != null) {
            jSONObject.put("beacons", locationWatcher.liteStats());
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleBeaconFix(NanoHTTPD.IHTTPSession session) {
        final LocationWatcher locationWatcher;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null || (locationWatcher = mainActivity.getLocationWatcher()) == null) {
            return error("Location watcher not running");
        }
        BeaconFixClient beaconFix = locationWatcher.getBeaconFix();
        if (session != null) {
            try {
                JSONObject jSONObject = new JSONObject(readBody(session));
                String strOptString = jSONObject.optString("host", "");
                Intrinsics.checkNotNull(strOptString);
                if (!(!StringsKt.isBlank(strOptString))) {
                    strOptString = null;
                }
                if (strOptString != null) {
                    beaconFix.setHost(strOptString);
                }
                if (jSONObject.optBoolean("forget", false)) {
                    beaconFix.forget();
                }
                if (jSONObject.optBoolean("pair", false) && !beaconFix.getPaired()) {
                    String strPair$default = BeaconFixClient.pair$default(beaconFix, null, 1, null);
                    if (strPair$default == null) {
                        return error("Pairing failed: " + beaconFix.getLastError());
                    }
                    new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() throws InterruptedException {
                            HomeAssistantApi.handleBeaconFix$lambda$32(locationWatcher);
                        }
                    }).start();
                    return ok("Pairing started — approve code " + strPair$default + " in BeaconFix");
                }
                if (beaconFix.getPaired()) {
                    LocationWatcher.check$default(locationWatcher, "beaconfix", true, false, 4, null);
                }
            } catch (Exception unused) {
                return error("Invalid JSON");
            }
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, beaconFix.status().toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleBeaconFix$lambda$32(LocationWatcher watcher) throws InterruptedException {
        Intrinsics.checkNotNullParameter(watcher, "$watcher");
        Thread.sleep(6000L);
        LocationWatcher.check$default(watcher, "beaconfix", true, false, 4, null);
    }

    private final NanoHTTPD.Response handleBeacons() {
        LocationWatcher locationWatcher;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null || (locationWatcher = mainActivity.getLocationWatcher()) == null) {
            return error("Location watcher not running");
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, locationWatcher.liteStats().toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleBeaconsImport(NanoHTTPD.IHTTPSession session) {
        LocationWatcher locationWatcher;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null || (locationWatcher = mainActivity.getLocationWatcher()) == null) {
            return error("Location watcher not running");
        }
        try {
            return ok("Imported " + locationWatcher.importPlacements(new JSONObject(readBody(session))) + " placement(s); Lite cache now " + locationWatcher.getLite().getLocator().getCache().placedCount() + " placed of " + locationWatcher.getLite().getLocator().getCache().getSize() + " APs");
        } catch (Exception unused) {
            return error("Invalid JSON (expected BeaconFix aps.json or {placements:{bssid:[lat,lon,acc]}})");
        }
    }

    private final NanoHTTPD.Response handleBeaconsTeach(NanoHTTPD.IHTTPSession session) throws InterruptedException {
        final LocationWatcher locationWatcher;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null || (locationWatcher = mainActivity.getLocationWatcher()) == null) {
            return error("Location watcher not running");
        }
        try {
            JSONObject jSONObject = new JSONObject(readBody(session));
            final double dOptDouble = jSONObject.optDouble(LocationBridge.KEY_LAT, Double.NaN);
            final double dOptDouble2 = jSONObject.optDouble(LocationBridge.KEY_LON, Double.NaN);
            if (!LocationWatcher.INSTANCE.isValid(dOptDouble, dOptDouble2)) {
                return error("Need valid lat/lon");
            }
            final double dCoerceIn = RangesKt.coerceIn(jSONObject.optDouble("acc", jSONObject.optDouble("accuracy", 30.0d)), 1.0d, 5000.0d);
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
            new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handleBeaconsTeach$lambda$33(booleanRef, locationWatcher, dOptDouble, dOptDouble2, dCoerceIn, countDownLatch);
                }
            }).start();
            countDownLatch.await(20L, TimeUnit.SECONDS);
            if (!booleanRef.element) {
                return error("Nothing heard to learn from (Wi-Fi off or no scan)");
            }
            String str = String.format("Lite taught %.5f, %.5f ±%d m", Arrays.copyOf(new Object[]{Double.valueOf(dOptDouble), Double.valueOf(dOptDouble2), Integer.valueOf((int) dCoerceIn)}, 3));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return ok(str);
        } catch (Exception unused) {
            return error("Invalid JSON");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleBeaconsTeach$lambda$33(Ref.BooleanRef taught, LocationWatcher watcher, double d, double d2, double d3, CountDownLatch latch) {
        Intrinsics.checkNotNullParameter(taught, "$taught");
        Intrinsics.checkNotNullParameter(watcher, "$watcher");
        Intrinsics.checkNotNullParameter(latch, "$latch");
        try {
            taught.element = watcher.teach(d, d2, d3);
        } finally {
            latch.countDown();
        }
    }

    private final NanoHTTPD.Response handleLocationRedetect(NanoHTTPD.IHTTPSession session) {
        LocationWatcher locationWatcher;
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null || (locationWatcher = mainActivity.getLocationWatcher()) == null) {
            return error("Location watcher not running");
        }
        Set of = SetsKt.setOf((Object[]) new String[]{"1", "true"});
        List<String> list = session.getParameters().get("offline");
        boolean zContains = CollectionsKt.contains(of, list != null ? (String) CollectionsKt.firstOrNull((List) list) : null);
        locationWatcher.check(zContains ? "api-offline" : LocationWatcher.SRC_API, true, zContains);
        return ok(zContains ? "Offline self-test started — Lite cache only" : "Location re-detection started");
    }

    private final NanoHTTPD.Response handleLocationSet(NanoHTTPD.IHTTPSession session) {
        MainActivity mainActivity;
        final LocationWatcher locationWatcher;
        try {
            final JSONObject jSONObject = new JSONObject(readBody(session));
            final double dOptDouble = jSONObject.optDouble(LocationBridge.KEY_LAT, Double.NaN);
            final double dOptDouble2 = jSONObject.optDouble(LocationBridge.KEY_LON, Double.NaN);
            if (!LocationWatcher.INSTANCE.isValid(dOptDouble, dOptDouble2)) {
                return error("lat/lon out of range");
            }
            String str = LocationWatcher.SRC_MANUAL;
            String str2 = Intrinsics.areEqual(jSONObject.optString("mode", LocationWatcher.SRC_MANUAL), DebugKt.DEBUG_PROPERTY_VALUE_AUTO) ? DebugKt.DEBUG_PROPERTY_VALUE_AUTO : LocationWatcher.SRC_MANUAL;
            final double dOptDouble3 = jSONObject.optDouble("accuracyM", Double.NaN);
            SharedPreferences.Editor editorPutString = this.context.getSharedPreferences(LocationBridge.PREFS, 0).edit().putFloat(LocationBridge.KEY_LAT, (float) dOptDouble).putFloat(LocationBridge.KEY_LON, (float) dOptDouble2).putString(LocationWatcher.KEY_LOC_MODE, str2);
            if (!Intrinsics.areEqual(str2, LocationWatcher.SRC_MANUAL)) {
                str = LocationWatcher.SRC_API;
            }
            editorPutString.putString(LocationWatcher.KEY_LOC_SOURCE, str).putLong(LocationWatcher.KEY_LAST_MOVE, System.currentTimeMillis()).apply();
            WeatherDataCache.INSTANCE.invalidateLocation();
            Context context = this.context;
            final MainActivity mainActivity2 = context instanceof MainActivity ? (MainActivity) context : null;
            if (mainActivity2 != null) {
                mainActivity = mainActivity2;
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda31
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeAssistantApi.handleLocationSet$lambda$34(mainActivity2, dOptDouble, dOptDouble2, jSONObject, dOptDouble3);
                    }
                });
            } else {
                mainActivity = mainActivity2;
            }
            if (!Double.isNaN(dOptDouble3) && 1.0d <= dOptDouble3 && dOptDouble3 <= 500.0d && mainActivity != null && (locationWatcher = mainActivity.getLocationWatcher()) != null) {
                new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda32
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeAssistantApi.handleLocationSet$lambda$37$lambda$36(this.f$0, locationWatcher, dOptDouble, dOptDouble2, dOptDouble3);
                    }
                }).start();
            }
            return ok("Location set to " + dOptDouble + ',' + dOptDouble2 + " (" + str2 + ')');
        } catch (Exception unused) {
            return error("Invalid JSON");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleLocationSet$lambda$34(MainActivity mainActivity, double d, double d2, JSONObject json, double d3) {
        Intrinsics.checkNotNullParameter(json, "$json");
        String strOptString = json.optString("label", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        mainActivity.onLocationChanged(new LocationWatcher.Fix(d, d2, "", LocationWatcher.SRC_API, strOptString, d3, null, 0, 192, null), LocationWatcher.SRC_API);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleLocationSet$lambda$37$lambda$36(HomeAssistantApi this$0, LocationWatcher w, double d, double d2, double d3) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(w, "$w");
        try {
            Result.Companion companion = Result.INSTANCE;
            Result.m408constructorimpl(Boolean.valueOf(w.teach(d, d2, d3)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
    }

    private final NanoHTTPD.Response handleNight(boolean enabled) {
        this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).edit().putString("night_mode_enabled", enabled ? "true" : "false").apply();
        return ok("Night mode: ".concat(enabled ? "ON" : "OFF"));
    }

    private final NanoHTTPD.Response handleBrightness(NanoHTTPD.IHTTPSession session) {
        int iOptInt = new JSONObject(readBody(session)).optInt("value", 128);
        try {
            Settings.System.putInt(this.context.getContentResolver(), "screen_brightness", RangesKt.coerceIn(iOptInt, 10, 255));
        } catch (Exception unused) {
        }
        return ok("Brightness: " + iOptInt);
    }

    static /* synthetic */ String evalJs$default(HomeAssistantApi homeAssistantApi, String str, long j, int i, Object obj) {
        if ((i & 2) != 0) {
            j = 2000;
        }
        return homeAssistantApi.evalJs(str, j);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final String evalJs(final String script, long timeoutMs) throws InterruptedException {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return null;
        }
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        final Ref.ObjectRef objectRef = new Ref.ObjectRef();
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda30
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.evalJs$lambda$39(mainActivity, script, countDownLatch, objectRef);
            }
        });
        countDownLatch.await(timeoutMs, TimeUnit.MILLISECONDS);
        String str = (String) objectRef.element;
        if (str == null || !(!Intrinsics.areEqual(str, "null"))) {
            return null;
        }
        return str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void evalJs$lambda$39(MainActivity activity, String script, final CountDownLatch latch, final Ref.ObjectRef result) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        Intrinsics.checkNotNullParameter(script, "$script");
        Intrinsics.checkNotNullParameter(latch, "$latch");
        Intrinsics.checkNotNullParameter(result, "$result");
        try {
            activity.getWebView$app_release().evaluateJavascript(script, new ValueCallback() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda11
                @Override // android.webkit.ValueCallback
                public final void onReceiveValue(Object obj) {
                    HomeAssistantApi.evalJs$lambda$39$lambda$38(result, latch, (String) obj);
                }
            });
        } catch (Exception unused) {
            latch.countDown();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static final void evalJs$lambda$39$lambda$38(Ref.ObjectRef result, CountDownLatch latch, String str) {
        Intrinsics.checkNotNullParameter(result, "$result");
        Intrinsics.checkNotNullParameter(latch, "$latch");
        result.element = str;
        latch.countDown();
    }

    private final NanoHTTPD.Response handleScreens() throws JSONException {
        Object objM408constructorimpl;
        Object objName;
        PhotoFrameController.Mode currentMode;
        JSONObject jSONObject = new JSONObject();
        String strEvalJs$default = evalJs$default(this, "(function(){try{return JSON.stringify(window.navigation&&window.navigation.list?window.navigation.list():null)}catch(e){return null}})()", 0L, 2, null);
        JSONArray jSONArray = null;
        if (strEvalJs$default != null) {
            try {
                Result.Companion companion = Result.INSTANCE;
                HomeAssistantApi homeAssistantApi = this;
                objM408constructorimpl = Result.m408constructorimpl(new JSONArray(new JSONObject("{\"a\":" + strEvalJs$default + '}').getString("a")));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            jSONArray = (JSONArray) (Result.m414isFailureimpl(objM408constructorimpl) ? null : objM408constructorimpl);
        }
        if (jSONArray != null && jSONArray.length() > 0) {
            jSONObject.put("displays", jSONArray);
            JSONArray jSONArray2 = new JSONArray();
            int length = jSONArray.length();
            for (int i = 0; i < length; i++) {
                jSONArray2.put(jSONArray.getJSONObject(i).optString("name"));
            }
            jSONObject.put("screens", jSONArray2);
        } else {
            jSONObject.put("screens", new JSONArray((Collection) CollectionsKt.listOf((Object[]) new String[]{"Current Conditions", "Extended Forecast", "Local Forecast", "Latest Observations", "Hourly Forecast", "Hourly Graph", "Almanac", "Doppler Radar", "Regional Forecast", "Hazards", "Live Webcam"})));
        }
        jSONObject.put("currentScreen", this.currentScreen);
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController == null || (currentMode = photoFrameController.getCurrentMode()) == null || (objName = currentMode.name()) == null) {
            objName = "WEATHER";
        }
        jSONObject.put("currentMode", objName);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    /* JADX WARN: Code duplicated, block: B:50:0x00a9  */
    /* JADX WARN: Code duplicated, block: B:72:0x00f5  */
    /* JADX WARN: Code duplicated, block: B:86:0x0142  */
    /* JADX WARN: Code duplicated, block: B:87:0x0155  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Instruction removed from duplicated block: B:86:0x0142, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:87:0x0155, please report this as an issue */
    private final NanoHTTPD.Response handleShowScreen(String name) throws InterruptedException, UnsupportedEncodingException {
        byte b;
        String str;
        String strDecode = URLDecoder.decode(name, "UTF-8");
        Context context = this.context;
        String strEvalJs$default = null;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        Intrinsics.checkNotNull(strDecode);
        String lowerCase = strDecode.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        switch (lowerCase.hashCode()) {
            case -1820889799:
                if (lowerCase.equals("extended")) {
                    strDecode = "Extended Forecast";
                }
                break;
            case -1415077225:
                if (lowerCase.equals("alerts")) {
                    strDecode = "Hazards";
                }
                break;
            case -1224222702:
                if (lowerCase.equals("hazard")) {
                    strDecode = "Hazards";
                }
                break;
            case -1211426191:
                if (lowerCase.equals("hourly")) {
                    strDecode = "Hourly Forecast";
                }
                break;
            case -791804933:
                if (lowerCase.equals("webcam")) {
                    strDecode = "Live Webcam";
                }
                break;
            case -690338273:
                if (lowerCase.equals("regional")) {
                    strDecode = "Regional Forecast";
                }
                break;
            case -502256185:
                if (lowerCase.equals("observations")) {
                    strDecode = "Latest Observations";
                }
                break;
            case 98615630:
                if (lowerCase.equals("graph")) {
                    strDecode = "Hourly Graph";
                }
                break;
            case 103145323:
                if (lowerCase.equals(ImagesContract.LOCAL)) {
                    strDecode = "Local Forecast";
                }
                break;
            case 108270342:
                if (lowerCase.equals("radar")) {
                    strDecode = "Doppler Radar";
                }
                break;
            case 1126940025:
                if (lowerCase.equals("current")) {
                    strDecode = "Current Conditions";
                }
                break;
        }
        String lowerCase2 = strDecode.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        int iHashCode = lowerCase2.hashCode();
        if (iHashCode != -1273775369) {
            if (iHashCode != 3377907) {
                if (iHashCode == 3449395 && lowerCase2.equals("prev")) {
                    b = -1;
                }
            } else if (lowerCase2.equals("next")) {
                b = 1;
            }
            b = 0;
        } else if (lowerCase2.equals("previous")) {
            b = -1;
        } else {
            b = 0;
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handleShowScreen$lambda$43(this.f$0, mainActivity);
            }
        });
        if (b == -1) {
            str = "(function(){if(!window.navigation)return false;window.navigation.navigatePrev();return true})()";
        } else if (b != 1) {
            str = "(function(){if(!window.navigation)return false;return window.navigation.navigateTo(" + JSONObject.quote(strDecode) + ")})()";
        } else {
            str = "(function(){if(!window.navigation)return false;window.navigation.navigateNext();return true})()";
        }
        for (int i = 0; i < 6; i++) {
            strEvalJs$default = evalJs$default(this, str, 0L, 2, null);
            if (!Intrinsics.areEqual(strEvalJs$default, "true")) {
                Thread.sleep(500L);
            } else {
                if (Intrinsics.areEqual(strEvalJs$default, "true")) {
                    return ok("Showing screen: " + strDecode);
                }
                return error("Screen not available: " + strDecode + " (page not ready or display disabled)");
            }
        }
        if (Intrinsics.areEqual(strEvalJs$default, "true")) {
            return ok("Showing screen: " + strDecode);
        }
        return error("Screen not available: " + strDecode + " (page not ready or display disabled)");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleShowScreen$lambda$43(HomeAssistantApi this$0, MainActivity activity) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(activity, "$activity");
        PhotoFrameController photoFrameController = this$0.photoFrameController;
        if ((photoFrameController != null ? photoFrameController.getCurrentMode() : null) != PhotoFrameController.Mode.WEATHER) {
            activity.stopPhotoFrame();
        }
    }

    private final NanoHTTPD.Response handleScreenshot() {
        Object objM408constructorimpl;
        int iIntValue;
        byte[] bArrInvoke;
        try {
            File file = new File(this.context.getCacheDir(), "screenshot.png");
            file.delete();
            final Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "screencap -p " + file.getAbsolutePath() + " >/dev/null 2>&1; chmod 644 " + file.getAbsolutePath()});
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handleScreenshot$lambda$47(this.f$0, countDownLatch, processExec);
                }
            }).start();
            boolean zAwait = countDownLatch.await(15L, TimeUnit.SECONDS);
            if (zAwait) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    HomeAssistantApi homeAssistantApi = this;
                    objM408constructorimpl = Result.m408constructorimpl(Integer.valueOf(processExec.exitValue()));
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.INSTANCE;
                    objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
                }
                if (Result.m414isFailureimpl(objM408constructorimpl)) {
                    objM408constructorimpl = -1;
                }
                iIntValue = ((Number) objM408constructorimpl).intValue();
            } else {
                iIntValue = -2;
            }
            Log.d(TAG, "screencap finished=" + zAwait + " rc=" + iIntValue + " bytes=" + file.length());
            if (zAwait && iIntValue == 0 && file.length() > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                byte[] bytes = FilesKt.readBytes(file);
                NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/png", new ByteArrayInputStream(bytes), bytes.length);
                responseNewFixedLengthResponse.addHeader(HttpHeaders.CACHE_CONTROL, "no-store");
                Intrinsics.checkNotNull(responseNewFixedLengthResponse);
                return responseNewFixedLengthResponse;
            }
            if (!zAwait) {
                processExec.destroy();
            }
            Function0<byte[]> function0 = this.captureFrame;
            if (function0 != null && (bArrInvoke = function0.invoke()) != null) {
                NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/jpeg", new ByteArrayInputStream(bArrInvoke), bArrInvoke.length);
                responseNewFixedLengthResponse2.addHeader(HttpHeaders.CACHE_CONTROL, "no-store");
                Intrinsics.checkNotNull(responseNewFixedLengthResponse2);
                return responseNewFixedLengthResponse2;
            }
            return error("Screenshot failed: no root screencap and frame capture unavailable");
        } catch (Exception e) {
            return error("Screenshot failed: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleScreenshot$lambda$47(HomeAssistantApi this$0, CountDownLatch done, Process process) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(done, "$done");
        try {
            Result.Companion companion = Result.INSTANCE;
            InputStream inputStream = process.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            Result.m408constructorimpl(TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        try {
            Result.Companion companion3 = Result.INSTANCE;
            InputStream errorStream = process.getErrorStream();
            Intrinsics.checkNotNullExpressionValue(errorStream, "getErrorStream(...)");
            Reader inputStreamReader2 = new InputStreamReader(errorStream, Charsets.UTF_8);
            Result.m408constructorimpl(TextStreamsKt.readText(inputStreamReader2 instanceof BufferedReader ? (BufferedReader) inputStreamReader2 : new BufferedReader(inputStreamReader2, 8192)));
        } catch (Throwable th2) {
            Result.Companion companion4 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th2));
        }
        try {
            Result.Companion companion5 = Result.INSTANCE;
            Result.m408constructorimpl(Integer.valueOf(process.waitFor()));
        } catch (Throwable th3) {
            Result.Companion companion6 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th3));
        }
        done.countDown();
    }

    private final NanoHTTPD.Response handleFrame() {
        Function0<byte[]> function0 = this.captureFrame;
        byte[] bArrInvoke = function0 != null ? function0.invoke() : null;
        if (bArrInvoke != null) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/jpeg", new ByteArrayInputStream(bArrInvoke), bArrInvoke.length);
            Intrinsics.checkNotNull(responseNewFixedLengthResponse);
            return responseNewFixedLengthResponse;
        }
        return error("Frame capture not available");
    }

    private final NanoHTTPD.Response handlePlayAudio(NanoHTTPD.IHTTPSession session) {
        Integer intOrNull;
        try {
            String str = session.getHeaders().get("content-length");
            int iIntValue = (str == null || (intOrNull = StringsKt.toIntOrNull(str)) == null) ? 0 : intOrNull.intValue();
            if (iIntValue == 0) {
                return error("No audio data");
            }
            if (iIntValue > 5000000) {
                return error("Audio too large (max 5MB)");
            }
            byte[] bArr = new byte[iIntValue];
            InputStream inputStream = session.getInputStream();
            int i = 0;
            while (i < iIntValue) {
                int i2 = inputStream.read(bArr, i, iIntValue - i);
                if (i2 < 0) {
                    break;
                }
                i += i2;
            }
            String str2 = session.getHeaders().get("content-type");
            String str3 = (str2 == null || !StringsKt.contains$default((CharSequence) str2, (CharSequence) "mpeg", false, 2, (Object) null)) ? ".wav" : ".mp3";
            final File file = new File(this.context.getCacheDir(), "custom_audio" + str3);
            FilesKt.writeBytes(file, bArr);
            Context context = this.context;
            MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            if (mainActivity != null) {
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeAssistantApi.handlePlayAudio$lambda$49(this.f$0, file);
                    }
                });
            }
            return ok("Playing custom audio (" + i + " bytes)");
        } catch (Exception e) {
            return error("Play failed: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePlayAudio$lambda$49(HomeAssistantApi this$0, File tmpFile) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(tmpFile, "$tmpFile");
        LocationBridge locationBridge = this$0.locationBridge;
        if (locationBridge != null) {
            String absolutePath = tmpFile.getAbsolutePath();
            Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
            locationBridge.playCustomAudio(absolutePath);
        }
    }

    private final NanoHTTPD.Response handleVolume(NanoHTTPD.IHTTPSession session) {
        int iOptInt = new JSONObject(readBody(session)).optInt("value", 50);
        this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).edit().putString("system_volume", String.valueOf(RangesKt.coerceIn(iOptInt, 0, 100))).apply();
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge != null) {
            locationBridge.setSystemVolume(RangesKt.coerceIn(iOptInt, 0, 100));
        }
        return ok("Volume: " + iOptInt);
    }

    private final NanoHTTPD.Response handleSystemReboot() {
        new Thread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handleSystemReboot$lambda$50();
            }
        }).start();
        return ok("Rebooting in 2 seconds");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleSystemReboot$lambda$50() {
        try {
            Runtime.getRuntime().exec(new String[]{"su", "-c", "reboot"});
        } catch (Exception unused) {
        }
    }

    private final NanoHTTPD.Response handleRestartApp() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handleRestartApp$lambda$51(mainActivity);
            }
        });
        return ok("Restarting app");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleRestartApp$lambda$51(MainActivity activity) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        Intent launchIntentForPackage = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launchIntentForPackage != null) {
            launchIntentForPackage.addFlags(335544320);
        }
        activity.startActivity(launchIntentForPackage);
        Process.killProcess(Process.myPid());
    }

    private final NanoHTTPD.Response handleAdbWifi(NanoHTTPD.IHTTPSession session) {
        NanoHTTPD.Response responseOk;
        try {
            if (new JSONObject(readBody(session)).optBoolean("enable", true)) {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "setprop service.adb.tcp.port 5555 && stop adbd && start adbd"});
                responseOk = ok("WiFi ADB enabled on port 5555");
            } else {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "setprop service.adb.tcp.port -1 && stop adbd && start adbd"});
                responseOk = ok("WiFi ADB disabled");
            }
            return responseOk;
        } catch (Exception e) {
            return error("ADB toggle failed: " + e.getMessage());
        }
    }

    private final NanoHTTPD.Response handleShell(NanoHTTPD.IHTTPSession session) throws NanoHTTPD.ResponseException, IOException {
        Process processExec;
        String body = readBody(session);
        String strOptString = new JSONObject(body).optString("command", "");
        Intrinsics.checkNotNull(strOptString);
        if (strOptString.length() == 0) {
            return error("Missing 'command' field");
        }
        try {
            if (new JSONObject(body).optBoolean("root", false)) {
                processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", strOptString});
            } else {
                processExec = Runtime.getRuntime().exec(new String[]{"sh", "-c", strOptString});
            }
            InputStream inputStream = processExec.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            String text = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
            InputStream errorStream = processExec.getErrorStream();
            Intrinsics.checkNotNullExpressionValue(errorStream, "getErrorStream(...)");
            Reader inputStreamReader2 = new InputStreamReader(errorStream, Charsets.UTF_8);
            String text2 = TextStreamsKt.readText(inputStreamReader2 instanceof BufferedReader ? (BufferedReader) inputStreamReader2 : new BufferedReader(inputStreamReader2, 8192));
            processExec.waitFor();
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("exitCode", processExec.exitValue());
            jSONObject.put("stdout", StringsKt.take(text, 8000));
            jSONObject.put("stderr", StringsKt.take(text2, 2000));
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
            Intrinsics.checkNotNull(responseNewFixedLengthResponse);
            return responseNewFixedLengthResponse;
        } catch (Exception e) {
            return error("Shell failed: " + e.getMessage());
        }
    }

    private final NanoHTTPD.Response handleSystemInfo() throws JSONException, InterruptedException {
        String strReplace$default;
        final JSONObject jSONObject = new JSONObject();
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity != null) {
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handleSystemInfo$lambda$53$lambda$52(jSONObject, mainActivity, countDownLatch);
                }
            });
            countDownLatch.await(2L, TimeUnit.SECONDS);
        }
        jSONObject.put("model", Build.MODEL);
        jSONObject.put("device", Build.DEVICE);
        jSONObject.put("androidVersion", Build.VERSION.RELEASE);
        jSONObject.put("sdkVersion", Build.VERSION.SDK_INT);
        jSONObject.put("buildId", Build.DISPLAY);
        jSONObject.put("serial", Build.SERIAL);
        jSONObject.put(CarContext.HARDWARE_SERVICE, Build.HARDWARE);
        jSONObject.put("appVersion", BuildConfig.VERSION_NAME);
        jSONObject.put("appVersionCode", BuildConfig.VERSION_CODE);
        Runtime runtime = Runtime.getRuntime();
        long j = 1024;
        jSONObject.put("memoryFree", (runtime.freeMemory() / j) / j);
        jSONObject.put("memoryTotal", (runtime.totalMemory() / j) / j);
        jSONObject.put("memoryMax", (runtime.maxMemory() / j) / j);
        jSONObject.put("uptime", SystemClock.elapsedRealtime() / ((long) 1000));
        StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
        long availableBlocksLong = statFs.getAvailableBlocksLong() * statFs.getBlockSizeLong();
        long j2 = Ints.MAX_POWER_OF_TWO;
        jSONObject.put("diskFreeGB", availableBlocksLong / j2);
        jSONObject.put("diskTotalGB", (statFs.getBlockCountLong() * statFs.getBlockSizeLong()) / j2);
        try {
            Object systemService = this.context.getApplicationContext().getSystemService(LocationWatcher.SRC_WIFI);
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.wifi.WifiManager");
            WifiManager wifiManager = (WifiManager) systemService;
            int ipAddress = wifiManager.getConnectionInfo().getIpAddress();
            StringBuilder sb = new StringBuilder();
            sb.append(ipAddress & 255);
            sb.append('.');
            sb.append((ipAddress >> 8) & 255);
            sb.append('.');
            sb.append((ipAddress >> 16) & 255);
            sb.append('.');
            sb.append((ipAddress >> 24) & 255);
            jSONObject.put("ipAddress", sb.toString());
            String ssid = wifiManager.getConnectionInfo().getSSID();
            if (ssid == null || (strReplace$default = StringsKt.replace$default(ssid, "\"", "", false, 4, (Object) null)) == null) {
                strReplace$default = "";
            }
            jSONObject.put("wifiSSID", strReplace$default);
            jSONObject.put("wifiSignal", wifiManager.getConnectionInfo().getRssi());
        } catch (Exception unused) {
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleSystemInfo$lambda$53$lambda$52(JSONObject j, MainActivity a, CountDownLatch latch) {
        Intrinsics.checkNotNullParameter(j, "$j");
        Intrinsics.checkNotNullParameter(a, "$a");
        Intrinsics.checkNotNullParameter(latch, "$latch");
        try {
            j.put("webviewHwAccelerated", a.getWebView$app_release().isHardwareAccelerated());
            j.put("webviewLayerType", a.getWebView$app_release().getLayerType());
            j.put("windowHwAccelerated", (a.getWindow().getAttributes().flags & 16777216) != 0);
            j.put("decorHwAccelerated", a.getWindow().getDecorView().isHardwareAccelerated());
        } catch (Exception unused) {
        } finally {
            latch.countDown();
        }
    }

    private final NanoHTTPD.Response handleInstallApk(NanoHTTPD.IHTTPSession session) {
        Integer intOrNull;
        try {
            String str = session.getHeaders().get("content-length");
            int iIntValue = (str == null || (intOrNull = StringsKt.toIntOrNull(str)) == null) ? 0 : intOrNull.intValue();
            if (iIntValue == 0) {
                return error("No APK data");
            }
            if (iIntValue > 100000000) {
                return error("APK too large (max 100MB)");
            }
            byte[] bArr = new byte[iIntValue];
            InputStream inputStream = session.getInputStream();
            int i = 0;
            while (i < iIntValue) {
                int i2 = inputStream.read(bArr, i, iIntValue - i);
                if (i2 < 0) {
                    break;
                }
                i += i2;
            }
            File file = new File(this.context.getCacheDir(), "remote_install.apk");
            FilesKt.writeBytes(file, bArr);
            Process processExec = Runtime.getRuntime().exec(new String[]{"pm", "install", "-r", file.getAbsolutePath()});
            InputStream inputStream2 = processExec.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream2, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream2, Charsets.UTF_8);
            String text = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
            processExec.waitFor();
            return ok("Install result: " + StringsKt.trim((CharSequence) text).toString());
        } catch (Exception e) {
            return error("Install failed: " + e.getMessage());
        }
    }

    private final NanoHTTPD.Response handleSetSetting(NanoHTTPD.IHTTPSession session) throws JSONException {
        final JSONObject jSONObject = new JSONObject(readBody(session));
        final SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        final ArrayList arrayList = new ArrayList();
        Iterator<String> itKeys = jSONObject.keys();
        Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
        while (true) {
            if (!itKeys.hasNext()) {
                break;
            }
            String next = itKeys.next();
            String string = jSONObject.getString(next);
            Intrinsics.checkNotNull(next);
            if (StringsKt.endsWith$default(next, "_api_key", false, 2, (Object) null) || StringsKt.endsWith$default(next, "_point_key", false, 2, (Object) null) || StringsKt.endsWith$default(next, "_map_key", false, 2, (Object) null) || StringsKt.endsWith$default(next, "_webcams_key", false, 2, (Object) null) || Intrinsics.areEqual(next, "google_api_key")) {
                SecurePrefs securePrefs = SecurePrefs.INSTANCE;
                Context context = this.context;
                Intrinsics.checkNotNull(string);
                securePrefs.putSecure(context, next, string);
            } else {
                editorEdit.putString(next, string);
            }
            arrayList.add(next);
        }
        editorEdit.apply();
        Context context2 = this.context;
        final MainActivity mainActivity = context2 instanceof MainActivity ? (MainActivity) context2 : null;
        if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handleSetSetting$lambda$55(arrayList, jSONObject, mainActivity, sharedPreferences);
                }
            });
        }
        return ok("Settings updated: " + CollectionsKt.joinToString$default(arrayList, ", ", null, null, 0, null, null, 62, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleSetSetting$lambda$55(List keys, JSONObject json, MainActivity mainActivity, SharedPreferences sharedPreferences) {
        Integer intOrNull;
        Intrinsics.checkNotNullParameter(keys, "$keys");
        Intrinsics.checkNotNullParameter(json, "$json");
        if (keys.contains("photo_duration")) {
            String strOptString = json.optString("photo_duration");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            Integer intOrNull2 = StringsKt.toIntOrNull(strOptString);
            mainActivity.updatePhotoDuration(intOrNull2 != null ? intOrNull2.intValue() : 7);
        }
        if (keys.contains("display_speed")) {
            mainActivity.reloadWithCurrentPrefs();
        }
        if (keys.contains("clock_opacity") || keys.contains("clock_position")) {
            String string = sharedPreferences.getString("clock_position", "Top-Right");
            mainActivity.updateClockPosition(string != null ? string : "Top-Right");
            String string2 = sharedPreferences.getString("clock_opacity", "85");
            mainActivity.updateOverlayOpacity((string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 85 : intOrNull.intValue());
        }
        if (keys.contains("photos_enabled")) {
            if (Intrinsics.areEqual(json.optString("photos_enabled"), "true")) {
                mainActivity.startPhotoFrame(false);
            } else {
                mainActivity.stopPhotoFrame();
            }
        }
        if (keys.contains("music_enabled")) {
            mainActivity.reloadWithCurrentPrefs();
        }
    }

    private final NanoHTTPD.Response handleGetSettings() throws JSONException {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        JSONObject jSONObject = new JSONObject();
        Map<String, ?> all = sharedPreferences.getAll();
        Intrinsics.checkNotNullExpressionValue(all, "getAll(...)");
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            jSONObject.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleAndroidSettings() {
        String strSelectedGoogleAlbumSummary;
        GooglePhotosAuthService photosAuthService;
        JSONObject jSONObject = new JSONObject();
        try {
            ContentResolver contentResolver = this.context.getContentResolver();
            SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
            Context context = this.context;
            MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            jSONObject.put("screen_brightness", Settings.System.getInt(contentResolver, "screen_brightness", 128));
            jSONObject.put("screen_brightness_mode", Settings.System.getInt(contentResolver, "screen_brightness_mode", 0));
            jSONObject.put("screen_off_timeout", Settings.System.getInt(contentResolver, "screen_off_timeout", 0));
            Object systemService = this.context.getSystemService("audio");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
            jSONObject.put("volume_music", ((AudioManager) systemService).getStreamVolume(3));
            boolean z = true;
            jSONObject.put("write_settings_granted", Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(this.context));
            jSONObject.put("photo_permission_granted", ContextCompat.checkSelfPermission(this.context, GooglePhotosService.INSTANCE.requiredPhotoPermission()) == 0);
            String string = sharedPreferences.getString("photos_enabled", "true");
            if (string == null) {
                string = "false";
            }
            jSONObject.put("photos_enabled", Intrinsics.areEqual(string, "true"));
            String string2 = sharedPreferences.getString("photo_source_frameo", "true");
            if (string2 == null) {
                string2 = "true";
            }
            jSONObject.put("photo_source_frameo", Intrinsics.areEqual(string2, "true"));
            String string3 = sharedPreferences.getString("photo_source_local", "true");
            if (string3 == null) {
                string3 = "true";
            }
            jSONObject.put("photo_source_local", Intrinsics.areEqual(string3, "true"));
            String string4 = sharedPreferences.getString("photo_source_google", "true");
            if (string4 == null) {
                string4 = "true";
            }
            jSONObject.put("photo_source_google", Intrinsics.areEqual(string4, "true"));
            if (mainActivity == null || (strSelectedGoogleAlbumSummary = mainActivity.selectedGoogleAlbumSummary()) == null) {
                strSelectedGoogleAlbumSummary = "All photos";
            }
            jSONObject.put("google_album_summary", strSelectedGoogleAlbumSummary);
            String string5 = sharedPreferences.getString("photo_collage_enabled", "true");
            if (string5 == null) {
                string5 = "true";
            }
            jSONObject.put("photo_collage_enabled", Intrinsics.areEqual(string5, "true"));
            jSONObject.put("photo_collage_frequency", sharedPreferences.getString("photo_collage_frequency", "5"));
            if (mainActivity == null || (photosAuthService = mainActivity.getPhotosAuthService()) == null || !photosAuthService.isAuthenticated()) {
                z = false;
            }
            jSONObject.put("google_photos_authenticated", z);
            jSONObject.put("wifi_adb_enabled", Intrinsics.areEqual(readSystemProperty("service.adb.tcp.port"), "5555"));
        } catch (Exception unused) {
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final String readSystemProperty(String name) {
        try {
            InputStream inputStream = Runtime.getRuntime().exec(new String[]{"getprop", name}).getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
            try {
                String string = StringsKt.trim((CharSequence) TextStreamsKt.readText(bufferedReader)).toString();
                CloseableKt.closeFinally(bufferedReader, null);
                return string;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(bufferedReader, th);
                    throw th2;
                }
            }
        } catch (Exception unused) {
            return "";
        }
    }

    private final NanoHTTPD.Response handlePhotosEnable(boolean enable) {
        this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).edit().putString("photos_enabled", enable ? "true" : "false").apply();
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (enable) {
            if (mainActivity != null) {
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda9
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.startPhotoFrame$default(mainActivity, false, 1, null);
                    }
                });
            }
        } else if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    mainActivity.stopPhotoFrame();
                }
            });
        }
        return ok("Photos ".concat(enable ? "enabled" : "disabled"));
    }

    private final NanoHTTPD.Response handlePhotosStatus() throws JSONException {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("enabled", Intrinsics.areEqual(sharedPreferences.getString("photos_enabled", "true"), "true"));
        jSONObject.put("mode", effectiveMode());
        PhotoFrameController photoFrameController = this.photoFrameController;
        jSONObject.put("running", photoFrameController != null ? photoFrameController.getRunning() : false);
        jSONObject.put("currentPhoto", this.currentPhoto);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleBatchStart(NanoHTTPD.IHTTPSession session) {
        try {
            JSONObject jSONObject = new JSONObject(readBody(session));
            int iOptInt = jSONObject.optInt("total", 0);
            long jOptLong = jSONObject.optLong("totalBytes", 0L);
            Context context = this.context;
            final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            if (mainActivity != null && iOptInt > 0) {
                synchronized (this.batchLock) {
                    this.batchTotal = iOptInt;
                    this.batchTotalBytes = jOptLong;
                    this.batchCount = 0;
                    this.batchBytes = 0L;
                    this.batchLastTime = System.currentTimeMillis();
                    Unit unit = Unit.INSTANCE;
                }
                this.batchHandler.removeCallbacksAndMessages(null);
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeAssistantApi.handleBatchStart$lambda$61(this.f$0, mainActivity);
                    }
                });
            }
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, "{\"status\":\"ok\",\"total\":" + iOptInt + ",\"totalBytes\":" + jOptLong + '}');
            Intrinsics.checkNotNull(responseNewFixedLengthResponse);
            return responseNewFixedLengthResponse;
        } catch (Exception e) {
            return error("batch_start failed: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleBatchStart$lambda$61(HomeAssistantApi this$0, MainActivity mainActivity) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateBatchProgress(mainActivity);
    }

    private final NanoHTTPD.Response handlePhotoUpload(NanoHTTPD.IHTTPSession session) {
        String str;
        Object next;
        Pair pair;
        boolean z;
        String str2;
        int i;
        Long longOrNull;
        try {
            String str3 = session.getHeaders().get("content-length");
            long j = 0;
            long jLongValue = (str3 == null || (longOrNull = StringsKt.toLongOrNull(str3)) == null) ? 0L : longOrNull.longValue();
            if (jLongValue == 0) {
                return error("No image data");
            }
            String str4 = session.getHeaders().get("content-type");
            if (str4 == null) {
                str4 = "image/jpeg";
            }
            String lowerCase = str4.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            boolean zStartsWith$default = StringsKt.startsWith$default(lowerCase, "video/", false, 2, (Object) null);
            long j2 = zStartsWith$default ? MAX_VIDEO_BYTES : MAX_IMAGE_BYTES;
            if (jLongValue > j2) {
                return error("File too large (max " + (j2 / ((long) DurationKt.NANOS_IN_MILLIS)) + "MB)");
            }
            if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "png", false, 2, (Object) null)) {
                str = ".png";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "webp", false, 2, (Object) null)) {
                str = ".webp";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "gif", false, 2, (Object) null)) {
                str = ".gif";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "mp4", false, 2, (Object) null)) {
                str = ".mp4";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "quicktime", false, 2, (Object) null)) {
                str = ".mov";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "webm", false, 2, (Object) null)) {
                str = ".webm";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "3gpp", false, 2, (Object) null)) {
                str = ".3gp";
            } else if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "matroska", false, 2, (Object) null)) {
                str = ".mkv";
            } else {
                str = zStartsWith$default ? ".mp4" : ".jpg";
            }
            String str5 = session.getHeaders().get("x-filename");
            String str6 = str5;
            String strReplace = (str6 != null && !StringsKt.isBlank(str6)) ? new Regex("[^a-zA-Z0-9._-]").replace(str5, "_") : "ot8_" + System.currentTimeMillis() + str;
            File file = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
            try {
                file.mkdirs();
                File file2 = new File(file, ".write_test");
                FilesKt.writeBytes(file2, new byte[]{0});
                file2.delete();
            } catch (Exception unused) {
                file = new File(this.context.getExternalFilesDir(null), "photos");
                file.mkdirs();
            }
            File file3 = new File(file, strReplace);
            this.uploadSemaphore.acquire();
            try {
                byte[] bArr = new byte[65536];
                FileOutputStream fileOutputStream = new FileOutputStream(file3);
                try {
                    FileOutputStream fileOutputStream2 = fileOutputStream;
                    InputStream inputStream = session.getInputStream();
                    long j3 = 0;
                    for (int i2 = 0; jLongValue > j && (i = inputStream.read(bArr, i2, (int) Math.min(65536, jLongValue))) >= 0; i2 = 0) {
                        fileOutputStream2.write(bArr, i2, i);
                        long j4 = i;
                        InputStream inputStream2 = inputStream;
                        j3 += j4;
                        jLongValue -= j4;
                        if (j3 > j2) {
                            file3.delete();
                            NanoHTTPD.Response responseError = error("File too large (max " + (j2 / ((long) DurationKt.NANOS_IN_MILLIS)) + "MB)");
                            CloseableKt.closeFinally(fileOutputStream, null);
                            this.uploadSemaphore.release();
                            System.gc();
                            return responseError;
                        }
                        inputStream = inputStream2;
                        j = 0;
                    }
                    long j5 = j3;
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(fileOutputStream, null);
                    this.uploadSemaphore.release();
                    System.gc();
                    String str7 = session.getHeaders().get("x-gps-lat");
                    String str8 = session.getHeaders().get("x-gps-lat-ref");
                    String str9 = session.getHeaders().get("x-gps-lon");
                    String str10 = session.getHeaders().get("x-gps-lon-ref");
                    if (GpsCoords.INSTANCE.fromDms(str7, str8, str9, str10) != null) {
                        try {
                            FilesKt.writeText$default(new File(file, StringsKt.substringBeforeLast$default(strReplace, '.', (String) null, 2, (Object) null) + ".gps"), "{\"lat\":\"" + str7 + "\",\"latRef\":\"" + str8 + "\",\"lon\":\"" + str9 + "\",\"lonRef\":\"" + str10 + "\"}", null, 2, null);
                        } catch (Exception unused2) {
                        }
                    }
                    Intent intent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
                    intent.setData(Uri.fromFile(file3));
                    this.context.sendBroadcast(intent);
                    Iterator it = SequencesKt.sequenceOf(session.getHeaders().get("x-ote-source"), session.getHeaders().get("x-upload-source"), session.getHeaders().get("user-agent")).iterator();
                    do {
                        if (!it.hasNext()) {
                            next = null;
                            break;
                        }
                        next = it.next();
                        str2 = (String) next;
                    } while (!(!(str2 == null || StringsKt.isBlank(str2))));
                    String str11 = (String) next;
                    if (str11 == null) {
                        str11 = "";
                    }
                    String lowerCase2 = str11.toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                    if (StringsKt.contains$default((CharSequence) lowerCase2, (CharSequence) "frameo", false, 2, (Object) null)) {
                        pair = TuplesKt.to("frameo_sandbox", "Frameo sandbox link");
                    } else {
                        pair = StringsKt.contains$default((CharSequence) lowerCase2, (CharSequence) "freemeo", false, 2, (Object) null) ? TuplesKt.to("freemeo_link", "Freemeo Link") : TuplesKt.to("remote_upload", "Remote upload");
                    }
                    String str12 = (String) pair.component1();
                    String str13 = (String) pair.component2();
                    Context context = this.context;
                    final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
                    if (mainActivity != null) {
                        final Ref.LongRef longRef = new Ref.LongRef();
                        synchronized (this.batchLock) {
                            this.batchCount++;
                            this.batchBytes += j5;
                            this.batchLastTime = System.currentTimeMillis();
                            this.batchSourceLabel = str13;
                            int i3 = this.batchTotal;
                            z = i3 > 0 && this.batchCount >= i3;
                            longRef.element = i3 > 0 ? this.BATCH_STALL_MS : this.BATCH_WINDOW_MS;
                            Unit unit2 = Unit.INSTANCE;
                        }
                        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda24
                            @Override // java.lang.Runnable
                            public final void run() {
                                HomeAssistantApi.handlePhotoUpload$lambda$65(this.f$0, mainActivity);
                            }
                        });
                        this.batchHandler.removeCallbacksAndMessages(null);
                        if (z) {
                            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda25
                                @Override // java.lang.Runnable
                                public final void run() {
                                    HomeAssistantApi.handlePhotoUpload$lambda$66(this.f$0, mainActivity);
                                }
                            });
                        } else {
                            this.batchHandler.postDelayed(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda26
                                @Override // java.lang.Runnable
                                public final void run() {
                                    HomeAssistantApi.handlePhotoUpload$lambda$69(this.f$0, longRef, mainActivity);
                                }
                            }, longRef.element + ((long) 500));
                        }
                    }
                    UploadReceiptStore.Receipt receiptRecord = UploadReceiptStore.INSTANCE.record(this.context, str12, str13, CollectionsKt.listOf(new UploadReceiptStore.Item(strReplace, file3.length())), file);
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put(NotificationCompat.CATEGORY_STATUS, "ok");
                    jSONObject.put("filename", strReplace);
                    jSONObject.put("size", j5);
                    jSONObject.put("path", file3.getAbsolutePath());
                    jSONObject.put("source", receiptRecord.getSourceLabel());
                    jSONObject.put("receivedCount", receiptRecord.getItemCount());
                    jSONObject.put("photoLibraryBytes", receiptRecord.getPhotoLibraryBytes());
                    jSONObject.put("freeBytes", receiptRecord.getFreeBytes());
                    jSONObject.put("totalStorageBytes", receiptRecord.getTotalStorageBytes());
                    NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
                    Intrinsics.checkNotNull(responseNewFixedLengthResponse);
                    return responseNewFixedLengthResponse;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(fileOutputStream, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                this.uploadSemaphore.release();
                System.gc();
                throw th3;
            }
        } catch (Exception e) {
            Log.e(TAG, "Upload failed: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
            return error("Upload failed: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePhotoUpload$lambda$65(HomeAssistantApi this$0, MainActivity mainActivity) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateBatchProgress(mainActivity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePhotoUpload$lambda$66(HomeAssistantApi this$0, MainActivity mainActivity) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finishBatch(mainActivity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePhotoUpload$lambda$69(final HomeAssistantApi this$0, Ref.LongRef idleWindow, final MainActivity mainActivity) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(idleWindow, "$idleWindow");
        synchronized (this$0.batchLock) {
            if (System.currentTimeMillis() - this$0.batchLastTime >= idleWindow.element) {
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda18
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeAssistantApi.handlePhotoUpload$lambda$69$lambda$68$lambda$67(this.f$0, mainActivity);
                    }
                });
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePhotoUpload$lambda$69$lambda$68$lambda$67(HomeAssistantApi this$0, MainActivity mainActivity) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finishBatch(mainActivity);
    }

    private final NanoHTTPD.Response handlePhotosList() throws JSONException {
        File[] fileArrListFiles;
        File file = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
        File file2 = new File(this.context.getExternalFilesDir(null), "photos");
        JSONObject jSONObject = new JSONObject();
        JSONArray jSONArray = new JSONArray();
        for (Triple triple : CollectionsKt.listOf((Object[]) new Triple[]{new Triple(file, ImagesContract.LOCAL, "onthe8s_photos"), new Triple(file2, "uploaded", "app_photos")})) {
            File file3 = (File) triple.component1();
            String str = (String) triple.component2();
            if (file3.exists() && (fileArrListFiles = file3.listFiles()) != null) {
                ArrayList<File> arrayList = new ArrayList();
                for (File file4 : fileArrListFiles) {
                    if (file4.isFile() && file4.length() > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                        Intrinsics.checkNotNull(file4);
                        String lowerCase = FilesKt.getExtension(file4).toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                        if (!Intrinsics.areEqual(lowerCase, "gps")) {
                            arrayList.add(file4);
                        }
                    }
                }
                for (File file5 : arrayList) {
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("name", file5.getName());
                    jSONObject2.put("path", file5.getAbsolutePath());
                    jSONObject2.put("size", file5.length());
                    jSONObject2.put("modified", file5.lastModified());
                    jSONObject2.put("source", str);
                    Intrinsics.checkNotNull(file5);
                    jSONObject2.put("kind", mediaKind(file5));
                    jSONArray.put(jSONObject2);
                }
            }
        }
        jSONObject.put("count", jSONArray.length());
        jSONObject.put("photos", jSONArray);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handlePhotosThumb(NanoHTTPD.IHTTPSession session) {
        String str;
        String strReplace;
        Bitmap bitmapDecodeFile;
        List<String> list = session.getParameters().get("name");
        if (list == null || (str = (String) CollectionsKt.firstOrNull((List) list)) == null || (strReplace = new Regex("[/\\\\]").replace(str, "")) == null) {
            return error("Missing 'name' param");
        }
        Object obj = null;
        List listListOf = CollectionsKt.listOf((Object[]) new File[]{new File(Environment.getExternalStorageDirectory(), "onthe8s_photos"), new File(Environment.getExternalStorageDirectory(), "frameo_files/media"), new File(this.context.getExternalFilesDir(null), "photos")});
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listListOf, 10));
        Iterator it = listListOf.iterator();
        while (it.hasNext()) {
            arrayList.add(new File((File) it.next(), strReplace));
        }
        for (Object obj2 : arrayList) {
            if (((File) obj2).exists()) {
                obj = obj2;
                break;
            }
        }
        File file = (File) obj;
        if (file == null) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, "text/plain", "Not found");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        }
        try {
            if (Intrinsics.areEqual(mediaKind(file), "video")) {
                bitmapDecodeFile = ThumbnailUtils.createVideoThumbnail(file.getAbsolutePath(), 1);
            } else {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 8;
                bitmapDecodeFile = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
            }
            if (bitmapDecodeFile == null) {
                NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.INTERNAL_ERROR, "text/plain", "Decode failed");
                Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse2, "newFixedLengthResponse(...)");
                return responseNewFixedLengthResponse2;
            }
            Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapDecodeFile, 160, 160, true);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap, "createScaledBitmap(...)");
            bitmapDecodeFile.recycle();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmapCreateScaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
            bitmapCreateScaledBitmap.recycle();
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            NanoHTTPD.Response responseNewFixedLengthResponse3 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/jpeg", new ByteArrayInputStream(byteArray), byteArray.length);
            Intrinsics.checkNotNull(responseNewFixedLengthResponse3);
            return responseNewFixedLengthResponse3;
        } catch (Exception e) {
            NanoHTTPD.Response.Status status = NanoHTTPD.Response.Status.INTERNAL_ERROR;
            String message = e.getMessage();
            if (message == null) {
                message = "Error";
            }
            NanoHTTPD.Response responseNewFixedLengthResponse4 = NanoHTTPD.newFixedLengthResponse(status, "text/plain", message);
            Intrinsics.checkNotNull(responseNewFixedLengthResponse4);
            return responseNewFixedLengthResponse4;
        }
    }

    private final String mediaKind(File file) {
        String lowerCase = FilesKt.getExtension(file).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (VIDEO_EXTS.contains(lowerCase)) {
            return "video";
        }
        return Intrinsics.areEqual(lowerCase, "gif") ? "gif" : "photo";
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:56:0x012d  */
    /* JADX WARN: Code duplicated, block: B:65:0x0148  */
    private final NanoHTTPD.Response handlePhotoFile(NanoHTTPD.IHTTPSession session) {
        String str;
        String strReplace;
        String str2;
        List<String> list = session.getParameters().get("name");
        if (list == null || (str = (String) CollectionsKt.firstOrNull((List) list)) == null || (strReplace = new Regex("[/\\\\]").replace(str, "")) == null) {
            return error("Missing 'name' param");
        }
        Object obj = null;
        List listListOf = CollectionsKt.listOf((Object[]) new File[]{new File(Environment.getExternalStorageDirectory(), "onthe8s_photos"), new File(Environment.getExternalStorageDirectory(), "frameo_files/media"), new File(this.context.getExternalFilesDir(null), "photos")});
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listListOf, 10));
        Iterator it = listListOf.iterator();
        while (it.hasNext()) {
            arrayList.add(new File((File) it.next(), strReplace));
        }
        for (Object obj2 : arrayList) {
            if (((File) obj2).isFile()) {
                obj = obj2;
                break;
            }
        }
        File file = (File) obj;
        if (file == null) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, "text/plain", "Not found");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        }
        String lowerCase = FilesKt.getExtension(file).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        switch (lowerCase) {
            case "3gp":
                str2 = "video/3gpp";
                break;
            case "gif":
                str2 = "image/gif";
                break;
            case "jpg":
                str2 = "image/jpeg";
                break;
            case "mkv":
                str2 = "video/x-matroska";
                break;
            case "mp4":
                str2 = "video/mp4";
                break;
            case "mov":
                str2 = "video/quicktime";
                break;
            case "png":
                str2 = "image/png";
                break;
            case "jpeg":
                str2 = "image/jpeg";
                break;
            case "webm":
                str2 = "video/webm";
                break;
            case "webp":
                str2 = "image/webp";
                break;
            default:
                str2 = "application/octet-stream";
                break;
        }
        NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, str2, new FileInputStream(file), file.length());
        responseNewFixedLengthResponse2.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + Typography.quote);
        responseNewFixedLengthResponse2.addHeader("X-Modified", String.valueOf(file.lastModified()));
        Intrinsics.checkNotNull(responseNewFixedLengthResponse2);
        return responseNewFixedLengthResponse2;
    }

    private final NanoHTTPD.Response handlePhotoDelete(NanoHTTPD.IHTTPSession session) {
        Object next;
        String strOptString = new JSONObject(readBody(session)).optString("filename", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String strReplace = new Regex("[/\\\\]").replace(strOptString, "");
        if (StringsKt.isBlank(strReplace)) {
            return error("Missing 'filename'");
        }
        List listListOf = CollectionsKt.listOf((Object[]) new File[]{new File(Environment.getExternalStorageDirectory(), "onthe8s_photos"), new File(Environment.getExternalStorageDirectory(), "frameo_files/media"), new File(this.context.getExternalFilesDir(null), "photos")});
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listListOf, 10));
        Iterator it = listListOf.iterator();
        while (it.hasNext()) {
            arrayList.add(new File((File) it.next(), strReplace));
        }
        Iterator it2 = arrayList.iterator();
        do {
            if (!it2.hasNext()) {
                next = null;
                break;
            }
            next = it2.next();
        } while (!((File) next).exists());
        File file = (File) next;
        if (file != null && file.delete()) {
            new File(file.getParent(), StringsKt.substringBeforeLast$default(strReplace, '.', (String) null, 2, (Object) null) + ".gps").delete();
            return ok("Deleted: " + strReplace);
        }
        return error("File not found or couldn't delete: " + strReplace);
    }

    private final NanoHTTPD.Response handlePhotoGps(NanoHTTPD.IHTTPSession session) {
        Object next;
        try {
            JSONObject jSONObject = new JSONObject(readBody(session));
            String strOptString = jSONObject.optString("filename", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String strReplace = new Regex("[/\\\\]").replace(strOptString, "");
            if (StringsKt.isBlank(strReplace)) {
                return error("Missing 'filename'");
            }
            String strOptString2 = jSONObject.optString(LocationBridge.KEY_LAT, "");
            if (StringsKt.isBlank(strOptString2)) {
                return error("Missing 'lat'");
            }
            String str = strOptString2;
            String strOptString3 = jSONObject.optString("lat_ref", "N");
            String strOptString4 = jSONObject.optString(LocationBridge.KEY_LON, "");
            if (StringsKt.isBlank(strOptString4)) {
                return error("Missing 'lon'");
            }
            String str2 = strOptString4;
            String strOptString5 = jSONObject.optString("lon_ref", ExifInterface.LONGITUDE_EAST);
            Iterator it = CollectionsKt.listOf((Object[]) new File[]{new File(Environment.getExternalStorageDirectory(), "onthe8s_photos"), new File(this.context.getExternalFilesDir(null), "photos")}).iterator();
            do {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
            } while (!new File((File) next, strReplace).exists());
            File file = (File) next;
            if (file == null) {
                return error("File not found: " + strReplace);
            }
            File file2 = new File(file, StringsKt.substringBeforeLast$default(strReplace, '.', (String) null, 2, (Object) null) + ".gps");
            if (GpsCoords.INSTANCE.fromDms(str, strOptString3, str2, strOptString5) == null) {
                if (file2.exists()) {
                    file2.delete();
                }
                return error("GPS coordinates are zero or invalid — sidecar not written");
            }
            FilesKt.writeText$default(file2, "{\"lat\":\"" + str + "\",\"latRef\":\"" + strOptString3 + "\",\"lon\":\"" + str2 + "\",\"lonRef\":\"" + strOptString5 + "\"}", null, 2, null);
            return ok("GPS saved for " + strReplace);
        } catch (Exception e) {
            return error("GPS update failed: " + e.getMessage());
        }
    }

    private final NanoHTTPD.Response handleSolarPreview(NanoHTTPD.IHTTPSession session) {
        JSONObject jSONObject;
        try {
            jSONObject = new JSONObject(readBody(session));
        } catch (Exception unused) {
            jSONObject = new JSONObject();
        }
        String strOptString = jSONObject.optString("kind", "sunrise");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        final String lowerCase = strOptString.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String strOptString2 = jSONObject.optString("time");
        if (StringsKt.isBlank(strOptString2)) {
            strOptString2 = Intrinsics.areEqual(lowerCase, "sunset") ? "7:42 PM" : "6:38 AM";
        }
        final String str = strOptString2;
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("MainActivity not available");
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda33
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handleSolarPreview$lambda$83(mainActivity, lowerCase, str);
            }
        });
        return ok("Solar preview fired: " + lowerCase + " at " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleSolarPreview$lambda$83(MainActivity activity, String kindStr, String str) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        Intrinsics.checkNotNullParameter(kindStr, "$kindStr");
        Intrinsics.checkNotNull(str);
        activity.previewSolarEvent(kindStr, str);
    }

    private final NanoHTTPD.Response handleHeatmapTest() {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("MainActivity not available");
        }
        PhotoFrameController photoFrameController = mainActivity.getPhotoFrameController();
        if (photoFrameController == null) {
            return error("PhotoFrameController not initialized");
        }
        Bitmap bitmapBuildHeatmapBitmap = photoFrameController.buildHeatmapBitmap();
        if (bitmapBuildHeatmapBitmap == null) {
            return error("buildHeatmapBitmap returned null (no coords + no fallback lat/lon)");
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmapBuildHeatmapBitmap.compress(Bitmap.CompressFormat.PNG, 90, byteArrayOutputStream);
        bitmapBuildHeatmapBitmap.recycle();
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/png", new ByteArrayInputStream(byteArray), byteArray.length);
        responseNewFixedLengthResponse.addHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        Intrinsics.checkNotNull(responseNewFixedLengthResponse);
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleStripExif() throws Throwable {
        File[] fileArr = new File[2];
        fileArr[0] = new File(Environment.getExternalStorageDirectory(), "onthe8s_photos");
        File externalFilesDir = this.context.getExternalFilesDir(null);
        fileArr[1] = externalFilesDir != null ? new File(externalFilesDir, "photos") : null;
        List listListOfNotNull = CollectionsKt.listOfNotNull((Object[]) fileArr);
        ArrayList arrayList = new ArrayList();
        for (Object obj : listListOfNotNull) {
            if (((File) obj).isDirectory()) {
                arrayList.add(obj);
            }
        }
        Iterator it = arrayList.iterator();
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        while (it.hasNext()) {
            File[] fileArrListFiles = ((File) it.next()).listFiles();
            if (fileArrListFiles != null) {
                for (File file : fileArrListFiles) {
                    if (file.isFile()) {
                        String name = file.getName();
                        Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                        String lowerCase = name.toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                        if (StringsKt.endsWith$default(lowerCase, ".jpg", false, 2, (Object) null) || StringsKt.endsWith$default(lowerCase, ".jpeg", false, 2, (Object) null)) {
                            int i4 = i + 1;
                            try {
                                ExifInterface exifInterface = new ExifInterface(file.getAbsolutePath());
                                Iterator it2 = CollectionsKt.listOf((Object[]) new String[]{ExifInterface.TAG_DATETIME, ExifInterface.TAG_DATETIME_ORIGINAL, ExifInterface.TAG_DATETIME_DIGITIZED, ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_GPS_LATITUDE_REF, ExifInterface.TAG_GPS_LONGITUDE_REF, ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_ALTITUDE_REF, ExifInterface.TAG_GPS_TIMESTAMP, ExifInterface.TAG_GPS_DATESTAMP, ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL, ExifInterface.TAG_SOFTWARE, ExifInterface.TAG_ARTIST, ExifInterface.TAG_COPYRIGHT, ExifInterface.TAG_USER_COMMENT, ExifInterface.TAG_IMAGE_DESCRIPTION}).iterator();
                                while (it2.hasNext()) {
                                    exifInterface.setAttribute((String) it2.next(), null);
                                }
                                exifInterface.saveAttributes();
                                i2++;
                            } catch (Exception e) {
                                i3++;
                                Log.w(TAG, "strip_exif failed for " + file.getName() + ": " + e.getMessage());
                            }
                            i = i4;
                        }
                    }
                }
            }
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, "ok");
        jSONObject.put("processed", i);
        jSONObject.put("stripped", i2);
        jSONObject.put("failed", i3);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString());
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final void updateBatchProgress(MainActivity activity) {
        int i;
        int i2;
        long j;
        String str;
        synchronized (this.batchLock) {
            i = this.batchCount;
            i2 = this.batchTotal;
            j = this.batchBytes;
            str = this.batchSourceLabel;
            Unit unit = Unit.INSTANCE;
        }
        if (i2 <= 0) {
            return;
        }
        activity.showTransferProgress(i, i2, j, str);
    }

    private final void finishBatch(MainActivity activity) {
        synchronized (this.batchLock) {
            this.batchCount = 0;
            this.batchBytes = 0L;
            this.batchTotal = 0;
            this.batchTotalBytes = 0L;
            Unit unit = Unit.INSTANCE;
        }
        activity.hideTransferProgress();
    }

    private final NanoHTTPD.Response handlePairStart() throws JSONException {
        PairingManager.PairingSession pairingSessionStartPairing = this.pairingManager.startPairing();
        String strCurrentFrameIp = currentFrameIp();
        String qrPayload = this.pairingManager.getQrPayload(strCurrentFrameIp);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, "ok");
        jSONObject.put("pairing_id", pairingSessionStartPairing.getPairingId());
        jSONObject.put("code", pairingSessionStartPairing.getCode());
        if (qrPayload == null) {
            qrPayload = "";
        }
        jSONObject.put("qr_payload", qrPayload);
        jSONObject.put("frame_id", this.pairingManager.getFrameId());
        jSONObject.put("frame_ip", strCurrentFrameIp);
        jSONObject.put("expires_in", 300);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handlePairActive() throws JSONException {
        PairingManager.PairingSession activePairing = this.pairingManager.getActivePairing();
        if (activePairing == null) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, MIME_JSON, "{\"status\":\"idle\",\"error\":\"no_active_pairing\"}");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        }
        String strCurrentFrameIp = currentFrameIp();
        String qrPayload = this.pairingManager.getQrPayload(strCurrentFrameIp);
        long jCoerceAtLeast = RangesKt.coerceAtLeast((activePairing.getExpiresAt() - System.currentTimeMillis()) / 1000, 0L);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, "ok");
        jSONObject.put("pairing_id", activePairing.getPairingId());
        jSONObject.put("code", activePairing.getCode());
        if (qrPayload == null) {
            qrPayload = "";
        }
        jSONObject.put("qr_payload", qrPayload);
        jSONObject.put("frame_id", this.pairingManager.getFrameId());
        jSONObject.put("frame_ip", strCurrentFrameIp);
        jSONObject.put("frame_name", Build.MODEL + " Frame");
        jSONObject.put("expires_in", jCoerceAtLeast);
        NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse2, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse2;
    }

    private final NanoHTTPD.Response handlePairComplete(NanoHTTPD.IHTTPSession session) throws JSONException {
        JSONObject jSONObject = new JSONObject(readBody(session));
        PairingManager pairingManager = this.pairingManager;
        String strOptString = jSONObject.optString("pairing_id");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String strOptString2 = jSONObject.optString("phone_id");
        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
        String strOptString3 = jSONObject.optString("phone_name", "Unknown");
        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
        String strOptString4 = jSONObject.optString("app_cert_hash", "");
        Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("fingerprint");
        if (jSONObjectOptJSONObject == null) {
            jSONObjectOptJSONObject = new JSONObject();
        }
        String str = session.getHeaders().get("x-pair-sig");
        String str2 = str == null ? "" : str;
        String str3 = session.getHeaders().get("x-pair-timestamp");
        String str4 = str3 == null ? "" : str3;
        String str5 = session.getHeaders().get("x-pair-nonce");
        if (pairingManager.completePairing(strOptString, strOptString2, strOptString3, strOptString4, jSONObjectOptJSONObject, str2, str4, str5 == null ? "" : str5)) {
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put(NotificationCompat.CATEGORY_STATUS, "ok");
            jSONObject2.put("frame_name", Build.MODEL + " Frame");
            jSONObject2.put("frame_id", this.pairingManager.getFrameId());
            jSONObject2.put("permissions", new JSONArray((Collection) CollectionsKt.listOf((Object[]) new String[]{"upload", "control", "view"})));
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject2.toString(2));
            Intrinsics.checkNotNull(responseNewFixedLengthResponse);
            return responseNewFixedLengthResponse;
        }
        NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.FORBIDDEN, MIME_JSON, "{\"status\":\"error\",\"error\":\"pairing_failed\"}");
        Intrinsics.checkNotNull(responseNewFixedLengthResponse2);
        return responseNewFixedLengthResponse2;
    }

    private final NanoHTTPD.Response handlePairDevices() throws JSONException {
        List<PairingManager.PairedDevice> pairedDevices = this.pairingManager.getPairedDevices();
        JSONArray jSONArray = new JSONArray();
        for (PairingManager.PairedDevice pairedDevice : pairedDevices) {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("phone_id", pairedDevice.getPhoneId());
            jSONObject.put("phone_name", pairedDevice.getPhoneName());
            jSONObject.put("paired_at", pairedDevice.getPairedAt());
            jSONObject.put("last_seen", pairedDevice.getLastSeen());
            jSONObject.put("revoked", pairedDevice.getRevoked());
            jSONObject.put("permissions", new JSONArray((Collection) pairedDevice.getPermissions()));
            jSONArray.put(jSONObject);
        }
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("devices", jSONArray);
        jSONObject2.put("count", pairedDevices.size());
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject2.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handlePairRevoke(NanoHTTPD.IHTTPSession session) throws JSONException {
        String strOptString = new JSONObject(readBody(session)).optString("phone_id", "");
        if (Intrinsics.areEqual(strOptString, "all")) {
            this.pairingManager.revokeAll();
            return ok("All devices revoked");
        }
        Intrinsics.checkNotNull(strOptString);
        if (StringsKt.isBlank(strOptString)) {
            return error("Missing phone_id");
        }
        this.pairingManager.revokeDevice(strOptString);
        return ok("Device revoked: " + strOptString);
    }

    private final NanoHTTPD.Response handlePairVerify(NanoHTTPD.IHTTPSession session) throws JSONException {
        String str = session.getHeaders().get("x-pair-id");
        if (str == null) {
            str = "";
        }
        boolean zIsDevicePaired = this.pairingManager.isDevicePaired(str);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("paired", zIsDevicePaired);
        jSONObject.put("frame_id", this.pairingManager.getFrameId());
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final String currentFrameIp() {
        Object systemService = this.context.getApplicationContext().getSystemService(LocationWatcher.SRC_WIFI);
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.wifi.WifiManager");
        WifiInfo connectionInfo = ((WifiManager) systemService).getConnectionInfo();
        int ipAddress = connectionInfo != null ? connectionInfo.getIpAddress() : 0;
        if (ipAddress == 0) {
            return "0.0.0.0";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(ipAddress & 255);
        sb.append('.');
        sb.append((ipAddress >> 8) & 255);
        sb.append('.');
        sb.append((ipAddress >> 16) & 255);
        sb.append('.');
        sb.append((ipAddress >> 24) & 255);
        return sb.toString();
    }

    private final NanoHTTPD.Response handleFrameoSandbox(boolean enable) {
        try {
            Context context = this.context;
            final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            if (enable) {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "pm enable net.frameo.frame"}).waitFor();
            } else if (mainActivity != null) {
                mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda21
                    @Override // java.lang.Runnable
                    public final void run() {
                        mainActivity.endFrameoSandboxSession(true);
                    }
                });
            } else {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop net.frameo.frame"}).waitFor();
                Runtime.getRuntime().exec(new String[]{"su", "-c", "pm disable net.frameo.frame"}).waitFor();
            }
            return ok("Frameo ".concat(enable ? "enabled (sandbox)" : "disabled"));
        } catch (Exception e) {
            return error("Failed: " + e.getMessage());
        }
    }

    private final NanoHTTPD.Response handleFrameoOpen() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda27
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handleFrameoOpen$lambda$91(mainActivity);
            }
        });
        return ok("Opening framed Frameo session");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleFrameoOpen$lambda$91(MainActivity activity) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        activity.launchFrameoSandbox(5);
    }

    private final NanoHTTPD.Response handleFrameoStatus() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        int i = 0;
        try {
            PackageInfo packageInfo = this.context.getPackageManager().getPackageInfo("net.frameo.frame", 0);
            jSONObject.put("installed", true);
            jSONObject.put("version", packageInfo.versionName);
            ApplicationInfo applicationInfo = packageInfo.applicationInfo;
            jSONObject.put("enabled", applicationInfo != null ? applicationInfo.enabled : false);
        } catch (Exception unused) {
            jSONObject.put("installed", false);
        }
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        jSONObject.put("sandboxActive", mainActivity != null && mainActivity.isFrameoSandboxActive());
        File[] fileArrListFiles = new File(Environment.getExternalStorageDirectory(), "frameo_files/media").listFiles();
        if (fileArrListFiles != null) {
            int length = fileArrListFiles.length;
            int i2 = 0;
            while (i < length) {
                File file = fileArrListFiles[i];
                if (file.isFile() && file.length() > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                    i2++;
                }
                i++;
            }
            i = i2;
        }
        jSONObject.put("photoCount", i);
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, jSONObject.toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handleOpenSettings() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handleOpenSettings$lambda$93(mainActivity);
            }
        });
        return ok("Settings dialog opened");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleOpenSettings$lambda$93(MainActivity activity) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        activity.showNativeSettings();
    }

    private final NanoHTTPD.Response handlePhotosAuth() {
        Context context = this.context;
        final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity == null) {
            return error("No activity");
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda22
            @Override // java.lang.Runnable
            public final void run() {
                HomeAssistantApi.handlePhotosAuth$lambda$94(mainActivity);
            }
        });
        return ok("Google Photos auth dialog opened");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePhotosAuth$lambda$94(MainActivity activity) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        GooglePhotosAuthDialog googlePhotosAuthDialog = new GooglePhotosAuthDialog();
        googlePhotosAuthDialog.setAuthService(activity.getPhotosAuthService());
        googlePhotosAuthDialog.show(activity.getSupportFragmentManager(), "photos_auth_api");
    }

    private final PluginManager pluginManager() {
        Context context = this.context;
        MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
        if (mainActivity != null) {
            return mainActivity.getPluginManager();
        }
        return null;
    }

    private final NanoHTTPD.Response handlePluginsList() throws JSONException {
        PluginManager pluginManager = pluginManager();
        if (pluginManager == null) {
            return error("Plugins not ready");
        }
        JSONArray jSONArray = new JSONArray();
        Iterator<T> it = pluginManager.getAllPlugins().iterator();
        while (it.hasNext()) {
            jSONArray.put(pluginManager.describe((PluginManager.PluginInfo) it.next()));
        }
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, new JSONObject().put("plugins", jSONArray).put("count", jSONArray.length()).toString(2));
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response handlePlugin(String rest, NanoHTTPD.Method method, NanoHTTPD.IHTTPSession session) throws JSONException {
        Object objM408constructorimpl;
        PluginManager pluginManager = pluginManager();
        if (pluginManager == null) {
            return error("Plugins not ready");
        }
        String strSubstringBefore$default = StringsKt.substringBefore$default(rest, '/', (String) null, 2, (Object) null);
        String strSubstringAfter = StringsKt.substringAfter(rest, '/', "");
        final PluginManager.PluginInfo plugin = pluginManager.getPlugin(strSubstringBefore$default);
        if (plugin == null) {
            return error("No plugin '" + strSubstringBefore$default + '\'');
        }
        if (strSubstringAfter.length() == 0 && method == NanoHTTPD.Method.GET) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, pluginManager.describe(plugin).toString(2));
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        }
        if (Intrinsics.areEqual(strSubstringAfter, "data") && method == NanoHTTPD.Method.GET) {
            NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, pluginManager.getCachedData(plugin.getId()));
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse2, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse2;
        }
        if (Intrinsics.areEqual(strSubstringAfter, "enable") && method == NanoHTTPD.Method.POST) {
            pluginManager.setEnabled(plugin.getId(), true);
            return ok(plugin.getName() + " enabled");
        }
        int i = 0;
        if (Intrinsics.areEqual(strSubstringAfter, "disable") && method == NanoHTTPD.Method.POST) {
            pluginManager.setEnabled(plugin.getId(), false);
            return ok(plugin.getName() + " disabled");
        }
        if (Intrinsics.areEqual(strSubstringAfter, "settings") && method == NanoHTTPD.Method.POST) {
            try {
                Result.Companion companion = Result.INSTANCE;
                HomeAssistantApi homeAssistantApi = this;
                objM408constructorimpl = Result.m408constructorimpl(new JSONObject(readBody(session)));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
            }
            JSONObject jSONObject = (JSONObject) (Result.m414isFailureimpl(objM408constructorimpl) ? null : objM408constructorimpl);
            if (jSONObject == null) {
                return error("Body must be a JSON object");
            }
            Iterator<String> itKeys = jSONObject.keys();
            Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                String id = plugin.getId();
                Intrinsics.checkNotNull(next);
                pluginManager.setSettingValue(id, next, jSONObject.get(next).toString());
                i++;
            }
            NanoHTTPD.Response responseNewFixedLengthResponse3 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, new JSONObject().put(NotificationCompat.CATEGORY_STATUS, "ok").put("message", i + " setting(s) saved").put("plugin", pluginManager.describe(plugin)).toString(2));
            Intrinsics.checkNotNull(responseNewFixedLengthResponse3);
            return responseNewFixedLengthResponse3;
        }
        if (Intrinsics.areEqual(strSubstringAfter, "refresh") && method == NanoHTTPD.Method.POST) {
            if (!pluginManager.isEnabled(plugin.getId())) {
                return error(plugin.getName() + " is disabled");
            }
            String strFetchPlugin = pluginManager.fetchPlugin(plugin);
            if (strFetchPlugin == null) {
                return error("Fetch failed — see logcat PluginManager/YouTubeChannel");
            }
            NanoHTTPD.Response responseNewFixedLengthResponse4 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, pluginManager.describe(plugin).put(NotificationCompat.CATEGORY_STATUS, "ok").put("message", "Fetched " + strFetchPlugin.length() + " bytes").toString(2));
            Intrinsics.checkNotNull(responseNewFixedLengthResponse4);
            return responseNewFixedLengthResponse4;
        }
        if (Intrinsics.areEqual(strSubstringAfter, "show") && method == NanoHTTPD.Method.POST) {
            if (!pluginManager.isEnabled(plugin.getId())) {
                return error(plugin.getName() + " is disabled");
            }
            Context context = this.context;
            final MainActivity mainActivity = context instanceof MainActivity ? (MainActivity) context : null;
            if (mainActivity == null) {
                return error("Activity not ready");
            }
            final String strShowData = pluginManager.showData(plugin);
            long jShowDurationMs = pluginManager.showDurationMs(plugin, strShowData);
            mainActivity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.HomeAssistantApi$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    HomeAssistantApi.handlePlugin$lambda$98(mainActivity, plugin, strShowData);
                }
            });
            NanoHTTPD.Response responseNewFixedLengthResponse5 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, new JSONObject().put(NotificationCompat.CATEGORY_STATUS, "ok").put("message", "Showing " + plugin.getName() + " for " + (jShowDurationMs / ((long) 1000)) + " s").put("durationMs", jShowDurationMs).toString());
            Intrinsics.checkNotNull(responseNewFixedLengthResponse5);
            return responseNewFixedLengthResponse5;
        }
        return error("Unknown plugin action '" + strSubstringAfter + '\'');
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePlugin$lambda$98(MainActivity activity, PluginManager.PluginInfo plugin, String data) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        Intrinsics.checkNotNullParameter(plugin, "$plugin");
        Intrinsics.checkNotNullParameter(data, "$data");
        activity.showPluginNow(plugin, data);
    }

    private final NanoHTTPD.Response handlePluginFile(String rest) throws IOException {
        PluginManager pluginManager = pluginManager();
        if (pluginManager == null) {
            return error("Plugins not ready");
        }
        String strSubstringBefore$default = StringsKt.substringBefore$default(rest, '/', (String) null, 2, (Object) null);
        String strSubstringBefore$default2 = StringsKt.substringBefore$default(StringsKt.substringAfter(rest, '/', ""), '?', (String) null, 2, (Object) null);
        PluginManager.PluginInfo plugin = pluginManager.getPlugin(strSubstringBefore$default);
        if (plugin == null) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, MIME_JSON, "{\"error\":\"no plugin\"}");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        }
        File canonicalFile = plugin.getDir().getCanonicalFile();
        File canonicalFile2 = new File(canonicalFile, strSubstringBefore$default2.length() == 0 ? plugin.getCardFile() : URLDecoder.decode(strSubstringBefore$default2, "UTF-8")).getCanonicalFile();
        String path = canonicalFile2.getPath();
        Intrinsics.checkNotNullExpressionValue(path, "getPath(...)");
        if (!StringsKt.startsWith$default(path, canonicalFile.getPath() + File.separator, false, 2, (Object) null) || !canonicalFile2.isFile()) {
            NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, MIME_JSON, "{\"error\":\"not found\"}");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse2, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse2;
        }
        Map<String, String> map = STATIC_MIME;
        Intrinsics.checkNotNull(canonicalFile2);
        String lowerCase = FilesKt.getExtension(canonicalFile2).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str = map.get(lowerCase);
        if (str == null) {
            str = "application/octet-stream";
        }
        NanoHTTPD.Response responseNewFixedLengthResponse3 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, str, new FileInputStream(canonicalFile2), canonicalFile2.length());
        responseNewFixedLengthResponse3.addHeader(HttpHeaders.CACHE_CONTROL, "no-cache");
        Intrinsics.checkNotNull(responseNewFixedLengthResponse3);
        return responseNewFixedLengthResponse3;
    }

    private final NanoHTTPD.Response ok(String msg) {
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, MIME_JSON, "{\"status\":\"ok\",\"message\":\"" + msg + "\"}");
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final NanoHTTPD.Response error(String msg) {
        NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.BAD_REQUEST, MIME_JSON, "{\"status\":\"error\",\"message\":\"" + msg + "\"}");
        Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
        return responseNewFixedLengthResponse;
    }

    private final String readBody(NanoHTTPD.IHTTPSession session) throws NanoHTTPD.ResponseException, IOException {
        HashMap map = new HashMap();
        session.parseBody(map);
        String str = (String) map.get("postData");
        return str == null ? "" : str;
    }
}
